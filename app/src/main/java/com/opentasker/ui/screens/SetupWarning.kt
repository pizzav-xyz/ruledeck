package com.opentasker.ui.screens

import com.sysadmindoc.ruledeck.ui.screens.*
import com.sysadmindoc.ruledeck.i18n.tr
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import com.sysadmindoc.ruledeck.ui.components.TextButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.sysadmindoc.ruledeck.R
import com.opentasker.core.accessibility.ShiroiKumaAccessibilityService
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import com.sysadmindoc.ruledeck.ui.components.Button
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.UiRoles
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Only interrupt the user for newly missing access, not permissions they declined. */
object SetupWarning {
    private const val TAG = "RuleDeck"
    private const val CHANNEL_ID = "opentasker.setup_warning"
    private const val CHANNEL_NAME = "Setup warning"
    private const val NOTIFICATION_ID = 63_361

    /** Long enough for the system to bind the accessibility service and for Shizuku to come up. */
    private const val BOOT_SETTLE_MS = 45_000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private fun preferences(app: Context) = app.getSharedPreferences("setup_warning", Context.MODE_PRIVATE)
    fun scheduleAfterBoot(app: Context) {
        scope.launch {
            delay(BOOT_SETTLE_MS)
            check(app.applicationContext)
        }
    }

    fun onAppOpened(app: Context) {
        scope.launch { check(app.applicationContext) }
    }

    fun dismissed(app: Context, off: List<String>, remind: Boolean) {
        preferences(app).edit().putStringSet("dismissed", off.toSet()).putBoolean("remind", remind).apply()
        if (remind && off.isNotEmpty()) notify(app, off) else clear(app)
    }

    /**
     * What is switched off right now. The accessibility service is bound by the system a moment
     * after the process starts, so an enabled-but-not-yet-bound service is waited for rather than
     * reported.
     */
    suspend fun switchedOff(app: Context): List<String> {
        if (ShiroiKumaAccessibilityService.isEnabledButNotRunning(app)) {
            ShiroiKumaAccessibilityService.awaitConnected(app, timeoutMs = 5_000L)
        }
        // Which items count as required depends on what the tasks use.
        com.sysadmindoc.ruledeck.core.capabilities.LocaleSwitchUse.refresh()
        return withContext(Dispatchers.Main) { switchedOffSetupItems(app).map { it.title } }
    }

    private suspend fun check(app: Context) {
        val off = runCatching { switchedOff(app) }
            .onFailure { AppLogger.warn(TAG, "Setup check failed: ${it.message}") }
            .getOrNull() ?: return
        val prefs = preferences(app)
        val dismissed = prefs.getStringSet("dismissed", emptySet()).orEmpty()
        // Once restored, access lost again should trigger a fresh warning.
        if (!off.containsAll(dismissed)) prefs.edit().putStringSet("dismissed", dismissed.intersect(off)).apply()
        if (off.isNotEmpty() && prefs.getBoolean("remind", false)) notify(app, off) else clear(app)
        if (dismissed.containsAll(off)) return
        runCatching { app.startActivity(SetupWarningActivity.intent(app)) }
            .onFailure { AppLogger.warn(TAG, "Setup warning could not be opened: ${it.message}") }
    }

    private fun notify(app: Context, off: List<String>) {
        runCatching {
            val nm = app.getSystemService(NotificationManager::class.java) ?: return
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, tr(CHANNEL_NAME), NotificationManager.IMPORTANCE_DEFAULT).apply {
                    setSound(null, null)
                    enableVibration(false)
                },
            )
            val open = PendingIntent.getActivity(
                app,
                NOTIFICATION_ID,
                SetupWarningActivity.intent(app),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val text = off.joinToString(" · ")
            val notification = NotificationCompat.Builder(app, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(UiRoles.argb(UiRole.NOTIFICATION_ACCENT))
                .setContentTitle(
                    if (off.size == 1) tr("1 setup item is switched off")
                    else tr("%1\$s setup items are switched off", off.size),
                )
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setOngoing(true)
                .setAutoCancel(false)
                .setOnlyAlertOnce(true)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(open)
                .build()
            nm.notify(NOTIFICATION_ID, notification)
        }.onFailure { AppLogger.warn(TAG, "Setup warning notification could not be shown: ${it.message}") }
    }

    private fun clear(app: Context) {
        runCatching { app.getSystemService(NotificationManager::class.java)?.cancel(NOTIFICATION_ID) }
    }
}

class SetupWarningActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themePrefs by ThemeStore.state.collectAsState()
            RuleDeckTheme(prefs = themePrefs) {
                SetupWarningPanel(
                    onLater = { off, remind ->
                        SetupWarning.dismissed(applicationContext, off, remind)
                        finish()
                    },
                    onAllReady = {
                        SetupWarning.dismissed(applicationContext, emptyList(), false)
                        Toast.makeText(this, tr("All setup items are on"), Toast.LENGTH_SHORT).show()
                        finish()
                    },
                )
            }
        }
    }

    companion object {
        fun intent(context: Context): Intent =
            Intent(context, SetupWarningActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}

@Composable
private fun SetupWarningPanel(onLater: (List<String>, Boolean) -> Unit, onAllReady: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext
    val lifecycleOwner = LocalLifecycleOwner.current
    var items by remember { mutableStateOf(switchedOffSetupItems(app)) }
    val notifications = remember { app.getSystemService(NotificationManager::class.java) }
    var canRemind by remember { mutableStateOf(notifications?.areNotificationsEnabled() == true) }
    val refresh = {
        val now = switchedOffSetupItems(app)
        if (now.isEmpty()) {
            onAllReady()
        } else {
            canRemind = notifications?.areNotificationsEnabled() == true
            items = now
        }
    }
    val runAction = rememberPermissionActionRunner(
        onMessage = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() },
        onChanged = refresh,
    )
    // Coming back from a settings page resumes this window; the accessibility service and Shizuku
    // connect a moment later still, so the list is also re-read while it is on screen.
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                refresh()
                delay(1_500L)
            }
        }
    }
    fun leave(remind: Boolean) = onLater(items.map { it.title }, remind)
    BackHandler { leave(false) }

    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.systemBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text(tr("Set up RuleDeck"), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Medium)
                }
                item {
                    Text(
                        tr("Enable only what your tasks use. You can return in More → Setup."),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(items, key = { it.title }) { item ->
                    PermissionSetupCard(item = item, onRunAction = { runAction(item) })
                }
            }
            if (canRemind) {
                TextButton(onClick = { leave(true) }, modifier = Modifier.fillMaxWidth()) {
                    Text(tr("Continue with a reminder notification"))
                }
            }
            Button(onClick = { leave(false) }, modifier = Modifier.fillMaxWidth()) {
                Text(tr("Continue without a reminder"))
            }
        }
    }
}
