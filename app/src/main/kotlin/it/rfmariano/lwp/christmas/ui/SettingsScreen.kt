package it.rfmariano.lwp.christmas.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import it.rfmariano.lwp.christmas.model.ColorPalette
import it.rfmariano.lwp.christmas.model.ColorSweepSpeed
import it.rfmariano.lwp.christmas.model.CountdownEvent
import it.rfmariano.lwp.christmas.model.CountdownTitle
import it.rfmariano.lwp.christmas.model.DetailLevel
import it.rfmariano.lwp.christmas.model.FpsLimit
import it.rfmariano.lwp.christmas.model.GraphicsPreset
import it.rfmariano.lwp.christmas.model.RenderQuality
import it.rfmariano.lwp.christmas.model.SceneColorPreset
import it.rfmariano.lwp.christmas.model.SceneSwitchSpeed
import it.rfmariano.lwp.christmas.model.SceneType
import it.rfmariano.lwp.christmas.model.SkyColor
import it.rfmariano.lwp.christmas.model.SnowDensity
import it.rfmariano.lwp.christmas.model.SnowSpeed
import it.rfmariano.lwp.christmas.model.SpotlightType
import it.rfmariano.lwp.christmas.model.TreeCameraMode
import it.rfmariano.lwp.christmas.model.TreeLightsColor
import it.rfmariano.lwp.christmas.model.TreeStyle
import it.rfmariano.lwp.christmas.model.WallpaperSettingsRepository
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val repository = remember(context) { WallpaperSettingsRepository.getInstance(context) }
    val settings by repository.settings.collectAsState()

    var previewExpanded by remember { mutableStateOf(true) }
    var previewScene by remember { mutableStateOf<SceneType?>(SceneType.CHRISTMAS_TREE) }
    var activeScene by remember { mutableStateOf(SceneType.CHRISTMAS_TREE) }
    var showCustomCountdownDialog by remember { mutableStateOf(false) }
    var showRestoreDialog by remember { mutableStateOf(false) }

    val screenHeightDp = LocalConfiguration.current.screenHeightDp
    val expandedPreviewHeight = (screenHeightDp * 0.28f).dp.coerceIn(120.dp, 240.dp)
    val collapsedPreviewHeight = (screenHeightDp * 0.14f).dp.coerceIn(72.dp, 96.dp)
    val previewHeight by animateDpAsState(
        targetValue = if (previewExpanded) expandedPreviewHeight else collapsedPreviewHeight,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "previewHeight",
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Customize Wallpaper",
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
        ) {
            // Live interactive 3D OpenGL preview viewport pinned above settings
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .height(previewHeight),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    LivePreviewSurfaceView(
                        modifier = Modifier.fillMaxSize(),
                        overrideScene = previewScene,
                        onActiveSceneChanged = { activeScene = it },
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.80f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                    ) {
                        Text(
                            text = "Preview: ${(previewScene ?: activeScene).label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                    FilledTonalIconButton(
                        onClick = { previewExpanded = !previewExpanded },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(36.dp),
                    ) {
                        Icon(
                            imageVector = if (previewExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (previewExpanded) "Collapse preview" else "Expand preview",
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // 1. SCENES
                item(key = "scenes") {
                    ExpressiveSectionCard(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "Scenes",
                        subtitle = "Choose scenes to cycle through — tap a row to preview live",
                    ) {
                        SceneType.entries.forEachIndexed { idx, scene ->
                            val enabled = scene in settings.enabledScenes
                            val isLastEnabled = enabled && settings.enabledScenes.size == 1
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { previewScene = scene }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = scene.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (previewScene == scene) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                        )
                                        if (scene.isBonus) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.secondaryContainer,
                                            ) {
                                                Text(
                                                    text = "Bonus",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                    }
                                    if (previewScene == scene) {
                                        Text(
                                            text = "Previewing now",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                        )
                                    }
                                }
                                Switch(
                                    checked = enabled,
                                    enabled = !isLastEnabled,
                                    onCheckedChange = { checked ->
                                        repository.update { cur ->
                                            val next = if (checked) {
                                                cur.enabledScenes + scene
                                            } else {
                                                (cur.enabledScenes - scene).ifEmpty { setOf(scene) }
                                            }
                                            cur.copy(enabledScenes = next)
                                        }
                                        if (checked) previewScene = scene
                                    },
                                )
                            }
                            if (idx < SceneType.entries.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                )
                            }
                        }
                    }
                }

                // 2. COLORS & SPOTLIGHT
                item(key = "colors_spotlight") {
                    ExpressiveSectionCard(
                        icon = Icons.Rounded.Palette,
                        title = "Colors & Spotlight",
                        subtitle = "16 sparkle palettes, color cycling, and volumetric lighting",
                    ) {
                        SubSectionLabel("Scene Color")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            SceneColorPreset.entries.forEach { preset ->
                                val selected = settings.sceneColor == preset
                                val (c1, c2) = ColorPalette.swatchPreviewColors(preset)
                                Surface(
                                    onClick = {
                                        repository.update { it.copy(sceneColor = preset) }
                                    },
                                    shape = CircleShape,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    border = if (selected) {
                                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                    } else {
                                        null
                                    },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(Color(c1), Color(c2)),
                                                    ),
                                                )
                                                .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                                        )
                                        Text(
                                            text = preset.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = settings.sceneColor == SceneColorPreset.AUTO_CYCLE) {
                            Column(modifier = Modifier.padding(top = 14.dp)) {
                                SubSectionLabel("Color Sweep Speed (Auto Cycle)")
                                ChipChoiceRow(
                                    options = ColorSweepSpeed.entries,
                                    selected = settings.colorSweepSpeed,
                                    labelOf = { it.label },
                                    onSelect = { speed ->
                                        repository.update { it.copy(colorSweepSpeed = speed) }
                                    },
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        SubSectionLabel("Spotlight Type")
                        ConnectedToggleGroup(
                            options = SpotlightType.entries,
                            selected = settings.spotlightType,
                            labelOf = { it.label },
                            onSelect = { type ->
                                repository.update { it.copy(spotlightType = type) }
                            },
                        )

                        Spacer(Modifier.height(14.dp))
                        ExpressiveSliderRow(
                            label = "Spotlight Brightness",
                            valueText = "${(settings.spotlightBrightness * 100).roundToInt()}%",
                            value = settings.spotlightBrightness,
                            valueRange = 0f..1f,
                            onValueChange = { v ->
                                repository.update { it.copy(spotlightBrightness = v) }
                            },
                        )

                        Spacer(Modifier.height(8.dp))
                        ExpressiveSliderRow(
                            label = "Color Saturation",
                            valueText = "${(settings.colorSaturation * 100).roundToInt()}%",
                            value = settings.colorSaturation,
                            valueRange = 0.3f..1.6f,
                            onValueChange = { v ->
                                repository.update { it.copy(colorSaturation = v) }
                            },
                        )
                    }
                }

                // 3. CHRISTMAS TREE
                item(key = "tree") {
                    ExpressiveSectionCard(
                        icon = Icons.Rounded.Forest,
                        title = "Christmas Tree",
                        subtitle = "Tree geometry, camera choreography, and twinkling lights",
                    ) {
                        SubSectionLabel("Tree Style")
                        ChipChoiceRow(
                            options = TreeStyle.entries,
                            selected = settings.treeStyle,
                            labelOf = { it.label },
                            onSelect = { style ->
                                previewScene = SceneType.CHRISTMAS_TREE
                                repository.update { it.copy(treeStyle = style) }
                            },
                        )

                        Spacer(Modifier.height(14.dp))
                        SubSectionLabel("Tree Camera Modes")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            TreeCameraMode.entries.forEach { mode ->
                                val selected = mode in settings.enabledTreeCameras
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        previewScene = SceneType.CHRISTMAS_TREE
                                        repository.update { cur ->
                                            val next = if (selected) {
                                                (cur.enabledTreeCameras - mode).ifEmpty { setOf(mode) }
                                            } else {
                                                cur.enabledTreeCameras + mode
                                            }
                                            cur.copy(enabledTreeCameras = next)
                                        }
                                    },
                                    label = { Text(mode.label) },
                                    leadingIcon = if (selected) {
                                        { Icon(Icons.Rounded.Check, null, Modifier.size(16.dp)) }
                                    } else {
                                        null
                                    },
                                    shape = CircleShape,
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        ExpressiveSwitchRow(
                            title = "Tree Lights",
                            subtitle = "Display glowing ornament lights on the tree",
                            checked = settings.showTreeLights,
                            onCheckedChange = { checked ->
                                previewScene = SceneType.CHRISTMAS_TREE
                                repository.update { it.copy(showTreeLights = checked) }
                            },
                        )

                        AnimatedVisibility(visible = settings.showTreeLights) {
                            Column(modifier = Modifier.padding(top = 10.dp)) {
                                SubSectionLabel("Tree Lights Color")
                                ChipChoiceRow(
                                    options = TreeLightsColor.entries,
                                    selected = settings.treeLightsColor,
                                    labelOf = { it.label },
                                    onSelect = { lightColor ->
                                        previewScene = SceneType.CHRISTMAS_TREE
                                        repository.update { it.copy(treeLightsColor = lightColor) }
                                    },
                                )
                            }
                        }
                    }
                }

                // 4. COUNTDOWN & CLOCK
                item(key = "countdown_clock") {
                    ExpressiveSectionCard(
                        icon = Icons.Rounded.Timer,
                        title = "Countdown & Clock",
                        subtitle = "Celebration dates, custom countdown, Santa flight, and clock",
                    ) {
                        SubSectionLabel("Countdown Event")
                        ChipChoiceRow(
                            options = CountdownEvent.entries,
                            selected = settings.countdownEvent,
                            labelOf = { it.label },
                            onSelect = { event ->
                                previewScene = SceneType.COUNTDOWN
                                repository.update { it.copy(countdownEvent = event) }
                                if (event == CountdownEvent.CUSTOM) {
                                    showCustomCountdownDialog = true
                                }
                            },
                        )

                        Spacer(Modifier.height(12.dp))
                        val customDateText = remember(settings.customCountdownEpochDay) {
                            LocalDate.ofEpochDay(settings.customCountdownEpochDay)
                                .format(DateTimeFormatter.ofPattern("d MMM yyyy"))
                        }
                        FilledTonalButton(
                            onClick = { showCustomCountdownDialog = true },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Custom Countdown: \"${settings.customCountdownTitle}\" ($customDateText)",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Spacer(Modifier.height(14.dp))
                        SubSectionLabel("Christmas Countdown Title")
                        ChipChoiceRow(
                            options = CountdownTitle.entries,
                            selected = settings.countdownTitle,
                            labelOf = { it.label },
                            onSelect = { title ->
                                previewScene = SceneType.COUNTDOWN
                                repository.update { it.copy(countdownTitle = title) }
                            },
                        )

                        Spacer(Modifier.height(12.dp))
                        ExpressiveSwitchRow(
                            title = "Show Santa & Reindeer",
                            subtitle = "Flying Santa sleigh with sparkling stardust trail",
                            checked = settings.showSanta,
                            onCheckedChange = { checked ->
                                previewScene = SceneType.COUNTDOWN
                                repository.update { it.copy(showSanta = checked) }
                            },
                        )
                        ExpressiveSwitchRow(
                            title = "Count Days Only",
                            subtitle = "Round countdown up to the nearest whole day",
                            checked = settings.daysOnly,
                            onCheckedChange = { checked ->
                                previewScene = SceneType.COUNTDOWN
                                repository.update { it.copy(daysOnly = checked) }
                            },
                        )
                        ExpressiveSwitchRow(
                            title = "Countdown Camera Motion",
                            subtitle = "Gently swaying 3D perspective on countdown scenes",
                            checked = settings.countdownCameraMotion,
                            onCheckedChange = { checked ->
                                repository.update { it.copy(countdownCameraMotion = checked) }
                            },
                        )

                        Spacer(Modifier.height(8.dp))
                        ExpressiveSliderRow(
                            label = "Countdown Vertical Position",
                            valueText = "${(settings.countdownVerticalPosition * 100).roundToInt()}",
                            value = settings.countdownVerticalPosition,
                            valueRange = -0.4f..0.4f,
                            onValueChange = { v ->
                                previewScene = SceneType.COUNTDOWN
                                repository.update { it.copy(countdownVerticalPosition = v) }
                            },
                        )
                        ExpressiveSliderRow(
                            label = "Countdown Zoom",
                            valueText = "${(settings.countdownZoom * 100).roundToInt()}%",
                            value = settings.countdownZoom,
                            valueRange = 0.65f..1.45f,
                            onValueChange = { v ->
                                previewScene = SceneType.COUNTDOWN
                                repository.update { it.copy(countdownZoom = v) }
                            },
                        )

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                            modifier = Modifier.padding(vertical = 10.dp),
                        )

                        ExpressiveSwitchRow(
                            title = "Show Date on Clock",
                            subtitle = "Display today's date beneath the sparkling clock",
                            checked = settings.showDateOnClock,
                            onCheckedChange = { checked ->
                                previewScene = SceneType.CLOCK
                                repository.update { it.copy(showDateOnClock = checked) }
                            },
                        )
                        ExpressiveSwitchRow(
                            title = "Clock Camera Motion",
                            subtitle = "Enable gentle camera sway in the Clock scene",
                            checked = settings.clockCameraMotion,
                            onCheckedChange = { checked ->
                                previewScene = SceneType.CLOCK
                                repository.update { it.copy(clockCameraMotion = checked) }
                            },
                        )
                    }
                }

                // 5. SNOW & SKY
                item(key = "snow_sky") {
                    ExpressiveSectionCard(
                        icon = Icons.Rounded.AcUnit,
                        title = "Snow & Sky",
                        subtitle = "Winter snowfall density, speed, and Snow Scene backdrop",
                    ) {
                        SubSectionLabel("Snow Density")
                        ConnectedToggleGroup(
                            options = SnowDensity.entries,
                            selected = settings.snowDensity,
                            labelOf = { it.label.replace(" Snow", "") },
                            onSelect = { d ->
                                previewScene = SceneType.SNOW
                                repository.update { it.copy(snowDensity = d) }
                            },
                        )

                        Spacer(Modifier.height(14.dp))
                        SubSectionLabel("Snow Speed")
                        ConnectedToggleGroup(
                            options = SnowSpeed.entries,
                            selected = settings.snowSpeed,
                            labelOf = { it.label },
                            onSelect = { s ->
                                previewScene = SceneType.SNOW
                                repository.update { it.copy(snowSpeed = s) }
                            },
                        )

                        Spacer(Modifier.height(14.dp))
                        SubSectionLabel("Sky Color (Snow Scene)")
                        ConnectedToggleGroup(
                            options = SkyColor.entries,
                            selected = settings.skyColor,
                            labelOf = { it.label },
                            onSelect = { sky ->
                                previewScene = SceneType.SNOW
                                repository.update { it.copy(skyColor = sky) }
                            },
                        )
                    }
                }

                // 6. PERFORMANCE & GENERAL
                item(key = "performance") {
                    ExpressiveSectionCard(
                        icon = Icons.Rounded.Speed,
                        title = "Performance & General",
                        subtitle = "Scene switch interval, frame rate, particle density, and reset",
                    ) {
                        SubSectionLabel("Scene Switch Speed")
                        ConnectedToggleGroup(
                            options = SceneSwitchSpeed.entries,
                            selected = settings.sceneSwitchSpeed,
                            labelOf = { if (it.seconds < 60) "${it.seconds}s" else "${it.seconds / 60}m" },
                            onSelect = { spd ->
                                repository.update { it.copy(sceneSwitchSpeed = spd) }
                            },
                        )

                        Spacer(Modifier.height(14.dp))
                        SubSectionLabel("Graphics Detail Preset")
                        ChipChoiceRow(
                            options = GraphicsPreset.entries,
                            selected = settings.graphicsPreset,
                            labelOf = { it.label },
                            onSelect = { preset ->
                                repository.update { it.withGraphicsPreset(preset) }
                            },
                        )

                        Spacer(Modifier.height(14.dp))
                        SubSectionLabel("Frame Rate")
                        ConnectedToggleGroup(
                            options = FpsLimit.entries,
                            selected = settings.fpsLimit,
                            labelOf = { "${it.fps} FPS" },
                            onSelect = { fps ->
                                repository.update {
                                    it.copy(graphicsPreset = GraphicsPreset.CUSTOM, fpsLimit = fps)
                                }
                            },
                        )

                        Spacer(Modifier.height(14.dp))
                        SubSectionLabel("Scene Detail Level")
                        ConnectedToggleGroup(
                            options = DetailLevel.entries,
                            selected = settings.detailLevel,
                            labelOf = { it.label },
                            onSelect = { detail ->
                                repository.update {
                                    it.copy(graphicsPreset = GraphicsPreset.CUSTOM, detailLevel = detail)
                                }
                            },
                        )

                        Spacer(Modifier.height(14.dp))
                        ExpressiveSliderRow(
                            label = "Particle Density",
                            valueText = "${(settings.particleDensity * 100).roundToInt()}%",
                            value = settings.particleDensity,
                            valueRange = WallpaperSettingsRepository.MIN_PARTICLE_DENSITY..WallpaperSettingsRepository.MAX_PARTICLE_DENSITY,
                            onValueChange = { v ->
                                val quantized = (v * 20f).roundToInt() / 20f
                                if (quantized != settings.particleDensity) {
                                    repository.update { it.copy(particleDensity = quantized) }
                                }
                            },
                        )

                        Spacer(Modifier.height(10.dp))
                        SubSectionLabel("Rendering Quality")
                        ConnectedToggleGroup(
                            options = RenderQuality.entries,
                            selected = settings.renderQuality,
                            labelOf = { it.label },
                            onSelect = { quality ->
                                repository.update {
                                    it.copy(graphicsPreset = GraphicsPreset.CUSTOM, renderQuality = quality)
                                }
                            },
                        )

                        Spacer(Modifier.height(18.dp))
                        FilledTonalButton(
                            onClick = { showRestoreDialog = true },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.RestartAlt, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Restore Default Settings")
                        }
                    }
                }

                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    if (showCustomCountdownDialog) {
        CustomCountdownDialog(
            initialTitle = settings.customCountdownTitle,
            initialEpochDay = settings.customCountdownEpochDay,
            onDismiss = { showCustomCountdownDialog = false },
            onSave = { title, epochDay ->
                repository.update {
                    it.copy(
                        countdownEvent = CountdownEvent.CUSTOM,
                        customCountdownTitle = title.ifBlank { "Countdown" },
                        customCountdownEpochDay = epochDay,
                    )
                }
                previewScene = SceneType.COUNTDOWN
                showCustomCountdownDialog = false
            },
        )
    }

    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            icon = { Icon(Icons.Rounded.RestartAlt, contentDescription = null) },
            title = { Text("Restore Defaults?") },
            text = { Text("All scene, color, tree, countdown, snow, and performance settings will be reset to their defaults.") },
            confirmButton = {
                Button(
                    onClick = {
                        repository.restoreDefaults()
                        showRestoreDialog = false
                    },
                ) {
                    Text("Restore")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun ExpressiveSectionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
private fun SubSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> ChipChoiceRow(
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        options.forEach { opt ->
            val isSelected = opt == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(opt) },
                label = { Text(labelOf(opt)) },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun <T> ConnectedToggleGroup(
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        options.forEachIndexed { index, option ->
            val shapes = when {
                options.size == 1 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                index == options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }
            ToggleButton(
                checked = option == selected,
                onCheckedChange = { if (it) onSelect(option) },
                shapes = shapes,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
            ) {
                Text(
                    text = labelOf(option),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ExpressiveSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ExpressiveSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomCountdownDialog(
    initialTitle: String,
    initialEpochDay: Long,
    onDismiss: () -> Unit,
    onSave: (String, Long) -> Unit,
) {
    var title by remember { mutableStateOf(initialTitle) }
    var selectedEpochDay by remember { mutableStateOf(initialEpochDay) }
    var showDatePicker by remember { mutableStateOf(false) }

    val formattedDate = remember(selectedEpochDay) {
        LocalDate.ofEpochDay(selectedEpochDay)
            .format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy"))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom Countdown") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 36) title = it },
                    label = { Text("Banner Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                FilledTonalButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.CalendarMonth, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(formattedDate)
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(title, selectedEpochDay) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )

    if (showDatePicker) {
        val initialMillis = LocalDate.ofEpochDay(selectedEpochDay)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            selectedEpochDay = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toEpochDay()
                        }
                        showDatePicker = false
                    },
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}
