package edu.ucb.project.lotes.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import edu.ucb.project.auth.presentation.OrdenBlue
import edu.ucb.project.auth.presentation.OrdenGold
import edu.ucb.project.auth.presentation.OrdenNavy
import edu.ucb.project.auth.presentation.OrdenSlate
import edu.ucb.project.lotes.domain.model.Lote
import kotlinfirstproject.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToLong

private val LoteCardBorder = Color(0xFFE2E8F0)
private val LoteFavoritoRed = Color(0xFFE85D64)

@Composable
fun LoteCard(
    lote: Lote,
    esFavorito: Boolean,
    onLoteClick: () -> Unit,
    onFavoritoClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageHeight: Dp = 180.dp
) {
    val favoritoDescription = stringResource(
        if (esFavorito) {
            Res.string.lote_card_quitar_favorito
        } else {
            Res.string.lote_card_agregar_favorito
        }
    )

    Card(
        onClick = onLoteClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, LoteCardBorder),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        // Imagen del terreno
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(imageHeight)
                .background(LoteCardBorder)
        ) {
            AsyncImage(
                model = lote.imagenUrl,
                contentDescription = lote.titulo,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Etiqueta del estado del terreno
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .background(
                        OrdenNavy,
                        RoundedCornerShape(6.dp)
                    )
                    .padding(
                        horizontal = 10.dp,
                        vertical = 4.dp
                    )
            ) {
                Text(
                    text = lote.estado,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = OrdenGold
                )
            }

            // Botón de favoritos
            IconButton(
                onClick = onFavoritoClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .semantics {
                        contentDescription = favoritoDescription
                    }
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    LoteHeartIcon(esFavorito)
                }
            }
        }

        // Información del terreno
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(
                text = lote.titulo,
                fontSize = 16.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
                color = OrdenNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(3.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                LoteLocationIcon()

                Spacer(Modifier.width(5.dp))

                Text(
                    text = "${lote.zona}, ${lote.ciudad}",
                    fontSize = 12.sp,
                    color = OrdenSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(8.dp))

            HorizontalDivider(
                color = LoteCardBorder,
                thickness = 1.dp
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = stringResource(
                            Res.string.lote_card_precio
                        ),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = OrdenSlate
                    )

                    Text(
                        text = formatearPrecioLote(lote.precio),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = OrdenBlue
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = stringResource(
                            Res.string.lote_card_superficie
                        ),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = OrdenSlate
                    )

                    Text(
                        text = "${lote.superficieM2} m²",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = OrdenNavy
                    )
                }
            }
        }
    }
}

@Composable
private fun LoteHeartIcon(esFavorito: Boolean) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height

        val heart = Path().apply {
            moveTo(w * 0.5f, h * 0.88f)

            cubicTo(
                w * 0.32f, h * 0.72f,
                w * 0.08f, h * 0.52f,
                w * 0.08f, h * 0.32f
            )

            cubicTo(
                w * 0.08f, h * 0.05f,
                w * 0.38f, h * 0.02f,
                w * 0.5f, h * 0.25f
            )

            cubicTo(
                w * 0.62f, h * 0.02f,
                w * 0.92f, h * 0.05f,
                w * 0.92f, h * 0.32f
            )

            cubicTo(
                w * 0.92f, h * 0.52f,
                w * 0.68f, h * 0.72f,
                w * 0.5f, h * 0.88f
            )

            close()
        }

        val color = if (esFavorito) {
            LoteFavoritoRed
        } else {
            OrdenSlate
        }

        drawPath(
            path = heart,
            color = color,
            style = Stroke(
                width = 1.8.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
private fun LoteLocationIcon() {
    Canvas(modifier = Modifier.size(13.dp)) {
        val w = size.width
        val h = size.height

        val pin = Path().apply {
            moveTo(w * 0.5f, h * 0.95f)

            cubicTo(
                w * 0.25f, h * 0.7f,
                w * 0.08f, h * 0.45f,
                w * 0.15f, h * 0.25f
            )

            cubicTo(
                w * 0.25f, 0f,
                w * 0.75f, 0f,
                w * 0.85f, h * 0.25f
            )

            cubicTo(
                w * 0.92f, h * 0.45f,
                w * 0.75f, h * 0.7f,
                w * 0.5f, h * 0.95f
            )

            close()
        }

        drawPath(pin, OrdenGold)

        drawCircle(
            color = Color.White,
            radius = w * 0.15f,
            center = Offset(w * 0.5f, h * 0.33f)
        )
    }
}

internal fun formatearPrecioLote(precio: Double): String {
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
