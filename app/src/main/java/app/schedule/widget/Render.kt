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
    private val DN = mapOf(1 to "Вс", 2 to "Пн", 3 to "Вт", 4 to "Ср", 5 to "Чт", 6 to "Пт", 7 to "Сб")

    fun fmt(m: Int) = "%02d:%02d".format((m / 60) % 24, m % 60)

    private fun dur(x: Float): String {
        val v = Math.max(0, Math.ceil(x.toDouble()).toInt())
        val h = v / 60
        val k = v % 60
        return if (h > 0) (if (k > 0) "$h ч. $k мин" else "$h ч.") else "$k мин"
    }

    private fun nextLesson(data: Map<Int, List<Item>>, dow: Int): String {
        for (i in 1..7) {
            val d = (dow - 1 + i) % 7 + 1
            val f = data[d].orEmpty().filter { it.t == "l" }.minByOrNull { it.s } ?: continue
            val w = when (i) {
                1 -> "завтра"
                7 -> "через неделю"
                else -> DN[d]
            }
            return "$w в ${fmt(f.s)}"
        }
        return "—"
    }

    private fun tp(size: Float, bold: Boolean, col: Int, alpha: Int = 255): TextPaint {
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG)
        p.textSize = size
        p.color = col
        p.alpha = alpha
        if (bold) p.typeface = Typeface.DEFAULT_BOLD
        return p
    }

    fun draw(c: Context, wPx: Int, hPx: Int): Bitmap {
        val bmp = Bitmap.createBitmap(wPx, hPx, Bitmap.Config.ARGB_8888)
        val cv = Canvas(bmp)
        val sc = wPx / 400f
        cv.scale(sc, sc)
        val W = 400f
        val H = hPx / sc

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
        val data = Store.load(c)
        val items = data[dow].orEmpty().sortedBy { it.s }
        val les = items.filter { it.t == "l" }
        val cur = items.firstOrNull { it.s <= now && now < it.e }
        val nl = les.firstOrNull { it.s > now }

        val top: String
        val sub: String
        val v: String
        when {
            les.isEmpty() -> { top = "Сегодня уроков нет"; sub = "Следующий урок:"; v = nextLesson(data, dow) }
            cur != null && cur.t == "l" -> { top = "Идёт урок ${les.indexOf(cur) + 1}"; sub = "До конца:"; v = dur(cur.e - now) }
            nl != null -> {
                val before = now < les[0].s
                top = if (before) "До начала уроков" else "Перемена"
                sub = if (before) "Первый урок:" else "Следующий урок:"
                v = "через " + dur(nl.s - now)
            }
            else -> { top = "Уроки закончились"; sub = "Следующий урок:"; v = nextLesson(data, dow) }
        }
        val greet = when {
            hour < 5 -> "Доброй ночи"
            hour < 12 -> "Доброе утро"
            hour < 18 -> "Добрый день"
            else -> "Добрый вечер"
        }

        fun text(s: String, x: Float, y: Float, pt: TextPaint, maxW: Float) {
            cv.drawText(TextUtils.ellipsize(s, pt, maxW, TextUtils.TruncateAt.END).toString(), x, y, pt)
        }

        val lw = 162f
        text(top, 18f, 34f, tp(11f, false, fg, 160), lw)
        text(greet, 18f, 64f, tp(23f, true, fg), lw)
        text(sub, 18f, H - 48f, tp(11f, false, fg, 160), lw)
        text(v, 18f, H - 26f, tp(17f, true, accent), lw)

        val x0 = 190f
        val rw = W - x0 - 16f
        val avail = H - 28f
        if (les.isEmpty()) {
            text("Добавь уроки в приложении", x0, 40f, tp(13f, false, fg, 170), rw)
        } else {
            val name = tp(14f, true, fg)
            val time = tp(11f, false, fg, 170)
            time.textAlign = Paint.Align.RIGHT
            val hwp = tp(11f, false, fg, 170)
            fun hgt(i: Item) = if (i.hw.isNotBlank()) 36f else 24f
            fun endIdx(s: Int): Int {
                var h = 0f
                var i = s
                while (i < les.size && h + hgt(les[i]) <= avail) { h += hgt(les[i]); i++ }
                return i
            }
            val focus: Item? = if (cur != null && cur.t == "l") cur else nl
            val fi = if (focus != null) les.indexOf(focus) else 0
            var start = 0
            while (start < fi && endIdx(start) <= fi) start++
            var y = 16f
            for (i in start until endIdx(start)) {
                val it = les[i]
                val isCur = it === cur
                if (isCur) {
                    val bp = Paint(Paint.ANTI_ALIAS_FLAG)
                    bp.color = accent
                    cv.drawRoundRect(RectF(x0 - 6f, y, W - 10f, y + 22f), 9f, 9f, bp)
                }
                name.color = if (isCur) Color.WHITE else fg
                time.color = if (isCur) Color.WHITE else fg
                time.alpha = if (isCur) 220 else 170
                text("${i + 1}. ${it.n.ifBlank { "Урок" }}", x0, y + 16f, name, rw - 50f)
                cv.drawText(fmt(it.s), W - 14f, y + 15.5f, time)
                if (it.hw.isNotBlank()) text("ДЗ: ${it.hw}", x0 + 8f, y + 33f, hwp, rw - 8f)
                y += hgt(it)
            }
        }
        return bmp
    }
}
