package app.schedule.widget

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.ClipData
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.text.InputType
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
    private lateinit var scheds: MutableList<Sched>
    private lateinit var cur: Sched
    private val data: MutableMap<Int, MutableList<Item>> get() = cur.days
    private var day = Calendar.MONDAY
    private var page = 0
    private var accent = 0
    private var bg = 0
    private var glass = true
    private val order = listOf(2, 3, 4, 5, 6, 7, 1)
    private val palette = listOf("#FF3B30", "#FF9500", "#FFD60A", "#34C759", "#00C7BE", "#0A84FF", "#BF5AF2", "#FF2D92")
    private val bgs = listOf("#000000", "#101018", "#1C1C1E", "#0B1F17", "#1A0F2E", "#2B0A0A", "#FFFFFF", "#F2F2F7")
    private val langs = listOf("Русский", "English", "Español", "Français", "Deutsch", "Português", "Italiano", "中文", "العربية", "हिन्दी")

    private fun s(k: String) = L.t(this, k)

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        scheds = Store.loadAll(this)
        cur = scheds.firstOrNull { it.id == Store.activeId(this) } ?: scheds[0]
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

    override fun onResume() {
        super.onResume()
        if (::scheds.isInitialized) render()
    }

    override fun onBackPressed() {
        if (page == 1) {
            persist()
            page = 0
            render()
        } else {
            super.onBackPressed()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        persist()
        render()
    }

    private var camUri: Uri? = null

    override fun onActivityResult(rq: Int, rs: Int, d: Intent?) {
        super.onActivityResult(rq, rs, d)
        if (rq == 21) {
            // Адрес фото хранится и на диске: пока открыта камера, система могла закрыть приложение
            val u = camUri ?: Store.cam(this).takeIf { it.isNotEmpty() }?.let { Uri.parse(it) }
            camUri = null
            Store.setCam(this, "")
            if (u == null) {
                Toast.makeText(this, s("scan_err").format("no photo"), Toast.LENGTH_LONG).show()
                return
            }
            val ok = try {
                contentResolver.openInputStream(u)?.use { it.read() >= 0 } ?: false
            } catch (e: Exception) {
                false
            }
            if (ok) {
                startScan(u)
            } else {
                try { contentResolver.delete(u, null, null) } catch (e: Exception) {}
                if (rs == RESULT_OK) Toast.makeText(this, s("scan_err").format("empty photo"), Toast.LENGTH_LONG).show()
            }
            return
        }
        if (rs != RESULT_OK) return
        if (rq == 22) d?.data?.let { startScan(it) }
    }

    private fun scanDialog() {
        AlertDialog.Builder(this)
            .setTitle(s("scan_btn"))
            .setItems(arrayOf(s("take_photo"), s("pick_photo"))) { _, w ->
                if (Store.scanKey(this).isBlank()) {
                    Toast.makeText(this, s("need_key"), Toast.LENGTH_LONG).show()
                    persist()
                    page = 1
                    render()
                } else if (w == 0) takePhoto() else pickPhoto()
            }
            .show()
    }

    private fun takePhoto() {
        try {
            val v = ContentValues()
            v.put(MediaStore.Images.Media.DISPLAY_NAME, "schedule_" + System.currentTimeMillis() + ".jpg")
            v.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            val u = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v)
                ?: throw Exception("no uri")
            camUri = u
            Store.setCam(this, u.toString())
            val i = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            i.putExtra(MediaStore.EXTRA_OUTPUT, u)
            i.clipData = ClipData.newRawUri("", u)
            i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivityForResult(i, 21)
        } catch (e: Exception) {
            Toast.makeText(this, s("scan_err").format(e.message ?: e.toString()), Toast.LENGTH_LONG).show()
        }
    }

    private fun pickPhoto() {
        try {
            val i = Intent(Intent.ACTION_GET_CONTENT)
            i.type = "image/*"
            i.addCategory(Intent.CATEGORY_OPENABLE)
            startActivityForResult(i, 22)
        } catch (e: Exception) {
            Toast.makeText(this, s("scan_err").format(e.message ?: e.toString()), Toast.LENGTH_LONG).show()
        }
    }

    private fun startScan(uri: Uri) {
        val key = Store.scanKey(this)
        val prov = Store.provider(this)
        if (key.isBlank()) {
            Toast.makeText(this, s("need_key"), Toast.LENGTH_LONG).show()
            return
        }
        val dlg = AlertDialog.Builder(this).setMessage(s("scanning")).setCancelable(false).show()
        Thread {
            val r = runCatching { Scan.recognize(this@MainActivity, uri, prov, key) }
            runOnUiThread {
                try { dlg.dismiss() } catch (e: Exception) {}
                val m = r.getOrNull()
                if (m != null) {
                    val n = Sched(newId(), s("scan_name") + " " + (scheds.size + 1), m)
                    scheds.add(n)
                    cur = n
                    day = order.firstOrNull { d -> (m[d] ?: emptyList<Item>()).any { it.t == "l" } } ?: day
                    persist()
                    page = 0
                    render()
                    Toast.makeText(this@MainActivity, s("scan_done"), Toast.LENGTH_LONG).show()
                } else {
                    val msg = r.exceptionOrNull()?.message ?: "?"
                    Toast.makeText(this@MainActivity, s("scan_err").format(msg), Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    private fun persist() {
        Store.saveAll(this, scheds)
        Store.setActive(this, cur.id)
        Store.setStyle(this, accent, bg, glass)
        SchedWidget.updateAll(this)
    }

    private fun newId() = System.currentTimeMillis().toString(36)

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
        val label = tv(if (item.t == "l") s("lesson") else s("break"), 14f, true)
        label.layoutParams = LinearLayout.LayoutParams(dp(84), -2)
        line.addView(label)
        line.addView(timeBtn({ item.s }, { item.s = it }))
        line.addView(tv("  –  "))
        line.addView(timeBtn({ item.e }, { item.e = it }))
        line.addView(tv("  "))
        line.addView(btn("✕") { list.remove(item); render() })
        box.addView(line)
        if (item.t == "l") {
            val sl = LinearLayout(this)
            sl.gravity = Gravity.CENTER_VERTICAL
            val eb = btn(item.emoji().ifEmpty { "🙂" }) { emojiDialog(item) }
            eb.textSize = 20f
            eb.setPadding(0, 0, 0, 0)
            eb.layoutParams = LinearLayout.LayoutParams(dp(52), dp(46))
            sl.addView(eb)
            val se = edit(s("subject"), item.n) { item.n = it }
            val slp = LinearLayout.LayoutParams(0, -2, 1f)
            slp.leftMargin = dp(8)
            se.layoutParams = slp
            sl.addView(se)
            box.addView(sl)
            box.addView(edit(s("hw_opt"), item.hw) { item.hw = it })
        }
        return box
    }

    private fun emojiDialog(item: Item) {
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(dp(12), dp(8), dp(12), dp(8))
        var dlg: AlertDialog? = null
        var line: LinearLayout? = null
        for ((i, e) in Emoji.all.withIndex()) {
            if (i % 6 == 0) {
                line = LinearLayout(this)
                box.addView(line)
            }
            val t = TextView(this)
            t.text = e
            t.textSize = 26f
            t.gravity = Gravity.CENTER
            t.layoutParams = LinearLayout.LayoutParams(0, dp(52), 1f)
            t.setOnClickListener {
                item.em = e
                dlg?.dismiss()
                render()
            }
            line?.addView(t)
        }
        val own = EditText(this)
        own.hint = s("emoji_own")
        own.textSize = 18f
        own.setSingleLine(true)
        box.addView(own)
        val sv = ScrollView(this)
        sv.addView(box)
        val d = AlertDialog.Builder(this)
            .setTitle(s("emoji_title"))
            .setView(sv)
            .setPositiveButton("OK") { _, _ ->
                val v = own.text.toString().trim()
                if (v.isNotEmpty()) {
                    item.em = v.take(8)
                    render()
                }
            }
            .setNeutralButton(s("emoji_auto")) { _, _ -> item.em = ""; render() }
            .setNegativeButton(s("emoji_none")) { _, _ -> item.em = "-"; render() }
            .create()
        dlg = d
        d.show()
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
        val sv = HorizontalScrollView(this)
        sv.addView(l)
        return sv
    }

    private fun add(t: String) {
        val l = data.getOrPut(day) { mutableListOf() }
        val st = l.maxOfOrNull { it.e } ?: 480
        l.add(Item(t, st, st + if (t == "l") 40 else 10))
        render()
    }

    private fun copyDays(m: Map<Int, List<Item>>): MutableMap<Int, MutableList<Item>> {
        val r = mutableMapOf<Int, MutableList<Item>>()
        for ((k, l) in m) r[k] = l.map { it.copy() }.toMutableList()
        return r
    }

    private fun padded(v: View): View {
        val l = LinearLayout(this)
        l.setPadding(dp(20), dp(8), dp(20), 0)
        l.addView(v)
        return l
    }

    private fun saveDialog() {
        val e = EditText(this)
        e.setText(cur.name)
        e.setSelectAllOnFocus(true)
        AlertDialog.Builder(this)
            .setTitle(s("sched_name"))
            .setView(padded(e))
            .setPositiveButton(s("save")) { _, _ ->
                cur.name = e.text.toString().trim().ifBlank { cur.name }
                persist()
                render()
                Toast.makeText(this, s("saved"), Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton(s("save_new")) { _, _ ->
                var nm = e.text.toString().trim()
                if (nm.isBlank() || nm == cur.name) nm = cur.name + " 2"
                val n = Sched(newId(), nm, copyDays(cur.days))
                scheds.add(n)
                cur = n
                persist()
                render()
                Toast.makeText(this, s("saved"), Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(s("cancel"), null)
            .show()
    }

    private fun newDialog() {
        val e = EditText(this)
        AlertDialog.Builder(this)
            .setTitle(s("sched_name"))
            .setView(padded(e))
            .setPositiveButton(s("save")) { _, _ ->
                val nm = e.text.toString().trim().ifBlank { s("title") + " " + (scheds.size + 1) }
                val n = Sched(newId(), nm, mutableMapOf())
                n.days[day] = mutableListOf(Item("l", 480, 520))
                scheds.add(n)
                cur = n
                persist()
                render()
            }
            .setNegativeButton(s("cancel"), null)
            .show()
    }

    private fun deleteDialog() {
        AlertDialog.Builder(this)
            .setMessage(s("delete_q").format(cur.name))
            .setPositiveButton(s("delete")) { _, _ ->
                scheds.remove(cur)
                cur = scheds[0]
                persist()
                render()
            }
            .setNegativeButton(s("cancel"), null)
            .show()
    }

    private fun show(col: LinearLayout) {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(Color.BLACK)
        scroll.addView(col)
        setContentView(scroll)
    }

    private fun render() {
        if (page == 1) renderSettings() else renderMain()
    }

    private fun sect(col: LinearLayout, t: String) {
        val x = tv(t, 16f, true)
        x.setPadding(0, dp(28), 0, dp(6))
        col.addView(x)
    }

    private fun renderSettings() {
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(dp(16), dp(44), dp(16), dp(40))

        val head = LinearLayout(this)
        head.gravity = Gravity.CENTER_VERTICAL
        val back = btn("←") { persist(); page = 0; render() }
        back.layoutParams = LinearLayout.LayoutParams(dp(56), dp(40))
        head.addView(back)
        head.addView(tv("   " + s("settings"), 26f, true))
        col.addView(head)

        // Внешний вид
        sect(col, s("sec_look"))
        col.addView(tv(s("accent"), 13f, false, 170))
        col.addView(swatches(palette) { accent = Color.parseColor(it); persist(); render() })
        val t2 = tv(s("bgc"), 13f, false, 170)
        t2.setPadding(0, dp(14), 0, dp(6))
        col.addView(t2)
        col.addView(swatches(bgs) { bg = Color.parseColor(it); persist(); render() })

        val sw = Switch(this)
        sw.text = s("glass")
        sw.isChecked = glass
        sw.setTextColor(Color.WHITE)
        sw.setPadding(0, dp(18), 0, dp(8))
        sw.setOnCheckedChangeListener { _, v -> glass = v; persist() }
        col.addView(sw)

        // Google Classroom и календари
        sect(col, s("cls_title"))
        if (!Classroom.granted(this)) {
            val pb = btn(s("cls_perm")) {
                requestPermissions(arrayOf(Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR), 7)
            }
            pb.layoutParams = LinearLayout.LayoutParams(-2, dp(44))
            col.addView(pb)
        } else {
            val ts = Classroom.fetch(this)
            if (ts.isEmpty()) {
                col.addView(tv(s("cls_none"), 13f, false, 170))
                val dg = tv(Classroom.diag(this), 11f, false, 150)
                dg.setPadding(0, dp(8), 0, 0)
                col.addView(dg)
            } else {
                for (t in ts.take(12)) {
                    val x = tv(Classroom.date(t.due) + " · " + t.cal + "\n" + t.title, 13f, false, 210)
                    x.setPadding(0, dp(4), 0, dp(4))
                    col.addView(x)
                }
            }
            val info = tv(s("cls_info"), 12f, false, 150)
            info.setPadding(0, dp(8), 0, 0)
            col.addView(info)

            val cth = tv(s("cal_title"), 14f, true)
            cth.setPadding(0, dp(20), 0, dp(4))
            col.addView(cth)
            col.addView(tv(s("cal_hint"), 12f, false, 170))
            if (!Classroom.canWrite(this)) {
                val wb = btn(s("cal_perm")) {
                    requestPermissions(arrayOf(Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR), 8)
                }
                val wlp = LinearLayout.LayoutParams(-2, dp(44))
                wlp.topMargin = dp(8)
                wb.layoutParams = wlp
                col.addView(wb)
            } else {
                val cals = Classroom.calendars(this)
                    .filter { it.accType == "com.google" && !it.account.endsWith("@gmail.com") }
                    .sortedBy { it.name }
                for (cl in cals) {
                    val csw = Switch(this)
                    csw.text = cl.name
                    csw.isChecked = cl.vis && cl.sync
                    csw.setTextColor(Color.WHITE)
                    csw.setPadding(0, dp(6), 0, dp(6))
                    csw.setOnCheckedChangeListener { _, on ->
                        val r = Classroom.setSync(this, cl, on)
                        if (r.startsWith("Error")) Toast.makeText(this, r, Toast.LENGTH_LONG).show()
                        render()
                    }
                    col.addView(csw)
                }
            }
        }

        // Распознавание расписания по фото
        sect(col, s("ai_title"))
        val pr = LinearLayout(this)
        for ((i, n) in listOf(s("prov_g"), s("prov_c")).withIndex()) {
            val pv = if (i == 0) 1 else 0
            val b = btn(n, if (Store.provider(this) == pv) accent else 0x33FFFFFF) {
                Store.setProvider(this, pv)
                render()
            }
            val lp = LinearLayout.LayoutParams(0, dp(44), 1f)
            lp.rightMargin = dp(6)
            b.layoutParams = lp
            pr.addView(b)
        }
        col.addView(pr)
        val gem = Store.provider(this) == 1
        val ah = tv(s(if (gem) "ai_hint_g" else "ai_hint"), 12f, false, 170)
        ah.setPadding(0, dp(10), 0, dp(4))
        col.addView(ah)
        val ke = if (gem) edit(s("ai_key_g"), Store.gKey(this)) { Store.setGKey(this, it.trim()) }
        else edit(s("ai_key"), Store.apiKey(this)) { Store.setApiKey(this, it.trim()) }
        ke.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        ke.setSingleLine(true)
        col.addView(ke)

        // Язык
        sect(col, s("lang"))
        for ((i, n) in langs.withIndex()) {
            val b = btn(n, if (Store.lang(this) == i) accent else 0x33FFFFFF) {
                Store.setLang(this, i)
                persist()
                render()
            }
            val lp = LinearLayout.LayoutParams(-1, dp(46))
            lp.bottomMargin = dp(6)
            b.layoutParams = lp
            col.addView(b)
        }

        val foot = tv(s("foot"), 12f, false, 150)
        foot.setPadding(0, dp(24), 0, 0)
        col.addView(foot)

        show(col)
    }

    private fun renderMain() {
        val dn = s("days").split(",")
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(dp(16), dp(44), dp(16), dp(40))

        val head = LinearLayout(this)
        head.gravity = Gravity.CENTER_VERTICAL
        val ttl = tv(s("title"), 26f, true)
        ttl.layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        head.addView(ttl)
        val sb = btn("⚙ " + s("settings")) { persist(); page = 1; render() }
        sb.layoutParams = LinearLayout.LayoutParams(-2, dp(40))
        head.addView(sb)
        col.addView(head)

        val sbar = LinearLayout(this)
        for (sc in scheds) {
            val b = btn(sc.name, if (sc === cur) accent else 0x33FFFFFF) {
                persist()
                cur = sc
                Store.setActive(this, sc.id)
                SchedWidget.updateAll(this)
                render()
            }
            val lp = LinearLayout.LayoutParams(-2, dp(40))
            lp.rightMargin = dp(6)
            b.layoutParams = lp
            sbar.addView(b)
        }
        val plus = btn("+") { newDialog() }
        plus.layoutParams = LinearLayout.LayoutParams(dp(48), dp(40))
        sbar.addView(plus)
        val sScroll = HorizontalScrollView(this)
        sScroll.isHorizontalScrollBarEnabled = false
        sScroll.setPadding(0, dp(12), 0, 0)
        sScroll.addView(sbar)
        col.addView(sScroll)

        val scanB = btn(s("scan_btn"), accent) { scanDialog() }
        val slp = LinearLayout.LayoutParams(-1, dp(46))
        slp.topMargin = dp(12)
        scanB.layoutParams = slp
        col.addView(scanB)

        val act = LinearLayout(this)
        act.setPadding(0, dp(8), 0, 0)
        act.addView(btn("💾 " + s("save")) { saveDialog() })
        if (scheds.size > 1) {
            act.addView(tv("  "))
            act.addView(btn("🗑 " + s("delete")) { deleteDialog() })
        }
        col.addView(act)

        if (data.values.sumOf { it.size } <= 1) {
            val h = tv(s("hint"), 14f, false, 200)
            h.setPadding(0, dp(8), 0, dp(8))
            col.addView(h)
        }

        val tabs = LinearLayout(this)
        for (d in order) {
            val b = btn(dn[d - 1], if (d == day) accent else 0x33FFFFFF) { persist(); day = d; render() }
            val lp = LinearLayout.LayoutParams(-2, dp(40))
            lp.rightMargin = dp(6)
            b.layoutParams = lp
            tabs.addView(b)
        }
        val tabScroll = HorizontalScrollView(this)
        tabScroll.isHorizontalScrollBarEnabled = false
        tabScroll.setPadding(0, dp(12), 0, 0)
        tabScroll.addView(tabs)
        col.addView(tabScroll)

        val list = data.getOrPut(day) { mutableListOf() }
        list.sortBy { it.s }
        for (item in list) col.addView(row(item, list))

        val bar = LinearLayout(this)
        bar.addView(btn(s("add_l")) { add("l") })
        bar.addView(tv("  "))
        bar.addView(btn(s("add_b")) { add("b") })
        bar.addView(tv("  "))
        bar.addView(btn(s("copy")) {
            for (d in 2..6) if (d != day) data[d] = (data[day] ?: mutableListOf()).map { it.copy() }.toMutableList()
            persist()
            Toast.makeText(this, s("copied"), Toast.LENGTH_SHORT).show()
        })
        val barScroll = HorizontalScrollView(this)
        barScroll.addView(bar)
        barScroll.setPadding(0, dp(12), 0, 0)
        col.addView(barScroll)

        show(col)
    }
}
