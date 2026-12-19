package com.oanatopan.artproject.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

internal val LocalColors = staticCompositionLocalOf { SumarColors }

val SumarColors = Colors()

/**
 * Exact hex values pulled from the SUMAR Figma file (title/player/credits screens) via the
 * Figma dev-mode MCP connector, plus the night-sky look every screen now shares ([sky], [label],
 * [onLabel], [readingBox]), which isn't in Figma.
 */
@Immutable
data class Colors(
    /** Warm off-white background shared by the title and credits screens. */
    val background: Color = Color(0xFFFFF8EE),
    /** Dark teal-green used for the "SUMAR" wordmark and other headings. */
    val heading: Color = Color(0xFF396E69),
    /** Default body/label text color (credits names render in pure black). */
    val content: Color = Color(0xFF000000),
    /** Orange "START" pill button. */
    val primaryAction: Color = Color(0xFFEE773F),
    /** Teal "CREDITS" pill button / secondary accent (also the progress-bar fill + timestamps). */
    val secondaryAction: Color = Color(0xFF5A9893),
    /** Text/icon color on top of [primaryAction] or [secondaryAction]. */
    val onAction: Color = Color(0xFFFFF2DE),
    /**
     * Cream of the first Audio Bar (distinct from [background]). Since the Audio Bar went black
     * ([audioBar], 2026-12-13) it's only behind a station's "finished" panel.
     */
    val playerBarBackground: Color = Color(0xFFFBF0DE),
    /** Background of the journey's Audio Bar (Figma "Audio Bar & Controls", restyled 2026-12-13). */
    val audioBar: Color = Color(0xFF000000),
    /** On [audioBar]: the controls, the filled part of the progress line, the timestamps. */
    val onAudioBar: Color = Color(0xFFFFFFFF),
    /** On [audioBar]: the unfilled part of the progress line, and the knob's border. */
    val audioBarTrack: Color = Color(0xFFB1B1B1),
    /** On [audioBar]: the progress knob. */
    val audioBarKnob: Color = Color(0xFFAE3FEE),
    /**
     * The progress line on a light surface (Figma "audio-progress-bar", the scrubber reference):
     * the filled part, the knob, the time bubble, and the elapsed time while dragging.
     * Figma's "Carbon / Darkest".
     */
    val scrubberInk: Color = Color(0xFF24262B),
    /** The unfilled part of the line on a light surface. Figma's "Carbon Neutral/300". */
    val scrubberTrack: Color = Color(0xFFD6D9DD),
    /** Timestamps next to the line on a light surface. */
    val scrubberMuted: Color = Color(0xFF72767D),
    /** Behind the night-sky map, wherever the image doesn't reach. */
    val sky: Color = Color(0xFF000000),
    /** Fill of the station-label boxes (screen titles, buttons), like the label boxes in the map art. */
    val label: Color = Color(0xFF000000),
    /** Text, icons and the border on a [label] box. */
    val onLabel: Color = Color(0xFFFFFFFF),
    /** The white box behind anything to read on the sky (intro, credits, an open announcement); [content] text on it. */
    val readingBox: Color = Color(0xFFFFFFFF),
)
