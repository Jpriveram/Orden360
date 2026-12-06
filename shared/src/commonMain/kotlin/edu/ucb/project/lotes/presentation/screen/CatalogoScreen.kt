package edu.ucb.project.lotes.presentation.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.ucb.project.auth.presentation.OrdenBackground
import edu.ucb.project.auth.presentation.OrdenBlue
import edu.ucb.project.auth.presentation.OrdenGold
import edu.ucb.project.auth.presentation.OrdenNavy
import edu.ucb.project.auth.presentation.OrdenSlate
import edu.ucb.project.lotes.presentation.components.LoteCard
import edu.ucb.project.lotes.presentation.viewmodel.CatalogoEvent
import edu.ucb.project.lotes.presentation.viewmodel.CatalogoState
import kotlinfirstproject.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun CatalogoScreen(
    state: CatalogoState,
    onEvent: (CatalogoEvent) -> Unit,
    onBuscarClick: () -> Unit,
    onLoteClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OrdenBackground)
            .testTag("catalogo_screen")
    ) {

        CatalogoHeader(
            state = state,
            onEvent = onEvent,
            onBuscarClick = onBuscarClick
        )
        if (state.idsFiltrados != null) {

            TextButton(
                onClick = {
                    onEvent(
                        CatalogoEvent.QuitarFiltrosAvanzados
                    )
                },
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(end = 12.dp)
                    .testTag("catalogo_quitar_filtros")
            ) {
                Text(
                    text = stringResource(
                        Res.string.catalogo_quitar_filtros
                    ),
                    color = OrdenBlue,
                    fontSize = 12.sp
                )
            }
        }

        when {

            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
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
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment =
                        Alignment.CenterHorizontally,
                    verticalArrangement =
                        Arrangement.Center
                ) {
                    Text(
                        text = stringResource(
                            Res.string.catalogo_error
                        ),
                        color = OrdenSlate
                    )

                    TextButton(
                        onClick = {
                            onEvent(
                                CatalogoEvent.Reintentar
                            )
                        }
                    ) {
                        Text(
                            text = stringResource(
                                Res.string.catalogo_reintentar
                            ),
                            color = OrdenGold
                        )
                    }
                }
            }

            state.lotesFiltrados.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(
                            Res.string.catalogo_sin_resultados
                        ),
                        color = OrdenSlate
                    )
                }
            }

            else -> {

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("catalogo_lista"),
                    contentPadding = PaddingValues(
                        horizontal = 20.dp,
                        vertical = 20.dp
                    ),
                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {

                    items(
                        items = state.lotesFiltrados,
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
                                    CatalogoEvent.ToggleFavorito(
                                        lote.id
                                    )
                                )
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag(
                                    "catalogo_lote_${lote.id}"
                                ),

                            imageHeight = 175.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogoHeader(
    state: CatalogoState,
    onEvent: (CatalogoEvent) -> Unit,
    onBuscarClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 20.dp,
                    end = 12.dp,
                    top = 6.dp
                ),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = stringResource(
                    Res.string.catalogo_titulo
                ),
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold,
                color = OrdenNavy,
                modifier = Modifier.weight(1f)
            )

            val buscarDescripcion = stringResource(
                Res.string.catalogo_buscar
            )

            IconButton(
                onClick = onBuscarClick,
                modifier = Modifier
                    .testTag("catalogo_buscar")
                    .semantics {
                        contentDescription =
                            buscarDescripcion
                    }
            ) {
                CatalogoSearchIcon()
            }
        }

        val zonas = listOf(
            null to stringResource(
                Res.string.catalogo_todas_zonas
            )
        ) + state.lotes
            .map { it.zona }
            .distinct()
            .sorted()
            .map { it to it }

        val precios = listOf(
            null to stringResource(
                Res.string.catalogo_todos_precios
            ),
            150000.0 to stringResource(
                Res.string.catalogo_precio_150
            ),
            250000.0 to stringResource(
                Res.string.catalogo_precio_250
            ),
            350000.0 to stringResource(
                Res.string.catalogo_precio_350
            ),
            500000.0 to stringResource(
                Res.string.catalogo_precio_500
            )
        )

        val superficies = listOf(
            null to stringResource(
                Res.string.catalogo_todas_superficies
            ),
            300 to stringResource(
                Res.string.catalogo_superficie_300
            ),
            450 to stringResource(
                Res.string.catalogo_superficie_450
            ),
            600 to stringResource(
                Res.string.catalogo_superficie_600
            )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(
                    rememberScrollState()
                )
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    bottom = 14.dp
                ),
            horizontalArrangement =
                Arrangement.spacedBy(8.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            CatalogoFiltro(
                etiqueta = stringResource(
                    Res.string.catalogo_zona
                ),
                opciones = zonas,
                seleccionado = state.zonaSeleccionada,
                destacado = true,
                testTag = "catalogo_filtro_zona",
                onSeleccionar = {
                    onEvent(
                        CatalogoEvent.SeleccionarZona(it)
                    )
                }
            )

            CatalogoFiltro(
                etiqueta = stringResource(
                    Res.string.catalogo_precio
                ),
                opciones = precios,
                seleccionado = state.precioMaximo,
                testTag = "catalogo_filtro_precio",
                onSeleccionar = {
                    onEvent(
                        CatalogoEvent.SeleccionarPrecio(it)
                    )
                }
            )

            CatalogoFiltro(
                etiqueta = stringResource(
                    Res.string.catalogo_superficie
                ),
                opciones = superficies,
                seleccionado = state.superficieMinima,
                testTag = "catalogo_filtro_superficie",
                onSeleccionar = {
                    onEvent(
                        CatalogoEvent.SeleccionarSuperficie(it)
                    )
                }
            )
        }

        HorizontalDivider(
            color = Color(0xFFE2E8F0),
            thickness = 1.dp
        )
    }
}

