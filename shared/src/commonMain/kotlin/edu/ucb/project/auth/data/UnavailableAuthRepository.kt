package edu.ucb.project.auth.data

import edu.ucb.project.auth.domain.AuthUnavailable
import edu.ucb.project.login.domain.model.User
import edu.ucb.project.login.domain.repository.LoginRepository
import edu.ucb.project.login.domain.vo.Email as LoginEmail
import edu.ucb.project.login.domain.vo.Password as LoginPassword
import edu.ucb.project.register.domain.model.RegisteredUser
import edu.ucb.project.register.domain.repository.RegisterRepository
import edu.ucb.project.register.domain.vo.Email as RegisterEmail
import edu.ucb.project.register.domain.vo.FullName
import edu.ucb.project.register.domain.vo.Password as RegisterPassword

internal class UnavailableAuthRepository : LoginRepository, RegisterRepository {
    override suspend fun login(username: LoginEmail, password: LoginPassword): Result<User> =
        Result.failure(AuthUnavailable())

    override suspend fun register(
        fullName: FullName,
        email: RegisterEmail,
        password: RegisterPassword,
        phone: String,
    ): Result<RegisteredUser> = Result.failure(AuthUnavailable())
}
