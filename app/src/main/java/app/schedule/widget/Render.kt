package app.schedule.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import java.util.Calendar

object Render {
    fun fmt(m: Int) = "%02d:%02d".format((m / 60) % 24, m % 60)

    private fun dur(c: Context, x: Float): String {
        val v = Math.max(0, Math.ceil(x.toDouble()).toInt())
        val h = v / 60
        val k = v % 60
        val hh = L.t(c, "hr")
        val mm = L.t(c, "min")
        return if (h > 0) (if (k > 0) "$h $hh $k $mm" else "$h $hh") else "$k $mm"
    }

    private fun nextLesson(c: Context, data: Map<Int, List<Item>>, dow: Int): String {
        val dn = L.t(c, "days").split(",")
        for (i in 1..7) {
            val d = (dow - 1 + i) % 7 + 1
            val f = data[d].orEmpty().filter { it.t == "l" }.minByOrNull { it.s } ?: continue
            val w = when (i) {
                1 -> L.t(c, "tomorrow")
                7 -> L.t(c, "week")
                else -> dn[d - 1]
            }
            return w + L.t(c, "at") + fmt(f.s)
        }
        return "—"
    }

    private fun nextFirst(data: Map<Int, List<Item>>, dow: Int): Item? {
        for (i in 1..7) {
            val d = (dow - 1 + i) % 7 + 1
            val f = data[d].orEmpty().filter { it.t == "l" }.minByOrNull { it.s }
            if (f != null) return f
        }
        return null
    }

