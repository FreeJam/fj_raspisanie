package com.freejam.raspisanie.ui.art

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/* Перенос рисунков предметов из js/app.js (viewBox 120×80). */

private val Double.f: Float get() = toFloat()

/** FNV-1a, как hashStr в app.js. */
fun hashStr(s: String): Int {
    var h = -2128831035
    for (ch in s) {
        h = h xor ch.code
        h *= 16777619
    }
    return h
}

/** mulberry32, как seeded() в app.js. */
class Seeded(seed: Int) {
    private var a = seed

    fun next(): Double {
        a += 0x6D2B79F5
        var t = (a xor (a ushr 15)) * (1 or a)
        t = (t + ((t xor (t ushr 7)) * (61 or t))) xor t
        return ((t xor (t ushr 14)).toLong() and 0xFFFFFFFFL).toDouble() / 4294967296.0
    }
}

fun pickMotif(name: String, short: String, cat: String): String {
    val n = (name + " " + short).lowercase()
    fun has(vararg keys: String) = keys.any { n.contains(it) }
    return when {
        has("алгебр", "математич") -> "algebra"
        has("геометр", "черч") -> "geometry"
        has("вероятн", "статист") -> "stats"
        has("беспилот", "бла") -> "drone"
        has("безопасн") && has("информ") -> "cyber"
        has("искусствен", " ии") -> "neural"
        has("информат", "python", "программир", "компьютер") -> "code"
        has("хими", "рхз") -> "chem"
        has("генетик", "биолог", "биохим") -> "dna"
        has("анатом", "медиц", "сестрин", "шаг в мед", "помощ", "здоров") -> "med"
        has("механ") -> "mech"
        has("физик", "рфз") -> "physics"
        has("географ", "эколог", "туризм", "горизонт") -> "globe"
        has("истор", "мой край") -> "history"
        has("шахмат") -> "chess"
        has("физкульт", "физическая культура", "самбо", "гто") -> "sport"
        has("обзр", "нвп", "военн", "защит") -> "shield"
        has("финанс", "предприним", "экономик", "карьер") -> "econ"
        has("обществ", "право", "познан", "педагог", "психол", "сем") -> "society"
        has("театр") -> "theater"
        has("англ", "кит", "иностр", "востоковед") -> "lang"
        has("литерат", "русский", "рус.яз", "риторик", "журнал") -> "lit"
        else -> when (cat) {
            "sci" -> "physics"
            "hum" -> "lit"
            "lang" -> "lang"
            "it" -> "code"
            "math" -> "algebra"
            "sport" -> "sport"
            else -> "compass"
        }
    }
}

/** Рисует рисунок предмета в прямоугольнике DrawScope с сохранением пропорций viewBox. */
fun DrawScope.drawSubjectArt(kind: String, seedId: String, accent: Color, global: Float, w: Float, h: Float, left: Float, top: Float) {
    val s = min(w / 120f, h / 80f)
    val ox = left + (w - 120f * s) / 2f
    val oy = top + (h - 80f * s) / 2f
    withTransform({
        translate(ox, oy)
        scale(s, s, Offset.Zero)
    }) {
        val a = ArtScope(this, accent, global)
        a.motif(kind, Seeded(hashStr(seedId)))
    }
}

class ArtScope(private val d: DrawScope, private val accent: Color, private val global: Float) {

    private fun c(op: Double): Color = accent.copy(alpha = (op * global).toFloat().coerceIn(0f, 1f))

    private fun dashOf(dash: DoubleArray?): PathEffect? =
        dash?.let { PathEffect.dashPathEffect(floatArrayOf(it[0].f, it[1].f)) }

    fun line(x1: Double, y1: Double, x2: Double, y2: Double, w: Double, op: Double = 1.0, dash: DoubleArray? = null) {
        d.drawLine(
            c(op), Offset(x1.f, y1.f), Offset(x2.f, y2.f),
            strokeWidth = w.f, pathEffect = dashOf(dash),
        )
    }

