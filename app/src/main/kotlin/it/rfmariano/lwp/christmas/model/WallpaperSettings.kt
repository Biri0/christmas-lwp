package it.rfmariano.lwp.christmas.model

import java.time.LocalDate

enum class SceneType(val id: String, val label: String, val shortLabel: String, val isBonus: Boolean = false) {
    CHRISTMAS_TREE("tree", "Christmas Tree", "Tree"),
    COUNTDOWN("countdown", "Countdown", "Countdown"),
    COMBINED_TREE_COUNTDOWN("combined", "Tree & Countdown", "Combined"),
    CLOCK("clock", "Clock", "Clock"),
    SNOW("snow", "Snow Scene", "Snow"),
    HAPPY_NEW_YEAR("new_year", "Happy New Year", "New Year"),
    SKY_LANTERNS("lanterns", "Sky Lanterns", "Lanterns"),
    FIREWORKS("fireworks", "Fireworks", "Fireworks", isBonus = true),
    VALENTINE("valentine", "Valentine's Day", "Valentine", isBonus = true),
}

enum class SceneColorPreset(val code: Int, val label: String) {
    AUTO_CYCLE(0, "Auto Cycle"),
    RAINBOW_SPARKLES(15, "Rainbow Sparkles"),
    DARK_GREEN(14, "Dark Green"),
    FIRE_RED(2, "Fire Red"),
    DEEP_BLUE(6, "Deep Blue"),
    SUNSET_ORANGE(13, "Sunset Orange"),
    SILVER_BLUE(11, "Silver / Blue"),
    SILVER_RED(12, "Silver / Red"),
    PURPLE_GOLD(10, "Purple / Gold"),
    DEEP_RED(1, "Deep Red"),
    SUNSHINE_YELLOW(3, "Sunshine Yellow"),
    LIME_GREEN(4, "Lime Green"),
    SEA_BLUE(5, "Sea Blue"),
    ELECTRIC_BLUE(7, "Electric Blue"),
    VIOLET(8, "Violet"),
    MAGENTA(9, "Magenta");

    companion object {
        fun fromCode(code: Int): SceneColorPreset = entries.firstOrNull { it.code == code } ?: SUNSET_ORANGE
    }
}

enum class SpotlightType(val code: Int, val label: String) {
    OFF(0, "Off"),
    SMOOTH(1, "Smooth"),
    RADIANT_FLARE(2, "Radiant Flare"),
    SOFT_UNDERWATER_GLOW(3, "Soft Glow");

    companion object {
        fun fromCode(code: Int): SpotlightType = entries.firstOrNull { it.code == code } ?: RADIANT_FLARE
    }
}

enum class TreeStyle(val code: Int, val label: String) {
    CIRCULAR_SPIRAL(0, "Circular Spiral"),
    INTERLACED_SPIRALS(1, "Interlaced Spirals"),
    FIR_TREE(2, "Fir Tree"),
    OUTLINE_TREE(3, "Outline Tree");

    companion object {
        fun fromCode(code: Int): TreeStyle = entries.firstOrNull { it.code == code } ?: CIRCULAR_SPIRAL
    }
}

enum class TreeCameraMode(val id: String, val label: String) {
    FLYBY("flyby", "Flyby"),
    CIRCLING("circling", "Circling"),
    DISTANT_CIRCLING("distant_circling", "Distant Circling"),
    CIRCLING_BELOW("circling_below", "Circling Below"),
    STATIC("static", "Static"),
    CIRCLING_UNDER_TREE("circling_under_tree", "Circling Under Tree"),
}

