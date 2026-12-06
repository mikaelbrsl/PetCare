package br.edu.ifpb.petcare

import android.app.Application
import br.edu.ifpb.petcare.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class PetCareApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@PetCareApplication)
            modules(appModules)
        }
    }
}
