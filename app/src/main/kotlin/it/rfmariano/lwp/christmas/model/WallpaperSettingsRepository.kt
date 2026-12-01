package it.rfmariano.lwp.christmas.model

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WallpaperSettingsRepository private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readFromPrefs())
    val settings: StateFlow<WallpaperSettings> = _settings.asStateFlow()

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        _settings.value = readFromPrefs()
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun update(transform: (WallpaperSettings) -> WallpaperSettings) {
        val updated = transform(_settings.value)
        writeToPrefs(updated)
        _settings.value = updated
    }

    fun restoreDefaults() {
        val defaults = WallpaperSettings()
        prefs.edit().clear().apply()
        writeToPrefs(defaults)
        _settings.value = defaults
    }

    private fun readFromPrefs(): WallpaperSettings {
        val defaults = WallpaperSettings()
        val scenesRaw = prefs.getStringSet(KEY_ENABLED_SCENES, null)
        val enabledScenes = scenesRaw
            ?.mapNotNull { id -> SceneType.entries.firstOrNull { it.id == id } }
            ?.toSet()
            ?.takeIf { it.isNotEmpty() }
            ?: defaults.enabledScenes

        val camsRaw = prefs.getStringSet(KEY_TREE_CAMERAS, null)
        val enabledCameras = camsRaw
            ?.mapNotNull { id -> TreeCameraMode.entries.firstOrNull { it.id == id } }
            ?.toSet()
            ?.takeIf { it.isNotEmpty() }
            ?: defaults.enabledTreeCameras

        return WallpaperSettings(
            enabledScenes = enabledScenes,
            sceneColor = SceneColorPreset.fromCode(prefs.getInt(KEY_SCENE_COLOR, defaults.sceneColor.code)),
            colorSweepSpeed = ColorSweepSpeed.fromSpeed(prefs.getFloat(KEY_COLOR_SWEEP_SPEED, defaults.colorSweepSpeed.speed)),
            colorSaturation = prefs.getFloat(KEY_COLOR_SATURATION, defaults.colorSaturation).coerceIn(0.3f, 1.6f),
            spotlightType = SpotlightType.fromCode(prefs.getInt(KEY_SPOTLIGHT_TYPE, defaults.spotlightType.code)),
            spotlightBrightness = prefs.getFloat(KEY_SPOTLIGHT_BRIGHTNESS, defaults.spotlightBrightness).coerceIn(0f, 1f),
            sceneSwitchSpeed = SceneSwitchSpeed.fromSeconds(prefs.getInt(KEY_SCENE_SWITCH_SPEED, defaults.sceneSwitchSpeed.seconds)),
            snowSpeed = SnowSpeed.fromCode(prefs.getInt(KEY_SNOW_SPEED, defaults.snowSpeed.code)),
            treeStyle = TreeStyle.fromCode(prefs.getInt(KEY_TREE_STYLE, defaults.treeStyle.code)),
            enabledTreeCameras = enabledCameras,
            showTreeLights = prefs.getBoolean(KEY_SHOW_TREE_LIGHTS, defaults.showTreeLights),
            treeLightsColor = TreeLightsColor.fromCode(prefs.getInt(KEY_TREE_LIGHTS_COLOR, defaults.treeLightsColor.code)),
            showSanta = prefs.getBoolean(KEY_SHOW_SANTA, defaults.showSanta),
            daysOnly = prefs.getBoolean(KEY_DAYS_ONLY, defaults.daysOnly),
            countdownEvent = CountdownEvent.fromCode(prefs.getInt(KEY_COUNTDOWN_EVENT, defaults.countdownEvent.code)),
            countdownTitle = CountdownTitle.fromCode(prefs.getInt(KEY_COUNTDOWN_TITLE, defaults.countdownTitle.code)),
            customCountdownTitle = prefs.getString(KEY_CUSTOM_COUNTDOWN_TITLE, defaults.customCountdownTitle)
                ?: defaults.customCountdownTitle,
            customCountdownEpochDay = prefs.getLong(KEY_CUSTOM_COUNTDOWN_DAY, defaults.customCountdownEpochDay),
            countdownVerticalPosition = prefs.getFloat(KEY_COUNTDOWN_VPOS, defaults.countdownVerticalPosition).coerceIn(-0.4f, 0.4f),
            countdownZoom = prefs.getFloat(KEY_COUNTDOWN_ZOOM, defaults.countdownZoom).coerceIn(0.65f, 1.45f),
            countdownCameraMotion = prefs.getBoolean(KEY_COUNTDOWN_CAM_MOTION, defaults.countdownCameraMotion),
            showDateOnClock = prefs.getBoolean(KEY_SHOW_DATE_CLOCK, defaults.showDateOnClock),
            clockCameraMotion = prefs.getBoolean(KEY_CLOCK_CAM_MOTION, defaults.clockCameraMotion),
            snowDensity = SnowDensity.fromCode(prefs.getInt(KEY_SNOW_DENSITY, defaults.snowDensity.code)),
            skyColor = SkyColor.fromCode(prefs.getInt(KEY_SKY_COLOR, defaults.skyColor.code)),
            graphicsPreset = GraphicsPreset.fromCode(prefs.getInt(KEY_GRAPHICS_PRESET, defaults.graphicsPreset.code)),
            fpsLimit = FpsLimit.fromFps(prefs.getInt(KEY_FPS_LIMIT, defaults.fpsLimit.fps)),
            detailLevel = DetailLevel.fromCode(prefs.getInt(KEY_DETAIL_LEVEL, defaults.detailLevel.code)),
            particleDensity = prefs.getFloat(KEY_PARTICLE_DENSITY, defaults.particleDensity).coerceIn(MIN_PARTICLE_DENSITY, MAX_PARTICLE_DENSITY),
            renderQuality = RenderQuality.fromCode(prefs.getInt(KEY_RENDER_QUALITY, defaults.renderQuality.code)),
        )
    }

    private fun writeToPrefs(s: WallpaperSettings) {
        prefs.edit()
            .putStringSet(KEY_ENABLED_SCENES, s.enabledScenes.map { it.id }.toSet())
            .putInt(KEY_SCENE_COLOR, s.sceneColor.code)
            .putFloat(KEY_COLOR_SWEEP_SPEED, s.colorSweepSpeed.speed)
            .putFloat(KEY_COLOR_SATURATION, s.colorSaturation)
            .putInt(KEY_SPOTLIGHT_TYPE, s.spotlightType.code)
            .putFloat(KEY_SPOTLIGHT_BRIGHTNESS, s.spotlightBrightness)
            .putInt(KEY_SCENE_SWITCH_SPEED, s.sceneSwitchSpeed.seconds)
            .putInt(KEY_SNOW_SPEED, s.snowSpeed.code)
            .putInt(KEY_TREE_STYLE, s.treeStyle.code)
            .putStringSet(KEY_TREE_CAMERAS, s.enabledTreeCameras.map { it.id }.toSet())
            .putBoolean(KEY_SHOW_TREE_LIGHTS, s.showTreeLights)
            .putInt(KEY_TREE_LIGHTS_COLOR, s.treeLightsColor.code)
            .putBoolean(KEY_SHOW_SANTA, s.showSanta)
            .putBoolean(KEY_DAYS_ONLY, s.daysOnly)
            .putInt(KEY_COUNTDOWN_EVENT, s.countdownEvent.code)
            .putInt(KEY_COUNTDOWN_TITLE, s.countdownTitle.code)
            .putString(KEY_CUSTOM_COUNTDOWN_TITLE, s.customCountdownTitle)
            .putLong(KEY_CUSTOM_COUNTDOWN_DAY, s.customCountdownEpochDay)
            .putFloat(KEY_COUNTDOWN_VPOS, s.countdownVerticalPosition)
            .putFloat(KEY_COUNTDOWN_ZOOM, s.countdownZoom)
            .putBoolean(KEY_COUNTDOWN_CAM_MOTION, s.countdownCameraMotion)
            .putBoolean(KEY_SHOW_DATE_CLOCK, s.showDateOnClock)
            .putBoolean(KEY_CLOCK_CAM_MOTION, s.clockCameraMotion)
            .putInt(KEY_SNOW_DENSITY, s.snowDensity.code)
            .putInt(KEY_SKY_COLOR, s.skyColor.code)
            .putInt(KEY_GRAPHICS_PRESET, s.graphicsPreset.code)
            .putInt(KEY_FPS_LIMIT, s.fpsLimit.fps)
            .putInt(KEY_DETAIL_LEVEL, s.detailLevel.code)
            .putFloat(KEY_PARTICLE_DENSITY, s.particleDensity.coerceIn(MIN_PARTICLE_DENSITY, MAX_PARTICLE_DENSITY))
            .putInt(KEY_RENDER_QUALITY, s.renderQuality.code)
            .apply()
    }

    companion object {
        const val MIN_PARTICLE_DENSITY = 0.25f
        const val MAX_PARTICLE_DENSITY = 2.0f

        private const val PREFS_NAME = "christmas_lwp_prefs"
        private const val KEY_ENABLED_SCENES = "enabled_scenes"
        private const val KEY_SCENE_COLOR = "scene_color"
        private const val KEY_COLOR_SWEEP_SPEED = "color_sweep_speed"
        private const val KEY_COLOR_SATURATION = "color_saturation"
        private const val KEY_SPOTLIGHT_TYPE = "spotlight_type"
        private const val KEY_SPOTLIGHT_BRIGHTNESS = "spotlight_brightness"
        private const val KEY_SCENE_SWITCH_SPEED = "scene_switch_speed"
        private const val KEY_SNOW_SPEED = "snow_speed"
        private const val KEY_TREE_STYLE = "tree_style"
        private const val KEY_TREE_CAMERAS = "tree_cameras"
        private const val KEY_SHOW_TREE_LIGHTS = "show_tree_lights"
        private const val KEY_TREE_LIGHTS_COLOR = "tree_lights_color"
        private const val KEY_SHOW_SANTA = "show_santa"
        private const val KEY_DAYS_ONLY = "days_only"
        private const val KEY_COUNTDOWN_EVENT = "countdown_event"
        private const val KEY_COUNTDOWN_TITLE = "countdown_title"
        private const val KEY_CUSTOM_COUNTDOWN_TITLE = "custom_countdown_title"
        private const val KEY_CUSTOM_COUNTDOWN_DAY = "custom_countdown_day"
        private const val KEY_COUNTDOWN_VPOS = "countdown_vpos"
        private const val KEY_COUNTDOWN_ZOOM = "countdown_zoom"
        private const val KEY_COUNTDOWN_CAM_MOTION = "countdown_cam_motion"
        private const val KEY_SHOW_DATE_CLOCK = "show_date_clock"
        private const val KEY_CLOCK_CAM_MOTION = "clock_cam_motion"
        private const val KEY_SNOW_DENSITY = "snow_density"
        private const val KEY_SKY_COLOR = "sky_color"
        private const val KEY_GRAPHICS_PRESET = "graphics_preset"
        private const val KEY_FPS_LIMIT = "fps_limit"
        private const val KEY_DETAIL_LEVEL = "detail_level"
        private const val KEY_PARTICLE_DENSITY = "particle_density"
        private const val KEY_RENDER_QUALITY = "render_quality"

        @Volatile
        private var instance: WallpaperSettingsRepository? = null

        fun getInstance(context: Context): WallpaperSettingsRepository =
            instance ?: synchronized(this) {
                instance ?: WallpaperSettingsRepository(context).also { instance = it }
            }
    }
}
