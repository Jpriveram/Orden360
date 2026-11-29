package edu.ucb.project

import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.ucb.project.register.presentation.state.RegisterEvent
import edu.ucb.project.register.presentation.state.RegisterState

@Composable
internal fun RegisterDemo(onBack: () -> Unit) {
    var state by remember { mutableStateOf(RegisterState()) }
    var validated by remember { mutableStateOf(false) }

    RegisterPage(state, validated) { event ->
        validated = false
        when (event) {
            is RegisterEvent.OnFullNameChanged -> state = state.copy(fullName = event.value, errorMessage = null)
            is RegisterEvent.OnEmailChanged -> state = state.copy(email = event.value, errorMessage = null)
            is RegisterEvent.OnPhoneChanged -> state = state.copy(phone = event.value, errorMessage = null)
            is RegisterEvent.OnPasswordChanged -> state = state.copy(password = event.value, errorMessage = null)
            is RegisterEvent.OnConfirmPasswordChanged -> state = state.copy(confirmPassword = event.value)
            RegisterEvent.OnRegisterClick -> {
                val error = validateRegistration(state)
                validated = error == null
                state = state.copy(errorMessage = error)
            }
            RegisterEvent.OnLoginLinkClick -> onBack()
        }
    }
}

private val phonePattern = Regex("""\+?[0-9]{8,15}""")

private fun validateRegistration(state: RegisterState): String? = when {
    state.fullName.isBlank() -> "Ingresa tu nombre completo."
    !Patterns.EMAIL_ADDRESS.matcher(state.email.trim()).matches() -> "Ingresa un correo válido."
    !phonePattern.matches(state.phone.filterNot { it.isWhitespace() || it in "()-" }) ->
        "Ingresa un número de teléfono válido."
    state.password.isBlank() -> "Ingresa tu contraseña."
    else -> null
}

@Composable
private fun RegisterPage(
    state: RegisterState,
    validated: Boolean,
    onEvent: (RegisterEvent) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onEvent(RegisterEvent.OnRegisterClick)
    }
    val goBack = { onEvent(RegisterEvent.OnLoginLinkClick) }

    BoxWithConstraints(Modifier.fillMaxSize().background(OrdenBackground)) {
        val viewportHeight = maxHeight
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .heightIn(min = viewportHeight).padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Box(Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    IconButton(
                        onClick = goBack,
                        modifier = Modifier.align(Alignment.CenterStart).offset(x = (-12).dp),
                    ) {
                        Image(painterResource(R.drawable.orden_back), "Volver al inicio de sesión")
                    }
                    Text(
                        "Registro",
                        modifier = Modifier.align(Alignment.Center),
                        color = OrdenNavy,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                Spacer(Modifier.height(12.dp))
                Text("Crea tu cuenta", color = OrdenNavy, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(6.dp))
                Text("Encuentra el lote perfecto para construir tu futuro.", color = OrdenSlate, fontSize = 14.sp)
                Spacer(Modifier.height(20.dp))
                AuthField(
                    label = "Nombre Completo",
                    placeholder = "Carlos Mendoza",
                    icon = R.drawable.orden_user,
                    value = state.fullName,
                    onValueChange = { onEvent(RegisterEvent.OnFullNameChanged(it)) },
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                )
                Spacer(Modifier.height(14.dp))
                AuthField(
                    label = "Correo Electrónico",
                    placeholder = "carlos@correo.com",
                    icon = R.drawable.orden_mail,
                    value = state.email,
                    onValueChange = { onEvent(RegisterEvent.OnEmailChanged(it)) },
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                )
                Spacer(Modifier.height(14.dp))
                AuthField(
                    label = "Número de Teléfono",
                    placeholder = "+591 76543210",
                    icon = R.drawable.orden_phone,
                    value = state.phone,
                    onValueChange = { onEvent(RegisterEvent.OnPhoneChanged(it)) },
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next,
                )
                Spacer(Modifier.height(14.dp))
                AuthField(
                    label = "Contraseña",
                    placeholder = "Crear contraseña",
                    icon = R.drawable.orden_lock,
                    value = state.password,
                    onValueChange = { onEvent(RegisterEvent.OnPasswordChanged(it)) },
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = submit,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    enabled = !state.isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrdenGold, contentColor = OrdenNavy),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                ) {
                    Text("Registrarse", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                val message = state.errorMessage ?: if (validated) {
                    "Formulario válido. El registro de cuentas aún no está conectado."
                } else {
                    null
                }
                if (message != null) {
                    Text(
                        message,
                        modifier = Modifier.padding(top = 12.dp).semantics {
                            liveRegion = LiveRegionMode.Polite
                        },
                        color = if (validated) OrdenSlate else MaterialTheme.colorScheme.error,
                        fontSize = 14.sp,
                    )
                }
            }

            Text(
                modifier = Modifier.align(Alignment.CenterHorizontally)
                    .padding(vertical = 24.dp)
                    .clickable(role = Role.Button, onClick = goBack)
                    .padding(vertical = 12.dp),
                text = buildAnnotatedString {
                    append("¿Ya tienes cuenta? ")
                    withStyle(SpanStyle(color = OrdenGold, fontWeight = FontWeight.Bold)) {
                        append("Inicia sesión")
                    }
                },
                color = OrdenSlate,
                fontSize = 14.sp,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 810)
@Composable
private fun RegisterPreview() {
    MaterialTheme {
        RegisterPage(state = RegisterState(), validated = false, onEvent = {})
    }
}