    fun circle(cx: Double, cy: Double, r: Double, fill: Boolean = false, w: Double = 1.0, op: Double = 1.0, dash: DoubleArray? = null) {
        if (fill) {
            d.drawCircle(c(op), r.f, Offset(cx.f, cy.f))
        } else {
            d.drawCircle(c(op), r.f, Offset(cx.f, cy.f), style = Stroke(w.f, pathEffect = dashOf(dash)))
        }
    }

    fun ellipse(cx: Double, cy: Double, rx: Double, ry: Double, w: Double, op: Double = 1.0, dash: DoubleArray? = null) {
        d.drawOval(
            c(op), Offset((cx - rx).f, (cy - ry).f), Size((2 * rx).f, (2 * ry).f),
            style = Stroke(w.f, pathEffect = dashOf(dash)),
        )
    }

    fun rect(x: Double, y: Double, w: Double, h: Double, rx: Double, sw: Double, op: Double = 1.0) {
        d.drawRoundRect(
            c(op), Offset(x.f, y.f), Size(w.f, h.f), CornerRadius(rx.f),
            style = Stroke(sw.f),
        )
    }

    fun path(p: Path, w: Double, op: Double = 1.0, dash: DoubleArray? = null) {
        d.drawPath(p, c(op), style = Stroke(w.f, pathEffect = dashOf(dash)))
    }

    fun poly(points: List<Pair<Double, Double>>, w: Double, op: Double = 1.0, closed: Boolean = true, dash: DoubleArray? = null) {
        val p = Path()
        points.forEachIndexed { i, (x, y) ->
            if (i == 0) p.moveTo(x.f, y.f) else p.lineTo(x.f, y.f)
        }
        if (closed) p.close()
        path(p, w, op, dash)
    }

    fun group(tx: Double, ty: Double, rot: Double = 0.0, block: ArtScope.() -> Unit) {
        d.withTransform({
            translate(tx.f, ty.f)
            rotate(rot.f, Offset.Zero)
        }) {
            ArtScope(this, accent, global).block()
        }
    }

    fun motif(kind: String, r: Seeded) {
        when (kind) {
            "algebra" -> algebra(r)
            "geometry" -> geometry(r)
            "stats" -> stats(r)
            "code" -> code(r)
            "neural" -> neural(r)
            "cyber" -> cyber(r)
            "drone" -> drone(r)
            "physics" -> physics(r)
            "mech" -> mech(r)
            "chem" -> chem(r)
            "dna" -> dna(r)
            "med" -> med()
            "globe" -> globe(r)
            "history" -> history()
            "lit" -> lit(r)
            "lang" -> lang(r)
            "society" -> society()
            "econ" -> econ()
            "sport" -> sport()
            "chess" -> chess()
            "shield" -> shield()
            "theater" -> theater()
            else -> compass(r)
        }
    }

    private fun algebra(r: Seeded) {
        val shift = (r.next() - 0.5) * 14
        line(12.0, 62.0, 112.0, 62.0, 0.6, 0.35)
        line(34.0, 8.0, 34.0, 74.0, 0.6, 0.35)
        val p1 = Path()
        val p2 = Path()
        var x = 10.0
        var first = true
        while (x <= 114) {
            val t = (x - 58 + shift) / 28
            val y1 = 54 - 28 * exp(-t * t * 0.9) * cos(t * 1.4)
            val y2 = 42 + 18 * sin(t * 1.6 + r.next() * 0.4)
            if (first) {
                p1.moveTo(x.f, y1.f); p2.moveTo(x.f, y2.f); first = false
            } else {
                p1.lineTo(x.f, y1.f); p2.lineTo(x.f, y2.f)
            }
            x += 4
        }
        path(p1, 1.15, 0.75)
        path(p2, 0.75, 0.45, doubleArrayOf(2.5, 2.0))
        circle(58 - shift, 26.0, 2.4, fill = true)
        circle(34.0, 62.0, 1.6, fill = true, op = 0.6)
    }

