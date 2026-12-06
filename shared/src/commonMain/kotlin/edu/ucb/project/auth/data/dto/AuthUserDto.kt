package edu.ucb.project.auth.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal class RegisterUserDto(
    val fullName: String,
    val email: String,
    val password: String,
    val phone: String,
)

@Serializable
internal class AuthUserDto(
    val id: String,
    val fullName: String,
    val email: String,
    val password: String,
    val phone: String = "",
)
