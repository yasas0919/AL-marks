package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ALGrade
import com.example.data.model.DateUtils
import com.example.data.model.MathsSection
import com.example.data.model.PaperCategory
import com.example.data.model.PaperEntry
import com.example.data.model.Subject
import com.example.data.model.formatPct
import com.example.data.model.formatScore
import com.example.ui.components.GradeBadge
import com.example.ui.components.subjectColor
import com.example.ui.components.subjectIcon
import com.example.ui.theme.LocalSubjectPalette
import com.example.ui.theme.NumericScoreLarge

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogPaperSheet(
    editingPaper: PaperEntry?,
    initialSubject: Subject?,
    savedTeachers: List<String>,
    onDismiss: () -> Unit,
    onSave: (PaperEntry) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = editingPaper != null

    var dateIso by remember(editingPaper) {
        mutableStateOf(editingPaper?.dateIso ?: DateUtils.todayIso())
    }
    var subject by remember(editingPaper, initialSubject) {
        mutableStateOf(editingPaper?.subjectEnum ?: initialSubject ?: Subject.PHYSICS)
    }
    var mathsSection by remember(editingPaper) {
        mutableStateOf(editingPaper?.mathsSectionEnum ?: MathsSection.PURE)
    }
    var category by remember(editingPaper) {
        mutableStateOf(editingPaper?.categoryEnum ?: PaperCategory.PAST_PAPER)
    }
    var year by remember(editingPaper) {
        mutableStateOf(editingPaper?.year ?: (DateUtils.currentYear() - 3).coerceAtMost(2024))
    }
    var teacherName by remember(editingPaper) {
        mutableStateOf(editingPaper?.teacherName.orEmpty())
    }
    var title by remember(editingPaper) {
        mutableStateOf(editingPaper?.title.orEmpty())
    }

    // Physics / Chemistry inputs
    var mcqMarksText by remember(editingPaper) {
        mutableStateOf(editingPaper?.mcqMarks?.formatScore().orEmpty())
    }
    var mcqMaxText by remember(editingPaper) {
        mutableStateOf(editingPaper?.mcqMax?.formatScore() ?: "50")
    }
    var essayMarksText by remember(editingPaper) {
        mutableStateOf(editingPaper?.essayMarks?.formatScore().orEmpty())
    }
    var essayMaxText by remember(editingPaper) {
        mutableStateOf(editingPaper?.essayMax?.formatScore() ?: "50")
    }

    // Combined Maths inputs
    var paperMarksText by remember(editingPaper) {
        mutableStateOf(editingPaper?.paperMarks?.formatScore().orEmpty())
    }
    var paperMaxText by remember(editingPaper) {
        mutableStateOf(editingPaper?.paperMax?.formatScore() ?: "100")
    }

    var durationText by remember(editingPaper) {
        mutableStateOf(editingPaper?.durationMinutes?.toString().orEmpty())
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showYearMenu by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val availableYears = remember { (DateUtils.currentYear() downTo 2000).toList() }

    // Live calculation preview
    val mcqVal = mcqMarksText.toDoubleOrNull()
    val mcqMaxVal = mcqMaxText.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 50.0
    val essayVal = essayMarksText.toDoubleOrNull()
    val essayMaxVal = essayMaxText.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 50.0
    val paperVal = paperMarksText.toDoubleOrNull()
    val paperMaxVal = paperMaxText.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 100.0

    val liveRawTotal: Double? = if (subject.hasMcqEssay) {
        if (mcqVal == null && essayVal == null) null
        else (mcqVal ?: 0.0) + (essayVal ?: 0.0)
    } else paperVal

    val liveRawMax: Double? = if (subject.hasMcqEssay) {
        val sum = (if (mcqVal != null) mcqMaxVal else 0.0) + (if (essayVal != null) essayMaxVal else 0.0)
        if (sum > 0.0) sum else null
    } else paperMaxVal

    val livePct: Double? = if (liveRawTotal != null && liveRawMax != null && liveRawMax > 0.0) {
        ((liveRawTotal / liveRawMax) * 100.0).coerceIn(0.0, 100.0)
    } else null

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.isoToMillisUtc(dateIso),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dateIso = DateUtils.millisToIsoUtc(millis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = if (isEditing) "Edit Paper" else "Log Paper Marks",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Fast daily entry for A/L exam practice",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                    )
                }
            }

            // Live Score Preview Banner
            val accent = subjectColor(subject, if (subject.hasSubSections) mathsSection else null)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accent.copy(alpha = 0.28f), MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large,
                color = accent.copy(alpha = if (LocalSubjectPalette.current.isDark) 0.14f else 0.08f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "TOTAL SCORE PREVIEW",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                            ),
                            color = accent,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val breakdownLabel = if (liveRawTotal != null && liveRawMax != null) {
                            "${liveRawTotal.formatScore()} / ${liveRawMax.formatScore()} marks"
                        } else {
                            "Enter marks below to calculate"
                        }
                        Text(
                            text = breakdownLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = livePct?.formatPct() ?: "—%",
                            style = NumericScoreLarge.copy(fontSize = 26.sp),
                            color = if (livePct != null) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (livePct != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            GradeBadge(grade = ALGrade.fromPercentage(livePct))
                        }
                    }
                }
            }

            // Subject Selector Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Subject",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Subject.entries.forEach { subj ->
                        val sColor = subjectColor(subj)
                        FilterChip(
                            selected = subject == subj,
                            onClick = {
                                subject = subj
                                errorMessage = null
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = subjectIcon(subj),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = sColor.copy(alpha = 0.16f),
                                selectedLabelColor = sColor,
                                selectedLeadingIconColor = sColor,
                            ),
                            label = { Text(subj.label) },
                            modifier = Modifier.testTag("sheet_subject_${subj.name.lowercase()}"),
                        )
                    }
                }
            }

            // Pure vs Applied toggle (only for Combined Maths)
            AnimatedVisibility(visible = subject.hasSubSections) {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sheet_maths_section_selector"),
                ) {
                    MathsSection.entries.forEachIndexed { index, sec ->
                        SegmentedButton(
                            selected = mathsSection == sec,
                            onClick = { mathsSection = sec },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = MathsSection.entries.size,
                            ),
                            label = { Text(sec.label) },
                        )
                    }
                }
            }

            // Date + Category row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("sheet_date_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = DateUtils.formatFull(dateIso),
                        maxLines = 1,
                    )
                }
            }

            // Paper Category toggle: Past Paper vs Teacher's Paper
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sheet_category_selector"),
            ) {
                PaperCategory.entries.forEachIndexed { index, cat ->
                    SegmentedButton(
                        selected = category == cat,
                        onClick = { category = cat },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = PaperCategory.entries.size,
                        ),
                        label = { Text(cat.label) },
                    )
                }
            }

            // Conditional Past Paper Year OR Teacher's Name
            if (category == PaperCategory.PAST_PAPER) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { showYearMenu = true },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("sheet_year_dropdown"),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Exam Year: $year A/L")
                            Icon(
                                imageVector = Icons.Rounded.ArrowDropDown,
                                contentDescription = null,
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = showYearMenu,
                        onDismissRequest = { showYearMenu = false },
                        modifier = Modifier.height(260.dp),
                    ) {
                        availableYears.forEach { y ->
                            DropdownMenuItem(
                                text = { Text("$y A/L") },
                                onClick = {
                                    year = y
                                    showYearMenu = false
                                },
                            )
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = teacherName,
                        onValueChange = { teacherName = it },
                        label = { Text("Teacher's / Sir's Name") },
                        placeholder = { Text("e.g., Nimal Perera Sir") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sheet_teacher_input"),
                    )
                    if (savedTeachers.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            savedTeachers.forEach { saved ->
                                FilterChip(
                                    selected = teacherName.equals(saved, ignoreCase = true),
                                    onClick = { teacherName = saved },
                                    label = { Text(saved) },
                                )
                            }
                        }
                    }
                }
            }

            // Optional Paper Title / Notes
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Paper Title / Notes (optional)") },
                placeholder = {
                    Text(
                        if (category == PaperCategory.PAST_PAPER) "e.g., $year A/L ${subject.label}"
                        else "e.g., Thermodynamics Model Paper 04"
                    )
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sheet_title_input"),
            )

            // Mark Breakdown Inputs
            if (subject.hasMcqEssay) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = mcqMarksText,
                        onValueChange = {
                            mcqMarksText = it.filter { ch -> ch.isDigit() || ch == '.' }
                            errorMessage = null
                        },
                        label = { Text("MCQ Marks") },
                        placeholder = { Text("0–$mcqMaxText") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1.35f)
                            .testTag("sheet_mcq_input"),
                    )
                    OutlinedTextField(
                        value = mcqMaxText,
                        onValueChange = { mcqMaxText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Out of") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(0.75f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = essayMarksText,
                        onValueChange = {
                            essayMarksText = it.filter { ch -> ch.isDigit() || ch == '.' }
                            errorMessage = null
                        },
                        label = { Text("Essay Marks") },
                        placeholder = { Text("0–$essayMaxText") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1.35f)
                            .testTag("sheet_essay_input"),
                    )
                    OutlinedTextField(
                        value = essayMaxText,
                        onValueChange = { essayMaxText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Out of") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(0.75f),
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = paperMarksText,
                        onValueChange = {
                            paperMarksText = it.filter { ch -> ch.isDigit() || ch == '.' }
                            errorMessage = null
                        },
                        label = { Text("${mathsSection.label} Score") },
                        placeholder = { Text("0–$paperMaxText") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1.35f)
                            .testTag("sheet_maths_score_input"),
                    )
                    OutlinedTextField(
                        value = paperMaxText,
                        onValueChange = { paperMaxText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Out of") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(0.75f),
                    )
                }
            }

            // Duration / Time Taken (optional) with quick chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Duration in minutes (optional)") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    placeholder = { Text("e.g., 180") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sheet_duration_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(60, 120, 180, 300).forEach { mins ->
                        FilterChip(
                            selected = durationText == mins.toString(),
                            onClick = { durationText = if (durationText == mins.toString()) "" else mins.toString() },
                            label = { Text(DateUtils.formatDuration(mins)) },
                        )
                    }
                }
            }

            errorMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.12f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            // Save Button
            Button(
                onClick = {
                    val hasScore = if (subject.hasMcqEssay) {
                        mcqVal != null || essayVal != null
                    } else {
                        paperVal != null
                    }
                    if (!hasScore) {
                        errorMessage = if (subject.hasMcqEssay) {
                            "Please enter at least MCQ or Essay marks."
                        } else {
                            "Please enter the ${mathsSection.label} score."
                        }
                        return@Button
                    }
                    if (subject.hasMcqEssay) {
                        if (mcqVal != null && mcqVal > mcqMaxVal) {
                            errorMessage = "MCQ marks cannot exceed ${mcqMaxVal.formatScore()}."
                            return@Button
                        }
                        if (essayVal != null && essayVal > essayMaxVal) {
                            errorMessage = "Essay marks cannot exceed ${essayMaxVal.formatScore()}."
                            return@Button
                        }
                    } else if (paperVal != null && paperVal > paperMaxVal) {
                        errorMessage = "Score cannot exceed ${paperMaxVal.formatScore()}."
                        return@Button
                    }

                    val entry = PaperEntry(
                        id = editingPaper?.id ?: 0L,
                        dateIso = dateIso,
                        subject = subject.name,
                        mathsSection = if (subject.hasSubSections) mathsSection.name else null,
                        category = category.name,
                        year = if (category == PaperCategory.PAST_PAPER) year else null,
                        teacherName = if (category == PaperCategory.TEACHER_PAPER) teacherName.trim().takeIf { it.isNotEmpty() } else null,
                        title = title.trim(),
                        mcqMarks = if (subject.hasMcqEssay) mcqVal else null,
                        mcqMax = if (subject.hasMcqEssay && mcqVal != null) mcqMaxVal else null,
                        essayMarks = if (subject.hasMcqEssay) essayVal else null,
                        essayMax = if (subject.hasMcqEssay && essayVal != null) essayMaxVal else null,
                        paperMarks = if (!subject.hasMcqEssay) paperVal else null,
                        paperMax = if (!subject.hasMcqEssay) paperMaxVal else null,
                        durationMinutes = durationText.toIntOrNull()?.takeIf { it > 0 },
                        createdAtMillis = editingPaper?.createdAtMillis ?: System.currentTimeMillis(),
                    )
                    onSave(entry)
                },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sheet_save_paper_button"),
            ) {
                Text(
                    text = if (isEditing) stringResource(R.string.action_update_paper) else stringResource(R.string.action_save_paper),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}
