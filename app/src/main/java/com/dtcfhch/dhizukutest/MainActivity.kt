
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

        val rootButton = Button(this).apply {
            text = "Root 权限与系统权限检查"
            setOnClickListener {
                checkRoot()
            }
        }

        layout.addView(status)
        layout.addView(checkButton)
        layout.addView(permissionButton)
        layout.addView(rootButton)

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
            """.trimIndent()

        } catch (e: Exception) {
            status.text =
                "检查异常：${e.javaClass.simpleName}\n${e.message}"
        }
    }

    private fun checkRoot() {
        status.text = "正在检查 Root 和系统权限……"

        Thread {
            try {
                val script = """
                    echo "===== ROOT 身份 ====="
                    id

                    echo "===== Dhizuku 权限记录 ====="
                    dumpsys package com.rosan.dhizuku | grep -i -C 3 UPDATE_DEVICE_MANAGEMENT_RESOURCES

                    echo "===== DhizukuTest 权限记录 ====="
                    dumpsys package com.dtcfhch.dhizukutest | grep -i -C 3 UPDATE_DEVICE_MANAGEMENT_RESOURCES

                    echo "===== 系统权限定义 ====="
                    dumpsys package permissions | grep -i -C 3 UPDATE_DEVICE_MANAGEMENT_RESOURCES
                """.trimIndent()

                val process = ProcessBuilder(
                    "su",
                    "-c",
                    script
                ).redirectErrorStream(true).start()

                val output = process.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                val exitCode = process.waitFor()

                runOnUiThread {
                    status.text = """
                        Root 与系统权限检查

                        执行结果：${if (exitCode == 0) "完成" else "退出代码 $exitCode"}

                        $output
                    """.trimIndent()
                }

            } catch (e: Exception) {
                runOnUiThread {
                    status.text =
                        "Root 检查异常：${e.javaClass.simpleName}\n${e.message}"
                }
            }
        }.start()
    }

    private fun requestDhizukuPermission() {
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

                status.text = "Dhizuku 已经获得授权"
                return
            }

            Dhizuku.requestPermission(
                object : DhizukuRequestPermissionListener() {
                    override fun onRequestPermission(grantResult: Int) {
                        runOnUiThread {
                            if (grantResult == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                status.text = "Dhizuku 授权成功"
                                Toast.makeText(
                                    this@MainActivity,
                                    "授权成功",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                status.text = "Dhizuku 授权未通过"
                            }
                        }
                    }
                }
            )

        } catch (e: Exception) {
            status.text =
                "Dhizuku 授权异常：${e.javaClass.simpleName}\n${e.message}"
        }
    }
}
