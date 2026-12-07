package edu.ucb.project.lotes.presentation.screen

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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import edu.ucb.project.lotes.presentation.viewmodel.DetalleLoteEvent
import edu.ucb.project.lotes.presentation.viewmodel.DetalleLoteState
import kotlinfirstproject.shared.generated.resources.Res
import kotlinfirstproject.shared.generated.resources.orden_back
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToLong

private val FavoritoRed = Color(0xFFE85D64)
private val DetalleBorder = Color(0xFFE2E8F0)

@Composable
fun DetalleLoteScreen(
    state: DetalleLoteState,
    onEvent: (DetalleLoteEvent) -> Unit,
    onBack: () -> Unit,
    onContactarInmobiliaria: () -> Unit,
    onEscribirWhatsapp: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OrdenBackground)
            .imePadding()
    ) {
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = OrdenGold)
                }
            }

            state.errorMessage != null || state.lote == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Top back button when error
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.semantics { contentDescription = "Volver" }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(Color.White, RoundedCornerShape(10.dp))
                                    .border(1.dp, DetalleBorder, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(Res.drawable.orden_back),
                                    contentDescription = "Volver",
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    Text(
                        text = state.errorMessage ?: "No se encontró el terreno especificado.",
                        color = OrdenSlate,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = { onEvent(DetalleLoteEvent.Reintentar) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrdenGold,
                            contentColor = OrdenNavy
                        )
                    ) {
                        Text("Reintentar")
                    }

                    Spacer(Modifier.weight(1f))
                }
            }

            else -> {
                val lote = state.lote

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Imagen principal con botones superpuestos
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .background(DetalleBorder)
                    ) {
                        AsyncImage(
                            model = lote.imagenUrl,
                            contentDescription = lote.titulo,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Sombra superior leve para botones
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(70.dp)
                                .background(Color.Black.copy(alpha = 0.25f))
                        )

                        // Botón Volver (top-left)
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(top = 16.dp, start = 16.dp)
                                .semantics { contentDescription = "Volver a la pantalla anterior" }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color.White, CircleShape)
                                    .border(1.dp, DetalleBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(Res.drawable.orden_back),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Botón Corazón / Favorito (top-right)
                        IconButton(
                            onClick = { onEvent(DetalleLoteEvent.ToggleFavorito) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 16.dp, end = 16.dp)
                                .semantics {
                                    contentDescription = if (state.esFavorito) {
                                        "Eliminar terreno de favoritos"
                                    } else {
                                        "Guardar terreno en favoritos"
                                    }
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color.White, CircleShape)
                                    .border(1.dp, DetalleBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                IconoCorazon(esFavorito = state.esFavorito)
                            }
                        }

                        // Insignia Estado (bottom-left de imagen)
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                                .background(OrdenNavy.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                                .border(1.dp, OrdenGold, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = lote.estado,
                                color = OrdenGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Información del terreno
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Tipo y Título y Ubicación
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = lote.tipo.uppercase(),
                                color = OrdenGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )

                            Text(
                                text = lote.titulo,
                                color = OrdenNavy,
                                fontSize = 22.sp,
                                lineHeight = 28.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconoUbicacionPin(Modifier.size(13.dp))
                                Text(
                                    text = "${lote.zona}, ${lote.ciudad}",
                                    color = OrdenSlate,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        // Tarjeta de Precio y Superficie
                        TarjetaPrecioSuperficie(
                            precio = lote.precio,
                            superficieM2 = lote.superficieM2
                        )

                        // Descripción completa
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Descripción",
                                color = OrdenNavy,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = lote.descripcion,
                                color = OrdenSlate,
                                fontSize = 14.sp,
                                lineHeight = 21.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }

                        // Sección Ubicación
                        SeccionUbicacionMapa(
                            zona = lote.zona,
                            ciudad = lote.ciudad,
                            latitud = lote.latitud,
                            longitud = lote.longitud
                        )

                        Spacer(Modifier.height(8.dp))

                        // Botón Contactar Inmobiliaria
                        Button(
                            onClick = onContactarInmobiliaria,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .semantics { contentDescription = "Contactar inmobiliaria por este terreno" },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OrdenGold,
                                contentColor = OrdenNavy
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                        ) {
                            Text(
                                text = "Contactar inmobiliaria",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (!state.whatsappContacto.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = onEscribirWhatsapp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .semantics { contentDescription = "Escribir por WhatsApp a la inmobiliaria" },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, OrdenNavy),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White,
                                    contentColor = OrdenNavy
                                )
                            ) {
                                Text(
                                    text = "Escribir por WhatsApp",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaPrecioSuperficie(
    precio: Double,
    superficieM2: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, DetalleBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Column(
                horizontalAlignment = Alignment.Start,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "PRECIO DE VENTA",
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = OrdenSlate,
                    letterSpacing = 0.5.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = formatearPrecio(precio),
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = OrdenBlue
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(36.dp)
                    .background(DetalleBorder)
            )

            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "SUPERFICIE TOTAL",
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = OrdenSlate,
                    letterSpacing = 0.5.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$superficieM2 m²",
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = OrdenNavy
                )
            }
        }
    }
}

@Composable
private fun SeccionUbicacionMapa(
    zona: String,
    ciudad: String,
    latitud: Double,
    longitud: Double
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Ubicación del terreno",
            color = OrdenNavy,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, DetalleBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Representación visual del mapa
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFE2E8F0)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val gridColor = Color(0xFFCBD5E1)

                        // Líneas de cuadrícula del mapa
                        for (x in 0..10) {
                            drawLine(
                                color = gridColor,
                                start = Offset(x * w / 10f, 0f),
                                end = Offset(x * w / 10f, h),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        for (y in 0..6) {
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, y * h / 6f),
                                end = Offset(w, y * h / 6f),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // Zona verde representativa
                        drawCircle(
                            color = Color(0x33259B59),
                            radius = h * 0.35f,
                            center = Offset(w * 0.5f, h * 0.5f)
                        )
                    }

                    // Pin central
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(OrdenNavy, CircleShape)
                                .border(2.dp, OrdenGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            IconoUbicacionPin(Modifier.size(18.dp), OrdenGold)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Zona: $zona",
                            color = OrdenNavy,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Ciudad: $ciudad",
                            color = OrdenSlate,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Lat: $latitud, Long: $longitud",
                            color = OrdenBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IconoCorazon(esFavorito: Boolean) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height

        val heart = Path().apply {
            moveTo(w * 0.5f, h * 0.9f)
            cubicTo(
                w * 0.1f, h * 0.6f,
                0f, h * 0.4f,
                w * 0.1f, h * 0.2f
            )
            cubicTo(
                w * 0.2f, 0f,
                w * 0.4f, h * 0.05f,
                w * 0.5f, h * 0.25f
            )
            cubicTo(
                w * 0.6f, h * 0.05f,
                w * 0.8f, 0f,
                w * 0.9f, h * 0.2f
            )
            cubicTo(
                w, h * 0.4f,
                w * 0.9f, h * 0.6f,
                w * 0.5f, h * 0.9f
            )
            close()
        }

        if (esFavorito) {
            drawPath(heart, FavoritoRed)
        } else {
            drawPath(
                path = heart,
                color = OrdenSlate,
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun IconoUbicacionPin(
    modifier: Modifier = Modifier.size(13.dp),
    color: Color = OrdenGold
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val pin = Path().apply {
            moveTo(w * 0.5f, h)
            cubicTo(
                w * 0.2f, h * 0.65f,
                w * 0.05f, h * 0.4f,
                w * 0.2f, h * 0.15f
            )
            cubicTo(
                w * 0.35f, 0f,
                w * 0.65f, 0f,
                w * 0.8f, h * 0.15f
            )
            cubicTo(
                w * 0.95f, h * 0.4f,
                w * 0.8f, h * 0.65f,
                w * 0.5f, h
            )
            close()
        }

        drawPath(pin, color)

        drawCircle(
            color = Color.White,
            radius = w * 0.13f,
            center = Offset(w * 0.5f, h * 0.35f)
        )
    }
}

private fun formatearPrecio(precio: Double): String {
    val centavos = (precio * 100).roundToLong()
    val entero = centavos / 100
    val decimal = centavos % 100

    val agrupado = entero.toString()
        .reversed()
        .chunked(3)
        .joinToString(".")
        .reversed()

    return if (decimal == 0L) {
        "Bs $agrupado"
    } else {
        "Bs $agrupado,${decimal.toString().padStart(2, '0')}"
    }
}
