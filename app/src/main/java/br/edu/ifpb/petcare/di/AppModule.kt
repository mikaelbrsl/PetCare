package br.edu.ifpb.petcare.di

import androidx.room.Room
import br.edu.ifpb.petcare.data.database.PetCareDatabase
import br.edu.ifpb.petcare.data.remote.DogApiService
import br.edu.ifpb.petcare.data.repository.PetCareRepository
import br.edu.ifpb.petcare.data.repository.PetCareRepositoryImpl
import br.edu.ifpb.petcare.viewmodel.PetCareViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            PetCareDatabase::class.java,
            PetCareDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    single { get<PetCareDatabase>().petCareDao() }
}

val networkModule = module {
    single {
        Retrofit.Builder()
            .baseUrl(DogApiService.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single<DogApiService> { get<Retrofit>().create(DogApiService::class.java) }
}

val repositoryModule = module {
    single<PetCareRepository> {
        PetCareRepositoryImpl(
            dao = get(),
            dogApiService = get()
        )
    }
}

val viewModelModule = module {
    viewModel {
        PetCareViewModel(repository = get())
    }
}

val appModules = listOf(
    databaseModule,
    networkModule,
    repositoryModule,
    viewModelModule
)
