package edu.ucb.project.register.domain.usecase

import edu.ucb.project.auth.domain.InvalidAuthInput
import edu.ucb.project.auth.domain.emailError
import edu.ucb.project.auth.domain.fullNameError
import edu.ucb.project.auth.domain.normalizePhone
import edu.ucb.project.auth.domain.passwordError
import edu.ucb.project.auth.domain.phoneError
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
        val error = fullNameError(fullName.value)
            ?: emailError(email.value)
            ?: phoneError(phone)
            ?: passwordError(password.value)
        if (error != null) return Result.failure(InvalidAuthInput(error))
        return repository.register(
            FullName(fullName.value.trim()),
            Email(email.value.trim()),
            password,
            normalizePhone(phone),
        )
    }
}
