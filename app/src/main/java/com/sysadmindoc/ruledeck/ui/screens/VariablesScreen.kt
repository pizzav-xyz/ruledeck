package com.sysadmindoc.ruledeck.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sysadmindoc.ruledeck.R
import com.sysadmindoc.ruledeck.core.engine.variables.VariableGuard
import com.sysadmindoc.ruledeck.core.model.Project
import com.sysadmindoc.ruledeck.core.model.ProjectFilter
import com.sysadmindoc.ruledeck.core.model.Variable
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.components.AlertDialog
import com.sysadmindoc.ruledeck.ui.components.Button
import com.sysadmindoc.ruledeck.ui.components.ItemNoteSection
import com.sysadmindoc.ruledeck.ui.components.OutlinedButton
import com.sysadmindoc.ruledeck.ui.components.SelectionBar
import com.sysadmindoc.ruledeck.ui.components.SelectionCheck
import com.sysadmindoc.ruledeck.ui.components.selectableItem
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import com.sysadmindoc.ruledeck.ui.theme.ThemedSwitch
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role
import com.sysadmindoc.ruledeck.ui.utils.expandCollapseToggle

private val SENSITIVE_NAMES = setOf("password", "token", "secret", "key", "credential", "auth")

private fun isSensitive(name: String): Boolean =
    SENSITIVE_NAMES.any { name.lowercase().contains(it) }

/** Stable selection key for a variable (name alone isn't unique across scopes). */
fun variableKey(v: Variable): String = "${v.projectId}:${v.name}"

