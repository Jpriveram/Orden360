package edu.ucb.project.auth.domain

private val emailPattern = Regex("""[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9-]+(?:\.[A-Za-z0-9-]+)+""")
private val phonePattern = Regex("""\+?[0-9]{8,15}""")

internal fun isValidEmail(value: String): Boolean = emailPattern.matches(value.trim())

internal fun normalizePhone(value: String): String =
    value.filterNot { it.isWhitespace() || it in "()-" }

internal fun isValidPhone(value: String): Boolean = phonePattern.matches(normalizePhone(value))

internal class InvalidAuthInput(message: String) : IllegalArgumentException(message)
internal class InvalidCredentials : IllegalArgumentException()
internal class EmailAlreadyRegistered : IllegalArgumentException()