enum class TreeLightsColor(
    val code: Int,
    val label: String,
    val isMultiColor: Boolean = false,
    val speedMultiplier: Float = 1f,
    val brightnessMultiplier: Float = 1f,
) {
    WHITE(0, "White"),
    MULTI_COLOR(10, "Multi-coloured", isMultiColor = true),
    MULTI_COLOR_FASTER(11, "Multi-coloured faster", isMultiColor = true, speedMultiplier = 2.4f),
    MULTI_COLOR_BRIGHTER(12, "Multi-coloured brighter", isMultiColor = true, brightnessMultiplier = 1.6f),
    MULTI_COLOR_FASTER_BRIGHTER(
        13,
        "Multi-coloured faster brighter",
        isMultiColor = true,
        speedMultiplier = 2.4f,
        brightnessMultiplier = 1.6f,
    ),
    FIERY_RED(2, "Fiery Red"),
    DEEP_BLUE(6, "Deep Blue"),
    DEEP_RED(1, "Deep Red"),
    SUNSHINE_YELLOW(3, "Sunshine Yellow"),
    LIME_GREEN(4, "Lime Green"),
    SEA_BLUE(5, "Sea Blue"),
    ELECTRIC_BLUE(7, "Electric Blue"),
    VIOLET(8, "Violet"),
    MAGENTA(9, "Magenta");

    companion object {
        fun fromCode(code: Int): TreeLightsColor = entries.firstOrNull { it.code == code } ?: WHITE
    }
}

enum class CountdownEvent(val code: Int, val label: String, val defaultBanner: String) {
    CHRISTMAS_DAY(0, "Christmas Day (25th Dec)", "Days to Christmas!"),
    NEW_YEARS_DAY(1, "New Year's Day (1st Jan)", "Days to New Year!"),
    CUSTOM(9, "Custom Countdown", "Days to Birthday!"),
    CHRISTMAS_EVE(7, "Christmas Eve (24th Dec)", "Days to Christmas Eve!"),
    CHRISTMAS_JAN_6(2, "Christmas Day (6th Jan)", "Days to Christmas!"),
    CHRISTMAS_JAN_7(3, "Christmas Day (7th Jan)", "Days to Christmas!"),
    CHRISTMAS_JAN_19(4, "Christmas Day (19th Jan)", "Days to Christmas!"),
    LUNAR_NEW_YEAR(5, "Lunar / Chinese New Year", "Chinese New Year!"),
    NEW_YEAR_JAN_14(6, "New Year's Day (14th Jan)", "Days to New Year!"),
    VALENTINES_DAY(8, "Valentine's Day (14th Feb)", "Days to Valentine's Day!");

    companion object {
        fun fromCode(code: Int): CountdownEvent = entries.firstOrNull { it.code == code } ?: CHRISTMAS_DAY
    }
}

enum class CountdownTitle(val code: Int, val label: String, val bannerText: String, val isTraditionalFont: Boolean = false) {
    DAYS_TO_CHRISTMAS(0, "Days to Christmas!", "Days to Christmas!"),
    TIME_TO_PRESENTS(1, "Time to Presents!", "Time to Presents!"),
    CHRISTMAS_COUNTDOWN(2, "Christmas Countdown", "Christmas Countdown"),
    SANTA_ETA(3, "Santa ETA:", "Santa ETA:"),
    MERRY_CHRISTMAS(4, "Merry Christmas!!!", "Merry Christmas!!!"),
    MERRY_CHRISTMAS_TRADITIONAL(5, "Merry Christmas! (Traditional)", "Merry Christmas!", isTraditionalFont = true);

    companion object {
        fun fromCode(code: Int): CountdownTitle = entries.firstOrNull { it.code == code } ?: DAYS_TO_CHRISTMAS
    }
}

enum class SkyColor(val code: Int, val label: String) {
    DAY(1, "Day"),
    NIGHT(2, "Night"),
    BLACK(3, "Black"),
    WHITE(4, "White");

    companion object {
        fun fromCode(code: Int): SkyColor = entries.firstOrNull { it.code == code } ?: NIGHT
    }
}

enum class SnowDensity(val code: Int, val label: String, val particleMultiplier: Float) {
    NO_SNOW(0, "No Snow", 0f),
    LIGHT(1, "Light Snow", 0.45f),
    MEDIUM(2, "Medium Snow", 0.85f),
    HEAVY(3, "Heavy Snow", 1.4f);

    companion object {
        fun fromCode(code: Int): SnowDensity = entries.firstOrNull { it.code == code } ?: MEDIUM
    }
}

enum class SnowSpeed(val code: Int, val label: String, val multiplier: Float) {
    SLOW(1, "Slow", 0.6f),
    MEDIUM(2, "Medium", 1.0f),
    FAST(3, "Fast", 1.65f);

    companion object {
        fun fromCode(code: Int): SnowSpeed = entries.firstOrNull { it.code == code } ?: MEDIUM
    }
}

