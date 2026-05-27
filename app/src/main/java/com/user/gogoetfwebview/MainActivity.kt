package com.user.gogoetfwebview // ⚠️ 본인의 원래 패키지명 그대로 유지하세요!

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 1. R.layout 으로 교정 완료!
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)

        // API 35 대응: 시스템 바 두께만큼 웹뷰의 마진(Margin)을 강제로 떨어뜨리기
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(webView) { v, windowInsets ->
            val insets = windowInsets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())

            val params = v.layoutParams as androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
            params.setMargins(insets.left, insets.top, insets.right, insets.bottom)
            v.layoutParams = params

            windowInsets
        }

        // 웹뷰 설정
        webView.settings.apply {
            javaScriptEnabled = true      // 자바스크립트 허용
            domStorageEnabled = true       // 로컬 스토리지 허용 (로그인 유지)
            allowContentAccess = true
            allowFileAccess = true

            // ✨ 글자 크기 정상화를 위한 배율 조정 코드 3줄 추가
            useWideViewPort = true       // 웹사이트의 meta 태그(viewport)를 인식하도록 설정
            loadWithOverviewMode = true   // 페이지가 화면보다 크다면 화면 크기에 맞게 축소
            textZoom = 100               // 시스템 글자 크기 변경에 영향받지 않고 100% 기본 크기로 강제 고정

            // ✨ 웹뷰 로그인 상태(쿠키) 유지를 위한 쿠키 매니저 설정
            val cookieManager = android.webkit.CookieManager.getInstance()
            cookieManager.setAcceptCookie(true)
            cookieManager.setAcceptThirdPartyCookies(webView, true) // 서드파티 쿠키 허용 (필요시)

            // 앱이 꺼지더라도 쿠키를 기기에 강제로 물리적으로 저장하도록 동기화 트리거
            cookieManager.flush()
        }

        //webView.webViewClient = WebViewClient()
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)

                // 웹페이지 로딩이 끝나면 안전하게 FCM 토큰을 웹(라라벨)으로 던집니다.
                getFcmToken()
            }
        }

        // 💡 여기에 본인의 실제 웹사이트 주소를 넣으세요!
        //webView.loadUrl("https://www.gogoetf.com")
        // ✨ 빌드 버전(Flavor)에 따라 자동으로 접속할 서버 주소 분기
        val serverUrl = if (BuildConfig.FLAVOR == "dev") {
            "https://www.chukppa.com"  // 💻 내 개발(테스트) 서버 주소
        } else {
            "https://www.gogoetf.com"      // 🚀 실제 가동 중인 운영 서버 주소
        }

        // 최종적으로 결정된 주소를 웹뷰에 로드합니다.
        webView.loadUrl(serverUrl)

        // 2. 최신 안드로이드 방식의 뒤로가기 버튼 처리 적용!
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack() // 웹페이지 뒤로가기
                } else {
                    isEnabled = false // 콜백 비활성화 후 앱 종료
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        // 예시: 로그인 성공 후 받아온 유저 이메일 (실제 앱 로그인 로직의 이메일 변수를 넣으시면 됩니다)
        val userEmail = "escrito@gmail.com"

        // 1. FCM 토큰 가져오기
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM_TEST", "FCM 토큰 가져오기 실패", task.exception)
                return@addOnCompleteListener
            }

            val token = task.result
            Log.d("FCM_TEST", "내 디바이스 토큰: $token")

            // 2. 토큰을 성공적으로 가져왔다면 라라벨 서버로 전송
            //sendTokenToServer(userEmail, token)
        }

        getFcmToken()
    }

    private fun getFcmToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM_DEBUG", "FCM 토큰 발급 실패", task.exception)
                return@addOnCompleteListener
            }

            // 발급 성공한 토큰
            val token = task.result
            Log.d("FCM_DEBUG", "발급된 FCM 토큰: $token")

            // [추가] 웹뷰가 살아있다면, 라라벨 웹사이트의 자바스크립트 함수를 실행합니다.
            // 여기 나오는 'setFcmToken'은 조금 이따가 라라벨에 만들 자바스크립트 함수 이름입니다.
            runOnUiThread {
                webView.evaluateJavascript("javascript:window.setFcmToken('$token');", null)
            }
        }
    }

    // 라라벨 서버로 이메일과 토큰을 전송하는 함수
    private fun sendTokenToServer(email: String, token: String) {
        // ⚠️ 본인의 라라벨 서버 주소로 변경해 주세요 (로컬 에뮬레이터라면 10.0.2.2 사용)
        // 뒤에 꼭 슬래시(/)로 끝나야 합니다.
        val baseUrl = "https://www.gogoetf.com/"

        // Retrofit 빌드
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)
//        val requestData = TokenRequest(email, token)

        // 변경: 객체를 만들지 않고 값을 각각 직접 넘겨줍니다.
        apiService.updateFcmToken(email, token).enqueue(object : Callback<TokenResponse> {
            override fun onResponse(call: Call<TokenResponse>, response: Response<TokenResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()
                    if (result!!.success) {
                        Log.d("SERVER_FCM", "서버 저장 성공: ${result.message}")
                    } else {
                        Log.e("SERVER_FCM", "서버 로직 실패: ${result.message}")
                    }
                } else {
                    Log.e("SERVER_FCM", "통신 실패 오류 코드: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<TokenResponse>, t: Throwable) {
                Log.e("SERVER_FCM", "네트워크 통신 에러: ${t.message}")
            }
        })
    }

    override fun onPause() {
        super.onPause()
        // 앱이 화면에서 가려지거나 꺼질 때 로그인 쿠키 상태를 디스크에 즉시 동기화
        android.webkit.CookieManager.getInstance().flush()
    }

}