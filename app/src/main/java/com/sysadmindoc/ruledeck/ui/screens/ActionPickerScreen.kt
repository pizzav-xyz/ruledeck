package com.sysadmindoc.ruledeck.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sysadmindoc.ruledeck.R
import com.sysadmindoc.ruledeck.core.actions.ActionMetadata
import com.sysadmindoc.ruledeck.core.actions.ActionMetadataRegistry
import com.sysadmindoc.ruledeck.core.capabilities.ActionCapability
import com.sysadmindoc.ruledeck.core.capabilities.ActionCapabilityRegistry
import com.sysadmindoc.ruledeck.core.capabilities.CapabilityLevel
import com.sysadmindoc.ruledeck.core.capabilities.CapabilityState
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.components.Button
import com.sysadmindoc.ruledeck.ui.components.IconRole
import com.sysadmindoc.ruledeck.ui.components.RoleIcon
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role
import com.sysadmindoc.ruledeck.ui.utils.expandCollapseToggle

/**
 * The icon of an action category and the role that colours it — shared by both action pickers, so a
 * category looks the same wherever its actions are listed. Chosen from the category's name; a
 * category added later falls back to a neutral bolt until it is given a line here.
 */
internal fun actionCategoryIcon(category: String): Pair<ImageVector, IconRole> = when (category) {
    "Alert" -> Icons.Filled.NotificationsActive to IconRole.WRITE
    "App" -> Icons.Filled.Apps to IconRole.VIEW
    "Battery" -> Icons.Filled.BatteryFull to IconRole.VIEW
    "Calendar" -> Icons.Filled.CalendarMonth to IconRole.VIEW
    "Calls" -> Icons.Filled.Call to IconRole.CONNECT
    "Display" -> Icons.Filled.BrightnessMedium to IconRole.VIEW
    "File" -> Icons.Filled.InsertDriveFile to IconRole.SHARE
    "Flow" -> Icons.Filled.AccountTree to IconRole.CONNECT
    "Focus" -> Icons.Filled.DoNotDisturbOn to IconRole.BLOCK
    "Habits" -> Icons.Filled.Repeat to IconRole.PERSON
    "Health" -> Icons.Filled.MonitorHeart to IconRole.PERSON
    "Import" -> Icons.Filled.Download to IconRole.SHARE
    "Interface" -> Icons.Filled.Dashboard to IconRole.VIEW
    "Location", "Location-lite" -> Icons.Filled.LocationOn to IconRole.VIEW
    "Media" -> Icons.Filled.MusicNote to IconRole.CONNECT
    "Network" -> Icons.Filled.Wifi to IconRole.SHARE
    "Notification" -> Icons.Filled.Notifications to IconRole.WRITE
    "Plugin" -> Icons.Filled.Extension to IconRole.CONNECT
    "Safety" -> Icons.Filled.HealthAndSafety to IconRole.BLOCK
    "Script" -> Icons.Filled.Code to IconRole.WRITE
    "Settings" -> Icons.Filled.Settings to IconRole.VIEW
    "Sleep" -> Icons.Filled.Bedtime to IconRole.PERSON
    "System" -> Icons.Filled.PhoneAndroid to IconRole.VIEW
    "Tasks" -> Icons.Filled.PlayArrow to IconRole.CONNECT
    "Text" -> Icons.Filled.TextFields to IconRole.WRITE
    "Variable" -> Icons.Filled.DataObject to IconRole.WRITE
    else -> Icons.Filled.Bolt to IconRole.VIEW
}

@Composable
internal fun ActionSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    label: String,
    hint: String? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text(label) },
        placeholder = hint?.let { { Text(it) } },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = if (query.isEmpty()) null else {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_picker_clear_search))
                }
            }
        },
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

@Composable
internal fun ActionCategoryBadge(category: String) {
    val (icon, role) = actionCategoryIcon(category)
    Box(
        modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.surfaceContainerLowest, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        RoleIcon(icon, role, Modifier.size(24.dp))
    }
}

