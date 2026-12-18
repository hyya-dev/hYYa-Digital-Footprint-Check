// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

package com.hyya.footprintinspector.catalogue

import android.content.Context
import android.content.pm.PackageManager

/**
 * One app we look for. Everything app-specific was checked for that app (owner, 9 Dec: "each app is different"):
 * sources in `internal/docs/SENSITIVE-APP-RESEARCH-2026-12-09.md` (Exodus Privacy reports and the apps' own help pages).
 * [needs]: access its own features use, on top of its kind's. [steps]: replaces the kind's steps when its advice differs.
 * [notes]: facts about this app. [preciseNeeded]: a core feature needs the exact spot, so precise location is never flagged.
 */
data class SensitiveApp(
    val name: String,
    val pkg: String,
    val needs: Set<Sensitive.Access> = emptySet(),
    val steps: List<String>? = null,
    val notes: List<String> = emptyList(),
    val preciseNeeded: Boolean = false,
)

/**
 * Same categories and wording as iOS. Android checks by package name; each package must also be
 * listed in AndroidManifest.xml `<queries>`, or the system answers "not installed" (the test
 * `SensitiveManifestTest` keeps the two in sync).
 */
data class SensitiveCategory(
    val id: String,
    val title: String,
    val tells: String,
    val risk: String?,
    val apps: List<SensitiveApp>,
    val steps: List<String>,
)

object Sensitive {
    const val OTHERS_LINE = "Any app on this device can run this same check, including banking, government, employer and ID apps."
    const val WEBSITE_LINE = "If you'd rather an organisation couldn't, use its website in your browser instead of its app. A website can't see which apps you have."
    /**
     * For people who keep the app. Tested 2026-11-25 (Android 16 emulator): an app installed only in a
     * Private space profile was not found by this check from the main profile, even with the space
     * unlocked; the same app in the main profile was. The space gets a new copy, so the original must be
     * uninstalled. Google says some apps can still tell that Private space is used, so say so.
     */
    const val HIDE_STEP = "Prefer the app? Move it into Private space (Android 15 and later; on Samsung, Secure Folder), then uninstall the original. Apps outside it can no longer spot it, though some may still notice you use Private space. Check again here to see it gone."
    const val DELETE_STEP = "To delete an app: touch and hold its icon, then tap Uninstall."

    const val REPLACE_STEP = "Prefer an app that needs no account and has no ad or tracking code. Before installing one, open its Google Play page › Data safety, and look for \"No data shared with third parties\"."
    private const val VPN_KEEP = "Keep it if you need it. While it's on, the sites you visit see its address instead of yours."
    private const val VPN_TRAVEL = "Travelling somewhere VPNs are restricted? Delete it before you go and reinstall it when you're back."
    private const val SCAM = "Expect scam messages. Never share your recovery phrase or sign-in codes with anyone."

