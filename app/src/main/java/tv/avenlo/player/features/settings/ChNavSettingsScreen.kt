package tv.avenlo.player.features.settings

import android.view.KeyEvent as AndroidKeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import org.koin.androidx.compose.koinViewModel
import tv.avenlo.player.R
import tv.avenlo.player.features.settings.data.ChNavLimits
import tv.avenlo.player.features.settings.data.RemoteShortcutAction
import tv.avenlo.player.features.settings.data.RemoteShortcutBinding
import tv.avenlo.player.features.settings.data.RemoteShortcutBindings
import tv.avenlo.player.features.settings.data.RemoteShortcutPress
import tv.avenlo.player.ui.components.NumberInputDialog
import tv.avenlo.player.ui.components.AvenloButton
import tv.avenlo.player.ui.components.AvenloButtonStyle
import tv.avenlo.player.ui.components.AvenloIcon
import tv.avenlo.player.ui.components.AvenloPopup
import tv.avenlo.player.ui.components.dialogPanel
import tv.avenlo.player.ui.components.modalScrim
import tv.avenlo.player.ui.components.restoreAfterDialogClose
import tv.avenlo.player.ui.components.roundedPanel
import tv.avenlo.player.ui.components.trapAllFocusExit
import tv.avenlo.player.ui.format.localizedInteger
import tv.avenlo.player.ui.theme.AvenloTheme
import tv.avenlo.player.ui.theme.PopupFontTheme

private enum class ChNavDialog { NONE, ENABLED, UP_SKIP, DOWN_SKIP, CAPTURE, ACTION, RESET }