enum class SceneSwitchSpeed(val seconds: Int, val label: String) {
    TEN_SECONDS(10, "10 seconds"),
    THIRTY_SECONDS(30, "30 seconds"),
    ONE_MINUTE(60, "1 minute"),
    TWO_MINUTES(120, "2 minutes");

    companion object {
        fun fromSeconds(seconds: Int): SceneSwitchSpeed =
            entries.firstOrNull { it.seconds == seconds } ?: THIRTY_SECONDS
    }
}

enum class ColorSweepSpeed(val speed: Float, val label: String) {
    SLOW(0.5f, "Slow"),
    MEDIUM(1.0f, "Medium"),
    FAST(4.0f, "Fast"),
    VERY_FAST(12.0f, "Very Fast"),
    DISCO(32.0f, "Disco!"),
    RAVE(256.0f, "Rave!");

    companion object {
        fun fromSpeed(speed: Float): ColorSweepSpeed =
            entries.minByOrNull { kotlin.math.abs(it.speed - speed) } ?: MEDIUM
    }
}

enum class GraphicsPreset(val code: Int, val label: String) {
    LOWEST(0, "Lowest"),
    LOW(1, "Low"),
    MEDIUM(2, "Medium"),
    HIGH(3, "High"),
    HIGHEST(4, "Highest"),
    CUSTOM(5, "Custom");

    companion object {
        fun fromCode(code: Int): GraphicsPreset = entries.firstOrNull { it.code == code } ?: HIGH
    }
}

enum class FpsLimit(val fps: Int, val label: String) {
    LOW_20(20, "Low (20 FPS)"),
    MEDIUM_30(30, "Medium (30 FPS)"),
    HIGH_60(60, "High (60 FPS)");

    companion object {
        fun fromFps(fps: Int): FpsLimit = entries.firstOrNull { it.fps == fps } ?: HIGH_60
    }
}

enum class DetailLevel(val code: Int, val label: String, val scale: Float) {
    LOW(0, "Low", 0.5f),
    MEDIUM(1, "Medium", 0.75f),
    HIGH(2, "High", 1.0f),
    VERY_HIGH(3, "Very High", 1.35f);

    companion object {
        fun fromCode(code: Int): DetailLevel = entries.firstOrNull { it.code == code } ?: HIGH
    }
}

enum class RenderQuality(val code: Int, val label: String, val sizeBoost: Float) {
    STANDARD(0, "Standard", 0.9f),
    HIGHER(1, "Higher", 1.0f),
    HIGHEST(2, "Highest", 1.15f);

    companion object {
        fun fromCode(code: Int): RenderQuality = entries.firstOrNull { it.code == code } ?: HIGHER
    }
}

