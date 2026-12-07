package edu.ucb.project

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import edu.ucb.project.lotes.domain.model.Lote
import edu.ucb.project.lotes.presentation.screen.DetalleLoteScreen
import edu.ucb.project.lotes.presentation.screen.FiltrosScreen
import edu.ucb.project.lotes.presentation.viewmodel.DetalleLoteEvent
import edu.ucb.project.lotes.presentation.viewmodel.DetalleLoteState
import edu.ucb.project.lotes.presentation.viewmodel.FiltrosEvent
import edu.ucb.project.lotes.presentation.viewmodel.FiltrosState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DetalleFiltrosFlowTest {

    @get:Rule
    val compose = createComposeRule()

    private val lotePrueba = Lote(
        id = "100",
        titulo = "Terreno de Prueba Tiquipaya",
        tipo = "Lote residencial",
        zona = "Tiquipaya",
        ciudad = "Cochabamba",
        precio = 250000.0,
        superficieM2 = 500,
        estado = "EN VENTA",
        imagenUrl = "https://picsum.photos/seed/test/800/500",
        descripcion = "Excelente terreno plano en Tiquipaya con todos los servicios.",
        latitud = -17.34,
        longitud = -66.21,
        destacado = true
    )

    @Test
    fun filtrosScreenDisplaysAndInteractsWithFilters() {
        var queryIngresada = ""
        var zonaAlternada = ""
        var filtrosAplicados = false

        compose.setContent {
            var state by remember {
                mutableStateOf(
                    FiltrosState(
                        isLoading = false,
                        lotesOriginales = listOf(lotePrueba),
                        lotesFiltrados = listOf(lotePrueba)
                    )
                )
            }

            FiltrosScreen(
                state = state,
                onEvent = { event ->
                    when (event) {
                        is FiltrosEvent.OnQueryChanged -> {
                            queryIngresada = event.query
                            state = state.copy(searchQuery = event.query)
                        }
                        is FiltrosEvent.ToggleZona -> {
                            zonaAlternada = event.zona
                        }
                        else -> {}
                    }
                },
                onBack = {},
                onAplicarFiltros = { filtrosAplicados = true }
            )
        }

        compose.onNodeWithText("Filtros de Búsqueda").assertIsDisplayed()
        compose.onNodeWithText("BUSCAR TERRENO").assertIsDisplayed()
        compose.onNodeWithText("ZONA DE INTERÉS").assertIsDisplayed()
        compose.onNodeWithText("Tiquipaya").assertIsDisplayed()

        compose.onNodeWithContentDescription("Campo de búsqueda por ubicación o nombre")
            .performTextInput("Tiquipaya")
        assert(queryIngresada == "Tiquipaya")

        compose.onNodeWithText("Sacaba").performClick()
        assert(zonaAlternada == "Sacaba")

        compose.onNodeWithText("Aplicar filtros (1)", substring = true).performClick()
        assert(filtrosAplicados)
    }

    @Test
    fun detalleLoteScreenDisplaysLoteDetailsAndTogglesFavorite() {
        var favoritoToggled = false
        var contactoInmobiliariaClicked = false
        var whatsappClicked = false

        compose.setContent {
            var state by remember {
                mutableStateOf(
                    DetalleLoteState(
                        lote = lotePrueba,
                        esFavorito = false,
                        whatsappContacto = "+59176543210",
                        isLoading = false
                    )
                )
            }

            DetalleLoteScreen(
                state = state,
                onEvent = { event ->
                    if (event is DetalleLoteEvent.ToggleFavorito) {
                        favoritoToggled = true
                        state = state.copy(esFavorito = !state.esFavorito)
                    }
                },
                onBack = {},
                onContactarInmobiliaria = { contactoInmobiliariaClicked = true },
                onEscribirWhatsapp = { whatsappClicked = true }
            )
        }

        compose.onNodeWithText("Terreno de Prueba Tiquipaya").assertIsDisplayed()
        compose.onNodeWithText("EN VENTA").assertIsDisplayed()
        compose.onNodeWithText("Bs 250.000").assertIsDisplayed()
        compose.onNodeWithText("500 m²").assertIsDisplayed()
        compose.onNodeWithText("Excelente terreno plano en Tiquipaya con todos los servicios.").assertIsDisplayed()

        compose.onNodeWithContentDescription("Guardar terreno en favoritos").performClick()
        assert(favoritoToggled)

        compose.onNodeWithText("Contactar inmobiliaria").performScrollTo().performClick()
        assert(contactoInmobiliariaClicked)

        compose.onNodeWithText("Escribir por WhatsApp").performScrollTo().performClick()
        assert(whatsappClicked)
    }
}
