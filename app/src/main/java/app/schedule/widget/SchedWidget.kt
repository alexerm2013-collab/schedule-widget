package app.schedule.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews

class SchedWidget : AppWidgetProvider() {
    override fun onUpdate(c: Context, m: AppWidgetManager, ids: IntArray) {
        for (id in ids) upd(c, m, id)
        schedule(c)
    }

    override fun onAppWidgetOptionsChanged(c: Context, m: AppWidgetManager, id: Int, o: Bundle) {
        upd(c, m, id)
    }

    override fun onEnabled(c: Context) {
        schedule(c)
    }

    override fun onDisabled(c: Context) {
        (c.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(tickIntent(c))
    }

    override fun onReceive(c: Context, i: Intent) {
        super.onReceive(c, i)
        when (i.action) {
            TICK -> {
                updateAll(c)
                schedule(c)
            }
            CYCLE -> {
                val id = i.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1)
                if (id != -1) {
                    val all = Store.loadAll(c)
                    val cur = Store.forWidget(c, id)
                    val nx = all[(all.indexOfFirst { it.id == cur.id } + 1) % all.size]
                    Store.setWidgetSel(c, id, nx.id)
                    upd(c, AppWidgetManager.getInstance(c), id)
                }
            }
        }
    }

    companion object {
        const val TICK = "app.schedule.widget.TICK"
        const val CYCLE = "app.schedule.widget.CYCLE"

        private fun tickIntent(c: Context) = PendingIntent.getBroadcast(
            c, 1, Intent(c, SchedWidget::class.java).setAction(TICK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        fun updateAll(c: Context) {
            val m = AppWidgetManager.getInstance(c)
            for (id in m.getAppWidgetIds(ComponentName(c, SchedWidget::class.java))) upd(c, m, id)
        }

        private fun upd(c: Context, m: AppWidgetManager, id: Int) {
            val o = m.getAppWidgetOptions(id)
            val d = c.resources.displayMetrics.density
            var w = (o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 300) * d).toInt().coerceAtLeast(300)
            var h = (o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 150) * d).toInt().coerceAtLeast(150)
            val k = Math.sqrt(900_000.0 / (w.toDouble() * h))
            if (k < 1) { w = (w * k).toInt(); h = (h * k).toInt() }
            val sch = Store.forWidget(c, id)
            val rv = RemoteViews(c.packageName, R.layout.widget)
            rv.setImageViewBitmap(R.id.img, Render.draw(c, w, h, sch))
            rv.setOnClickPendingIntent(
                R.id.img,
                PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
            )
            val cyc = Intent(c, SchedWidget::class.java).setAction(CYCLE)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            rv.setOnClickPendingIntent(
                R.id.pick,
                PendingIntent.getBroadcast(c, 1000 + id, cyc, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            )
            m.updateAppWidget(id, rv)
        }

        fun schedule(c: Context) {
            val am = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val t = (System.currentTimeMillis() / 60000 + 1) * 60000
            am.setAndAllowWhileIdle(AlarmManager.RTC, t, tickIntent(c))
        }
    }
}
