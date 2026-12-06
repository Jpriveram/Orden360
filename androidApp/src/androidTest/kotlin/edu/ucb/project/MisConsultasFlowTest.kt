package edu.ucb.project

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import edu.ucb.project.consultas.domain.model.Consulta
import edu.ucb.project.consultas.presentation.screen.MisConsultasScreen
import edu.ucb.project.consultas.presentation.viewmodel.MisConsultasState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MisConsultasFlowTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun muestraConsultaRegistrada() {
        val consulta = Consulta("1", "1", "Lote de prueba", "Carlos", "carlos@example.com",
            "76543210", "Deseo una visita", "2026-12-06")
        compose.setContent {
            MaterialTheme {
                MisConsultasScreen(MisConsultasState(correo = consulta.correo,
                    consultas = listOf(consulta), isLoading = false), {}, {})
            }
        }
        compose.onNodeWithText("1 consulta").assertIsDisplayed()
        compose.onNodeWithText("Lote de prueba").assertIsDisplayed()
        compose.onNodeWithText("Deseo una visita").assertIsDisplayed()
    }

    @Test
    fun muestraEstadoVacio() {
        compose.setContent {
            MaterialTheme {
                MisConsultasScreen(MisConsultasState(correo = "carlos@example.com", isLoading = false), {}, {})
            }
        }
        compose.onNodeWithText("0 consultas").assertIsDisplayed()
        compose.onNodeWithText("Aún no tienes consultas").assertIsDisplayed()
    }

    @Test
    fun permiteReintentarError() {
        var reintento = false
        compose.setContent {
            MaterialTheme {
                MisConsultasScreen(MisConsultasState(correo = "carlos@example.com", isLoading = false,
                    errorMessage = "No se pudieron cargar tus consultas."), {}, { reintento = true })
            }
        }
        compose.onNodeWithText("Reintentar").performClick()
        compose.runOnIdle { assertTrue(reintento) }
    }
}
