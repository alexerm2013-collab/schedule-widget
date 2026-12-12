package app.schedule.widget

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Item(var t: String, var s: Int, var e: Int, var n: String = "", var hw: String = "")

object Store {
    private fun p(c: Context) = c.getSharedPreferences("sched", Context.MODE_PRIVATE)
    fun accent(c: Context) = p(c).getInt("accent", 0xFFFF3B30.toInt())
    fun bg(c: Context) = p(c).getInt("bg", 0xFF000000.toInt())
    fun glass(c: Context) = p(c).getBoolean("glass", true)
    fun lang(c: Context) = p(c).getInt("lang", 0).coerceIn(0, 9)
    fun setLang(c: Context, v: Int) {
        p(c).edit().putInt("lang", v).apply()
    }

    fun setStyle(c: Context, accent: Int, bg: Int, glass: Boolean) {
        p(c).edit().putInt("accent", accent).putInt("bg", bg).putBoolean("glass", glass).apply()
    }

    fun load(c: Context): MutableMap<Int, MutableList<Item>> {
        val m = mutableMapOf<Int, MutableList<Item>>()
        try {
            val o = JSONObject(p(c).getString("days", "{}") ?: "{}")
            for (k in o.keys()) {
                val a = o.getJSONArray(k)
                val l = mutableListOf<Item>()
                for (i in 0 until a.length()) {
                    val x = a.getJSONObject(i)
                    l.add(Item(x.getString("t"), x.getInt("s"), x.getInt("e"), x.optString("n"), x.optString("hw")))
                }
                m[k.toInt()] = l
            }
        } catch (e: Exception) {
        }
        return m
    }

    fun save(c: Context, m: Map<Int, List<Item>>) {
        val o = JSONObject()
        for ((d, l) in m) {
            val a = JSONArray()
            for (x in l) a.put(JSONObject().put("t", x.t).put("s", x.s).put("e", x.e).put("n", x.n).put("hw", x.hw))
            o.put(d.toString(), a)
        }
        p(c).edit().putString("days", o.toString()).apply()
    }
}
