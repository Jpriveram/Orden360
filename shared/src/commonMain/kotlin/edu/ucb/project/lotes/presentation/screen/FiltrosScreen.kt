package edu.ucb.project.lotes.presentation.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.ucb.project.auth.presentation.OrdenBackground
import edu.ucb.project.auth.presentation.OrdenBlue
import edu.ucb.project.auth.presentation.OrdenGold
import edu.ucb.project.auth.presentation.OrdenNavy
import edu.ucb.project.auth.presentation.OrdenSlate
import edu.ucb.project.lotes.presentation.viewmodel.FiltrosEvent
import edu.ucb.project.lotes.presentation.viewmodel.FiltrosState
import kotlinfirstproject.shared.generated.resources.Res
import kotlinfirstproject.shared.generated.resources.orden_back
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private val FiltroBorder = Color(0xFFCBD5E1)
private val FiltroCardBorder = Color(0xFFE2E8F0)

@Composable
fun FiltrosScreen(
    state: FiltrosState,
    onEvent: (FiltrosEvent) -> Unit,
    onBack: () -> Unit,
    onAplicarFiltros: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OrdenBackground)
            .imePadding()
    ) {
        // Encabezado
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .semantics { contentDescription = "Volver" }
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(Color.White, RoundedCornerShape(10.dp))
                        .border(1.dp, FiltroCardBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(Res.drawable.orden_back),
                        contentDescription = "Volver",
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Text(
                text = "Filtros de Búsqueda",
                fontSize = 18.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold,
                color = OrdenNavy,
                textAlign = TextAlign.Center
            )

            if (state.searchQuery.isNotBlank() ||
                state.zonasSeleccionadas.isNotEmpty() ||
                state.precioRangoActual != state.precioMinLimite..state.precioMaxLimite ||
                state.superficieRangoActual != state.superficieMinLimite..state.superficieMaxLimite
            ) {
                TextButton(
                    onClick = { onEvent(FiltrosEvent.RestablecerFiltros) },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .semantics { contentDescription = "Limpiar todos los filtros" }
                ) {
                    Text(
                        text = "Limpiar",
                        color = OrdenBlue,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = OrdenGold)
                }
            }

            state.errorMessage != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = state.errorMessage,
                        color = OrdenSlate,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { onEvent(FiltrosEvent.Reintentar) },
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
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Campo de búsqueda
                    CampoBusqueda(
                        query = state.searchQuery,
                        onQueryChange = { onEvent(FiltrosEvent.OnQueryChanged(it)) },
                        onLimpiar = { onEvent(FiltrosEvent.LimpiarQuery) }
                    )

                    // Sección ZONA DE INTERÉS
                    SeccionZonas(
                        zonasDisponibles = state.zonasDisponibles,
                        zonasSeleccionadas = state.zonasSeleccionadas,
                        onToggleZona = { onEvent(FiltrosEvent.ToggleZona(it)) }
                    )

                    // Sección RANGO DE PRECIO
                    SeccionRangoPrecio(
                        rangoActual = state.precioRangoActual,
                        minLimite = state.precioMinLimite,
                        maxLimite = state.precioMaxLimite,
                        onRangoChange = { onEvent(FiltrosEvent.OnRangoPrecioChanged(it)) }
                    )

                    // Sección SUPERFICIE
                    SeccionRangoSuperficie(
                        rangoActual = state.superficieRangoActual,
                        minLimite = state.superficieMinLimite,
                        maxLimite = state.superficieMaxLimite,
                        onRangoChange = { onEvent(FiltrosEvent.OnRangoSuperficieChanged(it)) }
                    )

                    // Indicador de resultados
                    ResumenResultados(
                        cantidadFiltrados = state.lotesFiltrados.size,
                        totalDisponibles = state.lotesOriginales.size
                    )

                    Spacer(Modifier.height(8.dp))

                    // Botón "Aplicar filtros"
                    Button(
                        onClick = onAplicarFiltros,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .semantics { contentDescription = "Aplicar filtros" },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrdenGold,
                            contentColor = OrdenNavy
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Text(
                            text = "Aplicar filtros (${state.lotesFiltrados.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun CampoBusqueda(
    query: String,
    onQueryChange: (String) -> Unit,
    onLimpiar: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "BUSCAR TERRENO",
            color = OrdenNavy,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )

        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = TextStyle(
                color = OrdenNavy,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            ),
            cursorBrush = SolidColor(OrdenNavy),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Search
            ),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Campo de búsqueda por ubicación o nombre" },
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(Color.White, shape)
                        .border(1.dp, FiltroBorder, shape)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconoLupa(Modifier.size(18.dp), OrdenBlue)

                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Tiquipaya, Cochabamba",
                                color = OrdenSlate,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                        innerTextField()
                    }

                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = onLimpiar,
                            modifier = Modifier
                                .size(24.dp)
                                .semantics { contentDescription = "Limpiar texto de búsqueda" }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(Color(0xFFE2E8F0), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "✕",
                                    color = OrdenNavy,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeccionZonas(
    zonasDisponibles: List<String>,
    zonasSeleccionadas: Set<String>,
    onToggleZona: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ZONA DE INTERÉS",
                color = OrdenNavy,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )

            if (zonasSeleccionadas.isNotEmpty()) {
                Text(
                    text = "${zonasSeleccionadas.size} seleccionada(s)",
                    color = OrdenGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            zonasDisponibles.forEach { zona ->
                val seleccionada = zona in zonasSeleccionadas
                val chipShape = RoundedCornerShape(20.dp)

                Box(
                    modifier = Modifier
                        .clip(chipShape)
                        .background(if (seleccionada) OrdenNavy else Color.White)
                        .border(
                            1.dp,
                            if (seleccionada) OrdenNavy else FiltroBorder,
                            chipShape
                        )
                        .clickable { onToggleZona(zona) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .semantics { contentDescription = "Zona $zona, ${if (seleccionada) "seleccionada" else "no seleccionada"}" },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (seleccionada) {
                            Text(
                                text = "✓",
                                color = OrdenGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = zona,
                            color = if (seleccionada) Color.White else OrdenNavy,
                            fontSize = 13.sp,
                            fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeccionRangoPrecio(
    rangoActual: ClosedFloatingPointRange<Float>,
    minLimite: Float,
    maxLimite: Float,
    onRangoChange: (ClosedFloatingPointRange<Float>) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, FiltroCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RANGO DE PRECIO",
                    color = OrdenNavy,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )

                Text(
                    text = "${formatearPrecio(rangoActual.start.toDouble())} - ${formatearPrecio(rangoActual.endInclusive.toDouble())}",
                    color = OrdenBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            RangeSlider(
                value = rangoActual,
                onValueChange = onRangoChange,
                valueRange = minLimite..maxLimite,
                colors = SliderDefaults.colors(
                    thumbColor = OrdenGold,
                    activeTrackColor = OrdenGold,
                    inactiveTrackColor = Color(0xFFE2E8F0)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Rango de precio en bolivianos" }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatearPrecio(minLimite.toDouble()),
                    color = OrdenSlate,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal
                )
                Text(
                    text = formatearPrecio(maxLimite.toDouble()),
                    color = OrdenSlate,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun SeccionRangoSuperficie(
    rangoActual: ClosedFloatingPointRange<Float>,
    minLimite: Float,
    maxLimite: Float,
    onRangoChange: (ClosedFloatingPointRange<Float>) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, FiltroCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SUPERFICIE",
                    color = OrdenNavy,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )

                Text(
                    text = "${rangoActual.start.roundToInt()} m² - ${rangoActual.endInclusive.roundToInt()} m²",
                    color = OrdenBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            RangeSlider(
                value = rangoActual,
                onValueChange = onRangoChange,
                valueRange = minLimite..maxLimite,
                colors = SliderDefaults.colors(
                    thumbColor = OrdenGold,
                    activeTrackColor = OrdenGold,
                    inactiveTrackColor = Color(0xFFE2E8F0)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Rango de superficie en metros cuadrados" }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${minLimite.roundToInt()} m²",
                    color = OrdenSlate,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal
                )
                Text(
                    text = "${maxLimite.roundToInt()} m²",
                    color = OrdenSlate,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun ResumenResultados(
    cantidadFiltrados: Int,
    totalDisponibles: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (cantidadFiltrados > 0) Color(0xFFF1F5F9) else Color(0xFFFEF2F2)
        ),
        border = BorderStroke(
            1.dp,
            if (cantidadFiltrados > 0) Color(0xFFCBD5E1) else Color(0xFFFCA5A5)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (cantidadFiltrados > 0) {
                    "Se encontraron $cantidadFiltrados de $totalDisponibles terrenos disponibes."
                } else {
                    "No se encontraron terrenos con los filtros seleccionados."
                },
                color = if (cantidadFiltrados > 0) OrdenNavy else Color(0xFFB91C1C),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun IconoLupa(modifier: Modifier = Modifier, color: Color = OrdenBlue) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val radius = w * 0.35f
        val center = androidx.compose.ui.geometry.Offset(w * 0.4f, h * 0.4f)

        drawCircle(
            color = color,
            radius = radius,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
        )

        val handleStart = androidx.compose.ui.geometry.Offset(w * 0.65f, h * 0.65f)
        val handleEnd = androidx.compose.ui.geometry.Offset(w * 0.95f, h * 0.95f)

        drawLine(
            color = color,
            start = handleStart,
            end = handleEnd,
            strokeWidth = 2.5.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round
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
