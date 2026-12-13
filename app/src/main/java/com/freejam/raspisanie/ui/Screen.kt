package com.freejam.raspisanie.ui

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.freejam.raspisanie.domain.Entry
import com.freejam.raspisanie.domain.Mode
import com.freejam.raspisanie.domain.ViewLayout
import com.freejam.raspisanie.ui.theme.Inter
import com.freejam.raspisanie.ui.theme.LocalRasp
import com.freejam.raspisanie.ui.theme.SpaceGrotesk
import kotlinx.coroutines.launch

private sealed interface Sheet {
    data object Picker : Sheet
    data object Filters : Sheet
    data object Search : Sheet
    data object Settings : Sheet
    data object Bells : Sheet
    data class Details(val entry: Entry) : Sheet
    data class Subject(val subjectIndex: Int) : Sheet
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RaspScreen(vm: ScheduleViewModel) {
    val state by vm.state.collectAsState()
    val index = state.index
    val p = LocalRasp.current
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var sheet by remember { mutableStateOf<Sheet?>(null) }

    LaunchedEffect(state.message) {
        val text = state.message ?: return@LaunchedEffect
        vm.consumeMessage()
        scope.launch { snackbar.showSnackbar(text) }
    }

    DisposableEffect(state.keepScreenOn) {
        val window = (context as? Activity)?.window
        if (state.keepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose { }
    }

    RaspBackground {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
                .padding(horizontal = 12.dp),
        ) {
            if (index == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Загрузка расписания…", fontFamily = SpaceGrotesk, color = p.muted)
                }
                return@RaspBackground
            }

            val mode = state.mode
            val selectedId = selectedIdOf(state)
            val entity = index.entityFor(mode, selectedId)
            val filter = state.filter
            val now = state.now
            val selectedStudent = if (mode == Mode.CLASS && filter.studentId.isNotEmpty()) {
                index.studentFor(filter.studentId)
            } else {
                null
            }

            val pickerLabel = when {
                entity == null -> "—"
                mode == Mode.TEACHER -> entity.short
                else -> entity.name
            }

            // 1. Верхняя панель: строгий бренд FJ + переключатель Режимов + переключатель ДЕНЬ / СЕТКА
            TopHeaderBar(
                mode = mode,
                layout = state.layout,
                onMode = { vm.setMode(it) },
                onLayout = { vm.setLayout(it) },
            )

            Spacer(Modifier.height(8.dp))

            // 2. Вторая строка: выбор класса/учителя/кабинета + Live-поле «сейчас/выходной» рядом
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                EntityControlBar(
                    pickerLabel = pickerLabel,
                    subtitle = selectedStudent?.let { "Ученик: ${it.name}" } ?: entity?.subtitle.orEmpty(),
                    centered = mode == Mode.ROOM,
                    modifier = Modifier.weight(1f),
                    onOpenPicker = { sheet = Sheet.Picker },
                )
                if (entity != null) {
                    LiveStatusBanner(
                        index = index,
                        entity = entity,
                        filter = filter,
                        now = now,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            val pagerState = rememberPagerState(
                initialPage = state.selectedDay.coerceIn(0, (index.days.size - 1).coerceAtLeast(0)),
                pageCount = { index.days.size },
            )

            LaunchedEffect(pagerState.settledPage) {
                if (pagerState.settledPage != state.selectedDay) {
                    vm.selectDay(pagerState.settledPage)
                }
            }

            // 4. Если выбран режим «ДЕНЬ» — полоса переключения дней недели ПН..ПТ
            if (state.layout == ViewLayout.DAY && entity != null) {
                val periodsAll = index.periods
                DaySelectorBar(
                    days = index.days,
                    pagerState = pagerState,
                    todayIndex = now?.day ?: -1,
                    lessonCountForDay = { d ->
                        periodsAll.count { index.visibleAt(entity, filter, d, it.n).isNotEmpty() }
                    },
                    onSelectDay = { targetDay ->
                        vm.selectDay(targetDay)
                        scope.launch {
                            pagerState.animateScrollToPage(
                                page = targetDay,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                            )
                        }
                    },
                )
                Spacer(Modifier.height(8.dp))
            }

            // 5. Основная область расписания
            Box(Modifier.fillMaxWidth().weight(1f)) {
                if (entity == null) {
                    EmptyState(filterActive = false, onReset = {})
                } else {
                    when (state.layout) {
                        ViewLayout.DAY -> {
                            SwipeableDayPager(
                                pagerState = pagerState,
                                index = index,
                                entity = entity,
                                filter = filter,
                                now = now,
                                onOpen = { sheet = Sheet.Details(it) },
                            )
                        }
                        ViewLayout.BOARD -> {
                            val periods = index.usedPeriods(entity, filter)
                            if (periods.isEmpty()) {
                                EmptyState(filterActive = filter.isActive, onReset = { vm.resetFilters() })
                            } else {
                                WeekBoard(index, entity, filter, now, periods) { sheet = Sheet.Details(it) }
                            }
                        }
                    }
                }
            }

            // 6. Крупные кнопки действий — только в admin-сборке
            if (com.freejam.raspisanie.BuildConfig.ADMIN_ACTIONS) {
                ActionsBar(
                    filterActive = filter.isActive,
                    isRefreshing = state.isRefreshing,
                    onSearch = { sheet = Sheet.Search },
                    onFilters = { sheet = Sheet.Filters },
                    onRefresh = { vm.refresh(silent = false) },
                )
                Spacer(Modifier.height(4.dp))
            }

            // 7. Нижний бар быстрых действий
            BottomFooterBar(
                filterActive = filter.isActive,
                onBells = { sheet = Sheet.Bells },
                onResetFilters = { vm.resetFilters() },
                onSettings = { sheet = Sheet.Settings },
            )
        }

        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 52.dp),
            )
        }

