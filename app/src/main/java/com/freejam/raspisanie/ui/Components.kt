package com.freejam.raspisanie.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp as floatLerp
import kotlin.math.absoluteValue
import com.freejam.raspisanie.data.DayInfo
import com.freejam.raspisanie.data.Period
import com.freejam.raspisanie.domain.Entity
import com.freejam.raspisanie.domain.Entry
import com.freejam.raspisanie.domain.Filter
import com.freejam.raspisanie.domain.Mode
import com.freejam.raspisanie.domain.NowInfo
import com.freejam.raspisanie.domain.ScheduleIndex
import com.freejam.raspisanie.ui.art.drawSubjectArt
import com.freejam.raspisanie.ui.art.pickMotif
import com.freejam.raspisanie.ui.theme.Inter
import com.freejam.raspisanie.ui.theme.LocalRasp
import com.freejam.raspisanie.ui.theme.OkGreen
import com.freejam.raspisanie.ui.theme.SpaceGrotesk
import com.freejam.raspisanie.ui.theme.categoryColor
import com.freejam.raspisanie.ui.theme.dayAccent

fun fmtTime(t: String): String {
    val parts = t.split(":")
    if (parts.size < 2) return t
    return "%02d:%02d".format(parts[0].toIntOrNull() ?: 0, parts[1].toIntOrNull() ?: 0)
}

fun rangeOf(p: Period): String = "${fmtTime(p.start)}–${fmtTime(p.end)}"

fun plural(n: Int, one: String, few: String, many: String): String {
    val m100 = n % 100
    val m10 = n % 10
    return when {
        m100 in 11..19 -> many
        m10 == 1 -> one
        m10 in 2..4 -> few
        else -> many
    }
}

private fun minutesOf(time: String): Int {
    val parts = time.split(":")
    return (parts.getOrNull(0)?.toIntOrNull() ?: 0) * 60 + (parts.getOrNull(1)?.toIntOrNull() ?: 0)
}

/* ── плашки и бейджи ─────────────────────────────────────────────── */

@Composable
fun RoomBadge(text: String, accent: Color, compact: Boolean = false) {
    val p = LocalRasp.current
    val shape = RoundedCornerShape(8.dp)
    Text(
        text = text,
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = if (compact) 10.sp else 12.sp,
        letterSpacing = 0.02.sp,
        color = p.ink,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .clip(shape)
            .background(lerp(p.surface2, accent, 0.14f))
            .border(1.dp, accent.copy(alpha = 0.38f), shape)
            .padding(horizontal = if (compact) 6.dp else 8.dp, vertical = if (compact) 2.dp else 3.dp),
    )
}

