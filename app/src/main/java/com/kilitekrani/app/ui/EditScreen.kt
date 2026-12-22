package com.kilitekrani.app.ui

import android.net.Uri
import android.view.TextureView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.kilitekrani.app.R
import com.kilitekrani.app.media.CropFrame
import com.kilitekrani.app.media.Trim

@Composable
fun EditScreen(model: AppViewModel, source: Source) {
    val screen = model.screenSize
    var frame by remember(source) {
        val (width, height) = when (source) {
            is Source.PhotoSource -> source.image.width to source.image.height
            is Source.VideoSource -> source.info.width to source.info.height
        }
        mutableStateOf(CropFrame(screen.width.toFloat(), screen.height.toFloat(), width.toFloat(), height.toFloat()))
    }
    val video = source as? Source.VideoSource
    var trim by remember(source) { mutableStateOf(video?.let { Trim.initial(it.info.durationMs) }) }
    // Oynatıcı ancak parmak kalkınca yeniden kurulur.
    var playedTrim by remember(source) { mutableStateOf(trim) }
    val busy = model.progress != null

    Box(Modifier.fillMaxSize().background(Color.Black).clipToBounds()) {
        val content = with(LocalDensity.current) {
            Modifier.align(Alignment.Center)
                .requiredSize(frame.contentWidth.toDp(), frame.contentHeight.toDp())
                .graphicsLayer {
                    scaleX = frame.zoom
                    scaleY = frame.zoom
                    translationX = frame.offsetX
                    translationY = frame.offsetY
                }
        }
        when (source) {
            is Source.PhotoSource ->
                Image(remember(source) { source.image.asImageBitmap() }, null, content, contentScale = ContentScale.FillBounds)
            is Source.VideoSource -> if (!busy) playedTrim?.let { VideoSurface(source.uri, it, content) }
        }
        ClockOverlay()
        if (!busy) {
            Box(
                Modifier.fillMaxSize().pointerInput(source) {
                    detectTransformGestures { focus, pan, zoom, _ ->
                        frame = frame.transform(pan.x, pan.y, zoom, focus.x - size.width / 2f, focus.y - size.height / 2f)
                    }
                },
            )
        }

        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(Brush.verticalGradient(0f to Color.Transparent, 0.3f to Color(0xD9000000)))
                .navigationBarsPadding().padding(start = 20.dp, end = 20.dp, top = 40.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val percent = model.progress
            Text(
                when {
                    percent != null -> stringResource(R.string.saving, percent)
                    video != null -> stringResource(R.string.edit_video_hint)
                    else -> stringResource(R.string.edit_photo_hint)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (percent != null && video != null) {
                LinearProgressIndicator(
                    progress = { percent / 100f },
                    modifier = Modifier.fillMaxWidth(),
                    trackColor = MaterialTheme.colorScheme.outlineVariant,
                )
            }
            val current = trim
            if (video != null && current != null && !busy) {
                TrimSlider(current, video.info.durationMs, { trim = it }) { playedTrim = trim }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = model::back, Modifier.weight(1f).height(52.dp)) {
                    Text(stringResource(R.string.cancel))
                }
                Button(
                    onClick = { model.save(source, frame.rect(), trim) },
                    enabled = !busy,
                    modifier = Modifier.weight(1f).height(52.dp),
                ) { Text(stringResource(R.string.save)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrimSlider(trim: Trim, totalMs: Long, onChange: (Trim) -> Unit, onFinished: () -> Unit) {
    val name = stringResource(R.string.trim_slider)
    Column {
        Text(
            stringResource(R.string.trim_range, seconds(trim.startMs), seconds(trim.endMs)),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        RangeSlider(
            value = trim.startMs.toFloat()..trim.endMs.toFloat(),
            onValueChange = { onChange(trim.moveTo(it.start.toLong(), it.endInclusive.toLong(), totalMs)) },
            valueRange = 0f..totalMs.toFloat(),
            onValueChangeFinished = onFinished,
            colors = SliderDefaults.colors(
                inactiveTrackColor = MaterialTheme.colorScheme.outline,
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent,
            ),
            modifier = Modifier.semantics { contentDescription = name },
        )
    }
}

private fun seconds(ms: Long) = "%d:%04.1f".format(ms / 60_000, ms % 60_000 / 1000f)

/** Seçilen bölümü sessizce döndürür. TextureView, büyütme ve kaydırmayla birlikte hareket eder. */
@Composable
private fun VideoSurface(uri: Uri, trim: Trim, modifier: Modifier) {
    val context = LocalContext.current
    val player = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            volume = 0f
            repeatMode = Player.REPEAT_MODE_ONE
            playWhenReady = true
        }
    }
    LaunchedEffect(player, trim) {
        val clipping = MediaItem.ClippingConfiguration.Builder()
            .setStartPositionMs(trim.startMs)
            .setEndPositionMs(trim.endMs)
            .build()
        player.setMediaItem(MediaItem.Builder().setUri(uri).setClippingConfiguration(clipping).build())
        player.prepare()
    }
    DisposableEffect(player) { onDispose { player.release() } }
    AndroidView(factory = { TextureView(it).also(player::setVideoTextureView) }, modifier = modifier)
}