@Composable
fun VariablesScreen(
    variables: List<Variable>,
    contentPadding: PaddingValues,
    projects: List<Project>,
    projectFilter: ProjectFilter,
    onSelectProject: (ProjectFilter) -> Unit,
    onReorderProjects: (List<Long>) -> Unit,
    onUpdate: (projectId: Long, name: String, value: String) -> Unit,
    onDelete: (projectId: Long, name: String) -> Unit,
    onMessage: (String) -> Unit,
    expandedVars: SnapshotStateMap<String, Boolean>,
    selectedKeys: Set<String>,
    onLongPressVar: (Variable) -> Unit,
    onToggleSelectVar: (Variable) -> Unit,
    onSelectAllVars: () -> Unit,
    onClearVarSelection: () -> Unit,
    onDeleteSelectedVars: () -> Unit,
    deadGlobals: DeadGlobalsReport,
    onCleanupDeadGlobals: () -> Unit,
    contentLoaded: Boolean = true,
) {
    // An unread database and an empty one look identical from here, so without this a cold start
    // with stored variables flashes the empty state before Room's first emission.
    if (!contentLoaded) {
        ContentLoadingState(contentPadding)
        return
    }
    var searchQuery by remember { mutableStateOf("") }
    var editTarget by remember { mutableStateOf<Variable?>(null) }
    var cleanupExpanded by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val selectionActive = selectedKeys.isNotEmpty()

    val filtered = remember(variables, searchQuery) {
        if (searchQuery.isBlank()) variables
        else variables.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.value.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(contentPadding)) {
        if (selectionActive) {
            SelectionBar(
                count = selectedKeys.size,
                total = variables.size,
                onSelectAll = onSelectAllVars,
                onClear = onClearVarSelection,
                onDelete = onDeleteSelectedVars,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val searchColor = MaterialTheme.colorScheme.surfaceContainerHigh
            val searchHint = tr("Search variables")
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.weight(1f).semantics { contentDescription = searchHint },
                placeholder = { Text(searchHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = tr("Empty the search field"))
                        }
                    }
                } else null,
                shape = CircleShape,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = searchColor,
                    unfocusedContainerColor = searchColor,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
            )
            val dead = deadGlobals.deadCount
            BadgedBox(
                badge = {
                    if (dead > 0) {
                        Badge(
                            modifier = Modifier.clearAndSetSemantics {},
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        ) {
                            Text(dead.toString())
                        }
                    }
                },
            ) {
                FilledTonalIconToggleButton(
                    checked = cleanupExpanded,
                    onCheckedChange = {
                        cleanupExpanded = it
                        if (it) listState.requestScrollToItem(0)
                    },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        Icons.Filled.CleaningServices,
                        contentDescription = if (dead > 0) tr("Clean up dead globals (%1\$s)", dead) else tr("Clean up dead globals"),
                    )
                }
            }
        }
        if (projects.isNotEmpty()) {
            ProjectFilterChips(projects, projectFilter, onSelectProject, onReorderProjects)
        }

        val sectionExpanded = remember { mutableStateMapOf<String, Boolean>() }
        val sections = remember(filtered) {
            filtered.groupBy { if (it.projectId == 0L) "Global" else "Project-global" }
                .toList()
                .sortedBy { (label, _) -> if (label == "Global") 0 else 1 }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (cleanupExpanded) {
                item(key = "cleanup") {
                    DeadGlobalsSection(deadGlobals, projects, onCleanupDeadGlobals) { cleanupExpanded = false }
                }
            }
            if (filtered.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = if (variables.isEmpty()) tr("No global variables set") else tr("No matches"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
            sections.forEach { (label, vars) ->
                val open = sectionExpanded[label] != false
                item(key = "scope:$label") {
                    ScopeSectionHeader(
                        label = label,
                        count = vars.size,
                        expanded = open,
                        onToggle = { sectionExpanded[label] = sectionExpanded[label] == false },
                    )
                }
                if (open) {
                    itemsIndexed(vars, key = { _, variable -> variableKey(variable) }) { index, variable ->
                        val key = variableKey(variable)
                        val top = if (index == 0) 24.dp else 4.dp
                        val bottom = if (index == vars.lastIndex) 24.dp else 4.dp
                        VariableRow(
                            variable = variable,
                            shape = RoundedCornerShape(top, top, bottom, bottom),
                            selectionActive = selectionActive,
                            selected = key in selectedKeys,
                            expanded = expandedVars[key] == true,
                            onToggleExpanded = { expandedVars[key] = expandedVars[key] != true },
                            onLongPress = { onLongPressVar(variable) },
                            onToggleSelect = { onToggleSelectVar(variable) },
                            onEdit = { editTarget = variable },
                            onDelete = { onDelete(variable.projectId, variable.name) },
                        )
                    }
                }
            }
        }
    }

    editTarget?.let { target ->
        EditVariableDialog(
            variable = target,
            onDismiss = { editTarget = null },
            onSave = { newValue ->
                onUpdate(target.projectId, target.name, newValue)
                editTarget = null
                onMessage(tr("Updated %1\$s", target.name))
            },
        )
    }
}

