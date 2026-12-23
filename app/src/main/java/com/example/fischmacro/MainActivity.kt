package com.example.fischmacro

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("macro", MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 24)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        root.addView(TextView(this).apply { text = "Fisch Macro"; textSize = 26f })
        root.addView(TextView(this).apply {
            text = "Basic repeat-tap helper. Set the screen position and interval, then use the floating panel over Roblox."
            textSize = 15f
            setPadding(0, 12, 0, 20)
        })
        val xInput = EditText(this).apply { hint = "Tap X coordinate (example: 600)"; inputType = 2; setText(prefs.getInt("x", 600).toString()) }
        val yInput = EditText(this).apply { hint = "Tap Y coordinate (example: 500)"; inputType = 2; setText(prefs.getInt("y", 500).toString()) }
        val intervalInput = EditText(this).apply { hint = "Interval in milliseconds (minimum 500)"; inputType = 2; setText(prefs.getLong("interval", 1200L).toString()) }
        root.addView(xInput); root.addView(yInput); root.addView(intervalInput)
        root.addView(Button(this).apply {
            text = "Save settings"
            setOnClickListener {
                val x = xInput.text.toString().toIntOrNull()
                val y = yInput.text.toString().toIntOrNull()
                val interval = intervalInput.text.toString().toLongOrNull()
                if (x == null || y == null || interval == null || interval < 500) {
                    Toast.makeText(this@MainActivity, "Enter valid coordinates and an interval of at least 500 ms.", Toast.LENGTH_LONG).show()
                } else {
                    prefs.edit().putInt("x", x).putInt("y", y).putLong("interval", interval.coerceAtMost(60000L)).apply()
                    Toast.makeText(this@MainActivity, "Settings saved.", Toast.LENGTH_SHORT).show()
                }
            }
        })
        root.addView(Button(this).apply {
            text = "Allow floating panel"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                } else Toast.makeText(this@MainActivity, "Floating panel permission is already allowed.", Toast.LENGTH_SHORT).show()
            }
        })
        root.addView(Button(this).apply {
            text = "Enable tap accessibility service"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        root.addView(TextView(this).apply {
            text = "After enabling the service, return here and open Roblox. The floating panel has Start and Stop. Stop it before changing apps or settings."
            textSize = 14f
            setPadding(0, 18, 0, 0)
        })
        setContentView(root)
    }
}