    private fun geometry(r: Seeded) {
        val rot = (r.next() - 0.5) * 12
        group(68.0, 40.0, rot) {
            circle(0.0, 2.0, 28.0, w = 0.65, op = 0.4, dash = doubleArrayOf(3.0, 2.5))
            poly(listOf(0.0 to -26.0, -30.0 to 18.0, 28.0 to 22.0), 1.1, 0.78)
            poly(listOf(0.0 to -26.0, 28.0 to 22.0, 38.0 to -4.0), 0.85, 0.55)
            line(-30.0, 18.0, 38.0, -4.0, 0.65, 0.45, doubleArrayOf(2.5, 2.5))
            line(0.0, -26.0, 4.0, 10.0, 0.7, 0.45)
            circle(0.0, -26.0, 2.0, fill = true)
            circle(-30.0, 18.0, 1.8, fill = true)
            circle(28.0, 22.0, 1.8, fill = true)
            circle(38.0, -4.0, 1.6, fill = true)
        }
    }

    private fun stats(r: Seeded) {
        val bars = doubleArrayOf(14.0, 24.0, 38.0, 50.0, 42.0, 28.0, 16.0, 9.0)
        bars.forEachIndexed { i, h ->
            val x = 18 + i * 11.0
            val bh = h * (0.85 + r.next() * 0.25)
            rect(x, 68 - bh, 7.0, bh, 0.0, 0.65, 0.38)
        }
        val p = Path()
        var x = 10.0
        var first = true
        while (x <= 112) {
            val z = (x - 56) / 20
            val y = 68 - 48 * exp(-0.5 * z * z)
            if (first) { p.moveTo(x.f, y.f); first = false } else p.lineTo(x.f, y.f)
            x += 3
        }
        path(p, 1.2, 0.82)
        line(56.0, 18.0, 56.0, 68.0, 0.7, 0.5, doubleArrayOf(2.0, 2.0))
        circle(56.0, 20.0, 2.2, fill = true)
    }

    private fun code(r: Seeded) {
        val nodes = listOf(
            26.0 to 22.0, 26.0 to 46.0, 26.0 to 66.0,
            58.0 to 16.0, 58.0 to 38.0, 58.0 to 60.0,
            92.0 to 26.0, 92.0 to 52.0, 110.0 to 38.0,
        )
        val edges = listOf(0 to 3, 0 to 4, 1 to 3, 1 to 4, 1 to 5, 2 to 4, 2 to 5, 3 to 6, 4 to 6, 4 to 7, 5 to 7, 6 to 8, 7 to 8)
        for ((a, b) in edges) {
            val (x1, y1) = nodes[a]
            val (x2, y2) = nodes[b]
            val mx = (x1 + x2) / 2
            val p = Path()
            p.moveTo(x1.f, y1.f)
            p.cubicTo(mx.f, y1.f, mx.f, y2.f, x2.f, y2.f)
            path(p, 0.75, 0.32 + r.next() * 0.35)
        }
        for ((x, y) in nodes) {
            circle(x, y, 2.6, w = 1.1)
            circle(x, y, 1.1, fill = true)
        }
    }

    private fun neural(r: Seeded) {
        val layers = listOf(22.0 to listOf(20.0, 40.0, 60.0), 54.0 to listOf(14.0, 31.0, 49.0, 66.0), 86.0 to listOf(22.0, 40.0, 58.0), 110.0 to listOf(40.0))
        for (l in 0 until layers.size - 1) {
            val (x1, ys1) = layers[l]
            val (x2, ys2) = layers[l + 1]
            for (y1 in ys1) for (y2 in ys2) {
                line(x1, y1, x2, y2, 0.65, 0.22 + r.next() * 0.38)
            }
        }
        for ((x, ys) in layers) for (y in ys) circle(x, y, 2.4, fill = true, op = 0.85)
    }

