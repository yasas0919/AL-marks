package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.HistorySortOrder
import com.example.data.model.PaperCategory
import com.example.data.model.PaperEntry
import com.example.data.model.Subject
import com.example.ui.components.PaperRowCard
import com.example.ui.theme.LocalSubjectPalette

@Composable
fun HistoryScreen(
    allPapers: List<PaperEntry>,
    availableTeachers: List<String>,
    onEditPaper: (PaperEntry) -> Unit,
    onDeletePaper: (PaperEntry) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var searchQuery by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf<Subject?>(null) }
    var selectedCategory by remember { mutableStateOf<PaperCategory?>(null) }
    var selectedTeacher by remember { mutableStateOf<String?>(null) }
    var sortOrder by remember { mutableStateOf(HistorySortOrder.DATE_DESC) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showTeacherMenu by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<PaperEntry?>(null) }

    val filteredPapers = remember(allPapers, searchQuery, selectedSubject, selectedCategory, selectedTeacher, sortOrder) {
        val q = searchQuery.trim().lowercase()
        val matched = allPapers.filter { p ->
            val matchSubject = selectedSubject == null || p.subjectEnum == selectedSubject
            val matchCategory = selectedCategory == null || p.categoryEnum == selectedCategory
            val matchTeacher = selectedTeacher == null || p.teacherName.equals(selectedTeacher, ignoreCase = true)
            val matchQuery = q.isEmpty() ||
                p.displayTitle.lowercase().contains(q) ||
                p.title.lowercase().contains(q) ||
                p.subjectEnum.label.lowercase().contains(q) ||
                (p.mathsSectionEnum?.label?.lowercase()?.contains(q) == true) ||
                (p.teacherName?.lowercase()?.contains(q) == true) ||
                (p.year?.toString()?.contains(q) == true)
            matchSubject && matchCategory && matchTeacher && matchQuery
        }
        when (sortOrder) {
            HistorySortOrder.DATE_DESC -> matched.sortedWith(compareByDescending<PaperEntry> { it.dateIso }.thenByDescending { it.createdAtMillis })
            HistorySortOrder.DATE_ASC -> matched.sortedWith(compareBy<PaperEntry> { it.dateIso }.thenBy { it.createdAtMillis })
            HistorySortOrder.SCORE_DESC -> matched.sortedByDescending { it.totalPercentage }
            HistorySortOrder.SCORE_ASC -> matched.sortedBy { it.totalPercentage }
        }
    }

    pendingDelete?.let { toDelete ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete paper?") },
            text = { Text("Remove \"${toDelete.displayTitle}\" from your history? You can undo right after deleting.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePaper(toDelete)
                        pendingDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_paper_button"),
                ) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Search bar + Sort button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search title, teacher, year...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.cd_search),
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.cd_clear_search),
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("history_search_input"),
                    )

                    Box {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.border(
                                1.dp,
                                MaterialTheme.colorScheme.outline,
                                MaterialTheme.shapes.medium,
                            ),
                        ) {
                            IconButton(
                                onClick = { showSortMenu = true },
                                modifier = Modifier.testTag("history_sort_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Sort,
                                    contentDescription = stringResource(R.string.cd_sort),
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                        ) {
                            HistorySortOrder.entries.forEach { order ->
                                DropdownMenuItem(
                                    text = { Text(order.label) },
                                    onClick = {
                                        sortOrder = order
                                        showSortMenu = false
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // Filter Chips Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Subject.entries.forEach { subj ->
                        FilterChip(
                            selected = selectedSubject == subj,
                            onClick = {
                                selectedSubject = if (selectedSubject == subj) null else subj
                            },
                            label = { Text(subj.shortLabel) },
                            modifier = Modifier.testTag("history_filter_${subj.name.lowercase()}"),
                        )
                    }

                    PaperCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                selectedCategory = if (selectedCategory == cat) null else cat
                                if (cat == PaperCategory.PAST_PAPER) selectedTeacher = null
                            },
                            label = { Text(cat.shortLabel) },
                            modifier = Modifier.testTag("history_filter_${cat.name.lowercase()}"),
                        )
                    }

                    if (availableTeachers.isNotEmpty() && selectedCategory != PaperCategory.PAST_PAPER) {
                        Box {
                            FilterChip(
                                selected = selectedTeacher != null,
                                onClick = { showTeacherMenu = true },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowDropDown,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                label = { Text(selectedTeacher ?: "Teacher") },
                            )
                            DropdownMenu(
                                expanded = showTeacherMenu,
                                onDismissRequest = { showTeacherMenu = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text("All teachers") },
                                    onClick = {
                                        selectedTeacher = null
                                        showTeacherMenu = false
                                    },
                                )
                                availableTeachers.forEach { teacher ->
                                    DropdownMenuItem(
                                        text = { Text(teacher) },
                                        onClick = {
                                            selectedTeacher = teacher
                                            showTeacherMenu = false
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Count summary line
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${filteredPapers.size} paper${if (filteredPapers.size == 1) "" else "s"} · ${sortOrder.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (selectedSubject != null || selectedCategory != null || selectedTeacher != null || searchQuery.isNotBlank()) {
                        TextButton(
                            onClick = {
                                searchQuery = ""
                                selectedSubject = null
                                selectedCategory = null
                                selectedTeacher = null
                            },
                        ) {
                            Text("Reset filters", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            if (filteredPapers.isEmpty()) {
                item {
                    val palette = LocalSubjectPalette.current
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, palette.subtleBorder, MaterialTheme.shapes.large),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HistoryEdu,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(42.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (allPapers.isEmpty()) "No papers logged yet" else "No matching papers",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (allPapers.isEmpty()) {
                                    "Tap the + Log Paper button to record your first exam paper."
                                } else {
                                    "Adjust your search query or filter chips."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(filteredPapers, key = { it.id }) { paper ->
                    PaperRowCard(
                        paper = paper,
                        onClick = { onEditPaper(paper) },
                        trailing = {
                            Spacer(modifier = Modifier.width(2.dp))
                            IconButton(
                                onClick = { pendingDelete = paper },
                                modifier = Modifier.testTag("delete_paper_${paper.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.action_delete),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        },
                    )
                }
            }
        }
    }
}
