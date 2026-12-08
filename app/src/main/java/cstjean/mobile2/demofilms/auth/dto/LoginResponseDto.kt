package cstjean.mobile2.demofilms.auth.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponseDto(
    val accessToken: String
)
