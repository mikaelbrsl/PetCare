package br.edu.ifpb.petcare.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import br.edu.ifpb.petcare.data.model.Appointment
import br.edu.ifpb.petcare.data.model.Pet
import br.edu.ifpb.petcare.ui.components.EmptyStateView
import br.edu.ifpb.petcare.ui.components.PetSelectorDropdown
import br.edu.ifpb.petcare.ui.components.StatusBadge

@Composable
fun AgendaScreen(
    pets: List<Pet>,
    appointments: List<Appointment>,
    initialPetId: Int?,
    onAddAppointment: (Int, String, String, String, String, String, String) -> Unit,
    onToggleDone: (Appointment) -> Unit,
    onDeleteAppointment: (Appointment) -> Unit
) {
    var selectedPetId by remember(initialPetId) { mutableStateOf(initialPetId) }
    var selectedTab by remember { mutableStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    val petScopedAppointments = remember(appointments, selectedPetId) {
        appointments.filter { appt -> selectedPetId == null || appt.petId == selectedPetId }
    }
    val pendingCount = petScopedAppointments.count { !it.isDone }
    val doneCount = petScopedAppointments.count { it.isDone }

    val filteredList = remember(petScopedAppointments, selectedTab) {
        petScopedAppointments.filter { appt ->
            if (selectedTab == 0) !appt.isDone else appt.isDone
        }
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
                            "Novo Agendamento",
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
                text = "Agenda & Consultas",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Organize consultas veterinárias, banho e tosa e acompanhe o histórico.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            PetSelectorDropdown(
                pets = pets,
                selectedPetId = selectedPetId,
                onPetSelected = { selectedPetId = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            "Próximos ($pendingCount)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            "Histórico ($doneCount)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (pets.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.CalendarMonth,
                    title = "Nenhum pet cadastrado",
                    subtitle = "Cadastre um pet na tela inicial antes de criar agendamentos."
                )
            } else if (filteredList.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.CalendarMonth,
                    title = if (selectedTab == 0) "Nenhum agendamento pendente" else "Histórico vazio",
                    subtitle = if (selectedTab == 0) "Toque em 'Novo Agendamento' para adicionar uma consulta ou serviço."
                    else "Os atendimentos marcados como concluídos aparecerão aqui."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(filteredList, key = { it.id }) { item ->
                        val petName = pets.find { it.id == item.petId }?.name ?: "Pet"
                        AppointmentCard(
                            appointment = item,
                            petName = petName,
                            onToggleDone = { onToggleDone(item) },
                            onDelete = { onDeleteAppointment(item) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog && pets.isNotEmpty()) {
        AddAppointmentDialog(
            pets = pets,
            preselectedPetId = selectedPetId ?: pets.first().id,
            onDismiss = { showAddDialog = false },
            onConfirm = { petId, title, category, date, time, location, notes ->
                onAddAppointment(petId, title, category, date, time, location, notes)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AppointmentCard(
    appointment: Appointment,
    petName: String,
    onToggleDone: () -> Unit,
    onDelete: () -> Unit
) {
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
            IconButton(
                onClick = onToggleDone,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = if (appointment.isDone) Icons.Rounded.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = "Marcar como concluído",
                    tint = if (appointment.isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                StatusBadge(
                    text = "${appointment.category} • $petName",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = appointment.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (appointment.isDone) TextDecoration.LineThrough else TextDecoration.None
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Data: ${appointment.date} às ${appointment.time}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (appointment.locationOrVet.isNotBlank()) {
                    Text(
                        text = "Local/Vet: ${appointment.locationOrVet}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (appointment.notes.isNotBlank()) {
                    Text(
                        text = "Obs: ${appointment.notes}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = onDelete,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddAppointmentDialog(
    pets: List<Pet>,
    preselectedPetId: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, String, String, String, String, String) -> Unit
) {
    var petId by remember { mutableStateOf(preselectedPetId) }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Consulta Veterinária") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    val categories = listOf("Consulta Veterinária", "Banho e Tosa", "Exame", "Cuidado Adicional")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Cadastrar na Agenda",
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
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            shape = MaterialTheme.shapes.small,
                            label = { Text(cat, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        showError = false
                    },
                    label = { Text("Atividade / Motivo *") },
                    placeholder = { Text("Ex: Consulta de rotina, Banho...") },
                    isError = showError && title.isBlank(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = {
                            date = it
                            showError = false
                        },
                        label = { Text("Data *") },
                        placeholder = { Text("dd/mm/aaaa") },
                        isError = showError && date.isBlank(),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("Hora") },
                        placeholder = { Text("14:30") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Clínica / Veterinário / Local") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )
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
                        text = "Preencha a atividade e a data do agendamento.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank() || date.isBlank()) {
                        showError = true
                    } else {
                        onConfirm(
                            petId,
                            title,
                            category,
                            date,
                            time.ifBlank { "09:00" },
                            location,
                            notes
                        )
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
