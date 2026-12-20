package com.sysadmindoc.ruledeck.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.Alignment
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore

/** Use the same user-configurable colors and type as the standalone flash overlay. */
@Composable
fun ThemedSnackbar(data: SnackbarData) {
    val prefs by ThemeStore.state.collectAsState()
    Surface(
        modifier = Modifier.padding(12.dp),
        color = Color(prefs.flashBackground),
        contentColor = Color(prefs.flashText),
        shape = RoundedCornerShape(prefs.flashCornerRadiusDp.dp),
        border = if (prefs.flashBorderWidthDp > 0)
            BorderStroke(prefs.flashBorderWidthDp.dp, Color(prefs.flashBorder)) else null,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                start = 16.dp,
                end = if (data.visuals.withDismissAction || data.visuals.actionLabel != null) 8.dp else 16.dp,
                top = 8.dp, bottom = 8.dp,
            ),
        ) {
            Text(
                text = data.visuals.message,
                color = Color(prefs.flashText),
                fontSize = prefs.flashTextSizeSp.sp,
                fontWeight = FontWeight(prefs.flashFontWeight),
                modifier = Modifier.weight(1f, fill = false).padding(vertical = 4.dp),
            )
            data.visuals.actionLabel?.let { label ->
                Spacer(Modifier.width(12.dp))
                Surface(
                    onClick = { data.performAction() },
                    color = Color.Transparent,
                    contentColor = Color(prefs.flashText),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color(prefs.flashBorder)),
                ) {
                    Text(
                        text = label,
                        color = Color(prefs.flashText),
                        fontSize = prefs.flashTextSizeSp.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }
            if (data.visuals.withDismissAction) {
                IconButton(onClick = { data.dismiss() }) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = tr("Dismiss"),
                        tint = Color(prefs.flashText),
                    )
                }
            }
        }
    }
}

/** Drop-in replacement for `SnackbarHost(state)` that renders every message via [ThemedSnackbar]. */
@Composable
fun ThemedSnackbarHost(hostState: SnackbarHostState) {
    SnackbarHost(hostState) { data -> ThemedSnackbar(data) }
}
