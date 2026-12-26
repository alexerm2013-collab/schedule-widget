package app.schedule.widget

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Item(var t: String, var s: Int, var e: Int, var n: String = "", var hw: String = "", var em: String = "")

data class Sched(var id: String, var name: String, var days: MutableMap<Int, MutableList<Item>>)

object Store {
    private fun p(c: Context) = c.getSharedPreferences("sched", Context.MODE_PRIVATE)
    fun accent(c: Context) = p(c).getInt("accent", 0xFFFF3B30.toInt())
    fun bg(c: Context) = p(c).getInt("bg", 0xFF000000.toInt())
    fun glass(c: Context) = p(c).getBoolean("glass", true)
    fun lang(c: Context) = p(c).getInt("lang", 0).coerceIn(0, 9)
    fun apiKey(c: Context): String = p(c).getString("apikey", "") ?: ""
    fun setApiKey(c: Context, v: String) {
        p(c).edit().putString("apikey", v).apply()
    }

    fun cam(c: Context): String = p(c).getString("cam", "") ?: ""
    fun setCam(c: Context, v: String) {
        p(c).edit().putString("cam", v).apply()
    }

    // 0 = Claude, 1 = Gemini (бесплатно)
    fun provider(c: Context): Int = p(c).getInt("prov", 1)
    fun setProvider(c: Context, v: Int) {
        p(c).edit().putInt("prov", v).apply()
    }

    fun gKey(c: Context): String = p(c).getString("gkey", "") ?: ""
    fun setGKey(c: Context, v: String) {
        p(c).edit().putString("gkey", v).apply()
    }

    fun scanKey(c: Context): String = if (provider(c) == 1) gKey(c) else apiKey(c)

    fun setLang(c: Context, v: Int) {
        p(c).edit().putInt("lang", v).apply()
    }

    fun setStyle(c: Context, accent: Int, bg: Int, glass: Boolean) {
        p(c).edit().putInt("accent", accent).putInt("bg", bg).putBoolean("glass", glass).apply()
    }

    fun activeId(c: Context): String = p(c).getString("active", "") ?: ""
    fun setActive(c: Context, id: String) {
        p(c).edit().putString("active", id).apply()
    }

    fun widgetSel(c: Context, wid: Int): String = p(c).getString("w_$wid", "") ?: ""
    fun setWidgetSel(c: Context, wid: Int, id: String) {
        p(c).edit().putString("w_$wid", id).apply()
    }

    // Расписание 2º ESO со скриншота. После "|" — слова для поиска заданий в Classroom.
    private fun day(a: String, b: String, c: String, d: String, e: String, f: String): MutableList<Item> =
        mutableListOf(
            Item("l", 480, 540, a), Item("l", 540, 600, b), Item("l", 600, 660, c),
            Item("b", 660, 690),
            Item("l", 690, 750, d), Item("l", 750, 810, e), Item("l", 810, 870, f)
        )

    private fun seed(): MutableList<Sched> {
        val fr = "Francés/Plástica | Francés Plástica"
        val fq = "Física y Química | FQ"
        val mat = "Matemáticas"
        val geo = "Geografía e Historia | GeH"
        val ing = "Inglés"
        val tec = "Tecnología"
        val len = "Lengua"
        val rel = "Religión"
        val mus = "Música"
        val ef = "Educación Física | Physical Education"
        val va = "Educación en Valores | Val"
        val tut = "Tutoría"
        val days = mutableMapOf<Int, MutableList<Item>>()
        days[2] = day(fr, fq, mat, geo, ing, tec)
        days[3] = day(ing, mat, len, rel, geo, mus)
        days[4] = day(ing, fq, tec, mat, va, len)
        days[5] = day(fq, len, mat, geo, ef, fr)
        days[6] = day(ing, len, ef, tut, mus, tec)
        return mutableListOf(Sched("s1", "Horario 2º ESO", days))
    }

    fun loadAll(c: Context): MutableList<Sched> {
        val out = mutableListOf<Sched>()
        try {
            val a = JSONArray(p(c).getString("schedules", "[]") ?: "[]")
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i)
                val d = o.getJSONObject("days")
                val m = mutableMapOf<Int, MutableList<Item>>()
                for (k in d.keys()) {
                    val arr = d.getJSONArray(k)
                    val l = mutableListOf<Item>()
                    for (j in 0 until arr.length()) {
                        val x = arr.getJSONObject(j)
                        l.add(Item(x.getString("t"), x.getInt("s"), x.getInt("e"), x.optString("n"), x.optString("hw"), x.optString("em")))
                    }
                    m[k.toInt()] = l
                }
                out.add(Sched(o.getString("id"), o.getString("name"), m))
            }
        } catch (e: Exception) {
        }
        if (out.isEmpty()) {
            out.addAll(seed())
            saveAll(c, out)
        }
        return out
    }

    fun saveAll(c: Context, list: List<Sched>) {
        val a = JSONArray()
        for (s in list) {
            val d = JSONObject()
            for ((k, l) in s.days) {
                val arr = JSONArray()
                for (x in l) arr.put(JSONObject().put("t", x.t).put("s", x.s).put("e", x.e).put("n", x.n).put("hw", x.hw).put("em", x.em))
                d.put(k.toString(), arr)
            }
            a.put(JSONObject().put("id", s.id).put("name", s.name).put("days", d))
        }
        p(c).edit().putString("schedules", a.toString()).apply()
    }

    fun forWidget(c: Context, wid: Int): Sched {
        val all = loadAll(c)
        return all.firstOrNull { it.id == activeId(c) } ?: all[0]
    }
}