@Composable
fun ChNavSettingsScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val vm: SettingsViewModel = koinViewModel()
    val enabled by vm.chNavEnabled.collectAsStateWithLifecycle()
    val upSkip by vm.chNavUpSkip.collectAsStateWithLifecycle()
    val downSkip by vm.chNavDownSkip.collectAsStateWithLifecycle()
    val bindings by vm.remoteShortcutBindings.collectAsStateWithLifecycle()
    val colors = AvenloTheme.colors

    val firstFocus = remember { FocusRequester() }
    val upSkipFocus = remember { FocusRequester() }
    val downSkipFocus = remember { FocusRequester() }
    var dialog by remember { mutableStateOf(ChNavDialog.NONE) }
    var pendingBinding by remember { mutableStateOf<RemoteShortcutBinding?>(null) }
    var editingExisting by remember { mutableStateOf(false) }
    var dialogReturn by remember { mutableStateOf<FocusRequester?>(null) }

    LaunchedEffect(Unit) { runCatching { firstFocus.requestFocus() } }
    val scrollState = rememberScrollState()
    var savedScroll by remember { mutableIntStateOf(0) }
    LaunchedEffect(dialog) {
        if (dialog != ChNavDialog.NONE) {
            savedScroll = scrollState.value
            return@LaunchedEffect
        }
        restoreAfterDialogClose(dialogReturn, scrollState, savedScroll)
        dialogReturn = null
    }
    BackHandler { onBack() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .roundedPanel()
            .focusProperties { onEnter = { runCatching { firstFocus.requestFocus() } } }
            .focusGroup()
            .verticalScroll(scrollState)
            .padding(horizontal = 40.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Header(title = stringResource(R.string.settings_remote_shortcuts), onBack = onBack)
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(R.string.settings_remote_shortcuts_description),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))

        Row2(
            icon = AvenloIcon.CH_NAV,
            title = stringResource(R.string.settings_remote_shortcuts_enabled),
            desc = stringResource(R.string.settings_remote_shortcuts_enabled_description),
            chip = stringResource(if (enabled) R.string.common_on else R.string.common_off),
            primaryChip = enabled,
            chevron = true,
            onClick = { dialogReturn = firstFocus; dialog = ChNavDialog.ENABLED },
            modifier = Modifier.focusRequester(firstFocus),
        )

        Spacer(Modifier.height(10.dp))
        GroupLabel(stringResource(R.string.settings_remote_shortcuts_assignments))
        bindings.sortedWith(compareBy<RemoteShortcutBinding> { it.keyCode }.thenBy { it.press.ordinal }).forEach { binding ->
            val buttonLabel = remoteButtonLabel(binding.keyCode)
            val pressLabel = stringResource(
                if (binding.press == RemoteShortcutPress.SHORT) R.string.settings_remote_shortcuts_short_press
                else R.string.settings_remote_shortcuts_long_press,
            )
            val keycapColor = remoteButtonKeycapColor(binding.keyCode)
            Row2(
                icon = remoteButtonIcon(binding.keyCode, binding.action),
                iconBadge = pressLabel.take(1).uppercase(),
                accentIconBadge = binding.press == RemoteShortcutPress.LONG,
                keycapColor = keycapColor,
                keycapLabel = if (keycapColor != null) buttonLabel.take(1).uppercase() else null,
                title = buttonLabel,
                desc = stringResource(
                    R.string.settings_remote_shortcuts_binding,
                    pressLabel,
                    remoteActionLabel(binding.action),
                ),
                chevron = true,
                onClick = {
                    pendingBinding = binding
                    editingExisting = true
                    dialog = ChNavDialog.ACTION
                },
            )
        }
        Row2(
            icon = AvenloIcon.ADD,
            title = stringResource(R.string.settings_remote_shortcuts_add),
            desc = stringResource(R.string.settings_remote_shortcuts_add_description),
            chevron = true,
            onClick = { editingExisting = false; dialog = ChNavDialog.CAPTURE },
        )
        Row2(
            icon = AvenloIcon.REFRESH,
            title = stringResource(R.string.settings_remote_shortcuts_reset),
            desc = stringResource(R.string.settings_remote_shortcuts_reset_description),
            chevron = true,
            onClick = { dialog = ChNavDialog.RESET },
        )

        Spacer(Modifier.height(10.dp))
        GroupLabel(stringResource(R.string.settings_skip_counts))
        Row2(
            AvenloIcon.PAGE_TOWARD_FIRST,
            stringResource(R.string.settings_ch_nav_up),
            stringResource(R.string.settings_ch_nav_up_description),
            localizedInteger(upSkip, grouping = false),
            chevron = true,
            onClick = { dialogReturn = upSkipFocus; dialog = ChNavDialog.UP_SKIP },
            modifier = Modifier.focusRequester(upSkipFocus),
        )
        Row2(
            AvenloIcon.PAGE_TOWARD_LAST,
            stringResource(R.string.settings_ch_nav_down),
            stringResource(R.string.settings_ch_nav_down_description),
            localizedInteger(downSkip, grouping = false),
            chevron = true,
            onClick = { dialogReturn = downSkipFocus; dialog = ChNavDialog.DOWN_SKIP },
            modifier = Modifier.focusRequester(downSkipFocus),
        )

        Spacer(Modifier.height(12.dp))
        GroupLabel(stringResource(R.string.settings_how_it_works))
        Text(
            stringResource(R.string.settings_remote_shortcuts_help),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        )
    }

    val warnText = stringResource(R.string.settings_large_skips_warning)
    when (dialog) {
        ChNavDialog.ENABLED -> PickerDialog(
            title = stringResource(R.string.settings_remote_shortcuts_enabled),
            options = listOf("true" to stringResource(R.string.common_on), "false" to stringResource(R.string.common_off)),
            selected = enabled.toString(),
            onSelect = { value -> vm.setChNavEnabled(value.toBoolean()); dialog = ChNavDialog.NONE },
            onDismiss = { dialog = ChNavDialog.NONE },
        )
        ChNavDialog.UP_SKIP -> NumberInputDialog(
            title = stringResource(R.string.settings_ch_nav_up),
            value = upSkip,
            min = 1,
            max = ChNavLimits.HARD_MAX,
            step = 5,
            warnAbove = ChNavLimits.WARN_THRESHOLD,
            warningText = warnText,
            onSet = vm::setChNavUpSkip,
            onReset = { vm.setChNavUpSkip(ChNavLimits.DEFAULT_SKIP) },
            onDismiss = { dialog = ChNavDialog.NONE },
        )
        ChNavDialog.DOWN_SKIP -> NumberInputDialog(
            title = stringResource(R.string.settings_ch_nav_down),
            value = downSkip,
            min = 1,
            max = ChNavLimits.HARD_MAX,
            step = 5,
            warnAbove = ChNavLimits.WARN_THRESHOLD,
            warningText = warnText,
            onSet = vm::setChNavDownSkip,
            onReset = { vm.setChNavDownSkip(ChNavLimits.DEFAULT_SKIP) },
            onDismiss = { dialog = ChNavDialog.NONE },
        )
        ChNavDialog.CAPTURE -> RemoteButtonCapturePopup(
            onCaptured = { keyCode, press ->
                pendingBinding = RemoteShortcutBinding(keyCode, press, RemoteShortcutAction.OPEN_HOME)
                dialog = ChNavDialog.ACTION
            },
            onDismiss = { dialog = ChNavDialog.NONE },
        )
        ChNavDialog.ACTION -> pendingBinding?.let { binding ->
            val actionOptions = RemoteShortcutAction.entries.map { it.name to remoteActionLabel(it) }
            PickerDialog(
                title = stringResource(R.string.settings_remote_shortcuts_choose_action),
                options = if (editingExisting) listOf(String() to stringResource(R.string.common_delete)) + actionOptions else actionOptions,
                selected = binding.action.name,
                searchable = true,
                leadingIcons = buildMap {
                    if (editingExisting) put(String(), AvenloIcon.CLOSE)
                    RemoteShortcutAction.entries.forEach { put(it.name, remoteActionIcon(it)) }
                },
                onSelect = { value ->
                    if (value.isEmpty()) vm.removeRemoteShortcutBinding(binding.keyCode, binding.press)
                    else vm.setRemoteShortcutBinding(binding.copy(action = RemoteShortcutAction.valueOf(value)))
                    pendingBinding = null
                    dialog = ChNavDialog.NONE
                },
                onDismiss = { pendingBinding = null; dialog = ChNavDialog.NONE },
            )
        }
        ChNavDialog.RESET -> PickerDialog(
            title = stringResource(R.string.settings_remote_shortcuts_reset),
            options = listOf(
                "true" to stringResource(R.string.common_reset),
                "false" to stringResource(R.string.common_cancel),
            ),
            selected = "false",
            onSelect = { value ->
                if (value.toBoolean()) vm.resetRemoteShortcutBindings()
                dialog = ChNavDialog.NONE
            },
            onDismiss = { dialog = ChNavDialog.NONE },
        )
        ChNavDialog.NONE -> Unit
    }
}