        val current = sheet
        if (current != null && index != null) {
            val entity = index.entityFor(state.mode, selectedIdOf(state))
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { sheet = null },
                sheetState = sheetState,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                containerColor = p.surface,
                dragHandle = null,
            ) {
                val close = { sheet = null }
                SheetFrame(title = sheetTitle(current, state.mode), onClose = close) {
                    when (current) {
                        Sheet.Picker -> PickerSheet(index, state.mode, selectedIdOf(state)) { id ->
                            vm.select(state.mode, id)
                            close()
                        }
                        Sheet.Filters -> FiltersSheet(
                            index = index,
                            mode = state.mode,
                            classId = state.classId,
                            filter = state.filter,
                            onToggleKind = { vm.toggleKind(it) },
                            onGroup = { vm.setGroup(it) },
                            onStudent = { stId ->
                                vm.setStudent(stId)
                                close()
                            },
                            onReset = { vm.resetFilters() },
                        )
                        Sheet.Search -> SearchSheet(
                            index = index,
                            onSelect = { m, id ->
                                vm.select(m, id)
                                close()
                            },
                            onStudent = { stId ->
                                vm.setStudent(stId)
                                close()
                            },
                            onSubject = { sheet = Sheet.Subject(it) },
                        )
                        Sheet.Settings -> SettingsSheet(
                            theme = state.theme,
                            keepScreenOn = state.keepScreenOn,
                            isRefreshing = state.isRefreshing,
                            onTheme = { vm.setTheme(it) },
                            onKeepScreenOn = { vm.toggleKeepScreenOn() },
                            onRefresh = { vm.refresh(silent = false) },
                        )
                        Sheet.Bells -> BellsSheet(index, state.now?.current?.n)
                        is Sheet.Details -> if (entity != null) {
                            DetailsSheet(index, entity, current.entry) { m, id ->
                                vm.select(m, id)
                                close()
                            }
                        }
                        is Sheet.Subject -> SubjectSheet(index, current.subjectIndex) { classId ->
                            vm.select(Mode.CLASS, classId)
                            close()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopHeaderBar(
    mode: Mode,
    layout: ViewLayout,
    onMode: (Mode) -> Unit,
    onLayout: (ViewLayout) -> Unit,
) {
    val p = LocalRasp.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // 1. Переключатель КЛАСС / УЧИТЕЛЬ / КАБИНЕТ — первым, высотой как строка выбора ниже
        val segShape = RoundedCornerShape(12.dp)
        Row(
            Modifier
                .weight(1f)
                .height(52.dp)
                .clip(segShape)
                .background(p.surface)
                .border(1.dp, p.line, segShape),
        ) {
            listOf(Mode.CLASS to "Класс", Mode.TEACHER to "Учитель", Mode.ROOM to "Каб.").forEach { (m, label) ->
                val active = m == mode
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(if (active) p.surface2 else Color.Transparent)
                        .clickable { onMode(m) }
                        .then(if (active) Modifier.neonBottomBar(2.dp, p.accentBrush()) else Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label.uppercase(),
                        fontFamily = SpaceGrotesk,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.5.sp,
                        letterSpacing = 0.02.em,
                        color = if (active) p.ink else p.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                    )
                }
            }
        }

        // 2. Правая половина: ДЕНЬ / СЕТКА + брендовый бейдж FJ в конце
        Row(
            Modifier
                .weight(1f)
                .height(52.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val viewShape = RoundedCornerShape(12.dp)
            Row(
                Modifier
                    .weight(1f)
                    .height(52.dp)
                    .clip(viewShape)
                    .background(p.surface)
                    .border(1.dp, p.line, viewShape),
            ) {
                listOf(ViewLayout.DAY to "ДЕНЬ", ViewLayout.BOARD to "СЕТКА").forEach { (ly, label) ->
                    val active = ly == layout
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (active) p.surface2 else Color.Transparent)
                            .clickable { onLayout(ly) }
                            .then(if (active) Modifier.neonBottomBar(2.dp, p.accentBrush()) else Modifier),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            fontFamily = SpaceGrotesk,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            letterSpacing = 0.04.em,
                            color = if (active) p.ink else p.muted,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Строгий брендовый бейдж FJ — в конце шапки, высотой со всю строку
            Box(
                Modifier
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .background(p.surface)
                    .border(1.dp, p.line, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "FJ",
                    style = TextStyle(
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 0.06.em,
                        brush = p.accentBrush(),
                    ),
                )
            }
        }
    }
}

@Composable
private fun EntityControlBar(
    pickerLabel: String,
    subtitle: String,
    centered: Boolean = false,
    modifier: Modifier = Modifier,
    onOpenPicker: () -> Unit,
) {
    val p = LocalRasp.current
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier
            .fillMaxHeight()
            .clip(shape)
            .background(p.surface)
            .border(1.dp, p.line, shape)
            .clickable(onClick = onOpenPicker)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (centered) {
            // Симметричный отступ слева — номер остаётся ровно по центру карточки
            Spacer(Modifier.width(24.dp))
        }
        Column(
            Modifier.weight(1f),
            horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        ) {
            Text(
                pickerLabel,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = (-0.01).em,
                color = p.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = if (centered) androidx.compose.ui.text.style.TextAlign.Center else null,
            )
            if (subtitle.isNotBlank()) {
                Text(
                    subtitle,
                    fontFamily = Inter,
                    fontSize = 10.5.sp,
                    color = if (subtitle.startsWith("Ученик:")) p.purple else p.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = p.muted)
    }
}

/* ── Крупные кнопки действий внизу (только admin-сборка) ────────── */

@Composable
private fun ActionsBar(
    filterActive: Boolean,
    isRefreshing: Boolean,
    onSearch: () -> Unit,
    onFilters: () -> Unit,
    onRefresh: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BigActionButton(Icons.Filled.Search, "ПОИСК", badge = false, busy = false, modifier = Modifier.weight(1f), onClick = onSearch)
        BigActionButton(Icons.Filled.List, "ФИЛЬТРЫ", badge = filterActive, busy = false, modifier = Modifier.weight(1f), onClick = onFilters)
        BigActionButton(Icons.Filled.Refresh, "ОБНОВИТЬ", badge = false, busy = isRefreshing, modifier = Modifier.weight(1f), onClick = onRefresh)
    }
}

@Composable
private fun BigActionButton(
    icon: ImageVector,
    label: String,
    badge: Boolean,
    busy: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val p = LocalRasp.current
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier
            .height(60.dp)
            .clip(shape)
            .background(p.surface2)
            .border(1.dp, p.line2, shape)
            .clickable(onClick = onClick),
    ) {
        // Фирменная неоновая нить по нижнему краю кнопки
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.76f)
                .height(2.dp)
                .background(p.accentBrush()),
        )
        Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = p.ink.copy(alpha = if (busy) 0.45f else 1f),
                modifier = Modifier.size(20.dp),
            )
            Text(
                label,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                letterSpacing = 0.09.em,
                color = p.ink.copy(alpha = if (busy) 0.75f else 1f),
            )
        }
        if (badge) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 9.dp, end = 11.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(p.accentBrush()),
            )
        }
    }
}

