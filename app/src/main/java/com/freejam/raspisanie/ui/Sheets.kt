package com.freejam.raspisanie.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.freejam.raspisanie.data.Room
import com.freejam.raspisanie.domain.Entity
import com.freejam.raspisanie.domain.Entry
import com.freejam.raspisanie.domain.Filter
import com.freejam.raspisanie.domain.Mode
import com.freejam.raspisanie.domain.Occurrence
import com.freejam.raspisanie.domain.ScheduleIndex
import com.freejam.raspisanie.domain.toMinutes
import com.freejam.raspisanie.ui.theme.Inter
import com.freejam.raspisanie.ui.theme.LocalRasp
import com.freejam.raspisanie.ui.theme.SpaceGrotesk
import java.text.Collator
import java.util.Locale

private fun norm(s: String): String = s.lowercase().replace('ё', 'е').trim()

@Composable
fun SheetFrame(title: String, onClose: () -> Unit, content: @Composable () -> Unit) {
    val p = LocalRasp.current
    Column(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .drawBehind {
                drawRect(p.accentBrush(), topLeft = Offset(0f, 0f), size = Size(size.width, 2.dp.toPx()))
            },
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(p.line, topLeft = Offset(0f, size.height - 1.dp.toPx()), size = Size(size.width, 1.dp.toPx()))
                }
                .padding(start = 18.dp, end = 10.dp, top = 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                title.uppercase(),
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                letterSpacing = (-0.01).em,
                color = p.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Box(
                Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = p.ink2, modifier = Modifier.size(20.dp))
            }
        }
        content()
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    val p = LocalRasp.current
    Text(
        text.uppercase(),
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        letterSpacing = 0.14.em,
        color = p.muted,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp),
    )
}

@Composable
private fun SqChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val p = LocalRasp.current
    val shape = RoundedCornerShape(10.dp)
    Box(
        Modifier
            .height(38.dp)
            .clip(shape)
            .background(if (selected) p.surface2 else p.surface)
            .border(1.dp, if (selected) p.purple.copy(alpha = 0.6f) else p.line, shape)
            .clickable(onClick = onClick)
            .then(if (selected) Modifier.neonBottomBar(2.dp, p.accentBrush()) else Modifier)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label.uppercase(),
            fontFamily = SpaceGrotesk,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 12.sp,
            letterSpacing = 0.03.em,
            color = if (selected) p.ink else p.ink2,
        )
    }
}

@Composable
private fun ChipRow(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        content()
    }
}

@Composable
private fun OptRow(title: String, sub: String, selected: Boolean, centered: Boolean = false, onClick: () -> Unit) {
    val p = LocalRasp.current
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .background(if (selected) p.surface2 else p.surface)
            .clickable(onClick = onClick)
            .drawBehind {
                drawRect(p.line, topLeft = Offset(0f, size.height - 1.dp.toPx()), size = Size(size.width, 1.dp.toPx()))
                if (selected) drawRect(p.accentBrush(), size = Size(3.dp.toPx(), size.height))
            }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier.weight(1f),
            horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        ) {
            Text(
                title,
                fontFamily = Inter,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 15.sp,
                letterSpacing = (-0.01).em,
                color = p.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = if (centered) androidx.compose.ui.text.style.TextAlign.Center else null,
            )
            if (sub.isNotBlank()) {
                Text(
                    sub,
                    fontFamily = SpaceGrotesk,
                    fontSize = 12.sp,
                    color = p.muted,
                    textAlign = if (centered) androidx.compose.ui.text.style.TextAlign.Center else null,
                )
            }
        }
        if (selected) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = p.purple, modifier = Modifier.size(16.dp))
        }
    }
}

private data class PickRow(val id: String, val title: String, val sub: String, val header: String? = null)

