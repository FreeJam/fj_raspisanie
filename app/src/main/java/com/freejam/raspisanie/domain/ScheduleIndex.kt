package com.freejam.raspisanie.domain

import com.freejam.raspisanie.data.ClassInfo
import com.freejam.raspisanie.data.Group
import com.freejam.raspisanie.data.LessonRecord
import com.freejam.raspisanie.data.Period
import com.freejam.raspisanie.data.RawSchedule
import com.freejam.raspisanie.data.Room
import com.freejam.raspisanie.data.Student
import com.freejam.raspisanie.data.Subject
import com.freejam.raspisanie.data.Teacher
import java.time.LocalDateTime

enum class Mode { CLASS, TEACHER, ROOM }

enum class ViewLayout { DAY, BOARD }

data class Entity(
    val mode: Mode,
    val id: String,
    val name: String,
    val short: String,
    val subtitle: String = "",
)

data class Entry(
    val subjectIndex: Int,
    val subject: Subject,
    val teachers: List<Teacher>,
    val rooms: List<Room>,
    val groups: List<Group>,
    val classes: List<ClassInfo>,
    val seminarGroup: String,
    val key: String,
) {
    val kind: String
        get() = when (subject.kind) {
            "vd" -> "vd"
            "ek" -> "ek"
            else -> "lesson"
        }
}

data class Occurrence(
    val classId: String,
    val day: Int,
    val period: Int,
    val entry: Entry,
)

/** dayIndex (0..4) -> periodNumber -> list of Entry */
typealias Slots = Map<Int, Map<Int, List<Entry>>>

data class Filter(
    val kinds: Set<String> = setOf("lesson", "vd", "ek"),
    val group: String = "all",
    val studentId: String = "",
) {
    val isActive: Boolean
        get() = group != "all" || studentId.isNotEmpty() || kinds.size < 3
}

data class GroupOption(
    val id: String,
    val label: String,
    val short: String,
)

data class NowInfo(
    val day: Int,
    val current: Period?,
    val next: Period?,
    val minutes: Int,
)

val GROUP_SHORT = mapOf(
    "Весь класс" to "",
    "1 группа" to "1 гр",
    "2 группа" to "2 гр",
    "Мальчики" to "мал",
    "Девочки" to "дев",
)

fun toMinutes(time: String): Int {
    val parts = time.split(":")
    return (parts.getOrNull(0)?.toIntOrNull() ?: 0) * 60 + (parts.getOrNull(1)?.toIntOrNull() ?: 0)
}

class ScheduleIndex(val data: RawSchedule) {

    val days = data.meta.days
    val periods = data.meta.periods
    val teachers = data.teachers
    val rooms = data.rooms
    val classes = data.classes
    val subjects = data.subjects
    val students = data.students

    private val classById = classes.associateBy { it.id }
    private val teacherById = teachers.associateBy { it.id }
    private val studentById = students.associateBy { it.id }

    /** studentId -> (subjectId -> Set<seminarGroup>) */
    private val studentSeminars: Map<String, Map<String, Set<String>>>

    val classSlots: Map<String, Slots>
    val teacherSlots: Map<String, Slots>
    val roomSlots: Map<String, Slots>
    val subjectOccurrences: Map<Int, List<Occurrence>>

    init {
        val semMap = HashMap<String, HashMap<String, MutableSet<String>>>()
        for (ss in data.studentSubjects) {
            semMap.getOrPut(ss.studentId) { HashMap() }
                .getOrPut(ss.subjectId) { HashSet() }
                .add(ss.seminarGroup)
        }
        studentSeminars = semMap

        val classMap = HashMap<String, Slots>()
        val teacherAcc = HashMap<String, HashMap<Int, HashMap<Int, MutableList<Entry>>>>()
        val roomAcc = HashMap<String, HashMap<Int, HashMap<Int, MutableList<Entry>>>>()
        val subjectAcc = HashMap<Int, MutableList<Occurrence>>()

        for ((classId, dayMap) in data.grid) {
            val byDay = HashMap<Int, HashMap<Int, List<Entry>>>()
            for ((day, periodMap) in dayMap) {
                val byPeriod = HashMap<Int, List<Entry>>()
                for ((period, records) in periodMap) {
                    val entries = records.mapNotNull { toEntry(it) }
                    byPeriod[period] = entries
                    for (entry in entries) {
                        for (t in entry.teachers) add(teacherAcc, t.id, day, period, entry)
                        for (r in entry.rooms) add(roomAcc, r.id, day, period, entry)
                        val list = subjectAcc.getOrPut(entry.subjectIndex) { mutableListOf() }
                        if (list.none { it.classId == classId && it.day == day && it.period == period }) {
                            list.add(Occurrence(classId, day, period, entry))
                        }
                    }
                }
                byDay[day] = byPeriod
            }
            classMap[classId] = byDay
        }

        classSlots = classMap
        teacherSlots = teacherAcc
        roomSlots = roomAcc
        subjectOccurrences = subjectAcc
    }

