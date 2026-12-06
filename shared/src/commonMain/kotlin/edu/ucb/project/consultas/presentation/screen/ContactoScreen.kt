package edu.ucb.project.consultas.presentation.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import edu.ucb.project.auth.presentation.OrdenBackground
import edu.ucb.project.auth.presentation.OrdenBlue
import edu.ucb.project.auth.presentation.OrdenGold
import edu.ucb.project.auth.presentation.OrdenNavy
import edu.ucb.project.auth.presentation.OrdenSlate
import edu.ucb.project.consultas.presentation.viewmodel.ContactoEvent
import edu.ucb.project.consultas.presentation.viewmodel.ContactoState
import edu.ucb.project.lotes.domain.model.Lote
import kotlinfirstproject.shared.generated.resources.Res
import kotlinfirstproject.shared.generated.resources.orden_back
import kotlinfirstproject.shared.generated.resources.orden_user
import kotlinfirstproject.shared.generated.resources.orden_mail
import kotlinfirstproject.shared.generated.resources.orden_phone
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToLong

private val ContactoBorder = Color(0xFFCBD5E1)
private val ContactoCardBorder = Color(0xFFE2E8F0)
private val ContactoError = Color(0xFFB91C1C)

@Composable
fun ContactoScreen(
    state: ContactoState,
    onEvent: (ContactoEvent) -> Unit,
    onBack: () -> Unit,
    onConsultaEnviada: () -> Unit
) {
    val habilitado = !state.isSending && !state.consultaEnviada
    Column(
        modifier = Modifier.fillMaxSize().background(OrdenBackground).imePadding()
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onBack,
                enabled = habilitado,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Box(
                    modifier = Modifier.size(34.dp)
                        .background(Color.White, RoundedCornerShape(10.dp))
                        .border(1.dp, ContactoCardBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(painterResource(Res.drawable.orden_back), "Volver", Modifier.size(22.dp))
                }
            }
            Text(
                text = "Contactar Inmobiliaria",
                modifier = Modifier.padding(horizontal = 48.dp),
                fontSize = 18.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold,
                color = OrdenNavy,
                textAlign = TextAlign.Center
            )
        }
        val lote = state.lote
        when {
            state.isLoading -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = OrdenGold)
            }
            lote == null -> Column(
                Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(state.errorMessage ?: "No se encontró el terreno.", color = OrdenSlate,
                    fontWeight = FontWeight.Normal, textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { onEvent(ContactoEvent.Reintentar) },
                    colors = ButtonDefaults.buttonColors(containerColor = OrdenGold, contentColor = OrdenNavy)
                ) { Text("Reintentar") }
            }
            else -> Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TerrenoContactoCard(lote)
                ContactoCampo("Nombre Completo", "Ingresa tu nombre", state.nombre,
                    { onEvent(ContactoEvent.OnNombreChanged(it)) }, state.nombreError, habilitado,
                    Res.drawable.orden_user, KeyboardType.Text)
                ContactoCampo("Correo Electrónico", "ejemplo@correo.com", state.correo,
                    { onEvent(ContactoEvent.OnCorreoChanged(it)) }, state.correoError, habilitado,
                    Res.drawable.orden_mail, KeyboardType.Email, readOnly = state.correoBloqueado)
                if (state.correoBloqueado) {
                    Text("Correo de tu cuenta", color = OrdenSlate, fontSize = 12.sp)
                }
                ContactoCampo("Número de Teléfono", "+591 76543210", state.telefono,
                    { onEvent(ContactoEvent.OnTelefonoChanged(it)) }, state.telefonoError, habilitado,
                    Res.drawable.orden_phone, KeyboardType.Phone)
                ContactoCampo("Mensaje", "Escribe tu consulta sobre este terreno...", state.mensaje,
                    { onEvent(ContactoEvent.OnMensajeChanged(it)) }, state.mensajeError, habilitado,
                    multilinea = true)
                state.errorMessage?.let {
                    Text(it, color = ContactoError, fontSize = 12.sp, fontWeight = FontWeight.Normal)
                }
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = { onEvent(ContactoEvent.EnviarConsulta) },
                    enabled = habilitado,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OrdenGold, contentColor = OrdenNavy,
                        disabledContainerColor = OrdenGold.copy(alpha = .55f),
                        disabledContentColor = OrdenNavy
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    if (state.isSending) {
                        CircularProgressIndicator(Modifier.size(18.dp), color = OrdenNavy, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(if (state.isSending) "Enviando..." else "Enviar mensaje",
                        fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
    if (state.consultaEnviada) {
        AlertDialog(
            onDismissRequest = {},
            icon = {
                Box(
                    Modifier.size(58.dp).background(Color(0xFFE8F5E9), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(Modifier.size(30.dp)) {
                        val green = Color(0xFF259B59)
                        drawCircle(green, radius = size.minDimension * 0.44f,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()))
                        val a = Offset(size.width * 0.29f, size.height * 0.51f)
                        val b = Offset(size.width * 0.44f, size.height * 0.66f)
                        val d = Offset(size.width * 0.73f, size.height * 0.36f)
                        drawLine(green, a, b, 2.5.dp.toPx(), StrokeCap.Round)
                        drawLine(green, b, d, 2.5.dp.toPx(), StrokeCap.Round)
                    }
                }
            },
            title = {
                Text("¡Consulta enviada!", modifier = Modifier.fillMaxWidth(),
                    color = OrdenNavy, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            },
            text = {
                Text("Tu consulta se registró correctamente.", modifier = Modifier.fillMaxWidth(),
                    color = OrdenSlate, fontWeight = FontWeight.Normal, textAlign = TextAlign.Center)
            },
            confirmButton = {
                Button(onClick = onConsultaEnviada, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrdenGold, contentColor = OrdenNavy)) {
                    Text("Aceptar", fontWeight = FontWeight.SemiBold)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun TerrenoContactoCard(lote: Lote) {
    Card(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, ContactoCardBorder)
    ) {
        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = lote.imagenUrl, contentDescription = lote.titulo,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(70.dp).clip(RoundedCornerShape(10.dp)).background(ContactoCardBorder)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(lote.titulo, color = OrdenNavy, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
                Text(precioContacto(lote.precio), color = OrdenGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Superficie: ${lote.superficieM2} m²", color = OrdenSlate, fontSize = 12.sp,
                    lineHeight = 16.sp, fontWeight = FontWeight.Normal)
            }
        }
    }
}

@Composable
private fun ContactoCampo(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    enabled: Boolean,
    icon: DrawableResource? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    multilinea: Boolean = false,
    readOnly: Boolean = false
) {
    val shape = RoundedCornerShape(10.dp)
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = OrdenBlue, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        BasicTextField(
            value = value, onValueChange = onValueChange, enabled = enabled, readOnly = readOnly,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
            singleLine = !multilinea,
            minLines = if (multilinea) 4 else 1,
            textStyle = TextStyle(color = OrdenNavy, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal),
            cursorBrush = SolidColor(OrdenNavy),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType,
                imeAction = if (multilinea) ImeAction.Default else ImeAction.Next),
            decorationBox = { field ->
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = if (multilinea) 100.dp else 44.dp)
                        .background(if (readOnly) Color(0xFFF1F5F9) else Color.White, shape)
                        .border(1.dp, if (error != null) ContactoError else ContactoBorder, shape)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = if (multilinea) Alignment.Top else Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (icon != null) Image(painterResource(icon), null, Modifier.size(19.dp))
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty()) Text(placeholder, color = OrdenSlate,
                            fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal)
                        field()
                    }
                }
            }
        )
        if (error != null) Text(error, color = ContactoError, fontSize = 12.sp, fontWeight = FontWeight.Normal)
    }
}

private fun precioContacto(precio: Double): String {
    val centavos = (precio * 100).roundToLong()
    val entero = (centavos / 100).toString().reversed().chunked(3).joinToString(".").reversed()
    val decimal = centavos % 100
    return if (decimal == 0L) "Bs $entero" else "Bs $entero,${decimal.toString().padStart(2, '0')}"
}
