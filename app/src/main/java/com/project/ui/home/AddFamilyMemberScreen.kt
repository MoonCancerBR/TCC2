package com.project.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project.data.model.FamilyMember
import com.project.ui.components.TooltipIconButton
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFamilyMemberScreen(
    patientId: String,
    genogramaId: String,
    memberId: String? = null,
    viewModel: GenogramaViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val existingMember = remember(memberId, state.members) {
        state.members.find { it.id == memberId }
    }

    var isEgo by remember(existingMember) { mutableStateOf(existingMember?.isEgo ?: false) }
    var name by remember(existingMember) { mutableStateOf(existingMember?.nome ?: "") }
    var birthData by remember(existingMember) { mutableStateOf(existingMember?.nascimento ?: "") }
    var idade by remember(existingMember) { mutableStateOf("") }
    var sexo by remember(existingMember) { mutableStateOf(existingMember?.sexo ?: "M") }
    var vivo by remember(existingMember) { mutableStateOf(existingMember?.vivo ?: true) }
    var deathData by remember(existingMember) { mutableStateOf(existingMember?.falecimento ?: "") }
    var deathCause by remember(existingMember) { mutableStateOf(existingMember?.causaMorte ?: "") }
    var geracao by remember(existingMember) { mutableStateOf((existingMember?.geracao ?: 0).toFloat()) }
    var ocupacao by remember(existingMember) { mutableStateOf(existingMember?.ocupacao ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (memberId == null) "Novo Familiar" else "Editar Familiar", fontSize = 18.sp, fontWeight = FontWeight.Medium) },
                navigationIcon = {
                    TooltipIconButton(tooltipText = "Voltar", onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isEgo, onCheckedChange = { }, enabled = false)
                Text(
                    text = if (isEgo) "Paciente Foco (Ego Centralizado)" else "Membro Familiar Tipico",
                    fontSize = 12.sp,
                    color = if (isEgo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = name,
                onValueChange = { newValue ->
                    name = newValue.filter { it.isLetter() || it.isWhitespace() }
                },
                label = { Text("Nome do Familiar") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("Sexo Biologico / Genero Clinico:", fontSize = 12.sp)
            Column {
                listOf("M" to "Masculino", "F" to "Feminino", "NB" to "Nao-Binario").forEach { (code, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = sexo == code, onClick = { sexo = code })
                        Text(label, fontSize = 12.sp)
                    }
                }
            }

            Text("Geracao em relacao ao Ego: ${geracao.toInt()}", fontSize = 12.sp)
            Slider(
                value = geracao,
                onValueChange = { geracao = it },
                valueRange = -2f..2f,
                steps = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Classe: ${generationDescription(geracao.toInt())}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text("Status do membro:", fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
            Column {
                listOf(true to "Membro Vivo", false to "Membro Falecido").forEach { (value, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = vivo == value, onClick = { vivo = value })
                        Text(label, fontSize = 12.sp)
                    }
                }
            }

            AnimatedVisibility(visible = !vivo) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = deathData,
                        onValueChange = { deathData = it },
                        label = { Text("Ano do Falecimento") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = deathCause,
                        onValueChange = { deathCause = it },
                        label = { Text("Causa da Morte (Opcional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Text("Datas e informacoes complementares:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = birthData,
                    onValueChange = {},
                    label = { Text("Data de Nasc. (Opcional)") },
                    placeholder = { Text("Ex: 15/02/1990") },
                    modifier = Modifier.weight(0.5f),
                    readOnly = true,
                    trailingIcon = {
                        TooltipIconButton(tooltipText = "Calendario", onClick = { showDatePicker = true }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Selecionar Data")
                        }
                    }
                )

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedTextField(
                    value = idade,
                    onValueChange = { novo ->
                        idade = novo.filter { char -> char.isDigit() }
                        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
                        val ageInt = idade.toIntOrNull()
                        if (ageInt != null && birthData.isEmpty()) {
                            birthData = "01/01/${currentYear - ageInt}"
                        }
                    },
                    label = { Text("Idade") },
                    modifier = Modifier.weight(0.3f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            OutlinedTextField(
                value = ocupacao,
                onValueChange = { ocupacao = it },
                label = { Text("Ocupacao Principal (Opcional)") },
                modifier = Modifier.fillMaxWidth()
            )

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
                        val memberToSave = FamilyMember(
                            id = memberId ?: UUID.randomUUID().toString(),
                            genogramaId = genogramaId,
                            patientId = patientId,
                            nome = name,
                            nascimento = birthData,
                            sexo = sexo,
                            vivo = vivo,
                            falecimento = if (vivo) "" else deathData,
                            causaMorte = if (vivo) "" else deathCause,
                            geracao = geracao.toInt(),
                            ocupacao = ocupacao,
                            isEgo = isEgo,
                            createdAt = existingMember?.createdAt ?: System.currentTimeMillis()
                        )
                        viewModel.saveMember(patientId, genogramaId, memberToSave, focusAfterSave = true)
                        onBack()
                    }
                ) {
                    Text(if (memberId == null) "Salvar Familiar" else "Atualizar")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        birthData = DateUtils.formatMillisToDateString(millis)
                        val cal = java.util.Calendar.getInstance()
                        cal.timeInMillis = millis
                        val today = java.util.Calendar.getInstance()
                        var calcAge = today.get(java.util.Calendar.YEAR) - cal.get(java.util.Calendar.YEAR)
                        if (today.get(java.util.Calendar.DAY_OF_YEAR) < cal.get(java.util.Calendar.DAY_OF_YEAR)) {
                            calcAge--
                        }
                        idade = if (calcAge < 0) "0" else calcAge.toString()
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun generationDescription(generation: Int): String = when (generation) {
    -2 -> "Bisavos (-2)"
    -1 -> "Avos / Tios-avos (-1)"
    0 -> "Pais / Tios (0)"
    1 -> "Ego / Irmaos / Primos (1)"
    2 -> "Filhos / Sobrinhos (2)"
    else -> ""
}
