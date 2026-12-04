package com.project.ui.home

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterCenterFocus
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.project.data.model.SupportNetwork
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import com.project.ui.components.TooltipIconButton

private const val NETWORK_NODE_BORDER_WIDTH = 2f

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun EcomapaViewScreen(
    patientId: String,
    patientName: String = "Paciente",
    ecomapaId: String,
    viewModel: EcomapaViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val networks by viewModel.supportNetworks.collectAsState()
    val networkIconPainters = mapOf(
        SupportNetworkIcon.FAMILY to rememberVectorPainter(SupportNetworkIcon.FAMILY.imageVector()),
        SupportNetworkIcon.WORK to rememberVectorPainter(SupportNetworkIcon.WORK.imageVector()),
        SupportNetworkIcon.RELIGIOUS to rememberVectorPainter(SupportNetworkIcon.RELIGIOUS.imageVector()),
        SupportNetworkIcon.COMMUNITY to rememberVectorPainter(SupportNetworkIcon.COMMUNITY.imageVector()),
        SupportNetworkIcon.HEALTH to rememberVectorPainter(SupportNetworkIcon.HEALTH.imageVector()),
        SupportNetworkIcon.OTHER to rememberVectorPainter(SupportNetworkIcon.OTHER.imageVector())
    )

    LaunchedEffect(ecomapaId) {
        viewModel.loadSupportNetworks(patientId, ecomapaId)
    }

    var selectedNetwork by remember { mutableStateOf<SupportNetwork?>(null) }
    var showDetailsDialog by remember { mutableStateOf(false) }
    var showOptionsDialog by remember { mutableStateOf(false) }
    var showNetworkFormDialog by remember { mutableStateOf(false) }
    var networkToEdit by remember { mutableStateOf<SupportNetwork?>(null) }
    var networkToDelete by remember { mutableStateOf<SupportNetwork?>(null) }
    var showLegendDialog by remember { mutableStateOf(false) }

    val nodePositions = remember { mutableStateMapOf<String, Offset>() }
    var scale by remember { mutableStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }

    val patientRadiusPx = 140f // ~60dp
    val networkRadiusPx = 90f

    LaunchedEffect(networks) {
        if (networks.isNotEmpty()) {
            val orbitRadius = if (networks.size > 8) 650f else 500f
            val angleStep = (2 * Math.PI) / networks.size

            networks.forEachIndexed { index, network ->
                if (!nodePositions.containsKey(network.id)) {
                    if (network.posX != null && network.posY != null) {
                        nodePositions[network.id] = Offset(network.posX, network.posY)
                    } else {
                        val angle = index * angleStep
                        val x = (orbitRadius * cos(angle)).toFloat()
                        val y = (orbitRadius * sin(angle)).toFloat()
                        nodePositions[network.id] = Offset(x, y)
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Visualizador", fontSize = 18.sp, fontWeight = FontWeight.Medium) },
                navigationIcon = {
                    TooltipIconButton(tooltipText = "Voltar", onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                actions = {
                    TooltipIconButton(tooltipText = "Baixar Imagem", onClick = {
                        val bitmap = generateEcomapaBitmap(
                            networks = networks,
                            nodePositions = nodePositions,
                            patientName = patientName,
                            patientRadiusPx = patientRadiusPx,
                            networkRadiusPx = networkRadiusPx,
                            networkIconPainters = networkIconPainters
                        )
                        saveBitmapToGallery(context, bitmap, patientName)
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Salvar na Galeria", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    scale = 1f
                    pan = Offset.Zero
                },
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Icon(Icons.Default.FilterCenterFocus, contentDescription = "Centralizar Visão")
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.White)
        ) {
            val density = LocalDensity.current
            val centerPx = remember(maxWidth, maxHeight) {
                with(density) { Offset(maxWidth.toPx() / 2f, maxHeight.toPx() / 2f) }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, gesturePan, gestureZoom, _ ->
                            scale = (scale * gestureZoom).coerceIn(0.2f, 5f)
                            pan += gesturePan
                        }
                    }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(scaleX = scale, scaleY = scale, translationX = pan.x, translationY = pan.y)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        networks.forEach { network ->
                            val relativeOffset = nodePositions[network.id]
                            if (relativeOffset != null) {
                                val absoluteNodeOffset = centerPx + relativeOffset
                                drawEcomapaConnection(
                                    network = network,
                                    start = centerPx,
                                    end = absoluteNodeOffset,
                                    paddingCenter = patientRadiusPx,
                                    paddingNode = networkRadiusPx * network.sizeScale
                                )
                            }
                        }
                    }

                    // Patient Center Node
                    Box(
                        modifier = Modifier
                            .offset { IntOffset((centerPx.x - patientRadiusPx).roundToInt(), (centerPx.y - patientRadiusPx).roundToInt()) }
                            .size(with(density) { (patientRadiusPx * 2).toDp() })
                            .clip(CircleShape)
                            .background(Color(0xFFF5F5F5))
                            .border(3.dp, Color(0xFF1A1A1A), CircleShape)
                            .clickable {
                                networkToEdit = null // Sinaliza criação
                                showNetworkFormDialog = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = patientName.take(15),
                            color = Color.Black,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                    }

                    // External Nodes
                    networks.forEach { network ->
                        val relativeOffset = nodePositions[network.id]
                        if (relativeOffset != null) {
                            val absoluteNodeOffset = centerPx + relativeOffset
                            val style = supportNetworkCategoryStyle(network.category)
                            val nodeRadiusPx = networkRadiusPx * network.sizeScale

                            Box(
                                modifier = Modifier
                                    .offset { IntOffset((absoluteNodeOffset.x - with(density) { 90.dp.toPx() }).roundToInt(), (absoluteNodeOffset.y - nodeRadiusPx).roundToInt()) }
                                    .width(180.dp)
                                    .height(with(density) { (nodeRadiusPx * 2).toDp() } + 72.dp)
                                    .pointerInput(network.id, network.sizeScale) {
                                        detectDragGestures(
                                            onDragEnd = {
                                                // Captura o valor atual e garante que não é nulo.
                                                // Se for nulo por algum erro bizarro, o 'let' não executa.
                                                nodePositions[network.id]?.let { currentPos ->
                                                    var newPos = currentPos // Agora newPos é do tipo 'Offset' (não nulo)

                                                    // 1. Prevenir colisão com o Paciente Central
                                                    val distToCenter = Math.hypot(newPos.x.toDouble(), newPos.y.toDouble()).toFloat()
                                                    val minCenterDist = patientRadiusPx + nodeRadiusPx + 20f
                                                    if (distToCenter < minCenterDist && distToCenter > 0.1f) {
                                                        val factor = minCenterDist / distToCenter
                                                        newPos = Offset(newPos.x * factor, newPos.y * factor)
                                                    }

                                                    // 2. Prevenir colisão com outras Redes
                                                    var iterations = 0
                                                    var resolved = false

                                                    while (!resolved && iterations < 5) {
                                                        resolved = true
                                                        networks.forEach { otherNet ->
                                                            if (otherNet.id != network.id) {
                                                                val otherPos = nodePositions[otherNet.id] ?: return@forEach
                                                                val otherRadiusPx = networkRadiusPx * otherNet.sizeScale
                                                                val minNetworkDist = nodeRadiusPx + otherRadiusPx + 20f
                                                                val dx = newPos.x - otherPos.x
                                                                val dy = newPos.y - otherPos.y
                                                                val dist = Math.hypot(dx.toDouble(), dy.toDouble()).toFloat()

                                                                if (dist < minNetworkDist && dist > 0.1f) {
                                                                    resolved = false
                                                                    val overlap = minNetworkDist - dist
                                                                    val pushX = (dx / dist) * overlap
                                                                    val pushY = (dy / dist) * overlap
                                                                    // Aqui newPos não dará mais erro, pois é Offset fixo
                                                                    newPos = Offset(newPos.x + pushX, newPos.y + pushY)
                                                                } else if (dist <= 0.1f) {
                                                                    resolved = false
                                                                    newPos = Offset(newPos.x + minNetworkDist, newPos.y)
                                                                }
                                                            }
                                                        }
                                                        iterations++
                                                    }
                                                    // 3. Atualiza o mapa com o valor final processado
                                                    nodePositions[network.id] = newPos
                                                    viewModel.updateNetworkPosition(patientId, ecomapaId, network.id, newPos.x, newPos.y)
                                                }
                                            }
                                        ) { change, dragAmount ->
                                            change.consume()
                                            nodePositions[network.id] = (nodePositions[network.id] ?: Offset.Zero) + dragAmount
                                        }
                                    },
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(with(density) { (nodeRadiusPx * 2).toDp() })
                                            .clip(CircleShape)
                                            .background(style.background)
                                            .border(NETWORK_NODE_BORDER_WIDTH.dp, style.border, CircleShape)
                                            .clickable {
                                                selectedNetwork = network
                                                showOptionsDialog = true
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            SupportNetworkCategoryIcon(network.category, Modifier.size(28.dp * network.sizeScale), style.border)
                                            if (network.contactFrequency.isNotBlank()) {
                                                Text(
                                                    text = network.contactFrequency,
                                                    color = Color.DarkGray,
                                                    fontSize = 8.sp * network.sizeScale,
                                                    fontStyle = FontStyle.Italic,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = network.name.ifBlank { "Rede de apoio" },
                                        modifier = Modifier.width(180.dp),
                                        color = Color.Black,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // BOTÃO DE SIMBOLOGIA FLUTUANTE
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.BottomStart) {
                SmallFloatingActionButton(
                    onClick = { showLegendDialog = true },
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Info, contentDescription = "Simbologia")
                }
            }
        }
    }

    if (showLegendDialog) {
        Dialog(
            onDismissRequest = { showLegendDialog = false },
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .fillMaxHeight(0.82f),
                shape = RoundedCornerShape(24.dp),
                tonalElevation = 6.dp,
                shadowElevation = 10.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "Simbologia do Ecomapa",
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }
                        TextButton(onClick = { showLegendDialog = false }) {
                            Text("Fechar")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            "Use esta legenda para interpretar a intensidade, a direção e a qualidade das relações entre o paciente e suas redes de apoio.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 20.sp
                        )

                        HorizontalDivider()

                        LegendSection("Tipos de traços") {
                            LegendLine("Linha preta grossa", "relação forte, frequente ou muito significativa para o cuidado.")
                            LegendLine("Linha cinza fina", "relação fraca, pouco frequente ou com baixa disponibilidade.")
                            LegendLine("Linha vermelha tracejada", "relação conflituosa, marcada por tensão, desgaste ou ambivalência.")
                            LegendLine("Linha laranja pontilhada", "relação compensatória, acionada como suporte em momentos específicos.")
                            LegendLine("Linha cinza", "relação neutra ou ainda sem qualificação clínica definida.")
                        }

                        LegendSection("Direção do apoio") {
                            LegendLine("Seta para o paciente", "a rede oferece ou entrega apoio ao paciente.")
                            LegendLine("Seta para a rede", "o paciente oferece apoio, cuidado ou recursos para aquela rede.")
                            LegendLine("Setas nos dois sentidos", "há troca mútua de apoio entre paciente e rede.")
                        }

                        LegendSection("Ícones das redes") {
                            SupportNetworkLegendLine("Família", "familiares, cuidadores próximos e vínculos domésticos.")
                            SupportNetworkLegendLine("Trabalho", "emprego, colegas, chefias e relações ocupacionais.")
                            SupportNetworkLegendLine("Religioso", "igreja, grupos espirituais, lideranças e práticas de fé.")
                            SupportNetworkLegendLine("Comunidade", "vizinhança, grupos sociais, escola, lazer e território.")
                            SupportNetworkLegendLine("Saúde", "serviços, profissionais, unidades de saúde e rede terapêutica.")
                            SupportNetworkLegendLine("Outros", "apoios que não se encaixam nas categorias anteriores.")
                        }

                        LegendSection("Identificação das redes") {
                            Text("As bolhas usam fundo branco, contorno preto e ícone preto. A categoria é indicada pelo ícone e pelo nome da rede.", color = MaterialTheme.colorScheme.onSurface, lineHeight = 20.sp)
                        }

                        LegendSection("Avisos clínicos") {
                            LegendLine("Marcador vermelho no traço", "indica que o vínculo pode gerar estresse ao paciente.")
                            LegendLine("Tamanho dos nós", "paciente e redes mantêm tamanho fixo para facilitar leitura e arraste.")
                        }
                    }
                }
            }
        }
    }

    if (showOptionsDialog && selectedNetwork != null) {
    val network = selectedNetwork!!
    NetworkOptionsDialog(
        network = network,
        onDismiss = { showOptionsDialog = false },
        onDetails = {
            showOptionsDialog = false
            showDetailsDialog = true
        },
        onEdit = {
            networkToEdit = selectedNetwork
            showOptionsDialog = false
            showNetworkFormDialog = true
        },
        onDelete = {
            networkToDelete = selectedNetwork
            showOptionsDialog = false
        }
    )
}

if (networkToDelete != null) {
    AlertDialog(
        onDismissRequest = { networkToDelete = null },
        title = { Text("Excluir rede de apoio") },
        text = { Text("Tem certeza que deseja excluir a rede '${networkToDelete!!.name}'?") },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.deleteSupportNetwork(patientId, ecomapaId, networkToDelete!!.id)
                    networkToDelete = null
                    Toast.makeText(context, "Rede removida", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Excluir")
            }
        },
        dismissButton = {
            Button(onClick = { networkToDelete = null }) {
                Text("Cancelar")
            }
        }
    )
}

if (showNetworkFormDialog) {
    NetworkFormDialog(
        patientId = patientId,
        ecomapaId = ecomapaId,
        existingNetwork = networkToEdit,
        onDismiss = { showNetworkFormDialog = false },
        onSave = { updatedNetwork ->
            showNetworkFormDialog = false // Fechar visualmente de imediato
            viewModel.addSupportNetwork(patientId, ecomapaId, updatedNetwork) {
                Toast.makeText(context, "Rede atualizada!", Toast.LENGTH_SHORT).show()
            }
        }
    )
}

if (showDetailsDialog && selectedNetwork != null) {
    val n = selectedNetwork!!
    val style = supportNetworkCategoryStyle(n.category)
    AlertDialog(
        onDismissRequest = { showDetailsDialog = false },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SupportNetworkCategoryIcon(n.category, Modifier.size(28.dp).padding(end = 8.dp), style.border)
                Text(text = n.name.ifEmpty { "Instituição" }, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (n.generatesStress) {
                    Surface(color = Color(0xFFFFEBEE), shape = RoundedCornerShape(4.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                        Text("⚠ Gera Estresse", color = Color(0xFFC62828), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
                Text("Categoria: ${n.category}${if (n.category == "Outro") " (${n.customCategory})" else ""}")
                Text("Freqüência: ${n.contactFrequency}")
                Text("Conexão: ${n.connectionType}")
                Text("Direção: ${n.supportDirection}")
                Spacer(modifier = Modifier.height(12.dp))

                Text("Tipos de Apoio:", fontWeight = FontWeight.SemiBold)
                FlowRow(modifier = Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    n.supportTypes.forEach { apoio ->
                        Surface(color = Color(0xFFEDE7F6), shape = RoundedCornerShape(16.dp)) {
                            Text(apoio, fontSize = 12.sp, color = Color(0xFF4527A0), modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Descrição:", fontWeight = FontWeight.SemiBold)
                Text(n.description.ifEmpty { "Sem descrição." })
            }
        },
        confirmButton = { TextButton(onClick = { showDetailsDialog = false }) { Text("OK") } }
    )
}
}

@Composable
private fun SupportNetworkLegendLine(category: String, description: String) {
    Row(
        modifier = Modifier.padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val style = supportNetworkCategoryStyle(category)
        SupportNetworkCategoryIcon(category, Modifier.size(24.dp), style.border)
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "$category: $description",
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 20.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

fun DrawScope.drawEcomapaConnection(network: SupportNetwork, start: Offset, end: Offset, paddingCenter: Float, paddingNode: Float) {
    val distance = Math.hypot((end.x - start.x).toDouble(), (end.y - start.y).toDouble()).toFloat()
    if (distance <= paddingCenter + paddingNode) return

    val dx = (end.x - start.x) / distance
    val dy = (end.y - start.y) / distance

    val adjustedStart = Offset(start.x + dx * paddingCenter, start.y + dy * paddingCenter)
    val adjustedEnd = Offset(end.x - dx * paddingNode, end.y - dy * paddingNode)

    var strokeWidthDef = 4f
    var pathEffectDef: PathEffect? = null
    var lineColorDef = Color(0xFF1A1A1A)

    when (network.connectionType) {
        "Forte" -> { strokeWidthDef = 8f; lineColorDef = Color(0xFF1A1A1A) }
        "Fraca" -> { strokeWidthDef = 2f; lineColorDef = Color(0xFF555555) }
        "Conflituosa" -> { strokeWidthDef = 6f; pathEffectDef = PathEffect.dashPathEffect(floatArrayOf(20f, 15f), 0f); lineColorDef = Color(0xFFCC0000) }
        "Compensatória" -> { strokeWidthDef = 4f; pathEffectDef = PathEffect.dashPathEffect(floatArrayOf(6f, 12f), 0f); lineColorDef = Color(0xFFFF8C00) }
        "Neutra" -> { strokeWidthDef = 3f; lineColorDef = Color(0xFF999999) }
    }

    drawLine(color = lineColorDef, start = adjustedStart, end = adjustedEnd, strokeWidth = strokeWidthDef, pathEffect = pathEffectDef)

    if (network.generatesStress) {
        val midX = (adjustedStart.x + adjustedEnd.x) / 2
        val midY = (adjustedStart.y + adjustedEnd.y) / 2
        val arrowSize = 40f
        val path = Path().apply {
            moveTo(midX, midY - arrowSize/2)
            lineTo(midX - arrowSize/3, midY + arrowSize/6)
            lineTo(midX + arrowSize/6, midY)
            lineTo(midX, midY + arrowSize/2)
            lineTo(midX + arrowSize/3, midY - arrowSize/6)
            lineTo(midX - arrowSize/6, midY)
            close()
        }
        drawPath(path, color = Color.Red, style = Fill)
    }

    val angle = atan2(dy, dx)
    val dir = network.supportDirection
    val arrowSize = 25f

    if (dir == "Recebe Apoio" || dir == "Mútuo") {
        drawArrow(adjustedStart, angle + Math.PI.toFloat(), arrowSize, lineColorDef)
    }
    if (dir == "Oferece Apoio" || dir == "Mútuo") {
        drawArrow(adjustedEnd, angle, arrowSize, lineColorDef)
    }
}

fun DrawScope.drawArrow(tip: Offset, angle: Float, size: Float, color: Color) {
    val angle1 = angle + Math.PI.toFloat() * 0.8f
    val angle2 = angle - Math.PI.toFloat() * 0.8f

    val pt1 = Offset(tip.x + size * cos(angle1), tip.y + size * sin(angle1))
    val pt2 = Offset(tip.x + size * cos(angle2), tip.y + size * sin(angle2))

    val path = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(pt1.x, pt1.y)
        lineTo(pt2.x, pt2.y)
        close()
    }
    drawPath(path = path, color = color, style = Fill)
}

fun generateEcomapaBitmap(
    networks: List<SupportNetwork>,
    nodePositions: Map<String, Offset>,
    patientName: String,
    patientRadiusPx: Float,
    networkRadiusPx: Float,
    networkIconPainters: Map<SupportNetworkIcon, Painter>
): Bitmap {
    var minX = 0f
    var maxX = 0f
    var minY = 0f
    var maxY = 0f

    nodePositions.values.forEach { offset ->
        if (offset.x < minX) minX = offset.x
        if (offset.x > maxX) maxX = offset.x
        if (offset.y < minY) minY = offset.y
        if (offset.y > maxY) maxY = offset.y
    }

    val padding = 600f
    val spanX = maxX - minX + padding * 2
    val spanY = maxY - minY + padding * 2

    val width = java.lang.Math.max(1200f, spanX).toInt()
    val height = java.lang.Math.max(1200f, spanY).toInt()

    val centerPx = Offset(width / 2f - (maxX + minX) / 2f, height / 2f - (maxY + minY) / 2f)

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val composeCanvas = androidx.compose.ui.graphics.Canvas(bitmap.asImageBitmap())
    val canvasDrawScope = CanvasDrawScope()

    val textPaintPath = android.graphics.Paint().apply {
        color = android.graphics.Color.BLACK
        textSize = 40f
        textAlign = android.graphics.Paint.Align.CENTER
        isFakeBoldText = true
    }
    val networkNamePaint = android.graphics.Paint().apply {
        color = android.graphics.Color.BLACK
        textSize = 30f
        textAlign = android.graphics.Paint.Align.CENTER
        isFakeBoldText = true
    }
    val frequencyPaint = android.graphics.Paint().apply {
        color = android.graphics.Color.DKGRAY
        textSize = 22f
        textAlign = android.graphics.Paint.Align.CENTER
        textSkewX = -0.2f
    }
    canvasDrawScope.draw(
        density = Density(1f),
        layoutDirection = LayoutDirection.Ltr,
        canvas = composeCanvas,
        size = Size(width.toFloat(), height.toFloat())
    ) {
        drawRect(Color.White)

        networks.forEach { network ->
            val relativeOffset = nodePositions[network.id]
            if (relativeOffset != null) {
                val absoluteNodeOffset = centerPx + relativeOffset
                drawEcomapaConnection(network, centerPx, absoluteNodeOffset, patientRadiusPx, networkRadiusPx * network.sizeScale)
            }
        }

        drawCircle(Color(0xFFF5F5F5), patientRadiusPx, centerPx)
        drawCircle(Color(0xFF1A1A1A), patientRadiusPx, centerPx, style = Stroke(width = 6f))
        drawContext.canvas.nativeCanvas.drawText(patientName.take(15), centerPx.x, centerPx.y + 15f, textPaintPath)

        networks.forEach { network ->
            val relativeOffset = nodePositions[network.id]
            if (relativeOffset != null) {
                val pos = centerPx + relativeOffset
                val style = supportNetworkCategoryStyle(network.category)
                val nodeRadiusPx = networkRadiusPx * network.sizeScale
                drawCircle(style.background, nodeRadiusPx, pos)
                drawCircle(style.border, nodeRadiusPx, pos, style = Stroke(width = NETWORK_NODE_BORDER_WIDTH))

                val iconSize = 70f * network.sizeScale
                translate(left = pos.x - iconSize / 2f, top = pos.y - iconSize * 0.93f) {
                    with(networkIconPainters.getValue(style.icon)) {
                        draw(size = Size(iconSize, iconSize))
                    }
                }
                if (network.contactFrequency.isNotBlank()) {
                    frequencyPaint.textSize = 22f * network.sizeScale
                    drawContext.canvas.nativeCanvas.drawText(network.contactFrequency, pos.x, pos.y + nodeRadiusPx * 0.74f, frequencyPaint)
                }
                val label = network.name.ifBlank { "Rede de apoio" }
                val labelLines = mutableListOf<String>()
                var currentLine = ""
                label.split(Regex("\\s+")).forEach { word ->
                    val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
                    if (networkNamePaint.measureText(candidate) <= 360f || currentLine.isEmpty()) {
                        currentLine = candidate
                    } else {
                        labelLines += currentLine
                        currentLine = word
                    }
                }
                if (currentLine.isNotEmpty()) labelLines += currentLine
                val labelStartY = pos.y + nodeRadiusPx + 34f
                labelLines.forEachIndexed { index, line ->
                    drawContext.canvas.nativeCanvas.drawText(line, pos.x, labelStartY + index * 36f, networkNamePaint)
                }
            }
        }
    }
    return bitmap
}

fun saveBitmapToGallery(context: Context, bitmap: Bitmap, patientName: String) {
    val filename = "Ecomapa_${patientName.replace(" ", "_")}_${System.currentTimeMillis()}.png"
    val contentValues = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
        put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
        }
    }

    val resolver = context.contentResolver
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

    uri?.let {
        resolver.openOutputStream(it)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        Toast.makeText(context, "Imagem salva na Galeria!", Toast.LENGTH_LONG).show()
    } ?: run {
        Toast.makeText(context, "Erro ao salvar a imagem.", Toast.LENGTH_SHORT).show()
    }
}
