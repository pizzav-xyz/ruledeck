package com.sysadmindoc.ruledeck.ui.theme

import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale

@Composable
fun ThemedSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    /** In menus the whole row handles the tap. */
    compact: Boolean = false,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = if (compact) modifier.scale(0.85f) else modifier,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedTrackColor = role(UiRole.SWITCH_ON_FRAME),
            checkedThumbColor = role(UiRole.SWITCH_ON_DOT),
            uncheckedBorderColor = role(UiRole.SWITCH_OFF_FRAME),
            uncheckedThumbColor = role(UiRole.SWITCH_OFF_DOT),
        ),
    )
}