@Composable
private fun BottomFooterBar(
    filterActive: Boolean,
    onBells: () -> Unit,
    onResetFilters: () -> Unit,
    onSettings: () -> Unit,
) {
    val p = LocalRasp.current
    Box(
        Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .drawBehind {
                drawRect(p.line, topLeft = Offset(0f, 0f), size = Size(size.width, 1.dp.toPx()))
            }
            .padding(top = 10.dp, bottom = 5.dp),
    ) {
        FooterLink("Звонки", Modifier.align(Alignment.CenterStart), onClick = onBells)

        // «Настройки» без рамки: слово, подсвеченное двумя лучами света
        SettingsRaysButton(Modifier.align(Alignment.Center), onClick = onSettings)

        if (filterActive) {
            Text(
                "СБРОСИТЬ ФИЛЬТР",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 0.06.em,
                color = p.purple,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clickable(onClick = onResetFilters)
                    .padding(vertical = 6.dp),
            )
        } else {
            AuroraFreeJamText(Modifier.align(Alignment.CenterEnd))
        }
    }
}

/** FREEJAM — «северное сияние» внутри букв: живой перелив + мягкое не слепящее гало. */
@OptIn(ExperimentalTextApi::class)
@Composable
private fun AuroraFreeJamText(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "fj-aurora")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "fj-aurora-phase",
    )
    val aurora = listOf(
        Color(0xFF2DE0A8), // бирюза
        Color(0xFF6FD3FF), // лёд
        Color(0xFF7C6CFF), // фиолет
        Color(0xFFB388FF), // сирень
    )
    // сияние приглушено на 50% (полупрозрачные цвета), гало вокруг букв нет совсем;
    // полосы по-прежнему текут сквозь глифы — но тихо, без неоновой агрессии
    val dimmed = aurora.map { it.copy(alpha = 0.5f) }
    val sweep = -40f + 190f * phase
    val brush = Brush.linearGradient(
        colors = dimmed,
        start = Offset(sweep, 0f),
        end = Offset(sweep + 120f, 34f),
    )
    Box(modifier.height(48.dp), contentAlignment = Alignment.Center) {
        Text(
            "FREEJAM",
            style = TextStyle(
                brush = brush,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 0.08.em,
            ),
        )
    }
}

