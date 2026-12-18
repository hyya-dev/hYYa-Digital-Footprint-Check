// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

package com.hyya.footprintinspector.catalogue

import android.content.Context
import android.content.pm.PackageManager
import java.io.InputStream
import java.util.zip.ZipFile

/**
 * Tracker code inside a found sensitive app (owner, 19 Dec: "design it"; "why not have them [Exodus's trackers]
 * unless some are just noise"). The app's own installed code is read on the device, as bytes, and searched for the
 * code names in Exodus Privacy's tracker list (assets/exodus-trackers.tsv, ODbL, built by scripts/exodus-trackers.py:
 * crash reporters and too-broad names left out). Nothing is kept or sent. Only apps named in `<queries>` are visible,
 * so only the sensitive catalogue can be looked into.
 *
 * Finding code means the app CAN send that company data, not that it did. Apps that rename their code can hide it, so
 * finding nothing is never called "no trackers". Code names only, as Exodus does: web addresses gave false hits.
 * Code under the scanned app's own package name (WeChat's own location plugin) is the app itself and isn't counted;
 * the first-two-parts rule tried first hid Firebase in Google Lens (19 Dec check against Exodus).
 */
object TrackerCode {
    /** One company as shown: its name, and Exodus's categories for it (e.g. Advertisement, Analytics). */
    class Company(val name: String, val categories: Set<String>)

    internal class Pattern(val company: Int, val text: String)

    /** All patterns at once (Aho-Corasick), so one pass reads each byte once however long the list is. */
    internal class Matcher(val companies: List<Company>, patterns: List<Pair<String, Pattern>>) {
        private val classOf = IntArray(256)
        private val width: Int
        private val next: IntArray
        private val outputs: Array<IntArray>
        private val info: List<Pattern> = patterns.map { it.second }

        init {
            var k = 1
            for ((p, _) in patterns) for (ch in p) { val b = ch.code and 0xFF; if (classOf[b] == 0) classOf[b] = k++ }
            width = k
            val trie = mutableListOf(IntArray(width) { -1 })
            val out = mutableListOf(mutableListOf<Int>())
            patterns.forEachIndexed { id, (p, _) ->
                var s = 0
                for (ch in p) {
                    val c = classOf[ch.code and 0xFF]
                    if (trie[s][c] < 0) { trie[s][c] = trie.size; trie += IntArray(width) { -1 }; out += mutableListOf<Int>() }
                    s = trie[s][c]
                }
                out[s] += id
            }
            val fail = IntArray(trie.size)
            val queue = ArrayDeque<Int>()
            for (c in 0 until width) { val t = trie[0][c]; if (t < 0) trie[0][c] = 0 else { fail[t] = 0; queue += t } }
            while (queue.isNotEmpty()) {
                val s = queue.removeFirst()
                out[s].addAll(out[fail[s]])
                for (c in 0 until width) {
                    val t = trie[s][c]
                    if (t < 0) trie[s][c] = trie[fail[s]][c] else { fail[t] = trie[fail[s]][c]; queue += t }
                }
            }
            next = IntArray(trie.size * width).also { a -> trie.forEachIndexed { s, row -> row.copyInto(a, s * width) } }
            outputs = Array(out.size) { out[it].toIntArray() }
        }

        /**
         * Streams the input; [own] is the scanned app's package as a path ("com/tencent/mm/"), whose code isn't counted.
         * [keepGoing] is asked before each 64 KB piece, so leaving the page stops the read (security review, 19 Dec).
         * Returns the bytes read.
         */
        fun search(input: InputStream, own: String?, found: MutableSet<Int>, keepGoing: () -> Boolean = { true }): Long {
            val buf = ByteArray(1 shl 16)
            var s = 0
            var total = 0L
            while (keepGoing()) {
                val n = input.read(buf)
                if (n <= 0) break
                total += n
                for (i in 0 until n) {
                    s = next[s * width + classOf[buf[i].toInt() and 0xFF]]
                    val o = outputs[s]
                    if (o.isNotEmpty()) for (id in o) { val p = info[id]; if (own == null || !p.text.startsWith(own)) found += p.company }
                }
            }
            return total
        }
    }

    /** Reads the tab-separated list: company shown, Exodus name, categories, patterns. Lines starting with # are notes. */
    internal fun parse(text: String): Matcher {
        val byName = LinkedHashMap<String, MutableSet<String>>()
        val rows = text.lineSequence().filter { it.isNotBlank() && !it.startsWith("#") }.map { it.split('\t') }.toList()
        for (r in rows) byName.getOrPut(r[0]) { mutableSetOf() } += r[2].split(',').filter { it.isNotBlank() }
        val names = byName.keys.toList()
        val index = names.withIndex().associate { it.value to it.index }
        val companies = names.map { Company(it, byName.getValue(it)) }
        val patterns = rows.flatMap { r ->
            val id = index.getValue(r[0])
            r[3].split('|').filter { it.isNotEmpty() }.map { p -> p to Pattern(id, p) }
        }
        return Matcher(companies, patterns)
    }

    /** "com.tencent.mm" → "com/tencent/mm/": code under the app's own package name. */
    internal fun ownOf(pkg: String): String = pkg.replace('.', '/') + "/"

    @Volatile private var matcher: Matcher? = null

    private fun matcher(context: Context): Matcher = matcher ?: synchronized(this) {
        matcher ?: parse(context.assets.open(LIST).bufferedReader().use { it.readText() }).also { matcher = it }
    }

    /**
     * Companies whose code is in the app, or null if it couldn't be read (shown as "couldn't read", never as "nothing
     * found"). Slow for big apps: call off the main thread. Stops when [keepGoing] turns false, and gives up past
     * [MAX_BYTES] of code (the largest app measured, WhatsApp, has 114 MB), so a huge or broken app can't keep it busy.
     */
    fun scan(context: Context, pkg: String, keepGoing: () -> Boolean = { true }): List<Company>? = runCatching {
        val m = matcher(context)
        val ai = context.packageManager.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
        val found = mutableSetOf<Int>()
        var total = 0L
        val more = { keepGoing() && total <= MAX_BYTES }
        // Only the public copy of the app's code (Play policy check, 19 Dec); read as bytes, never loaded or run.
        for (path in listOfNotNull(ai.publicSourceDir) + ai.splitPublicSourceDirs.orEmpty()) {
            ZipFile(path).use { z ->
                for (e in z.entries()) if (DEX.matches(e.name)) z.getInputStream(e).use { total += m.search(it, ownOf(pkg), found, more) }
            }
        }
        if (!keepGoing() || total > MAX_BYTES) null else found.map { m.companies[it] }
    }.getOrNull()

    /** 1 GB of code: about nine times the largest app measured. */
    internal const val MAX_BYTES = 1L shl 30

    const val LIST = "exodus-trackers.tsv"
    private val DEX = Regex("classes\\d*\\.dex")

    /** Exodus's categories in plain words, for companies whose own list we haven't checked. */
    fun describe(categories: Set<String>): String {
        val words = listOfNotNull(
            "advertising".takeIf { "Advertisement" in categories }, "analytics".takeIf { "Analytics" in categories },
            "location".takeIf { "Location" in categories }, "profiling".takeIf { "Profiling" in categories },
            "identification".takeIf { "Identification" in categories },
        )
        return when (words.size) {
            0 -> "tracker"
            1 -> words[0]
            else -> words.dropLast(1).joinToString(", ") + " and " + words.last()
        }
    }
}
