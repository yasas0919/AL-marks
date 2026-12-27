package com.example.data.backup

import com.example.data.local.UserPreferences
import com.example.data.model.DateUtils
import com.example.data.model.MathsSection
import com.example.data.model.PaperCategory
import com.example.data.model.PaperEntry
import com.example.data.model.Subject
import org.json.JSONArray
import org.json.JSONObject

data class BackupPayload(
    val papers: List<PaperEntry>,
    val teachers: List<String> = emptyList(),
    val targetOverall: Double? = null,
    val targetPhysics: Double? = null,
    val targetChemistry: Double? = null,
    val targetMaths: Double? = null,
)

object BackupManager {
    private const val BACKUP_VERSION = 1

    fun exportToJson(papers: List<PaperEntry>, prefs: UserPreferences): String {
        val root = JSONObject()
        root.put("version", BACKUP_VERSION)
        root.put("exportedAt", System.currentTimeMillis())

        val targets = JSONObject()
        targets.put("overall", prefs.targetOverall)
        targets.put("physics", prefs.targetPhysics)
        targets.put("chemistry", prefs.targetChemistry)
        targets.put("maths", prefs.targetMaths)
        root.put("targets", targets)

        val teachersArray = JSONArray()
        prefs.savedTeachers.forEach { teachersArray.put(it) }
        root.put("teachers", teachersArray)

        val papersArray = JSONArray()
        papers.forEach { p ->
            val obj = JSONObject()
            obj.put("dateIso", p.dateIso)
            obj.put("subject", p.subject)
            p.mathsSection?.let { obj.put("mathsSection", it) }
            obj.put("category", p.category)
            p.year?.let { obj.put("year", it) }
            p.teacherName?.let { obj.put("teacherName", it) }
            obj.put("title", p.title)
            p.mcqMarks?.let { obj.put("mcqMarks", it) }
            p.mcqMax?.let { obj.put("mcqMax", it) }
            p.essayMarks?.let { obj.put("essayMarks", it) }
            p.essayMax?.let { obj.put("essayMax", it) }
            p.paperMarks?.let { obj.put("paperMarks", it) }
            p.paperMax?.let { obj.put("paperMax", it) }
            p.durationMinutes?.let { obj.put("durationMinutes", it) }
            obj.put("createdAtMillis", p.createdAtMillis)
            papersArray.put(obj)
        }
        root.put("papers", papersArray)
        return root.toString(2)
    }

    fun exportToCsv(papers: List<PaperEntry>): String {
        val sb = StringBuilder()
        sb.appendLine(
            "dateIso,subject,mathsSection,category,year,teacherName,title," +
                "mcqMarks,mcqMax,essayMarks,essayMax,paperMarks,paperMax,totalPercent,grade,durationMinutes"
        )
        papers.forEach { p ->
            val row = listOf(
                p.dateIso,
                p.subject,
                p.mathsSection.orEmpty(),
                p.category,
                p.year?.toString().orEmpty(),
                p.teacherName.orEmpty(),
                p.title,
                p.mcqMarks?.toString().orEmpty(),
                p.mcqMax?.toString().orEmpty(),
                p.essayMarks?.toString().orEmpty(),
                p.essayMax?.toString().orEmpty(),
                p.paperMarks?.toString().orEmpty(),
                p.paperMax?.toString().orEmpty(),
                String.format(java.util.Locale.US, "%.2f", p.totalPercentage),
                p.grade.letter,
                p.durationMinutes?.toString().orEmpty(),
            ).joinToString(",") { escapeCsv(it) }
            sb.appendLine(row)
        }
        return sb.toString()
    }

