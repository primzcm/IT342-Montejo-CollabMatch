package edu.cit.montejo.collabmatch.mobile.shared.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface CollabMatchApi {
    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiEnvelope<AuthPayload>>

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiEnvelope<AuthPayload>>

    @POST("api/v1/auth/logout")
    suspend fun logout(@Body request: LogoutRequest): Response<ApiEnvelope<Unit>>

    @GET("api/v1/user/me")
    suspend fun getMe(): Response<ApiEnvelope<UserDto>>
}

