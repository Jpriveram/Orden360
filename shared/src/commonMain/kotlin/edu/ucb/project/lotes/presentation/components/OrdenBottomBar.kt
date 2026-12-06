package edu.ucb.project.lotes.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.ucb.project.auth.presentation.OrdenGold
import edu.ucb.project.auth.presentation.OrdenSlate
import kotlinfirstproject.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

enum class OrdenTab {
    INICIO,
    CATALOGO,
    FAVORITOS,
    PERFIL
}

@Composable
fun OrdenBottomBar(
    selectedTab: OrdenTab,
    onTabSelected: (OrdenTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .testTag("orden_bottom_bar")
    ) {
        HorizontalDivider(
            thickness = 1.dp,
            color = Color(0xFFE2E8F0)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OrdenTab.entries.forEach { tab ->

                val seleccionado = selectedTab == tab

                val color = if (seleccionado) {
                    OrdenGold
                } else {
                    OrdenSlate
                }

                val label = when (tab) {
                    OrdenTab.INICIO ->
                        stringResource(Res.string.orden_nav_inicio)

                    OrdenTab.CATALOGO ->
                        stringResource(Res.string.orden_nav_catalogo)

                    OrdenTab.FAVORITOS ->
                        stringResource(Res.string.orden_nav_favoritos)

                    OrdenTab.PERFIL ->
                        stringResource(Res.string.orden_nav_perfil)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(
                            selected = seleccionado,
                            role = Role.Tab,
                            onClick = {
                                onTabSelected(tab)
                            }
                        )
                        .testTag("orden_tab_${tab.name}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    OrdenTabIcon(
                        tab = tab,
                        color = color
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = label,
                        fontSize = 11.sp,
                        color = color,
                        fontWeight = if (seleccionado) {
                            FontWeight.SemiBold
                        } else {
                            FontWeight.Normal
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun OrdenTabIcon(
    tab: OrdenTab,
    color: Color
) {
    Canvas(
        modifier = Modifier.size(22.dp)
    ) {
        val w = size.width
        val h = size.height

        val stroke = Stroke(
            width = 1.9.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        when (tab) {

            OrdenTab.INICIO -> {

                val casa = Path().apply {
                    moveTo(w * 0.10f, h * 0.43f)
                    lineTo(w * 0.50f, h * 0.08f)
                    lineTo(w * 0.90f, h * 0.43f)
                    lineTo(w * 0.90f, h * 0.90f)
                    lineTo(w * 0.10f, h * 0.90f)
                    close()

                    moveTo(w * 0.38f, h * 0.90f)
                    lineTo(w * 0.38f, h * 0.55f)
                    lineTo(w * 0.62f, h * 0.55f)
                    lineTo(w * 0.62f, h * 0.90f)
                }

                drawPath(
                    path = casa,
                    color = color,
                    style = stroke
                )
            }

            OrdenTab.CATALOGO -> {

                drawCircle(
                    color = color,
                    radius = w * 0.30f,
                    center = Offset(
                        w * 0.39f,
                        h * 0.39f
                    ),
                    style = stroke
                )

                drawLine(
                    color = color,
                    start = Offset(
                        w * 0.61f,
                        h * 0.61f
                    ),
                    end = Offset(
                        w * 0.90f,
                        h * 0.90f
                    ),
                    strokeWidth = 1.9.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            OrdenTab.FAVORITOS -> {

                val corazon = Path().apply {
                    moveTo(w * 0.50f, h * 0.90f)

                    cubicTo(
                        w * 0.12f, h * 0.62f,
                        0f, h * 0.42f,
                        w * 0.12f, h * 0.22f
                    )

                    cubicTo(
                        w * 0.22f, 0f,
                        w * 0.40f, h * 0.06f,
                        w * 0.50f, h * 0.27f
                    )

                    cubicTo(
                        w * 0.60f, h * 0.06f,
                        w * 0.78f, 0f,
                        w * 0.88f, h * 0.22f
                    )

                    cubicTo(
                        w, h * 0.42f,
                        w * 0.88f, h * 0.62f,
                        w * 0.50f, h * 0.90f
                    )

                    close()
                }

                drawPath(
                    path = corazon,
                    color = color,
                    style = stroke
                )
            }

            OrdenTab.PERFIL -> {

                drawCircle(
                    color = color,
                    radius = w * 0.18f,
                    center = Offset(
                        w * 0.50f,
                        h * 0.27f
                    ),
                    style = stroke
                )

                val cuerpo = Path().apply {
                    moveTo(w * 0.18f, h * 0.90f)
                    lineTo(w * 0.18f, h * 0.78f)

                    cubicTo(
                        w * 0.18f, h * 0.52f,
                        w * 0.82f, h * 0.52f,
                        w * 0.82f, h * 0.78f
                    )

                    lineTo(w * 0.82f, h * 0.90f)
                }

                drawPath(
                    path = cuerpo,
                    color = color,
                    style = stroke
                )
            }
        }
    }
}