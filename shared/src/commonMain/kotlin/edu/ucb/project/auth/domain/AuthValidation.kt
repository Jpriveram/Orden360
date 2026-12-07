package edu.ucb.project.auth.domain

private val emailPattern = Regex("""[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9-]+(?:\.[A-Za-z0-9-]+)+""")
private val phonePattern = Regex("""\+?[0-9]{8,15}""")

internal fun isValidEmail(value: String): Boolean = emailPattern.matches(value.trim())

internal fun normalizePhone(value: String): String =
    value.filterNot { it.isWhitespace() || it in "()-" }

internal fun isValidPhone(value: String): Boolean = phonePattern.matches(normalizePhone(value))

internal fun emailError(value: String): String? =
    if (isValidEmail(value)) null else "Ingresa un correo válido."

internal fun phoneError(value: String): String? =
    if (isValidPhone(value)) null else "Ingresa un número de teléfono válido."

internal fun fullNameError(value: String): String? =
    if (value.isBlank()) "Ingresa tu nombre completo." else null

internal fun passwordError(value: String): String? =
    if (value.isBlank()) "Ingresa tu contraseña." else null

internal class InvalidAuthInput(message: String) : IllegalArgumentException(message)
internal class InvalidCredentials : IllegalArgumentException()
internal class EmailAlreadyRegistered : IllegalArgumentException()