@Composable
private fun <T> CatalogoFiltro(
    etiqueta: String,
    opciones: List<Pair<T?, String>>,
    seleccionado: T?,
    testTag: String,
    destacado: Boolean = false,
    onSeleccionar: (T?) -> Unit
) {

    var expandido by remember {
        mutableStateOf(false)
    }

    val activo = seleccionado != null

    val fondo = if (activo || destacado) {
        OrdenGold
    } else {
        OrdenBackground
    }

    val colorTexto = if (activo || destacado) {
        OrdenNavy
    } else {
        OrdenSlate
    }

    val texto = if (activo) {
        opciones.firstOrNull {
            it.first == seleccionado
        }?.second ?: etiqueta
    } else {
        etiqueta
    }

    Box {

        Surface(
            onClick = {
                expandido = true
            },
            modifier = Modifier.testTag(testTag),
            shape = RoundedCornerShape(9.dp),
            color = fondo
        ) {

            Row(
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 8.dp
                ),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = texto,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorTexto
                )

                Spacer(Modifier.width(6.dp))

                Canvas(
                    modifier = Modifier.size(8.dp)
                ) {
                    drawLine(
                        color = colorTexto,
                        start = Offset(
                            0f,
                            size.height * 0.3f
                        ),
                        end = Offset(
                            size.width * 0.5f,
                            size.height * 0.7f
                        ),
                        strokeWidth = 1.7.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    drawLine(
                        color = colorTexto,
                        start = Offset(
                            size.width * 0.5f,
                            size.height * 0.7f
                        ),
                        end = Offset(
                            size.width,
                            size.height * 0.3f
                        ),
                        strokeWidth = 1.7.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        DropdownMenu(
            expanded = expandido,
            onDismissRequest = {
                expandido = false
            }
        ) {

            opciones.forEach { opcion ->

                DropdownMenuItem(
                    text = {
                        Text(
                            text = opcion.second,
                            color = if (
                                opcion.first == seleccionado
                            ) {
                                OrdenBlue
                            } else {
                                OrdenSlate
                            },
                            fontWeight = if (
                                opcion.first == seleccionado
                            ) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Normal
                            }
                        )
                    },
                    onClick = {
                        onSeleccionar(opcion.first)
                        expandido = false
                    }
                )
            }
        }
    }
}

@Composable
private fun CatalogoSearchIcon() {

    Canvas(
        modifier = Modifier.size(22.dp)
    ) {

        val w = size.width
        val h = size.height

        drawCircle(
            color = OrdenBlue,
            radius = w * 0.29f,
            center = Offset(
                w * 0.39f,
                h * 0.39f
            ),
            style = Stroke(
                width = 1.9.dp.toPx()
            )
        )

        drawLine(
            color = OrdenBlue,
            start = Offset(
                w * 0.60f,
                h * 0.60f
            ),
            end = Offset(
                w * 0.90f,
                h * 0.90f
            ),
            strokeWidth = 1.9.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
