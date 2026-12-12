package app.schedule.widget

import android.app.Activity
import android.app.TimePickerDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import java.util.Calendar

class MainActivity : Activity() {
    private lateinit var data: MutableMap<Int, MutableList<Item>>
    private var day = Calendar.MONDAY
    private var accent = 0
    private var bg = 0
    private var glass = true
    private val order = listOf(2, 3, 4, 5, 6, 7, 1)
    private val names = mapOf(2 to "Пн", 3 to "Вт", 4 to "Ср", 5 to "Чт", 6 to "Пт", 7 to "Сб", 1 to "Вс")
    private val palette = listOf("#FF3B30", "#FF9500", "#FFD60A", "#34C759", "#00C7BE", "#0A84FF", "#BF5AF2", "#FF2D92")
    private val bgs = listOf("#000000", "#101018", "#1C1C1E", "#0B1F17", "#1A0F2E", "#2B0A0A", "#FFFFFF", "#F2F2F7")

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        data = Store.load(this)
        day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        if (data.values.all { it.isEmpty() }) data[day] = mutableListOf(Item("l", 480, 520))
        accent = Store.accent(this)
        bg = Store.bg(this)
        glass = Store.glass(this)
        render()
    }

    override fun onPause() {
        super.onPause()
        persist()
    }

    private fun persist() {
        Store.save(this, data)
        Store.setStyle(this, accent, bg, glass)
        SchedWidget.updateAll(this)
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun tv(t: String, size: Float = 14f, bold: Boolean = false, a: Int = 255): TextView {
        val x = TextView(this)
        x.text = t
        x.textSize = size
        x.setTextColor(Color.argb(a, 255, 255, 255))
        if (bold) x.setTypeface(x.typeface, Typeface.BOLD)
        return x
    }

    private fun btn(t: String, fill: Int = 0x33FFFFFF, f: () -> Unit): Button {
        val b = Button(this)
        b.text = t
        b.isAllCaps = false
        b.setTextColor(Color.WHITE)
        val g = GradientDrawable()
        g.cornerRadius = dp(14).toFloat()
        g.setColor(fill)
        b.background = g
        b.minWidth = 0
        b.minimumWidth = 0
        b.setPadding(dp(14), 0, dp(14), 0)
        b.setOnClickListener { f() }
        return b
    }

    private fun EditText.onText(f: (String) -> Unit) {
        addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { f(s.toString()) }
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })
    }

    private fun edit(h: String, v: String, f: (String) -> Unit): EditText {
        val e = EditText(this)
        e.setText(v)
        e.setHint(h)
        e.setTextColor(Color.WHITE)
        e.setHintTextColor(0x88FFFFFF.toInt())
        e.textSize = 15f
        e.onText(f)
        return e
    }

    private fun timeBtn(get: () -> Int, set: (Int) -> Unit): Button {
        val b = btn(Render.fmt(get())) {}
        b.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                set(h * 60 + m)
                b.text = Render.fmt(get())
            }, get() / 60, get() % 60, true).show()
        }
        return b
    }

    private fun row(item: Item, list: MutableList<Item>): View {
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(0, dp(10), 0, dp(10))
        val line = LinearLayout(this)
        line.gravity = Gravity.CENTER_VERTICAL
        val label = tv(if (item.t == "l") "Урок" else "Перемена", 14f, true)
        label.layoutParams = LinearLayout.LayoutParams(dp(84), -2)
        line.addView(label)
        line.addView(timeBtn({ item.s }, { item.s = it }))
        line.addView(tv("  –  "))
        line.addView(timeBtn({ item.e }, { item.e = it }))
        line.addView(tv("  "))
        line.addView(btn("✕") { list.remove(item); render() })
        box.addView(line)
        if (item.t == "l") {
            box.addView(edit("Предмет", item.n) { item.n = it })
            box.addView(edit("ДЗ (необязательно)", item.hw) { item.hw = it })
        }
        return box
    }

    private fun swatches(cols: List<String>, f: (String) -> Unit): View {
        val l = LinearLayout(this)
        for (c in cols) {
            val v = View(this)
            val g = GradientDrawable()
            g.shape = GradientDrawable.OVAL
            g.setColor(Color.parseColor(c))
            g.setStroke(dp(2), 0x66FFFFFF)
            v.background = g
            val lp = LinearLayout.LayoutParams(dp(34), dp(34))
            lp.rightMargin = dp(8)
            v.layoutParams = lp
            v.setOnClickListener { f(c) }
            l.addView(v)
        }
        val s = HorizontalScrollView(this)
        s.addView(l)
        return s
    }

    private fun add(t: String) {
        val l = data.getOrPut(day) { mutableListOf() }
        val s = l.maxOfOrNull { it.e } ?: 480
        l.add(Item(t, s, s + if (t == "l") 40 else 10))
        render()
    }

    private fun render() {
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(dp(16), dp(44), dp(16), dp(40))
        col.addView(tv("Расписание", 26f, true))
        if (data.values.sumOf { it.size } <= 1) {
            val h = tv("Заполни 1-й урок: время и предмет. Затем жми «+ урок» и «+ перемена» — время подставится само.", 14f, false, 200)
            h.setPadding(0, dp(8), 0, dp(8))
            col.addView(h)
        }

        val tabs = LinearLayout(this)
        for (d in order) {
            val b = btn(names[d] ?: "", if (d == day) accent else 0x33FFFFFF) { persist(); day = d; render() }
            val lp = LinearLayout.LayoutParams(-2, dp(40))
            lp.rightMargin = dp(6)
            b.layoutParams = lp
            tabs.addView(b)
        }
        val tabScroll = HorizontalScrollView(this)
        tabScroll.isHorizontalScrollBarEnabled = false
        tabScroll.addView(tabs)
        col.addView(tabScroll)

        val list = data.getOrPut(day) { mutableListOf() }
        list.sortBy { it.s }
        for (item in list) col.addView(row(item, list))

        val bar = LinearLayout(this)
        bar.addView(btn("+ урок") { add("l") })
        bar.addView(tv("  "))
        bar.addView(btn("+ перемена") { add("b") })
        bar.addView(tv("  "))
        bar.addView(btn("Копировать на Пн–Пт") {
            for (d in 2..6) if (d != day) data[d] = (data[day] ?: mutableListOf()).map { it.copy() }.toMutableList()
            persist()
            Toast.makeText(this, "Скопировано на Пн–Пт", Toast.LENGTH_SHORT).show()
        })
        val barScroll = HorizontalScrollView(this)
        barScroll.addView(bar)
        barScroll.setPadding(0, dp(12), 0, 0)
        col.addView(barScroll)

        val t1 = tv("Цвет акцента", 16f, true)
        t1.setPadding(0, dp(24), 0, dp(6))
        col.addView(t1)
        col.addView(swatches(palette) { accent = Color.parseColor(it); persist(); render() })
        val t2 = tv("Цвет фона", 16f, true)
        t2.setPadding(0, dp(16), 0, dp(6))
        col.addView(t2)
        col.addView(swatches(bgs) { bg = Color.parseColor(it); persist(); render() })

        val sw = Switch(this)
        sw.text = "Liquid glass"
        sw.isChecked = glass
        sw.setTextColor(Color.WHITE)
        sw.setPadding(0, dp(18), 0, dp(8))
        sw.setOnCheckedChangeListener { _, v -> glass = v; persist() }
        col.addView(sw)

        val foot = tv("Виджет: долгое нажатие на рабочий стол → Виджеты → Расписание. Нажатие на виджет открывает это окно.", 12f, false, 150)
        foot.setPadding(0, dp(16), 0, 0)
        col.addView(foot)

        val scroll = ScrollView(this)
        scroll.setBackgroundColor(Color.BLACK)
        scroll.addView(col)
        setContentView(scroll)
    }
}
