package br.edu.ifpb.petcare.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Vaccines
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.edu.ifpb.petcare.data.model.HealthRecord
import br.edu.ifpb.petcare.data.model.Pet
import br.edu.ifpb.petcare.ui.components.EmptyStateView
import br.edu.ifpb.petcare.ui.components.PetSelectorDropdown
import br.edu.ifpb.petcare.ui.components.StatusBadge

@Composable
fun MedicationsScreen(
    pets: List<Pet>,
    records: List<HealthRecord>,
    initialPetId: Int?,
    onAddRecord: (Int, String, String, String, String, String, String) -> Unit,
    onDeleteRecord: (HealthRecord) -> Unit
) {
    var selectedPetId by remember(initialPetId) { mutableStateOf(initialPetId) }
    var selectedFilter by remember { mutableStateOf("Todos") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredRecords = records.filter { rec ->
        val matchesPet = selectedPetId == null || rec.petId == selectedPetId
        val matchesType = selectedFilter == "Todos" || rec.type == selectedFilter
        matchesPet && matchesType
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (pets.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = {
                        Text(
                            "Registrar Vacina / Remédio",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Remédios & Vacinas",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Controle o cartão de vacinas e os medicamentos contínuos ou pontuais do seu pet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            PetSelectorDropdown(
                pets = pets,
                selectedPetId = selectedPetId,
                onPetSelected = { selectedPetId = it }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todos", "Vacina", "Remédio").forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        shape = MaterialTheme.shapes.small,
                        label = { Text(filter, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (pets.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.Vaccines,
                    title = "Nenhum pet cadastrado",
                    subtitle = "Cadastre um pet na tela inicial para registrar vacinas ou remédios."
                )
            } else if (filteredRecords.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.Medication,
                    title = "Nenhum registro encontrado",
                    subtitle = "Toque no botão abaixo para registrar uma nova vacina ou medicamento."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(filteredRecords, key = { it.id }) { rec ->
                        val petName = pets.find { it.id == rec.petId }?.name ?: "Pet"
                        val isVaccine = rec.type == "Vacina"
                        ElevatedCard(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isVaccine) Icons.Rounded.Vaccines else Icons.Rounded.Medication,
                                    contentDescription = null,
                                    tint = if (isVaccine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    StatusBadge(
                                        text = "${rec.type} • $petName",
                                        containerColor = if (isVaccine) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        },
                                        contentColor = if (isVaccine) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = rec.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Dose: ${rec.dosageOrBatch}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Aplicado: ${rec.applicationDate} • Próxima: ${rec.nextDueDate.ifBlank { "Não se aplica" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (rec.notes.isNotBlank()) {
                                        Text(
                                            text = "Obs: ${rec.notes}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteRecord(rec) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.Delete,
                                        contentDescription = "Excluir",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog && pets.isNotEmpty()) {
        AddHealthRecordDialog(
            pets = pets,
            preselectedPetId = selectedPetId ?: pets.first().id,
            onDismiss = { showAddDialog = false },
            onConfirm = { petId, type, name, dosage, appDate, nextDate, notes ->
                onAddRecord(petId, type, name, dosage, appDate, nextDate, notes)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddHealthRecordDialog(
    pets: List<Pet>,
    preselectedPetId: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, String, String, String, String, String) -> Unit
) {
    var petId by remember { mutableStateOf(preselectedPetId) }
    var type by remember { mutableStateOf("Vacina") }
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var appDate by remember { mutableStateOf("") }
    var nextDate by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Novo Registro de Saúde",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PetSelectorDropdown(
                    pets = pets,
                    selectedPetId = petId,
                    onPetSelected = { if (it != null) petId = it },
                    allowAllOption = false,
                    label = "Pet"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == "Vacina",
                        onClick = { type = "Vacina" },
                        shape = MaterialTheme.shapes.small,
                        label = { Text("Vacina", style = MaterialTheme.typography.labelMedium) }
                    )
                    FilterChip(
                        selected = type == "Remédio",
                        onClick = { type = "Remédio" },
                        shape = MaterialTheme.shapes.small,
                        label = { Text("Remédio", style = MaterialTheme.typography.labelMedium) }
                    )
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        showError = false
                    },
                    label = { Text("Nome da Vacina ou Remédio *") },
                    placeholder = { Text("Ex: Antirrábica, Bravecto...") },
                    isError = showError && name.isBlank(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dosage,
                    onValueChange = { dosage = it },
                    label = { Text("Dosagem / Lote") },
                    placeholder = { Text("Ex: 1 comp. 12/12h ou Dose Anual") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = appDate,
                        onValueChange = {
                            appDate = it
                            showError = false
                        },
                        label = { Text("Data Aplicada *") },
                        placeholder = { Text("dd/mm/aaaa") },
                        isError = showError && appDate.isBlank(),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = nextDate,
                        onValueChange = { nextDate = it },
                        label = { Text("Próxima Dose") },
                        placeholder = { Text("dd/mm/aaaa") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Observações") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )
                if (showError) {
                    Text(
                        text = "Informe o nome e a data de aplicação.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || appDate.isBlank()) {
                        showError = true
                    } else {
                        onConfirm(petId, type, name, dosage.ifBlank { "1 dose" }, appDate, nextDate, notes)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