private fun buildPickRows(index: ScheduleIndex, mode: Mode, query: String): List<PickRow> {
    val q = norm(query)
    val collator = Collator.getInstance(Locale("ru"))
    return when (mode) {
        Mode.CLASS -> {
            val byId = index.classes.associateBy { it.id }
            index.data.parallels.keys
                .sortedByDescending { it.toIntOrNull() ?: 0 }
                .flatMap { par ->
                    val items = index.data.parallels[par].orEmpty()
                        .mapNotNull { byId[it] }
                        .filter { q.isEmpty() || norm("${it.name} ${it.profile.orEmpty()}").contains(q) }
                    if (items.isEmpty()) emptyList()
                    else listOf(PickRow("", "", "", header = "$par параллель")) +
                        items.map { PickRow(it.id, it.name, it.profile.orEmpty()) }
                }
        }
        Mode.TEACHER -> index.teachers
            .filter { q.isEmpty() || norm(it.name).contains(q) }
            .sortedWith { a, b -> collator.compare(a.name, b.name) }
            .map { t ->
                val hours = index.teacherSlots[t.id]?.values?.sumOf { day -> day.count { it.value.isNotEmpty() } } ?: 0
                PickRow(t.id, t.name, "$hours ур./нед.")
            }
        Mode.ROOM -> index.rooms
            .filter { q.isEmpty() || norm(it.name).contains(q) }
            .sortedWith(
                compareBy<Room>(
                    { !(it.name.firstOrNull()?.isDigit() ?: false) },
                    { it.name.takeWhile { c -> c.isDigit() }.toIntOrNull() ?: 0 },
                    { it.name },
                ),
            )
            .map { r ->
                val hours = index.roomSlots[r.id]?.values?.sumOf { day -> day.count { it.value.isNotEmpty() } } ?: 0
                PickRow(r.id, r.name, "$hours ур./нед.")
            }
    }
}

@Composable
private fun SearchField(query: String, placeholder: String, onChange: (String) -> Unit) {
    val p = LocalRasp.current
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .height(44.dp)
            .clip(shape)
            .background(p.surface2)
            .border(1.dp, p.line, shape),
        contentAlignment = Alignment.CenterStart,
    ) {
        Icon(
            Icons.Filled.Search,
            contentDescription = null,
            tint = p.muted,
            modifier = Modifier.padding(start = 14.dp).size(17.dp),
        )
        BasicTextField(
            value = query,
            onValueChange = onChange,
            singleLine = true,
            textStyle = TextStyle(
                fontFamily = Inter,
                fontSize = 15.sp,
                color = p.ink,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            modifier = Modifier.fillMaxWidth().padding(start = 40.dp, end = 12.dp),
            decorationBox = { inner ->
                if (query.isEmpty()) {
                    Text(placeholder, fontFamily = Inter, fontSize = 14.5.sp, color = p.muted)
                }
                inner()
            },
        )
    }
}

@Composable
fun PickerSheet(index: ScheduleIndex, mode: Mode, selectedId: String, onPick: (String) -> Unit) {
    val rows = remember(mode) { buildPickRows(index, mode, "") }

    Column(Modifier.fillMaxWidth().fillMaxHeight(0.85f)) {
        if (rows.isEmpty()) {
            Text("Ничего не найдено", fontFamily = Inter, color = LocalRasp.current.muted, modifier = Modifier.padding(16.dp))
        }
        LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
            items(rows) { row ->
                if (row.header != null) {
                    SectionLabel(row.header)
                } else {
                    OptRow(row.title, row.sub, row.id == selectedId, centered = mode == Mode.ROOM) { onPick(row.id) }
                }
            }
        }
    }
}

@Composable
fun FiltersSheet(
    index: ScheduleIndex,
    mode: Mode,
    classId: String,
    filter: Filter,
    onToggleKind: (String) -> Unit,
    onGroup: (String) -> Unit,
    onStudent: (String) -> Unit,
    onReset: () -> Unit,
) {
    val p = LocalRasp.current
    val kinds = listOf("lesson" to "Уроки", "vd" to "Внеурочные", "ek" to "Элективные")
    val groups = if (mode == Mode.CLASS) index.groupOptions(classId) else emptyList()
    val students = remember(classId, mode) {
        if (mode == Mode.CLASS) index.studentsInClass(classId) else emptyList()
    }
    var studentQuery by remember { mutableStateOf("") }
    val filteredStudents = remember(students, studentQuery) {
        val q = norm(studentQuery)
        if (q.isEmpty()) students else students.filter { norm(it.name).contains(q) }
    }

    LazyColumn(
        Modifier.fillMaxWidth().fillMaxHeight(0.85f),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item {
            SectionLabel("Тип занятий")
            ChipRow {
                kinds.forEach { (key, label) ->
                    Box(Modifier.weight(1f)) {
                        SqChip(label, key in filter.kinds) { onToggleKind(key) }
                    }
                }
            }
        }

        if (groups.isNotEmpty()) {
            item {
                SectionLabel("Подгруппа класса")
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SqChip("Все", filter.group == "all") { onGroup("all") }
                    groups.forEach { g ->
                        SqChip(g.label, filter.group == g.id) { onGroup(g.id) }
                    }
                }
            }
        }

        if (filter.isActive) {
            item {
                val shape = RoundedCornerShape(12.dp)
                Box(
                    Modifier
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(shape)
                        .background(p.surface2)
                        .border(1.dp, p.purple.copy(alpha = 0.55f), shape)
                        .clickable(onClick = onReset),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "СБРОСИТЬ ВСЕ ФИЛЬТРЫ",
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = p.ink,
                    )
                }
            }
        }

        if (students.isNotEmpty()) {
            item {
                SectionLabel("Индивидуальный маршрут ученика (ВД / ЭК)")
                Text(
                    "Выберите себя, чтобы оставить в расписании только ваши потоки внеурочных и элективных курсов.",
                    fontFamily = Inter,
                    fontSize = 12.5.sp,
                    color = p.muted,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                )
                SearchField(studentQuery, "Фамилия или имя ученика…", onChange = { studentQuery = it })
                OptRow("Весь класс (все потоки)", "По умолчанию", filter.studentId.isEmpty()) {
                    onStudent("")
                }
            }
            items(filteredStudents, key = { it.id }) { st ->
                OptRow(st.name, "Индивидуальный учебный план", filter.studentId == st.id) {
                    onStudent(st.id)
                }
            }
        }
    }
}

