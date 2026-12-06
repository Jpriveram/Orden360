package edu.ucb.project.orden360

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.ucb.project.configuracion.data.fake.FakeConfiguracionRepository
import edu.ucb.project.configuracion.domain.usecase.ObtenerConfiguracionUseCase
import edu.ucb.project.favoritos.domain.FavoritosStore
import edu.ucb.project.lotes.data.fake.FakeLoteRepository
import edu.ucb.project.lotes.domain.model.Lote
import edu.ucb.project.lotes.domain.repository.LoteRepository
import edu.ucb.project.lotes.domain.usecase.ObtenerLotesUseCase
import edu.ucb.project.lotes.presentation.viewmodel.InicioEvent
import edu.ucb.project.lotes.presentation.viewmodel.InicioViewModel
import edu.ucb.project.lotes.presentation.viewmodel.CatalogoEvent
import edu.ucb.project.lotes.presentation.viewmodel.CatalogoViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class InicioCatalogoViewModelsTest {

    private val dispatcher = StandardTestDispatcher()

    private val modelos = mutableListOf<ViewModel>()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        modelos.forEach {
            it.viewModelScope.cancel()
        }

        dispatcher.scheduler.runCurrent()

        Dispatchers.resetMain()
    }

    private fun <T : ViewModel> track(model: T): T {
        modelos.add(model)
        return model
    }

    private fun crearInicio(
        repository: LoteRepository = FakeLoteRepository(),
        store: FavoritosStore = FavoritosStore()
    ): InicioViewModel {

        return track(
            InicioViewModel(
                ObtenerLotesUseCase(repository),
                ObtenerConfiguracionUseCase(
                    FakeConfiguracionRepository()
                ),
                store
            )
        )
    }

    private fun crearCatalogo(
        repository: LoteRepository = FakeLoteRepository(),
        store: FavoritosStore = FavoritosStore()
    ): CatalogoViewModel {

        return track(
            CatalogoViewModel(
                ObtenerLotesUseCase(repository),
                store
            )
        )
    }

    // UT-01: Inicio carga solamente terrenos destacados

    @Test
    fun inicioCargaSoloTerrenosDestacados() =
        runTest(dispatcher) {

            val model = crearInicio()

            runCurrent()

            val state = model.state.value

            assertFalse(state.isLoading)
            assertFalse(state.hasError)

            assertEquals(
                setOf("1", "2", "3", "8"),
                state.lotesDestacados.map {
                    it.id
                }.toSet()
            )

            assertTrue(
                state.lotesDestacados.all {
                    it.destacado
                }
            )
        }

    // UT-02: Inicio obtiene el banner promocional

    @Test
    fun inicioCargaBannerPromocional() =
        runTest(dispatcher) {

            val model = crearInicio()

            runCurrent()

            assertEquals(
                "¡Lotes con 10% de descuento en Tiquipaya!",
                model.state.value.bannerPromocion
            )
        }

    // UT-03: Agregar y quitar favoritos desde Inicio

    @Test
    fun inicioAgregaYQuitaFavorito() =
        runTest(dispatcher) {

            val model = crearInicio()

            runCurrent()

            model.emitEvent(
                InicioEvent.ToggleFavorito("1")
            )

            runCurrent()

            assertTrue(
                "1" in model.state.value.favoritosIds
            )

            model.emitEvent(
                InicioEvent.ToggleFavorito("1")
            )

            runCurrent()

            assertFalse(
                "1" in model.state.value.favoritosIds
            )
        }

    // UT-04: Manejar errores de carga

    @Test
    fun inicioManejaErrorDeCarga() =
        runTest(dispatcher) {

            val repository = RepositorioControlado()
            repository.debeFallar = true

            val model = crearInicio(
                repository = repository
            )

            runCurrent()

            assertTrue(model.state.value.hasError)

            assertFalse(model.state.value.isLoading)

            assertTrue(
                model.state.value.lotesDestacados.isEmpty()
            )
        }

    // UT-05: Recuperarse mediante reintento

    @Test
    fun inicioReintentaCargaCorrectamente() =
        runTest(dispatcher) {

            val repository = RepositorioControlado()
            repository.debeFallar = true

            val model = crearInicio(
                repository = repository
            )

            runCurrent()

            assertTrue(model.state.value.hasError)

            repository.debeFallar = false

            model.emitEvent(
                InicioEvent.Reintentar
            )

            runCurrent()

            assertFalse(model.state.value.hasError)

            assertFalse(model.state.value.isLoading)

            assertEquals(
                4,
                model.state.value.lotesDestacados.size
            )
        }

    // UT-06: Catálogo carga todos los terrenos

    @Test
    fun catalogoCargaTodosLosTerrenos() =
        runTest(dispatcher) {

            val model = crearCatalogo()

            runCurrent()

            assertFalse(model.state.value.isLoading)

            assertFalse(model.state.value.hasError)

            assertEquals(
                8,
                model.state.value.lotes.size
            )

            assertEquals(
                8,
                model.state.value.lotesFiltrados.size
            )
        }

    // UT-07: Filtrar por zona

    @Test
    fun catalogoFiltraPorZona() =
        runTest(dispatcher) {

            val model = crearCatalogo()

            runCurrent()

            model.emitEvent(
                CatalogoEvent.SeleccionarZona("Sacaba")
            )

            runCurrent()

            val resultados =
                model.state.value.lotesFiltrados

            assertEquals(
                setOf("3", "6"),
                resultados.map { it.id }.toSet()
            )

            assertTrue(
                resultados.all {
                    it.zona == "Sacaba"
                }
            )
        }

    // UT-08: Filtrar por precio máximo

    @Test
    fun catalogoFiltraPorPrecio() =
        runTest(dispatcher) {

            val model = crearCatalogo()

            runCurrent()

            model.emitEvent(
                CatalogoEvent.SeleccionarPrecio(
                    150000.0
                )
            )

            runCurrent()

            val resultados =
                model.state.value.lotesFiltrados

            assertEquals(
                setOf("3", "5"),
                resultados.map { it.id }.toSet()
            )

            assertTrue(
                resultados.all {
                    it.precio <= 150000.0
                }
            )
        }

    // UT-09: Filtrar por superficie mínima

    @Test
    fun catalogoFiltraPorSuperficie() =
        runTest(dispatcher) {

            val model = crearCatalogo()

            runCurrent()

            model.emitEvent(
                CatalogoEvent.SeleccionarSuperficie(
                    600
                )
            )

            runCurrent()

            val resultados =
                model.state.value.lotesFiltrados

            assertEquals(
                setOf("7", "8"),
                resultados.map { it.id }.toSet()
            )

            assertTrue(
                resultados.all {
                    it.superficieM2 >= 600
                }
            )
        }

    // UT-10: Combinar los tres filtros rápidos

    @Test
    fun catalogoCombinaFiltros() =
        runTest(dispatcher) {

            val model = crearCatalogo()

            runCurrent()

            model.emitEvent(
                CatalogoEvent.SeleccionarZona(
                    "Tiquipaya"
                )
            )

            model.emitEvent(
                CatalogoEvent.SeleccionarPrecio(
                    250000.0
                )
            )

            model.emitEvent(
                CatalogoEvent.SeleccionarSuperficie(
                    450
                )
            )

            runCurrent()

            assertEquals(
                listOf("2"),
                model.state.value.lotesFiltrados.map {
                    it.id
                }
            )
        }

    // UT-11: Manejar búsquedas sin resultados

    @Test
    fun catalogoManejaResultadosVacios() =
        runTest(dispatcher) {

            val model = crearCatalogo()

            runCurrent()

            model.emitEvent(
                CatalogoEvent.SeleccionarPrecio(
                    1000.0
                )
            )

            runCurrent()

            assertTrue(
                model.state.value.lotesFiltrados.isEmpty()
            )

            assertFalse(model.state.value.hasError)

            assertEquals(
                8,
                model.state.value.lotes.size
            )
        }

    // UT-12: Compartir favoritos entre Inicio y Catálogo

    @Test
    fun inicioYCatalogoCompartenFavoritos() =
        runTest(dispatcher) {

            val store = FavoritosStore()

            val inicio = crearInicio(
                store = store
            )

            val catalogo = crearCatalogo(
                store = store
            )

            runCurrent()

            inicio.emitEvent(
                InicioEvent.ToggleFavorito("1")
            )

            runCurrent()

            assertTrue(
                "1" in inicio.state.value.favoritosIds
            )

            assertTrue(
                "1" in catalogo.state.value.favoritosIds
            )

            catalogo.emitEvent(
                CatalogoEvent.ToggleFavorito("1")
            )

            runCurrent()

            assertFalse(
                "1" in inicio.state.value.favoritosIds
            )

            assertFalse(
                "1" in catalogo.state.value.favoritosIds
            )
        }

    // UT-13: Recibir resultados de filtros avanzados

    @Test
    fun catalogoRecibeResultadosDeBusqueda() =
        runTest(dispatcher) {

            val model = crearCatalogo()

            runCurrent()

            model.emitEvent(
                CatalogoEvent.InicializarRuta(
                    zona = null,
                    ids = setOf("3", "6")
                )
            )

            runCurrent()

            assertEquals(
                setOf("3", "6"),
                model.state.value.lotesFiltrados.map {
                    it.id
                }.toSet()
            )
        }

    // UT-14: Quitar filtros avanzados

    @Test
    fun catalogoQuitaFiltrosAvanzados() =
        runTest(dispatcher) {

            val model = crearCatalogo()

            runCurrent()

            model.emitEvent(
                CatalogoEvent.InicializarRuta(
                    zona = null,
                    ids = setOf("3")
                )
            )

            runCurrent()

            assertEquals(
                1,
                model.state.value.lotesFiltrados.size
            )

            model.emitEvent(
                CatalogoEvent.QuitarFiltrosAvanzados
            )

            runCurrent()

            assertNull(
                model.state.value.idsFiltrados
            )

            assertEquals(
                8,
                model.state.value.lotesFiltrados.size
            )
        }

    // Repositorio exclusivo para simular errores en pruebas

    private class RepositorioControlado(
        private val base: LoteRepository =
            FakeLoteRepository()
    ) : LoteRepository by base {

        var debeFallar = false

        override suspend fun obtenerLotes():
            Result<List<Lote>> {

            return if (debeFallar) {

                Result.failure(
                    IllegalStateException(
                        "Error simulado de conexión"
                    )
                )

            } else {

                base.obtenerLotes()
            }
        }
    }
}
