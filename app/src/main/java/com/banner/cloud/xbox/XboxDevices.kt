package com.banner.cloud.xbox

import android.os.Build
import org.json.JSONObject

/**
 * What the app tells Xbox Cloud Gaming it is running on: the X-MS-Device-Info header, the play request's
 * osName and (for the named profiles) the User-Agent.
 *
 * The os names and device classes are the ones Microsoft's own web player knows (play.xbox.com, checked
 * 2026-12-08: windows, macOS, linux, chromeOS, android, iOS, iPadOS, androidTV, fireOS, kepler, tizen, webOS,
 * homeOS, volta, xboxOS, MetaHorizonOS; desktop, mobile, tablet, smarttv, vr). Its header carries
 * hw {make, model, platformType, sdkType}, os {name, ver, platform} with platform = the device class.
 * Model names and version numbers below are examples in the shape that player reads them; the service may
 * use only some of the fields.
 */
internal data class XboxDevice(
    val id: String,
    val label: String,
    val group: String,
    val osName: String,
    val deviceClass: String,
    val make: String,
    val model: String,
    val osVersion: String,
    val browserName: String,
    val browserVersion: String,
    /** Sent as the requests' User-Agent; null keeps the system's. */
    val userAgent: String?,
    val width: Int,
    val height: Int,
    val pixelRatio: Double,
    val clientAppId: String = "www.xbox.com",
    /** Auto: the header Better xCloud sends (only the os name changes, the rest says a Windows PC). */
    val legacy: Boolean = false,
) {
    fun info(): String = if (legacy) legacyInfo(osName) else JSONObject()
        .put("appInfo", JSONObject().put("env", appEnv(clientAppId)))
        .put("dev", JSONObject()
            .put("hw", JSONObject().put("make", make).put("model", model).put("platformType", deviceClass).put("sdkType", "web"))
            .put("os", JSONObject().put("name", osName).put("ver", osVersion).put("platform", deviceClass))
            .put("displayInfo", JSONObject().put("dimensions", JSONObject().put("widthInPixels", width).put("heightInPixels", height))
                .put("pixelDensity", JSONObject().put("dpiX", pixelRatio).put("dpiY", pixelRatio)))
            .put("browser", JSONObject().put("browserName", browserName).put("browserVersion", browserVersion)))
        .toString()

    /** One line for the player log. */
    val summary get() = "$label ($osName/$deviceClass)"

    companion object {
        private fun appEnv(clientAppId: String) = JSONObject().put("clientAppId", clientAppId).put("clientAppType", "browser")
            .put("clientAppVersion", "21.1.98").put("clientSdkVersion", "8.5.3").put("httpEnvironment", "prod").put("sdkInstallId", "")

        /** The header used before device types existed (Better xCloud's, network.ts generateMsDeviceInfo). */
        private fun legacyInfo(os: String) = JSONObject()
            .put("appInfo", JSONObject().put("env", appEnv("www.xbox.com")))
            .put("dev", JSONObject()
                .put("hw", JSONObject().put("make", "Microsoft").put("model", "unknown").put("sdktype", "web"))
                .put("os", JSONObject().put("name", os).put("ver", "22631.2715").put("platform", "desktop"))
                .put("displayInfo", JSONObject().put("dimensions", JSONObject().put("widthInPixels", 1920).put("heightInPixels", 1080))
                    .put("pixelDensity", JSONObject().put("dpiX", 2).put("dpiY", 2)))
                .put("browser", JSONObject().put("browserName", "chrome").put("browserVersion", "119.0")))
            .toString()
    }
}

internal object XboxDevices {
    /** Microsoft's os names (play.xbox.com device information enum). */
    val OS_NAMES = listOf("windows", "macOS", "linux", "chromeOS", "android", "iOS", "iPadOS", "androidTV", "fireOS",
        "kepler", "tizen", "webOS", "homeOS", "volta", "xboxOS", "MetaHorizonOS")

    /** Microsoft's device classes (sent as platformType and os platform). */
    val CLASSES = listOf("desktop", "mobile", "tablet", "smarttv", "vr")