/** Workspace-wide cleanup isn't scoped to the current project or search. */
@Composable
private fun DeadGlobalsSection(
    report: DeadGlobalsReport,
    projects: List<Project>,
    onCleanup: () -> Unit,
    onCollapse: () -> Unit,
) {
    var showShadow by rememberSaveable { mutableStateOf(false) }
    var showOrphan by rememberSaveable { mutableStateOf(false) }
    var showDangling by rememberSaveable { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    val dead = report.deadCount
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .expandCollapseToggle(true, onCollapse)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = tr("Clean up dead globals"),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Icon(Icons.Filled.ExpandLess, contentDescription = tr("Collapse cleanup"))
            }
            Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                // Each category is tappable to reveal exactly which variables it covers.
                DeadCatRow(tr("Shadow-copies (dup of a project-global)"), report.shadowCopies.size, tr("delete"),
                    report.shadowCopies.isNotEmpty(), showShadow) { showShadow = !showShadow }
                if (showShadow) {
                    val projName = remember(projects) { projects.associate { it.id to it.name } }
                    report.shadowCopies.forEach { s ->
                        DeadItemRow("%${s.variable.name}", "→ ${projName[s.twinProjectId] ?: tr("project #%1\$s", s.twinProjectId)}", s.variable.value)
                    }
                }
                DeadCatRow(tr("Orphans (referenced nowhere)"), report.orphans.size, tr("delete"),
                    report.orphans.isNotEmpty(), showOrphan) { showOrphan = !showOrphan }
                if (showOrphan) report.orphans.forEach { v -> DeadItemRow("%${v.name}", "", v.value) }
                DeadCatRow(tr("Dangling project-globals (dead project)"), report.dangling.size, tr("delete"),
                    report.dangling.isNotEmpty(), showDangling) { showDangling = !showDangling }
                if (showDangling) report.dangling.forEach { v -> DeadItemRow("%${v.name}", tr("✗ proj #%1\$s", v.projectId), v.value) }
                DeadCatRow(tr("Proper globals (in use)"), report.proper.size, tr("keep"), false, false, null)
                Button(
                    onClick = { confirm = true },
                    enabled = dead > 0,
                    modifier = Modifier.padding(top = 8.dp),
                ) { Text(if (dead == 1) tr("Delete 1 dead global") else if (dead > 0) tr("Delete %1\$s dead globals", dead) else tr("Nothing to clean")) }
            }
        }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(if (dead == 1) tr("Delete 1 dead global?") else tr("Delete %1\$s dead globals?", dead)) },
            text = { Text(tr("%1\$s shadow-copies + %2\$s orphans + %3\$s dangling (dead-project) globals. %4\$s proper globals stay; every live project copy is untouched.", report.shadowCopies.size, report.orphans.size, report.dangling.size, report.proper.size)) },
            confirmButton = { Button(onClick = { confirm = false; onCleanup() }) { Text(tr("Delete")) } },
            dismissButton = { OutlinedButton(onClick = { confirm = false }) { Text(tr("Cancel")) } },
        )
    }
}

