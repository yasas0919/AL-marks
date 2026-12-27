package com.example.data.sample

import com.example.data.model.DateUtils
import com.example.data.model.MathsSection
import com.example.data.model.PaperCategory
import com.example.data.model.PaperEntry
import com.example.data.model.Subject

/**
 * Only invoked when the user explicitly taps "Explore with sample data".
 */
object SampleDataGenerator {
    val sampleTeachers = listOf("Nimal Perera Sir", "Rohan Silva Sir", "Kavinda Dias Sir")

    fun buildSamplePapers(): List<PaperEntry> {
        val today = DateUtils.todayIso()
        val now = System.currentTimeMillis()
        fun d(daysAgo: Int): String = DateUtils.addDays(today, -daysAgo)
        fun ts(daysAgo: Int): Long = now - daysAgo * 86_400_000L

        return listOf(
            // Physics (MCQ stronger than Essay to demonstrate Weakness Finder clearly!)
            PaperEntry(
                dateIso = d(54), subject = Subject.PHYSICS.name,
                category = PaperCategory.PAST_PAPER.name, year = 2018,
                title = "2018 A/L Physics", mcqMarks = 32.0, mcqMax = 50.0,
                essayMarks = 24.0, essayMax = 50.0, durationMinutes = 290, createdAtMillis = ts(54),
            ),
            PaperEntry(
                dateIso = d(42), subject = Subject.PHYSICS.name,
                category = PaperCategory.TEACHER_PAPER.name, teacherName = "Nimal Perera Sir",
                title = "Mechanics Model Paper 03", mcqMarks = 35.0, mcqMax = 50.0,
                essayMarks = 26.5, essayMax = 50.0, durationMinutes = 285, createdAtMillis = ts(42),
            ),
            PaperEntry(
                dateIso = d(29), subject = Subject.PHYSICS.name,
                category = PaperCategory.PAST_PAPER.name, year = 2020,
                title = "2020 A/L Physics", mcqMarks = 38.0, mcqMax = 50.0,
                essayMarks = 28.0, essayMax = 50.0, durationMinutes = 280, createdAtMillis = ts(29),
            ),
            PaperEntry(
                dateIso = d(16), subject = Subject.PHYSICS.name,
                category = PaperCategory.TEACHER_PAPER.name, teacherName = "Nimal Perera Sir",
                title = "Electricity & Fields Paper 07", mcqMarks = 40.0, mcqMax = 50.0,
                essayMarks = 29.0, essayMax = 50.0, durationMinutes = 270, createdAtMillis = ts(16),
            ),
            PaperEntry(
                dateIso = d(4), subject = Subject.PHYSICS.name,
                category = PaperCategory.PAST_PAPER.name, year = 2022,
                title = "2022 A/L Physics", mcqMarks = 41.0, mcqMax = 50.0,
                essayMarks = 31.0, essayMax = 50.0, durationMinutes = 275, createdAtMillis = ts(4),
            ),
            PaperEntry(
                dateIso = d(1), subject = Subject.PHYSICS.name,
                category = PaperCategory.PAST_PAPER.name, year = 2023,
                title = "2023 A/L Physics", mcqMarks = 43.0, mcqMax = 50.0,
                essayMarks = 30.5, essayMax = 50.0, durationMinutes = 268, createdAtMillis = ts(1),
            ),

            // Chemistry (steady improvement across both MCQ and Essay)
            PaperEntry(
                dateIso = d(50), subject = Subject.CHEMISTRY.name,
                category = PaperCategory.PAST_PAPER.name, year = 2019,
                title = "2019 A/L Chemistry", mcqMarks = 33.0, mcqMax = 50.0,
                essayMarks = 28.0, essayMax = 50.0, durationMinutes = 295, createdAtMillis = ts(50),
            ),
            PaperEntry(
                dateIso = d(36), subject = Subject.CHEMISTRY.name,
                category = PaperCategory.TEACHER_PAPER.name, teacherName = "Rohan Silva Sir",
                title = "Organic Revision Paper 04", mcqMarks = 36.0, mcqMax = 50.0,
                essayMarks = 32.0, essayMax = 50.0, durationMinutes = 280, createdAtMillis = ts(36),
            ),
            PaperEntry(
                dateIso = d(22), subject = Subject.CHEMISTRY.name,
                category = PaperCategory.PAST_PAPER.name, year = 2021,
                title = "2021 A/L Chemistry", mcqMarks = 39.0, mcqMax = 50.0,
                essayMarks = 35.0, essayMax = 50.0, durationMinutes = 275, createdAtMillis = ts(22),
            ),
            PaperEntry(
                dateIso = d(11), subject = Subject.CHEMISTRY.name,
                category = PaperCategory.TEACHER_PAPER.name, teacherName = "Rohan Silva Sir",
                title = "Thermodynamics Model 06", mcqMarks = 41.0, mcqMax = 50.0,
                essayMarks = 37.0, essayMax = 50.0, durationMinutes = 265, createdAtMillis = ts(11),
            ),
            PaperEntry(
                dateIso = d(2), subject = Subject.CHEMISTRY.name,
                category = PaperCategory.PAST_PAPER.name, year = 2023,
                title = "2023 A/L Chemistry", mcqMarks = 42.0, mcqMax = 50.0,
                essayMarks = 38.5, essayMax = 50.0, durationMinutes = 260, createdAtMillis = ts(2),
            ),

            // Combined Maths — Pure (strong) vs Applied (trailing slightly)
            PaperEntry(
                dateIso = d(48), subject = Subject.COMBINED_MATHS.name,
                mathsSection = MathsSection.PURE.name,
                category = PaperCategory.PAST_PAPER.name, year = 2019,
                title = "2019 A/L Pure Maths", paperMarks = 72.0, paperMax = 100.0,
                durationMinutes = 178, createdAtMillis = ts(48),
            ),
            PaperEntry(
                dateIso = d(45), subject = Subject.COMBINED_MATHS.name,
                mathsSection = MathsSection.APPLIED.name,
                category = PaperCategory.PAST_PAPER.name, year = 2019,
                title = "2019 A/L Applied Maths", paperMarks = 58.0, paperMax = 100.0,
                durationMinutes = 180, createdAtMillis = ts(45),
            ),
            PaperEntry(
                dateIso = d(31), subject = Subject.COMBINED_MATHS.name,
                mathsSection = MathsSection.PURE.name,
                category = PaperCategory.TEACHER_PAPER.name, teacherName = "Kavinda Dias Sir",
                title = "Calculus & Series Paper 05", paperMarks = 78.0, paperMax = 100.0,
                durationMinutes = 172, createdAtMillis = ts(31),
            ),
            PaperEntry(
                dateIso = d(25), subject = Subject.COMBINED_MATHS.name,
                mathsSection = MathsSection.APPLIED.name,
                category = PaperCategory.TEACHER_PAPER.name, teacherName = "Kavinda Dias Sir",
                title = "Statics & Dynamics Test 04", paperMarks = 64.0, paperMax = 100.0,
                durationMinutes = 176, createdAtMillis = ts(25),
            ),
            PaperEntry(
                dateIso = d(12), subject = Subject.COMBINED_MATHS.name,
                mathsSection = MathsSection.PURE.name,
                category = PaperCategory.PAST_PAPER.name, year = 2022,
                title = "2022 A/L Pure Maths", paperMarks = 82.0, paperMax = 100.0,
                durationMinutes = 170, createdAtMillis = ts(12),
            ),
            PaperEntry(
                dateIso = d(6), subject = Subject.COMBINED_MATHS.name,
                mathsSection = MathsSection.APPLIED.name,
                category = PaperCategory.PAST_PAPER.name, year = 2022,
                title = "2022 A/L Applied Maths", paperMarks = 67.0, paperMax = 100.0,
                durationMinutes = 175, createdAtMillis = ts(6),
            ),
            PaperEntry(
                dateIso = d(0), subject = Subject.COMBINED_MATHS.name,
                mathsSection = MathsSection.PURE.name,
                category = PaperCategory.PAST_PAPER.name, year = 2023,
                title = "2023 A/L Pure Maths", paperMarks = 84.0, paperMax = 100.0,
                durationMinutes = 166, createdAtMillis = ts(0),
            ),
            PaperEntry(
                dateIso = d(0), subject = Subject.COMBINED_MATHS.name,
                mathsSection = MathsSection.APPLIED.name,
                category = PaperCategory.TEACHER_PAPER.name, teacherName = "Kavinda Dias Sir",
                title = "Projectiles & Vector Test 08", paperMarks = 70.0, paperMax = 100.0,
                durationMinutes = 174, createdAtMillis = ts(0) + 1000,
            ),
        )
    }
}
