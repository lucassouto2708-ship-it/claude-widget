// Feliz Ano Novo!
package com.example.claudewidget

import android.app.Activity
import android.os.Bundle
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val prefs = getSharedPreferences("w", MODE_PRIVATE)
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 96, 48, 48) }
        col.addView(TextView(this).apply {
            text = "Cole a URL RAW do JSON de uso (gist). Depois adicione o widget \"Claude Limite\" na tela inicial."
        })
        val et = EditText(this).apply { setText(prefs.getString("url", "")); hint = "https://gist.githubusercontent.com/.../usage.json" }
        col.addView(et, ViewGroup.LayoutParams(-1, -2))
        col.addView(Button(this).apply {
            text = "Salvar e atualizar"
            setOnClickListener {
                prefs.edit().putString("url", et.text.toString().trim()).apply()
                sendBroadcast(UsageWidget.refreshIntent(this@MainActivity))
                Toast.makeText(this@MainActivity, "Salvo", Toast.LENGTH_SHORT).show()
            }
        })
        setContentView(col)
    }
}
