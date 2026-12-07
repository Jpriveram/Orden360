package edu.ucb.project

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthFlowTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun opensLoginAfterSplashAndValidatesTheForm() {
        waitForLogin()

        compose.onNodeWithText("Iniciar sesión").performScrollTo().performClick()
        compose.onNodeWithText("Ingresa un correo válido.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun opensRegistrationValidatesItAndReturnsToLogin() {
        waitForLogin()

        compose.onNodeWithText("Crear cuenta", substring = true).performScrollTo().performClick()
        compose.onNodeWithText("Crea tu cuenta").assertIsDisplayed()
        compose.onNodeWithText("Registrarse").performScrollTo().performClick()
        compose.onNodeWithText("Ingresa tu nombre completo.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Inicia sesión", substring = true).performScrollTo().performClick()
        compose.onNodeWithText("¡Bienvenido!").assertIsDisplayed()
    }

    @Test
    fun emailErrorUpdatesWhileEditingWithoutSubmitting() {
        waitForLogin()

        val email = compose.onNodeWithContentDescription("Correo Electrónico")
        email.performTextInput("carlos")
        compose.onNodeWithText("Ingresa un correo válido.").assertIsDisplayed()

        email.performTextClearance()
        email.performTextInput("carlos@example.com")
        compose.onNodeWithText("Ingresa un correo válido.").assertDoesNotExist()
    }

    @Test
    fun registrationToolbarReturnsToLogin() {
        waitForLogin()

        compose.onNodeWithText("Crear cuenta", substring = true).performScrollTo().performClick()
        compose.onNodeWithContentDescription("Volver al inicio de sesión").performClick()
        compose.onNodeWithText("¡Bienvenido!").assertIsDisplayed()
    }

    private fun waitForLogin() {
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodesWithText("¡Bienvenido!").fetchSemanticsNodes().isNotEmpty()
        }
    }
}
