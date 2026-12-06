package edu.ucb.project.auth.data.service

import edu.ucb.project.auth.data.dto.AuthUserDto
import edu.ucb.project.auth.data.dto.RegisterUserDto
import edu.ucb.project.core.network.ApiConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType

internal class AuthApiService(private val client: HttpClient) {
    private val usersUrl = "${ApiConfig.AUTH_BASE_URL}usuarios"

    suspend fun findByEmail(email: String): AuthUserDto? {
        val matches = try {
            client.get(usersUrl) { parameter("email", email) }.body<List<AuthUserDto>>()
        } catch (error: ClientRequestException) {
            if (error.response.status == HttpStatusCode.NotFound) return null
            throw error
        }
        return matches.firstOrNull { it.email == email }
    }

    suspend fun register(user: RegisterUserDto): AuthUserDto =
        client.post(usersUrl) {
            contentType(ContentType.Application.Json)
            setBody(user)
        }.body()
}