/** «Настройки» без рамки: два горизонтальных луча над и под словом,
 *  с лёгким перекатом блеска по лучам. */
@Composable
private fun SettingsRaysButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalRasp.current
    val transition = rememberInfiniteTransition(label = "fj-rays")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "fj-rays-phase",
    )
    Row(
        modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .drawBehind {
                val cy1 = 6.dp.toPx()
                val cy2 = size.height - 6.dp.toPx()
                val x0 = 4.dp.toPx()
                val w = size.width - 2 * x0
                val hMax = 2.2.dp.toPx()
                // луч сужается к краям — «линза» света
                fun rayLens(cy: Float, xa: Float, ww: Float) = Path().apply {
                    moveTo(xa, cy)
                    cubicTo(xa + ww * 0.3f, cy - hMax, xa + ww * 0.7f, cy - hMax, xa + ww, cy)
                    cubicTo(xa + ww * 0.7f, cy + hMax, xa + ww * 0.3f, cy + hMax, xa, cy)
                    close()
                }
                // лучи светятся постоянно — ровно, несильно, без пульсаций
                val steady = 0.30f
                drawPath(
                    rayLens(cy1, x0, w),
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, p.blue.copy(alpha = steady), p.purple.copy(alpha = steady), Color.Transparent)
                    ),
                )
                drawPath(
                    rayLens(cy2, x0, w),
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, p.purple.copy(alpha = steady), p.pink.copy(alpha = steady), Color.Transparent)
                    ),
                )
                // дополнительный свет летает замкнутым кругом:
                // по нижнему лучу вправо, по верхнему — обратно влево
                val seg = w * 0.4f
                val half = phase * 2f
                val onBottom = half <= 1f
                val pos = if (onBottom) half else 2f - half
                val fade = minOf(pos * 8f, (1f - pos) * 8f, 1f)
                val hx = x0 + (w - seg) * pos
                if (fade > 0f && onBottom) drawPath(
                    rayLens(cy2, hx, seg),
                    Brush.horizontalGradient(listOf(Color.Transparent, p.pink.copy(alpha = 0.65f * fade), Color.Transparent)),
                )
                if (fade > 0f && !onBottom) drawPath(
                    rayLens(cy1, hx, seg),
                    Brush.horizontalGradient(listOf(Color.Transparent, p.blue.copy(alpha = 0.65f * fade), Color.Transparent)),
                )
            }
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Filled.Settings,
            contentDescription = "Настройки",
            tint = p.muted2,
            modifier = Modifier.size(18.dp),
        )
        Text(
            "НАСТРОЙКИ",
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 0.1.em,
            color = p.ink,
        )
    }
}

private fun selectedIdOf(state: UiState): String = when (state.mode) {
    Mode.CLASS -> state.classId
    Mode.TEACHER -> state.teacherId
    Mode.ROOM -> state.roomId
}

private fun sheetTitle(sheet: Sheet, mode: Mode): String = when (sheet) {
    Sheet.Picker -> when (mode) {
        Mode.CLASS -> "Выбор класса"
        Mode.TEACHER -> "Выбор учителя"
        Mode.ROOM -> "Выбор кабинета"
    }
    Sheet.Filters -> "Фильтры и маршрут"
    Sheet.Search -> "Поиск по расписанию"
    Sheet.Settings -> "Настройки"
    Sheet.Bells -> "Расписание звонков"
    is Sheet.Details -> sheet.entry.subject.short
    is Sheet.Subject -> "Предмет"
}

@Composable
private fun FooterLink(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalRasp.current
    // по средней линии футера, крупнее, вся высота — тапабельна
    Box(
        modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label.uppercase(),
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            letterSpacing = 0.1.em,
            color = p.muted2,
        )
    }
}
