package edu.ucb.project.consultas.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.ucb.project.auth.presentation.OrdenBackground
import edu.ucb.project.auth.presentation.OrdenGold
import edu.ucb.project.auth.presentation.OrdenNavy
import edu.ucb.project.auth.presentation.OrdenSlate
import edu.ucb.project.consultas.domain.model.Consulta
import edu.ucb.project.consultas.presentation.viewmodel.MisConsultasState
import kotlinfirstproject.shared.generated.resources.Res
import kotlinfirstproject.shared.generated.resources.orden_back
import kotlinfirstproject.shared.generated.resources.orden_mail
import org.jetbrains.compose.resources.painterResource

private val ConsultaBorder = Color(0xFFE2E8F0)

@Composable
fun MisConsultasScreen(
    state: MisConsultasState,
    onBack: () -> Unit,
    onReintentar: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(OrdenBackground)) {
        Box(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center) {
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                Box(Modifier.size(34.dp).background(Color.White, RoundedCornerShape(10.dp))
                    .border(1.dp, ConsultaBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center) {
                    Image(painterResource(Res.drawable.orden_back), "Volver", Modifier.size(22.dp))
                }
            }
            Text("Mis Consultas", color = OrdenNavy, fontWeight = FontWeight.Bold,
                fontSize = 18.sp, modifier = Modifier.padding(horizontal = 48.dp),
                textAlign = TextAlign.Center)
        }
        when {
            state.isLoading -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = OrdenGold)
            }
            state.errorMessage != null -> Column(
                Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(state.errorMessage, color = OrdenSlate, textAlign = TextAlign.Center)
                if (state.correo.isNotBlank()) {
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onReintentar,
                        colors = ButtonDefaults.buttonColors(containerColor = OrdenGold, contentColor = OrdenNavy)) {
                        Text("Reintentar")
                    }
                }
            }
            else -> LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(Modifier.fillMaxWidth().background(OrdenNavy, RoundedCornerShape(16.dp)).padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val cantidad = state.consultas.size
                        Text(if (cantidad == 1) "1 consulta" else "$cantidad consultas",
                            color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("Historial de tus solicitudes de información", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                    }
                }
                if (state.consultas.isEmpty()) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(vertical = 42.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Image(painterResource(Res.drawable.orden_mail), null, Modifier.size(36.dp))
                            Text("Aún no tienes consultas", color = OrdenNavy, fontWeight = FontWeight.Bold)
                            Text("Cuando contactes a una inmobiliaria, tu consulta aparecerá aquí.",
                                color = OrdenSlate, textAlign = TextAlign.Center, fontSize = 14.sp)
                        }
                    }
                } else {
                    items(state.consultas) { consulta -> ConsultaCard(consulta) }
                }
            }
        }
    }
}

@Composable
private fun ConsultaCard(consulta: Consulta) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, ConsultaBorder)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(40.dp).background(Color(0xFFF5EED7), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center) {
                    Image(painterResource(Res.drawable.orden_mail), null, Modifier.size(22.dp))
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(consulta.tituloLote.ifBlank { "Terreno" }, color = OrdenNavy,
                        fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Consulta registrada", color = OrdenSlate, fontSize = 12.sp)
                }
            }
            HorizontalDivider(color = ConsultaBorder)
            Text(consulta.mensaje, color = OrdenSlate, fontSize = 14.sp, lineHeight = 20.sp)
            if (consulta.fecha.isNotBlank()) {
                Text("Fecha: ${consulta.fecha.substringBefore('T')}", color = OrdenSlate, fontSize = 12.sp)
            }
        }
    }
}
