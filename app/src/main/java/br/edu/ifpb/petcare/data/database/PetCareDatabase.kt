package br.edu.ifpb.petcare.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import br.edu.ifpb.petcare.data.dao.PetCareDao
import br.edu.ifpb.petcare.data.model.Appointment
import br.edu.ifpb.petcare.data.model.HealthRecord
import br.edu.ifpb.petcare.data.model.Pet
import br.edu.ifpb.petcare.data.model.PetDocument
import br.edu.ifpb.petcare.data.model.PetProduct

@Database(
    entities = [
        Pet::class,
        Appointment::class,
        HealthRecord::class,
        PetDocument::class,
        PetProduct::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PetCareDatabase : RoomDatabase() {
    abstract fun petCareDao(): PetCareDao

    companion object {
        const val DATABASE_NAME = "petcare_db"
    }
}
