package br.edu.ifpb.petcare.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.edu.ifpb.petcare.data.model.Pet
import br.edu.ifpb.petcare.ui.components.EmptyStateView
import br.edu.ifpb.petcare.ui.components.OrangePrimaryButton
import br.edu.ifpb.petcare.ui.components.PetAvatar
import br.edu.ifpb.petcare.ui.components.ShimmerBox
import br.edu.ifpb.petcare.ui.components.StatusBadge
import br.edu.ifpb.petcare.ui.components.SuggestionBannerCard
import br.edu.ifpb.petcare.ui.state.ApiBannerUiState
import br.edu.ifpb.petcare.ui.theme.LocalPetCareExtendedColors
import coil.compose.AsyncImage

@Composable
fun HomeScreen(
    pets: List<Pet>,
    filteredPets: List<Pet>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    isLoading: Boolean = false,
    pendingAppointmentsCount: Int = 0,
    restockProductsCount: Int = 0,
    apiBannerState: ApiBannerUiState = ApiBannerUiState.Loading,
    onRefreshApi: () -> Unit = {},
    onAddPetClick: () -> Unit,
    onEditPetClick: (Int) -> Unit,
    onPetClick: (Int) -> Unit,
    onNavigateAgenda: () -> Unit,
    onNavigateMedications: () -> Unit,
    onNavigateProducts: () -> Unit = {},
    onSeedSampleData: () -> Unit
) {
    if (isLoading && pets.isEmpty()) {
        HomeLoadingSkeleton()
        return
    }

    if (pets.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pets,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Nenhum pet ainda, cadastre o primeiro",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Acompanhe vacinas, medicamentos, consultas e documentos dos seus companheiros em um só lugar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                OrangePrimaryButton(
                    text = "CADASTRAR",
                    leadingIcon = Icons.Rounded.Add,
                    onClick = onAddPetClick
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onSeedSampleData,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = "Carregar pets de demonstração",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ApiRestBannerCard(
                    apiBannerState = apiBannerState,
                    onRefresh = onRefreshApi
                )
                SuggestionBannerCard(
                    text = "Sugestão: adicione o próximo banho e tosa do seu pet",
                    onClick = onNavigateAgenda
                )
                SuggestionBannerCard(
                    text = "Sugestão: adicione a rotina de tratamento do seu pet",
                    onClick = onNavigateMedications
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickStatCard(
                    label = "Pets",
                    value = pets.size.toString(),
                    icon = Icons.Rounded.Pets,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
                QuickStatCard(
                    label = "Agenda",
                    value = pendingAppointmentsCount.toString(),
                    icon = Icons.Rounded.CalendarMonth,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.secondary,
                    onClick = onNavigateAgenda,
                    modifier = Modifier.weight(1f)
                )
                QuickStatCard(
                    label = "Repor",
                    value = restockProductsCount.toString(),
                    icon = Icons.Rounded.Inventory2,
                    containerColor = if (restockProductsCount > 0) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = if (restockProductsCount > 0) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    onClick = onNavigateProducts,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "Buscar pet, espécie ou raça",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Limpar busca",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    unfocusedBorderColor = Color.Transparent
                ),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .padding(bottom = 16.dp)
            )

            if (filteredPets.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.Search,
                    title = "Nenhum pet encontrado",
                    subtitle = "Não encontramos resultados para \"$searchQuery\". Tente outro nome, espécie ou raça.",
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(filteredPets, key = { it.id }) { pet ->
                        PetPillCard(
                            pet = pet,
                            onCardClick = { onPetClick(pet.id) },
                            onEditClick = { onEditPetClick(pet.id) }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        ApiRestBannerCard(
                            apiBannerState = apiBannerState,
                            onRefresh = onRefreshApi
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OrangePrimaryButton(
                text = "CADASTRAR",
                leadingIcon = Icons.Rounded.Add,
                onClick = onAddPetClick
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun HomeLoadingSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(3) {
                ShimmerBox(
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                )
            }
        }
        ShimmerBox(
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        )
        repeat(3) {
            ShimmerBox(
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
            )
        }
        ShimmerBox(
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
        )
    }
}

@Composable
private fun QuickStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun ApiRestBannerCard(
    apiBannerState: ApiBannerUiState,
    onRefresh: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedContent(
                targetState = apiBannerState,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "petOfDayImage"
            ) { state ->
                when (state) {
                    is ApiBannerUiState.Loading -> {
                        ShimmerBox(
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.size(72.dp)
                        )
                    }
                    is ApiBannerUiState.Success -> {
                        AsyncImage(
                            model = state.imageUrl,
                            contentDescription = "Pet do Dia",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(MaterialTheme.shapes.medium)
                        )
                    }
                    is ApiBannerUiState.Error -> {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .background(MaterialTheme.colorScheme.errorContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pets,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PET DO DIA",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when (apiBannerState) {
                        is ApiBannerUiState.Error -> apiBannerState.message
                        is ApiBannerUiState.Loading -> "Carregando foto aleatória..."
                        is ApiBannerUiState.Success -> "Foto surpresa da comunidade Dog CEO API"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = onRefresh,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Atualizar Pet do Dia",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun PetPillCard(
    pet: Pet,
    onCardClick: () -> Unit,
    onEditClick: () -> Unit
) {
    val extendedColors = LocalPetCareExtendedColors.current
    val normalizedSpecies = pet.species.lowercase()
    val (chipContainer, chipContent) = when {
        normalizedSpecies.contains("gato") || normalizedSpecies.contains("felin") ->
            extendedColors.catContainer to extendedColors.onCatContainer
        normalizedSpecies.contains("ave") || normalizedSpecies.contains("pássaro") ||
            normalizedSpecies.contains("passaro") || normalizedSpecies.contains("calopsita") ->
            extendedColors.birdContainer to extendedColors.onBirdContainer
        normalizedSpecies.contains("cachorro") || normalizedSpecies.contains("cão") ||
            normalizedSpecies.contains("cao") ->
            extendedColors.dogContainer to extendedColors.onDogContainer
        else ->
            extendedColors.otherPetContainer to extendedColors.onOtherPetContainer
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PetAvatar(pet = pet, size = 54.dp)

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = pet.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusBadge(
                        text = pet.species,
                        containerColor = chipContainer,
                        contentColor = chipContent
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                val details = listOfNotNull(
                    pet.breed.takeIf { it.isNotBlank() },
                    pet.age.takeIf { it.isNotBlank() }
                ).joinToString(" • ")
                Text(
                    text = details.ifBlank { "Toque para ver detalhes" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onEditClick,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Editar ${pet.name}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
