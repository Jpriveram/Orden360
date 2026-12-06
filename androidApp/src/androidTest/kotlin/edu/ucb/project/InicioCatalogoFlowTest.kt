package edu.ucb.project

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import edu.ucb.project.lotes.domain.model.Lote
import edu.ucb.project.lotes.presentation.components.OrdenBottomBar
import edu.ucb.project.lotes.presentation.components.OrdenTab
import edu.ucb.project.lotes.presentation.screen.InicioScreen
import edu.ucb.project.lotes.presentation.screen.CatalogoScreen
import edu.ucb.project.lotes.presentation.viewmodel.InicioEvent
import edu.ucb.project.lotes.presentation.viewmodel.InicioState
import edu.ucb.project.lotes.presentation.viewmodel.CatalogoEvent
import edu.ucb.project.lotes.presentation.viewmodel.CatalogoState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InicioCatalogoFlowTest {

    @get:Rule
    val compose = createComposeRule()

    private val loteCeibos = Lote(
        id = "1",
        titulo = "Condominio Los Ceibos",
        tipo = "Lote residencial",
        zona = "Tiquipaya",
        ciudad = "Cochabamba",
        precio = 345000.0,
        superficieM2 = 520,
        estado = "EN VENTA",
        imagenUrl = "",
        descripcion = "Terreno de prueba",
        latitud = -17.338,
        longitud = -66.215,
        destacado = true
    )

    private val loteTiquipaya = loteCeibos.copy(
        id = "2",
        titulo = "Terreno Residencial Tiquipaya",
        precio = 185000.0,
        superficieM2 = 450
    )

    private val loteSacaba = loteCeibos.copy(
        id = "3",
        titulo = "Lote Urbano Sacaba",
        zona = "Sacaba",
        precio = 120000.0,
        superficieM2 = 350
    )

    private val lotesPrueba = listOf(
        loteCeibos,
        loteTiquipaya,
        loteSacaba
    )

    // UI-01: Visualizar los elementos de Inicio

    @Test
    fun inicioMuestraContenidoPrincipal() {

        compose.setContent {

            InicioPrueba(
                state = InicioState(
                    lotesDestacados = listOf(loteCeibos),
                    bannerPromocion = "Promoción de prueba"
                )
            )
        }

        compose.onNodeWithText("Carlos Mendoza")
            .assertIsDisplayed()

        compose.onNodeWithText("Hola, de nuevo")
            .assertIsDisplayed()

        compose.onNodeWithText("Promoción de prueba")
            .assertIsDisplayed()

        compose.onNodeWithText("Terrenos Destacados")
            .assertIsDisplayed()

        compose.onNodeWithText("Condominio Los Ceibos")
            .assertIsDisplayed()

        compose.onNodeWithText("Bs 345.000")
            .assertIsDisplayed()

        compose.onNodeWithText("520 m²")
            .assertIsDisplayed()
    }

    // UI-02: Accesos al catálogo desde Inicio

    @Test
    fun inicioPermiteVerTodosYSeleccionarZona() {

        var verTodos = false
        var zonaElegida = ""

        compose.setContent {

            InicioPrueba(
                state = InicioState(
                    lotesDestacados = listOf(loteCeibos)
                ),
                onVerTodosClick = {
                    verTodos = true
                },
                onZonaClick = {
                    zonaElegida = it
                }
            )
        }

        compose.onNodeWithText("Ver todos")
            .performClick()

        compose.runOnIdle {
            assertTrue(verTodos)
        }

        compose.onNodeWithText("Sacaba")
            .performScrollTo()
            .performClick()

        compose.runOnIdle {
            assertEquals("Sacaba", zonaElegida)
        }
    }

    // UI-03: Interacción con el botón de favoritos

    @Test
    fun inicioPermiteMarcarYDesmarcarFavorito() {

        compose.setContent {

            var state by remember {
                mutableStateOf(
                    InicioState(
                        lotesDestacados = listOf(loteCeibos)
                    )
                )
            }

            InicioPrueba(
                state = state,
                onEvent = { event ->

                    if (event is InicioEvent.ToggleFavorito) {

                        val ids = state.favoritosIds

                        state = state.copy(
                            favoritosIds = if (
                                event.loteId in ids
                            ) {
                                ids - event.loteId
                            } else {
                                ids + event.loteId
                            }
                        )
                    }
                }
            )
        }

        compose.onNodeWithContentDescription(
            "Agregar a favoritos",
            useUnmergedTree = true
        ).performClick()

        compose.onNodeWithContentDescription(
            "Eliminar de favoritos",
            useUnmergedTree = true
        ).assertIsDisplayed()

        compose.onNodeWithContentDescription(
            "Eliminar de favoritos",
            useUnmergedTree = true
        ).performClick()

        compose.onNodeWithContentDescription(
            "Agregar a favoritos",
            useUnmergedTree = true
        ).assertIsDisplayed()
    }

    // UI-04: Visualizar y seleccionar un terreno

    @Test
    fun catalogoMuestraYSeleccionaTerreno() {

        var loteSeleccionado = ""

        compose.setContent {

            CatalogoScreen(
                state = CatalogoState(
                    lotes = listOf(loteCeibos)
                ),
                onEvent = {},
                onBuscarClick = {},
                onLoteClick = {
                    loteSeleccionado = it
                }
            )
        }

        compose.onNodeWithText("Catálogo")
            .assertIsDisplayed()

        compose.onNodeWithText("Condominio Los Ceibos")
            .assertIsDisplayed()

        compose.onNodeWithText("Bs 345.000")
            .assertIsDisplayed()

        compose.onNodeWithTag("catalogo_lote_1")
            .performClick()

        compose.runOnIdle {
            assertEquals("1", loteSeleccionado)
        }
    }

    // UI-05: Filtro rápido por zona

    @Test
    fun catalogoPermiteFiltrarPorZona() {

        compose.setContent {
            CatalogoInteractivo()
        }

        compose.onNodeWithTag("catalogo_filtro_zona")
            .performClick()

        compose.onNodeWithText("Sacaba")
            .performClick()

        compose.onNodeWithText("Lote Urbano Sacaba")
            .assertIsDisplayed()

        compose.onNodeWithText("Condominio Los Ceibos")
            .assertDoesNotExist()

        compose.onNodeWithText(
            "Terreno Residencial Tiquipaya"
        ).assertDoesNotExist()
    }

    // UI-06: Combinar precio y superficie

    @Test
    fun catalogoPermiteCombinarFiltros() {

        compose.setContent {
            CatalogoInteractivo()
        }

        compose.onNodeWithTag("catalogo_filtro_precio")
            .performClick()

        compose.onNodeWithText("Hasta Bs 250.000")
            .performClick()

        compose.onNodeWithTag(
            "catalogo_filtro_superficie"
        ).performScrollTo()
            .performClick()

        compose.onNodeWithText("Desde 450 m²")
            .performClick()

        compose.onNodeWithText(
            "Terreno Residencial Tiquipaya"
        ).assertIsDisplayed()

        compose.onNodeWithText("Condominio Los Ceibos")
            .assertDoesNotExist()

        compose.onNodeWithText("Lote Urbano Sacaba")
            .assertDoesNotExist()
    }

    // UI-07: Manejar error y emitir reintento

    @Test
    fun catalogoMuestraErrorYPermiteReintentar() {

        var reintento = false

        compose.setContent {

            CatalogoScreen(
                state = CatalogoState(
                    hasError = true
                ),
                onEvent = { event ->

                    if (event == CatalogoEvent.Reintentar) {
                        reintento = true
                    }
                },
                onBuscarClick = {},
                onLoteClick = {}
            )
        }

        compose.onNodeWithText(
            "No se pudieron cargar los terrenos."
        ).assertIsDisplayed()

        compose.onNodeWithText("Reintentar")
            .performClick()

        compose.runOnIdle {
            assertTrue(reintento)
        }
    }

    // UI-08: Selección de pestañas inferiores

    @Test
    fun barraInferiorPermiteCambiarPestana() {

        compose.setContent {

            var tab by remember {
                mutableStateOf(OrdenTab.INICIO)
            }

            OrdenBottomBar(
                selectedTab = tab,
                onTabSelected = {
                    tab = it
                }
            )
        }

        compose.onNodeWithTag("orden_tab_INICIO")
            .assertIsSelected()

        compose.onNodeWithTag("orden_tab_CATALOGO")
            .performClick()
            .assertIsSelected()

        compose.onNodeWithTag("orden_tab_FAVORITOS")
            .performClick()
            .assertIsSelected()

        compose.onNodeWithTag("orden_tab_PERFIL")
            .performClick()
            .assertIsSelected()

        compose.onNodeWithTag("orden_tab_INICIO")
            .performClick()
            .assertIsSelected()
    }

    // Componente auxiliar para probar Inicio

    @Composable
    private fun InicioPrueba(
        state: InicioState,
        onEvent: (InicioEvent) -> Unit = {},
        onVerTodosClick: () -> Unit = {},
        onZonaClick: (String) -> Unit = {}
    ) {

        InicioScreen(
            state = state,
            nombreUsuario = "Carlos Mendoza",
            onEvent = onEvent,
            onBuscarClick = {},
            onFiltrosClick = {},
            onVerTodosClick = onVerTodosClick,
            onLoteClick = {},
            onZonaClick = onZonaClick,
            onNotificacionesClick = {}
        )
    }

    // Componente auxiliar para probar filtros rápidos

    @Composable
    private fun CatalogoInteractivo() {

        var state by remember {
            mutableStateOf(
                CatalogoState(
                    lotes = lotesPrueba
                )
            )
        }

        CatalogoScreen(
            state = state,
            onEvent = { event ->

                when (event) {

                    is CatalogoEvent.SeleccionarZona -> {
                        state = state.copy(
                            zonaSeleccionada = event.zona
                        )
                    }

                    is CatalogoEvent.SeleccionarPrecio -> {
                        state = state.copy(
                            precioMaximo = event.precioMaximo
                        )
                    }

                    is CatalogoEvent.SeleccionarSuperficie -> {
                        state = state.copy(
                            superficieMinima =
                                event.superficieMinima
                        )
                    }

                    else -> Unit
                }
            },
            onBuscarClick = {},
            onLoteClick = {}
        )
    }
}
