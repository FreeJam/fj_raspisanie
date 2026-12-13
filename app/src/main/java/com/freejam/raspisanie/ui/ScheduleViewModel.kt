package com.freejam.raspisanie.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.freejam.raspisanie.data.FetchResult
import com.freejam.raspisanie.data.RawSchedule
import com.freejam.raspisanie.data.ScheduleRepository
import com.freejam.raspisanie.domain.Filter
import com.freejam.raspisanie.domain.Mode
import com.freejam.raspisanie.domain.NowInfo
import com.freejam.raspisanie.domain.ScheduleIndex
import com.freejam.raspisanie.domain.ViewLayout
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime

data class UiState(
    val index: ScheduleIndex? = null,
    val mode: Mode = Mode.CLASS,
    val layout: ViewLayout = ViewLayout.DAY,
    val selectedDay: Int = 0,
    val classId: String = "",
    val teacherId: String = "",
    val roomId: String = "",
    val filter: Filter = Filter(),
    val theme: String = "dark",
    val keepScreenOn: Boolean = false,
    val isRefreshing: Boolean = false,
    val now: NowInfo? = null,
    val message: String? = null,
)

class ScheduleViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("fj_raspisanie", Context.MODE_PRIVATE)
    private val repository = ScheduleRepository(app)

    private val _state = MutableStateFlow(readPrefs())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var raw: RawSchedule? = null
    private var initialDaySet = false

    init {
        viewModelScope.launch {
            val local = repository.loadLocal()
            raw = local
            install(local)
            refresh(silent = true)
        }
        viewModelScope.launch {
            while (true) {
                tick()
                delay(20_000)
            }
        }
    }

    fun tick() {
        val index = _state.value.index ?: return
        _state.update { it.copy(now = index.nowInfo(LocalDateTime.now())) }
    }

    fun refresh(silent: Boolean = false) {
        val current = raw ?: return
        viewModelScope.launch {
            if (!silent) _state.update { it.copy(isRefreshing = true) }
            val res = repository.fetchFromRemote(current, force = !silent)
            _state.update { it.copy(isRefreshing = false) }
            when (res) {
                is FetchResult.Updated -> {
                    raw = res.schedule
                    install(res.schedule)
                    if (!silent) {
                        setMessage("Расписание обновлено (${res.schedule.meta.cardsCount} уроков)")
                    } else {
                        setMessage("Расписание обновлено")
                    }
                }
                is FetchResult.Unchanged -> {
                    if (!silent) setMessage("Установлена актуальная версия расписания")
                }
                FetchResult.Error -> {
                    if (!silent) setMessage("Нет сети — показана сохранённая копия")
                }
            }
        }
    }

    fun select(mode: Mode, id: String) {
        val current = _state.value
        val next = when (mode) {
            Mode.CLASS -> current.copy(
                mode = mode,
                classId = id,
                filter = if (current.classId == id) current.filter else current.filter.copy(group = "all", studentId = ""),
            )
            Mode.TEACHER -> current.copy(mode = mode, teacherId = id)
            Mode.ROOM -> current.copy(mode = mode, roomId = id)
        }
        update(next)
    }

    fun setMode(mode: Mode) {
        val s = _state.value
        update(s.copy(mode = mode))
    }

    fun setLayout(layout: ViewLayout) {
        update(_state.value.copy(layout = layout))
    }

    fun selectDay(dayIndex: Int) {
        val d = dayIndex.coerceIn(0, 4)
        _state.update { it.copy(selectedDay = d) }
    }

    fun toggleKind(kind: String) {
        val s = _state.value
        val kinds = if (kind in s.filter.kinds) s.filter.kinds - kind else s.filter.kinds + kind
        if (kinds.isEmpty()) return
        update(s.copy(filter = s.filter.copy(kinds = kinds)))
    }

    fun setGroup(id: String) {
        val s = _state.value
        update(s.copy(filter = s.filter.copy(group = id)))
    }

    fun setStudent(studentId: String) {
        val s = _state.value
        val index = s.index
        val student = index?.studentFor(studentId)
        val nextClassId = if (student != null && student.classId.isNotEmpty()) student.classId else s.classId
        update(
            s.copy(
                mode = if (student != null) Mode.CLASS else s.mode,
                classId = nextClassId,
                filter = s.filter.copy(studentId = studentId),
            )
        )
    }

    fun resetFilters() {
        val s = _state.value
        update(s.copy(filter = Filter()))
    }

    fun setTheme(theme: String) = update(_state.value.copy(theme = theme))

    fun toggleKeepScreenOn() = update(_state.value.copy(keepScreenOn = !_state.value.keepScreenOn))

    fun consumeMessage() = _state.update { it.copy(message = null) }

    private fun setMessage(text: String) = _state.update { it.copy(message = text) }

    private fun install(schedule: RawSchedule) {
        val index = ScheduleIndex(schedule)
        val s = _state.value
        val classId = index.classes.firstOrNull { it.id == s.classId }?.id ?: defaultClassId(index)
        val teacherId = index.teachers.firstOrNull { it.id == s.teacherId }?.id ?: index.teachers.firstOrNull()?.id.orEmpty()
        val roomId = index.rooms.firstOrNull { it.id == s.roomId }?.id ?: index.rooms.firstOrNull()?.id.orEmpty()
        val now = index.nowInfo(LocalDateTime.now())
        val day = if (!initialDaySet) {
            initialDaySet = true
            if (now.day in 0..4) now.day else 0
        } else {
            s.selectedDay.coerceIn(0, 4)
        }
        _state.update {
            it.copy(
                index = index,
                classId = classId,
                teacherId = teacherId,
                roomId = roomId,
                selectedDay = day,
                now = now,
            )
        }
        savePrefs(_state.value)
    }

    private fun defaultClassId(index: ScheduleIndex): String {
        val preferred = index.classes.firstOrNull { it.short == "11 т-2 /1" }
        if (preferred != null) return preferred.id
        val top = index.data.parallels.keys.mapNotNull { it.toIntOrNull() }.maxOrNull()
        return index.data.parallels[top?.toString()]?.firstOrNull() ?: index.classes.firstOrNull()?.id.orEmpty()
    }

    private fun update(next: UiState) {
        _state.value = next
        savePrefs(next)
    }

    private fun readPrefs(): UiState {
        val kinds = prefs.getStringSet("kinds", null)?.toSet() ?: setOf("lesson", "vd", "ek")
        val nowDow = LocalDateTime.now().dayOfWeek.value
        val initialDay = if (nowDow in 1..5) nowDow - 1 else 0
        return UiState(
            mode = runCatching { Mode.valueOf(prefs.getString("mode", "CLASS")!!) }.getOrDefault(Mode.CLASS),
            layout = runCatching { ViewLayout.valueOf(prefs.getString("layout", "DAY")!!) }.getOrDefault(ViewLayout.DAY),
            selectedDay = initialDay,
            classId = prefs.getString("classId", "").orEmpty(),
            teacherId = prefs.getString("teacherId", "").orEmpty(),
            roomId = prefs.getString("roomId", "").orEmpty(),
            filter = Filter(
                kinds = kinds.ifEmpty { setOf("lesson", "vd", "ek") },
                group = prefs.getString("group", "all") ?: "all",
                studentId = prefs.getString("studentId", "").orEmpty(),
            ),
            theme = prefs.getString("theme", "dark") ?: "dark",
            keepScreenOn = prefs.getBoolean("keepScreenOn", false),
        )
    }

    private fun savePrefs(s: UiState) {
        prefs.edit()
            .putString("mode", s.mode.name)
            .putString("layout", s.layout.name)
            .putString("classId", s.classId)
            .putString("teacherId", s.teacherId)
            .putString("roomId", s.roomId)
            .putStringSet("kinds", s.filter.kinds)
            .putString("group", s.filter.group)
            .putString("studentId", s.filter.studentId)
            .putString("theme", s.theme)
            .putBoolean("keepScreenOn", s.keepScreenOn)
            .apply()
    }
}
