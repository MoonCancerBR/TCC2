package com.project.ui.home
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project.data.model.SupportNetwork
import com.project.ui.components.rememberSystemMessageHost

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNetworkScreen(
    patientId: String,
    ecomapaId: String,
    networkId: String?,
    viewModel: EcomapaViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val systemMessage = rememberSystemMessageHost()
    val supportNetworks by viewModel.supportNetworks.collectAsState()
    val existingNetwork = remember(networkId, supportNetworks) {
        networkId?.let { id -> supportNetworks.find { it.id == id } }
    }

    val tiposConexao = listOf("Forte", "Fraca", "Conflituosa", "Neutra", "Compensatoria")
    val categorias = listOf("Familia", "Trabalho", "Religioso", "Comunidade", "Saude", "Outro")
    val frequencias = listOf("Diario", "Semanal", "Mensal", "Raro")
    val direcionamentos = listOf("Recebe Apoio", "Oferece Apoio", "Mutuo")
    val tiposApoio = listOf("Emocional", "Financeiro", "Cuidado Fisico", "Social", "Institucional", "Outro")

    var nomeInstituicao by remember(existingNetwork) { mutableStateOf(existingNetwork?.name ?: "") }
    var tipoConexao by remember(existingNetwork) { mutableStateOf(existingNetwork?.connectionType ?: tiposConexao.first()) }
    var categoria by remember(existingNetwork) { mutableStateOf(existingNetwork?.category ?: categorias.first()) }
    var categoriaOutro by remember(existingNetwork) { mutableStateOf(existingNetwork?.customCategory ?: "") }
    var frequenciaContato by remember(existingNetwork) { mutableStateOf(existingNetwork?.contactFrequency ?: frequencias.first()) }
    var direcionamento by remember(existingNetwork) { mutableStateOf(existingNetwork?.supportDirection ?: direcionamentos.first()) }
    var descricao by remember(existingNetwork) { mutableStateOf(existingNetwork?.description ?: "") }
    var geraEstresse by remember(existingNetwork) { mutableStateOf(existingNetwork?.generatesStress ?: false) }
    val selectedApoios = remember(existingNetwork) {
        mutableStateMapOf<String, Boolean>().apply {
            tiposApoio.forEach { apoio ->
                put(apoio, existingNetwork?.supportTypes?.contains(apoio) == true)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .heightIn(max = 720.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp
        ) {
            Column {
                DialogHeader(
                    title = if (networkId == null) "Adicionar Rede de Apoio" else "Editar Rede de Apoio",
                    onDismiss = onBack
                )
                HorizontalDivider()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                value = nomeInstituicao,
                onValueChange = { nomeInstituicao = it },
                label = { Text("Nome da Instituicao") },
                placeholder = { Text("Digite o nome") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            FormRadioGroup(
                label = "Tipo de Conexao:",
                options = tiposConexao,
                selectedOption = tipoConexao,
                onOptionSelected = { tipoConexao = it }
            )

            FormRadioGroup(
                label = "Categoria:",
                options = categorias,
                selectedOption = categoria,
                onOptionSelected = { categoria = it }
            )

            if (categoria == "Outro") {
                OutlinedTextField(
                    value = categoriaOutro,
                    onValueChange = { categoriaOutro = it },
                    label = { Text("Se outro") },
                    placeholder = { Text("Citar categoria") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            FormRadioGroup(
                label = "Frequencia de Contato:",
                options = frequencias,
                selectedOption = frequenciaContato,
                onOptionSelected = { frequenciaContato = it }
            )

            FormRadioGroup(
                label = "Direcionamento do apoio:",
                options = direcionamentos,
                selectedOption = direcionamento,
                onOptionSelected = { direcionamento = it }
            )

            Text("Tipo de Apoio:", fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
            Column {
                tiposApoio.forEach { apoio ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedApoios[apoio] = !(selectedApoios[apoio] ?: false) }
                    ) {
                        Checkbox(
                            checked = selectedApoios[apoio] ?: false,
                            onCheckedChange = { selectedApoios[apoio] = it }
                        )
                        Text(apoio, fontSize = 12.sp)
                    }
                }
            }

            OutlinedTextField(
                value = descricao,
                onValueChange = { descricao = it },
                label = { Text("Descricao") },
                placeholder = { Text("Descreva a relacao.") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
                minLines = 3,
                maxLines = 4
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Esse vinculo gera estresse?", fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = geraEstresse, onCheckedChange = { geraEstresse = it })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (geraEstresse) "Sim" else "Nao", fontSize = 12.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text("Cancelar")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val network = SupportNetwork(
                            id = existingNetwork?.id ?: "",
                            patientId = patientId,
                            ecomapaId = ecomapaId,
                            name = nomeInstituicao,
                            connectionType = tipoConexao,
                            category = categoria,
                            customCategory = categoriaOutro,
                            contactFrequency = frequenciaContato,
                            supportDirection = direcionamento,
                            description = descricao,
                            supportTypes = selectedApoios.filterValues { it }.keys.toList(),
                            generatesStress = geraEstresse,
                            posX = existingNetwork?.posX,
                            posY = existingNetwork?.posY,
                            sizeScale = existingNetwork?.sizeScale ?: 1f,
                            createdAt = existingNetwork?.createdAt ?: System.currentTimeMillis()
                        )
                        viewModel.addSupportNetwork(patientId, ecomapaId, network) {
                            systemMessage.success(
                                title = "Rede de apoio salva",
                                message = "As informações da rede foram registradas."
                            )
                        }
                        onBack()
                    }
                ) {
                    Text(if (networkId == null) "Salvar Rede" else "Atualizar")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun FormRadioGroup(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    Column {
        Text(label, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        options.forEach { option ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = selectedOption == option,
                    onClick = { onOptionSelected(option) }
                )
                Text(option, fontSize = 12.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDropdownMenu(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(type = MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
