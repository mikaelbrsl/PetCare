package br.edu.ifpb.petcare.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifpb.petcare.data.model.Appointment
import br.edu.ifpb.petcare.data.model.HealthRecord
import br.edu.ifpb.petcare.data.model.Pet
import br.edu.ifpb.petcare.data.model.PetDocument
import br.edu.ifpb.petcare.data.model.PetProduct
import br.edu.ifpb.petcare.data.repository.PetCareRepository
import br.edu.ifpb.petcare.ui.state.ApiBannerUiState
import br.edu.ifpb.petcare.ui.state.PetCareUiState
import br.edu.ifpb.petcare.ui.state.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PetCareViewModel(
    private val repository: PetCareRepository
) : ViewModel() {

    private data class LocalDataSnapshot(
        val pets: List<Pet>,
        val appointments: List<Appointment>,
        val healthRecords: List<HealthRecord>,
        val documents: List<PetDocument>,
        val products: List<PetProduct>
    )

    private data class TransientUiState(
        val searchQuery: String,
        val apiBannerState: ApiBannerUiState,
        val themeMode: ThemeMode,
        val feedbackMessage: String?,
        val errorMessage: String?
    )

    private val _searchQuery = MutableStateFlow("")
    private val _apiBannerState = MutableStateFlow<ApiBannerUiState>(ApiBannerUiState.Loading)
    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    private val _feedbackMessage = MutableStateFlow<String?>(null)
    private val _errorMessage = MutableStateFlow<String?>(null)

    private val localDataFlow = combine(
        repository.pets,
        repository.appointments,
        repository.healthRecords,
        repository.documents,
        repository.products
    ) { pets, appointments, healthRecords, documents, products ->
        LocalDataSnapshot(
            pets = pets,
            appointments = appointments,
            healthRecords = healthRecords,
            documents = documents,
            products = products
        )
    }

    private val transientUiFlow = combine(
        _searchQuery,
        _apiBannerState,
        _themeMode,
        _feedbackMessage,
        _errorMessage
    ) { searchQuery, apiBannerState, themeMode, feedbackMessage, errorMessage ->
        TransientUiState(
            searchQuery = searchQuery,
            apiBannerState = apiBannerState,
            themeMode = themeMode,
            feedbackMessage = feedbackMessage,
            errorMessage = errorMessage
        )
    }

    val uiState: StateFlow<PetCareUiState> = combine(
        localDataFlow,
        transientUiFlow
    ) { localData, transient ->
        PetCareUiState(
            pets = localData.pets,
            appointments = localData.appointments,
            healthRecords = localData.healthRecords,
            documents = localData.documents,
            products = localData.products,
            searchQuery = transient.searchQuery,
            apiBannerState = transient.apiBannerState,
            themeMode = transient.themeMode,
            isLoading = false,
            feedbackMessage = transient.feedbackMessage,
            errorMessage = transient.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PetCareUiState(isLoading = true)
    )

    init {
        seedSampleDataFromSlides()
        fetchRandomPetFromApi()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun cycleThemeMode() {
        _themeMode.value = when (_themeMode.value) {
            ThemeMode.SYSTEM -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.SYSTEM
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun fetchRandomPetFromApi() {
        viewModelScope.launch {
            _apiBannerState.value = ApiBannerUiState.Loading
            repository.getRandomDogImageUrl()
                .onSuccess { imageUrl ->
                    _apiBannerState.value = ApiBannerUiState.Success(imageUrl)
                }
                .onFailure { exception ->
                    _apiBannerState.value = ApiBannerUiState.Error(
                        "Erro ao conectar na API: ${exception.localizedMessage ?: "desconhecido"}"
                    )
                }
        }
    }

    fun seedSampleDataFromSlides() {
        executeOperation("Dados de demonstração carregados.") {
            repository.seedSampleDataIfEmpty()
        }
    }

    fun savePet(
        id: Int?,
        name: String,
        species: String,
        breed: String,
        age: String,
        birthDate: String,
        description: String,
        photoUri: String?
    ) {
        val isEditing = id != null && id != 0
        executeOperation(if (isEditing) "Pet atualizado com sucesso." else "Pet cadastrado com sucesso.") {
            repository.savePet(
                Pet(
                    id = id ?: 0,
                    name = name.trim(),
                    species = species.trim(),
                    breed = breed.trim(),
                    age = age.trim(),
                    birthDate = birthDate.trim(),
                    description = description.trim(),
                    photoUri = photoUri
                )
            )
        }
    }

    fun deletePet(pet: Pet) {
        executeOperation("${pet.name} removido.") {
            repository.deletePet(pet)
        }
    }

    fun addAppointment(
        petId: Int,
        title: String,
        category: String,
        date: String,
        time: String,
        locationOrVet: String,
        notes: String
    ) {
        executeOperation("Agendamento salvo.") {
            repository.addAppointment(
                Appointment(
                    petId = petId,
                    title = title.trim(),
                    category = category,
                    date = date.trim(),
                    time = time.trim(),
                    locationOrVet = locationOrVet.trim(),
                    notes = notes.trim()
                )
            )
        }
    }

    fun toggleAppointmentDone(appointment: Appointment) {
        val nextDone = !appointment.isDone
        executeOperation(if (nextDone) "Atendimento marcado como concluído." else "Atendimento reaberto.") {
            repository.updateAppointment(appointment.copy(isDone = nextDone))
        }
    }

    fun deleteAppointment(appointment: Appointment) {
        executeOperation("Agendamento removido.") {
            repository.deleteAppointment(appointment)
        }
    }

    fun addHealthRecord(
        petId: Int,
        type: String,
        name: String,
        dosageOrBatch: String,
        applicationDate: String,
        nextDueDate: String,
        notes: String
    ) {
        executeOperation("Registro de saúde salvo.") {
            repository.addHealthRecord(
                HealthRecord(
                    petId = petId,
                    type = type,
                    name = name.trim(),
                    dosageOrBatch = dosageOrBatch.trim(),
                    applicationDate = applicationDate.trim(),
                    nextDueDate = nextDueDate.trim(),
                    notes = notes.trim()
                )
            )
        }
    }

    fun deleteHealthRecord(record: HealthRecord) {
        executeOperation("Registro de saúde removido.") {
            repository.deleteHealthRecord(record)
        }
    }

    fun addDocument(
        petId: Int,
        title: String,
        docType: String,
        issueDate: String,
        documentNumberOrCode: String,
        summary: String
    ) {
        executeOperation("Documento salvo.") {
            repository.addDocument(
                PetDocument(
                    petId = petId,
                    title = title.trim(),
                    docType = docType,
                    issueDate = issueDate.trim(),
                    documentNumberOrCode = documentNumberOrCode.trim(),
                    summary = summary.trim()
                )
            )
        }
    }

    fun deleteDocument(document: PetDocument) {
        executeOperation("Documento removido.") {
            repository.deleteDocument(document)
        }
    }

    fun addProduct(
        petId: Int?,
        name: String,
        category: String,
        price: Double,
        quantity: String,
        needsRestock: Boolean
    ) {
        executeOperation("Produto salvo.") {
            repository.addProduct(
                PetProduct(
                    petId = petId,
                    name = name.trim(),
                    category = category,
                    price = price,
                    quantity = quantity.trim(),
                    needsRestock = needsRestock
                )
            )
        }
    }

    fun toggleProductRestock(product: PetProduct) {
        val nextRestock = !product.needsRestock
        executeOperation(if (nextRestock) "Adicionado à lista de reposição." else "Marcado como em estoque.") {
            repository.updateProduct(product.copy(needsRestock = nextRestock))
        }
    }

    fun deleteProduct(product: PetProduct) {
        executeOperation("Produto removido.") {
            repository.deleteProduct(product)
        }
    }

    private fun executeOperation(
        successMessage: String,
        block: suspend () -> Unit
    ) {
        viewModelScope.launch {
            runCatching { block() }
                .onSuccess {
                    _feedbackMessage.value = successMessage
                }
                .onFailure { exception ->
                    _errorMessage.value = exception.localizedMessage ?: "Erro ao salvar alterações."
                }
        }
    }
}
