package edu.ucb.project.favoritos.presentation.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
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
import edu.ucb.project.favoritos.presentation.viewmodel.FavoritosEvent
import edu.ucb.project.favoritos.presentation.viewmodel.FavoritosState
import edu.ucb.project.lotes.domain.model.Lote
import kotlin.math.roundToLong

private val FavoritoRed = Color(0xFFE85D64)
private val BorderColor = Color(0xFFE2E8F0)

@Composable
fun FavoritosScreen(
    state: FavoritosState,
    onEvent: (FavoritosEvent) -> Unit,
    onLoteClick: (String) -> Unit,
    onCatalogoClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OrdenBackground)
    ) {
        // Encabezado
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Mis Favoritos",
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold,
                color = OrdenNavy
            )
        }

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = OrdenGold
                    )
                }
            }

            state.errorMessage != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = state.errorMessage,
                        color = OrdenSlate,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            onEvent(FavoritosEvent.Reintentar)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrdenGold,
                            contentColor = OrdenNavy
                        )
                    ) {
                        Text("Reintentar")
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(
                        horizontal = 20.dp,
                        vertical = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (state.lotes.isEmpty()) {
                        item {
                            FavoritosVacios(
                                onCatalogoClick = onCatalogoClick
                            )
                        }
                    } else {
                        items(
                            items = state.lotes,
                            key = { it.id }
                        ) { lote ->
                            FavoritoCard(
                                lote = lote,
                                onClick = {
                                    onLoteClick(lote.id)
                                },
                                onEliminar = {
                                    onEvent(
                                        FavoritosEvent.EliminarFavorito(
                                            lote.id
                                        )
                                    )
                                }
                            )
                        }

                        item {
                            ExplorarCatalogoCard(
                                onClick = onCatalogoClick
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoritoCard(
    lote: Lote,
    onClick: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, BorderColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Imagen y corazón
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BorderColor)
            ) {
                AsyncImage(
                    model = lote.imagenUrl,
                    contentDescription = lote.titulo,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                IconButton(
                    onClick = onEliminar,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(48.dp)
                        .semantics {
                            contentDescription =
                                "Eliminar ${lote.titulo} de favoritos"
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .size(27.dp)
                            .background(
                                Color.White,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        CorazonFavorito()
                    }
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = lote.titulo,
                    color = OrdenNavy,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    lineHeight = 17.sp
                )

                Spacer(Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconoUbicacion()

                    Spacer(Modifier.width(4.dp))

                    Text(
                        text = "${lote.zona}, ${lote.ciudad}",
                        color = OrdenSlate,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 14.sp
                    )
                }

                Spacer(Modifier.height(6.dp))

                HorizontalDivider(
                    color = BorderColor,
                    thickness = 1.dp
                )

                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "PRECIO",
                            fontSize = 9.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = OrdenSlate
                        )

                        Text(
                            text = formatearPrecio(lote.precio),
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = OrdenBlue
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "SUPERFICIE",
                            fontSize = 9.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = OrdenSlate
                        )

                        Text(
                            text = "${lote.superficieM2} m²",
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = OrdenNavy
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExplorarCatalogoCard(
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .drawWithContent {
                drawContent()

                // Dibujar el borde sobre la tarjeta para que sea visible.
                val strokeWidth = 1.dp.toPx()
                val inset = strokeWidth / 2f

                drawRoundRect(
                    color = Color(0xFFCBD5E1),
                    topLeft = Offset(inset, inset),
                    size = Size(
                        (size.width - strokeWidth).coerceAtLeast(0f),
                        (size.height - strokeWidth).coerceAtLeast(0f)
                    ),
                    cornerRadius = CornerRadius(14.dp.toPx() - inset),
                    style = Stroke(
                        width = strokeWidth,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(
                                6.dp.toPx(),
                                4.dp.toPx()
                            )
                        )
                    )
                )
            },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.65f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "¿Buscas algo diferente?",
                fontSize = 14.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = OrdenSlate
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Explora el catálogo y presiona el ícono " +
                    "de corazón para guardar tus lotes preferidos aquí.",
                color = OrdenSlate,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun FavoritosVacios(
    onCatalogoClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(
                    OrdenGold.copy(alpha = 0.12f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            CorazonFavorito(
                modifier = Modifier.size(36.dp),
                color = OrdenGold
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Aún no tienes favoritos",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = OrdenNavy
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Guarda los terrenos que más te gusten " +
                "y encuéntralos fácilmente aquí.",
            color = OrdenSlate,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onCatalogoClick,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = OrdenGold,
                contentColor = OrdenNavy
            )
        ) {
            Text(
                text = "Explorar catálogo",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun CorazonFavorito(
    modifier: Modifier = Modifier.size(17.dp),
    color: Color = FavoritoRed
) {
    Canvas(modifier = modifier) {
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

        drawPath(heart, color)
    }
}

@Composable
private fun IconoUbicacion() {
    Canvas(modifier = Modifier.size(11.dp)) {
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

        drawPath(pin, OrdenGold)

        drawCircle(
            color = Color.White,
            radius = w * 0.13f,
            center = androidx.compose.ui.geometry.Offset(
                w * 0.5f,
                h * 0.35f
            )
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
