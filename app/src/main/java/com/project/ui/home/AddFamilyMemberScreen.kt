package com.project.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.project.data.model.FamilyMember
import com.project.ui.components.TooltipIconButton
import com.project.utils.ImageCompressor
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
    val context = LocalContext.current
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
    var ocupacao by remember(existingMember) { mutableStateOf(existingMember?.ocupacao ?: "") }
    var photoBase64 by remember(existingMember) { mutableStateOf(existingMember?.photoBase64 ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showImagePicker by remember { mutableStateOf(false) }
    var tempUri by remember { mutableStateOf<android.net.Uri?>(null) }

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
                    title = if (memberId == null) "Novo Familiar" else "Editar Familiar",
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
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable {
                                    tempUri = ImageCompressor.createTempImageUri(context)
                                    showImagePicker = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (photoBase64.isNotBlank()) {
                                AsyncImage(
                                    model = ImageCompressor.decodeBase64ToByteArray(photoBase64),
                                    contentDescription = "Foto do familiar",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(48.dp))
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isEgo, onCheckedChange = { }, enabled = false)
                        Text(
                            text = if (isEgo) "Paciente Foco (Ego Centralizado)" else "Membro Familiar Típico",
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

            Text("Sexo Biológico / Gênero Clínico:", fontSize = 12.sp)
            Column {
                listOf("M" to "Masculino", "F" to "Feminino", "NB" to "Nao-Binario").forEach { (code, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = sexo == code, onClick = { sexo = code })
                        Text(label, fontSize = 12.sp)
                    }
                }
            }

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
                        TooltipIconButton(tooltipText = "Calendário", onClick = { showDatePicker = true }) {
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
                label = { Text("Ocupação Principal (Opcional)") },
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
                            geracao = existingMember?.geracao ?: 0,
                            ocupacao = ocupacao,
                            photoBase64 = photoBase64,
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

                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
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
                        idade = DateUtils.calculateAge(millis).toString()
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

    if (showImagePicker && tempUri != null) {
        ImagePickerDialog(
            showDialog = showImagePicker,
            onDismiss = { showImagePicker = false },
            onImageSelected = { selectedUri ->
                val base64 = ImageCompressor.compressAndEncodeToBase64(context, selectedUri)
                if (base64 != null) {
                    photoBase64 = base64
                }
            },
            tempImageUri = tempUri!!
        )
    }
}