    /** Auto: the os name follows the Resolution setting (Better xCloud's mapping), as before. */
    fun legacy(os: String) = XboxDevice("auto", "Auto ($os)", "Auto", os, "desktop", "Microsoft", "unknown", "22631.2715",
        "chrome", "119.0", null, 1920, 1080, 2.0, legacy = true)

    private const val CHROME = "140.0.0.0"
    private const val WIN_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/$CHROME Safari/537.36"
    private const val TIZEN_UA = "Mozilla/5.0 (SMART-TV; LINUX; Tizen 8.0) AppleWebKit/537.36 (KHTML, like Gecko) 108.0.5359.1/8.0 TV Safari/537.36"
    private const val WEBOS_UA = "Mozilla/5.0 (Web0S; Linux/SmartTV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/108.0.0.0 Safari/537.36 WebAppManager"

    private fun androidTvUa(model: String) =
        "Mozilla/5.0 (Linux; Android 14; $model Build/UTT3.240625.001; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/$CHROME Safari/537.36"

    private fun androidUa(release: String, model: String, extra: String = "") =
        "Mozilla/5.0 (Linux; Android $release; $model) AppleWebKit/537.36 (KHTML, like Gecko) ${extra}Chrome/$CHROME Mobile Safari/537.36"

    /** This phone or handheld as itself (its real maker and model). */
    private fun thisDevice(): XboxDevice {
        val make = ascii(Build.MANUFACTURER).ifBlank { "unknown" }
        val model = ascii(Build.MODEL).ifBlank { "unknown" }
        val release = ascii(Build.VERSION.RELEASE).ifBlank { "14" }
        return XboxDevice("android_this", "This device ($make $model)", "Phone & tablet", "android", "mobile", make, model, release,
            "chrome", CHROME, androidUa(release, model), 412, 915, 2.625)
    }

