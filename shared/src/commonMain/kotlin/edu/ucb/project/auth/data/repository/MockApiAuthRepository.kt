package edu.ucb.project.auth.data.repository

import edu.ucb.project.auth.data.dto.RegisterUserDto
import edu.ucb.project.auth.data.service.AuthApiService
import edu.ucb.project.auth.domain.EmailAlreadyRegistered
import edu.ucb.project.auth.domain.InvalidCredentials
import edu.ucb.project.login.domain.model.User
import edu.ucb.project.login.domain.repository.LoginRepository
import edu.ucb.project.login.domain.vo.Email as LoginEmail
import edu.ucb.project.login.domain.vo.Password as LoginPassword
import edu.ucb.project.register.domain.model.RegisteredUser
import edu.ucb.project.register.domain.repository.RegisterRepository
import edu.ucb.project.register.domain.vo.Email as RegisterEmail
import edu.ucb.project.register.domain.vo.FullName
import edu.ucb.project.register.domain.vo.Password as RegisterPassword
import kotlinx.coroutines.CancellationException

// This adapter is for the demonstration account service.
internal class MockApiAuthRepository(private val api: AuthApiService) : LoginRepository, RegisterRepository {
    override suspend fun login(username: LoginEmail, password: LoginPassword): Result<User> = authResult {
        val user = api.findByEmail(username.value)
        if (user == null || user.password != password.value) throw InvalidCredentials()
        User(username = user.email, fullName = user.fullName, phone = user.phone)
    }

    override suspend fun register(
        fullName: FullName,
        email: RegisterEmail,
        password: RegisterPassword,
        phone: String,
    ): Result<RegisteredUser> = authResult {
        if (api.findByEmail(email.value) != null) throw EmailAlreadyRegistered()
        val created = api.register(RegisterUserDto(fullName.value, email.value, password.value, phone))
        RegisteredUser(id = created.id, email = created.email, fullName = created.fullName)
    }

    private inline fun <T> authResult(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        Result.failure(error)
    }
}