    private fun add(
        store: HashMap<String, HashMap<Int, HashMap<Int, MutableList<Entry>>>>,
        id: String,
        day: Int,
        period: Int,
        entry: Entry,
    ) {
        val list = store.getOrPut(id) { HashMap() }
            .getOrPut(day) { HashMap() }
            .getOrPut(period) { mutableListOf() }
        if (list.none { it.key == entry.key }) list.add(entry)
    }

    private fun toEntry(record: LessonRecord): Entry? {
        val subject = subjects.getOrNull(record.subjectIndex) ?: return null
        val key = listOf(
            record.subjectIndex,
            record.teacherIndices.joinToString(","),
            record.roomIndices.joinToString(","),
            record.groupIndices.joinToString(","),
            record.classIndices.joinToString(","),
            record.seminarGroup,
        ).joinToString("|")

        return Entry(
            subjectIndex = record.subjectIndex,
            subject = subject,
            teachers = record.teacherIndices.mapNotNull { teachers.getOrNull(it) },
            rooms = record.roomIndices.mapNotNull { rooms.getOrNull(it) },
            groups = record.groupIndices.mapNotNull { data.groups.getOrNull(it) },
            classes = record.classIndices.mapNotNull { classes.getOrNull(it) },
            seminarGroup = record.seminarGroup,
            key = key,
        )
    }

    fun entityFor(mode: Mode, id: String): Entity? = when (mode) {
        Mode.CLASS -> classById[id]?.let {
            val tutor = teacherById[it.tutorId]?.short.orEmpty()
            val sub = listOfNotNull(
                it.profile?.takeIf { p -> p.isNotBlank() },
                tutor.takeIf { t -> t.isNotBlank() }?.let { t -> "кл. рук. $t" },
            ).joinToString(" · ")
            Entity(mode, it.id, it.name, it.short, sub)
        }
        Mode.TEACHER -> teacherById[id]?.let {
            Entity(mode, it.id, it.name, it.short, "")
        }
        Mode.ROOM -> rooms.firstOrNull { it.id == id }?.let {
            Entity(mode, it.id, it.name, it.short, "")
        }
    }

    fun studentFor(studentId: String): Student? = studentById[studentId]

    fun studentsInClass(classId: String): List<Student> =
        students.filter { it.classId == classId }.sortedBy { it.name }

    fun slotsFor(entity: Entity): Slots? = when (entity.mode) {
        Mode.CLASS -> classSlots[entity.id]
        Mode.TEACHER -> teacherSlots[entity.id]
        Mode.ROOM -> roomSlots[entity.id]
    }

    fun entriesAt(entity: Entity, day: Int, period: Int): List<Entry> =
        slotsFor(entity)?.get(day)?.get(period).orEmpty()

    fun visibleAt(entity: Entity, filter: Filter, day: Int, period: Int): List<Entry> =
        entriesAt(entity, day, period).filter { passes(it, entity, filter) }

    fun passes(entry: Entry, entity: Entity, filter: Filter): Boolean {
        if (entry.kind !in filter.kinds) return false
        if (entity.mode == Mode.CLASS) {
            if (filter.group != "all") {
                val ownGroups = entry.groups.filter { it.classId == entity.id }
                if (ownGroups.isNotEmpty() && ownGroups.none { it.entire || it.id == filter.group }) {
                    return false
                }
            }
            if (filter.studentId.isNotEmpty() && entry.seminarGroup.isNotEmpty()) {
                val allowed = studentSeminars[filter.studentId]?.get(entry.subject.id)
                if (allowed == null || entry.seminarGroup !in allowed) {
                    return false
                }
            }
        }
        return true
    }

