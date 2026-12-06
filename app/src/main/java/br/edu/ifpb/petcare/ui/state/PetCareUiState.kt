package br.edu.ifpb.petcare.ui.state

import br.edu.ifpb.petcare.data.model.Appointment
import br.edu.ifpb.petcare.data.model.HealthRecord
import br.edu.ifpb.petcare.data.model.Pet
import br.edu.ifpb.petcare.data.model.PetDocument
import br.edu.ifpb.petcare.data.model.PetProduct

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

sealed interface ApiBannerUiState {
    data object Loading : ApiBannerUiState
    data class Success(val imageUrl: String) : ApiBannerUiState
    data class Error(val message: String) : ApiBannerUiState
}

data class PetCareUiState(
    val pets: List<Pet> = emptyList(),
    val appointments: List<Appointment> = emptyList(),
    val healthRecords: List<HealthRecord> = emptyList(),
    val documents: List<PetDocument> = emptyList(),
    val products: List<PetProduct> = emptyList(),
    val searchQuery: String = "",
    val apiBannerState: ApiBannerUiState = ApiBannerUiState.Loading,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isLoading: Boolean = true,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
) {
    val filteredPets: List<Pet>
        get() = if (searchQuery.isBlank()) {
            pets
        } else {
            pets.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                    it.species.contains(searchQuery, ignoreCase = true) ||
                    it.breed.contains(searchQuery, ignoreCase = true)
            }
        }

    val pendingRestockTotal: Double
        get() = products.filter { it.needsRestock }.sumOf { it.price }

    val inStockTotal: Double
        get() = products.filterNot { it.needsRestock }.sumOf { it.price }
}
