package com.freejam.raspisanie.data

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.nio.charset.Charset
import java.security.MessageDigest
import java.time.LocalDate

object AscXmlParser {

    private val DAYS_SHORT = listOf("Пн", "Вт", "Ср", "Чт", "Пт")
    private val DAYS_FULL = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница")

    private val CATS = listOf(
        "math" to listOf("алгебра", "геометрия", "вероятность", "математик", "статистик", "математич"),
        "it" to listOf(
            "информатик", "python", "программирован", "искусственный интеллект",
            "компьютерн", "беспилотн", "информационная безопасность", "бла"
        ),
        "sci" to listOf(
            "физика", "физическ", "химия", "химическ", "биология", "география", "географич",
            "экология", "экологич", "анатом", "генетика", "биохимия", "медицин", "механика",
            "сестринск", "рхз", "рфз"
        ),
        "hum" to listOf(
            "история", "истори", "обществ", "литератур", "русский", "родной", "право",
            "экономик", "педагогик", "психолог", "журналистик", "востоковед",
            "финанс", "предпринимат", "риторика", "познания", "карьерн", "нравствен",
            "театр", "разговоры о важном", "горизонты", "волонт", "самообраз", "личн"
        ),
        "lang" to listOf("иностранный", "англ", "китайск", "немецк"),
        "sport" to listOf(
            "физическая культура", "самбо", "гто", "безопасности", "нвп", "военная",
            "первой помощи", "туризм", "шахматы", "обзр"
        ),
    )

    private val EXACT_SUBJECTS = mapOf(
        "рус.яз" to "Русский язык",
        "физ-ра" to "Физкультура",
        "обзр" to "ОБЗР",
        "инд.пр" to "Инд. проект",
        "Самоподг." to "Самоподготовка",
        "ВД, Осн. сестр. дела" to "ВД. Осн. сестр. дела",
        "ВД. Перая помощь" to "ВД. Первая помощь",
        "ВД. Разг. о важн." to "ВД. Разговор о важном",
        "ВД. Разговоры о важном" to "ВД. Разговор о важном",
    )

    private val BASE_SUBJECTS = mapOf(
        "алг" to "Алгебра",
        "био" to "Биология",
        "гео" to "География",
        "геом" to "Геометрия",
        "ин.яз" to "Английский",
        "инф" to "Информатика",
        "ист" to "История",
        "лит-ра" to "Литература",
        "общ" to "Обществознание",
        "стат" to "Вероятность и статистика",
        "физ" to "Физика",
        "хим" to "Химия",
        "рус.яз" to "Русский язык",
    )

    private val LEVEL_REGEX = Regex("""^(.+?)\s*\((б|у)\)$""")
    private val WS_REGEX = Regex("""\s+""")
    private val DIV_REGEX = Regex("""/\s*(\d+)""")
    private val PROFILE_REGEX = Regex("""\(([^)]*)\)""")
    private val PARALLEL_REGEX = Regex("""^(\d{1,2})\s*(.*)$""")