@Composable
fun GroupBadge(text: String) {
    val p = LocalRasp.current
    val shape = RoundedCornerShape(6.dp)
    Text(
        text = text.uppercase(),
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.SemiBold,
        fontSize = 9.5.sp,
        letterSpacing = 0.06.em,
        color = p.ink2,
        maxLines = 1,
        modifier = Modifier
            .clip(shape)
            .background(p.surface2)
            .border(1.dp, p.line2, shape)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Composable
fun KindBadge(kind: String) {
    if (kind == "lesson") return
    val p = LocalRasp.current
    val label = when (kind) {
        "vd" -> "ВНЕУРОЧН."
        "ek" -> "ЭЛЕКТИВ"
        else -> kind.uppercase()
    }
    val shape = RoundedCornerShape(6.dp)
    Text(
        text = label,
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.SemiBold,
        fontSize = 9.sp,
        letterSpacing = 0.08.em,
        color = p.muted2,
        modifier = Modifier
            .clip(shape)
            .background(p.surface2)
            .border(1.dp, p.line, shape)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

/* ── Live-капсула статуса («Сейчас идет» / «Перемена» / таймер) ───── */

@Composable
fun LiveStatusBanner(
    index: ScheduleIndex,
    entity: Entity,
    filter: Filter,
    now: NowInfo?,
    modifier: Modifier = Modifier,
) {
    val p = LocalRasp.current
    if (now == null) return
    val transition = rememberInfiniteTransition(label = "live-dot")
    val pulse by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse",
    )

    val isActiveLesson = now.day in 0..4 && now.current != null
    val progress: Float = if (isActiveLesson && now.current != null) {
        val startM = minutesOf(now.current.start)
        val endM = minutesOf(now.current.end)
        val total = (endM - startM).coerceAtLeast(1)
        ((now.minutes - startM).toFloat() / total.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val text = buildAnnotatedString {
        when {
            now.day < 0 -> {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontFamily = SpaceGrotesk, color = p.ink)) {
                    append("ВЫХОДНОЙ")
                }
                withStyle(SpanStyle(color = p.muted)) {
                    append("  ·  Расписание на учебную неделю")
                }
            }
            now.current != null -> {
                val cur = now.current
                val lesson = index.lessonAt(entity, filter, now.day, cur)
                val room = lesson?.rooms?.joinToString(", ") { it.short }.orEmpty()
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontFamily = SpaceGrotesk, color = p.ink)) {
                    append("УРОК ${cur.n}")
                }
                if (lesson != null) {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = p.ink2)) {
                        append("  ·  ${lesson.subject.short}")
                    }
                    if (room.isNotBlank()) {
                        withStyle(SpanStyle(color = p.blue, fontWeight = FontWeight.Bold)) {
                            append(" ($room)")
                        }
                    }
                }
                val left = (minutesOf(cur.end) - now.minutes).coerceAtLeast(0)
                withStyle(SpanStyle(color = p.muted)) {
                    append("  ·  осталось $left мин")
                }
            }
            now.next != null -> {
                val next = now.next
                val lesson = index.lessonAt(entity, filter, now.day, next)
                val left = (minutesOf(next.start) - now.minutes).coerceAtLeast(0)
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontFamily = SpaceGrotesk, color = p.ink)) {
                    append("ПЕРЕМЕНА")
                }
                if (lesson != null) {
                    withStyle(SpanStyle(color = p.ink2)) {
                        append("  ·  далее ${lesson.subject.short}")
                    }
                }
                withStyle(SpanStyle(color = p.muted)) {
                    append("  ·  ${next.n}-й урок через $left мин (${fmtTime(next.start)})")
                }
            }
            else -> {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontFamily = SpaceGrotesk, color = p.ink)) {
                    append("УРОКИ ОКОНЧЕНЫ")
                }
                withStyle(SpanStyle(color = p.muted)) {
                    append("  ·  Хорошего отдыха")
                }
            }
        }
    }

    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(p.surface)
            .border(1.dp, if (isActiveLesson) p.purple.copy(alpha = 0.45f) else p.line, shape),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(7.dp)
                    .alpha(if (isActiveLesson) pulse else 0.65f)
                    .clip(CircleShape)
                    .background(if (isActiveLesson) OkGreen else p.purple),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = text,
                fontFamily = Inter,
                fontSize = 11.5.sp,
                lineHeight = 12.5.sp,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                color = p.ink2,
                modifier = Modifier.weight(1f),
            )
        }
        if (isActiveLesson) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(p.line),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .background(p.accentBrush()),
                )
            }
        }
    }
}

/* ── Переключатель дней ПН..ПТ для дневного таймлайна ────────────── */

