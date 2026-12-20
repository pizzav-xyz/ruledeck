package com.sysadmindoc.ruledeck.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role

/** Use the workspace color roles unless a caller supplies its own Material colors. */
@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    colors: ButtonColors? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) = androidx.compose.material3.Button(
    onClick, modifier, enabled, shape,
    colors = colors ?: ButtonDefaults.buttonColors(
        containerColor = role(UiRole.BUTTON_MAIN_FRAME),
        contentColor = role(UiRole.BUTTON_MAIN_LABEL),
    ),
    border = border,
    contentPadding = contentPadding,
    content = content,
)
@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    colors: ButtonColors? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) = FilledTonalButton(
    onClick, modifier, enabled, shape,
    colors = colors ?: ButtonDefaults.filledTonalButtonColors(
        containerColor = role(UiRole.BUTTON_FRAME),
        contentColor = role(UiRole.BUTTON_LABEL),
    ),
    border = border,
    contentPadding = contentPadding,
    content = content,
)

@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    colors: ButtonColors? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    content: @Composable RowScope.() -> Unit,
) = androidx.compose.material3.TextButton(
    onClick, modifier, enabled, shape,
    colors = colors ?: ButtonDefaults.textButtonColors(),
    border = border,
    contentPadding = contentPadding,
    content = content,
)

@Composable
fun destructiveButtonColors(): ButtonColors = ButtonDefaults.textButtonColors(
    contentColor = role(UiRole.DELETE),
)
