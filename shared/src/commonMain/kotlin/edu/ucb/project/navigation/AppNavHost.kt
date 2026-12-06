package edu.ucb.project.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import edu.ucb.project.auth.presentation.OrdenBackground
import edu.ucb.project.auth.presentation.OrdenNavy
import edu.ucb.project.exchangerate.presentation.screen.AddExchangeRateScreen
import edu.ucb.project.exchangerate.presentation.screen.ExchangeRateScreen
import edu.ucb.project.login.presentation.screen.LoginDestination
import edu.ucb.project.perfil.presentation.screen.PerfilDestination
import edu.ucb.project.perfil.presentation.viewmodel.PerfilDatos
import edu.ucb.project.register.presentation.screen.RegisterDestination
import edu.ucb.project.user_search.presentation.screen.UserSearchScreen
import edu.ucb.project.welcome.presentation.WelcomeScreen
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Column
import edu.ucb.project.lotes.presentation.components.OrdenBottomBar
import edu.ucb.project.lotes.presentation.components.OrdenTab
import edu.ucb.project.lotes.presentation.screen.InicioDestination
import androidx.navigation.toRoute
import edu.ucb.project.lotes.presentation.screen.CatalogoDestination
import edu.ucb.project.favoritos.presentation.screen.FavoritosDestination
import edu.ucb.project.favoritos.domain.FavoritosStore
import org.koin.compose.koinInject
import edu.ucb.project.lotes.presentation.screen.DetalleLoteDestination
import edu.ucb.project.consultas.presentation.screen.ContactoDestination
import edu.ucb.project.consultas.presentation.screen.MisConsultasDestination
import edu.ucb.project.consultas.presentation.viewmodel.ContactoDatos
import edu.ucb.project.lotes.presentation.screen.FiltrosDestination

