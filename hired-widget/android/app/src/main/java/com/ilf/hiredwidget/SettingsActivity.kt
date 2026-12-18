package com.ilf.hiredwidget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/** Tela única para informar a URL do Apps Script e o token (ficam só no aparelho). */
class SettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences(Config.PREFS, MODE_PRIVATE)
        val pad = (20 * resources.displayMetrics.density).toInt()

        val url = EditText(this).apply {
            hint = "URL do Apps Script (termina em /exec)"
            inputType = InputType.TYPE_TEXT_VARIATION_URI
            setText(prefs.getString(Config.KEY_URL, ""))
        }
        val token = EditText(this).apply {
            hint = "Token (WIDGET_TOKEN)"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setText(prefs.getString(Config.KEY_TOKEN, ""))
        }
        val save = Button(this).apply {
            text = "Salvar e atualizar widget"
            setOnClickListener {
                prefs.edit()
                    .putString(Config.KEY_URL, url.text.toString().trim())
                    .putString(Config.KEY_TOKEN, token.text.toString().trim())
                    .apply()
                sendBroadcast(Intent(this@SettingsActivity, HiredWidgetProvider::class.java)
                    .setAction(HiredWidgetProvider.ACTION_REFRESH))
                val n = AppWidgetManager.getInstance(this@SettingsActivity)
                    .getAppWidgetIds(ComponentName(this@SettingsActivity, HiredWidgetProvider::class.java)).size
                Toast.makeText(this@SettingsActivity,
                    if (n > 0) "Salvo. Widget atualizando." else "Salvo. Agora adicione o widget na tela inicial.",
                    Toast.LENGTH_LONG).show()
            }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
            addView(TextView(this@SettingsActivity).apply { text = "Hired Cases 2026 – Widget"; textSize = 20f })
            addView(url); addView(token); addView(save)
        })
    }
}

object Config {
    const val PREFS = "hired_widget_config"
    const val KEY_URL = "url"
    const val KEY_TOKEN = "token"
}
