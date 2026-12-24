
package com.example.biochecka16

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.hardware.biometrics.BiometricManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import android.graphics.Color
import android.view.Gravity
import android.graphics.Typeface

class MainActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(10, 10, 10)
        window.navigationBarColor = Color.rgb(10, 10, 10)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 35, 28, 35)
            setBackgroundColor(Color.rgb(10, 10, 10))
        }

        val title = TextView(this).apply {
            text = "BioCheck A16"
            textSize = 30f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Диагностика биометрической системы"
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 15, 0, 35)
        }

        status = TextView(this).apply {
            text = "Нажми кнопку для проверки"
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(10, 25, 10, 35)
        }

        val checkButton = Button(this).apply {
            text = "Проверить отпечаток"
            setOnClickListener {
                checkBiometric()
            }
        }

        val settingsButton = Button(this).apply {
            text = "Открыть настройки отпечатков"
            setOnClickListener {
                openBiometricSettings()
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(status)
        layout.addView(checkButton)
        layout.addView(settingsButton)

        setContentView(layout)
    }

    private fun checkBiometric() {
        val manager =
            getSystemService(BiometricManager::class.java)

        if (manager == null) {
            status.text = "Биометрия недоступна"
            return
        }

        val result = manager.canAuthenticate(
            BiometricManager.BIOMETRIC_STRONG
        )

        status.text = when (result) {
            BiometricManager.BIOMETRIC_SUCCESS ->
                "Биометрия доступна"

            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
                "Датчик не обнаружен"

            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
                "Датчик временно недоступен"

            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                "Нет зарегистрированных отпечатков"

            BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED ->
                "Требуется обновление безопасности"

            BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED ->
                "Биометрия не поддерживается"

            else -> "Ошибка. Код: $result"
        }
    }

    private fun openBiometricSettings() {
        try {
            val intent = Intent(
                Settings.ACTION_BIOMETRIC_ENROLL
            ).apply {
                putExtra(
                    Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED,
                    BiometricManager.BIOMETRIC_STRONG
                )
            }

            startActivity(intent)

        } catch (e: Exception) {
            status.text = "Не удалось открыть настройки"
        }
    }
}
