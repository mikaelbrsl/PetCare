package br.edu.ifpb.petcare.data.repository

import br.edu.ifpb.petcare.data.model.Appointment
import br.edu.ifpb.petcare.data.model.HealthRecord
import br.edu.ifpb.petcare.data.model.Pet
import br.edu.ifpb.petcare.data.model.PetDocument
import br.edu.ifpb.petcare.data.model.PetProduct
import kotlinx.coroutines.flow.Flow

interface PetCareRepository {
    val pets: Flow<List<Pet>>
    val appointments: Flow<List<Appointment>>
    val healthRecords: Flow<List<HealthRecord>>
    val documents: Flow<List<PetDocument>>
    val products: Flow<List<PetProduct>>

    suspend fun getPetById(id: Int): Pet?
    suspend fun savePet(pet: Pet)
    suspend fun deletePet(pet: Pet)

    suspend fun addAppointment(appointment: Appointment)
    suspend fun updateAppointment(appointment: Appointment)
    suspend fun deleteAppointment(appointment: Appointment)

    suspend fun addHealthRecord(record: HealthRecord)
    suspend fun deleteHealthRecord(record: HealthRecord)

    suspend fun addDocument(document: PetDocument)
    suspend fun deleteDocument(document: PetDocument)

    suspend fun addProduct(product: PetProduct)
    suspend fun updateProduct(product: PetProduct)
    suspend fun deleteProduct(product: PetProduct)

    suspend fun getRandomDogImageUrl(): Result<String>
    suspend fun seedSampleDataIfEmpty()
}
