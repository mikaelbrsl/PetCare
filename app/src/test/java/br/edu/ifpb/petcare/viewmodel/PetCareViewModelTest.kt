package br.edu.ifpb.petcare.viewmodel

import br.edu.ifpb.petcare.data.model.Appointment
import br.edu.ifpb.petcare.data.model.HealthRecord
import br.edu.ifpb.petcare.data.model.Pet
import br.edu.ifpb.petcare.data.model.PetDocument
import br.edu.ifpb.petcare.data.model.PetProduct
import br.edu.ifpb.petcare.data.repository.PetCareRepository
import br.edu.ifpb.petcare.ui.state.ApiBannerUiState
import br.edu.ifpb.petcare.ui.state.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PetCareViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakePetCareRepository

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakePetCareRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial uiState combines flows and loads banner image`() = runTest(testDispatcher) {
        val viewModel = PetCareViewModel(fakeRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(2, state.pets.size)
        assertEquals(ApiBannerUiState.Success("https://images.dog.ceo/breeds/retriever/n02099601_1.jpg"), state.apiBannerState)
    }

    @Test
    fun `onSearchQueryChange filters pets by name species or breed`() = runTest(testDispatcher) {
        val viewModel = PetCareViewModel(fakeRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        viewModel.onSearchQueryChange("siamês")
        advanceUntilIdle()
        assertEquals(listOf("Mingau"), viewModel.uiState.value.filteredPets.map { it.name })

        viewModel.onSearchQueryChange("cachorro")
        advanceUntilIdle()
        assertEquals(listOf("Thor"), viewModel.uiState.value.filteredPets.map { it.name })

        viewModel.onSearchQueryChange("")
        advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.filteredPets.size)
    }

    @Test
    fun `fetchRandomPetFromApi emits Error when repository fails`() = runTest(testDispatcher) {
        fakeRepository.shouldFailApi = true
        val viewModel = PetCareViewModel(fakeRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        advanceUntilIdle()

        val bannerState = viewModel.uiState.value.apiBannerState
        assertTrue(bannerState is ApiBannerUiState.Error)
    }

    @Test
    fun `savePet and deletePet delegate to repository`() = runTest(testDispatcher) {
        val viewModel = PetCareViewModel(fakeRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        viewModel.savePet(
            id = null,
            name = "  Rex  ",
            species = "Cachorro",
            breed = "Vira-lata",
            age = "4 anos",
            birthDate = "01/01/2022",
            description = "Brincalhão",
            photoUri = null
        )
        advanceUntilIdle()

        assertEquals(3, viewModel.uiState.value.pets.size)
        val rex = viewModel.uiState.value.pets.first { it.name == "Rex" }

        viewModel.deletePet(rex)
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.pets.size)
        assertFalse(viewModel.uiState.value.pets.any { it.name == "Rex" })
    }

    @Test
    fun `cycleThemeMode cycles SYSTEM LIGHT DARK SYSTEM`() = runTest(testDispatcher) {
        val viewModel = PetCareViewModel(fakeRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        assertEquals(ThemeMode.SYSTEM, viewModel.uiState.value.themeMode)

        viewModel.cycleThemeMode()
        advanceUntilIdle()
        assertEquals(ThemeMode.LIGHT, viewModel.uiState.value.themeMode)

        viewModel.cycleThemeMode()
        advanceUntilIdle()
        assertEquals(ThemeMode.DARK, viewModel.uiState.value.themeMode)

        viewModel.cycleThemeMode()
        advanceUntilIdle()
        assertEquals(ThemeMode.SYSTEM, viewModel.uiState.value.themeMode)
    }

    @Test
    fun `savePet emits feedbackMessage and clearFeedback resets it`() = runTest(testDispatcher) {
        val viewModel = PetCareViewModel(fakeRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        viewModel.savePet(
            id = null,
            name = "Luna",
            species = "Gato",
            breed = "Persa",
            age = "1 ano",
            birthDate = "10/10/2025",
            description = "Mansa",
            photoUri = null
        )
        advanceUntilIdle()

        assertEquals("Pet cadastrado com sucesso.", viewModel.uiState.value.feedbackMessage)

        viewModel.clearFeedback()
        advanceUntilIdle()
        assertEquals(null, viewModel.uiState.value.feedbackMessage)
    }

    @Test
    fun `product totals compute restock and inStock sums`() = runTest(testDispatcher) {
        val viewModel = PetCareViewModel(fakeRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        viewModel.addProduct(null, "Ração", "Alimentação", 120.50, "10kg", needsRestock = true)
        viewModel.addProduct(null, "Areia", "Higiene", 45.00, "4kg", needsRestock = true)
        viewModel.addProduct(null, "Brinquedo", "Brinquedo", 30.00, "1 un", needsRestock = false)
        advanceUntilIdle()

        assertEquals(165.50, viewModel.uiState.value.pendingRestockTotal, 0.01)
        assertEquals(30.00, viewModel.uiState.value.inStockTotal, 0.01)
    }

    private class FakePetCareRepository : PetCareRepository {
        var shouldFailApi = false
        private var nextId = 3

        private val _pets = MutableStateFlow<List<Pet>>(emptyList())
        private val _appointments = MutableStateFlow<List<Appointment>>(emptyList())
        private val _healthRecords = MutableStateFlow<List<HealthRecord>>(emptyList())
        private val _documents = MutableStateFlow<List<PetDocument>>(emptyList())
        private val _products = MutableStateFlow<List<PetProduct>>(emptyList())

        override val pets: Flow<List<Pet>> = _pets
        override val appointments: Flow<List<Appointment>> = _appointments
        override val healthRecords: Flow<List<HealthRecord>> = _healthRecords
        override val documents: Flow<List<PetDocument>> = _documents
        override val products: Flow<List<PetProduct>> = _products

        override suspend fun getPetById(id: Int): Pet? = _pets.value.find { it.id == id }

        override suspend fun savePet(pet: Pet) {
            if (pet.id == 0) {
                _pets.value = _pets.value + pet.copy(id = nextId++)
            } else {
                _pets.value = _pets.value.map { if (it.id == pet.id) pet else it }
            }
        }

        override suspend fun deletePet(pet: Pet) {
            _pets.value = _pets.value.filterNot { it.id == pet.id }
        }

        override suspend fun addAppointment(appointment: Appointment) {
            _appointments.value = _appointments.value + appointment
        }

        override suspend fun updateAppointment(appointment: Appointment) {
            _appointments.value = _appointments.value.map { if (it.id == appointment.id) appointment else it }
        }

        override suspend fun deleteAppointment(appointment: Appointment) {
            _appointments.value = _appointments.value.filterNot { it.id == appointment.id }
        }

        override suspend fun addHealthRecord(record: HealthRecord) {
            _healthRecords.value = _healthRecords.value + record
        }

        override suspend fun deleteHealthRecord(record: HealthRecord) {
            _healthRecords.value = _healthRecords.value.filterNot { it.id == record.id }
        }

        override suspend fun addDocument(document: PetDocument) {
            _documents.value = _documents.value + document
        }

        override suspend fun deleteDocument(document: PetDocument) {
            _documents.value = _documents.value.filterNot { it.id == document.id }
        }

        override suspend fun addProduct(product: PetProduct) {
            _products.value = _products.value + product
        }

        override suspend fun updateProduct(product: PetProduct) {
            _products.value = _products.value.map { if (it.id == product.id) product else it }
        }

        override suspend fun deleteProduct(product: PetProduct) {
            _products.value = _products.value.filterNot { it.id == product.id }
        }

        override suspend fun getRandomDogImageUrl(): Result<String> {
            return if (shouldFailApi) {
                Result.failure(IllegalStateException("Network error"))
            } else {
                Result.success("https://images.dog.ceo/breeds/retriever/n02099601_1.jpg")
            }
        }

        override suspend fun seedSampleDataIfEmpty() {
            if (_pets.value.isNotEmpty()) return
            _pets.value = listOf(
                Pet(
                    id = 1,
                    name = "Thor",
                    species = "Cachorro",
                    breed = "Golden Retriever",
                    age = "3 anos",
                    birthDate = "14/08/2023",
                    description = "Dócil"
                ),
                Pet(
                    id = 2,
                    name = "Mingau",
                    species = "Gato",
                    breed = "Siamês",
                    age = "2 anos",
                    birthDate = "10/01/2024",
                    description = "Calmo"
                )
            )
        }
    }
}
