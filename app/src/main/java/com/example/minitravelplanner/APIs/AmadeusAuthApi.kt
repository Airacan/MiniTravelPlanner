package com.example.minitravelplanner.APIs

import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface AmadeusAuthApi {
    @FormUrlEncoded
    @POST("v1/security/oauth2/token")
    suspend fun getToken(
        @Field("grant_type") grantType: String = "client_credentials",
        @Field("client_id") clientId: String,
        @Field("client_secret") clientSecret: String
    ): AuthResponse
}
data class AuthResponse(
    val access_token: String,
    val token_type: String,
    val expires_in: Int // seconds
)