@Composable
fun DaySelectorBar(
    days: List<DayInfo>,
    pagerState: PagerState,
    todayIndex: Int,
    lessonCountForDay: (Int) -> Int,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = LocalRasp.current
    val continuousPos = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
        .coerceIn(0f, (days.size - 1).coerceAtLeast(0).toFloat())

    Row(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                if (days.isNotEmpty()) {
                    val gapPx = 6.dp.toPx()
                    val count = days.size
                    val itemW = (size.width - gapPx * (count - 1)) / count
                    val x = continuousPos * (itemW + gapPx)
                    // Непрерывная скользящая капсула под свайпаемым днём
                    drawRoundRect(
                        color = p.surface2,
                        topLeft = Offset(x, 0f),
                        size = Size(itemW, size.height),
                        cornerRadius = CornerRadius(12.dp.toPx()),
                    )
                    drawRoundRect(
                        brush = p.accentBrush(),
                        topLeft = Offset(x, 0f),
                        size = Size(itemW, size.height),
                        cornerRadius = CornerRadius(12.dp.toPx()),
                        style = Stroke(1.35.dp.toPx()),
                        alpha = 0.8f,
                    )
                    // Нижняя неоновая нить-индикатор свайпа
                    val barH = 2.5.dp.toPx()
                    val padH = 10.dp.toPx()
                    drawRoundRect(
                        brush = p.accentBrush(),
                        topLeft = Offset(x + padH, size.height - barH),
                        size = Size((itemW - padH * 2).coerceAtLeast(8f), barH),
                        cornerRadius = CornerRadius(barH),
                    )
                }
            },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        days.forEach { day ->
            val distance = (continuousPos - day.i).absoluteValue.coerceIn(0f, 1f)
            val selectionStrength = 1f - distance
            val isToday = day.i == todayIndex
            val count = lessonCountForDay(day.i)
            val shape = RoundedCornerShape(12.dp)

            Box(
                Modifier
                    .weight(1f)
                    .graphicsLayer {
                        val s = floatLerp(0.96f, 1.03f, selectionStrength)
                        scaleX = s
                        scaleY = s
                    }
                    .clip(shape)
                    .background(p.surface.copy(alpha = 1f - selectionStrength * 0.92f))
                    .border(
                        width = 1.dp,
                        color = if (isToday) p.line2.copy(alpha = 1f - selectionStrength * 0.7f)
                        else p.line.copy(alpha = 1f - selectionStrength * 0.85f),
                        shape = shape,
                    )
                    .clickable { onSelectDay(day.i) }
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = day.short.uppercase(),
                            fontFamily = SpaceGrotesk,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = lerp(p.ink2, p.ink, selectionStrength),
                        )
                        if (isToday) {
                            Box(
                                Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(p.pink),
                            )
                        }
                    }
                    Text(
                        text = if (count > 0) "$count ур." else "—",
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.sp,
                        color = lerp(p.muted, p.ink2, selectionStrength),
                    )
                }
            }
        }
    }
}

/* ── Необычный 3D-свайп между днями недели (Cube / Perspective Pager) ── */

@Composable
fun SwipeableDayPager(
    pagerState: PagerState,
    index: ScheduleIndex,
    entity: Entity,
    filter: Filter,
    now: NowInfo?,
    onOpen: (Entry) -> Unit,
) {
    val p = LocalRasp.current
    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        beyondViewportPageCount = 1,
        pageSpacing = 12.dp,
    ) { page ->
        val rawOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
        val absOffset = rawOffset.absoluteValue.coerceIn(0f, 1f)

        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    // Эффект трёхмерной призмы с параллаксом, наклоном и плавным масштабом
                    cameraDistance = 16f * density
                    rotationY = -rawOffset * 26f
                    rotationZ = -rawOffset * 1.8f
                    val scale = floatLerp(1f, 0.89f, absOffset)
                    scaleX = scale
                    scaleY = scale
                    alpha = floatLerp(1f, 0.38f, absOffset)
                    translationX = rawOffset * size.width * 0.08f
                    transformOrigin = TransformOrigin(
                        pivotFractionX = if (rawOffset < 0f) 0f else 1f,
                        pivotFractionY = 0.5f,
                    )
                }
                .drawBehind {
                    // Тонкий неоновый световой след на грани страницы во время перелистывания
                    if (absOffset > 0.01f) {
                        val edgeAlpha = (absOffset * (1f - absOffset) * 3.2f).coerceIn(0f, 0.75f)
                        val edgeX = if (rawOffset > 0f) size.width - 2.dp.toPx() else 0f
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(Color.Transparent, p.blue, p.purple, p.pink, Color.Transparent)
                            ),
                            topLeft = Offset(edgeX, 0f),
                            size = Size(2.dp.toPx(), size.height),
                            alpha = edgeAlpha,
                        )
                    }
                },
        ) {
            DayTimeline(
                index = index,
                entity = entity,
                filter = filter,
                dayIndex = page,
                now = now,
                pageOffset = rawOffset,
                onOpen = onOpen,
            )
        }
    }
}

/* ── Дневной таймлайн (Day Timeline) — основной мобильный режим ──── */