@Composable
private fun RemoteButtonCapturePopup(
    onCaptured: (Int, RemoteShortcutPress) -> Unit,
    onDismiss: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    var activeKey by remember { mutableIntStateOf(AndroidKeyEvent.KEYCODE_UNKNOWN) }
    var pressedAt by remember { mutableStateOf(0L) }
    BackHandler { onDismiss() }

    AvenloPopup(onDismissRequest = onDismiss, fontScale = .60f) {
        PopupFontTheme {
            LaunchedEffect(focus) {
                withFrameNanos { }
                focus.requestFocus()
            }
            val captureKeyEvent: (androidx.compose.ui.input.key.KeyEvent) -> Boolean = { event ->
                val keyCode = event.nativeKeyEvent.keyCode
                if (RemoteShortcutBindings.isProtectedKey(keyCode)) {
                    false
                } else {
                    when (event.type) {
                        KeyEventType.KeyDown -> {
                            if (activeKey == AndroidKeyEvent.KEYCODE_UNKNOWN) {
                                activeKey = keyCode
                                pressedAt = System.currentTimeMillis()
                            }
                            activeKey == keyCode
                        }
                        KeyEventType.KeyUp -> {
                            if (activeKey != keyCode) false
                            else {
                                val press = if (System.currentTimeMillis() - pressedAt >= CAPTURE_LONG_PRESS_MS) {
                                    RemoteShortcutPress.LONG
                                } else RemoteShortcutPress.SHORT
                                activeKey = AndroidKeyEvent.KEYCODE_UNKNOWN
                                onCaptured(keyCode, press)
                                true
                            }
                        }
                        else -> activeKey == keyCode
                    }
                }
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .modalScrim()
                    .trapAllFocusExit()
                    .focusGroup()
                    .onPreviewKeyEvent(captureKeyEvent),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    Modifier.dialogPanel(width = 520.dp, padding = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(stringResource(R.string.settings_remote_shortcuts_capture_title), style = MaterialTheme.typography.titleLarge)
                    Text(
                        stringResource(R.string.settings_remote_shortcuts_capture_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AvenloTheme.colors.onSurfaceVariant,
                    )
                    AvenloButton(
                        stringResource(R.string.common_cancel),
                        onClick = onDismiss,
                        style = AvenloButtonStyle.SECONDARY,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focus)
                            .onPreviewKeyEvent(captureKeyEvent),
                    )
                }
            }
        }
    }
}

