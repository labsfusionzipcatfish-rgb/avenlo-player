package tv.avenlo.player.ui.components

import androidx.compose.runtime.staticCompositionLocalOf
import tv.avenlo.player.features.settings.data.RemoteShortcutAction
import tv.avenlo.player.features.settings.data.RemoteShortcutBinding

data class RemoteShortcutEnvironment(
    val enabled: Boolean = false,
    val bindings: List<RemoteShortcutBinding> = emptyList(),
    val dispatch: (RemoteShortcutAction) -> Unit = {},
)

val LocalRemoteShortcuts = staticCompositionLocalOf { RemoteShortcutEnvironment() }
