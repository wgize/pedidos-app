package com.wendel.pedidos.data.remote.api

import com.wendel.pedidos.data.remote.dto.AuthResponseDto
import com.wendel.pedidos.data.remote.dto.LoginRequestDto
import com.wendel.pedidos.data.remote.dto.RefreshRequestDto
import com.wendel.pedidos.data.remote.dto.RegisterRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): AuthResponseDto

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshRequestDto): AuthResponseDto
}
