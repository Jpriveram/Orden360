package edu.ucb.project.lotes.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.ucb.project.auth.presentation.OrdenBackground
import edu.ucb.project.auth.presentation.OrdenGold
import edu.ucb.project.auth.presentation.OrdenNavy
import edu.ucb.project.auth.presentation.OrdenSlate
import edu.ucb.project.lotes.presentation.components.LoteCard
import edu.ucb.project.lotes.presentation.viewmodel.InicioEvent
import edu.ucb.project.lotes.presentation.viewmodel.InicioState
import kotlinfirstproject.shared.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val InicioBorder = Color(0xFFE2E8F0)

@Composable
fun InicioScreen(
    state: InicioState,
    nombreUsuario: String,
    onEvent: (InicioEvent) -> Unit,
    onBuscarClick: () -> Unit,
    onFiltrosClick: () -> Unit,
    onVerTodosClick: () -> Unit,
    onLoteClick: (String) -> Unit,
    onZonaClick: (String) -> Unit,
    onNotificacionesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OrdenBackground)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 20.dp)
            .testTag("inicio_screen")
    ) {

        // Saludo del usuario
        InicioHeader(
            nombreUsuario = nombreUsuario,
            onNotificacionesClick = onNotificacionesClick
        )

        Spacer(Modifier.height(16.dp))

        // Buscador
        InicioBuscador(
            onBuscarClick = onBuscarClick,
            onFiltrosClick = onFiltrosClick
        )

        // Banner obtenido desde configuración
        if (state.bannerPromocion.isNotBlank()) {

            Spacer(Modifier.height(16.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(12.dp),
                color = OrdenNavy
            ) {
                Text(
                    text = state.bannerPromocion,
                    color = OrdenGold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Título de terrenos destacados
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = stringResource(
                    Res.string.inicio_destacados
                ),
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = OrdenNavy,
                modifier = Modifier.weight(1f)
            )

            TextButton(
                onClick = onVerTodosClick
            ) {
                Text(
                    text = stringResource(
                        Res.string.inicio_ver_todos
                    ),
                    color = OrdenGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Estado de carga, error o contenido
        when {

            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = OrdenGold
                    )
                }
            }

            state.hasError -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(
                            Res.string.inicio_error
                        ),
                        color = OrdenSlate
                    )

                    TextButton(
                        onClick = {
                            onEvent(InicioEvent.Reintentar)
                        }
                    ) {
                        Text(
                            text = stringResource(
                                Res.string.inicio_reintentar
                            ),
                            color = OrdenGold
                        )
                    }
                }
            }

            state.lotesDestacados.isEmpty() -> {
                Text(
                    text = stringResource(
                        Res.string.inicio_sin_terrenos
                    ),
                    color = OrdenSlate,
                    modifier = Modifier.padding(20.dp)
                )
            }

            else -> {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("inicio_destacados"),
                    contentPadding = PaddingValues(
                        horizontal = 20.dp
                    ),
                    horizontalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {
                    items(
                        items = state.lotesDestacados,
                        key = { it.id }
                    ) { lote ->

                        LoteCard(
                            lote = lote,
                            esFavorito = lote.id in
                                state.favoritosIds,

                            onLoteClick = {
                                onLoteClick(lote.id)
                            },

                            onFavoritoClick = {
                                onEvent(
                                    InicioEvent.ToggleFavorito(
                                        lote.id
                                    )
                                )
                            },

                            modifier = Modifier.width(270.dp),
                            imageHeight = 175.dp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(26.dp))

        // Zonas populares
        InicioZonasPopulares(
            onZonaClick = onZonaClick
        )

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun InicioHeader(
    nombreUsuario: String,
    onNotificacionesClick: () -> Unit
) {
    val nombreVisible = if (nombreUsuario.isBlank()) {
        stringResource(Res.string.inicio_usuario)
    } else {
        nombreUsuario
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Avatar provisional del usuario
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(
                    Color(0xFFE2E8F0),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(
                    Res.drawable.orden_user
                ),
                contentDescription = null,
                tint = OrdenSlate,
                modifier = Modifier.size(23.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = stringResource(
                    Res.string.inicio_saludo
                ),
                color = OrdenSlate,
                fontSize = 12.sp
            )

            Text(
                text = nombreVisible,
                color = OrdenNavy,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        val descripcion = stringResource(
            Res.string.inicio_notificaciones
        )

        Surface(
            onClick = onNotificacionesClick,
            shape = CircleShape,
            color = Color.White,
            border = BorderStroke(
                1.dp,
                InicioBorder
            ),
            modifier = Modifier
                .size(44.dp)
                .semantics {
                    contentDescription = descripcion
                }
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                InicioIcono(
                    tipo = TipoInicioIcono.NOTIFICACIONES,
                    color = OrdenNavy
                )
            }
        }
    }
}

@Composable
private fun InicioBuscador(
    onBuscarClick: () -> Unit,
    onFiltrosClick: () -> Unit
) {
    val filtrosDescripcion = stringResource(
        Res.string.inicio_filtros
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(
            1.dp,
            InicioBorder
        )
    ) {
        Row(
            modifier = Modifier.height(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(onClick = onBuscarClick)
                    .padding(start = 14.dp)
                    .testTag("inicio_buscar"),
                verticalAlignment = Alignment.CenterVertically
            ) {

                InicioIcono(
                    tipo = TipoInicioIcono.BUSCAR,
                    color = OrdenSlate
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = stringResource(
                        Res.string.inicio_buscar
                    ),
                    color = OrdenSlate,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onFiltrosClick,
                modifier = Modifier
                    .testTag("inicio_filtros")
                    .semantics {
                        contentDescription = filtrosDescripcion
                    }
            ) {
                InicioIcono(
                    tipo = TipoInicioIcono.FILTROS,
                    color = OrdenGold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InicioZonasPopulares(
    onZonaClick: (String) -> Unit
) {
    val zonas = listOf(
        "Tiquipaya" to stringResource(
            Res.string.inicio_zona_tiquipaya
        ),
        "Sacaba" to stringResource(
            Res.string.inicio_zona_sacaba
        ),
        "Quillacollo" to stringResource(
            Res.string.inicio_zona_quillacollo
        ),
        "Valle Bajo" to stringResource(
            Res.string.inicio_zona_valle_bajo
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {

        Text(
            text = stringResource(
                Res.string.inicio_zonas
            ),
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = OrdenNavy
        )

        Spacer(Modifier.height(12.dp))

        FlowRow(
            horizontalArrangement =
                Arrangement.spacedBy(8.dp),
            verticalArrangement =
                Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = 3
        ) {

            zonas.forEachIndexed { index, zona ->

                val resaltada = index == 0

                Surface(
                    onClick = {
                        onZonaClick(zona.first)
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = if (resaltada) {
                        OrdenNavy
                    } else {
                        Color.White
                    },
                    border = BorderStroke(
                        1.dp,
                        if (resaltada) {
                            OrdenNavy
                        } else {
                            InicioBorder
                        }
                    )
                ) {
                    Text(
                        text = zona.second,
                        modifier = Modifier.padding(
                            horizontal = 13.dp,
                            vertical = 8.dp
                        ),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (resaltada) {
                            OrdenGold
                        } else {
                            OrdenSlate
                        }
                    )
                }
            }
        }
    }
}

private enum class TipoInicioIcono {
    BUSCAR,
    FILTROS,
    NOTIFICACIONES
}

@Composable
private fun InicioIcono(
    tipo: TipoInicioIcono,
    color: Color
) {
    Canvas(
        modifier = Modifier.size(21.dp)
    ) {

        val w = size.width
        val h = size.height

        val stroke = Stroke(
            width = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        when (tipo) {

            TipoInicioIcono.BUSCAR -> {

                drawCircle(
                    color = color,
                    radius = w * 0.29f,
                    center = Offset(
                        w * 0.40f,
                        h * 0.40f
                    ),
                    style = stroke
                )

                drawLine(
                    color = color,
                    start = Offset(
                        w * 0.62f,
                        h * 0.62f
                    ),
                    end = Offset(
                        w * 0.88f,
                        h * 0.88f
                    ),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            TipoInicioIcono.FILTROS -> {

                val filtro = Path().apply {
                    moveTo(w * 0.12f, h * 0.15f)
                    lineTo(w * 0.88f, h * 0.15f)
                    lineTo(w * 0.60f, h * 0.52f)
                    lineTo(w * 0.60f, h * 0.86f)
                    lineTo(w * 0.40f, h * 0.73f)
                    lineTo(w * 0.40f, h * 0.52f)
                    close()
                }

                drawPath(
                    path = filtro,
                    color = color,
                    style = stroke
                )
            }

            TipoInicioIcono.NOTIFICACIONES -> {

                val campana = Path().apply {

                    moveTo(w * 0.15f, h * 0.75f)

                    lineTo(w * 0.22f, h * 0.60f)

                    cubicTo(
                        w * 0.25f, h * 0.48f,
                        w * 0.15f, h * 0.12f,
                        w * 0.50f, h * 0.12f
                    )

                    cubicTo(
                        w * 0.85f, h * 0.12f,
                        w * 0.75f, h * 0.48f,
                        w * 0.78f, h * 0.60f
                    )

                    lineTo(w * 0.85f, h * 0.75f)

                    close()
                }

                drawPath(
                    path = campana,
                    color = color,
                    style = stroke
                )

                drawCircle(
                    color = color,
                    radius = w * 0.07f,
                    center = Offset(
                        w * 0.50f,
                        h * 0.88f
                    )
                )
            }
        }
    }
}
