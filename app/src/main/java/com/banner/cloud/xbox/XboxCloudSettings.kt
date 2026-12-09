package com.banner.cloud.xbox

import android.content.Context
import androidx.preference.PreferenceManager
import com.banner.cloud.compat.KeyValueSet
import org.json.JSONObject

/**
 * Xbox Cloud Gaming player settings (global). Stream-start settings (resolution, region, language, codec,
 * bitrate, stop quality drops) apply to the next stream; picture effects, stats, volume and rumble also
 * change live from the in-player menu. Picture effects share the Wine games' screen-effect profiles
 * ("screen_effect_profiles": brightness, contrast, gamma, FXAA, CRT, Toon, NTSC; the stream-only values ride
 * along as extra keys).
 */
data class XboxCloudSettings(
    val resolution: String = "1080p",      // 720p | 1080p | 1080p_hq (Auto device type only)
    val deviceType: String = "auto",        // auto (os name from Resolution) | a XboxDevices profile id | custom
    val customOs: String = "tizen",         // Custom device type: one of XboxDevices.OS_NAMES
    val customClass: String = "smarttv",    // Custom: one of XboxDevices.CLASSES
    val customMake: String = "Samsung",
    val customModel: String = "",
    val customOsVersion: String = "",
    val region: String = "",                // "" = Microsoft's choice, else a region name
    val bypassRegion: String = "off",       // off | br | jp | kr | pl | us: cloud sign-in as that country (Better xCloud's bypass)
    val consoleFallback: Boolean = true,     // if a title is refused (DeviceTypeNotAllowed), retry on Microsoft's other cloud services (console first; e.g. GTA VI)
    val cloudService: String = "auto",       // auto = the regular service (xgpuweb), else one of XboxCloudSession.SERVICES for every stream
    val language: String = "",              // "" = the device's language
    val codec: String = "default",          // default | high | normal | low
    val bitrateMbps: Int = 0,               // 0 = no cap
    val preventDrops: Boolean = false,
    val statsLevel: Int = 0,                // performance overlay: 0 off, 1 fps, 2 basic, 3 detailed, 4 full
    val statsLayout: String = "horizontal", // horizontal | vertical
    val statsPosition: String = "tr",       // overlay corner: tl | tr | bl | br
    val statsSize: Int = 12,                // overlay text, 9..20 sp
    val statsOpacity: Int = 55,             // overlay background, 0..90 %
    val statsColors: Boolean = true,        // colour fps, ping and loss by how good they are
    val videoFit: String = "fit",           // native engine: fit (letterbox) | stretch | fill (crop)
    val coop: Boolean = false,              // native: each controller is its own player (up to 4)
    val swapAB: Boolean = false,            // native: A and B swapped (Nintendo-style pads)
    val swapXY: Boolean = false,
    val remap: String = "",                 // native: extra button remaps, "from=to" report bits, comma-separated
    val deadzone: Int = 8,                  // native: stick deadzone, 0..30 %
    val invertRightY: Boolean = false,      // native: inverted look
    val pollMs: Int = 16,                   // native: controller report heartbeat, 4 | 8 | 16 ms
    val touchControls: String = "auto",     // native: on-screen controller: auto | on | off
    val touchOpacity: Int = 60,             // 10..100 %
    val mkbMode: String = "off",            // native: mouse and keyboard: off | controller (emulated pad) | native (games that support it)
    val mouseSensitivity: Int = 100,        // 20..300 %
    val micOn: Boolean = false,             // native: voice chat microphone
    val volume: Int = 100,                  // 100..300 %
    val rumble: Int = 100,                  // 0..100 %
    val maxFps: Int = 0,                    // 0 = every frame
    val brightness: Int = 0,                // -50..50 (Wine screen-effect units)
    val contrast: Int = 0,                  // -100..100
    val gamma: Float = 1f,                  // 0.5..3
    val saturation: Int = 100,              // 0..200 %
    val sharpen: Int = 0,                   // 0..10
    val sharpenMode: String = "cas",        // cas | usm
    val deband: Int = 0,                    // 0..8
    val fxaa: Boolean = false,
    val toon: Boolean = false,
    val crt: Boolean = false,
    val ntsc: Boolean = false,
    val profile: String = "",               // the screen-effect profile last applied ("" = none)
    val playerEngine: String = "native",    // web | native (WebRTC library + Vulkan compositor, frame generation)
    val frameGen: String = "winfg",         // native engine: off | winfg (2x) | wfg / wfg3 / wfg4 (2x/3x/4x) | lsfg | lsfg3 | lsfg4 (needs the imported Lossless.dll)
    val fpsLimit: Int = 0,                  // native engine target: 0 = the screen's rate, else 30/45/60/120/144/165
    val fpsCustomOn: Boolean = false,       // use fpsCustom instead of the presets
    val fpsCustom: Int = 60,                // 10..165
    val instantInput: Boolean = true,       // native: send controller changes at once (else every 16 ms)
    val smallBuffer: Boolean = false,       // native: WebRTC shows frames as soon as decoded (no playout delay)
    val fastDecoder: Boolean = true,        // native: the hardware decoder's low-latency mode
    val zeroCopy: Boolean = false,          // native, frame generation off: decode straight onto the screen
) {
    /** The native engine's frame-rate target (0 = the screen's own rate). */
    val fpsTarget get() = if (fpsCustomOn) fpsCustom else fpsLimit

    /** Auto device type: the os name that makes the service pick this resolution (Better xCloud's mapping). */
    val resolutionOsName get() = when (resolution) { "720p" -> "android"; "1080p_hq" -> "tizen"; else -> "windows" }

    /** What the streams say they run on (X-MS-Device-Info, play osName, User-Agent). */
    internal val device: XboxDevice get() = XboxDevices.resolve(this)

    fun toJson(): String = JSONObject()
        .put("resolution", resolution).put("deviceType", deviceType).put("customOs", customOs).put("customClass", customClass)
        .put("customMake", customMake).put("customModel", customModel).put("customOsVersion", customOsVersion).put("region", region).put("bypassRegion", bypassRegion).put("consoleFallback", consoleFallback).put("cloudService", cloudService).put("language", language).put("codec", codec)
        .put("bitrateMbps", bitrateMbps).put("preventDrops", preventDrops).put("statsLevel", statsLevel).put("statsLayout", statsLayout).put("statsPosition", statsPosition).put("statsSize", statsSize)
        .put("statsOpacity", statsOpacity).put("statsColors", statsColors).put("videoFit", videoFit)
        .put("coop", coop).put("swapAB", swapAB).put("swapXY", swapXY).put("remap", remap).put("deadzone", deadzone)
        .put("invertRightY", invertRightY).put("pollMs", pollMs).put("touchControls", touchControls).put("touchOpacity", touchOpacity)
        .put("mkbMode", mkbMode).put("mouseSensitivity", mouseSensitivity).put("micOn", micOn).put("volume", volume)
        .put("rumble", rumble).put("maxFps", maxFps).put("brightness", brightness).put("contrast", contrast)
        .put("gamma", gamma.toDouble()).put("saturation", saturation).put("sharpen", sharpen).put("sharpenMode", sharpenMode)
        .put("deband", deband).put("fxaa", fxaa).put("toon", toon).put("crt", crt).put("ntsc", ntsc).put("profile", profile)
        .put("playerEngine", playerEngine).put("frameGen", frameGen)
        .put("fpsLimit", fpsLimit).put("fpsCustomOn", fpsCustomOn).put("fpsCustom", fpsCustom)
        .put("instantInput", instantInput).put("smallBuffer", smallBuffer).put("fastDecoder", fastDecoder).put("zeroCopy", zeroCopy)
        .toString()

    /** The picture-effect part, in the Wine profile format (KeyValueSet). */
    fun effectsKeyValues(): String = "brightness=$brightness,contrast=$contrast,gamma=$gamma,fxaa=$fxaa,crt_shader=$crt," +
        "toon_shader=$toon,ntsc_effect=$ntsc,saturation=$saturation,sharpen=$sharpen,sharpen_mode=$sharpenMode,deband=$deband"

    fun withEffects(values: KeyValueSet, name: String) = copy(
        brightness = values.getFloat("brightness", 0f).toInt().coerceIn(-50, 50),
        contrast = values.getFloat("contrast", 0f).toInt().coerceIn(-100, 100),
        gamma = values.getFloat("gamma", 1f).coerceIn(0.5f, 3f),
        fxaa = values.getBoolean("fxaa", false), crt = values.getBoolean("crt_shader", false),
        toon = values.getBoolean("toon_shader", false), ntsc = values.getBoolean("ntsc_effect", false),
        saturation = values.getFloat("saturation", 100f).toInt().coerceIn(0, 200),
        sharpen = values.getFloat("sharpen", 0f).toInt().coerceIn(0, 10),
        sharpenMode = values.get("sharpen_mode").takeIf { it == "usm" } ?: "cas",
        deband = values.getFloat("deband", 0f).toInt().coerceIn(0, 8),
        profile = name,
    )

    fun withoutEffects() = copy(brightness = 0, contrast = 0, gamma = 1f, saturation = 100, sharpen = 0, sharpenMode = "cas",
        deband = 0, fxaa = false, toon = false, crt = false, ntsc = false, profile = "")

    companion object {
        private const val PREFS = "xbox_cloud"
        private const val KEY = "settings"
        private const val WINE_PROFILES = "screen_effect_profiles"

        fun load(context: Context): XboxCloudSettings = runCatching {
            val json = JSONObject(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null) ?: return XboxCloudSettings())
            val d = XboxCloudSettings()
            XboxCloudSettings(
                resolution = json.optString("resolution", d.resolution).takeIf { it in setOf("720p", "1080p", "1080p_hq") } ?: d.resolution,
                deviceType = json.optString("deviceType", d.deviceType).takeIf { it in XboxDevices.IDS } ?: d.deviceType,
                customOs = json.optString("customOs", d.customOs).takeIf { it in XboxDevices.OS_NAMES } ?: d.customOs,
                customClass = json.optString("customClass", d.customClass).takeIf { it in XboxDevices.CLASSES } ?: d.customClass,
                customMake = XboxDevices.ascii(json.optString("customMake", d.customMake)),
                customModel = XboxDevices.ascii(json.optString("customModel", d.customModel)),
                customOsVersion = XboxDevices.ascii(json.optString("customOsVersion", d.customOsVersion), 30),
                region = json.optString("region", d.region),
                bypassRegion = json.optString("bypassRegion", d.bypassRegion).takeIf { it in BYPASS_IPS.keys } ?: "off",
                consoleFallback = json.optBoolean("consoleFallback", d.consoleFallback), language = json.optString("language", d.language),
                cloudService = json.optString("cloudService", d.cloudService).takeIf { id -> XboxCloudSession.SERVICES.any { it.first == id } } ?: "auto",
                codec = json.optString("codec", d.codec).takeIf { it in setOf("default", "high", "normal", "low") } ?: d.codec,
                bitrateMbps = json.optInt("bitrateMbps", d.bitrateMbps).coerceIn(0, 100),
                preventDrops = json.optBoolean("preventDrops", d.preventDrops), statsLevel = json.optInt("statsLevel", if (json.optBoolean("stats")) 3 else 0).coerceIn(0, 4),
                statsLayout = json.optString("statsLayout", d.statsLayout).takeIf { it == "vertical" } ?: "horizontal",
                statsPosition = json.optString("statsPosition", d.statsPosition).takeIf { it in setOf("tl", "tr", "bl", "br") } ?: d.statsPosition,
                statsSize = json.optInt("statsSize", d.statsSize).coerceIn(9, 20), statsOpacity = json.optInt("statsOpacity", d.statsOpacity).coerceIn(0, 90),
                statsColors = json.optBoolean("statsColors", d.statsColors),
                videoFit = json.optString("videoFit", d.videoFit).takeIf { it in setOf("fit", "stretch", "fill") } ?: d.videoFit,
                coop = json.optBoolean("coop", d.coop), swapAB = json.optBoolean("swapAB", d.swapAB), swapXY = json.optBoolean("swapXY", d.swapXY),
                remap = json.optString("remap", d.remap).take(200), deadzone = json.optInt("deadzone", d.deadzone).coerceIn(0, 30),
                invertRightY = json.optBoolean("invertRightY", d.invertRightY),
                pollMs = json.optInt("pollMs", d.pollMs).takeIf { it in setOf(4, 8, 16) } ?: d.pollMs,
                touchControls = json.optString("touchControls", d.touchControls).takeIf { it in setOf("auto", "on", "off") } ?: d.touchControls,
                touchOpacity = json.optInt("touchOpacity", d.touchOpacity).coerceIn(10, 100),
                mkbMode = json.optString("mkbMode", d.mkbMode).takeIf { it in setOf("off", "controller", "native") } ?: d.mkbMode,
                mouseSensitivity = json.optInt("mouseSensitivity", d.mouseSensitivity).coerceIn(20, 300),
                micOn = json.optBoolean("micOn", d.micOn),
                volume = json.optInt("volume", d.volume).coerceIn(100, 300), rumble = json.optInt("rumble", d.rumble).coerceIn(0, 100),
                maxFps = 0,   // the frame-rate cap was removed (11-18): every frame
                brightness = json.optInt("brightness", d.brightness).coerceIn(-50, 50), contrast = json.optInt("contrast", d.contrast).coerceIn(-100, 100),
                gamma = json.optDouble("gamma", 1.0).toFloat().coerceIn(0.5f, 3f), saturation = json.optInt("saturation", d.saturation).coerceIn(0, 200),
                sharpen = json.optInt("sharpen", d.sharpen).coerceIn(0, 10),
                sharpenMode = json.optString("sharpenMode", d.sharpenMode).takeIf { it == "usm" } ?: "cas",
                deband = json.optInt("deband", d.deband).coerceIn(0, 8),
                fxaa = json.optBoolean("fxaa"), toon = json.optBoolean("toon"), crt = json.optBoolean("crt"), ntsc = json.optBoolean("ntsc"),
                profile = json.optString("profile", ""),
                playerEngine = json.optString("playerEngine", d.playerEngine).takeIf { it == "native" } ?: "web",
                // Offered: Off, Win-FG 2x, WFG 2x (11-18); older picks map to the nearest of those.
                frameGen = when (val fg = json.optString("frameGen", d.frameGen)) { "off", "winfg", "wfg" -> fg; "wfg3", "wfg4" -> "wfg"; else -> d.frameGen },
                // The frame-rate target and custom rate were removed (11-18): the screen's own rate.
                fpsLimit = 0,
                fpsCustomOn = false,
                fpsCustom = json.optInt("fpsCustom", d.fpsCustom).coerceIn(10, 165),
                instantInput = json.optBoolean("instantInput", d.instantInput), smallBuffer = json.optBoolean("smallBuffer", d.smallBuffer),
                fastDecoder = json.optBoolean("fastDecoder", d.fastDecoder), zeroCopy = json.optBoolean("zeroCopy", d.zeroCopy),
            )
        }.getOrDefault(XboxCloudSettings())

        fun save(context: Context, settings: XboxCloudSettings) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, settings.toJson()).apply()
        }

        /** The Wine games' screen-effect profiles: name -> settings. */
        fun wineProfiles(context: Context): Map<String, KeyValueSet> =
            PreferenceManager.getDefaultSharedPreferences(context).getStringSet(WINE_PROFILES, emptySet()).orEmpty()
                .mapNotNull { entry -> entry.substringBefore(':').takeIf { it.isNotBlank() }?.let { it to KeyValueSet(entry.substringAfter(':', "")) } }
                .sortedBy { it.first.lowercase() }.toMap()

        /** Saves the current picture effects as a screen-effect profile (shared with the Wine games). */
        fun saveWineProfile(context: Context, name: String, settings: XboxCloudSettings) {
            val prefs = PreferenceManager.getDefaultSharedPreferences(context)
            val profiles = LinkedHashSet(prefs.getStringSet(WINE_PROFILES, emptySet()).orEmpty())
            profiles.removeAll { it.substringBefore(':') == name }
            profiles.add("$name:${settings.effectsKeyValues()}")
            prefs.edit().putStringSet(WINE_PROFILES, profiles).apply()
        }

        /**
         * Region bypass: the cloud sign-in presents an address in this country (X-Forwarded-For), so Microsoft
         * offers that country's service and servers. Countries and addresses from redphx's Better xCloud
         * (src/enums/bypass-servers.ts, MIT).
         */
        val BYPASS_IPS = mapOf("br" to "169.150.198.66", "jp" to "138.199.21.239", "kr" to "121.125.60.151",
            "pl" to "45.134.212.66", "us" to "143.244.47.65")
        /**
         * True when the screen is 16:9 (like the stream): Fit, Stretch and Fill all look the same there, so the
         * screen-fit setting is hidden.
         */
        fun screenIs16x9(context: Context): Boolean = runCatching {
            val wm = context.getSystemService(android.view.WindowManager::class.java)
            val (w, h) = if (android.os.Build.VERSION.SDK_INT >= 30) wm.maximumWindowMetrics.bounds.let { it.width() to it.height() }
                else android.util.DisplayMetrics().also { @Suppress("DEPRECATION") wm.defaultDisplay.getRealMetrics(it) }.let { it.widthPixels to it.heightPixels }
            val ratio = maxOf(w, h).toFloat() / minOf(w, h).coerceAtLeast(1)
            Math.abs(ratio - 16f / 9f) < 0.02f
        }.getOrDefault(false)

        val BYPASS_NAMES = listOf("off" to "Off", "br" to "Brazil", "jp" to "Japan", "kr" to "Korea", "pl" to "Poland", "us" to "United States")

        val LANGUAGES = listOf("" to "Device language", "en-US" to "English (US)", "en-GB" to "English (UK)", "de-DE" to "Deutsch",
            "es-ES" to "Español (España)", "es-MX" to "Español (México)", "fr-FR" to "Français", "it-IT" to "Italiano",
            "ja-JP" to "日本語", "ko-KR" to "한국어", "nl-NL" to "Nederlands", "pl-PL" to "Polski", "pt-BR" to "Português (Brasil)",
            "pt-PT" to "Português (Portugal)", "ru-RU" to "Русский", "sv-SE" to "Svenska", "tr-TR" to "Türkçe", "zh-CN" to "中文 (简体)",
            "zh-TW" to "中文 (繁體)")
    }
}