    fun parse(bytes: ByteArray): RawSchedule {
        val hash = sha1Hex(bytes).take(10)
        val encoding = detectEncoding(bytes)

        val rawPeriods = mutableListOf<Period>()
        val subjects = mutableListOf<Subject>()
        val subjectIndexById = HashMap<String, Int>()
        val teachers = mutableListOf<Teacher>()
        val teacherIndexById = HashMap<String, Int>()
        val rawRooms = mutableListOf<Room>()
        val groups = mutableListOf<Group>()
        val groupIndexById = HashMap<String, Int>()
        val classes = mutableListOf<ClassInfo>()
        val classIndexById = HashMap<String, Int>()
        val students = mutableListOf<Student>()
        val studentSubjects = mutableListOf<StudentSubject>()

        data class RawLesson(
            val id: String,
            val subjectId: String,
            val classIds: List<String>,
            val groupIds: List<String>,
            val teacherIds: List<String>,
            val roomIds: List<String>,
            val seminarGroup: String,
        )

        data class RawCard(
            val lessonId: String,
            val period: Int,
            val daysMask: String,
            val roomIds: List<String>,
        )

        val rawLessons = HashMap<String, RawLesson>()
        val rawCards = mutableListOf<RawCard>()

        val parser = Xml.newPullParser()
        ByteArrayInputStream(bytes).use { stream ->
            parser.setInput(stream, encoding)
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG) {
                    when (parser.name) {
                        "period" -> {
                            val n = parser.getAttributeValue(null, "period")?.toIntOrNull()
                            if (n != null) {
                                rawPeriods.add(
                                    Period(
                                        n = n,
                                        start = parser.getAttributeValue(null, "starttime").orEmpty(),
                                        end = parser.getAttributeValue(null, "endtime").orEmpty(),
                                    )
                                )
                            }
                        }
                        "subject" -> {
                            val id = parser.getAttributeValue(null, "id").orEmpty()
                            val nm = clean(parser.getAttributeValue(null, "name"))
                            val sh = clean(parser.getAttributeValue(null, "short")).ifEmpty { nm }
                            val k = kindOf(nm)
                            subjectIndexById[id] = subjects.size
                            subjects.add(
                                Subject(
                                    id = id,
                                    name = nm,
                                    short = labelSubject(sh),
                                    kind = k,
                                    cat = catOf(nm, k),
                                )
                            )
                        }
                        "teacher" -> {
                            val id = parser.getAttributeValue(null, "id").orEmpty()
                            val nm = clean(parser.getAttributeValue(null, "name"))
                            val sh = clean(parser.getAttributeValue(null, "short")).ifEmpty { nm }
                            teacherIndexById[id] = teachers.size
                            teachers.add(Teacher(id = id, name = nm, short = sh))
                        }
                        "classroom" -> {
                            val id = parser.getAttributeValue(null, "id").orEmpty()
                            val nm = clean(parser.getAttributeValue(null, "name"))
                            val sh = clean(parser.getAttributeValue(null, "short")).ifEmpty { nm }
                            rawRooms.add(Room(id = id, name = nm, short = sh))
                        }
                        "group" -> {
                            val id = parser.getAttributeValue(null, "id").orEmpty()
                            groupIndexById[id] = groups.size
                            groups.add(
                                Group(
                                    id = id,
                                    classId = parser.getAttributeValue(null, "classid").orEmpty(),
                                    name = clean(parser.getAttributeValue(null, "name")),
                                    entire = parser.getAttributeValue(null, "entireclass") == "1",
                                    divtag = parser.getAttributeValue(null, "divisiontag").orEmpty(),
                                    count = parser.getAttributeValue(null, "studentcount").orEmpty(),
                                )
                            )
                        }
                        "class" -> {
                            val id = parser.getAttributeValue(null, "id").orEmpty()
                            val nm = clean(parser.getAttributeValue(null, "name"))
                            val tutor = parser.getAttributeValue(null, "teacherid").orEmpty()
                            val info = parseClass(id, nm, tutor)
                            classIndexById[id] = classes.size
                            classes.add(info)
                        }
                        "student" -> {
                            val id = parser.getAttributeValue(null, "id").orEmpty()
                            val classId = parser.getAttributeValue(null, "classid").orEmpty()
                            val nm = clean(parser.getAttributeValue(null, "name"))
                            val fn = clean(parser.getAttributeValue(null, "firstname"))
                            val ln = clean(parser.getAttributeValue(null, "lastname"))
                            students.add(Student(id = id, classId = classId, name = nm, firstName = fn, lastName = ln))
                        }
                        "studentsubject" -> {
                            val stId = parser.getAttributeValue(null, "studentid").orEmpty()
                            val sbId = parser.getAttributeValue(null, "subjectid").orEmpty()
                            val sem = parser.getAttributeValue(null, "seminargroup").orEmpty().trim()
                            if (stId.isNotEmpty() && sbId.isNotEmpty()) {
                                studentSubjects.add(StudentSubject(studentId = stId, subjectId = sbId, seminarGroup = sem))
                            }
                        }
                        "lesson" -> {
                            val id = parser.getAttributeValue(null, "id").orEmpty()
                            rawLessons[id] = RawLesson(
                                id = id,
                                subjectId = parser.getAttributeValue(null, "subjectid").orEmpty(),
                                classIds = splitCsv(parser.getAttributeValue(null, "classids")),
                                groupIds = splitCsv(parser.getAttributeValue(null, "groupids")),
                                teacherIds = splitCsv(parser.getAttributeValue(null, "teacherids")),
                                roomIds = splitCsv(parser.getAttributeValue(null, "classroomids")),
                                seminarGroup = parser.getAttributeValue(null, "seminargroup").orEmpty().trim(),
                            )
                        }
                        "card" -> {
                            val lessonId = parser.getAttributeValue(null, "lessonid").orEmpty()
                            val period = parser.getAttributeValue(null, "period")?.toIntOrNull() ?: 0
                            val daysMask = parser.getAttributeValue(null, "days").orEmpty()
                            val roomIds = splitCsv(parser.getAttributeValue(null, "classroomids"))
                            rawCards.add(RawCard(lessonId = lessonId, period = period, daysMask = daysMask, roomIds = roomIds))
                        }
                    }
                }
                event = parser.next()
            }
        }

        val rooms = rawRooms.sortedWith(
            compareBy<Room>(
                { !(it.name.firstOrNull()?.isDigit() ?: false) },
                { it.name.takeWhile { c -> c.isDigit() }.toIntOrNull() ?: 0 },
                { it.name },
            )
        )
        val roomIndexById = HashMap<String, Int>(rooms.size)
        rooms.forEachIndexed { idx, r -> roomIndexById[r.id] = idx }

        val grid = HashMap<String, MutableMap<Int, MutableMap<Int, MutableList<LessonRecord>>>>()
        for (c in classes) {
            val dayMap = HashMap<Int, MutableMap<Int, MutableList<LessonRecord>>>()
            for (d in 0 until 5) dayMap[d] = HashMap()
            grid[c.id] = dayMap
        }

        var validCards = 0
        var maxPeriod = 8

        for (card in rawCards) {
            val les = rawLessons[card.lessonId] ?: continue
            val subjIdx = subjectIndexById[les.subjectId] ?: continue
            validCards++
            val p = card.period
            if (p <= 0) continue

            val tIndices = les.teacherIds.mapNotNull { teacherIndexById[it] }
            val rIndices = card.roomIds.mapNotNull { roomIndexById[it] }
                .ifEmpty { les.roomIds.mapNotNull { roomIndexById[it] } }
            val gIndices = les.groupIds.mapNotNull { groupIndexById[it] }
            val cIndices = les.classIds.mapNotNull { classIndexById[it] }

            val rec = LessonRecord(
                subjectIndex = subjIdx,
                teacherIndices = tIndices,
                roomIndices = rIndices,
                groupIndices = gIndices,
                classIndices = cIndices,
                seminarGroup = les.seminarGroup,
            )

            for (day in parseDays(card.daysMask)) {
                for (ci in cIndices) {
                    val classId = classes[ci].id
                    val cells = grid[classId]?.get(day) ?: continue
                    val list = cells.getOrPut(p) { mutableListOf() }
                    if (rec !in list) {
                        list.add(rec)
                        if (p > maxPeriod) maxPeriod = p
                    }
                }
            }
        }

        for ((_, dayMap) in grid) {
            for ((_, cells) in dayMap) {
                for ((_, list) in cells) {
                    list.sortWith(
                        compareBy<LessonRecord>(
                            { subjects[it.subjectIndex].kind != "lesson" },
                            { subjects[it.subjectIndex].short },
                        )
                    )
                }
            }
        }

        val parallels = HashMap<String, MutableList<String>>()
        for (c in classes) {
            val key = (c.parallel ?: 0).toString()
            parallels.getOrPut(key) { mutableListOf() }.add(c.id)
        }
        for ((_, cidList) in parallels) {
            cidList.sortWith(
                compareBy<String>(
                    { classes[classIndexById[it]!!].code },
                    { classes[classIndexById[it]!!].div ?: 0 },
                )
            )
        }

        val sortedPeriods = rawPeriods.sortedBy { it.n }.filter { it.n <= maxPeriod }
        val days = (0 until 5).map { DayInfo(i = it, short = DAYS_SHORT[it], full = DAYS_FULL[it]) }

        return RawSchedule(
            meta = ScheduleMeta(
                generated = LocalDate.now().toString(),
                hash = hash,
                cardsCount = validCards,
                days = days,
                periods = sortedPeriods,
            ),
            classes = classes,
            teachers = teachers,
            rooms = rooms,
            subjects = subjects,
            groups = groups,
            students = students,
            studentSubjects = studentSubjects,
            parallels = parallels,
            grid = grid,
        )
    }

    private fun detectEncoding(bytes: ByteArray): String {
        val head = String(bytes, 0, minOf(bytes.size, 256), Charsets.ISO_8859_1).lowercase()
        return if ("windows-1251" in head || "cp1251" in head) "windows-1251" else "UTF-8"
    }

    private fun sha1Hex(bytes: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-1").digest(bytes)
        return md.joinToString("") { "%02x".format(it) }
    }

    private fun clean(s: String?): String =
        (s ?: "").replace("\\", "/").replace(WS_REGEX, " ").trim()

    private fun splitCsv(s: String?): List<String> =
        (s ?: "").split(",").map { it.trim() }.filter { it.isNotEmpty() }

    private fun parseDays(mask: String): List<Int> {
        val out = sortedSetOf<Int>()
        for (part in mask.split(",")) {
            val p = part.trim()
            val len = minOf(p.length, 5)
            for (i in 0 until len) {
                if (p[i] == '1') out.add(i)
            }
        }
        return out.toList()
    }

    private fun kindOf(name: String): String {
        val low = name.trim().lowercase()
        return when {
            low.startsWith("вд.") || low.startsWith("вд,") -> "vd"
            low.startsWith("эк.") -> "ek"
            low.startsWith("индивидуальный проект") -> "project"
            low.startsWith("самоподготовка") -> "self"
            else -> "lesson"
        }
    }

    private fun catOf(name: String, kind: String): String {
        val low = name.lowercase()
        if ("физическая культура" in low) return "sport"
        for ((cat, keys) in CATS) {
            if (keys.any { it in low }) return cat
        }
        if (kind == "vd" || kind == "ek") return "extra"
        return "other"
    }

    private fun labelSubject(short: String): String {
        val s = short.trim()
        EXACT_SUBJECTS[s]?.let { return it }
        val m = LEVEL_REGEX.matchEntire(s) ?: return s
        val baseKey = m.groupValues[1].trim()
        val lvl = if (m.groupValues[2] == "б") "база" else "углубленно"
        val baseName = BASE_SUBJECTS[baseKey] ?: return s
        return "$baseName ($lvl)"
    }

    private fun parseClass(id: String, rawName: String, tutorId: String): ClassInfo {
        var working = rawName
        var div: Int? = null
        DIV_REGEX.find(working)?.let { m ->
            div = m.groupValues[1].toIntOrNull()
            working = working.substring(0, m.range.first).trim()
        }
        var profile: String? = null
        PROFILE_REGEX.find(working)?.let { m ->
            profile = m.groupValues[1].trim()
            working = working.substring(0, m.range.first).trim()
        }
        var parallel: Int? = null
        var code = working
        PARALLEL_REGEX.matchEntire(working)?.let { m ->
            parallel = m.groupValues[1].toIntOrNull()
            code = m.groupValues[2].trim()
        }
        var short = if (parallel != null) "$parallel $code".trim() else code
        if (div != null) short += " /$div"
        return ClassInfo(
            id = id,
            name = rawName,
            short = short,
            parallel = parallel,
            code = code,
            div = div,
            profile = profile,
            tutorId = tutorId,
        )
    }
}
