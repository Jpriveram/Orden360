package edu.ucb.project.auth

import edu.ucb.project.login.domain.model.User
import edu.ucb.project.login.domain.repository.LoginRepository
import edu.ucb.project.login.domain.usecase.LoginUseCase
import edu.ucb.project.login.domain.vo.Email as LoginEmail
import edu.ucb.project.login.domain.vo.Password as LoginPassword
import edu.ucb.project.login.presentation.viewmodel.LoginEffect
import edu.ucb.project.login.presentation.viewmodel.LoginEvent
import edu.ucb.project.login.presentation.viewmodel.LoginViewModel
import edu.ucb.project.register.domain.model.RegisteredUser
import edu.ucb.project.register.domain.repository.RegisterRepository
import edu.ucb.project.register.domain.usecase.RegisterUseCase
import edu.ucb.project.register.domain.vo.Email as RegisterEmail
import edu.ucb.project.register.domain.vo.FullName
import edu.ucb.project.register.domain.vo.Password as RegisterPassword
import edu.ucb.project.register.presentation.state.RegisterEffect
import edu.ucb.project.register.presentation.state.RegisterEvent
import edu.ucb.project.register.presentation.viewmodel.RegisterViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelsTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun invalidLoginShowsErrorWithoutAccessingRepository() = runTest(dispatcher) {
        val repository = TestAuthRepository()
        val model = LoginViewModel(LoginUseCase(repository))

        model.emitEvent(LoginEvent.OnLoginClick)
        runCurrent()

        assertEquals("Ingresa un correo válido.", model.state.value.errorMessage)
        assertEquals(0, repository.loginCalls)
        assertFalse(model.state.value.isLoading)
    }

    @Test
    fun loginShowsLoadingAndIgnoresDuplicateSubmitUntilSuccess() = runTest(dispatcher) {
        val repository = TestAuthRepository()
        val model = LoginViewModel(LoginUseCase(repository))
        model.emitEvent(LoginEvent.OnUsernameChanged(" persona@correo.com "))
        model.emitEvent(LoginEvent.OnPasswordChanged("clave-segura"))

        model.emitEvent(LoginEvent.OnLoginClick)
        model.emitEvent(LoginEvent.OnLoginClick)
        runCurrent()

        assertTrue(model.state.value.isLoading)
        assertEquals(1, repository.loginCalls)
        assertEquals("persona@correo.com", repository.loginEmail)

        val user = User("persona@correo.com", fullName = "Persona de prueba", phone = "+59176543210")
        repository.loginResult.complete(Result.success(user))
        runCurrent()

        assertEquals(LoginEffect.NavigateToHome(user), model.effects.first())
        assertFalse(model.state.value.isLoading)
        assertEquals("", model.state.value.password)
    }

    @Test
    fun backendLoginFailureShowsErrorAndAllowsRetry() = runTest(dispatcher) {
        val repository = TestAuthRepository()
        repository.loginResult.complete(Result.failure(IllegalStateException("backend details")))
        val model = LoginViewModel(LoginUseCase(repository))
        model.emitEvent(LoginEvent.OnUsernameChanged("persona@correo.com"))
        model.emitEvent(LoginEvent.OnPasswordChanged("clave-segura"))

        model.emitEvent(LoginEvent.OnLoginClick)
        runCurrent()

        assertEquals(1, repository.loginCalls)
        assertEquals("No se pudo iniciar sesión. Revisa tus datos e inténtalo de nuevo.", model.state.value.errorMessage)
        assertFalse(model.state.value.isLoading)

        model.emitEvent(LoginEvent.OnLoginClick)
        runCurrent()
        assertEquals(2, repository.loginCalls)
    }

    @Test
    fun invalidPhoneIsRejectedAndValidRegistrationReturnsToLogin() = runTest(dispatcher) {
        val repository = TestAuthRepository()
        val model = RegisterViewModel(RegisterUseCase(repository))
        model.emitEvent(RegisterEvent.OnFullNameChanged(" Carlos Mendoza "))
        model.emitEvent(RegisterEvent.OnEmailChanged("carlos@correo.com "))
        model.emitEvent(RegisterEvent.OnPhoneChanged("123"))
        model.emitEvent(RegisterEvent.OnPasswordChanged("clave-segura"))

        model.emitEvent(RegisterEvent.OnRegisterClick)
        runCurrent()

        assertEquals("Ingresa un número de teléfono válido.", model.state.value.errorMessage)
        assertEquals(null, repository.registerPhone)

        model.emitEvent(RegisterEvent.OnPhoneChanged("+591 7654-3210"))
        model.emitEvent(RegisterEvent.OnRegisterClick)
        runCurrent()

        assertEquals("+59176543210", repository.registerPhone)
        assertEquals("Carlos Mendoza", repository.registerName)
        assertEquals("carlos@correo.com", repository.registerEmail)
        assertEquals(RegisterEffect.NavigateBackToLogin, model.effects.first())
        assertEquals(null, model.state.value.errorMessage)
        assertEquals("", model.state.value.password)
    }

    private class TestAuthRepository : LoginRepository, RegisterRepository {
        val loginResult = CompletableDeferred<Result<User>>()
        var loginCalls = 0
        var loginEmail: String? = null
        var registerPhone: String? = null
        var registerName: String? = null
        var registerEmail: String? = null

        override suspend fun login(username: LoginEmail, password: LoginPassword): Result<User> {
            loginCalls++
            loginEmail = username.value
            return loginResult.await()
        }

        override suspend fun register(
            fullName: FullName,
            email: RegisterEmail,
            password: RegisterPassword,
            phone: String,
        ): Result<RegisteredUser> {
            registerName = fullName.value
            registerEmail = email.value
            registerPhone = phone
            return Result.success(RegisteredUser("test", email.value, fullName.value))
        }
    }
}