@Composable
private fun remoteButtonLabel(keyCode: Int): String = when {
    keyCode in AndroidKeyEvent.KEYCODE_0..AndroidKeyEvent.KEYCODE_9 ->
        localizedInteger(keyCode - AndroidKeyEvent.KEYCODE_0, grouping = false)
    keyCode in AndroidKeyEvent.KEYCODE_NUMPAD_0..AndroidKeyEvent.KEYCODE_NUMPAD_9 ->
        localizedInteger(keyCode - AndroidKeyEvent.KEYCODE_NUMPAD_0, grouping = false)
    else -> when (keyCode) {
    AndroidKeyEvent.KEYCODE_CHANNEL_UP -> stringResource(R.string.settings_remote_button_channel_up)
    AndroidKeyEvent.KEYCODE_CHANNEL_DOWN -> stringResource(R.string.settings_remote_button_channel_down)
    AndroidKeyEvent.KEYCODE_MEDIA_REWIND -> stringResource(R.string.settings_remote_button_rewind)
    AndroidKeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> stringResource(R.string.settings_remote_button_fast_forward)
    AndroidKeyEvent.KEYCODE_MEDIA_PREVIOUS -> stringResource(R.string.settings_remote_button_previous)
    AndroidKeyEvent.KEYCODE_MEDIA_NEXT -> stringResource(R.string.settings_remote_button_next)
    AndroidKeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
    AndroidKeyEvent.KEYCODE_MEDIA_PLAY,
    AndroidKeyEvent.KEYCODE_MEDIA_PAUSE,
    -> stringResource(R.string.settings_remote_action_play_pause)
    AndroidKeyEvent.KEYCODE_GUIDE -> stringResource(R.string.common_nav_guide)
    AndroidKeyEvent.KEYCODE_INFO -> stringResource(R.string.player_tool_info)
    AndroidKeyEvent.KEYCODE_MENU -> stringResource(R.string.settings_remote_button_menu)
    AndroidKeyEvent.KEYCODE_CAPTIONS -> stringResource(R.string.player_tool_subtitles)
    AndroidKeyEvent.KEYCODE_PROG_RED -> stringResource(R.string.settings_remote_button_red)
    AndroidKeyEvent.KEYCODE_PROG_GREEN -> stringResource(R.string.settings_remote_button_green)
    AndroidKeyEvent.KEYCODE_PROG_YELLOW -> stringResource(R.string.settings_remote_button_yellow)
    AndroidKeyEvent.KEYCODE_PROG_BLUE -> stringResource(R.string.settings_remote_button_blue)
        else -> stringResource(R.string.settings_remote_shortcuts_unknown_button, keyCode)
    }
}