    private fun cyber(r: Seeded) {
        val a = r.next() * 360
        group(68.0, 40.0) {
            circle(0.0, 0.0, 30.0, w = 0.6, op = 0.38, dash = doubleArrayOf(3.0, 3.0))
            circle(0.0, 0.0, 21.0, w = 0.6, op = 0.32)
            val shield = Path().apply {
                moveTo(0f, -22f); lineTo(18f, -14f); lineTo(18f, 2f)
                cubicTo(18f, 14f, 9f, 22f, 0f, 26f)
                cubicTo(-9f, 22f, -18f, 14f, -18f, 2f)
                lineTo(-18f, -14f); close()
            }
            path(shield, 1.1, 0.78)
            rect(-6.0, -4.0, 12.0, 10.0, 0.0, 0.9, 0.75)
            val lock = Path().apply {
                moveTo(-3.5f, -4f); lineTo(-3.5f, -7.5f)
                arcTo(Rect(-3.5f, -11f, 3.5f, -4f), 180f, 180f, false)
                lineTo(3.5f, -4f)
            }
            path(lock, 0.9, 0.75)
            group(0.0, 0.0, a) { line(0.0, 0.0, 26.0, -14.0, 0.7, 0.45) }
        }
    }

    private fun drone(r: Seeded) {
        val rot = (r.next() - 0.5) * 16
        group(68.0, 40.0, rot) {
            circle(0.0, 0.0, 30.0, w = 0.55, op = 0.35, dash = doubleArrayOf(2.0, 3.0))
            line(-18.0, -16.0, 18.0, 16.0, 1.0, 0.7)
            line(-18.0, 16.0, 18.0, -16.0, 1.0, 0.7)
            poly(listOf(0.0 to -7.0, 6.0 to 0.0, 0.0 to 7.0, -6.0 to 0.0), 1.0, 0.8)
            for ((x, y) in listOf(-18.0 to -16.0, 18.0 to -16.0, -18.0 to 16.0, 18.0 to 16.0)) {
                circle(x, y, 8.0, w = 0.85, op = 0.72)
            }
            for ((x, y) in listOf(-18.0 to -16.0, 18.0 to -16.0, -18.0 to 16.0, 18.0 to 16.0)) {
                circle(x, y, 1.6, fill = true)
            }
        }
    }

    private fun physics(r: Seeded) {
        val cx = 66.0
        val cy = 40.0
        circle(cx, cy, 3.4, fill = true)
        for (i in 0 until 3) {
            val rot = i * 60 + (r.next() - 0.5) * 18
            val a = r.next() * PI * 2
            val rx = 30.0
            val ry = 10.5
            group(cx, cy, rot) {
                ellipse(0.0, 0.0, rx, ry, 0.85, 0.62)
                circle(rx * cos(a), ry * sin(a), 2.0, fill = true)
            }
        }
    }

    private fun mech(r: Seeded) {
        group(58.0, 40.0) {
            circle(0.0, 0.0, 18.0, w = 1.0, op = 0.75)
            circle(0.0, 0.0, 7.0, w = 0.9, op = 0.7)
            for (i in 0 until 8) {
                group(0.0, 0.0, i * 45.0) { line(18.0, 0.0, 23.0, 0.0, 2.2, 0.7) }
            }
        }
        group(92.0, 27.0) {
            circle(0.0, 0.0, 10.0, w = 0.85, op = 0.6)
            circle(0.0, 0.0, 3.5, fill = true, op = 0.6)
            for (i in 0 until 6) {
                group(0.0, 0.0, i * 60.0 + 15) { line(10.0, 0.0, 13.5, 0.0, 1.8, 0.6) }
            }
        }
    }

    private fun chem(r: Seeded) {
        val rad = 16.0
        val dx = rad * sqrt(3.0)
        fun hex(cx: Double, cy: Double, ring: Boolean) {
            val pts = (0 until 6).map { i ->
                val a = PI / 6 + i * PI / 3
                (cx + rad * cos(a)) to (cy + rad * sin(a))
            }
            poly(pts, 1.0, 0.75)
            if (ring) circle(cx, cy, rad * 0.52, w = 0.75, op = 0.55, dash = doubleArrayOf(3.0, 2.0))
        }
        hex(52.0, 42.0, true)
        hex(52.0 + dx, 42.0, false)
        line(38.0, 34.0, 24.0, 26.0, 0.9, 0.65)
        circle(23.0, 25.0, 2.4, fill = true)
        line(52.0 + dx + 14, 34.0, 52.0 + dx + 26, 26.0, 0.9, 0.65)
        circle(52.0 + dx + 27, 25.0, 2.4, fill = true)
        circle(52.0, 26.0, 1.9, fill = true)
    }

