package com.project.ui.home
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.project.data.model.Patient
import com.project.ui.components.TooltipIconButton
import com.project.ui.components.rememberSystemMessageHost
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPatientScreen(
    onBack: () -> Unit,
    onSave: (Patient) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val systemMessage = rememberSystemMessageHost()
    var name by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("0") }
    var gender by remember { mutableStateOf("Masculino") }
    var condition by remember { mutableStateOf("Em tratamento") }
    var observations by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }
    var photoBase64 by remember { mutableStateOf("") }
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
            modifier = Modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp
        ) {
            Column {
                DialogHeader(
                    title = "Adicionar Paciente",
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
                                    tempUri = com.project.utils.ImageCompressor.createTempImageUri(context)
                                    showImagePicker = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (photoBase64.isNotBlank()) {
                                val decodedBytes = com.project.utils.ImageCompressor.decodeBase64ToByteArray(photoBase64)
                                AsyncImage(
                                    model = decodedBytes,
                                    contentDescription = "Foto",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(48.dp))
                            }
                        }
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { newValue ->
                            name = newValue.filter { it.isLetter() || it.isWhitespace() }
                            nameError = false
                        },
                        label = { Text("Nome") },
                        placeholder = { Text("Digite o nome") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = nameError,
                        singleLine = true
                    )
                    if (nameError) {
                        Text(
                            text = "Nome é obrigatório",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = birthDate,
                            onValueChange = {},
                            label = { Text("Data Nasc.") },
                            placeholder = { Text("15/02/1990") },
                            modifier = Modifier.weight(0.55f),
                            readOnly = true,
                            trailingIcon = {
                                TooltipIconButton(tooltipText = "Calendário", onClick = { showDatePicker = true }) {
                                    Icon(Icons.Default.DateRange, contentDescription = "Selecionar Data")
                                }
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedTextField(
                            value = age,
                            onValueChange = {},
                            label = { Text("Idade") },
                            modifier = Modifier.weight(0.3f),
                            readOnly = true
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        GenderDropdown(
                            selectedGender = gender,
                            onGenderSelected = { gender = it },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        ConditionDropdown(
                            selectedCondition = condition,
                            onConditionSelected = { condition = it },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = observations,
                        onValueChange = { observations = it },
                        label = { Text("Observações") },
                        placeholder = { Text("Digite as observações...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp),
                        maxLines = 4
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
                                nameError = name.isBlank()
                                if (!nameError) {
                                    onSave(
                                        Patient(
                                            id = UUID.randomUUID().toString(),
                                            name = name,
                                            age = age.toIntOrNull() ?: 0,
                                            gender = gender,
                                            condition = condition,
                                            birthDate = birthDate,
                                            observations = observations,
                                            photoBase64 = photoBase64
                                        )
                                    )
                                    systemMessage.success(
                                        title = "Paciente cadastrado",
                                        message = "As informações foram salvas com sucesso."
                                    )
                                }
                            }
                        ) {
                            Text("Salvar")
                        }
                    }
                }
            }
        }
    }

    if (showImagePicker && tempUri != null) {
        ImagePickerDialog(
            showDialog = showImagePicker,
            onDismiss = { showImagePicker = false },
            onImageSelected = { selectedUri ->
                val base64 = com.project.utils.ImageCompressor.compressAndEncodeToBase64(context, selectedUri)
                if (base64 != null) {
                    photoBase64 = base64
                }
            },
            tempImageUri = tempUri!!
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        birthDate = DateUtils.formatMillisToDateString(millis)
                        age = DateUtils.calculateAge(millis).toString()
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

@Composable
fun DialogHeader(
    title: String,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        IconButton(onClick = onDismiss) {
            Text("X", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenderDropdown(
    selectedGender: String,
    onGenderSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val genders = listOf("Masculino", "Feminino", "Outro")

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            readOnly = true,
            value = selectedGender,
            onValueChange = { },
            label = { Text("Gênero") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(type = MenuAnchorType.PrimaryNotEditable),
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            genders.forEach { gender ->
                DropdownMenuItem(
                    text = { Text(gender) },
                    onClick = {
                        onGenderSelected(gender)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConditionDropdown(
    selectedCondition: String,
    onConditionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val conditions = listOf("Em tratamento", "Alta", "Estavel", "Grave")

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            readOnly = true,
            value = selectedCondition,
            onValueChange = { },
            label = { Text("Condição") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(type = MenuAnchorType.PrimaryNotEditable),
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            conditions.forEach { cond ->
                DropdownMenuItem(
                    text = { Text(cond) },
                    onClick = {
                        onConditionSelected(cond)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}