@Composable
fun SettingsSheet(
    theme: String,
    keepScreenOn: Boolean,
    isRefreshing: Boolean,
    onTheme: (String) -> Unit,
    onKeepScreenOn: () -> Unit,
    onRefresh: () -> Unit,
) {
    val p = LocalRasp.current
    val catalog = com.freejam.raspisanie.ui.theme.themeCatalog
    var themeExpanded by remember { mutableStateOf(false) }
    val current = catalog.firstOrNull { it.id == theme } ?: catalog.first()

    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        SectionLabel("Тема оформления")

        // Выбранная тема — по тапу раскрывает/сворачивает список
        Row(
            Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(p.surface2)
                .border(1.dp, p.line2, RoundedCornerShape(12.dp))
                .clickable { themeExpanded = !themeExpanded }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ThemeSwatches(current.palette)
            Text(
                current.name,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = p.ink,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = p.muted)
        }

        if (themeExpanded) {
            catalog.forEach { info ->
                val selected = info.id == current.id
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(if (selected) p.surface2 else p.surface)
                        .clickable {
                            onTheme(info.id)
                            themeExpanded = false
                        }
                        .drawBehind {
                            drawRect(p.line, topLeft = Offset(0f, size.height - 1.dp.toPx()), size = Size(size.width, 1.dp.toPx()))
                            if (selected) drawRect(p.accentBrush(), size = Size(3.dp.toPx(), size.height))
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ThemeSwatches(info.palette)
                    Column(Modifier.weight(1f)) {
                        Text(
                            info.name,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            color = if (selected) p.ink else p.ink2,
                        )
                        Text(
                            info.sub,
                            fontFamily = Inter,
                            fontSize = 11.5.sp,
                            lineHeight = 14.sp,
                            color = p.muted2,
                        )
                    }
                    if (selected) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = p.purple, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Не гасить экран", fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = p.ink)
                Text("Удобно во время урока или на подставке", fontFamily = Inter, fontSize = 12.5.sp, color = p.muted)
            }
            Switch(
                checked = keepScreenOn,
                onCheckedChange = { onKeepScreenOn() },
                colors = SwitchDefaults.colors(checkedTrackColor = p.purple),
            )
        }

        val btnShape = RoundedCornerShape(12.dp)
        Box(
            Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .height(46.dp)
                .clip(btnShape)
                .background(p.surface2)
                .border(1.dp, p.purple.copy(alpha = 0.55f), btnShape)
                .clickable(enabled = !isRefreshing, onClick = onRefresh),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (isRefreshing) "СИНХРОНИЗАЦИЯ…" else "ОБНОВИТЬ РАСПИСАНИЕ СЕЙЧАС",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = p.ink,
            )
        }
    }
}

@Composable
private fun ThemeSwatches(pal: com.freejam.raspisanie.ui.theme.RaspPalette) {
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        listOf(pal.blue, pal.purple, pal.pink).forEach { c ->
            Box(Modifier.size(14.dp).clip(RoundedCornerShape(4.dp)).background(c))
        }
    }
}

