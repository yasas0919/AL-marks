package com.example.data.model

enum class Subject(val label: String, val shortLabel: String) {
    PHYSICS("Physics", "PHY"),
    CHEMISTRY("Chemistry", "CHM"),
    COMBINED_MATHS("Combined Maths", "MAT");

    val hasMcqEssay: Boolean
        get() = this == PHYSICS || this == CHEMISTRY

    val hasSubSections: Boolean
        get() = this == COMBINED_MATHS
}

enum class MathsSection(val label: String, val shortLabel: String) {
    PURE("Pure Maths", "Pure"),
    APPLIED("Applied Maths", "Applied"),
}

enum class PaperCategory(val label: String, val shortLabel: String) {
    PAST_PAPER("Past Paper", "Past"),
    TEACHER_PAPER("Teacher's Paper", "Teacher"),
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

enum class ALGrade(val letter: String, val label: String, val minScore: Double) {
    A("A", "Distinction", 75.0),
    B("B", "Very Good", 65.0),
    C("C", "Credit", 55.0),
    S("S", "Ordinary", 35.0),
    F("F", "Needs Work", 0.0);

    companion object {
        fun fromPercentage(pct: Double): ALGrade = when {
            pct >= 75.0 -> A
            pct >= 65.0 -> B
            pct >= 55.0 -> C
            pct >= 35.0 -> S
            else -> F
        }
    }
}

enum class TrendDirection(val label: String) {
    IMPROVING("Improving"),
    DECLINING("Declining"),
    STABLE("Stable"),
    INSUFFICIENT("Need 2+ papers"),
}

enum class AnalyticsFilterMode(val label: String) {
    ALL("All"),
    PAST_PAPERS("Past Papers"),
    TEACHER_PAPERS("Teacher's"),
}

enum class HistorySortOrder(val label: String) {
    DATE_DESC("Newest first"),
    DATE_ASC("Oldest first"),
    SCORE_DESC("Highest score"),
    SCORE_ASC("Lowest score"),
}