@Composable
fun AppNavHost(
    startDestination: NavRoute = NavRoute.ExchangeRateList,
    onWelcomeChanged: (Boolean) -> Unit = {},
) {
    val navController = rememberNavController()
    var sessionName by rememberSaveable { mutableStateOf("") }
    var sessionEmail by rememberSaveable { mutableStateOf("") }
    var sessionPhone by rememberSaveable { mutableStateOf("") }
    val favoritosStore: FavoritosStore = koinInject()

    // Restaura la cuenta activa si Android recrea la Activity.
    LaunchedEffect(sessionEmail, favoritosStore) {
        favoritosStore.seleccionarUsuario(sessionEmail)
    }

    fun navigateFromInicio(destination: NavRoute) {
        navController.navigate(destination) {
            popUpTo<NavRoute.Inicio> { inclusive = false }
            launchSingleTop = true
        }
    }

    val entry by navController.currentBackStackEntryAsState()
    val showingWelcome = entry?.destination?.hasRoute<NavRoute.Welcome>()
        ?: (startDestination == NavRoute.Welcome)
    SideEffect { onWelcomeChanged(showingWelcome) }

    NavHost(navController = navController, startDestination = startDestination) {
        composable<NavRoute.Welcome> {
            AuthDestination(welcome = true) { WelcomeScreen() }
            LaunchedEffect(Unit) {
                delay(1_500)
                navController.navigate(NavRoute.LogIn) {
                    popUpTo<NavRoute.Welcome> { inclusive = true }
                    launchSingleTop = true
                }
            }
        }

        composable<NavRoute.LogIn> {
            AuthDestination {
                LoginDestination(
                    onRegister = {
                        navController.navigate(NavRoute.Register) { launchSingleTop = true }
                    },
                    onAuthenticated = { user ->
                        sessionName = user.fullName
                        sessionEmail = user.username
                        sessionPhone = user.phone
                        favoritosStore.seleccionarUsuario(user.username)
                        navController.navigate(NavRoute.Inicio) {
                            popUpTo<NavRoute.LogIn> {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
                )
            }
        }

        composable<NavRoute.Register> {
            AuthDestination {
                RegisterDestination(onBack = { navController.popBackStack() })
            }
        }

        composable<NavRoute.UserSearch> {
            UserSearchScreen()
        }

        composable<NavRoute.ExchangeRateList> {
            ExchangeRateScreen(navController)
        }

        composable<NavRoute.ExchangeRateAdd> {
            AddExchangeRateScreen(navController)
        }
        composable<NavRoute.Inicio> {
            AuthDestination {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    InicioDestination(
                        nombreUsuario = sessionName.ifBlank { sessionEmail.ifBlank { "Usuario" } },

                        onBuscarClick = {
                            navController.navigate(NavRoute.Filtros) {
                                launchSingleTop = true
                            }
                        },

                        onFiltrosClick = {
                            navController.navigate(NavRoute.Filtros) {
                                launchSingleTop = true
                            }
                        },

                        onVerTodosClick = {
                            navController.navigate(
                                NavRoute.Catalogo()
                            ) {
                                launchSingleTop = true
                            }
                        },

                        onLoteClick = { loteId ->
                            navController.navigate(
                                NavRoute.DetalleLote(loteId)
                            ) {
                                launchSingleTop = true
                            }
                        },

                        onZonaClick = { zona ->
                            navController.navigate(
                                NavRoute.Catalogo(zona = zona)
                            ) {
                                launchSingleTop = true
                            }
                        },

                        onNotificacionesClick = {},

                        modifier = Modifier.weight(1f)
                    )

                    OrdenBottomBar(
                        selectedTab = OrdenTab.INICIO,
                        onTabSelected = { tab ->
                            when (tab) {

                                OrdenTab.CATALOGO -> {
                                    navController.navigate(
                                        NavRoute.Catalogo()
                                    ) {
                                        launchSingleTop = true
                                    }
                                }

                                OrdenTab.FAVORITOS -> {
                                    navController.navigate(
                                        NavRoute.Favoritos
                                    ) {
                                        launchSingleTop = true
                                    }
                                }

                                OrdenTab.PERFIL -> navigateFromInicio(NavRoute.Perfil)

                                else -> Unit
                            }
                        }
                    )
                }
            }
        }
        composable<NavRoute.Catalogo> { backStackEntry ->

            val ruta = backStackEntry.toRoute<NavRoute.Catalogo>()

            AuthDestination {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    CatalogoDestination(
                        zonaInicial = ruta.zona,

                        idsFiltrados = ruta.idsFiltrados,

                        onBuscarClick = {
                            navController.navigate(NavRoute.Filtros) {
                                launchSingleTop = true
                            }
                        },

                        onLoteClick = { loteId ->
                            navController.navigate(
                                NavRoute.DetalleLote(loteId)
                            ) {
                                launchSingleTop = true
                            }
                        },

                        modifier = Modifier.weight(1f)
                    )

                    OrdenBottomBar(
                        selectedTab = OrdenTab.CATALOGO,
                        onTabSelected = { tab ->
                            when (tab) {

                                OrdenTab.INICIO -> {
                                    navController.popBackStack()
                                }

                                OrdenTab.FAVORITOS -> {
                                    navController.navigate(
                                        NavRoute.Favoritos
                                    ) {
                                        popUpTo<NavRoute.Inicio> {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                }

                                OrdenTab.PERFIL -> navigateFromInicio(NavRoute.Perfil)

                                else -> Unit
                            }
                        }
                    )
                }
            }
        }
        composable<NavRoute.Favoritos> {
            AuthDestination {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    ) {
                        FavoritosDestination(
                            onLoteClick = { loteId ->
                                navController.navigate(
                                    NavRoute.DetalleLote(loteId)
                                ) {
                                    launchSingleTop = true
                                }
                            },

                            onCatalogoClick = {
                                navController.navigate(
                                    NavRoute.Catalogo()
                                ) {
                                    popUpTo<NavRoute.Inicio> {
                                        inclusive = false
                                    }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    OrdenBottomBar(
                        selectedTab = OrdenTab.FAVORITOS,
                        onTabSelected = { tab ->
                            when (tab) {

                                OrdenTab.INICIO -> {
                                    navController.popBackStack<NavRoute.Inicio>(
                                        inclusive = false
                                    )
                                }

                                OrdenTab.CATALOGO -> {
                                    navController.navigate(
                                        NavRoute.Catalogo()
                                    ) {
                                        popUpTo<NavRoute.Inicio> {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                }

                                OrdenTab.PERFIL -> navigateFromInicio(NavRoute.Perfil)

                                else -> Unit
                            }
                        }
                    )
                }
            }
        }
        composable<NavRoute.Perfil> {
            AuthDestination {
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f).fillMaxSize()) {
                        PerfilDestination(
                            datos = PerfilDatos(
                                nombre = sessionName,
                                correo = sessionEmail,
                                telefono = sessionPhone,
                            ),
                            onFavoritosClick = { navigateFromInicio(NavRoute.Favoritos) },
                            onConsultasClick = {
                                navController.navigate(NavRoute.MisConsultas) { launchSingleTop = true }
                            },
                            onConfiguracionClick = {},
                            onNotificacionesClick = {},
                            onCerrarSesion = {
                                favoritosStore.cerrarSesion()
                                sessionName = ""
                                sessionEmail = ""
                                sessionPhone = ""
                                navController.navigate(NavRoute.LogIn) {
                                    popUpTo<NavRoute.Inicio> { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                        )
                    }

                    OrdenBottomBar(
                        selectedTab = OrdenTab.PERFIL,
                        onTabSelected = { tab ->
                            when (tab) {
                                OrdenTab.INICIO -> navController.popBackStack<NavRoute.Inicio>(inclusive = false)
                                OrdenTab.CATALOGO -> navigateFromInicio(NavRoute.Catalogo())
                                OrdenTab.FAVORITOS -> navigateFromInicio(NavRoute.Favoritos)
                                OrdenTab.PERFIL -> Unit
                            }
                        },
                    )
                }
            }
        }
        composable<NavRoute.DetalleLote> { backStackEntry ->

            val ruta =
                backStackEntry.toRoute<NavRoute.DetalleLote>()

            AuthDestination {
                DetalleLoteDestination(
                    loteId = ruta.loteId,

                    onBack = {
                        navController.popBackStack()
                    },

                    onContactarInmobiliaria = { loteId, _ ->
                        navController.navigate(
                            NavRoute.Contacto(loteId)
                        ) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
        composable<NavRoute.Contacto> { backStackEntry ->

            val ruta =
                backStackEntry.toRoute<NavRoute.Contacto>()

            AuthDestination {
                ContactoDestination(
                    loteId = ruta.loteId,
                    datos = ContactoDatos(sessionName, sessionEmail, sessionPhone),

                    onBack = {
                        navController.popBackStack()
                    },

                    onConsultaEnviada = {
                        navController.popBackStack()
                    }
                )
            }
        }
        composable<NavRoute.MisConsultas> {
            AuthDestination {
                MisConsultasDestination(
                    correo = sessionEmail,
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable<NavRoute.Filtros> {

            AuthDestination {

                FiltrosDestination(
                    onBack = {
                        navController.popBackStack()
                    },

                    onAplicarFiltros = { lotes ->

                        val ids = lotes.joinToString(",") {
                            it.id
                        }

                        navController.navigate(
                            NavRoute.Catalogo(
                                idsFiltrados = ids
                            )
                        ) {
                            popUpTo<NavRoute.Inicio> {
                                inclusive = false
                            }

                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AuthDestination(welcome: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = lightColorScheme()) {
        Box(
            Modifier.fillMaxSize()
                .background(if (welcome) OrdenNavy else OrdenBackground)
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) { content() }
    }
}
