package com.user.gogoetfwebview

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    // 라라벨에 만든 API 주소 매핑
    @POST("api/user/fcm-token")
    fun updateFcmToken(
        // @Body 대신 @Query를 사용하면 포스트맨 Params처럼 주소 뒤에 데이터가 붙습니다.
        @Query("email") email: String,
        @Query("fcm_token") fcmToken: String
    ): Call<TokenResponse>
}