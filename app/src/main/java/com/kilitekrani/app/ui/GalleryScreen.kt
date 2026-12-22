package com.kilitekrani.app.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kilitekrani.app.R
import com.kilitekrani.app.model.Quality
import com.kilitekrani.app.model.AppState
import com.kilitekrani.app.model.Speed
import com.kilitekrani.app.model.Wallpaper

@Composable
fun GalleryScreen(model: AppViewModel, onChangeHome: () -> Unit) {
    var settingsOpen by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri: Uri? -> uri?.let(model::pick) }
    val insets = WindowInsets.safeDrawing.asPaddingValues()

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = insets.calculateTopPadding() + 24.dp, bottom = insets.calculateBottomPadding() + 24.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        wide {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Status(model.active)
                }
                TextButton(onClick = { settingsOpen = true }) { Text(stringResource(R.string.settings)) }
            }
        }
        wide {
            Button(
                onClick = { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageAndVideo)) },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(52.dp),
            ) { Text(stringResource(R.string.add)) }
        }
        if (model.active && model.coversHome) wide { HomeHint(onChangeHome) }
        if (model.state.media.isNotEmpty()) {
            wide { Section(R.string.section_media) }
            tiles(model, model.state.media)
        }
        wide { Section(R.string.section_patterns) }
        tiles(model, AppState.PATTERNS)
    }

    if (settingsOpen) SettingsSheet(model) { settingsOpen = false }
}

private fun LazyGridScope.wide(content: @Composable () -> Unit) =
    item(span = { GridItemSpan(maxLineSpan) }) { content() }

private fun LazyGridScope.tiles(model: AppViewModel, list: List<Wallpaper>) =
    items(list, key = { it.id }) { item -> Tile(model, item) }

@Composable
private fun Status(active: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
        val dot = if (active) Color(0xFFD71921) else MaterialTheme.colorScheme.outline
        Box(Modifier.size(8.dp).background(dot, CircleShape))
        Text(
            stringResource(if (active) R.string.status_active else R.string.status_inactive),
            modifier = Modifier.padding(start = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Section(title: Int) {
    Text(
        stringResource(title),
        modifier = Modifier.padding(top = 20.dp, bottom = 2.dp),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
    )
}

@Composable
private fun HomeHint(onChangeHome: () -> Unit) {
    Column(
        Modifier.padding(top = 8.dp).fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Text(
            stringResource(R.string.both_screens_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        OutlinedButton(onClick = onChangeHome, modifier = Modifier.padding(top = 12.dp)) {
            Text(stringResource(R.string.change_home))
        }
    }
}

@Composable
private fun Tile(model: AppViewModel, item: Wallpaper) {
    val accent = model.state.accent
    val image by produceState<ImageBitmap?>(null, item.id, accent) {
        value = model.thumbnail(item, accent)?.asImageBitmap()
    }
    val selected = model.active && model.state.selected.id == item.id
    val shape = RoundedCornerShape(14.dp)
    Column(Modifier.clip(shape).clickable(role = Role.Button) { model.open(item) }) {
        Box(
            Modifier.fillMaxWidth()
                .aspectRatio(model.screenSize.width.toFloat() / model.screenSize.height)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .then(
                    if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, shape)
                    else Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
                ),
        ) {
            image?.let { Image(it, contentDescription = null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
        }
        Text(
            if (selected) stringResource(R.string.in_use) else item.label(),
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsSheet(model: AppViewModel, onClose: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onClose) {
        Column(
            Modifier.navigationBarsPadding().padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val state = model.state
            SettingTitle(R.string.accent)
            AccentPicker(state.accent) { model.change(state.copy(accent = it)) }
            SettingTitle(R.string.speed)
            Choices(Speed.entries, state.speed, { it.label() }) { model.change(state.copy(speed = it)) }
            SettingTitle(R.string.quality)
            Choices(Quality.entries, state.quality, { it.label() }) { model.change(state.copy(quality = it)) }
            Text(
                stringResource(R.string.quality_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingTitle(title: Int) {
    Text(
        stringResource(title),
        modifier = Modifier.padding(top = 12.dp),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
    )
}
