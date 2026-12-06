package br.edu.ifpb.petcare.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import br.edu.ifpb.petcare.data.model.Appointment
import br.edu.ifpb.petcare.data.model.HealthRecord
import br.edu.ifpb.petcare.data.model.Pet
import br.edu.ifpb.petcare.data.model.PetDocument
import br.edu.ifpb.petcare.ui.components.EmptyStateView
import br.edu.ifpb.petcare.ui.components.PetAvatar
import br.edu.ifpb.petcare.ui.components.StatusBadge

@Composable
fun PetDetailScreen(
    pet: Pet?,
    appointments: List<Appointment>,
    healthRecords: List<HealthRecord>,
    documents: List<PetDocument>,
    onEditPet: (Int) -> Unit,
    onOpenAgendaForPet: (Int) -> Unit,
    onOpenMedicationsForPet: (Int) -> Unit,
    onOpenDocumentsForPet: (Int) -> Unit
) {
    if (pet == null) {
        EmptyStateView(
            icon = Icons.Rounded.Pets,
            title = "Pet não encontrado",
            subtitle = "O registro deste pet foi removido ou não está disponível."
        )
        return
    }

    val context = LocalContext.current
    val petAppointments = appointments.filter { it.petId == pet.id }
    val nextAppointment = petAppointments.firstOrNull { !it.isDone }
    val petHealth = healthRecords.filter { it.petId == pet.id }
    val petDocs = documents.filter { it.petId == pet.id }

    fun sharePetProfile() {
        val summary = buildString {
            appendLine("Ficha PetCare — ${pet.name}")
            appendLine("Espécie: ${pet.species} | Raça: ${pet.breed.ifBlank { "Não informada" }}")
            appendLine("Idade: ${pet.age.ifBlank { "-" }} | Nascimento: ${pet.birthDate.ifBlank { "-" }}")
            if (pet.description.isNotBlank()) {
                appendLine("Observações: ${pet.description}")
            }
            if (petHealth.isNotEmpty()) {
                appendLine()
                appendLine("Saúde (${petHealth.size}):")
                petHealth.take(5).forEach { rec ->
                    appendLine("- [${rec.type}] ${rec.name} (${rec.applicationDate})")
                }
            }
            if (nextAppointment != null) {
                appendLine()
                appendLine("Próximo compromisso: ${nextAppointment.title} em ${nextAppointment.date} às ${nextAppointment.time}")
            }
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Ficha PetCare - ${pet.name}")
            putExtra(Intent.EXTRA_TEXT, summary)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Compartilhar ficha de ${pet.name}"))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PetAvatar(pet = pet, size = 72.dp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pet.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        StatusBadge(
                            text = "${pet.species} • ${pet.breed.ifBlank { "Sem raça definida" }}",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Idade: ${pet.age.ifBlank { "-" }} • Nasc: ${pet.birthDate.ifBlank { "-" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { onEditPet(pet.id) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Editar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (pet.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Observações: ${pet.description}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { sharePetProfile() },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Compartilhar Ficha", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        if (nextAppointment != null) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EventAvailable,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Próximo compromisso",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "${nextAppointment.title} • ${nextAppointment.date} às ${nextAppointment.time}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        Text(
            text = "Cuidados de ${pet.name}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp)
        )

        CareShortcutCard(
            title = "Agenda, Consultas e Histórico",
            subtitle = "${petAppointments.count { !it.isDone }} pendente(s) • ${petAppointments.count { it.isDone }} concluído(s)",
            icon = Icons.Rounded.CalendarMonth,
            onClick = { onOpenAgendaForPet(pet.id) }
        )

        CareShortcutCard(
            title = "Vacinas e Remédios",
            subtitle = "${petHealth.count { it.type == "Vacina" }} vacina(s) • ${petHealth.count { it.type == "Remédio" }} remédio(s)",
            icon = Icons.Rounded.Medication,
            onClick = { onOpenMedicationsForPet(pet.id) }
        )

        CareShortcutCard(
            title = "Documentos do Animal",
            subtitle = "${petDocs.size} documento(s) anexado(s)",
            icon = Icons.Rounded.Description,
            onClick = { onOpenDocumentsForPet(pet.id) }
        )
    }
}

@Composable
private fun CareShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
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
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
