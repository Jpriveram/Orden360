package edu.ucb.project.login.presentation.screen

import edu.ucb.project.auth.domain.emailError
import edu.ucb.project.auth.domain.passwordError
import edu.ucb.project.auth.presentation.AuthField
import edu.ucb.project.auth.presentation.OrdenBackground
import edu.ucb.project.auth.presentation.OrdenGold
import edu.ucb.project.auth.presentation.OrdenNavy
import edu.ucb.project.auth.presentation.OrdenSlate
import edu.ucb.project.auth.presentation.OrdenWordmark
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import org.jetbrains.compose.resources.painterResource
import kotlinfirstproject.shared.generated.resources.Res
import kotlinfirstproject.shared.generated.resources.orden_house_login
import kotlinfirstproject.shared.generated.resources.orden_mail
import kotlinfirstproject.shared.generated.resources.orden_lock
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.ucb.project.login.presentation.viewmodel.LoginEvent
import edu.ucb.project.login.presentation.viewmodel.LoginState

@Composable
internal fun SigninPage(
    state: LoginState,
    onRecovery: () -> Unit = {},
    onRegister: () -> Unit = {},
    onEvent: (LoginEvent) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val emailValidation = emailError(state.username)
    val passwordValidation = passwordError(state.password)
    var showAllErrors by rememberSaveable { mutableStateOf(false) }
    val submit = {
        focusManager.clearFocus()
        showAllErrors = !(emailValidation == null && passwordValidation == null)
        if (!showAllErrors) {
            onEvent(LoginEvent.OnLoginClick)
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(OrdenBackground)) {
        val viewportHeight = maxHeight
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .heightIn(min = viewportHeight).padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Row(
                    modifier = Modifier.padding(vertical = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.size(40.dp)
                            .background(OrdenNavy, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(painterResource(Res.drawable.orden_house_login), null)
                    }
                    OrdenWordmark(OrdenNavy, 20.sp, FontWeight.ExtraBold)
                }

                Text("¡Bienvenido!", color = OrdenNavy, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(6.dp))
                Text("Inicia sesión para explorar los mejores terrenos.", color = OrdenSlate, fontSize = 15.sp)
                Spacer(Modifier.height(24.dp))

                AuthField(
                    label = "Correo Electrónico",
                    placeholder = "ejemplo@correo.com",
                    icon = Res.drawable.orden_mail,
                    value = state.username,
                    validationError = emailValidation,
                    showAllErrors = showAllErrors,
                    onValueChange = { onEvent(LoginEvent.OnUsernameChanged(it)) },
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                )
                Spacer(Modifier.height(16.dp))
                AuthField(
                    label = "Contraseña",
                    placeholder = "••••••••••••",
                    icon = Res.drawable.orden_lock,
                    value = state.password,
                    validationError = passwordValidation,
                    showAllErrors = showAllErrors,
                    onValueChange = { onEvent(LoginEvent.OnPasswordChanged(it)) },
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    showPasswordToggle = true,
                )


                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = submit,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    enabled = !state.isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrdenGold, contentColor = OrdenNavy),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                ) {
                    Text("Iniciar sesión", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                state.errorMessage?.let { message ->
                    Spacer(Modifier.height(12.dp))
                    Text(message, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                }
            }

            Text(
                modifier = Modifier.align(Alignment.CenterHorizontally)
                    .padding(top = 24.dp, bottom = 24.dp)
                    .clickable(role = Role.Button, onClick = onRegister)
                    .padding(vertical = 12.dp),
                text = buildAnnotatedString {
                    append("¿No tienes una cuenta? ")
                    pushStyle(SpanStyle(color = OrdenGold, fontWeight = FontWeight.Bold))
                    append("Crear cuenta")
                    pop()
                },
                color = OrdenSlate,
                fontSize = 14.sp,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 810)
@Composable
fun SigninPagePreview() {
    MaterialTheme {
        SigninPage(state = LoginState(), onEvent = {})
    }
}