    val categories = listOf(
        SensitiveCategory("dating", "Dating and LGBTQ+",
            "That tells it you're single or looking, and sometimes who you're attracted to.",
            "In some countries, this alone can put you in danger.",
            listOf(
                SensitiveApp("Grindr", "com.grindrapp.android",
                    notes = listOf("Grindr's own help says it works with precise location turned off.")),
                SensitiveApp("Tinder", "com.tinder", needs = setOf(Access.CONTACTS)),
                SensitiveApp("Bumble", "com.bumble.app", needs = setOf(Access.CALLS),
                    notes = listOf("Bumble no longer has a website version.")),
                SensitiveApp("Hinge", "co.hinge.app", needs = setOf(Access.CONTACTS),
                    notes = listOf("Hinge has no website version.")),
                SensitiveApp("Blued (HeeSay)", "com.blued.international"),
                SensitiveApp("OkCupid", "com.okcupid.okcupid")),
            listOf("Some services also work in a web browser, such as tinder.com or okcupid.com. A browser leaves no app on this device for others to spot.",
                "Taking a break? Hide your profile in the app's settings first, then delete the app. Your account and matches stay, but a profile that isn't hidden can still be shown to others.",
                "Travelling somewhere this could be risky? Hide your profile, then delete the app before you go and reinstall it when you're back.")),
        SensitiveCategory("faith", "Religion and faith", "That tells it your religion.", null,
            listOf(
                SensitiveApp("Muslim Pro", "com.bitsmedia.android.muslimpro", needs = setOf(Access.CAMERA, Access.MICROPHONE)),
                SensitiveApp("Bible (YouVersion)", "com.sirma.mobile.bible.android", needs = setOf(Access.CONTACTS)),
                SensitiveApp("Hallow", "app.hallow.android", needs = setOf(Access.CONTACTS, Access.CAMERA, Access.MICROPHONE))),
            listOf("If you'd rather keep this private, use the service's website, or a reading app that isn't tied to one faith.",
                REPLACE_STEP)),
        SensitiveCategory("health", "Health and fertility",
            "That tells it you may track your period, be trying for a baby, or see a therapist.", null,
            listOf(SensitiveApp("Flo", "org.iggymedia.periodtracker"), SensitiveApp("Clue", "com.clue.android"),
                SensitiveApp("Talkspace", "com.talkspace.talkspaceapp"), SensitiveApp("Headspace", "com.getsomeheadspace.android"),
                SensitiveApp("Calm", "com.calm.android"), SensitiveApp("BetterHelp", "com.betterhelp")),
            listOf("Choose apps that keep your data on the device, or let you use them without an account.",
                "Delete health apps you no longer use, but first ask the app to delete your data, and cancel any subscription.")),
        SensitiveCategory("recovery", "Addiction and recovery", "That tells it you may be recovering from an addiction.", null,
            listOf(
                SensitiveApp("I Am Sober", "com.thehungrywasp.iamsober",
                    steps = listOf("I Am Sober works without an account, so your data can stay on this device. If you'd rather nothing is stored online, leave cloud backup off.")),
                SensitiveApp("Quitzilla", "com.despdev.quitzilla",
                    notes = listOf("Quitzilla needs no account, but it carries ad code, and its Google Play Data safety says it may share location data with other companies."))),
            listOf("If you'd rather keep this private, choose a counter that works without an account and has no ad or tracking code.")),
        SensitiveCategory("circumvention", "VPN, Tor and censorship tools",
            "That tells it you hide your location or get around blocked websites.",
            "In countries that restrict VPNs, this alone can get you questioned.",
            listOf(
                SensitiveApp("Psiphon", "com.psiphon3",
                    steps = listOf("Keep it if you need it. Psiphon gets you past blocks, but says itself it isn't for staying anonymous.", "$VPN_TRAVEL There's no account to lose.")),
                SensitiveApp("Tor Browser", "org.torproject.torbrowser", needs = setOf(Access.MICROPHONE, Access.PHOTOS),
                    steps = listOf("Keep it if you need it. Sites you open in Tor Browser see a Tor address instead of yours; other apps still see yours.", "$VPN_TRAVEL There's no account to lose.")),
                SensitiveApp("Orbot", "org.torproject.android", steps = listOf(VPN_KEEP, "$VPN_TRAVEL There's no account to lose.")),
                SensitiveApp("Proton VPN", "ch.protonvpn.android", steps = listOf(VPN_KEEP, "$VPN_TRAVEL Your account stays.")),
                SensitiveApp("NordVPN", "com.nordvpn.android", steps = listOf(VPN_KEEP, "$VPN_TRAVEL Your account stays.")),
                SensitiveApp("Mullvad VPN", "net.mullvad.mullvadvpn", steps = listOf(VPN_KEEP, "Travelling somewhere VPNs are restricted? Write down your account number first, as it's the only way back in. Then delete the app before you go and reinstall it when you're back."))),
            listOf(VPN_KEEP, VPN_TRAVEL)),
        SensitiveCategory("messaging", "Private and regional messaging",
            "That tells it you care about private chats, or hints at where you're from.", null,
            listOf(
                SensitiveApp("Signal", "org.thoughtcrime.securesms", notes = listOf("Signal has a computer version, linked to this device, but no website version.")),
                SensitiveApp("Telegram", "org.telegram.messenger", notes = listOf("Telegram also works in a browser, at web.telegram.org.")),
                SensitiveApp("Threema", "ch.threema.app", notes = listOf("Threema needs no phone number or email. It also works in a browser at web.threema.com, while the app stays online.")),
                SensitiveApp("WeChat", "com.tencent.mm", notes = listOf("WeChat also works in a browser at web.wechat.com, signed in by scanning a code with the app.")),
                SensitiveApp("Viber", "com.viber.voip", notes = listOf("Viber carries a lot of ad code. It has a computer version, but no website version."))),
            listOf("Nothing urgent. Most of these apps are common, so having one says little on its own.",
                "If one hints at where you're from and that worries you, check whether it has a computer version you could use instead. Most still need the app on this device to sign in.")),
        SensitiveCategory("money", "Crypto and gambling",
            "That tells it you own crypto or bet, which makes you a target for scams.", null,
            listOf(SensitiveApp("Binance", "com.binance.dev"), SensitiveApp("Coinbase", "com.coinbase.android"),
                // Why MetaMask asks for location is unconfirmed, so precise location isn't flagged for it.
                SensitiveApp("MetaMask", "io.metamask", needs = setOf(Access.NEARBY, Access.LOCATION), preciseNeeded = true,
                    steps = listOf(SCAM, "MetaMask has no sign-in: your recovery phrase is the only key. Keep it offline, never in photos or notes on this device.")),
                SensitiveApp("bet365", "com.bet365Wrapper.Bet365_Application", needs = setOf(Access.LOCATION), preciseNeeded = true,
                    notes = listOf("Where betting is regulated, bet365 checks your exact location to confirm you're allowed to bet there."))),
            listOf(SCAM, "Turn on the strongest sign-in check the app offers, such as a passkey or an authenticator app, rather than text-message codes.")),
        SensitiveCategory("work", "Job hunting and workplace",
            "That tells it you may talk anonymously about your job, or be looking for a new one.", null,
            listOf(SensitiveApp("Blind", "com.teamblind.blind"),
                SensitiveApp("Glassdoor", "com.glassdoor.app", needs = setOf(Access.LOCATION),
                    notes = listOf("In 2024, Glassdoor added some people's real names to their profiles. Check what your profile shows before you post."))),
            listOf("If your employer manages this device, keep job-hunting and workplace apps on a personal device.")),
        SensitiveCategory("politics", "Politics and news", "That hints at your political views, from the news you read.", null,
            listOf(SensitiveApp("Fox News", "com.foxnews.android"), SensitiveApp("CNN", "com.cnn.mobile.android.phone")),
            listOf("Read the news in your browser instead, if you'd rather keep your views private. News apps like these share what you read with many ad companies.")),
    )

