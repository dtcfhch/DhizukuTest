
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
            text = "Dhizuku 兼容性测试"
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

            if (!initialized) {
                status.text = """
                    Dhizuku 兼容性测试

                    初始化：失败
                    请检查 Dhizuku 是否正常运行
                """.trimIndent()
                return
            }

            val granted = Dhizuku.isPermissionGranted()

            val ownerComponent = Dhizuku.getOwnerComponent()
            val ownerPackage = ownerComponent.packageName

            val ownerPermissionGranted =
                packageManager.checkPermission(
                    "android.permission.UPDATE_DEVICE_MANAGEMENT_RESOURCES",
                    ownerPackage
                ) == PackageManager.PERMISSION_GRANTED

            val appPermissionGranted =
                checkSelfPermission(
                    "android.permission.UPDATE_DEVICE_MANAGEMENT_RESOURCES"
                ) == PackageManager.PERMISSION_GRANTED

            val serverVersionCode =
                Dhizuku.getVersionCodeOr(0)

            val serverVersionName =
                Dhizuku.getVersionNameOr("未知")

            status.text = """
                Dhizuku 兼容性测试

                初始化：成功
                服务连接：成功
                Dhizuku 授权：${if (granted) "已授权" else "未授权"}

                Device Owner：
                $ownerPackage

                Device Owner 应用权限：
                ${if (ownerPermissionGranted) "已获得" else "未获得"}

                DhizukuTest 自身权限：
                ${if (appPermissionGranted) "已获得" else "未获得"}

                服务端协议版本：
                $serverVersionCode

                服务端 API 版本：
                $serverVersionName
            """.trimIndent()

        } catch (e: Exception) {
            status.text =
                "检查异常：${e.javaClass.simpleName}\n${e.message}"
        }
    }

    private fun requestDhizukuPermission() {
        try {
            if (!Dhizuku.init(this)) {
                status.text = "Dhizuku 初始化失败"
                return
            }

            if (Dhizuku.isPermissionGranted()) {
                Toast.makeText(
                    this,
                    "已经获得授权",
                    Toast.LENGTH_SHORT
                ).show()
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
            status.text =
                "授权异常：${e.javaClass.simpleName}\n${e.message}"
        }
    }
}
