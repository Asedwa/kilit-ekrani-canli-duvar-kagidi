package com.kilitekrani.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kilitekrani.app.R
import com.kilitekrani.app.model.AppState
import com.kilitekrani.app.model.Pattern
import com.kilitekrani.app.model.PatternKind
import com.kilitekrani.app.model.Photo
import com.kilitekrani.app.model.PhotoMotion
import com.kilitekrani.app.model.Quality
import com.kilitekrani.app.model.Speed
import com.kilitekrani.app.model.Video
import com.kilitekrani.app.model.Wallpaper
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun Wallpaper.label(): String = stringResource(
    when (this) {
        is Photo -> R.string.kind_photo
        is Video -> R.string.kind_video
        is Pattern -> when (kind) {
            PatternKind.DOTS -> R.string.pattern_dots
            PatternKind.GLOW -> R.string.pattern_glow
            PatternKind.RINGS -> R.string.pattern_rings
            PatternKind.WAVES -> R.string.pattern_waves
            PatternKind.ORBIT -> R.string.pattern_orbit
            PatternKind.MOON -> R.string.pattern_moon
            PatternKind.AURORA -> R.string.pattern_aurora
            PatternKind.SILK -> R.string.pattern_silk
            PatternKind.LAVA -> R.string.pattern_lava
            PatternKind.STARS -> R.string.pattern_stars
            PatternKind.HORIZON -> R.string.pattern_horizon
            PatternKind.RAIN -> R.string.pattern_rain
            PatternKind.PULSE -> R.string.pattern_pulse
            PatternKind.SPIRAL -> R.string.pattern_spiral
            PatternKind.CONTOUR -> R.string.pattern_contour
            PatternKind.HIVE -> R.string.pattern_hive
            PatternKind.TILES -> R.string.pattern_tiles
            PatternKind.EQUALIZER -> R.string.pattern_equalizer
            PatternKind.RADAR -> R.string.pattern_radar
            PatternKind.WEB -> R.string.pattern_web
            PatternKind.BEAMS -> R.string.pattern_beams
            PatternKind.MORSE -> R.string.pattern_morse
            PatternKind.MOIRE -> R.string.pattern_moire
        }
    }
)

@Composable
fun PhotoMotion.label(): String = stringResource(
    when (this) {
        PhotoMotion.STILL -> R.string.motion_still
        PhotoMotion.ZOOM -> R.string.motion_zoom
        PhotoMotion.DOTS -> R.string.motion_dots
    }
)

@Composable
fun Speed.label(): String = stringResource(
    when (this) {
        Speed.SLOW -> R.string.speed_slow
        Speed.NORMAL -> R.string.speed_normal
        Speed.FAST -> R.string.speed_fast
    }
)

@Composable
fun Quality.label(): String = stringResource(
    when (this) {
        Quality.SAVER -> R.string.quality_saver
        Quality.BALANCED -> R.string.quality_balanced
        Quality.HIGH -> R.string.quality_high
    }
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> Choices(options: List<T>, selected: T, label: @Composable (T) -> String, onSelect: (T) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == selected,
                onClick = { onSelect(option) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size),
                icon = {},
            ) { Text(label(option), maxLines = 1) }
        }
    }
}

private val AccentNames = listOf(
    R.string.accent_red, R.string.accent_white, R.string.accent_yellow, R.string.accent_blue, R.string.accent_green,
)

@Composable
fun AccentPicker(selected: Int, onSelect: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        AppState.ACCENTS.forEachIndexed { index, accent ->
            val name = stringResource(AccentNames[index])
            Box(
                Modifier.size(48.dp)
                    .selectable(accent == selected, role = Role.RadioButton) { onSelect(accent) }
                    .semantics { contentDescription = name },
                contentAlignment = Alignment.Center,
            ) {
                if (accent == selected) Box(Modifier.size(40.dp).border(2.dp, Color.White, CircleShape))
                Box(Modifier.size(28.dp).background(Color(accent), CircleShape))
            }
        }
    }
}

/** Kilit ekranı saatinin yaklaşık yeri; görselin altında nasıl duracağını gösterir. */
@Composable
fun ClockOverlay(modifier: Modifier = Modifier) {
    val now = remember { LocalDateTime.now() }
    val locale = LocalConfiguration.current.locales[0]
    val shadow = TextStyle(shadow = Shadow(Color(0x80000000), blurRadius = 12f))
    Column(
        modifier.statusBarsPadding().padding(top = 72.dp).fillMaxWidth().clearAndSetSemantics {},
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(now.format(DateTimeFormatter.ofPattern("d MMMM EEEE", locale)), color = Color.White, fontSize = 17.sp, style = shadow)
        Text(
            now.format(DateTimeFormatter.ofPattern("HH:mm")),
            color = Color.White, fontSize = 88.sp, fontWeight = FontWeight.Light, style = shadow,
        )
    }
}
