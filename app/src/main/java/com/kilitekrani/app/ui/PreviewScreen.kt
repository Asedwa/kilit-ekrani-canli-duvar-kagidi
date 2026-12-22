package com.kilitekrani.app.ui

import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.kilitekrani.app.R
import com.kilitekrani.app.model.Pattern
import com.kilitekrani.app.model.Photo
import com.kilitekrani.app.model.PhotoMotion
import com.kilitekrani.app.model.StateStore
import com.kilitekrani.app.model.Video
import com.kilitekrani.app.model.Wallpaper
import com.kilitekrani.app.play.FramePlayer
import com.kilitekrani.app.play.PlayerKey
import com.kilitekrani.app.play.createPlayer
import com.kilitekrani.app.play.playerKey

private val Shade = Color(0xD9000000)

@Composable
fun PreviewScreen(model: AppViewModel, item: Wallpaper, onOpenSystemPicker: () -> Unit) {
    var confirmDelete by remember { mutableStateOf(false) }
    var explainPicker by remember { mutableStateOf(false) }
    val playerKey = model.state.playerKey(item)

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        key(playerKey) { PlayerSurface(model.store, playerKey) }
        ClockOverlay()

        Row(
            Modifier.fillMaxWidth().background(Brush.verticalGradient(0.4f to Shade, 1f to Color.Transparent))
                .statusBarsPadding().padding(start = 8.dp, end = 8.dp, bottom = 16.dp),
        ) {
            TextButton(onClick = model::back) { Text(stringResource(R.string.back)) }
            Spacer(Modifier.weight(1f))
            if (item !is Pattern) {
                TextButton(
                    onClick = { confirmDelete = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(stringResource(R.string.delete)) }
            }
        }

        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(Brush.verticalGradient(0f to Color.Transparent, 0.3f to Shade))
                .navigationBarsPadding().padding(start = 20.dp, end = 20.dp, top = 40.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Options(model, item)
            Button(
                onClick = {
                    model.select(item)
                    if (model.active) {
                        model.message = R.string.applied
                        model.back()
                    } else {
                        explainPicker = true
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) { Text(stringResource(R.string.apply)) }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_question)) },
            text = { Text(stringResource(R.string.delete_detail)) },
            confirmButton = { TextButton({ model.delete(item) }) { Text(stringResource(R.string.delete)) } },
            dismissButton = { TextButton({ confirmDelete = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    if (explainPicker) {
        AlertDialog(
            onDismissRequest = { explainPicker = false },
            title = { Text(stringResource(R.string.first_apply_title)) },
            text = { Text(stringResource(R.string.first_apply_body)) },
            confirmButton = {
                TextButton({
                    explainPicker = false
                    model.back()
                    onOpenSystemPicker()
                }) { Text(stringResource(R.string.continue_action)) }
            },
            dismissButton = { TextButton({ explainPicker = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun Options(model: AppViewModel, item: Wallpaper) {
    val state = model.state
    when (item) {
        is Pattern -> AccentPicker(state.accent) { model.change(state.copy(accent = it)) }
        is Photo -> Choices(PhotoMotion.entries, item.motion, { it.label() }) {
            model.change(state.update(item.copy(motion = it)))
        }
        is Video -> {
            if (item.loop) {
                Text(
                    stringResource(R.string.video_loop_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Choices(
                listOf(false, true), item.loop,
                { stringResource(if (it) R.string.video_loop else R.string.video_once) },
            ) { model.change(state.update(item.copy(loop = it))) }
        }
    }
}

/** Kilit ekranındakiyle aynı oynatıcı; dokununca baştan oynar. */
@Composable
private fun PlayerSurface(store: StateStore, playerKey: PlayerKey) {
    var player by remember { mutableStateOf<FramePlayer?>(null) }
    AndroidView(
        factory = { context ->
            val created = createPlayer(context, store, playerKey) {}
            player = created
            SurfaceView(context).apply {
                holder.addCallback(object : SurfaceHolder.Callback {
                    override fun surfaceCreated(holder: SurfaceHolder) = Unit

                    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                        created.detach()
                        created.attach(holder.surface)
                        created.play()
                    }

                    override fun surfaceDestroyed(holder: SurfaceHolder) = created.detach()
                })
            }
        },
        onRelease = { player?.release() },
        modifier = Modifier.fillMaxSize()
            .clickable(onClickLabel = stringResource(R.string.replay)) { player?.play() },
    )
}