private fun remoteButtonIcon(keyCode: Int, fallbackAction: RemoteShortcutAction): AvenloIcon = when {
    keyCode in AndroidKeyEvent.KEYCODE_0..AndroidKeyEvent.KEYCODE_9 ||
        keyCode in AndroidKeyEvent.KEYCODE_NUMPAD_0..AndroidKeyEvent.KEYCODE_NUMPAD_9 -> AvenloIcon.MORE
    else -> when (keyCode) {
        AndroidKeyEvent.KEYCODE_CHANNEL_UP -> AvenloIcon.REMOTE_CHANNEL_UP
        AndroidKeyEvent.KEYCODE_CHANNEL_DOWN -> AvenloIcon.REMOTE_CHANNEL_DOWN
        AndroidKeyEvent.KEYCODE_MEDIA_REWIND -> AvenloIcon.REWIND
        AndroidKeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> AvenloIcon.FORWARD
        AndroidKeyEvent.KEYCODE_MEDIA_PREVIOUS -> AvenloIcon.SKIP_PREVIOUS
        AndroidKeyEvent.KEYCODE_MEDIA_NEXT -> AvenloIcon.SKIP_NEXT
        AndroidKeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
        AndroidKeyEvent.KEYCODE_MEDIA_PLAY,
        -> AvenloIcon.PLAY
        AndroidKeyEvent.KEYCODE_MEDIA_PAUSE -> AvenloIcon.PAUSE
        AndroidKeyEvent.KEYCODE_GUIDE -> AvenloIcon.EPG
        AndroidKeyEvent.KEYCODE_INFO -> AvenloIcon.INFO
        AndroidKeyEvent.KEYCODE_MENU -> AvenloIcon.MENU
        AndroidKeyEvent.KEYCODE_CAPTIONS -> AvenloIcon.SUBTITLE
        AndroidKeyEvent.KEYCODE_PROG_RED,
        AndroidKeyEvent.KEYCODE_PROG_GREEN,
        AndroidKeyEvent.KEYCODE_PROG_YELLOW,
        AndroidKeyEvent.KEYCODE_PROG_BLUE,
        -> AvenloIcon.LIVE_DOT
        else -> remoteActionIcon(fallbackAction)
    }
}

private fun remoteButtonKeycapColor(keyCode: Int): Color? = when (keyCode) {
    AndroidKeyEvent.KEYCODE_PROG_RED -> Color(0xFFE53935)
    AndroidKeyEvent.KEYCODE_PROG_GREEN -> Color(0xFF43A047)
    AndroidKeyEvent.KEYCODE_PROG_YELLOW -> Color(0xFFFDD835)
    AndroidKeyEvent.KEYCODE_PROG_BLUE -> Color(0xFF1E88E5)
    else -> null
}