    val PROFILES: List<XboxDevice> by lazy { listOf(
        // PC
        XboxDevice("windows_chrome", "Windows PC (Chrome)", "PC", "windows", "desktop", "unknown", "unknown", "15.0.0",
            "chrome", CHROME, WIN_UA, 1920, 1080, 1.0),
        XboxDevice("windows_edge", "Windows PC (Edge)", "PC", "windows", "desktop", "unknown", "unknown", "15.0.0",
            "edge", CHROME, "$WIN_UA Edg/$CHROME", 1920, 1080, 1.0),
        XboxDevice("windows_xbox_app", "Xbox app on Windows PC", "PC", "windows", "desktop", "unknown", "unknown", "15.0.0",
            "edge", CHROME, "$WIN_UA Edg/$CHROME", 1920, 1080, 1.0, clientAppId = "XboxPcAppCE"),
        XboxDevice("mac_safari", "Mac (Safari)", "PC", "macOS", "desktop", "Apple", "Macintosh", "10.15.7", "safari", "18.1",
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.1 Safari/605.1.15", 1512, 982, 2.0),
        XboxDevice("linux_chrome", "Linux PC / Steam Deck (Chrome)", "PC", "linux", "desktop", "unknown", "unknown", "", "chrome", CHROME,
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/$CHROME Safari/537.36", 1280, 800, 1.0),
        XboxDevice("chromebook", "Chromebook", "PC", "chromeOS", "desktop", "Google", "Chromebook", "14541.0.0", "chrome", CHROME,
            "Mozilla/5.0 (X11; CrOS x86_64 14541.0.0) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/$CHROME Safari/537.36", 1366, 768, 1.0),
        // Phone & tablet
        thisDevice(),
        XboxDevice("samsung_phone", "Samsung Galaxy phone", "Phone & tablet", "android", "mobile", "samsung", "SM-S938B", "15",
            "samsung internet", "28.0", androidUa("15", "SM-S938B", "SamsungBrowser/28.0 "), 412, 915, 3.5),
        XboxDevice("samsung_tablet", "Samsung Galaxy Tab", "Phone & tablet", "android", "tablet", "samsung", "SM-X920", "15",
            "samsung internet", "28.0", "Mozilla/5.0 (Linux; Android 15; SM-X920) AppleWebKit/537.36 (KHTML, like Gecko) SamsungBrowser/28.0 Chrome/$CHROME Safari/537.36", 1280, 800, 2.0),
        XboxDevice("android_tablet", "Android tablet", "Phone & tablet", "android", "tablet", "Google", "Pixel Tablet", "15", "chrome", CHROME,
            "Mozilla/5.0 (Linux; Android 15; Pixel Tablet) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/$CHROME Safari/537.36", 1280, 800, 2.0),
        XboxDevice("iphone", "iPhone", "Phone & tablet", "iOS", "mobile", "Apple", "iPhone", "18.1", "safari", "18.1",
            "Mozilla/5.0 (iPhone; CPU iPhone OS 18_1 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.1 Mobile/15E148 Safari/604.1", 393, 852, 3.0),
        XboxDevice("ipad", "iPad", "Phone & tablet", "iPadOS", "tablet", "Apple", "iPad", "18.1", "safari", "18.1",
            "Mozilla/5.0 (iPad; CPU OS 18_1 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.1 Mobile/15E148 Safari/604.1", 820, 1180, 2.0),
        // TV & streaming
        // Samsung: the model is "<model>_<firmware>_<model year>" and the app id is the player's host, as
        // Microsoft's player builds them on a Tizen TV (play.xbox.com, checked 2026-12-11). Firmware 1300+.
        XboxDevice("samsung_tv", "Samsung TV (Tizen)", "TV & streaming", "tizen", "smarttv", "Samsung",
            "QN65S95DAFXZA_T-PTMLDAKUC-1640.2_24", "8.0", "chrome", "108.0.5359.1/8.0", TIZEN_UA, 1920, 1080, 1.0,
            clientAppId = "play.xbox.com"),
        XboxDevice("samsung_monitor", "Samsung Smart Monitor (Tizen)", "TV & streaming", "tizen", "smarttv", "Samsung",
            "LS32DM801UNXZA_T-PTMDAKUC-1640.2_24", "8.0", "chrome", "108.0.5359.1/8.0", TIZEN_UA, 1920, 1080, 1.0,
            clientAppId = "play.xbox.com"),
        XboxDevice("tizen_other", "Other Tizen TV brands", "TV & streaming", "tizen", "smarttv", "Tizen", "Smart TV", "8.0",
            "chrome", "108.0.5359.1", TIZEN_UA, 1920, 1080, 1.0),
        XboxDevice("lg_tv", "LG TV (webOS)", "TV & streaming", "webOS", "smarttv", "LG", "webOS TV", "9.0",
            "chrome", "108.0.0.0", WEBOS_UA, 1920, 1080, 1.0),
        XboxDevice("webos_other", "Other webOS TV brands", "TV & streaming", "webOS", "smarttv", "webOS", "webOS TV", "9.0",
            "chrome", "108.0.0.0", WEBOS_UA, 1920, 1080, 1.0),
        XboxDevice("hisense_tv", "Hisense TV (VIDAA)", "TV & streaming", "homeOS", "smarttv", "Hisense", "VIDAA-TV", "VIDAA/7.0",
            "chrome", "108.0.0.0", "Mozilla/5.0 (Linux; VIDAA/7.0; Model/VIDAA-TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/108.0.0.0 Safari/537.36 SmartTV", 1920, 1080, 1.0),
        XboxDevice("google_tv", "Google TV / Android TV", "TV & streaming", "androidTV", "smarttv", "Google", "Google TV Streamer", "14",
            "chrome", CHROME, androidTvUa("Google TV Streamer"), 1920, 1080, 1.0),
        XboxDevice("sony_tv", "Sony Bravia (Google TV)", "TV & streaming", "androidTV", "smarttv", "Sony", "BRAVIA 4K VH22", "12",
            "chrome", CHROME, androidTvUa("BRAVIA 4K VH22"), 1920, 1080, 1.0),
        XboxDevice("tcl_tv", "TCL TV (Google TV)", "TV & streaming", "androidTV", "smarttv", "TCL", "Smart TV Pro", "12",
            "chrome", CHROME, androidTvUa("Smart TV Pro"), 1920, 1080, 1.0),
        XboxDevice("shield_tv", "NVIDIA Shield TV", "TV & streaming", "androidTV", "smarttv", "NVIDIA", "SHIELD Android TV", "11",
            "chrome", CHROME, androidTvUa("SHIELD Android TV"), 1920, 1080, 1.0),
        XboxDevice("fire_tv", "Amazon Fire TV (Fire OS)", "TV & streaming", "fireOS", "smarttv", "Amazon", "AFTKRT", "8",
            "chrome", CHROME, "Mozilla/5.0 (Linux; Android 11; AFTKRT Build/RS8101.1849N; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/$CHROME Mobile Safari/537.36", 1920, 1080, 1.0),
        XboxDevice("fire_tv_vega", "Amazon Fire TV (Vega OS)", "TV & streaming", "kepler", "smarttv", "Amazon", "AFTCL001", "1.1",
            "chrome", CHROME, "Mozilla/5.0 (Linux; Kepler 1.1; AFTCL001 wv) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/$CHROME Safari/537.36", 1920, 1080, 1.0),
        XboxDevice("onn_tv", "Walmart onn. TV (VOLTA)", "TV & streaming", "volta", "smarttv", "ONN", "ONN-VOLTA-TV", "1.0",
            "chrome", "120.0.0.0", "Mozilla/5.0 ONN-VOLTA-TV Linux SmartTV VOLTA/1.0 AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36", 1920, 1080, 1.0),
        // Other
        XboxDevice("meta_quest", "Meta Quest (Horizon OS)", "Other", "MetaHorizonOS", "vr", "Meta", "Quest 3", "74",
            "chrome", "134.0.0.0", "Mozilla/5.0 (X11; Linux x86_64; Quest 3) AppleWebKit/537.36 (KHTML, like Gecko) OculusBrowser/37.0.0.0 SamsungBrowser/4.0 Chrome/134.0.0.0 VR Safari/537.36", 1280, 720, 1.0),
        XboxDevice("xbox_console", "Xbox console (Edge browser)", "Other", "xboxOS", "desktop", "Microsoft", "Xbox Series X", "10.0.26100",
            "edge", CHROME, "Mozilla/5.0 (Windows NT 10.0; Win64; x64; Xbox; Xbox Series X) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/$CHROME Safari/537.36 Edg/$CHROME", 1920, 1080, 1.0),
    ) }

    /** Setting values: auto, a profile id, or custom. */
    val IDS: Set<String> by lazy { setOf("auto", "custom") + PROFILES.map { it.id } }

    /** The picker's rows in order: Auto, the groups, Custom. */
    val CHOICES: List<Pair<String, String>> by lazy {
        listOf("auto" to "Auto (follows Resolution)") + PROFILES.map { it.id to it.label } + ("custom" to "Custom")
    }

    fun groupOf(id: String): String = when (id) { "auto" -> "Auto"; "custom" -> "Custom"; else -> PROFILES.firstOrNull { it.id == id }?.group ?: "" }

    fun resolve(settings: XboxCloudSettings): XboxDevice = when (settings.deviceType) {
        "auto" -> legacy(settings.resolutionOsName)
        "custom" -> custom(settings)
        else -> PROFILES.firstOrNull { it.id == settings.deviceType } ?: legacy(settings.resolutionOsName)
    }

    /** A device built from the Custom fields; the rest (browser, screen) follows the nearest named profile. */
    private fun custom(s: XboxCloudSettings): XboxDevice {
        val base = PROFILES.firstOrNull { it.osName == s.customOs && it.deviceClass == s.customClass }
            ?: PROFILES.firstOrNull { it.osName == s.customOs } ?: PROFILES.first()
        return base.copy(id = "custom", label = "Custom", group = "Custom", osName = s.customOs, deviceClass = s.customClass,
            make = s.customMake.ifBlank { "unknown" }, model = s.customModel.ifBlank { "unknown" },
            osVersion = s.customOsVersion.ifBlank { base.osVersion })
    }

    /** Header-safe text: printable ASCII only. */
    fun ascii(text: String?, max: Int = 60): String = text.orEmpty().filter { it in ' '..'~' }.trim().take(max)
}