    private fun tp(size: Float, bold: Boolean, col: Int, alpha: Int = 255): TextPaint {
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG)
        p.textSize = size
        p.color = col
        p.alpha = alpha
        if (bold) p.typeface = Typeface.DEFAULT_BOLD
        return p
    }

    fun draw(c: Context, wPx: Int, hPx: Int, sch: Sched, wDp: Float): Bitmap {
        val bmp = Bitmap.createBitmap(wPx, hPx, Bitmap.Config.ARGB_8888)
        val cv = Canvas(bmp)
        // Логическая ширина: у больших виджетов как раньше (400), у маленьких — меньше, чтобы текст не сжимался
        val W = Math.min(wDp * 4f / 3f, 400f).coerceAtLeast(120f)
        val sc = wPx / W
        cv.scale(sc, sc)
        val H = hPx / sc
        val wide = W >= 330f

        val accent = Store.accent(c)
        val bg = Store.bg(c)
        val glass = Store.glass(c)
        val lum = (Color.red(bg) * 299 + Color.green(bg) * 587 + Color.blue(bg) * 114) / 1000
        val fg = if (glass || lum < 140) Color.WHITE else Color.parseColor("#111111")

        val rect = RectF(2f, 2f, W - 2f, H - 2f)
        val r = 28f
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        if (glass) {
            p.color = Color.argb(120, Color.red(bg), Color.green(bg), Color.blue(bg))
            cv.drawRoundRect(rect, r, r, p)
            p.shader = LinearGradient(0f, 0f, 0f, H, Color.argb(70, 255, 255, 255), Color.argb(18, 255, 255, 255), Shader.TileMode.CLAMP)
            cv.drawRoundRect(rect, r, r, p)
            p.shader = LinearGradient(0f, 0f, 0f, H, Color.argb(200, 255, 255, 255), Color.argb(40, 255, 255, 255), Shader.TileMode.CLAMP)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 1.6f
            cv.drawRoundRect(rect, r, r, p)
        } else {
            p.color = bg
            cv.drawRoundRect(rect, r, r, p)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 1.2f
            p.color = Color.argb(45, Color.red(fg), Color.green(fg), Color.blue(fg))
            cv.drawRoundRect(rect, r, r, p)
        }

        val cal = Calendar.getInstance()
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val now = hour * 60 + cal.get(Calendar.MINUTE) + cal.get(Calendar.SECOND) / 60f
        val data = sch.days
        val items = data[dow].orEmpty().sortedBy { it.s }
        val les = items.filter { it.t == "l" }
        val cur = items.firstOrNull { it.s <= now && now < it.e }
        val nl = les.firstOrNull { it.s > now }
        val fe = (if (cur != null && cur.t == "l") cur else nl)?.emoji() ?: ""

        val tasks = Classroom.fetch(c)
        val hwt = les.map { l ->
            if (l.hw.isNotBlank()) l.hw
            else {
                val t = Classroom.match(tasks, Classroom.keys(l.n)).firstOrNull()
                if (t != null) "${t.title} (${Classroom.date(t.due)})" else ""
            }
        }

        val top: String
        val sub: String
        val v: String
        when {
            les.isEmpty() -> { top = L.t(c, "none_today"); sub = L.t(c, "next"); v = nextLesson(c, data, dow) }
            cur != null && cur.t == "l" -> {
                top = L.t(c, "now").format(les.indexOf(cur) + 1)
                sub = L.t(c, "till_end")
                v = dur(c, cur.e - now)
            }
            nl != null -> {
                val before = now < les[0].s
                top = if (before) L.t(c, "before") else L.t(c, "recess")
                sub = if (before) L.t(c, "first") else L.t(c, "next")
                v = L.t(c, "in").format(dur(c, nl.s - now))
            }
            else -> { top = L.t(c, "over"); sub = L.t(c, "next"); v = nextLesson(c, data, dow) }
        }
        val greet = when {
            hour < 5 -> L.t(c, "g_night")
            hour < 12 -> L.t(c, "g_morning")
            hour < 18 -> L.t(c, "g_day")
            else -> L.t(c, "g_eve")
        }

        fun text(s: String, x: Float, y: Float, pt: TextPaint, maxW: Float) {
            if (maxW <= 0f) return
            cv.drawText(TextUtils.ellipsize(s, pt, maxW, TextUtils.TruncateAt.END).toString(), x, y, pt)
        }

        val lw = if (wide) 162f else W - 36f
        val topW = if (fe.isNotEmpty()) lw - 34f else lw
        if (H < 120f) {
            text(greet, 18f, 26f, tp(18f, true, fg), if (fe.isNotEmpty()) lw - 28f else lw)
            text(top, 18f, 44f, tp(10f, false, fg, 160), lw)
            text(sub + " " + v, 18f, H - 12f, tp(12f, true, accent), lw)
            if (fe.isNotEmpty()) cv.drawText(fe, 18f + lw - 22f, 26f, tp(20f, false, Color.WHITE))
        } else {
            text(top, 18f, 26f, tp(11f, false, fg, 160), topW)
            text(greet, 18f, 54f, tp(22f, true, fg), lw)
            text(sub, 18f, H - 48f, tp(11f, false, fg, 160), lw)
            text(v, 18f, H - 26f, tp(17f, true, accent), lw)
            if (fe.isNotEmpty()) cv.drawText(fe, 18f + lw - 28f, 29f, tp(24f, false, Color.WHITE))
        }

        val x0 = 190f
        val rw = W - x0 - 16f
        if (!wide) {
            // узкий виджет: только левый блок
        } else if (les.isEmpty()) {
            text(L.t(c, "add_in_app"), x0, 40f, tp(13f, false, fg, 170), rw)
        } else {
            // справа: все уроки дня; прошедшие бледные, текущий с плашкой.
            // Если не помещаются — сначала убираем самые ранние прошедшие.
            val name = tp(14f, true, fg)
            val time = tp(11f, false, fg, 170)
            time.textAlign = Paint.Align.RIGHT
            val hwp = tp(11f, false, fg, 170)
            val avail = H - 28f
            fun hh(i: Int): Float = if (hwt[i].isNotBlank()) 36f else 24f
            val fo: Item? = if (cur != null && cur.t == "l") cur else nl
            val fi = if (fo != null) les.indexOf(fo) else les.size - 1
            var start = 0
            while (start < fi) {
                var tot = 0f
                for (j in start until les.size) tot += hh(j)
                if (tot <= avail) break
                start++
            }
            val shown = mutableListOf<Int>()
            var hs = 0f
            var k = start
            while (k < les.size) {
                if (hs + hh(k) > avail) break
                shown.add(k)
                hs += hh(k)
                k++
            }
            var y = 16f
            for (i in shown) {
                val l = les[i]
                val isCur = l === cur
                val past = !isCur && l.e <= now
                if (isCur) {
                    val bp = Paint(Paint.ANTI_ALIAS_FLAG)
                    bp.color = accent
                    cv.drawRoundRect(RectF(x0 - 6f, y, W - 10f, y + 22f), 9f, 9f, bp)
                }
                name.color = if (isCur) Color.WHITE else fg
                name.alpha = if (past) 110 else 255
                time.color = if (isCur) Color.WHITE else fg
                time.alpha = if (isCur) 220 else if (past) 90 else 170
                val em = l.emoji()
                val nm = Classroom.disp(l.n).ifBlank { L.t(c, "lesson") }
                if (em.isNotEmpty()) {
                    val ep = tp(15f, false, Color.WHITE)
                    ep.alpha = if (past) 110 else 255
                    cv.drawText(em, x0, y + 17f, ep)
                    text(nm, x0 + 24f, y + 16f, name, rw - 74f)
                } else {
                    text("${i + 1}. $nm", x0, y + 16f, name, rw - 50f)
                }
                cv.drawText(fmt(l.s), W - 14f, y + 15.5f, time)
                if (hwt[i].isNotBlank()) text(L.t(c, "hw") + hwt[i], x0 + (if (em.isNotEmpty()) 24f else 8f), y + 33f, hwp, rw - (if (em.isNotEmpty()) 24f else 8f))
                y += hh(i)
            }
        }
        return bmp
    }
}
