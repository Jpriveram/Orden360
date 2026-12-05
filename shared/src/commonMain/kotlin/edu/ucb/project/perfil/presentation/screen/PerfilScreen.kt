package edu.ucb.project.perfil.presentation.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import edu.ucb.project.auth.presentation.OrdenBackground
import edu.ucb.project.auth.presentation.OrdenBlue
import edu.ucb.project.auth.presentation.OrdenGold
import edu.ucb.project.auth.presentation.OrdenNavy
import edu.ucb.project.auth.presentation.OrdenSlate
import edu.ucb.project.perfil.presentation.viewmodel.PerfilDatos
import edu.ucb.project.perfil.presentation.viewmodel.PerfilState
import edu.ucb.project.perfil.presentation.viewmodel.PerfilEvent
import kotlinfirstproject.shared.generated.resources.Res
import kotlinfirstproject.shared.generated.resources.orden_user
import org.jetbrains.compose.resources.painterResource

private val PerfilBorder = Color(0xFFE2E8F0)
private val PerfilRed = Color(0xFFDC4545)

@Composable
fun PerfilScreen(
    state: PerfilState,
    onEvent: (PerfilEvent) -> Unit,
    onFavoritosClick: () -> Unit,
    onConsultasClick: () -> Unit,
    onConfiguracionClick: () -> Unit,
    onNotificacionesClick: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    var confirmarSalida by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(OrdenBackground)) {
        Box(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center) {
            Text("Mi Perfil", color = OrdenNavy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onNotificacionesClick,
                modifier = Modifier.align(Alignment.CenterEnd).semantics {
                    contentDescription = "Notificaciones"
                }) {
                Box(Modifier.size(34.dp).background(Color.White, CircleShape)
                    .border(1.dp, PerfilBorder, CircleShape), contentAlignment = Alignment.Center) {
                    PerfilIcono(PerfilIconoTipo.Campana, OrdenNavy, Modifier.size(20.dp))
                }
            }
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
            PerfilCabecera(state.datos)
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PerfilOpcion("Mis Favoritos", PerfilIconoTipo.Corazon,
                    if (state.cantidadFavoritos == 1) "1 lote" else "${state.cantidadFavoritos} lotes",
                    onClick = onFavoritosClick)
                val cantidad = state.cantidadConsultas
                val textoConsultas = when {
                    state.isLoadingConsultas -> "Cargando…"
                    cantidad == null -> "—"
                    cantidad == 1 -> "1 consulta"
                    else -> "$cantidad consultas"
                }
                PerfilOpcion("Mis Consultas", PerfilIconoTipo.Mensaje, textoConsultas,
                    onClick = onConsultasClick)
                state.errorMessage?.let { error ->
                    Text(error, color = PerfilRed, fontSize = 12.sp, fontWeight = FontWeight.Normal)
                    TextButton(onClick = { onEvent(PerfilEvent.Reintentar) }) {
                        Text("Reintentar", color = OrdenBlue)
                    }
                }
                PerfilOpcion("Configuración", PerfilIconoTipo.Ajustes, onClick = onConfiguracionClick)
                PerfilOpcion("Cerrar sesión", PerfilIconoTipo.Salir, color = PerfilRed,
                    onClick = { confirmarSalida = true })
            }
        }
    }
    if (confirmarSalida) {
        AlertDialog(
            onDismissRequest = { confirmarSalida = false },
            containerColor = Color.White,
            title = { Text("¿Cerrar sesión?", color = OrdenNavy, fontWeight = FontWeight.Bold) },
            text = { Text("¿Deseas salir de tu cuenta?", color = OrdenSlate, fontWeight = FontWeight.Normal) },
            confirmButton = {
                Button(onClick = { confirmarSalida = false; onCerrarSesion() },
                    colors = ButtonDefaults.buttonColors(containerColor = OrdenGold, contentColor = OrdenNavy)) {
                    Text("Cerrar sesión")
                }
            },
            dismissButton = { TextButton(onClick = { confirmarSalida = false }) {
                Text("Cancelar", color = OrdenSlate)
            } }
        )
    }
}

