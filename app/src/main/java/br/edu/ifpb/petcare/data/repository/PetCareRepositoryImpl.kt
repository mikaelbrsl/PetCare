package br.edu.ifpb.petcare.data.repository

import br.edu.ifpb.petcare.data.dao.PetCareDao
import br.edu.ifpb.petcare.data.model.Appointment
import br.edu.ifpb.petcare.data.model.HealthRecord
import br.edu.ifpb.petcare.data.model.Pet
import br.edu.ifpb.petcare.data.model.PetDocument
import br.edu.ifpb.petcare.data.model.PetProduct
import br.edu.ifpb.petcare.data.remote.DogApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class PetCareRepositoryImpl(
    private val dao: PetCareDao,
    private val dogApiService: DogApiService
) : PetCareRepository {

    override val pets: Flow<List<Pet>> = dao.getAllPets()
    override val appointments: Flow<List<Appointment>> = dao.getAllAppointments()
    override val healthRecords: Flow<List<HealthRecord>> = dao.getAllHealthRecords()
    override val documents: Flow<List<PetDocument>> = dao.getAllDocuments()
    override val products: Flow<List<PetProduct>> = dao.getAllProducts()

    override suspend fun getPetById(id: Int): Pet? = dao.getPetById(id)

    override suspend fun savePet(pet: Pet) {
        if (pet.id == 0) {
            dao.insertPet(pet)
        } else {
            dao.updatePet(pet)
        }
    }

    override suspend fun deletePet(pet: Pet) = dao.deletePet(pet)

    override suspend fun addAppointment(appointment: Appointment) = dao.insertAppointment(appointment)

    override suspend fun updateAppointment(appointment: Appointment) = dao.updateAppointment(appointment)

    override suspend fun deleteAppointment(appointment: Appointment) = dao.deleteAppointment(appointment)

    override suspend fun addHealthRecord(record: HealthRecord) = dao.insertHealthRecord(record)

    override suspend fun deleteHealthRecord(record: HealthRecord) = dao.deleteHealthRecord(record)

    override suspend fun addDocument(document: PetDocument) = dao.insertDocument(document)

    override suspend fun deleteDocument(document: PetDocument) = dao.deleteDocument(document)

    override suspend fun addProduct(product: PetProduct) = dao.insertProduct(product)

    override suspend fun updateProduct(product: PetProduct) = dao.updateProduct(product)

    override suspend fun deleteProduct(product: PetProduct) = dao.deleteProduct(product)

    override suspend fun getRandomDogImageUrl(): Result<String> = runCatching {
        val response = dogApiService.getRandomDogImage()
        if (response.status == "success") {
            response.message
        } else {
            error("Resposta inválida da API: ${response.status}")
        }
    }

    override suspend fun seedSampleDataIfEmpty() {
        if (dao.getAllPets().first().isNotEmpty()) return

        val thorId = dao.insertPet(
            Pet(
                name = "Thor",
                species = "Cachorro",
                breed = "Golden Retriever",
                age = "3 anos",
                birthDate = "14/08/2023",
                description = "Porte grande, pelagem dourada, muito dócil e alérgico a picada de pulga."
            )
        ).toInt()

        val mingauId = dao.insertPet(
            Pet(
                name = "Mingau",
                species = "Gato",
                breed = "Siamês",
                age = "2 anos",
                birthDate = "10/01/2024",
                description = "Pelagem curta, olhos azuis, castrado e calmo."
            )
        ).toInt()

        val piuId = dao.insertPet(
            Pet(
                name = "Piu",
                species = "Ave",
                breed = "Calopsita",
                age = "1 ano",
                birthDate = "05/09/2025",
                description = "Mansa, asas aparadas, adora cantar pela manhã."
            )
        ).toInt()

        dao.insertHealthRecord(
            HealthRecord(
                petId = thorId,
                type = "Remédio",
                name = "Simparic 80mg (Antipulgas e Carrapatos)",
                dosageOrBatch = "1 comprimido mastigável",
                applicationDate = "10/11/2026",
                nextDueDate = "15/12/2026",
                notes = "Dar após a refeição da manhã"
            )
        )
        dao.insertHealthRecord(
            HealthRecord(
                petId = thorId,
                type = "Vacina",
                name = "Vacina Polivalente V10 + Antirrábica",
                dosageOrBatch = "Dose Anual - Lote V10-442",
                applicationDate = "15/08/2026",
                nextDueDate = "15/08/2027",
                notes = "Aplicada na Clínica VetCare sem reações"
            )
        )

        dao.insertHealthRecord(
            HealthRecord(
                petId = mingauId,
                type = "Remédio",
                name = "Vermífugo Milbemax Gatos",
                dosageOrBatch = "1 comprimido (16mg/4mg)",
                applicationDate = "01/11/2026",
                nextDueDate = "01/02/2027",
                notes = "Administrado misturado ao sachê de salmão"
            )
        )
        dao.insertHealthRecord(
            HealthRecord(
                petId = mingauId,
                type = "Vacina",
                name = "Quádrupla Felina (V4)",
                dosageOrBatch = "Dose Anual - Lote 982A",
                applicationDate = "10/02/2026",
                nextDueDate = "10/02/2027",
                notes = "Sem reações adversas"
            )
        )

        dao.insertHealthRecord(
            HealthRecord(
                petId = piuId,
                type = "Remédio",
                name = "Avitrin Complexo Vitamínico",
                dosageOrBatch = "5 gotas no bebedouro (50ml)",
                applicationDate = "12/11/2026",
                nextDueDate = "22/11/2026",
                notes = "Suplementação para período de muda de penas (trocar água todo dia)"
            )
        )

        dao.insertAppointment(
            Appointment(
                petId = thorId,
                title = "Banho, Hidratação e Tosa Higiênica",
                category = "Banho e Tosa",
                date = "20/11/2026",
                time = "14:00",
                locationOrVet = "PetShop Amigo Fiel",
                notes = "Usar shampoo hipoalergênico e limpar bem os ouvidos"
            )
        )
        dao.insertAppointment(
            Appointment(
                petId = mingauId,
                title = "Check-up Renal e Exame de Sangue",
                category = "Consulta Veterinária",
                date = "25/11/2026",
                time = "09:30",
                locationOrVet = "Clínica VetCare - Dra. Camila",
                notes = "Levar em jejum de 8 horas"
            )
        )
        dao.insertAppointment(
            Appointment(
                petId = piuId,
                title = "Corte de Asas e Revisão de Bico/Unhas",
                category = "Consulta Veterinária",
                date = "02/12/2026",
                time = "16:00",
                locationOrVet = "Consultório Aves & Exóticos - Dr. Rafael",
                notes = "Levar na gaiola de transporte coberta com tecido leve"
            )
        )

        dao.insertDocument(
            PetDocument(
                petId = thorId,
                title = "Certificado de Microchipagem e RGA",
                docType = "Identificação",
                issueDate = "20/10/2023",
                documentNumberOrCode = "CHIP-981020000458123",
                summary = "Registro Geral do Animal e código de microchip subcutâneo."
            )
        )
        dao.insertDocument(
            PetDocument(
                petId = mingauId,
                title = "Carteira de Vacinação Digital",
                docType = "Carteira de Vacinação",
                issueDate = "01/02/2024",
                documentNumberOrCode = "REG-PB-2024-889",
                summary = "Registro oficial de vacinas e vermifugação emitido pela clínica."
            )
        )
        dao.insertDocument(
            PetDocument(
                petId = piuId,
                title = "Certificado de Sexagem por DNA",
                docType = "Exame Laboratorial",
                issueDate = "15/10/2025",
                documentNumberOrCode = "LAB-DNA-77412",
                summary = "Laudo genético confirmando sexo masculino da ave."
            )
        )

        dao.insertProduct(
            PetProduct(
                petId = thorId,
                name = "Ração Premier Golden Retriever Adultos",
                category = "Alimentação",
                price = 239.90,
                quantity = "Pacote 12 kg",
                needsRestock = false
            )
        )
        dao.insertProduct(
            PetProduct(
                petId = mingauId,
                name = "Ração Super Premium Gatos Castrados Salmão",
                category = "Alimentação",
                price = 189.90,
                quantity = "Pacote 10.1 kg",
                needsRestock = false
            )
        )
        dao.insertProduct(
            PetProduct(
                petId = mingauId,
                name = "Areia Higiênica Biodegradável Viva Verde",
                category = "Higiene",
                price = 54.90,
                quantity = "1 pacote de 4 kg",
                needsRestock = true
            )
        )
        dao.insertProduct(
            PetProduct(
                petId = piuId,
                name = "Ração Extrusada Nutropica Calopsita Natural",
                category = "Alimentação",
                price = 38.50,
                quantity = "Caixa 300g",
                needsRestock = true
            )
        )
    }
}
