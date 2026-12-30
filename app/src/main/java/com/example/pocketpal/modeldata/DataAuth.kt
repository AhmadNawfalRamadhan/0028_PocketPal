package com.example.pocketpal.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataUser(
    val id: Int,
    val username: String,
    val email: String,
    val role: String,
    val coins: Int = 0
)

@Serializable
data class DataLogin(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    val user: DataUser
)

@Serializable
data class DataToken(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class RequestLogin(
    val identifier: String,
    val password: String
)

@Serializable
data class RequestRegister(
    val username: String,
    val email: String,
    val password: String,
    @SerialName("confirm_password") val confirmPassword: String
)

@Serializable
data class RequestRefresh(
    @SerialName("refresh_token") val refreshToken: String
)