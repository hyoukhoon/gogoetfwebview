package com.user.gogoetfwebview

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class AppLockManager(context: Context) {

    // 🔒 암호화된 안전한 금고(SharedPreferences) 준비
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM) // 최고 수준의 암호화 알고리즘
        .build()

    private val sharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secret_shared_prefs", // 금고 이름
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    companion object {
        private const val KEY_PIN_CODE = "pin_code"
        // ✨ 추가: 생체인식 사용 여부를 저장할 키값
        private const val KEY_USE_BIOMETRIC = "use_biometric"
    }

    /**
     * 1. 사용자가 입력한 핀코드 4자리 저장하기
     */
    fun savePinCode(pin: String) {
        sharedPreferences.edit().putString(KEY_PIN_CODE, pin).apply()
    }

    /**
     * 2. 저장된 핀코드가 있는지 확인하기 (처음 가입하는 사용자인지 판별용)
     */
    fun isPinCodeSet(): Boolean {
        return !sharedPreferences.getString(KEY_PIN_CODE, null).isNullOrEmpty()
    }

    /**
     * 3. 입력한 번호가 저장된 번호와 일치하는지 검증하기
     */
    fun checkPinCode(inputPin: String): Boolean {
        val savedPin = sharedPreferences.getString(KEY_PIN_CODE, null)
        return savedPin == inputPin
    }

    /**
     * 4. 사용자가 지문 인식을 쓰겠다고 체크했는지 설정 저장하기
     */
    fun setBiometricEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean(KEY_USE_BIOMETRIC, enabled).apply()
    }

    /**
     * 5. 이 사용자가 지문 인식을 켜놓은 상태인지 확인하기
     */
    fun isBiometricEnabled(): Boolean {
        return sharedPreferences.getBoolean(KEY_USE_BIOMETRIC, false)
    }
}