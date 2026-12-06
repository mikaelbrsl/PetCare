package br.edu.ifpb.petcare.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import br.edu.ifpb.petcare.data.model.Pet
import br.edu.ifpb.petcare.ui.components.OrangePrimaryButton
import coil.compose.AsyncImage

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PetFormScreen(
    existingPet: Pet?,
    onSavePet: (Int?, String, String, String, String, String, String, String?) -> Unit,
    onDeletePet: (Pet) -> Unit,
    onPetDeleted: () -> Unit = {},
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    var name by remember(existingPet) { mutableStateOf(existingPet?.name ?: "") }
    var species by remember(existingPet) { mutableStateOf(existingPet?.species ?: "") }
    var breed by remember(existingPet) { mutableStateOf(existingPet?.breed ?: "") }
    var age by remember(existingPet) { mutableStateOf(existingPet?.age ?: "") }
    var birthDate by remember(existingPet) { mutableStateOf(existingPet?.birthDate ?: "") }
    var description by remember(existingPet) { mutableStateOf(existingPet?.description ?: "") }
    var photoUri by remember(existingPet) { mutableStateOf(existingPet?.photoUri) }
    var showError by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            photoUri = uri.toString()
        }
    }

    val isEditing = existingPet != null
    val quickSpecies = listOf("Cachorro", "Gato", "Ave", "Outro")

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (isEditing) "Editar Pet" else "Cadastrar Pet",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Box(
            modifier = Modifier
                .size(116.dp)
                .clickable { imagePicker.launch(arrayOf("image/*")) },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                if (!photoUri.isNullOrBlank()) {
                    AsyncImage(
                        model = photoUri,
                        contentDescription = "Foto do pet",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AddAPhoto,
                        contentDescription = "Adicionar foto",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary)
                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        TextButton(
            onClick = { imagePicker.launch(arrayOf("image/*")) },
            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
        ) {
            Text(
                text = if (photoUri == null) "Adicionar foto" else "Trocar foto",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                showError = false
            },
            label = { Text("Nome do pet *") },
            placeholder = { Text("Ex: Mingau") },
            isError = showError && name.isBlank(),
            singleLine = true,
            colors = fieldColors,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickSpecies.forEach { option ->
                FilterChip(
                    selected = species.equals(option, ignoreCase = true),
                    onClick = {
                        species = if (option == "Outro") "" else option
                        showError = false
                    },
                    shape = MaterialTheme.shapes.small,
                    label = { Text(option, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = species,
                onValueChange = {
                    species = it
                    showError = false
                },
                label = { Text("Espécie *") },
                placeholder = { Text("Cachorro, gato...") },
                isError = showError && species.isBlank(),
                singleLine = true,
                colors = fieldColors,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = breed,
                onValueChange = { breed = it },
                label = { Text("Raça") },
                placeholder = { Text("Ex: Siamês, SRD") },
                singleLine = true,
                colors = fieldColors,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = age,
                onValueChange = { age = it },
                label = { Text("Idade") },
                placeholder = { Text("Ex: 2 anos") },
                singleLine = true,
                colors = fieldColors,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = birthDate,
                onValueChange = { birthDate = it },
                label = { Text("Nascimento") },
                placeholder = { Text("dd/mm/aaaa") },
                singleLine = true,
                colors = fieldColors,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Descrição") },
            placeholder = { Text("Ex: Pelagem curta, alergias, comportamento...") },
            minLines = 3,
            colors = fieldColors,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )

        if (showError) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Informe pelo menos o nome e a espécie do pet.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        OrangePrimaryButton(
            text = "SALVAR",
            onClick = {
                if (name.isBlank() || species.isBlank()) {
                    showError = true
                } else {
                    onSavePet(
                        existingPet?.id,
                        name,
                        species,
                        breed,
                        age,
                        birthDate,
                        description,
                        photoUri
                    )
                    onNavigateBack()
                }
            }
        )

        if (existingPet != null) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { showDeleteConfirm = true },
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                shape = CircleShape,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Excluir Pet", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (showDeleteConfirm && existingPet != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = {
                Text(
                    "Excluir ${existingPet.name}?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    "Essa ação removerá o pet e todos os agendamentos, vacinas e documentos associados a ele.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeletePet(existingPet)
                        onPetDeleted()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