@Composable
fun BellsSheet(index: ScheduleIndex, currentPeriod: Int?) {
    val p = LocalRasp.current
    LazyColumn(Modifier.fillMaxWidth().fillMaxHeight(0.75f)) {
        items(index.periods) { period ->
            val isNow = currentPeriod == period.n
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(if (isNow) p.surface2 else p.surface)
                    .drawBehind {
                        drawRect(p.line, topLeft = Offset(0f, size.height - 1.dp.toPx()), size = Size(size.width, 1.dp.toPx()))
                        if (isNow) drawRect(p.accentBrush(), size = Size(3.dp.toPx(), size.height))
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "${period.n}",
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (isNow) p.purple else p.ink,
                    modifier = Modifier.width(36.dp),
                )
                Text(rangeOf(period), fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, color = p.ink, modifier = Modifier.weight(1f))
                Text(
                    "${toMinutes(period.end) - toMinutes(period.start)} мин",
                    fontFamily = SpaceGrotesk,
                    fontSize = 12.sp,
                    color = p.muted,
                )
            }
        }
    }
}

@Composable
fun SearchSheet(
    index: ScheduleIndex,
    onSelect: (Mode, String) -> Unit,
    onStudent: (String) -> Unit,
    onSubject: (Int) -> Unit,
) {
    val p = LocalRasp.current
    var query by remember { mutableStateOf("") }
    val q = norm(query)

    val classes = if (q.isEmpty()) emptyList() else index.classes
        .filter { norm("${it.name} ${it.profile.orEmpty()} ${it.short}").contains(q) }.take(8)
    val teachers = if (q.isEmpty()) emptyList() else index.teachers.filter { norm(it.name).contains(q) }.take(8)
    val rooms = if (q.isEmpty()) emptyList() else index.rooms.filter { norm(it.name).contains(q) }.take(8)
    val students = if (q.isEmpty()) emptyList() else index.students.filter { norm(it.name).contains(q) }.take(10)
    val subjects = if (q.isEmpty()) emptyList() else index.subjects
        .mapIndexed { i, s -> i to s }
        .filter { norm("${it.second.name} ${it.second.short}").contains(q) }
        .take(8)

    LazyColumn(Modifier.fillMaxWidth().fillMaxHeight(0.85f)) {
        item {
            SearchField(query, "Класс, ученик, учитель, кабинет, предмет", onChange = { query = it })
        }
        if (q.isEmpty()) {
            item {
                Text(
                    "Например: 11 т-2, Аглиуллина, Храповицкий, 102, Информатика",
                    fontFamily = Inter,
                    fontSize = 13.sp,
                    color = p.muted,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
        if (classes.isNotEmpty()) {
            item { SectionLabel("Классы") }
            items(classes) { c -> OptRow(c.name, c.profile.orEmpty(), false) { onSelect(Mode.CLASS, c.id) } }
        }
        if (students.isNotEmpty()) {
            item { SectionLabel("Ученики (персональное расписание)") }
            items(students) { st ->
                OptRow(st.name, index.className(st.classId), false) { onStudent(st.id) }
            }
        }
        if (teachers.isNotEmpty()) {
            item { SectionLabel("Учителя") }
            items(teachers) { t -> OptRow(t.name, "Преподаватель", false) { onSelect(Mode.TEACHER, t.id) } }
        }
        if (rooms.isNotEmpty()) {
            item { SectionLabel("Кабинеты") }
            items(rooms) { r -> OptRow(r.name, "Кабинет", false) { onSelect(Mode.ROOM, r.id) } }
        }
        if (subjects.isNotEmpty()) {
            item { SectionLabel("Предметы") }
            items(subjects) { (i, s) -> OptRow(s.name, s.short, false) { onSubject(i) } }
        }
        if (q.isNotEmpty() && classes.isEmpty() && students.isEmpty() && teachers.isEmpty() && rooms.isEmpty() && subjects.isEmpty()) {
            item { Text("Ничего не найдено", fontFamily = Inter, color = p.muted, modifier = Modifier.padding(16.dp)) }
        }
    }
}

@Composable
fun SubjectSheet(index: ScheduleIndex, subjectIndex: Int, onSelect: (String) -> Unit) {
    val p = LocalRasp.current
    val subject = index.subjects.getOrNull(subjectIndex)
    val occurrences = index.occurrencesOf(subjectIndex)
    val byClass: List<Pair<String, List<Occurrence>>> = occurrences
        .groupBy { it.classId }
        .toList()
        .sortedBy { index.className(it.first) }

    LazyColumn(Modifier.fillMaxWidth().fillMaxHeight(0.8f)) {
        item {
            Text(
                subject?.name.orEmpty(),
                fontFamily = Inter,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = p.ink,
                modifier = Modifier.padding(16.dp),
            )
        }
        if (byClass.isEmpty()) {
            item { Text("Нет занятий", fontFamily = Inter, color = p.muted, modifier = Modifier.padding(16.dp)) }
        }
        items(byClass) { (classId, list) ->
            val slots = list.sortedWith(compareBy<Occurrence>({ it.day }, { it.period }))
                .joinToString(", ") { "${index.days[it.day].short} ${it.period}" }
            val teachers = list.flatMap { o -> o.entry.teachers.map { it.short } }.distinct().joinToString(", ")
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(p.surface2)
                    .clickable { onSelect(classId) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Text(index.className(classId), fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = p.ink)
                if (teachers.isNotBlank()) {
                    Text(teachers, fontFamily = Inter, fontSize = 12.5.sp, color = p.muted)
                }
                Text(slots, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Medium, fontSize = 12.sp, color = p.purple)
            }
            Spacer(Modifier.height(1.dp))
        }
    }
}

@Composable
fun DetailsSheet(
    index: ScheduleIndex,
    entity: Entity,
    entry: Entry,
    onSelect: (Mode, String) -> Unit,
) {
    val p = LocalRasp.current
    val slots = mutableListOf<Pair<String, String>>()
    for (day in index.days) {
        val byPeriod = index.slotsFor(entity)?.get(day.i).orEmpty()
        for ((n, list) in byPeriod.toSortedMap()) {
            if (list.any { it.key == entry.key }) {
                val period = index.periods.firstOrNull { it.n == n }
                slots.add("${day.full}, $n урок" to (period?.let { rangeOf(it) } ?: ""))
            }
        }
    }
    val groupNames = buildList {
        entry.groups
            .filter { entity.mode != Mode.CLASS || it.classId == entity.id }
            .map { it.name }
            .distinct()
            .filter { it != "Весь класс" }
            .forEach { add(it) }
        if (entry.seminarGroup.isNotEmpty()) {
            add("Поток ${entry.seminarGroup}")
        }
    }

    LazyColumn(Modifier.fillMaxWidth().fillMaxHeight(0.85f)) {
        item {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(entry.subject.name, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = p.ink)
                Text(
                    index.entryKindLabel(entry.kind).uppercase(),
                    fontFamily = SpaceGrotesk,
                    fontSize = 11.sp,
                    letterSpacing = 0.08.em,
                    color = p.muted,
                )
            }
        }
        item {
            DetailRow("Время") {
                if (slots.isEmpty()) {
                    Text("—", color = p.ink)
                } else {
                    slots.forEach { (label, time) ->
                        Text(
                            "$label${if (time.isNotBlank()) " · $time" else ""}",
                            fontFamily = Inter,
                            fontSize = 14.sp,
                            color = p.ink,
                        )
                    }
                }
            }
        }
        if (groupNames.isNotEmpty()) {
            item { DetailRow("Группа / поток") { Text(groupNames.joinToString(", "), fontFamily = Inter, fontSize = 14.sp, color = p.ink) } }
        }
        item {
            DetailRow(if (entry.classes.size > 1) "Классы" else "Класс") {
                entry.classes.forEach { cls ->
                    Text(
                        cls.name,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = p.purple,
                        modifier = Modifier.clickable { onSelect(Mode.CLASS, cls.id) },
                    )
                }
            }
        }
        item {
            DetailRow(if (entry.teachers.size > 1) "Учителя" else "Учитель") {
                if (entry.teachers.isEmpty()) {
                    Text("—", fontFamily = Inter, fontSize = 14.sp, color = p.muted)
                } else {
                    entry.teachers.forEach { t ->
                        Text(
                            t.name,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = p.purple,
                            modifier = Modifier.clickable { onSelect(Mode.TEACHER, t.id) },
                        )
                    }
                }
            }
        }
        item {
            DetailRow("Кабинет") {
                if (entry.rooms.isEmpty()) {
                    Text("не указан", fontFamily = Inter, fontSize = 14.sp, color = p.muted)
                } else {
                    entry.rooms.forEach { r ->
                        Text(
                            r.name,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = p.purple,
                            modifier = Modifier.clickable { onSelect(Mode.ROOM, r.id) },
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun DetailRow(label: String, content: @Composable () -> Unit) {
    val p = LocalRasp.current
    Row(
        Modifier
            .fillMaxWidth()
            .drawBehind {
                drawRect(p.line, topLeft = Offset(0f, size.height - 1.dp.toPx()), size = Size(size.width, 1.dp.toPx()))
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            label.uppercase(),
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            letterSpacing = 0.12.em,
            color = p.muted,
            modifier = Modifier.width(108.dp).padding(top = 3.dp),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            content()
        }
    }
}
