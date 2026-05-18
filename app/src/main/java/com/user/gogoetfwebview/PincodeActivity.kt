package com.user.gogoetfwebview

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PinCodeActivity : AppCompatActivity() {

    private lateinit var lockManager: AppLockManager
    private val inputPin = StringBuilder() // 입력 중인 번호를 담을 그릇
    private lateinit var tvTitle: TextView
    private lateinit var tvDotIndicator: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pin_code)

        lockManager = AppLockManager(this)
        tvTitle = findViewById(R.id.tv_title)
        tvDotIndicator = findViewById(R.id.tv_dot_indicator)

        // 이미 등록된 핀코드가 있다면 '인증 모드', 없다면 '설정 모드'로 타이틀 분기
        if (lockManager.isPinCodeSet()) {
            tvTitle.text = "핀코드 6자리를 입력해 주세요"
        } else {
            tvTitle.text = "사용할 핀코드 6자리를 등록해 주세요"
        }

        // 숫자 버튼들 리스너 연결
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

        // 지우기 버튼 설정
        findViewById<Button>(R.id.btn_clear).setOnClickListener {
            deleteNumber()
        }
    }

    // 숫자를 누를 때 실행되는 로직
    private fun appendNumber(num: String) {
        if (inputPin.length < 6) {
            inputPin.append(num)
            updateDotIndicator()
        }

        // ✨ 6자리가 꽉 차면 자동으로 검증 모드 작동
        if (inputPin.length == 6) {
            val pin = inputPin.toString()

            if (!lockManager.isPinCodeSet()) {
                // 1. 처음 등록하는 사용자인 경우 ➡️ 기기 금고에 저장
                lockManager.savePinCode(pin)
                Toast.makeText(this, "핀코드가 성공적으로 등록되었습니다.", Toast.LENGTH_SHORT).show()
                moveToMain()
            } else {
                // 2. 기존 사용자인 경우 ➡️ 금고 번호와 대조
                if (lockManager.checkPinCode(pin)) {
                    moveToMain() // 일치하면 잠금 풀고 웹뷰 화면으로 진입
                } else {
                    // 틀렸을 경우 리셋 처리
                    Toast.makeText(this, "핀코드가 일치하지 않습니다.", Toast.LENGTH_SHORT).show()
                    inputPin.clear()
                    updateDotIndicator()
                }
            }
        }
    }

    // 지우기 버튼 눌렀을 때 로직
    private fun deleteNumber() {
        if (inputPin.isNotEmpty()) {
            inputPin.deleteCharAt(inputPin.length - 1)
            updateDotIndicator()
        }
    }

    // 입력된 글자 수만큼 동그라미 색깔 바꾸기 (○ ➡️ ●)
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

    // 잠금 성공 후 메인 웹뷰 화면으로 이동하는 함수
    private fun moveToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish() // 핀코드 화면은 메모리에서 완전히 파괴 (뒤로가기 방지)
    }
}