data class WallpaperSettings(
    // Scene selection
    val enabledScenes: Set<SceneType> = setOf(
        SceneType.CHRISTMAS_TREE,
        SceneType.COUNTDOWN,
        SceneType.COMBINED_TREE_COUNTDOWN,
        SceneType.CLOCK,
        SceneType.SNOW,
    ),
    // Colors & Spotlight
    val sceneColor: SceneColorPreset = SceneColorPreset.AUTO_CYCLE,
    val colorSweepSpeed: ColorSweepSpeed = ColorSweepSpeed.MEDIUM,
    val colorSaturation: Float = 1.0f, // 0.3f .. 1.6f
    val spotlightType: SpotlightType = SpotlightType.RADIANT_FLARE,
    val spotlightBrightness: Float = 0.72f, // 0f .. 1f
    val sceneSwitchSpeed: SceneSwitchSpeed = SceneSwitchSpeed.THIRTY_SECONDS,
    val snowSpeed: SnowSpeed = SnowSpeed.MEDIUM,
    // Tree settings
    val treeStyle: TreeStyle = TreeStyle.CIRCULAR_SPIRAL,
    val enabledTreeCameras: Set<TreeCameraMode> = setOf(
        TreeCameraMode.FLYBY,
        TreeCameraMode.CIRCLING,
        TreeCameraMode.DISTANT_CIRCLING,
        TreeCameraMode.CIRCLING_BELOW,
        TreeCameraMode.CIRCLING_UNDER_TREE,
    ),
    val showTreeLights: Boolean = true,
    val treeLightsColor: TreeLightsColor = TreeLightsColor.WHITE,
    // Countdown settings
    val showSanta: Boolean = true,
    val daysOnly: Boolean = false,
    val countdownEvent: CountdownEvent = CountdownEvent.CHRISTMAS_DAY,
    val countdownTitle: CountdownTitle = CountdownTitle.DAYS_TO_CHRISTMAS,
    val customCountdownTitle: String = "Days to Birthday!",
    val customCountdownEpochDay: Long = LocalDate.now().plusDays(45).toEpochDay(),
    val countdownVerticalPosition: Float = 0.0f, // -0.4f .. 0.4f
    val countdownZoom: Float = 1.0f, // 0.65f .. 1.45f
    val countdownCameraMotion: Boolean = true,
    // Clock settings
    val showDateOnClock: Boolean = true,
    val clockCameraMotion: Boolean = true,
    // Snow scene settings
    val snowDensity: SnowDensity = SnowDensity.MEDIUM,
    val skyColor: SkyColor = SkyColor.NIGHT,
    // Performance settings
    val graphicsPreset: GraphicsPreset = GraphicsPreset.HIGH,
    val fpsLimit: FpsLimit = FpsLimit.HIGH_60,
    val detailLevel: DetailLevel = DetailLevel.HIGH,
    val particleDensity: Float = 1.0f, // 0.25f .. 2.0f
    val renderQuality: RenderQuality = RenderQuality.HIGHER,
) {
    fun effectiveParticleScale(): Float =
        (detailLevel.scale * particleDensity).coerceIn(0.15f, 3.0f)

    fun orderedEnabledScenes(): List<SceneType> {
        val list = SceneType.entries.filter { it in enabledScenes }
        return list.ifEmpty { listOf(SceneType.CHRISTMAS_TREE) }
    }

    fun orderedEnabledTreeCameras(): List<TreeCameraMode> {
        val list = TreeCameraMode.entries.filter { it in enabledTreeCameras }
        return list.ifEmpty { listOf(TreeCameraMode.CIRCLING) }
    }

    fun activeCountdownBanner(): Pair<String, Boolean> = when (countdownEvent) {
        CountdownEvent.CHRISTMAS_DAY,
        CountdownEvent.CHRISTMAS_JAN_6,
        CountdownEvent.CHRISTMAS_JAN_7,
        CountdownEvent.CHRISTMAS_JAN_19,
        -> countdownTitle.bannerText to countdownTitle.isTraditionalFont

        CountdownEvent.CUSTOM -> customCountdownTitle.ifBlank { "Countdown" } to false
        else -> countdownEvent.defaultBanner to false
    }

    fun withGraphicsPreset(preset: GraphicsPreset): WallpaperSettings = when (preset) {
        GraphicsPreset.LOWEST -> copy(
            graphicsPreset = preset,
            fpsLimit = FpsLimit.LOW_20,
            detailLevel = DetailLevel.LOW,
            renderQuality = RenderQuality.STANDARD,
        )
        GraphicsPreset.LOW -> copy(
            graphicsPreset = preset,
            fpsLimit = FpsLimit.MEDIUM_30,
            detailLevel = DetailLevel.LOW,
            renderQuality = RenderQuality.STANDARD,
        )
        GraphicsPreset.MEDIUM -> copy(
            graphicsPreset = preset,
            fpsLimit = FpsLimit.MEDIUM_30,
            detailLevel = DetailLevel.MEDIUM,
            renderQuality = RenderQuality.HIGHER,
        )
        GraphicsPreset.HIGH -> copy(
            graphicsPreset = preset,
            fpsLimit = FpsLimit.HIGH_60,
            detailLevel = DetailLevel.HIGH,
            renderQuality = RenderQuality.HIGHER,
        )
        GraphicsPreset.HIGHEST -> copy(
            graphicsPreset = preset,
            fpsLimit = FpsLimit.HIGH_60,
            detailLevel = DetailLevel.VERY_HIGH,
            renderQuality = RenderQuality.HIGHEST,
        )
        GraphicsPreset.CUSTOM -> copy(graphicsPreset = preset)
    }
}
