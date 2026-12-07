package tv.avenlo.player.features.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import tv.avenlo.player.R
import tv.avenlo.player.core.sleep.SleepTimer
import tv.avenlo.player.ui.components.AvenloIcon
import tv.avenlo.player.ui.theme.AvenloFont
import tv.avenlo.player.ui.theme.AvenloPalette

/**
 * Avenlo's home screen (the start screen): a large Live TV tile, four section tiles, four action
 * buttons on the right and three round shortcuts top right, with the playlist name underneath.
 *
 * Laid out on a 960×540 dp design grid and scaled to whatever screen it runs on, so a TV and a phone
 * in landscape show the same arrangement. The focused item turns Olive with a White ring, which is
 * also what a touch press shows.
 */
@Composable
fun AvenloHubScreen(
    playlistName: String?,
    onLiveTv: () -> Unit,
    onMovies: () -> Unit,
    onSeries: () -> Unit,
    onGuide: () -> Unit,
    onAddPlaylist: () -> Unit,
    onSettings: () -> Unit,
    onChangePlaylist: () -> Unit,
    onReload: () -> Unit,
    onExit: () -> Unit,
    onSearch: () -> Unit,
    onDownloads: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val first = remember { FocusRequester() }
    var showSleep by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { runCatching { first.requestFocus() } }

    BoxWithConstraints(modifier = modifier.fillMaxSize().background(AvenloPalette.Coal)) {
        // Design grid 960×540 dp; scale it uniformly to fit.
        val k = minOf(maxWidth / 960.dp, maxHeight / 540.dp).coerceAtMost(1.6f)
        fun d(v: Float): Dp = (v * k).dp
        fun s(v: Float) = (v * k).sp

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = d(36f), vertical = d(26f)),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Row(horizontalArrangement = Arrangement.spacedBy(d(9f))) {
                    RoundButton(AvenloIcon.SEARCH, stringResource(R.string.common_nav_search), d(32f), onSearch)
                    RoundButton(AvenloIcon.DOWNLOADS, stringResource(R.string.common_nav_downloads), d(32f), onDownloads)
                    RoundButton(AvenloIcon.HISTORY, stringResource(R.string.settings_sleep_timer), d(32f), { showSleep = true }, active = SleepTimer.remainingMinutes() > 0)
                }
            }
            Image(
                painter = painterResource(R.drawable.avenlo_logo_white),
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.FillHeight,
                modifier = Modifier.padding(top = d(2f)).height(d(52f)),
            )
            Spacer(Modifier.height(d(36f)))
            Row(horizontalArrangement = Arrangement.spacedBy(d(14f))) {
                Tile(
                    AvenloIcon.LIVE_TV, stringResource(R.string.common_nav_live_tv),
                    Modifier.width(d(260f)).height(d(232f)).focusRequester(first),
                    iconSize = d(76f), textSize = s(16f), k = k, onClick = onLiveTv,
                )
                Column(verticalArrangement = Arrangement.spacedBy(d(14f))) {
                    Row(horizontalArrangement = Arrangement.spacedBy(d(14f))) {
                        Tile(AvenloIcon.MOVIES, stringResource(R.string.common_nav_movies), Modifier.width(d(124f)).height(d(109f)), d(36f), s(11f), k, onMovies)
                        Tile(AvenloIcon.SERIES, stringResource(R.string.common_nav_series), Modifier.width(d(124f)).height(d(109f)), d(36f), s(11f), k, onSeries)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(d(14f))) {
                        Tile(AvenloIcon.EPG, stringResource(R.string.common_nav_guide), Modifier.width(d(124f)).height(d(109f)), d(36f), s(11f), k, onGuide)
                        Tile(AvenloIcon.ADD, stringResource(R.string.hub_add_playlist), Modifier.width(d(124f)).height(d(109f)), d(36f), s(11f), k, onAddPlaylist)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(d(14f)), modifier = Modifier.width(d(190f)).height(d(232f))) {
                    val h = Modifier.fillMaxWidth().weight(1f)
                    SideButton(AvenloIcon.SETTINGS, stringResource(R.string.common_nav_settings), h, k, onSettings)
                    SideButton(AvenloIcon.SWAP, stringResource(R.string.hub_change_playlist), h, k, onChangePlaylist)
                    SideButton(AvenloIcon.REFRESH, stringResource(R.string.hub_reload), h, k, onReload)
                    SideButton(AvenloIcon.POWER, stringResource(R.string.hub_exit), h, k, onExit)
                }
            }
            Spacer(Modifier.weight(1f))
            if (!playlistName.isNullOrBlank()) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(AvenloPalette.Brown))
                Text(
                    text = stringResource(R.string.hub_playlist_label, playlistName),
                    color = AvenloPalette.Olive,
                    fontFamily = AvenloFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = s(10f),
                    modifier = Modifier.fillMaxWidth().padding(top = d(10f)),
                )
            }
        }
    }

    if (showSleep) {
        tv.avenlo.player.features.settings.PickerDialog(
            title = stringResource(R.string.settings_sleep_timer_dialog),
            options = SleepTimer.OPTIONS.map { m ->
                m.toString() to if (m == 0) stringResource(R.string.common_off) else stringResource(R.string.settings_sleep_timer_option, m)
            },
            selected = if (SleepTimer.remainingMinutes() == 0) "0" else "",
            onSelect = { SleepTimer.set(it.toInt()); showSleep = false },
            onDismiss = { showSleep = false },
        )
    }
}

