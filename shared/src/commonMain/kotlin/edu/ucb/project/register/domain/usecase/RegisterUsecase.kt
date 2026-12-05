package edu.ucb.project.register.domain.usecase

import edu.ucb.project.auth.domain.InvalidAuthInput
import edu.ucb.project.auth.domain.isValidEmail
import edu.ucb.project.auth.domain.isValidPhone
import edu.ucb.project.auth.domain.normalizePhone
import edu.ucb.project.register.domain.model.RegisteredUser
import edu.ucb.project.register.domain.repository.RegisterRepository
import edu.ucb.project.register.domain.vo.Email
import edu.ucb.project.register.domain.vo.FullName
import edu.ucb.project.register.domain.vo.Password

class RegisterUseCase(private val repository: RegisterRepository) {
    suspend operator fun invoke(
        fullName: FullName,
        email: Email,
        password: Password,
        phone: String,
    ): Result<RegisteredUser> {
        val error = when {
            fullName.value.isBlank() -> "Ingresa tu nombre completo."
            !isValidEmail(email.value) -> "Ingresa un correo válido."
            !isValidPhone(phone) -> "Ingresa un número de teléfono válido."
            password.value.isBlank() -> "Ingresa tu contraseña."
            else -> null
        }
        if (error != null) return Result.failure(InvalidAuthInput(error))
        return repository.register(
            FullName(fullName.value.trim()),
            Email(email.value.trim()),
            password,
            normalizePhone(phone),
        )
    }
}
