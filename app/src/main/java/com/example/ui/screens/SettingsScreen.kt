package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserPreferences
import com.example.data.model.ALGrade
import com.example.data.model.Subject
import com.example.data.model.ThemeMode
import com.example.ui.components.GradeBadge
import com.example.ui.components.subjectColor
import com.example.ui.theme.LocalSubjectPalette
import com.example.ui.theme.NumericScoreSmall
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    totalPapers: Int,
    onThemeModeChange: (ThemeMode) -> Unit,
    onOverallTargetChange: (Double) -> Unit,
    onSubjectTargetChange: (Subject, Double) -> Unit,
    onAddTeacher: (String) -> Unit,
    onRemoveTeacher: (String) -> Unit,
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit,
    onImportBackup: () -> Unit,
    onLoadSampleData: () -> Unit,
    onClearAllData: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var newTeacherName by remember { mutableStateOf("") }
    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear all paper records?") },
            text = { Text("This will permanently delete all $totalPapers saved papers from this device. Export a JSON/CSV backup first if you want to keep them.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAllData()
                        showClearDialog = false
                    },
                    modifier = Modifier.testTag("confirm_clear_all_button"),
                ) {
                    Text("Delete All", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Target / Goal Setter
            item {
                SettingsSectionCard(
                    title = "Target Score Goals",
                    subtitle = "Displayed as dashed lines on your analytics graphs",
                    icon = Icons.Rounded.Flag,
                    accent = LocalSubjectPalette.current.gradeA,
                ) {
                    GoalSliderRow(
                        label = "Overall Target",
                        value = prefs.targetOverall,
                        color = MaterialTheme.colorScheme.primary,
                        onValueChange = onOverallTargetChange,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    GoalSliderRow(
                        label = "Physics",
                        value = prefs.targetPhysics,
                        color = subjectColor(Subject.PHYSICS),
                        onValueChange = { onSubjectTargetChange(Subject.PHYSICS, it) },
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    GoalSliderRow(
                        label = "Chemistry",
                        value = prefs.targetChemistry,
                        color = subjectColor(Subject.CHEMISTRY),
                        onValueChange = { onSubjectTargetChange(Subject.CHEMISTRY, it) },
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    GoalSliderRow(
                        label = "Combined Maths",
                        value = prefs.targetMaths,
                        color = subjectColor(Subject.COMBINED_MATHS),
                        onValueChange = { onSubjectTargetChange(Subject.COMBINED_MATHS, it) },
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Sri Lankan G.C.E. A/L Grading Scale",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        listOf(
                            ALGrade.A to "75%+",
                            ALGrade.B to "65%+",
                            ALGrade.C to "55%+",
                            ALGrade.S to "35%+",
                            ALGrade.F to "<35%",
                        ).forEach { (grade, range) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                GradeBadge(grade = grade)
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = range,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            // 2. Appearance (Light / Dark / System)
            item {
                SettingsSectionCard(
                    title = "Appearance",
                    subtitle = "Choose Light, Dark, or follow your device theme",
                    icon = Icons.Rounded.Palette,
                    accent = MaterialTheme.colorScheme.primary,
                ) {
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_theme_selector"),
                    ) {
                        ThemeMode.entries.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = prefs.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = ThemeMode.entries.size,
                                ),
                                label = { Text(mode.label) },
                            )
                        }
                    }
                }
            }

            // 3. Saved Teachers Manager
            item {
                SettingsSectionCard(
                    title = "Saved Teachers / Sirs",
                    subtitle = "Quickly tag and compare tuition papers by teacher",
                    icon = Icons.Rounded.Person,
                    accent = LocalSubjectPalette.current.maths,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = newTeacherName,
                            onValueChange = { newTeacherName = it },
                            placeholder = { Text("e.g., Nimal Perera Sir") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_add_teacher_input"),
                        )
                        Button(
                            onClick = {
                                if (newTeacherName.isNotBlank()) {
                                    onAddTeacher(newTeacherName.trim())
                                    newTeacherName = ""
                                }
                            },
                            enabled = newTeacherName.isNotBlank(),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("settings_add_teacher_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.cd_add_teacher),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    if (prefs.savedTeachers.isEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No teachers saved yet. Names you enter when logging papers are added automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            prefs.savedTeachers.forEach { teacher ->
                                InputChip(
                                    selected = false,
                                    onClick = {},
                                    label = { Text(teacher) },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { onRemoveTeacher(teacher) },
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = stringResource(R.string.cd_remove_teacher),
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // 4. Data Persistence & Backup
            item {
                SettingsSectionCard(
                    title = "Data & Backup",
                    subtitle = "Stored locally on device · Export or restore anytime",
                    icon = Icons.Rounded.Storage,
                    accent = LocalSubjectPalette.current.chemistry,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onExportJson,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("export_json_button"),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_export_json))
                        }

                        OutlinedButton(
                            onClick = onExportCsv,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("export_csv_button"),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TableChart,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_export_csv))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = onImportBackup,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("import_backup_button"),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Upload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Import JSON / CSV Backup")
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onLoadSampleData,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_load_sample_button"),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Load Sample A/L Papers")
                    }

                    if (totalPapers > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(
                            onClick = { showClearDialog = true },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_clear_all_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteForever,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Clear all records ($totalPapers)")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    content: @Composable () -> Unit,
) {
    val palette = LocalSubjectPalette.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, palette.subtleBorder, MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(accent.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun GoalSliderRow(
    label: String,
    value: Double,
    color: Color,
    onValueChange: (Double) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${value.roundToInt()}% (${ALGrade.fromPercentage(value).letter})",
                style = NumericScoreSmall.copy(fontWeight = FontWeight.Bold),
                color = color,
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange((it / 5f).roundToInt() * 5f.toDouble()) },
            valueRange = 35f..95f,
            steps = 11,
            colors = SliderDefaults.colors(
                thumbColor = color,
                activeTrackColor = color,
                inactiveTrackColor = color.copy(alpha = 0.18f),
            ),
        )
    }
}