/** Colours for an idle or focused hub item: Brown/White, or Olive/Coal with a White ring. */
@Composable
private fun rememberFocus(): Pair<MutableInteractionSource, Boolean> {
    val src = remember { MutableInteractionSource() }
    val focused by src.collectIsFocusedAsState()
    return src to focused
}

private fun Modifier.hubSurface(focused: Boolean, shape: Shape, ring: Dp): Modifier =
    this
        .then(if (focused) Modifier.border(BorderStroke(ring, AvenloPalette.White), shape) else Modifier)
        .padding(if (focused) ring + 2.dp else 0.dp)
        .background(if (focused) AvenloPalette.Olive else AvenloPalette.Brown, shape)

@Composable
private fun Tile(icon: AvenloIcon, label: String, modifier: Modifier, iconSize: Dp, textSize: androidx.compose.ui.unit.TextUnit, k: Float, onClick: () -> Unit) {
    val (src, focused) = rememberFocus()
    val shape = RoundedCornerShape((14 * k).dp)
    val fg = if (focused) AvenloPalette.Coal else AvenloPalette.White
    Column(
        modifier = modifier
            .clickable(interactionSource = src, indication = null, onClick = onClick)
            .hubSurface(focused, shape, (2 * k).dp)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy((11 * k).dp, Alignment.CenterVertically),
    ) {
        AvenloIcon(icon = icon, tint = fg, modifier = Modifier.size(iconSize))
        Text(label.uppercase(), color = fg, fontFamily = AvenloFont, fontWeight = FontWeight.SemiBold, fontSize = textSize, letterSpacing = 0.1.em, maxLines = 1)
    }
}

@Composable
private fun SideButton(icon: AvenloIcon, label: String, modifier: Modifier, k: Float, onClick: () -> Unit) {
    val (src, focused) = rememberFocus()
    val shape = RoundedCornerShape((10 * k).dp)
    val fg = if (focused) AvenloPalette.Coal else AvenloPalette.White
    Row(
        modifier = modifier
            .clickable(interactionSource = src, indication = null, onClick = onClick)
            .hubSurface(focused, shape, (2 * k).dp)
            .fillMaxSize()
            .padding(horizontal = (14 * k).dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((10 * k).dp),
    ) {
        AvenloIcon(icon = icon, tint = fg, modifier = Modifier.size((16 * k).dp))
        Text(label.uppercase(), color = fg, fontFamily = AvenloFont, fontWeight = FontWeight.SemiBold, fontSize = (10 * k).sp, letterSpacing = 0.08.em, maxLines = 1)
    }
}

@Composable
private fun RoundButton(icon: AvenloIcon, label: String, size: Dp, onClick: () -> Unit, active: Boolean = false) {
    val (src, focused) = rememberFocus()
    val bg = if (focused || active) AvenloPalette.Olive else AvenloPalette.Brown
    val fg = if (focused || active) AvenloPalette.Coal else AvenloPalette.White
    Box(
        modifier = Modifier
            .size(size)
            .semantics { contentDescription = label }
            .clickable(interactionSource = src, indication = null, onClick = onClick)
            .then(if (focused) Modifier.border(2.dp, AvenloPalette.White, CircleShape) else Modifier)
            .background(bg, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        AvenloIcon(icon = icon, tint = fg, modifier = Modifier.size(size * 0.45f))
    }
}