    private fun dna(r: Seeded) {
        val ph = r.next() * 1.5
        val d1 = Path()
        val d2 = Path()
        var x = 14.0
        var first = true
        val rungs = mutableListOf<Triple<Double, Double, Double>>()
        while (x <= 112) {
            val a = (x - 14) * 0.085 + ph
            val y1 = 40 + 18 * sin(a)
            val y2 = 40 - 18 * sin(a)
            if (first) { d1.moveTo(x.f, y1.f); d2.moveTo(x.f, y2.f); first = false } else {
                d1.lineTo(x.f, y1.f); d2.lineTo(x.f, y2.f)
            }
            if (x.toInt() % 12 == 2) rungs.add(Triple(x, y1, y2))
            x += 4
        }
        for ((rx, y1, y2) in rungs) {
            line(rx, y1, rx, y2, 0.7, 0.42)
            circle(rx, y1, 1.5, fill = true)
            circle(rx, y2, 1.5, fill = true)
        }
        path(d1, 1.15, 0.78)
        path(d2, 1.15, 0.58)
    }

    private fun med() {
        val p = Path().apply {
            moveTo(8f, 44f); lineTo(34f, 44f); lineTo(41f, 30f); lineTo(48f, 58f)
            lineTo(56f, 16f); lineTo(64f, 62f); lineTo(71f, 36f); lineTo(77f, 44f); lineTo(114f, 44f)
        }
        path(p, 1.2, 0.82)
        group(96.0, 22.0) {
            val cross = Path().apply {
                moveTo(-3f, -8f); lineTo(3f, -8f); lineTo(3f, -3f); lineTo(8f, -3f); lineTo(8f, 3f)
                lineTo(3f, 3f); lineTo(3f, 8f); lineTo(-3f, 8f); lineTo(-3f, 3f); lineTo(-8f, 3f)
                lineTo(-8f, -3f); lineTo(-3f, -3f); close()
            }
            path(cross, 0.9, 0.6)
        }
        circle(56.0, 16.0, 2.0, fill = true)
    }

    private fun globe(r: Seeded) {
        val tilt = -16 + (r.next() - 0.5) * 12
        group(68.0, 40.0, tilt) {
            circle(0.0, 0.0, 26.0, w = 1.05, op = 0.75)
            ellipse(0.0, 0.0, 13.0, 26.0, 0.75, 0.55)
            line(0.0, -26.0, 0.0, 26.0, 0.7, 0.5)
            line(-26.0, 0.0, 26.0, 0.0, 0.8, 0.6)
            ellipse(0.0, -12.0, 23.0, 4.5, 0.65, 0.45)
            ellipse(0.0, 12.0, 23.0, 4.5, 0.65, 0.45)
            ellipse(0.0, 0.0, 34.0, 9.0, 0.65, 0.42, doubleArrayOf(3.0, 2.0))
            circle(34.0, 0.0, 2.0, fill = true)
        }
    }

    private fun history() {
        group(68.0, 42.0) {
            poly(listOf(-32.0 to -10.0, 0.0 to -26.0, 32.0 to -10.0), 1.05, 0.78, closed = false)
            line(-35.0, -7.0, 35.0, -7.0, 0.85, 0.65)
            for (x in listOf(-24.0, -8.0, 8.0, 24.0)) line(x, -7.0, x, 18.0, 1.3, 0.65)
            line(-34.0, 18.0, 34.0, 18.0, 1.0, 0.7)
            line(-38.0, 22.0, 38.0, 22.0, 0.8, 0.5)
        }
    }