@Composable
private fun remoteActionLabel(action: RemoteShortcutAction): String = stringResource(
    when (action) {
        RemoteShortcutAction.OPEN_HOME -> R.string.common_nav_home
        RemoteShortcutAction.OPEN_LIVE_TV -> R.string.common_nav_live_tv
        RemoteShortcutAction.OPEN_MOVIES -> R.string.common_nav_movies
        RemoteShortcutAction.OPEN_SERIES -> R.string.common_nav_series
        RemoteShortcutAction.OPEN_DOWNLOADS -> R.string.common_nav_downloads
        RemoteShortcutAction.OPEN_GUIDE -> R.string.common_nav_guide
        RemoteShortcutAction.OPEN_SEARCH -> R.string.common_nav_search
        RemoteShortcutAction.OPEN_SETTINGS -> R.string.common_nav_settings
        RemoteShortcutAction.OPEN_PROFILE_SWITCHER -> R.string.profiles_title
        RemoteShortcutAction.OPEN_PLAYLIST_SWITCHER -> R.string.settings_playlists
        RemoteShortcutAction.CONTINUE_LAST_WATCHED -> R.string.settings_remote_action_continue
        RemoteShortcutAction.FOCUS_NOW_PLAYING -> R.string.settings_remote_action_focus_now_playing
        RemoteShortcutAction.EXPAND_NOW_PLAYING -> R.string.settings_remote_action_expand_now_playing
        RemoteShortcutAction.ENTER_MINI_PLAYER -> R.string.settings_remote_action_mini_player
        RemoteShortcutAction.ENTER_AUDIO_MODE -> R.string.player_tool_audio_only
        RemoteShortcutAction.PLAY_PAUSE -> R.string.settings_remote_action_play_pause
        RemoteShortcutAction.PAGE_TOWARD_FIRST -> R.string.settings_remote_action_page_first
        RemoteShortcutAction.PAGE_TOWARD_LAST -> R.string.settings_remote_action_page_last
        RemoteShortcutAction.JUMP_TO_FIRST -> R.string.settings_remote_action_jump_first
        RemoteShortcutAction.JUMP_TO_LAST -> R.string.settings_remote_action_jump_last
        RemoteShortcutAction.RETURN_TO_LIVE -> R.string.player_go_live
        RemoteShortcutAction.OPEN_SUBTITLE_CONTROLS -> R.string.player_tool_subtitles
        RemoteShortcutAction.OPEN_AUDIO_CONTROLS -> R.string.player_tool_audio
        RemoteShortcutAction.OPEN_ASPECT_CONTROLS -> R.string.player_tool_aspect
        RemoteShortcutAction.TOGGLE_PLAYBACK_INFO -> R.string.player_tool_info
    },
)

private fun remoteActionIcon(action: RemoteShortcutAction): AvenloIcon = when (action) {
    RemoteShortcutAction.OPEN_HOME -> AvenloIcon.HOME
    RemoteShortcutAction.OPEN_LIVE_TV, RemoteShortcutAction.RETURN_TO_LIVE -> AvenloIcon.LIVE_TV
    RemoteShortcutAction.OPEN_MOVIES -> AvenloIcon.MOVIES
    RemoteShortcutAction.OPEN_SERIES -> AvenloIcon.SERIES
    RemoteShortcutAction.OPEN_DOWNLOADS -> AvenloIcon.DOWNLOADS
    RemoteShortcutAction.OPEN_GUIDE -> AvenloIcon.EPG
    RemoteShortcutAction.OPEN_SEARCH -> AvenloIcon.SEARCH
    RemoteShortcutAction.OPEN_SETTINGS -> AvenloIcon.SETTINGS
    RemoteShortcutAction.OPEN_PROFILE_SWITCHER -> AvenloIcon.PERSON
    RemoteShortcutAction.OPEN_PLAYLIST_SWITCHER -> AvenloIcon.PLAYLIST
    RemoteShortcutAction.CONTINUE_LAST_WATCHED, RemoteShortcutAction.PLAY_PAUSE -> AvenloIcon.PLAY
    RemoteShortcutAction.FOCUS_NOW_PLAYING -> AvenloIcon.FOCUS_HIGHLIGHT
    RemoteShortcutAction.EXPAND_NOW_PLAYING -> AvenloIcon.EXPAND
    RemoteShortcutAction.ENTER_MINI_PLAYER -> AvenloIcon.PIP
    RemoteShortcutAction.ENTER_AUDIO_MODE, RemoteShortcutAction.OPEN_AUDIO_CONTROLS -> AvenloIcon.AUDIO
    RemoteShortcutAction.PAGE_TOWARD_FIRST, RemoteShortcutAction.JUMP_TO_FIRST -> AvenloIcon.SKIP_PREVIOUS
    RemoteShortcutAction.PAGE_TOWARD_LAST, RemoteShortcutAction.JUMP_TO_LAST -> AvenloIcon.SKIP_NEXT
    RemoteShortcutAction.OPEN_SUBTITLE_CONTROLS -> AvenloIcon.SUBTITLE
    RemoteShortcutAction.OPEN_ASPECT_CONTROLS -> AvenloIcon.ASPECT
    RemoteShortcutAction.TOGGLE_PLAYBACK_INFO -> AvenloIcon.INFO
}

private const val CAPTURE_LONG_PRESS_MS = 600L
