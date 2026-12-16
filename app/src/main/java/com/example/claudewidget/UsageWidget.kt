package com.example.claudewidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.widget.RemoteViews
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Duration
import java.time.Instant

class UsageWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) = run(ctx, goAsync())

    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == ACTION_REFRESH) run(ctx, goAsync()) else super.onReceive(ctx, intent)
    }

    private fun run(ctx: Context, pending: PendingResult) {
        Thread {
            try {
                val prefs = ctx.getSharedPreferences("w", Context.MODE_PRIVATE)
                var stale = false
                val url = prefs.getString("url", "") ?: ""
                if (url.isNotBlank()) {
                    try {
                        val c = URL(url + (if (url.contains("?")) "&" else "?") + "t=" + System.currentTimeMillis())
                            .openConnection() as HttpURLConnection
                        c.connectTimeout = 10000; c.readTimeout = 10000
                        prefs.edit().putString("json", c.inputStream.bufferedReader().readText()).apply()
                    } catch (e: Exception) { stale = true }
                }
                val json = prefs.getString("json", null)?.let { runCatching { JSONObject(it) }.getOrNull() }
                val bmp = render(json, stale || json == null)
                val views = RemoteViews(ctx.packageName, R.layout.widget)
                views.setImageViewBitmap(R.id.img, bmp)
                views.setOnClickPendingIntent(R.id.root,
                    PendingIntent.getBroadcast(ctx, 0, refreshIntent(ctx), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
                val mgr = AppWidgetManager.getInstance(ctx)
                mgr.updateAppWidget(mgr.getAppWidgetIds(ComponentName(ctx, UsageWidget::class.java)), views)
            } finally { pending.finish() }
        }.start()
    }

    private fun render(j: JSONObject?, stale: Boolean): Bitmap {
        val s = 480
        val bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = 0xFF1F1E1D.toInt()
        c.drawRoundRect(0f, 0f, s.toFloat(), s.toFloat(), 72f, 72f, p)

        val five = j?.optJSONObject("five_hour")
        val week = j?.optJSONObject("seven_day")
        val f = five?.optDouble("utilization", 0.0) ?: 0.0
        val w = week?.optDouble("utilization", 0.0) ?: 0.0

        fun ring(r: Float, pct: Double, color: Int) {
            val rect = RectF(s / 2f - r, s / 2f - r, s / 2f + r, s / 2f + r)
            p.style = Paint.Style.STROKE; p.strokeWidth = 34f; p.strokeCap = Paint.Cap.ROUND
            p.color = 0xFF3A3936.toInt(); c.drawArc(rect, 0f, 360f, false, p)
            p.color = color
            val sweep = (pct.coerceIn(0.0, 100.0) * 3.6).toFloat()
            if (sweep > 0f) c.drawArc(rect, -90f, sweep, false, p)
        }
        ring(190f, f, 0xFFD97757.toInt())
        ring(145f, w, 0xFF7FB3D5.toInt())

        p.style = Paint.Style.FILL; p.textAlign = Paint.Align.CENTER
        p.color = Color.WHITE; p.textSize = 64f; p.typeface = Typeface.DEFAULT_BOLD
        c.drawText(if (j == null) "--" else "${f.toInt()}%", s / 2f, s / 2f + 6f, p)
        p.typeface = Typeface.DEFAULT; p.textSize = 28f; p.color = 0xFFD97757.toInt()
        c.drawText("5h" + resetText(five), s / 2f, s / 2f + 40f, p)
        p.color = 0xFF7FB3D5.toInt()
        c.drawText("sem ${w.toInt()}%", s / 2f, s / 2f + 74f, p)
        if (stale) { p.color = 0xFFFFC857.toInt(); p.textSize = 30f; c.drawText("!", s - 40f, 48f, p) }
        return bmp
    }

    private fun resetText(o: JSONObject?): String {
        val r = o?.optString("resets_at", "") ?: ""
        if (r.isBlank() || r == "null") return ""
        return runCatching {
            val m = Duration.between(Instant.now(), Instant.parse(r)).toMinutes().coerceAtLeast(0)
            " · ${m / 60}h${"%02d".format(m % 60)}"
        }.getOrDefault("")
    }

    companion object {
        const val ACTION_REFRESH = "com.example.claudewidget.REFRESH"
        fun refreshIntent(ctx: Context) = Intent(ctx, UsageWidget::class.java).setAction(ACTION_REFRESH)
    }
}