@Composable
private fun PerfilCabecera(datos: PerfilDatos) {
    Column(Modifier.fillMaxWidth().background(OrdenNavy).padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(72.dp).border(2.dp, OrdenGold, CircleShape).padding(3.dp)
            .clip(CircleShape).background(OrdenBlue), contentAlignment = Alignment.Center) {
            Image(painterResource(Res.drawable.orden_user), contentDescription = "Avatar de usuario",
                modifier = Modifier.size(34.dp), colorFilter = ColorFilter.tint(Color.White))
            if (!datos.fotoUrl.isNullOrBlank()) {
                AsyncImage(model = datos.fotoUrl, contentDescription = "Foto de perfil",
                    modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
        }
        Spacer(Modifier.height(9.dp))
        Text(datos.nombre.ifBlank { "Mi cuenta" }, color = Color.White, fontSize = 20.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text("MIEMBRO", color = OrdenGold, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(10.dp))
        val contacto = listOf(datos.correo, datos.telefono).filter { it.isNotBlank() }.joinToString("  |  ")
        Box(Modifier.fillMaxWidth().background(OrdenBlue, RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp), contentAlignment = Alignment.Center) {
            Text(contacto.ifBlank { "Datos de contacto no disponibles" }, color = Color(0xFFE2E8F0),
                fontSize = 11.sp, fontWeight = FontWeight.Normal, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun PerfilOpcion(titulo: String, icono: PerfilIconoTipo, detalle: String = "",
    color: Color = OrdenNavy, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, PerfilBorder)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 54.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            PerfilIcono(icono, color, Modifier.size(21.dp))
            Spacer(Modifier.width(12.dp))
            Text(titulo, modifier = Modifier.weight(1f), color = color, fontSize = 14.sp,
                fontWeight = FontWeight.Medium)
            if (detalle.isNotBlank()) {
                Spacer(Modifier.width(6.dp))
                Text(detalle, color = OrdenSlate, fontSize = 11.sp, fontWeight = FontWeight.Normal)
            }
            Spacer(Modifier.width(10.dp))
            PerfilIcono(PerfilIconoTipo.Flecha, if (color == PerfilRed) PerfilRed else OrdenSlate, Modifier.size(15.dp))
        }
    }
}

private enum class PerfilIconoTipo { Campana, Corazon, Mensaje, Ajustes, Salir, Flecha }

// Iconos vectoriales compartidos entre plataformas, sin dependencias nuevas.
@Composable
private fun PerfilIcono(tipo: PerfilIconoTipo, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        scale(size.width / 24f, size.height / 24f, pivot = Offset.Zero) {
            val stroke = Stroke(width = 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val path = Path().apply {
                when (tipo) {
                    PerfilIconoTipo.Corazon -> {
                        moveTo(12f, 21f); cubicTo(9f, 18f, 2f, 13f, 2f, 8f)
                        cubicTo(2f, 2f, 9f, 1f, 12f, 7f)
                        cubicTo(15f, 1f, 22f, 2f, 22f, 8f)
                        cubicTo(22f, 13f, 15f, 18f, 12f, 21f); close()
                    }
                    PerfilIconoTipo.Mensaje -> {
                        moveTo(5f, 4f); lineTo(19f, 4f); quadraticTo(21f, 4f, 21f, 6f)
                        lineTo(21f, 16f); quadraticTo(21f, 18f, 19f, 18f); lineTo(9f, 18f)
                        lineTo(4f, 22f); lineTo(4f, 6f); quadraticTo(4f, 4f, 5f, 4f); close()
                    }
                    PerfilIconoTipo.Campana -> {
                        moveTo(4f, 17f); lineTo(6f, 14f); lineTo(6f, 9f)
                        cubicTo(6f, 2f, 18f, 2f, 18f, 9f); lineTo(18f, 14f); lineTo(20f, 17f); close()
                        moveTo(10f, 20f); quadraticTo(12f, 23f, 14f, 20f)
                    }
                    PerfilIconoTipo.Ajustes -> {
                        // Engranaje de ocho dientes.
                        for (i in 0 until 32) {
                            val a = i * kotlin.math.PI / 16.0
                            val r = if (i % 4 == 0 || i % 4 == 3) 8f else 10.5f
                            val x = 12f + (kotlin.math.cos(a) * r).toFloat()
                            val y = 12f + (kotlin.math.sin(a) * r).toFloat()
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                    PerfilIconoTipo.Salir -> {
                        moveTo(10f, 3f); lineTo(4f, 3f); lineTo(4f, 21f); lineTo(10f, 21f)
                        moveTo(9f, 12f); lineTo(22f, 12f)
                        moveTo(17f, 7f); lineTo(22f, 12f); lineTo(17f, 17f)
                    }
                    PerfilIconoTipo.Flecha -> { moveTo(9f, 5f); lineTo(16f, 12f); lineTo(9f, 19f) }
                }
            }
            drawPath(path, color, style = stroke)
            if (tipo == PerfilIconoTipo.Ajustes) drawCircle(color, radius = 3f, center = Offset(12f, 12f), style = stroke)
        }
    }
}
