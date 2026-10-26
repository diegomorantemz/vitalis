package com.vitalis.mobile.data.api

import com.vitalis.model.ClinicalEvent
import com.vitalis.model.CreateSessionRequest
import com.vitalis.model.CurrentUser
import com.vitalis.model.FinishSessionRequest
import com.vitalis.model.LoginRequest
import com.vitalis.model.Session
import com.vitalis.model.SessionDetail
import com.vitalis.model.TokenResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface VitalisApi {

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): TokenResponse

    @GET("api/v1/auth/me")
    suspend fun me(): CurrentUser

    @GET("api/v1/sessions")
    suspend fun sessions(): List<Session>

    @GET("api/v1/sessions/{id}")
    suspend fun sessionDetail(@Path("id") id: String): SessionDetail

    @POST("api/v1/sessions")
    suspend fun createSession(@Body request: CreateSessionRequest): Session

    @POST("api/v1/sessions/{id}/finish")
    suspend fun finishSession(@Path("id") id: String, @Body request: FinishSessionRequest): Session

    @POST("api/v1/sessions/{id}/events")
    suspend fun postEvent(@Path("id") id: String, @Body event: ClinicalEvent): ClinicalEvent
}
