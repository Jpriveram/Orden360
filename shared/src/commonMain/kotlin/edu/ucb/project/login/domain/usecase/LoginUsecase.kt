package edu.ucb.project.login.domain.usecase

import edu.ucb.project.auth.domain.InvalidAuthInput
import edu.ucb.project.auth.domain.isValidEmail
import edu.ucb.project.login.domain.model.User
import edu.ucb.project.login.domain.repository.LoginRepository
import edu.ucb.project.login.domain.vo.Email
import edu.ucb.project.login.domain.vo.Password

class LoginUseCase(private val repository: LoginRepository) {
    suspend operator fun invoke(username: Email, password: Password): Result<User> {
        if (!isValidEmail(username.value)) {
            return Result.failure(InvalidAuthInput("Ingresa un correo válido."))
        }
        if (password.value.isBlank()) {
            return Result.failure(InvalidAuthInput("Ingresa tu contraseña."))
        }
        return repository.login(Email(username.value.trim()), password)
    }
}