@Composable
fun DayTimeline(
    index: ScheduleIndex,
    entity: Entity,
    filter: Filter,
    dayIndex: Int,
    now: NowInfo?,
    pageOffset: Float = 0f,
    onOpen: (Entry) -> Unit,
) {
    val periods = index.dayPeriods(entity, filter, dayIndex)

    if (periods.isEmpty()) {
        EmptyState(filterActive = filter.isActive, onReset = {})
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(periods, key = { it.n }) { period ->
            val entries = index.visibleAt(entity, filter, dayIndex, period.n)
            val isNow = now != null && now.day == dayIndex && now.current?.n == period.n
            // Каскадный параллакс: каждый следующий урок чуть запаздывает за пальцем при свайпе
            val cascadeFactor = (period.n - 1).coerceIn(0, 8)
            Box(
                Modifier.graphicsLayer {
                    if (pageOffset != 0f) {
                        translationX = -pageOffset * cascadeFactor * 7.dp.toPx()
                    }
                }
            ) {
                TimelinePeriodRow(
                    index = index,
                    entity = entity,
                    period = period,
                    entries = entries,
                    isNow = isNow,
                    onOpen = onOpen,
                )
            }
        }
    }
}

@Composable
private fun TimelinePeriodRow(
    index: ScheduleIndex,
    entity: Entity,
    period: Period,
    entries: List<Entry>,
    isNow: Boolean,
    onOpen: (Entry) -> Unit,
) {
    val p = LocalRasp.current

    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Левая колонка: номер урока и точное время звонка
        val pillShape = RoundedCornerShape(12.dp)
        Column(
            Modifier
                .width(66.dp)
                .fillMaxHeight()
                .clip(pillShape)
                .background(if (isNow) p.surface2 else p.surface)
                .border(
                    width = 1.dp,
                    color = if (isNow) p.purple.copy(alpha = 0.65f) else p.line,
                    shape = pillShape,
                )
                .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val numStyle = TextStyle(
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
            )
            Text(
                text = "${period.n}",
                style = if (isNow) numStyle.copy(brush = p.accentBrush()) else numStyle.copy(color = p.ink),
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = fmtTime(period.start),
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = if (isNow) p.ink else p.ink2,
            )
            Text(
                text = fmtTime(period.end),
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Normal,
                fontSize = 10.sp,
                color = p.muted,
            )
        }

        // Правая колонка: карточки уроков (или окно)
        if (entries.isEmpty()) {
            val emptyShape = RoundedCornerShape(14.dp)
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 68.dp)
                    .fillMaxHeight()
                    .clip(emptyShape)
                    .background(p.surface.copy(alpha = 0.45f))
                    .border(1.dp, p.line.copy(alpha = 0.6f), emptyShape)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = "Свободный урок (окно)",
                    fontFamily = Inter,
                    fontSize = 13.sp,
                    color = p.muted,
                )
            }
        } else {
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                entries.forEach { entry ->
                    TimelineLessonCard(
                        index = index,
                        entity = entity,
                        entry = entry,
                        isNow = isNow,
                        onClick = { onOpen(entry) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineLessonCard(
    index: ScheduleIndex,
    entity: Entity,
    entry: Entry,
    isNow: Boolean,
    onClick: () -> Unit,
) {
    val p = LocalRasp.current
    val accent = categoryColor(entry.subject.cat)
    val groups = if (entity.mode == Mode.CLASS) index.groupChips(entry, entity.id) else emptyList()
    val teachers = entry.teachers.joinToString(", ") { it.short }
    val rooms = entry.rooms.joinToString(", ") { it.short }
    val classes = index.classShort(entry.classes)
    val motifKind = pickMotif(entry.subject.name, entry.subject.short, entry.subject.cat)
    val artAlpha = if (p.isDark) 0.18f else 0.12f

    val shape = RoundedCornerShape(14.dp)
    val cardBg = if (isNow) lerp(p.surface, p.surface2, 0.55f) else p.surface

    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 74.dp)
            .clip(shape)
            .background(cardBg)
            .then(
                if (isNow) {
                    Modifier.neonOutline(cornerRadius = 14.dp, width = 1.4.dp, alpha = 0.9f, brush = p.accentBrush())
                } else {
                    Modifier.border(1.dp, p.line, shape)
                }
            )
            .clickable(onClick = onClick)
            .drawBehind {
                val w = size.width
                val h = size.height
                // Сдержанный водяной знак предмета справа
                drawSubjectArt(
                    kind = motifKind,
                    seedId = entry.subject.id,
                    accent = accent,
                    global = artAlpha,
                    w = w * 0.42f,
                    h = h * 0.82f,
                    left = w * 0.56f,
                    top = h * 0.09f,
                )
                // Тонкая строгая вертикальная полоска категории слева (3 dp)
                if (isNow) {
                    drawRect(brush = p.accentBrush(), topLeft = Offset.Zero, size = Size(3.5.dp.toPx(), h))
                } else {
                    drawRect(color = accent.copy(alpha = 0.85f), topLeft = Offset.Zero, size = Size(3.dp.toPx(), h))
                }
            }
            .padding(start = 15.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
    ) {
        Column(
            Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val mainTitle = when (entity.mode) {
                    Mode.TEACHER -> classes.ifBlank { entry.subject.short }
                    else -> entry.subject.short
                }
                Text(
                    text = mainTitle,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    lineHeight = 19.sp,
                    color = p.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (rooms.isNotBlank()) {
                    RoomBadge(rooms, accent, compact = false)
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val subtitle = when (entity.mode) {
                    Mode.CLASS -> teachers
                    Mode.TEACHER -> entry.subject.short
                    Mode.ROOM -> listOf(classes, teachers).filter { it.isNotBlank() }.joinToString("  ·  ")
                }
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = p.muted2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                KindBadge(entry.kind)
                groups.forEach { g ->
                    GroupBadge(g)
                }
            }
        }
    }
}

/* ── Недельная шахматка (WeekBoard): дни слева, уроки сверху ─────── */

@Composable
fun LessonCard(
    index: ScheduleIndex,
    entity: Entity,
    entry: Entry,
    compact: Boolean,
    isNow: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val p = LocalRasp.current
    val accent = categoryColor(entry.subject.cat)
    val isExtra = entry.kind != "lesson"
    val groups = if (entity.mode == Mode.CLASS) index.groupChips(entry, entity.id) else emptyList()
    val teachers = entry.teachers.joinToString(", ") { it.short }
    val rooms = entry.rooms.joinToString(", ") { it.short }
    val classes = index.classShort(entry.classes)
    val kind = pickMotif(entry.subject.name, entry.subject.short, entry.subject.cat)
    val artAlpha = if (p.isDark) 0.22f else 0.14f

    val bgColor = when {
        isNow -> lerp(p.surface2, p.purple, 0.12f)
        isExtra -> p.surface.copy(alpha = 0.88f)
        else -> p.surface
    }
    val borderColor = when {
        isNow -> p.purple.copy(alpha = 0.75f)
        else -> p.line
    }
    val barAlpha = if (isExtra) 0.7f else 0.9f

    val titleSize = if (compact) 12.sp else 14.sp
    val bodySize = if (compact) 10.sp else 12.sp
    val padH = if (compact) 8.dp else 11.dp
    val padV = if (compact) 6.dp else 9.dp
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgColor)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .drawBehind {
                val w = size.width
                val h = size.height
                drawSubjectArt(
                    kind = kind,
                    seedId = entry.subject.id,
                    accent = accent,
                    global = artAlpha,
                    w = w * 0.72f,
                    h = h * 0.72f,
                    left = w * 0.26f,
                    top = 4.dp.toPx(),
                )
                if (isNow) {
                    drawRect(p.accentBrush(), size = Size(w, 2.5.dp.toPx()))
                } else {
                    drawRect(accent.copy(alpha = barAlpha), size = Size(w, 2.5.dp.toPx()))
                }
            }
            .padding(horizontal = padH, vertical = padV),
    ) {
        when (entity.mode) {
            Mode.CLASS -> {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            entry.subject.short,
                            fontFamily = Inter,
                            fontWeight = FontWeight.Bold,
                            fontSize = titleSize,
                            lineHeight = titleSize * 1.18f,
                            color = p.ink,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (groups.isNotEmpty()) {
                            Spacer(Modifier.width(4.dp))
                            GroupBadge(groups.first())
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    if (compact) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (rooms.isNotBlank()) RoomBadge(rooms, accent, true)
                            if (teachers.isNotBlank()) {
                                Text(teachers, fontFamily = Inter, fontSize = bodySize, color = p.muted2, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    } else {
                        if (teachers.isNotBlank()) {
                            Text(
                                teachers,
                                fontFamily = Inter,
                                fontWeight = FontWeight.Medium,
                                fontSize = bodySize,
                                lineHeight = bodySize * 1.2f,
                                color = p.muted2,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (rooms.isNotBlank()) {
                            Spacer(Modifier.height(3.dp))
                            RoomBadge(rooms, accent, false)
                        }
                    }
                }
            }
            Mode.TEACHER -> {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            classes,
                            fontFamily = SpaceGrotesk,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 13.sp else 17.sp,
                            lineHeight = if (compact) 15.sp else 19.sp,
                            color = p.ink,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (groups.isNotEmpty()) {
                            Spacer(Modifier.width(4.dp))
                            GroupBadge(groups.first())
                        }
                    }
                    if (rooms.isNotBlank()) RoomBadge(rooms, accent, compact)
                    Spacer(Modifier.weight(1f))
                    Text(
                        entry.subject.short,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = if (compact) 10.sp else 12.sp,
                        color = p.ink2,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Mode.ROOM -> {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            entry.subject.short,
                            fontFamily = Inter,
                            fontWeight = FontWeight.Bold,
                            fontSize = titleSize,
                            lineHeight = titleSize * 1.18f,
                            color = p.ink,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    if (teachers.isNotBlank()) {
                        Text(teachers, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = bodySize, color = p.muted2, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (classes.isNotBlank()) {
                        Text(classes, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = if (compact) 10.sp else 11.5.sp, color = p.ink2, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
fun WeekBoard(
    index: ScheduleIndex,
    entity: Entity,
    filter: Filter,
    now: NowInfo?,
    periods: List<Period>,
    onOpen: (Entry) -> Unit,
) {
    val p = LocalRasp.current
    val hs = rememberScrollState()
    val vs = rememberScrollState()

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val tablet = maxWidth >= 600.dp
        val dayW = if (tablet) 92.dp else 88.dp
        val cellW = if (tablet) 126.dp else 148.dp
        val headerH = if (tablet) 52.dp else 54.dp
        val minRow = if (tablet) 64.dp else 110.dp
        val rowH = maxOf(minRow.value, (maxHeight.value - headerH.value - 8f) / index.days.size).dp
        val frameShape = RoundedCornerShape(14.dp)

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(vs)
                .hudCorners(p.accentBrush())
                .clip(frameShape)
                .border(1.dp, p.line2, frameShape),
        ) {
            Row(Modifier.fillMaxWidth().height(headerH)) {
                Box(
                    Modifier
                        .width(dayW)
                        .fillMaxHeight()
                        .background(p.surface2)
                        .drawBehind {
                            drawRect(p.line2, topLeft = Offset(size.width - 1.dp.toPx(), 0f), size = Size(1.dp.toPx(), size.height))
                            drawRect(p.line2, topLeft = Offset(0f, size.height - 1.dp.toPx()), size = Size(size.width, 1.dp.toPx()))
                        }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        "ДЕНЬ / УРОК",
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.12.sp,
                        color = p.muted,
                    )
                }
                Row(Modifier.weight(1f).fillMaxHeight().horizontalScroll(hs)) {
                    periods.forEach { period ->
                        PeriodHeader(period, now?.current?.n == period.n, cellW)
                    }
                }
            }
            index.days.forEach { day ->
                Row(Modifier.fillMaxWidth().height(rowH)) {
                    DayCell(
                        day = day,
                        isToday = now?.day == day.i,
                        count = periods.count { index.visibleAt(entity, filter, day.i, it.n).isNotEmpty() },
                        width = dayW,
                    )
                    Row(Modifier.weight(1f).fillMaxHeight().horizontalScroll(hs)) {
                        periods.forEach { period ->
                            val entries = index.visibleAt(entity, filter, day.i, period.n)
                            val isNow = now != null && now.day == day.i && now.current?.n == period.n
                            Column(
                                Modifier
                                    .width(cellW)
                                    .fillMaxHeight()
                                    .drawBehind {
                                        drawRect(p.cellLine, topLeft = Offset(size.width - 1.dp.toPx(), 0f), size = Size(1.dp.toPx(), size.height))
                                        drawRect(p.line, topLeft = Offset(0f, size.height - 1.dp.toPx()), size = Size(size.width, 1.dp.toPx()))
                                    }
                                    .background(
                                        when {
                                            isNow -> lerp(p.bg, p.purple, 0.1f)
                                            entries.isEmpty() -> lerp(p.bg, Color.Black, if (p.isDark) 0.14f else 0.03f)
                                            period.n % 2 == 0 -> lerp(p.bg, Color.White, if (p.isDark) 0.012f else 0.02f)
                                            else -> p.bg
                                        },
                                    )
                                    .padding(4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (entries.isEmpty()) {
                                    Box(
                                        Modifier
                                            .fillMaxSize()
                                            .drawBehind {
                                                drawRect(
                                                    Color.White.copy(alpha = if (p.isDark) 0.04f else 0.1f),
                                                    topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                                                    size = Size(size.width - 8.dp.toPx(), size.height - 8.dp.toPx()),
                                                    style = Stroke(1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f))),
                                                )
                                            },
                                    )
                                } else {
                                    entries.forEach { entry ->
                                        LessonCard(
                                            index = index,
                                            entity = entity,
                                            entry = entry,
                                            compact = tablet || entries.size > 1,
                                            isNow = isNow && entries.size == 1,
                                            modifier = Modifier.weight(1f),
                                            onClick = { onOpen(entry) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodHeader(period: Period, isNow: Boolean, width: Dp) {
    val p = LocalRasp.current
    Column(
        Modifier
            .width(width)
            .fillMaxHeight()
            .background(if (isNow) p.surface2 else p.surface)
            .drawBehind {
                drawRect(p.cellLine, topLeft = Offset(size.width - 1.dp.toPx(), 0f), size = Size(1.dp.toPx(), size.height))
                drawRect(p.line2, topLeft = Offset(0f, size.height - 1.dp.toPx()), size = Size(size.width, 1.dp.toPx()))
                if (isNow) drawRect(p.accentBrush(), topLeft = Offset(0f, size.height - 2.dp.toPx()), size = Size(size.width, 2.dp.toPx()))
            }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Bottom,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            val numStyle = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(
                "${period.n}",
                style = if (isNow) numStyle.copy(brush = p.accentBrush()) else numStyle.copy(color = p.ink),
            )
            Spacer(Modifier.weight(1f))
            Text(
                rangeOf(period),
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = p.muted2,
                maxLines = 1,
            )
            if (isNow) {
                Spacer(Modifier.width(4.dp))
                Text(
                    "LIVE",
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.5.sp,
                    color = Color.White,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(p.accentBrush())
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun DayCell(day: DayInfo, isToday: Boolean, count: Int, width: Dp) {
    val p = LocalRasp.current
    val accent = if (isToday) p.pink else dayAccent(day.i)
    Column(
        Modifier
            .width(width)
            .fillMaxHeight()
            .background(if (isToday) p.surface2 else p.surface)
            .drawBehind {
                drawRect(accent.copy(alpha = 0.85f), size = Size(3.dp.toPx(), size.height))
                drawRect(p.line2, topLeft = Offset(size.width - 1.dp.toPx(), 0f), size = Size(1.dp.toPx(), size.height))
                drawRect(p.line, topLeft = Offset(0f, size.height - 1.dp.toPx()), size = Size(size.width, 1.dp.toPx()))
            }
            .padding(start = 11.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        val dayStyle = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(
            day.short.uppercase(),
            style = if (isToday) dayStyle.copy(brush = p.accentBrush()) else dayStyle.copy(color = p.ink),
        )
        if (isToday) {
            Text(
                "СЕГОДНЯ",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                letterSpacing = 0.08.em,
                color = p.pink,
                maxLines = 1,
                modifier = Modifier.padding(top = 1.dp),
            )
        }
        Text(
            day.full.uppercase(),
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.SemiBold,
            fontSize = 8.5.sp,
            lineHeight = 11.sp,
            letterSpacing = 0.05.sp,
            color = p.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "$count ${plural(count, "урок", "урока", "уроков")}",
            fontFamily = SpaceGrotesk,
            fontSize = 10.sp,
            color = p.ink2,
            maxLines = 1,
        )
    }
}

@Composable
fun EmptyState(filterActive: Boolean, onReset: () -> Unit) {
    val p = LocalRasp.current
    Column(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Занятий нет", fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = p.ink)
        Spacer(Modifier.height(6.dp))
        Text(
            "По выбранным условиям уроков в этот день не найдено.",
            fontFamily = Inter,
            fontSize = 13.sp,
            color = p.muted,
        )
        if (filterActive) {
            Spacer(Modifier.height(16.dp))
            Text(
                "СБРОСИТЬ ФИЛЬТРЫ",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                color = p.ink,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(p.surface2)
                    .border(1.dp, p.line, RoundedCornerShape(10.dp))
                    .clickable(onClick = onReset)
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            )
        }
    }
}
