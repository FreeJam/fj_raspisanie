package com.freejam.raspisanie.data

data class DayInfo(
    val i: Int,
    val short: String,
    val full: String,
)

data class Period(
    val n: Int,
    val start: String,
    val end: String,
)

data class ClassInfo(
    val id: String,
    val name: String,
    val short: String,
    val parallel: Int? = null,
    val code: String = "",
    val div: Int? = null,
    val profile: String? = null,
    val tutorId: String = "",
)

data class Teacher(
    val id: String,
    val name: String,
    val short: String,
)

data class Room(
    val id: String,
    val name: String,
    val short: String,
)

data class Subject(
    val id: String,
    val name: String,
    val short: String,
    val kind: String = "lesson",
    val cat: String = "other",
)

data class Group(
    val id: String,
    val classId: String,
    val name: String,
    val entire: Boolean = false,
    val divtag: String = "",
    val count: String = "",
)

data class Student(
    val id: String,
    val classId: String,
    val name: String,
    val firstName: String = "",
    val lastName: String = "",
)

data class StudentSubject(
    val studentId: String,
    val subjectId: String,
    val seminarGroup: String,
)

data class LessonRecord(
    val subjectIndex: Int,
    val teacherIndices: List<Int>,
    val roomIndices: List<Int>,
    val groupIndices: List<Int>,
    val classIndices: List<Int>,
    val seminarGroup: String = "",
)

data class ScheduleMeta(
    val generated: String,
    val hash: String,
    val cardsCount: Int,
    val days: List<DayInfo>,
    val periods: List<Period>,
)

data class RawSchedule(
    val meta: ScheduleMeta,
    val classes: List<ClassInfo>,
    val teachers: List<Teacher>,
    val rooms: List<Room>,
    val subjects: List<Subject>,
    val groups: List<Group>,
    val students: List<Student>,
    val studentSubjects: List<StudentSubject>,
    val parallels: Map<String, List<String>>,
    /** grid[classId][dayIndex][periodNumber] = list of LessonRecord */
    val grid: Map<String, Map<Int, Map<Int, List<LessonRecord>>>>,
)
