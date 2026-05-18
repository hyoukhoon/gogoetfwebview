package com.user.gogoetfwebview // ⚠️ 본인의 원래 패키지명 그대로 유지하세요!

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity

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

        webView.webViewClient = WebViewClient()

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
    }

    override fun onPause() {
        super.onPause()
        // 앱이 화면에서 가려지거나 꺼질 때 로그인 쿠키 상태를 디스크에 즉시 동기화
        android.webkit.CookieManager.getInstance().flush()
    }

}