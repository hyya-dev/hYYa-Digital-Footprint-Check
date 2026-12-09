// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

package com.hyya.footprintinspector.catalogue

import android.content.Context
import android.content.pm.PackageManager

data class SensitiveApp(val name: String, val pkg: String)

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

    val categories = listOf(
        SensitiveCategory("dating", "Dating and LGBTQ+",
            "That tells it you're single or looking, and sometimes who you're attracted to.",
            "In some countries, this alone can put you in danger.",
            listOf(SensitiveApp("Grindr", "com.grindrapp.android"), SensitiveApp("Tinder", "com.tinder"),
                SensitiveApp("Bumble", "com.bumble.app"), SensitiveApp("Hinge", "co.hinge.app"),
                SensitiveApp("Blued", "com.soft.blued"), SensitiveApp("OkCupid", "com.okcupid.okcupid")),
            listOf("Use the website instead, such as tinder.com or bumble.com. Websites can't be spotted this way.",
                "Delete dating apps while you're not using them. Your matches and profile stay in your account.",
                "Travelling somewhere this could be risky? Delete the app before you go and reinstall it when you're back.")),
        SensitiveCategory("faith", "Religion and faith", "That tells it your religion.", null,
            listOf(SensitiveApp("Muslim Pro", "com.bitsmedia.android.muslimpro"), SensitiveApp("Bible (YouVersion)", "com.sirma.mobile.bible.android"),
                SensitiveApp("Hallow", "app.hallow.android")),
            listOf("If you'd rather keep this private, use the website, or a reading app that isn't tied to one faith.")),
        SensitiveCategory("health", "Health and fertility",
            "That tells it you may track your period, be trying for a baby, or see a therapist.", null,
            listOf(SensitiveApp("Flo", "org.iggymedia.periodtracker"), SensitiveApp("Clue", "com.clue.android"),
                SensitiveApp("Talkspace", "com.talkspace.talkspaceapp"), SensitiveApp("Headspace", "com.getsomeheadspace.android"),
                SensitiveApp("Calm", "com.calm.android"), SensitiveApp("BetterHelp", "com.betterhelp")),
            listOf("Choose apps that keep your data on the device, or let you use them without an account.",
                "Delete health apps you no longer use, but first ask the app to delete your data.")),
        SensitiveCategory("recovery", "Addiction and recovery", "That tells it you may be recovering from an addiction.", null,
            listOf(SensitiveApp("I Am Sober", "com.thehappyhealthinc.iamsober"), SensitiveApp("Quitzilla", "com.weightloss.quitzilla")),
            listOf("If you'd rather keep this private, use the service's website instead of the app.")),
        SensitiveCategory("circumvention", "VPN, Tor and censorship tools",
            "That tells it you hide your location or get around blocked websites.",
            "In countries that restrict VPNs, this alone can get you questioned.",
            listOf(SensitiveApp("Psiphon", "com.psiphon3"), SensitiveApp("Tor Browser", "org.torproject.torbrowser"),
                SensitiveApp("Orbot", "org.torproject.android"), SensitiveApp("Proton VPN", "ch.protonvpn.android"),
                SensitiveApp("NordVPN", "com.nordvpn.android"), SensitiveApp("Mullvad VPN", "net.mullvad.mullvadvpn")),
            listOf("Keep it if you need it. It still hides your address from websites and apps.",
                "Travelling somewhere VPNs are restricted? Delete it before you go and reinstall it when you're back. Your account stays.")),
        SensitiveCategory("messaging", "Private and regional messaging",
            "That tells it you care about private chats, or hints at where you're from.", null,
            listOf(SensitiveApp("Signal", "org.thoughtcrime.securesms"), SensitiveApp("Telegram", "org.telegram.messenger"),
                SensitiveApp("Threema", "ch.threema.app"), SensitiveApp("WeChat", "com.tencent.mm"),
                SensitiveApp("Viber", "com.viber.voip")),
            listOf("Nothing urgent. These apps are common, so they say little on their own.",
                "If one hints at where you're from and that worries you, use its computer or web version instead.")),
        SensitiveCategory("money", "Crypto and gambling",
            "That tells it you own crypto or bet, which makes you a target for scams.", null,
            listOf(SensitiveApp("Binance", "com.binance.dev"), SensitiveApp("Coinbase", "com.coinbase.android"),
                SensitiveApp("MetaMask", "io.metamask"), SensitiveApp("bet365", "com.bet365Wrapper.Bet365_Application")),
            listOf("Expect scam messages. Never share your recovery phrase or sign-in codes with anyone.",
                "Turn on two-step sign-in in each app.")),
        SensitiveCategory("work", "Job hunting and workplace",
            "That tells it you may talk anonymously about your job, or be looking for a new one.", null,
            listOf(SensitiveApp("Blind", "com.teamblind.blind"), SensitiveApp("Glassdoor", "com.glassdoor.app")),
            listOf("If your employer manages this device, keep job-hunting and workplace apps on a personal device.")),
        SensitiveCategory("politics", "Politics and news", "That hints at your political views, from the news you read.", null,
            listOf(SensitiveApp("Fox News", "com.foxnews.android"), SensitiveApp("CNN", "com.cnn.mobile.android.phone")),
            listOf("Read the news in your browser instead, if you'd rather keep your views private.")),
    )

    val allPackages: List<String> get() = categories.flatMap { c -> c.apps.map { it.pkg } }

    /**
     * Precise-location check (owner, 4 Dec): whether a found app holds precise location. No new permission:
     * the app is already visible through its named query. Read in memory with the Sensitive result, never kept.
     */
    fun hasPreciseLocation(context: Context, pkg: String): Boolean = runCatching {
        context.packageManager.checkPermission(android.Manifest.permission.ACCESS_FINE_LOCATION, pkg) == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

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
        "health" to setOf(Access.CAMERA, Access.MICROPHONE, Access.PHOTOS, Access.BODY, Access.CALENDAR),
        "recovery" to setOf(Access.PHOTOS),
        "circumvention" to setOf(Access.CAMERA),
        "messaging" to setOf(Access.LOCATION, Access.CONTACTS, Access.MICROPHONE, Access.CAMERA, Access.PHOTOS, Access.CALLS, Access.SMS, Access.NEARBY),
        "money" to setOf(Access.CAMERA, Access.PHOTOS),
        "work" to setOf(Access.CAMERA, Access.PHOTOS),
        "politics" to setOf(Access.LOCATION),
    )

    /** Access this app holds now that its kind doesn't need. Read in memory, never kept. */
    fun beyondNeeds(context: Context, categoryId: String, pkg: String): List<Access> {
        val pm = context.packageManager
        val need = needs[categoryId] ?: return emptyList()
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

    /**
     * Faith flags (owner, 8 Dec). Named only for an app the reports named: of our list, Muslim Pro (Vice/Motherboard,
     * Nov 2020; company denial and end of data partnerships per Al Jazeera, 18 Nov 2020). Checked 9 Dec 2026.
     */
    val reported2020: Set<String> = setOf("com.bitsmedia.android.muslimpro")
    const val REPORTED_LINE = "In 2020, Vice/Motherboard reported that this app sent location data to a data broker that sold location data to US military customers through contractors. The company called the reports untrue and said it ended all its data partnerships."
    const val REPORTED_STEP = "Give it only a rough area, and only while you're using it: Settings › Apps › Muslim Pro › Permissions › Location."
    const val REPORTED_STEP_2 = "Prefer an app that works without your location: many let you choose your city by hand for prayer times."
    const val STREAMING_LINE = "Streamed recitations and readings come from a server each time, so it sees what you play, when, and your IP address. Downloading them for offline use, where the app offers it, keeps that on your device."

    fun scan(context: Context, ids: Set<String>): Map<String, List<SensitiveApp>> {
        val pm = context.packageManager
        return categories.filter { it.id in ids }.associate { c ->
            c.id to c.apps.filter { app ->
                runCatching { pm.getPackageInfo(app.pkg, PackageManager.PackageInfoFlags.of(0)); true }.getOrDefault(false)
            }
        }
    }
}