    /** Уроки, которые реально есть в неделе у сущности (с учётом фильтров). */
    fun usedPeriods(entity: Entity, filter: Filter): List<Period> {
        var max = 0
        for (day in days) {
            val byPeriod = slotsFor(entity)?.get(day.i).orEmpty()
            for (p in byPeriod.keys) {
                if (visibleAt(entity, filter, day.i, p).isNotEmpty()) max = maxOf(max, p)
            }
        }
        return if (max == 0) emptyList() else periods.filter { it.n <= max }
    }

    /** Уроки конкретного дня (от первого до последнего занятого слота в этот день, включая окна между ними). */
    fun dayPeriods(entity: Entity, filter: Filter, dayIndex: Int): List<Period> {
        val byPeriod = slotsFor(entity)?.get(dayIndex).orEmpty()
        var minP = Int.MAX_VALUE
        var maxP = 0
        for (p in byPeriod.keys) {
            if (visibleAt(entity, filter, dayIndex, p).isNotEmpty()) {
                if (p < minP) minP = p
                if (p > maxP) maxP = p
            }
        }
        if (maxP == 0) return emptyList()
        return periods.filter { it.n in 1..maxP }
    }

    fun groupOptions(classId: String): List<GroupOption> =
        data.groups
            .filter { it.classId == classId && (it.divtag == "1" || it.divtag == "2") }
            .map { GroupOption(it.id, it.name, GROUP_SHORT[it.name] ?: it.name) }

    fun groupChips(entry: Entry, classId: String): List<String> {
        val chips = mutableListOf<String>()
        if (classId.isNotEmpty()) {
            val own = entry.groups.filter { it.classId == classId }
            if (own.isNotEmpty() && own.none { it.entire }) {
                for (g in own) {
                    val s = GROUP_SHORT[g.name] ?: g.name
                    if (s.isNotEmpty() && s !in chips) chips.add(s)
                }
            }
        }
        if (entry.seminarGroup.isNotEmpty()) {
            val semLabel = "поток ${entry.seminarGroup}"
            if (semLabel !in chips) chips.add(semLabel)
        }
        return chips
    }

    fun className(id: String): String = classById[id]?.name.orEmpty()

    fun nowInfo(now: LocalDateTime): NowInfo {
        val dow = now.dayOfWeek.value
        val day = if (dow in 1..5) dow - 1 else -1
        val minutes = now.hour * 60 + now.minute
        if (day < 0) return NowInfo(-1, null, null, minutes)
        return NowInfo(
            day = day,
            current = periods.firstOrNull { minutes >= toMinutes(it.start) && minutes < toMinutes(it.end) },
            next = periods.firstOrNull { toMinutes(it.start) > minutes },
            minutes = minutes,
        )
    }

    /** Первый видимый урок в клетке (с учётом фильтров ученика/группы) — для строки «сейчас». */
    fun lessonAt(entity: Entity, filter: Filter, day: Int, period: Period?): Entry? =
        if (day < 0 || period == null) null else visibleAt(entity, filter, day, period.n).firstOrNull()
            ?: entriesAt(entity, day, period.n).firstOrNull()

    fun classShort(list: List<ClassInfo>): String {
        val names = list.map { it.short.replace(Regex("\\s*/\\s*"), "/") }
        return when {
            names.size > 2 -> "${names[0]} +${names.size - 1}"
            else -> names.joinToString(", ")
        }
    }

    fun entryKindLabel(kind: String): String = when (kind) {
        "vd" -> "Внеурочное занятие"
        "ek" -> "Элективный курс"
        "project" -> "Индивидуальный проект"
        "self" -> "Самоподготовка"
        else -> "Урок"
    }

    fun occurrencesOf(subjectIndex: Int): List<Occurrence> = subjectOccurrences[subjectIndex].orEmpty()
}
