package app.schedule.widget

import android.Manifest
import android.accounts.Account
import android.content.ContentResolver
import android.content.ContentValues
import android.os.Bundle
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import java.text.Normalizer
import java.util.Calendar
import java.util.TimeZone

data class Task(val title: String, val cal: String, val due: Long)

data class Cal(val id: Long, val name: String, val account: String, val accType: String, val vis: Boolean, val sync: Boolean)

object Classroom {
    private val prefix = Regex("(?iu)^\\s*(tarea|assignment|задание|devoir|tâche|tarefa|task)\\s*[:：]\\s*")

    fun granted(c: Context) =
        c.checkSelfPermission(Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED

    fun norm(s: String): String =
        Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")

    fun date(ms: Long): String {
        val k = Calendar.getInstance()
        k.timeInMillis = ms
        return "%02d.%02d".format(k.get(Calendar.DAY_OF_MONTH), k.get(Calendar.MONTH) + 1)
    }

    fun fetch(c: Context): List<Task> {
        if (!granted(c)) return emptyList()
        val out = mutableListOf<Task>()
        try {
            val s = Calendar.getInstance()
            s.set(Calendar.HOUR_OF_DAY, 0)
            s.set(Calendar.MINUTE, 0)
            s.set(Calendar.SECOND, 0)
            s.set(Calendar.MILLISECOND, 0)
            val start = s.timeInMillis
            val end = start + 21L * 86400000L
            val b = CalendarContract.Instances.CONTENT_URI.buildUpon()
            ContentUris.appendId(b, start)
            ContentUris.appendId(b, end)
            val cur = c.contentResolver.query(
                b.build(),
                arrayOf(
                    CalendarContract.Instances.TITLE,
                    CalendarContract.Instances.CALENDAR_DISPLAY_NAME,
                    CalendarContract.Instances.BEGIN,
                    CalendarContract.Instances.ALL_DAY
                ),
                null, null, CalendarContract.Instances.BEGIN + " ASC"
            )
            cur?.use {
                while (it.moveToNext()) {
                    val title = it.getString(0) ?: continue
                    val m = prefix.find(title) ?: continue
                    var due = it.getLong(2)
                    if (it.getInt(3) == 1) {
                        val u = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                        u.timeInMillis = due
                        val l = Calendar.getInstance()
                        l.clear()
                        l.set(u.get(Calendar.YEAR), u.get(Calendar.MONTH), u.get(Calendar.DAY_OF_MONTH))
                        due = l.timeInMillis
                    }
                    out.add(Task(title.substring(m.value.length).trim(), it.getString(1) ?: "", due))
                }
            }
        } catch (e: Exception) {
        }
        return out.sortedBy { it.due }
    }

    private val stop = setOf("de", "la", "el", "los", "las", "del", "y", "e", "en", "the", "of", "and", "con", "por", "un", "una", "a", "o", "и", "в", "на")
    private val sep = Regex("[^\\p{L}\\p{N}]+")

    fun disp(n: String): String = n.substringBefore("|").trim()

    fun keys(n: String): String = if (n.contains("|")) n.substringAfter("|") else n

    fun match(tasks: List<Task>, lesson: String): List<Task> {
        val toks = norm(lesson).split(sep).filter { it.length >= 2 && !it[0].isDigit() && it !in stop }
        if (toks.isEmpty()) return emptyList()
        return tasks.filter { t ->
            val h = norm(t.cal + " " + t.title)
            val words = h.split(sep).toSet()
            toks.any { w -> if (w.length >= 4) h.contains(w.take(5)) else words.contains(w) }
        }
    }

    fun canWrite(c: Context) =
        c.checkSelfPermission(Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED

    fun calendars(c: Context): List<Cal> {
        val out = mutableListOf<Cal>()
        try {
            val q = c.contentResolver.query(
                CalendarContract.Calendars.CONTENT_URI,
                arrayOf(
                    CalendarContract.Calendars._ID,
                    CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
                    CalendarContract.Calendars.ACCOUNT_NAME,
                    CalendarContract.Calendars.ACCOUNT_TYPE,
                    CalendarContract.Calendars.VISIBLE,
                    CalendarContract.Calendars.SYNC_EVENTS
                ),
                null, null, null
            )
            q?.use {
                while (it.moveToNext()) {
                    out.add(
                        Cal(
                            it.getLong(0), it.getString(1) ?: "", it.getString(2) ?: "",
                            it.getString(3) ?: "", it.getInt(4) == 1, it.getInt(5) == 1
                        )
                    )
                }
            }
        } catch (e: Exception) {
        }
        return out
    }

    fun setSync(c: Context, cal: Cal, on: Boolean): String {
        var res = "ok"
        try {
            val v = ContentValues()
            v.put(CalendarContract.Calendars.VISIBLE, if (on) 1 else 0)
            v.put(CalendarContract.Calendars.SYNC_EVENTS, if (on) 1 else 0)
            c.contentResolver.update(
                ContentUris.withAppendedId(CalendarContract.Calendars.CONTENT_URI, cal.id), v, null, null
            )
        } catch (e: Exception) {
            return "Error: " + e.toString()
        }
        if (on) {
            try {
                val ex = Bundle()
                ex.putBoolean(ContentResolver.SYNC_EXTRAS_MANUAL, true)
                ex.putBoolean(ContentResolver.SYNC_EXTRAS_EXPEDITED, true)
                ContentResolver.requestSync(Account(cal.account, cal.accType), CalendarContract.AUTHORITY, ex)
            } catch (e: Exception) {
                res = "ok (sync: " + e.toString() + ")"
            }
        }
        return res
    }

    fun diag(c: Context): String {
        val sb = StringBuilder()
        try {
            val s = Calendar.getInstance()
            s.set(Calendar.HOUR_OF_DAY, 0)
            s.set(Calendar.MINUTE, 0)
            s.set(Calendar.SECOND, 0)
            s.set(Calendar.MILLISECOND, 0)
            val start = s.timeInMillis
            val b = CalendarContract.Instances.CONTENT_URI.buildUpon()
            ContentUris.appendId(b, start)
            ContentUris.appendId(b, start + 21L * 86400000L)
            val ec = c.contentResolver.query(
                b.build(),
                arrayOf(
                    CalendarContract.Instances.TITLE,
                    CalendarContract.Instances.CALENDAR_DISPLAY_NAME,
                    CalendarContract.Instances.BEGIN
                ),
                null, null, CalendarContract.Instances.BEGIN + " ASC"
            )
            sb.append("Events 21d: ").append(ec?.count ?: -1).append("\n")
            var k = 0
            ec?.use {
                while (it.moveToNext() && k < 6) {
                    k++
                    sb.append(date(it.getLong(2))).append(" · ").append(it.getString(0))
                        .append(" (").append(it.getString(1)).append(")\n")
                }
            }
        } catch (e: Exception) {
            sb.append("Error: ").append(e.toString())
        }
        return sb.toString()
    }
}