    fun importBackup(content: String): Result<BackupPayload> = runCatching {
        val trimmed = content.trim().removePrefix("\uFEFF")
        require(trimmed.isNotEmpty()) { "Selected file is empty." }
        if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            parseJson(trimmed)
        } else {
            parseCsv(trimmed)
        }
    }

    private fun parseJson(jsonText: String): BackupPayload {
        val teachers = mutableListOf<String>()
        var targetOverall: Double? = null
        var targetPhysics: Double? = null
        var targetChemistry: Double? = null
        var targetMaths: Double? = null

        val papersArray = if (jsonText.startsWith("[")) {
            JSONArray(jsonText)
        } else {
            val root = JSONObject(jsonText)
            root.optJSONObject("targets")?.let { t ->
                if (t.has("overall")) targetOverall = t.optDouble("overall")
                if (t.has("physics")) targetPhysics = t.optDouble("physics")
                if (t.has("chemistry")) targetChemistry = t.optDouble("chemistry")
                if (t.has("maths")) targetMaths = t.optDouble("maths")
            }
            root.optJSONArray("teachers")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val name = arr.optString(i).trim()
                    if (name.isNotEmpty()) teachers.add(name)
                }
            }
            root.optJSONArray("papers") ?: JSONArray()
        }

        val entries = mutableListOf<PaperEntry>()
        for (i in 0 until papersArray.length()) {
            val obj = papersArray.optJSONObject(i) ?: continue
            val subjectStr = obj.optString("subject", Subject.PHYSICS.name)
            val subject = runCatching { Subject.valueOf(subjectStr.uppercase()) }
                .getOrDefault(Subject.PHYSICS)
            val mathsSection = if (subject == Subject.COMBINED_MATHS) {
                val sec = obj.optString("mathsSection", MathsSection.PURE.name)
                runCatching { MathsSection.valueOf(sec.uppercase()) }
                    .getOrDefault(MathsSection.PURE).name
            } else null

            val categoryStr = obj.optString("category", PaperCategory.PAST_PAPER.name)
            val category = runCatching { PaperCategory.valueOf(categoryStr.uppercase()) }
                .getOrDefault(PaperCategory.PAST_PAPER)

            val teacherName = obj.optString("teacherName").takeIf { it.isNotBlank() && it != "null" }
            if (teacherName != null) teachers.add(teacherName)

            val year = obj.optInt("year", -1).takeIf { it in 1970..2100 }
            val dateIso = DateUtils.normalizeIso(obj.optString("dateIso", DateUtils.todayIso()))

            val mcqMarks = if (obj.has("mcqMarks") && !obj.isNull("mcqMarks")) obj.optDouble("mcqMarks") else null
            val mcqMax = if (obj.has("mcqMax") && !obj.isNull("mcqMax")) obj.optDouble("mcqMax") else null
            val essayMarks = if (obj.has("essayMarks") && !obj.isNull("essayMarks")) obj.optDouble("essayMarks") else null
            val essayMax = if (obj.has("essayMax") && !obj.isNull("essayMax")) obj.optDouble("essayMax") else null
            val paperMarks = if (obj.has("paperMarks") && !obj.isNull("paperMarks")) obj.optDouble("paperMarks") else null
            val paperMax = if (obj.has("paperMax") && !obj.isNull("paperMax")) obj.optDouble("paperMax") else null
            val duration = obj.optInt("durationMinutes", -1).takeIf { it > 0 }

            entries.add(
                PaperEntry(
                    id = 0,
                    dateIso = dateIso,
                    subject = subject.name,
                    mathsSection = mathsSection,
                    category = category.name,
                    year = year,
                    teacherName = teacherName,
                    title = obj.optString("title", ""),
                    mcqMarks = mcqMarks?.takeIf { !it.isNaN() },
                    mcqMax = mcqMax?.takeIf { !it.isNaN() && it > 0.0 },
                    essayMarks = essayMarks?.takeIf { !it.isNaN() },
                    essayMax = essayMax?.takeIf { !it.isNaN() && it > 0.0 },
                    paperMarks = paperMarks?.takeIf { !it.isNaN() },
                    paperMax = paperMax?.takeIf { !it.isNaN() && it > 0.0 },
                    durationMinutes = duration,
                    createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
                )
            )
        }
        return BackupPayload(
            papers = entries,
            teachers = teachers.distinctBy { it.lowercase() },
            targetOverall = targetOverall?.takeIf { !it.isNaN() },
            targetPhysics = targetPhysics?.takeIf { !it.isNaN() },
            targetChemistry = targetChemistry?.takeIf { !it.isNaN() },
            targetMaths = targetMaths?.takeIf { !it.isNaN() },
        )
    }

    private fun parseCsv(csvText: String): BackupPayload {
        val lines = csvText.lines().filter { it.isNotBlank() }
        require(lines.size >= 2) { "CSV file must contain a header row and at least one entry." }
        val headers = parseCsvLine(lines.first()).map { it.trim().lowercase() }
        fun idx(name: String): Int = headers.indexOf(name.lowercase())

        val entries = mutableListOf<PaperEntry>()
        val teachers = mutableSetOf<String>()

        for (i in 1 until lines.size) {
            val cols = parseCsvLine(lines[i])
            fun col(name: String): String {
                val index = idx(name)
                return if (index in cols.indices) cols[index].trim() else ""
            }

            val subject = runCatching { Subject.valueOf(col("subject").uppercase()) }
                .getOrDefault(Subject.PHYSICS)
            val mathsSection = if (subject == Subject.COMBINED_MATHS) {
                runCatching { MathsSection.valueOf(col("mathsSection").uppercase()) }
                    .getOrDefault(MathsSection.PURE).name
            } else null
            val category = runCatching { PaperCategory.valueOf(col("category").uppercase()) }
                .getOrDefault(PaperCategory.PAST_PAPER)
            val teacher = col("teacherName").takeIf { it.isNotEmpty() }
            if (teacher != null) teachers.add(teacher)

            entries.add(
                PaperEntry(
                    id = 0,
                    dateIso = DateUtils.normalizeIso(col("dateIso")),
                    subject = subject.name,
                    mathsSection = mathsSection,
                    category = category.name,
                    year = col("year").toIntOrNull()?.takeIf { it in 1970..2100 },
                    teacherName = teacher,
                    title = col("title"),
                    mcqMarks = col("mcqMarks").toDoubleOrNull(),
                    mcqMax = col("mcqMax").toDoubleOrNull()?.takeIf { it > 0.0 },
                    essayMarks = col("essayMarks").toDoubleOrNull(),
                    essayMax = col("essayMax").toDoubleOrNull()?.takeIf { it > 0.0 },
                    paperMarks = col("paperMarks").toDoubleOrNull(),
                    paperMax = col("paperMax").toDoubleOrNull()?.takeIf { it > 0.0 },
                    durationMinutes = col("durationMinutes").toIntOrNull()?.takeIf { it > 0 },
                    createdAtMillis = System.currentTimeMillis() + i,
                )
            )
        }
        return BackupPayload(papers = entries, teachers = teachers.toList())
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) "\"${value.replace("\"", "\"\"")}\"" else value
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"')
                    i++
                }
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(ch)
            }
            i++
        }
        result.add(current.toString())
        return result
    }
}