    private fun lit(r: Seeded) {
        for (i in 0 until 3) {
            val amp = 5.0 + i * 3
            val p = r.next() * 2 + i * 0.9
            val y0 = 24.0 + i * 10
            val wave = Path()
            wave.moveTo(8f, y0.f)
            var x = 12.0
            while (x <= 116) {
                wave.lineTo(x.f, (y0 + amp * sin(x * 0.075 + p)).f)
                x += 4
            }
            path(wave, 0.75, 0.32 + i * 0.14)
        }
        group(72.0, 48.0) {
            val book = Path().apply {
                moveTo(0f, -14f)
                cubicTo(-10f, -18f, -22f, -17f, -30f, -12f)
                lineTo(-30f, 12f)
                cubicTo(-22f, 7f, -10f, 6f, 0f, 11f)
                cubicTo(10f, 6f, 22f, 7f, 30f, 12f)
                lineTo(30f, -12f)
                cubicTo(22f, -17f, 10f, -18f, 0f, -14f)
                close()
            }
            path(book, 1.05, 0.78)
            line(0.0, -14.0, 0.0, 11.0, 0.9, 0.75)
        }
    }

    private fun lang(r: Seeded) {
        group(66.0, 38.0) {
            circle(-12.0, 0.0, 19.0, w = 0.95, op = 0.7)
            circle(12.0, 0.0, 19.0, w = 0.95, op = 0.65)
            ellipse(-12.0, 0.0, 9.0, 19.0, 0.6, 0.4)
            ellipse(12.0, 0.0, 9.0, 19.0, 0.6, 0.4)
            line(-31.0, 0.0, 31.0, 0.0, 0.65, 0.45)
            circle(0.0, -14.0, 2.0, fill = true)
            circle(0.0, 14.0, 2.0, fill = true)
        }
        val y0 = 64 + (r.next() - 0.5) * 4
        val p = Path().apply {
            moveTo(16f, y0.f)
            quadraticBezierTo(42f, (y0 - 10).f, 66f, y0.f)
            quadraticBezierTo(90f, (y0 + 10).f, 114f, y0.f)
        }
        path(p, 0.75, 0.45)
    }

    private fun society() {
        group(68.0, 40.0) {
            line(0.0, -24.0, 0.0, 24.0, 1.1, 0.75)
            line(-14.0, 24.0, 14.0, 24.0, 1.1, 0.75)
            line(-26.0, -14.0, 26.0, -14.0, 1.0, 0.78)
            circle(0.0, -24.0, 2.4, fill = true)
            poly(listOf(-26.0 to -14.0, -33.0 to 4.0, -19.0 to 4.0), 0.85, 0.68)
            poly(listOf(26.0 to -14.0, 19.0 to 4.0, 33.0 to 4.0), 0.85, 0.68)
            val left = Path().apply { moveTo(-34f, 4f); quadraticBezierTo(-26f, 14f, -18f, 4f) }
            val right = Path().apply { moveTo(18f, 4f); quadraticBezierTo(26f, 14f, 34f, 4f) }
            path(left, 1.0, 0.78)
            path(right, 1.0, 0.78)
        }
    }

    private fun econ() {
        line(16.0, 64.0, 112.0, 64.0, 0.65, 0.4)
        rect(24.0, 48.0, 8.0, 16.0, 0.0, 0.75, 0.45)
        rect(42.0, 38.0, 8.0, 26.0, 0.0, 0.75, 0.5)
        rect(60.0, 42.0, 8.0, 22.0, 0.0, 0.75, 0.5)
        rect(78.0, 28.0, 8.0, 36.0, 0.0, 0.75, 0.6)
        rect(96.0, 18.0, 8.0, 46.0, 0.0, 0.85, 0.7)
        val p = Path().apply {
            moveTo(20f, 52f); lineTo(44f, 34f); lineTo(62f, 39f); lineTo(82f, 22f); lineTo(104f, 12f)
        }
        path(p, 1.3, 0.88)
        val arrow = Path().apply { moveTo(96f, 11f); lineTo(105f, 11f); lineTo(105f, 20f) }
        path(arrow, 1.2, 0.88)
        circle(44.0, 34.0, 2.0, fill = true)
        circle(82.0, 22.0, 2.0, fill = true)
    }

