package com.ilf.hiredwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.NumberFormat
import java.util.Locale
import kotlin.concurrent.thread

class HiredWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        render(ctx, mgr, ids, cached(ctx), null)   // mostra o cache imediatamente
        refresh(ctx)
    }

    override fun onReceive(ctx: Context, intent: Intent) {
        super.onReceive(ctx, intent)
        if (intent.action == ACTION_REFRESH) refresh(ctx)
    }

    private fun refresh(ctx: Context) {
        val pending = goAsync()
        thread {
            val mgr = AppWidgetManager.getInstance(ctx)
            val ids = mgr.getAppWidgetIds(ComponentName(ctx, HiredWidgetProvider::class.java))
            try {
                val body = fetch(ctx)
                val json = JSONObject(body)
                if (json.has("error")) throw IllegalStateException(json.getString("error"))
                ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, body).apply()
                render(ctx, mgr, ids, json, null)
            } catch (e: Exception) {
                render(ctx, mgr, ids, cached(ctx), "Falha ao atualizar")
            } finally {
                pending.finish()
            }
        }
    }

    private fun fetch(ctx: Context): String {
        val cfg = ctx.getSharedPreferences(Config.PREFS, Context.MODE_PRIVATE)
        val base = cfg.getString(Config.KEY_URL, null).orEmpty().ifEmpty { BuildConfig.DATA_URL }
        val tok = cfg.getString(Config.KEY_TOKEN, null).orEmpty().ifEmpty { BuildConfig.TOKEN }
        require(base.startsWith("https://")) { "URL não configurada" }
        val url = base + "?token=" + Uri.encode(tok)
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15000; c.readTimeout = 20000; c.instanceFollowRedirects = true
        return c.inputStream.bufferedReader().use { it.readText() }.also { c.disconnect() }
    }

    private fun cached(ctx: Context): JSONObject? =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
            ?.let { runCatching { JSONObject(it) }.getOrNull() }

    private fun render(ctx: Context, mgr: AppWidgetManager, ids: IntArray, d: JSONObject?, err: String?) {
        val usd = NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 }
        val v = RemoteViews(ctx.packageName, R.layout.widget_hired)
        if (d == null) {
            v.setTextViewText(R.id.total, "—")
            v.setTextViewText(R.id.updated, err ?: "Abra o app para configurar")
        } else {
            val total = d.getDouble("totalValue")
            val goal = d.getDouble("goal")
            val pct = if (goal > 0) total / goal * 100 else 0.0
            v.setTextViewText(R.id.total, usd.format(total))
            v.setProgressBar(R.id.progress, 100, pct.coerceIn(0.0, 100.0).toInt(), false)
            v.setTextViewText(R.id.goal, "%.1f%% da meta de %s".format(Locale.US, pct, usd.format(goal)))
            v.setTextViewText(R.id.details,
                "${d.getInt("cases")} contratos · ticket ${usd.format(d.getDouble("avgTicket"))}\n" +
                "${d.getString("monthLabel")}: ${usd.format(d.getDouble("monthValue"))} (${d.getInt("monthCases")})\n" +
                "Cancelados: ${usd.format(d.getDouble("cancelledValue"))} · Líquido: ${usd.format(d.getDouble("netValue"))}")
            v.setTextViewText(R.id.updated, err ?: "Atualizado ${d.getString("updated").take(16).replace('T', ' ')} UTC")
        }
        val flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        // Toque no total: atualiza. Toque no restante: abre o dashboard.
        v.setOnClickPendingIntent(R.id.total, PendingIntent.getBroadcast(ctx, 0,
            Intent(ctx, HiredWidgetProvider::class.java).setAction(ACTION_REFRESH), flags))
        if (BuildConfig.OPEN_URL.isNotEmpty()) {
            v.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(ctx, 1,
                Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.OPEN_URL)), flags))
        }
        mgr.updateAppWidget(ids, v)
    }

    companion object {
        const val ACTION_REFRESH = "com.ilf.hiredwidget.REFRESH"
        private const val PREFS = "hired_widget"
        private const val KEY = "last"
    }
}
