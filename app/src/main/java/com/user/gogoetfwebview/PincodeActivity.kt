package com.user.gogoetfwebview

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import java.util.concurrent.Executor

class PinCodeActivity : AppCompatActivity() {

    private lateinit var lockManager: AppLockManager
    private val inputPin = StringBuilder()
    private lateinit var tvTitle: TextView
    private lateinit var tvDotIndicator: TextView
    private lateinit var cbUseBiometric: CheckBox // ✨ 체크박스 변수 추가

    // 생체 인증용 부품
    private lateinit var executor: Executor
    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pin_code)

        lockManager = AppLockManager(this)
        tvTitle = findViewById(R.id.tv_title)
        tvDotIndicator = findViewById(R.id.tv_dot_indicator)
        cbUseBiometric = findViewById(R.id.cb_use_biometric) // ✨ 체크박스 연결

        // 1. 화면 문구 초기화 및 지문 팝업 분기
        if (lockManager.isPinCodeSet()) {
            tvTitle.text = "핀코드 6자리를 입력해 주세요"

            // ✨ 금고를 열어봐서 이전에 "생체인식 사용"을 체크했던 유저라면 지문 인식 팝업을 즉시 실행
            if (lockManager.isBiometricEnabled()) {
                cbUseBiometric.isChecked = true // 체크박스도 켜진 상태로 보여줌
                setupBiometric()
                biometricPrompt.authenticate(promptInfo)
            }
        } else {
            tvTitle.text = "사용할 핀코드 6자리를 등록해 주세요"
        }

        // 숫자 버튼 리스너 연결
        val buttonIds = listOf(
            R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
            R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9
        )
        buttonIds.forEach { id ->
            findViewById<Button>(id).setOnClickListener { view ->
                val number = (view as Button).text.toString()
                appendNumber(number)
            }
        }

        // 지우기 버튼 리스너 연결
        findViewById<Button>(R.id.btn_clear).setOnClickListener {
            deleteNumber()
        }
    }

    /**
     * 🔒 지문 인식 팝업 설정 및 결과 처리
     */
    private fun setupBiometric() {
        executor = ContextCompat.getMainExecutor(this)

        biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    Toast.makeText(applicationContext, "지문 인증 성공", Toast.LENGTH_SHORT).show()
                    moveToMain()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    // 취소하거나 에러 나면 팝업만 닫고 핀코드 수동 입력을 기다림
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    Toast.makeText(applicationContext, "지문이 일치하지 않습니다.", Toast.LENGTH_SHORT).show()
                }
            })

        promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("생체 인증")
            .setSubtitle("지문 센서에 손가락을 대주세요")
            .setNegativeButtonText("핀코드 입력")
            .build()
    }

    private fun appendNumber(num: String) {
        if (inputPin.length < 6) {
            inputPin.append(num)
            updateDotIndicator()
        }

        if (inputPin.length == 6) {
            val pin = inputPin.toString()

            if (!lockManager.isPinCodeSet()) {
                // [처음 등록할 때] 핀코드 저장하면서 체크박스 상태도 함께 금고에 보관
                lockManager.savePinCode(pin)
                lockManager.setBiometricEnabled(cbUseBiometric.isChecked)

                Toast.makeText(this, "핀코드가 성공적으로 등록되었습니다.", Toast.LENGTH_SHORT).show()
                moveToMain()
            } else {
                // [기존 유저 인증할 때] 핀코드가 맞다면 체크박스 상태를 최신화하여 금고에 갱신
                if (lockManager.checkPinCode(pin)) {
                    lockManager.setBiometricEnabled(cbUseBiometric.isChecked)
                    moveToMain()
                } else {
                    Toast.makeText(this, "핀코드가 일치하지 않습니다.", Toast.LENGTH_SHORT).show()
                    inputPin.clear()
                    updateDotIndicator()
                }
            }
        }
    }

    private fun deleteNumber() {
        if (inputPin.isNotEmpty()) {
            inputPin.deleteCharAt(inputPin.length - 1)
            updateDotIndicator()
        }
    }

    private fun updateDotIndicator() {
        val dots = StringBuilder()
        for (i in 0 until 6) {
            if (i < inputPin.length) {
                dots.append("●  ")
            } else {
                dots.append("○  ")
            }
        }
        tvDotIndicator.text = dots.toString().trim()
    }

    private fun moveToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}