    private fun sport() {
        group(66.0, 40.0, -12.0) {
            rectRounded(-36.0, -18.0, 72.0, 36.0, 18.0, 1.0, 0.75)
            rectRounded(-29.0, -12.0, 58.0, 24.0, 12.0, 0.75, 0.52)
            rectRounded(-22.0, -6.0, 44.0, 12.0, 6.0, 0.6, 0.38)
            line(0.0, -18.0, 0.0, 18.0, 0.65, 0.45, doubleArrayOf(2.0, 2.0))
            circle(24.0, -12.0, 2.2, fill = true)
            circle(-18.0, 12.0, 1.8, fill = true)
        }
    }

    private fun rectRounded(x: Double, y: Double, w: Double, h: Double, r: Double, sw: Double, op: Double) {
        d.drawRoundRect(c(op), Offset(x.f, y.f), Size(w.f, h.f), CornerRadius(r.f), style = Stroke(sw.f))
    }

    private fun chess() {
        group(66.0, 42.0) {
            for (i in -2..2) line(i * 12.0, -22.0, i * 16.0, 22.0, 0.65, 0.45)
            for (j in -2..2) {
                val y = j * 11.0
                val w = 26.0 + (j + 2) * 3
                line(-w, y, w, y, 0.65, 0.45)
            }
            val p = Path().apply { moveTo(-12f, 11f); lineTo(-12f, -11f); lineTo(12f, -11f) }
            path(p, 1.3, 0.88)
            circle(-12.0, 11.0, 2.4, fill = true)
            circle(-12.0, -11.0, 2.0, fill = true)
            circle(12.0, -11.0, 2.6, fill = true)
        }
    }

    private fun shield() {
        group(68.0, 40.0) {
            circle(0.0, 0.0, 27.0, w = 0.6, op = 0.38, dash = doubleArrayOf(3.0, 2.5))
            val s = Path().apply {
                moveTo(0f, -24f); lineTo(20f, -15f); lineTo(20f, 2f)
                cubicTo(20f, 15f, 10f, 23f, 0f, 28f)
                cubicTo(-10f, 23f, -20f, 15f, -20f, 2f)
                lineTo(-20f, -15f); close()
            }
            path(s, 1.15, 0.78)
            poly(
                listOf(0.0 to -15.0, 4.0 to -4.0, 15.0 to 0.0, 4.0 to 4.0, 0.0 to 15.0, -4.0 to 4.0, -15.0 to 0.0, -4.0 to -4.0),
                0.85, 0.68,
            )
            circle(0.0, 0.0, 2.2, fill = true)
        }
    }

    private fun theater() {
        group(66.0, 40.0) {
            val top = Path().apply { moveTo(-34f, -24f); quadraticBezierTo(0f, -12f, 34f, -24f) }
            val left = Path().apply { moveTo(-34f, -24f); quadraticBezierTo(-20f, 4f, -32f, 24f) }
            val right = Path().apply { moveTo(34f, -24f); quadraticBezierTo(20f, 4f, 32f, 24f) }
            path(top, 1.1, 0.75)
            path(left, 1.0, 0.68)
            path(right, 1.0, 0.68)
            poly(listOf(-18.0 to -22.0, -28.0 to 22.0, 2.0 to 22.0), 0.65, 0.38)
            poly(listOf(18.0 to -22.0, -2.0 to 22.0, 28.0 to 22.0), 0.65, 0.38)
            line(-36.0, 22.0, 36.0, 22.0, 0.95, 0.7)
        }
    }

    private fun compass(r: Seeded) {
        val rot = r.next() * 45
        group(68.0, 40.0, rot) {
            circle(0.0, 0.0, 25.0, w = 0.85, op = 0.62)
            circle(0.0, 0.0, 17.0, w = 0.6, op = 0.45, dash = doubleArrayOf(2.5, 2.5))
            poly(
                listOf(0.0 to -22.0, 5.0 to -5.0, 22.0 to 0.0, 5.0 to 5.0, 0.0 to 22.0, -5.0 to 5.0, -22.0 to 0.0, -5.0 to -5.0),
                0.95, 0.75,
            )
            circle(0.0, 0.0, 2.4, fill = true)
        }
    }
}
