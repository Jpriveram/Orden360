package edu.ucb.project.login.domain.usecase

import edu.ucb.project.auth.domain.InvalidAuthInput
import edu.ucb.project.auth.domain.emailError
import edu.ucb.project.auth.domain.passwordError
import edu.ucb.project.login.domain.model.User
import edu.ucb.project.login.domain.repository.LoginRepository
import edu.ucb.project.login.domain.vo.Email
import edu.ucb.project.login.domain.vo.Password

class LoginUseCase(private val repository: LoginRepository) {
    suspend operator fun invoke(username: Email, password: Password): Result<User> {
        val error = emailError(username.value) ?: passwordError(password.value)
        if (error != null) return Result.failure(InvalidAuthInput(error))
        return repository.login(Email(username.value.trim()), password)
    }
}
