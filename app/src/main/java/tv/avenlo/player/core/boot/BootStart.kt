package tv.avenlo.player.core.boot

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import tv.avenlo.player.MainActivity

/**
 * "Start on boot": opens Avenlo when the TV or stick powers on. Off by default.
 *
 * Kept in plain SharedPreferences rather than the settings DataStore so [BootReceiver] can read it
 * synchronously at boot without starting Koin or a coroutine.
 *
 * Android 10+ only lets an app open itself from the background when it holds "Display over other
 * apps", so on those versions turning this on also sends the user to that permission screen.
 */
object BootStart {
    private const val PREFS = "avenlo_boot"
    private const val KEY = "start_on_boot"

    private val state = MutableStateFlow(false)
    @Volatile private var loaded = false

    /** Set by [BootReceiver] just before it opens the app; read once so a boot start lands on Home. */
    private val bootLaunch = java.util.concurrent.atomic.AtomicBoolean(false)
    fun markBootLaunch() = bootLaunch.set(true)
    fun consumeBootLaunch(): Boolean = bootLaunch.getAndSet(false)

    fun enabled(context: Context): StateFlow<Boolean> {
        if (!loaded) {
            state.value = isEnabled(context)
            loaded = true
        }
        return state.asStateFlow()
    }

    fun isEnabled(context: Context): Boolean =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY, false)

    fun setEnabled(context: Context, on: Boolean) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY, on).apply()
        state.value = on
        loaded = true
    }

    /** True when the system will let the boot receiver bring the app to the front. */
    fun canOpenFromBackground(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || Settings.canDrawOverlays(context)

    fun overlayPermissionIntent(context: Context): Intent =
        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + context.packageName))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}

/** Receives the boot broadcast and, when the user turned "Start on boot" on, opens the app. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != QUICKBOOT_POWERON) return
        if (!BootStart.isEnabled(context)) return
        BootStart.markBootLaunch()
        val launch = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        runCatching { context.startActivity(launch) }
            .onFailure { Log.w(TAG, "start on boot blocked by the system", it) }
    }

    private companion object {
        const val TAG = "AvenloBoot"
        // Sent instead of BOOT_COMPLETED by some TV boxes on a fast/quick power-on.
        const val QUICKBOOT_POWERON = "android.intent.action.QUICKBOOT_POWERON"
    }
}
