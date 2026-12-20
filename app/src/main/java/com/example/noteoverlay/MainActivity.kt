package com.example.noteoverlay

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etStart: EditText
    private lateinit var etEnd: EditText
    private lateinit var etNote: EditText
    private lateinit var tvOverlayStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etStart = findViewById(R.id.etStart)
        etEnd = findViewById(R.id.etEnd)
        etNote = findViewById(R.id.etNote)
        tvOverlayStatus = findViewById(R.id.tvOverlayStatus)

        etStart.setText(Prefs.getStart(this))
        etEnd.setText(Prefs.getEnd(this))
        etNote.setText(Prefs.getNote(this))

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val start = etStart.text.toString().trim()
            val end = etEnd.text.toString().trim()
            val note = etNote.text.toString()
            if (!isValidTime(start) || !isValidTime(end)) {
                Toast.makeText(this, "时间格式应为 HH:mm", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            Prefs.save(this, start, end, note)
            Toast.makeText(this, "已保存", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnOverlayPermission).setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            } else {
                Toast.makeText(this, "悬浮窗权限已授予", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnAccessibility).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        // 引导用户在澎湃 OS 上额外开启“后台弹出界面”等厂商开关
        findViewById<Button>(R.id.btnMiuiGuide).setOnClickListener {
            Toast.makeText(
                this,
                "小米/澎湃 OS 请同时开启：设置 → 应用设置 → 本应用 → 权限管理 → 悬浮窗 / 后台弹出界面",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onResume() {
        super.onResume()
        tvOverlayStatus.text = if (Settings.canDrawOverlays(this)) {
            "悬浮窗权限：已授予"
        } else {
            "悬浮窗权限：未授予（点击下方按钮开启）"
        }
    }

    private fun isValidTime(t: String): Boolean {
        val regex = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")
        return regex.matches(t)
    }
}
