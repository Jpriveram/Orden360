package edu.ucb.project.auth

import edu.ucb.project.auth.data.repository.MockApiAuthRepository
import edu.ucb.project.auth.data.service.AuthApiService
import edu.ucb.project.auth.domain.EmailAlreadyRegistered
import edu.ucb.project.auth.domain.InvalidCredentials
import edu.ucb.project.core.network.ApiConfig
import edu.ucb.project.core.network.crearHttpClient
import edu.ucb.project.login.domain.vo.Email as LoginEmail
import edu.ucb.project.login.domain.vo.Password as LoginPassword
import edu.ucb.project.register.domain.vo.Email as RegisterEmail
import edu.ucb.project.register.domain.vo.FullName
import edu.ucb.project.register.domain.vo.Password as RegisterPassword
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class MockApiAuthRepositoryTest {
    private val headers = headersOf(HttpHeaders.ContentType, "application/json")
    private val email = "demo+orden@example.com"
    private val password = "clave-simulada"
    private val phone = "+59176543210"
    private val fullName = "Usuario de prueba"
    private val userJson = """
        {"id":"7","fullName":"$fullName","email":"$email","password":"$password","phone":"$phone"}
    """.trimIndent()
    private val similarUserJson = userJson.replace(email, "other-$email")

    @Test
    fun loginUsesExactEmailAndReturnsUserWithoutToken() = runTest {
        val engine = MockEngine { request ->
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("${ApiConfig.AUTH_BASE_URL}usuarios", request.url.toString().substringBefore('?'))
            assertEquals(email, request.url.parameters["email"])
            respond("[$similarUserJson,$userJson]", HttpStatusCode.OK, headers)
        }
        withClient(engine) { client ->
            val user = MockApiAuthRepository(AuthApiService(client))
                .login(LoginEmail(email), LoginPassword(password)).getOrThrow()
            assertEquals(email, user.username)
            assertEquals(fullName, user.fullName)
            assertEquals(phone, user.phone)
            assertNull(user.token)
        }
    }

    @Test
    fun similarEmailAndWrongPasswordAreRejected() = runTest {
        val engine = MockEngine { respond("[$similarUserJson,$userJson]", HttpStatusCode.OK, headers) }
        withClient(engine) { client ->
            val repository = MockApiAuthRepository(AuthApiService(client))
            assertIs<InvalidCredentials>(
                repository.login(LoginEmail("orden@example.com"), LoginPassword(password)).exceptionOrNull(),
            )
            assertIs<InvalidCredentials>(
                repository.login(LoginEmail(email), LoginPassword("incorrecta")).exceptionOrNull(),
            )
        }
    }

    @Test
    fun loginDistinguishesMissingUserFromServerFailure() = runTest {
        val engine = MockEngine { request ->
            val status = if (request.url.parameters["email"] == email) {
                HttpStatusCode.NotFound
            } else {
                HttpStatusCode.InternalServerError
            }
            respond("Error", status)
        }
        withClient(engine) { client ->
            val repository = MockApiAuthRepository(AuthApiService(client))
            assertIs<InvalidCredentials>(
                repository.login(LoginEmail(email), LoginPassword(password)).exceptionOrNull(),
            )
            assertIs<ServerResponseException>(
                repository.login(LoginEmail("other@example.com"), LoginPassword(password)).exceptionOrNull(),
            )
        }
    }

    @Test
    fun registrationPostsOnlyExpectedFieldsAfterMissingUser() = runTest {
        val engine = MockEngine { request ->
            if (request.method == HttpMethod.Get) {
                respond("Not found", HttpStatusCode.NotFound)
            } else {
                assertEquals(HttpMethod.Post, request.method)
                val json = Json.parseToJsonElement(request.body.toByteArray().decodeToString()).jsonObject
                assertEquals(
                    mapOf("fullName" to fullName, "email" to email, "password" to password, "phone" to phone),
                    json.mapValues { it.value.jsonPrimitive.content },
                )
                respond(userJson, HttpStatusCode.Created, headers)
            }
        }
        withClient(engine) { client ->
            val user = MockApiAuthRepository(AuthApiService(client))
                .register(FullName(fullName), RegisterEmail(email), RegisterPassword(password), phone)
                .getOrThrow()
            assertEquals("7", user.id)
            assertEquals(email, user.email)
            assertEquals(fullName, user.fullName)
            assertEquals(listOf(HttpMethod.Get, HttpMethod.Post), engine.requestHistory.map { it.method })
        }
    }

    @Test
    fun existingEmailPreventsPost() = runTest {
        val engine = MockEngine { request ->
            assertEquals(HttpMethod.Get, request.method)
            respond("[$userJson]", HttpStatusCode.OK, headers)
        }
        withClient(engine) { client ->
            val result = MockApiAuthRepository(AuthApiService(client))
                .register(FullName(fullName), RegisterEmail(email), RegisterPassword(password), phone)
            assertIs<EmailAlreadyRegistered>(result.exceptionOrNull())
            assertEquals(1, engine.requestHistory.size)
        }
    }

    private suspend fun withClient(engine: MockEngine, test: suspend (HttpClient) -> Unit) {
        val client = crearHttpClient(engine)
        try {
            test(client)
        } finally {
            client.close()
        }
    }
}