@Composable
internal fun ActionDestination(taskName: String) {
    Text(
        "For $taskName",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
internal fun ActionPickerTitle(taskName: String) {
    Column {
        Text(tr("Choose an action"), maxLines = 1, overflow = TextOverflow.Ellipsis)
        ActionDestination(taskName)
    }
}

/**
 * Full-screen action picker (advanced mode). Actions are foldable by category; expanding a category
 * rolls out its actions, and expanding an action shows its full description and fields before adding.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedActionPickerScreen(
    taskName: String,
    onDismiss: () -> Unit,
    onSelect: (ActionMetadata) -> Unit,
) {
    BackHandler(onBack = onDismiss)
    val actionGroups = remember {
        ActionMetadataRegistry.all()
            .groupBy { it.category }
            .toSortedMap()
            .map { (category, actions) -> category to actions.sortedBy { it.name } }
    }
    val expandedCategories = remember { mutableStateMapOf<String, Boolean>() }
    val expandedActions = remember { mutableStateMapOf<String, Boolean>() }
    var query by remember { mutableStateOf("") }
    val filteredGroups = if (query.isBlank()) {
        actionGroups
    } else {
        actionGroups.mapNotNull { (category, actions) ->
            val matches = actions.filter {
                it.name.contains(query, ignoreCase = true) ||
                    category.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true) ||
                    tr(it.name).contains(query, ignoreCase = true) ||
                    tr(category).contains(query, ignoreCase = true) ||
                    tr(it.description).contains(query, ignoreCase = true)
            }
            if (matches.isEmpty()) null else category to matches
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { ActionPickerTitle(taskName) },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Back"))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "search") {
                ActionSearchField(query, { query = it }, tr("Search actions"))
            }
            if (filteredGroups.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.action_picker_no_results),
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            filteredGroups.forEach { (category, actions) ->
                // While searching, force categories open so matches are visible.
                val categoryExpanded = query.isNotBlank() || expandedCategories[category] == true
                item(key = "cat-$category") {
                    ActionCategoryHeader(
                        category = category,
                        count = actions.size,
                        expanded = categoryExpanded,
                        onToggle = if (query.isNotBlank()) null else {
                            { expandedCategories[category] = !categoryExpanded }
                        },
                    )
                }
                if (categoryExpanded) {
                    items(actions, key = { it.id }) { metadata ->
                        ActionAccordionItem(
                            metadata = metadata,
                            capability = ActionCapabilityRegistry.get(metadata.id),
                            expanded = expandedActions[metadata.id] == true,
                            onToggle = { expandedActions[metadata.id] = expandedActions[metadata.id] != true },
                            onConfigure = { onSelect(metadata) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ActionCategoryHeader(
    category: String,
    count: Int,
    expanded: Boolean = true,
    onToggle: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    // Search results and the dialog group actions under static headings, not folding controls.
    val header = if (onToggle == null) {
        Modifier.padding(vertical = 4.dp)
    } else {
        Modifier.clip(MaterialTheme.shapes.large)
            .background(if (expanded) colors.secondaryContainer else colors.surfaceContainerLow)
            .expandCollapseToggle(expanded, onToggle)
            .padding(12.dp)
    }
    Row(
        modifier = Modifier.fillMaxWidth().semantics { heading() }.then(header),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ActionCategoryBadge(category)
        Text(
            tr(category),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            color = if (onToggle != null && expanded) colors.onSecondaryContainer else colors.onSurface,
        )
        Text(
            "$count",
            modifier = Modifier.background(colors.surfaceContainerHighest, CircleShape)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurfaceVariant,
        )
        if (onToggle != null) {
            Icon(
                if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = if (expanded) colors.onSecondaryContainer else colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ActionAccordionItem(
    metadata: ActionMetadata,
    capability: ActionCapability,
    expanded: Boolean,
    onToggle: () -> Unit,
    onConfigure: () -> Unit,
) {
    // Live capability state — same checks the Setup tab uses — so the note is red+fix only when the
    // requirement is genuinely not met, and a yellow FYI when it is.
    val context = LocalContext.current
    val met = if (metadata.id == "shell.run") CapabilityState.shizukuItself(context, live = false) else CapabilityState.isMet(capability.requirement, context)
    val effectiveLevel = if (met) CapabilityLevel.Supported else capability.level
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(if (expanded) colors.surfaceContainerHigh else colors.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().expandCollapseToggle(expanded, onToggle).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                tr(metadata.name),
                modifier = Modifier.weight(1f),
                style = if (expanded) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )
            if (effectiveLevel != CapabilityLevel.Supported) {
                Text(
                    if (effectiveLevel == CapabilityLevel.Unsupported) tr("Unsupported") else tr("Setup"),
                    style = MaterialTheme.typography.labelMedium,
                    color = role(UiRole.WARNING),
                )
            }
            Icon(
                if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = if (expanded) colors.primary else colors.onSurfaceVariant,
            )
        }
        if (expanded) {
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(tr(metadata.description), style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
                CapabilityNote(capability, actionType = metadata.id)
                if (metadata.fields.isNotEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = colors.surfaceContainerLow,
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (metadata.id == "var.set") {
                                Text(tr("Example: %FOCUSSTATUS = Ready"), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    tr("An all-caps name keeps the value across runs. To copy another variable’s value, enter its name with %, like %SOURCE."),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant,
                                )
                            } else {
                                Text(tr("What to enter"), style = MaterialTheme.typography.titleSmall, color = colors.primary)
                                metadata.fields.forEach { field ->
                                    Column {
                                        Text(
                                            tr(field.label) + if (field.required) " *" else "",
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        field.hint?.let {
                                            Text(tr(it), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Button(onClick = onConfigure, enabled = capability.canAdd, modifier = Modifier.fillMaxWidth()) {
                    Text(tr("Configure"))
                }
            }
        }
    }
}