    val allPackages: List<String> get() = categories.flatMap { c -> c.apps.map { it.pkg } }

    /**
     * Precise-location check (owner, 4 Dec): whether a found app holds precise location. No new permission:
     * the app is already visible through its named query. Read in memory with the Sensitive result, never kept.
     */
    fun hasPreciseLocation(context: Context, pkg: String): Boolean = runCatching {
        context.packageManager.checkPermission(android.Manifest.permission.ACCESS_FINE_LOCATION, pkg) == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    /** Kinds whose core features need your exact spot (owner, 9 Dec: prayer times and Qibla). Never flag precise for these. */
    val preciseNeeded: Set<String> = setOf("faith")
    fun needsPrecise(c: SensitiveCategory, app: SensitiveApp) = c.id in preciseNeeded || app.preciseNeeded

    const val PRECISE_LINE = "It also has your precise location: your street, not just your town. Unless it needs your exact spot, turn that off."
    fun preciseStep(name: String) = "Open Settings › Apps › $name › Permissions › Location, and turn off Use precise location."

    /** Access an app can hold, as people know it from Settings. Precise location has its own line above. */
    enum class Access(val label: String, val permissions: List<String>) {
        LOCATION("Location", listOf(android.Manifest.permission.ACCESS_COARSE_LOCATION)),
        CONTACTS("Contacts", listOf(android.Manifest.permission.READ_CONTACTS)),
        MICROPHONE("Microphone", listOf(android.Manifest.permission.RECORD_AUDIO)),
        CAMERA("Camera", listOf(android.Manifest.permission.CAMERA)),
        PHOTOS("Photos and videos", listOf(android.Manifest.permission.READ_MEDIA_IMAGES, android.Manifest.permission.READ_MEDIA_VIDEO)),
        CALENDAR("Calendar", listOf(android.Manifest.permission.READ_CALENDAR)),
        CALLS("Phone and call logs", listOf(android.Manifest.permission.READ_CALL_LOG, android.Manifest.permission.READ_PHONE_NUMBERS)),
        SMS("Text messages", listOf(android.Manifest.permission.READ_SMS)),
        NEARBY("Nearby devices", listOf(android.Manifest.permission.BLUETOOTH_SCAN, android.Manifest.permission.NEARBY_WIFI_DEVICES)),
        BODY("Body sensors and activity", listOf(android.Manifest.permission.BODY_SENSORS, android.Manifest.permission.ACTIVITY_RECOGNITION)),
    }

    /**
     * What each kind of app reasonably needs for its job (item 6, owner 8 Dec): anything it holds beyond this
     * is flagged "more than it needs". Generous on purpose: only clear over-reach is flagged.
     */
    val needs: Map<String, Set<Access>> = mapOf(
        "dating" to setOf(Access.LOCATION, Access.CAMERA, Access.PHOTOS, Access.MICROPHONE),
        "faith" to setOf(Access.LOCATION),
        "health" to setOf(Access.CAMERA, Access.MICROPHONE, Access.PHOTOS, Access.BODY, Access.CALENDAR, Access.NEARBY),
        "recovery" to setOf(Access.PHOTOS, Access.CAMERA),
        "circumvention" to setOf(Access.CAMERA),
        "messaging" to setOf(Access.LOCATION, Access.CONTACTS, Access.MICROPHONE, Access.CAMERA, Access.PHOTOS, Access.CALLS, Access.NEARBY),
        "money" to setOf(Access.CAMERA, Access.PHOTOS, Access.MICROPHONE),
        "work" to setOf(Access.CAMERA, Access.PHOTOS),
        "politics" to emptySet(),
    )

    /** Access this app holds now that its kind doesn't need. Read in memory, never kept. */
    fun beyondNeeds(context: Context, categoryId: String, app: SensitiveApp): List<Access> {
        val pm = context.packageManager
        val pkg = app.pkg
        val need = (needs[categoryId] ?: return emptyList()) + app.needs
        return Access.entries.filter { a -> a !in need && a.permissions.any { p ->
            runCatching { pm.checkPermission(p, pkg) == PackageManager.PERMISSION_GRANTED }.getOrDefault(false) } }
    }

    /** Whether the app declares Google's advertising ID permission, so it can read the code that follows you across apps. */
    fun readsAdsId(context: Context, pkg: String): Boolean = runCatching {
        context.packageManager.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
            .requestedPermissions?.contains("com.google.android.gms.permission.AD_ID") == true
    }.getOrDefault(false)

    fun beyondLine(list: List<Access>): String {
        val names = list.map { it.label }
        val joined = if (names.size == 1) names[0] else names.dropLast(1).joinToString(", ") + " and " + names.last()
        return "It has access its job doesn't need: $joined."
    }
    fun beyondStep(name: String) = "Open Settings › Apps › $name › Permissions, and turn off what it doesn't need."
    const val ADS_LINE = "It can read your advertising ID, a code ad companies use to follow you from app to app."
    const val ADS_STEP = "Delete your advertising ID: Check-up › Advertising ID shows where."
    const val DATA_SAFETY_STEP = "See what it says it shares: its Google Play page › Data safety › Data shared."

    /**
     * Faith flags (owner, 8 Dec). Named only for an app the reports named: of our list, Muslim Pro (Vice/Motherboard,
     * Nov 2020; company denial and end of data partnerships per Al Jazeera, 18 Nov 2020). Checked 9 Dec 2026.
     */
    val reported2020: Set<String> = setOf("com.bitsmedia.android.muslimpro")
    const val REPORTED_LINE = "In 2020, Vice/Motherboard reported that this app sent location data to a data broker that sold location data to US military customers through contractors. The company called the reports untrue and said it ended all its data partnerships."
    // Owner, 9 Dec: prayer apps need precise location (prayer times, Qibla), so never advise cutting it. Advise
    // replacing the app with one that needs no account and carries no trackers.
    const val REPORTED_STEP = "Consider switching to a prayer app that needs no account and has no ad or tracking code. Prayer times and Qibla still use your location, so choose one you trust with it."
    const val REPORTED_STEP_2 = "Before installing one, open its Google Play page › Data safety, and look for \"No data shared with third parties\"."
    const val STREAMING_LINE = "Streamed recitations and readings come from a server each time, so it sees what you play, when, and your IP address. Downloading them, where the app offers it (some only with a paid plan), means the server doesn't see each play."

    fun scan(context: Context, ids: Set<String>): Map<String, List<SensitiveApp>> {
        val pm = context.packageManager
        return categories.filter { it.id in ids }.associate { c ->
            c.id to c.apps.filter { app ->
                runCatching { pm.getPackageInfo(app.pkg, PackageManager.PackageInfoFlags.of(0)); true }.getOrDefault(false)
            }
        }
    }
}
