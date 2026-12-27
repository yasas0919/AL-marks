package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlin.math.roundToInt

@Entity(tableName = "papers")
data class PaperEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String, // YYYY-MM-DD (API-24 safe, sortable, human-readable)
    val subject: String, // Subject.name
    val mathsSection: String? = null, // MathsSection.name if COMBINED_MATHS
    val category: String, // PaperCategory.name
    val year: Int? = null, // e.g., 2023 for Past Papers
    val teacherName: String? = null, // e.g., "Amith Pussella"
    val title: String = "",
    val mcqMarks: Double? = null,
    val mcqMax: Double? = null,
    val essayMarks: Double? = null,
    val essayMax: Double? = null,
    val paperMarks: Double? = null,
    val paperMax: Double? = null,
    val durationMinutes: Int? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    val subjectEnum: Subject
        get() = runCatching { Subject.valueOf(subject) }.getOrDefault(Subject.PHYSICS)

    val mathsSectionEnum: MathsSection?
        get() = mathsSection?.let { runCatching { MathsSection.valueOf(it) }.getOrNull() }

    val categoryEnum: PaperCategory
        get() = runCatching { PaperCategory.valueOf(category) }.getOrDefault(PaperCategory.PAST_PAPER)

    val mcqPercentage: Double?
        get() {
            val marks = mcqMarks ?: return null
            val max = mcqMax ?: return null
            return if (max > 0.0) (marks / max) * 100.0 else null
        }

    val essayPercentage: Double?
        get() {
            val marks = essayMarks ?: return null
            val max = essayMax ?: return null
            return if (max > 0.0) (marks / max) * 100.0 else null
        }

    val rawTotalMarks: Double?
        get() = if (subjectEnum.hasMcqEssay) {
            val hasAny = mcqMarks != null || essayMarks != null
            if (!hasAny) null else (mcqMarks ?: 0.0) + (essayMarks ?: 0.0)
        } else {
            paperMarks
        }

    val rawTotalMax: Double?
        get() = if (subjectEnum.hasMcqEssay) {
            val sumMax = (if (mcqMarks != null) mcqMax ?: 50.0 else 0.0) +
                (if (essayMarks != null) essayMax ?: 50.0 else 0.0)
            if (sumMax > 0.0) sumMax else null
        } else {
            paperMax?.takeIf { it > 0.0 }
        }

    val totalPercentage: Double
        get() {
            val total = rawTotalMarks ?: return 0.0
            val max = rawTotalMax ?: return 0.0
            return if (max > 0.0) ((total / max) * 100.0).coerceIn(0.0, 100.0) else 0.0
        }

    val grade: ALGrade
        get() = ALGrade.fromPercentage(totalPercentage)

    val displayTitle: String
        get() = when {
            title.isNotBlank() -> title
            categoryEnum == PaperCategory.PAST_PAPER && year != null -> {
                val part = mathsSectionEnum?.let { " ${it.shortLabel}" } ?: ""
                "$year A/L$part Paper"
            }
            categoryEnum == PaperCategory.TEACHER_PAPER && !teacherName.isNullOrBlank() -> {
                "$teacherName Paper"
            }
            else -> "${subjectEnum.label} Paper"
        }

    val sourceBadgeText: String
        get() = when (categoryEnum) {
            PaperCategory.PAST_PAPER -> if (year != null) "$year Past" else "Past Paper"
            PaperCategory.TEACHER_PAPER -> teacherName?.takeIf { it.isNotBlank() } ?: "Teacher's"
        }
}

fun Double.formatScore(): String {
    val rounded = (this * 10.0).roundToInt() / 10.0
    return if (rounded == rounded.toLong().toDouble()) {
        rounded.toLong().toString()
    } else {
        String.format(java.util.Locale.US, "%.1f", rounded)
    }
}

fun Double.formatPct(): String = "${formatScore()}%"