/** Category summary: label · count · action. Only nonempty cleanup categories unfold. */
@Composable
private fun DeadCatRow(label: String, count: Int, action: String, highlight: Boolean, expanded: Boolean, onToggle: (() -> Unit)?) {
    val toggle = onToggle?.takeIf { count > 0 }
    Row(
        Modifier.fillMaxWidth()
            .then(if (toggle != null) Modifier.expandCollapseToggle(expanded, toggle) else Modifier)
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (toggle != null) {
            Icon(
                if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Spacer(Modifier.width(24.dp))
        }
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text("$count  $action", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** One dead variable's detail line: `%name` · where (twin project, for a shadow) · value. */
@Composable
private fun DeadItemRow(name: String, where: String, value: String) {
    // A variable's name wears the colour it has in the list below — the settable "variable name" colour.
    val themePrefs by ThemeStore.state.collectAsState()
    Row(
        Modifier.fillMaxWidth().padding(start = 26.dp, top = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(name, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold, color = Color(themePrefs.varNameColor), maxLines = 1)
        if (where.isNotEmpty()) {
            Text(where, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
        Text(value, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ScopeSectionHeader(label: String, count: Int, expanded: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .expandCollapseToggle(expanded, onToggle)
            .heightIn(min = 56.dp)
            .padding(start = 8.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = tr(label),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f, fill = false).semantics { heading() },
            )
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                )
            }
        }
        Icon(
            if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
            contentDescription = if (expanded) tr("Collapse %1\$s", tr(label)) else tr("Expand %1\$s", tr(label)),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun VariableRow(
    variable: Variable,
    shape: RoundedCornerShape,
    selectionActive: Boolean,
    selected: Boolean,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onLongPress: () -> Unit,
    onToggleSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val themePrefs by ThemeStore.state.collectAsState()
    // The protection of this NAME on this phone (VariableGuard); kept on the phone only.
    var guardLevel by remember(variable.name) { mutableStateOf(VariableGuard.level(variable.name)) }
    val value = when {
        isSensitive(variable.name) -> "***"
        expanded -> variable.value
        else -> variable.value.ifBlank { "—" }
    }
    Surface(
        shape = shape,
        color = when {
            selected -> MaterialTheme.colorScheme.secondaryContainer
            expanded -> MaterialTheme.colorScheme.surfaceContainerHigh
            else -> MaterialTheme.colorScheme.surfaceContainerLow
        },
        modifier = Modifier.fillMaxWidth().animateContentSize(),
    ) {
        Column(
            modifier = Modifier.selectableItem(
                selectionActive = selectionActive,
                onLongPress = onLongPress,
                onToggleSelect = onToggleSelect,
                onTapNormal = onToggleExpanded,
            ).padding(horizontal = 16.dp, vertical = 10.dp + themePrefs.varRowPadDp.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (selectionActive) {
                    SelectionCheck(selected)
                } else {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape) {
                        Icon(Icons.Filled.DataObject, contentDescription = null, modifier = Modifier.padding(10.dp).size(20.dp))
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(themePrefs.varRowPadDp.dp),
                ) {
                    Text(
                        text = "%${variable.name}",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = themePrefs.varNameSizeSp.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(themePrefs.varNameColor),
                        fontFamily = FontFamily.Monospace,
                        maxLines = if (expanded) Int.MAX_VALUE else 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics {
                            onClick {
                                if (selectionActive) onToggleSelect() else onToggleExpanded()
                                true
                            }
                            onLongClick { onLongPress(); true }
                        },
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyLarge,
                        fontSize = themePrefs.varValueSizeSp.sp,
                        color = Color(themePrefs.varValueColor),
                        maxLines = if (expanded) Int.MAX_VALUE else 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (guardLevel != VariableGuard.Level.NONE) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = if (guardLevel == VariableGuard.Level.LOCKED) tr("Locked") else tr("Protected from imports"),
                        tint = role(if (guardLevel == VariableGuard.Level.LOCKED) UiRole.ICON_BLOCK else UiRole.DIM_GOLD),
                        modifier = Modifier.size(18.dp),
                    )
                }
                Icon(
                    if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) tr("Collapse variable") else tr("Expand variable"),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (expanded) {
                ItemNoteSection("vars", variableKey(variable))
                Text(
                    text = if (variable.projectId == 0L) tr("super-global") else tr("project-global"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                GuardSwitch(
                    label = tr("Imports cannot change it"),
                    note = tr("No bundle, restore or command over adb changes or deletes it. Tasks still write it."),
                    checked = guardLevel != VariableGuard.Level.NONE,
                    onChange = { on ->
                        guardLevel = if (on) VariableGuard.Level.IMPORT else VariableGuard.Level.NONE
                        VariableGuard.setLevel(variable.name, guardLevel)
                    },
                )
                GuardSwitch(
                    label = tr("Tasks cannot change it either"),
                    note = tr("Only this tab changes it. A task that tries fails and says so."),
                    checked = guardLevel == VariableGuard.Level.LOCKED,
                    onChange = { on ->
                        guardLevel = if (on) VariableGuard.Level.LOCKED else VariableGuard.Level.IMPORT
                        VariableGuard.setLevel(variable.name, guardLevel)
                    },
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = tr("Edit variable"))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = tr("Delete variable"), tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

/** One protection switch of a variable's opened card: bold label, dim-gold note beneath, the switch at the right. */
@Composable
private fun GuardSwitch(label: String, note: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(note, style = MaterialTheme.typography.bodySmall, color = role(UiRole.DIM_GOLD))
        }
        Spacer(Modifier.width(8.dp))
        ThemedSwitch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun EditVariableDialog(
    variable: Variable,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var value by remember { mutableStateOf(variable.value) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("%${variable.name}") },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text(stringResource(R.string.variables_value_label, variable.name)) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            Button(onClick = { onSave(value) }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
