
package com.dtcfhch.dhizukutest

import android.app.Activity
import android.os.Bundle
import android.content.pm.PackageManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.rosan.dhizuku.api.Dhizuku
import com.rosan.dhizuku.api.DhizukuRequestPermissionListener

class MainActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }

        status = TextView(this).apply {
            textSize = 16f
            text = "Dhizuku 兼容性测试\n正在检查..."
        }

        val checkButton = Button(this).apply {
            text = "检查 Dhizuku 状态"
            setOnClickListener {
                checkDhizuku()
            }
        }

        val permissionButton = Button(this).apply {
            text = "申请 Dhizuku 授权"
            setOnClickListener {
                requestDhizukuPermission()
            }
        }

        layout.addView(status)
        layout.addView(checkButton)
        layout.addView(permissionButton)

        setContentView(layout)

        checkDhizuku()
    }

    private fun checkDhizuku() {
        try {
            val initialized = Dhizuku.init(this)
            val available = Dhizuku.isAvailable()
            val granted = Dhizuku.isPermissionGranted()

            status.text = """
                Dhizuku 兼容性测试

                初始化：$initialized
                服务可用：$available
                已获授权：$granted
                API版本：${Dhizuku.getVersionNameOr("未知")}
            """.trimIndent()

        } catch (e: Exception) {
            status.text = "检查异常：${e.javaClass.simpleName}\n${e.message}"
        }
    }

    private fun requestDhizukuPermission() {
        try {
            if (!Dhizuku.init(this)) {
                Toast.makeText(this, "Dhizuku 未连接", Toast.LENGTH_LONG).show()
                return
            }

            if (Dhizuku.isPermissionGranted()) {
                Toast.makeText(this, "已经获得授权", Toast.LENGTH_SHORT).show()
                checkDhizuku()
                return
            }

            Dhizuku.requestPermission(
                object : DhizukuRequestPermissionListener() {
                    override fun onRequestPermission(grantResult: Int) {
                        runOnUiThread {
                            val message =
                                if (grantResult == PackageManager.PERMISSION_GRANTED) {
                                    "Dhizuku 授权成功"
                                } else {
                                    "Dhizuku 授权未通过"
                                }

                            Toast.makeText(
                                this@MainActivity,
                                message,
                                Toast.LENGTH_LONG
                            ).show()

                            checkDhizuku()
                        }
                    }
                }
            )

        } catch (e: Exception) {
            status.text = "授权异常：${e.javaClass.simpleName}\n${e.message}"
        }
    }
}
