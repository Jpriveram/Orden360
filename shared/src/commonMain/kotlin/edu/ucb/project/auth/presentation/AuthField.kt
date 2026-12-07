package edu.ucb.project.auth.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinfirstproject.shared.generated.resources.Res
import kotlinfirstproject.shared.generated.resources.orden_eye
import kotlinfirstproject.shared.generated.resources.orden_eye_off
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun AuthField(
    label: String,
    placeholder: String,
    icon: DrawableResource,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    showPasswordToggle: Boolean = false,
    validationError: String? = null,
    showAllErrors: Boolean = false,
) {
    val shape = RoundedCornerShape(10.dp)
    val password = keyboardType == KeyboardType.Password
    val hasPasswordToggle = password && showPasswordToggle
    var passwordVisible by remember { mutableStateOf(false) }
    var edited by rememberSaveable { mutableStateOf(false) }
    val visibleError = validationError.takeIf { edited || showAllErrors }
    val errorColor = MaterialTheme.colorScheme.error

    Text(label, color = OrdenBlue, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(6.dp))
    BasicTextField(
        value = value,
        onValueChange = { newValue ->
            edited = true
            onValueChange(newValue)
        },
        modifier = Modifier.fillMaxWidth().semantics {
            contentDescription = label
            if (visibleError != null) error(visibleError)
        },
        textStyle = TextStyle(color = OrdenNavy, fontSize = 14.sp),
        cursorBrush = SolidColor(OrdenNavy),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = keyboardActions,
        visualTransformation = if (password && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        decorationBox = { field ->
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                    .background(Color.White, shape)
                    .border(1.5.dp, if (visibleError != null) errorColor else Color(0xFFCBD5E1), shape)
                    .padding(start = 14.dp, end = if (hasPasswordToggle) 0.dp else 14.dp)
                    .padding(vertical = if (hasPasswordToggle) 0.dp else 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(painterResource(icon), null)
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text(placeholder, color = OrdenSlate, fontSize = 14.sp)
                    field()
                }
                if (hasPasswordToggle) {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        val visibilityIcon = if (passwordVisible) Res.drawable.orden_eye_off else Res.drawable.orden_eye
                        Icon(
                            painter = painterResource(visibilityIcon),
                            contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                            tint = OrdenSlate,
                        )
                    }
                }
            }
        },
    )
    if (visibleError != null) {
        Text(
            text = visibleError,
            modifier = Modifier.padding(top = 4.dp),
            color = errorColor,
            fontSize = 12.sp,
        )
    }
}
