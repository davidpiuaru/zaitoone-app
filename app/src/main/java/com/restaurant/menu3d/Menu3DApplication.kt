package com.restaurant.menu3d

import android.app.Application
import com.restaurant.menu3d.database.DishDatabase

/**
 * Application class pentru Restaurant Menu 3D
 * Inițializează componente globale ale aplicației
 */
class Menu3DApplication : Application() {

    // Instanța globală a bazei de date
    val database: DishDatabase by lazy {
        DishDatabase.getDatabase(this)
    }

    override fun onCreate() {
        super.onCreate()

        // Inițializări globale aici (dacă este necesar)
        // De exemplu: logging, crash reporting, analytics, etc.
    }

    override fun onLowMemory() {
        super.onLowMemory()
        // Curăță cache-uri dacă este necesar
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        // Gestionează diferite niveluri de memorie
        when (level) {
            TRIM_MEMORY_RUNNING_MODERATE,
            TRIM_MEMORY_RUNNING_LOW,
            TRIM_MEMORY_RUNNING_CRITICAL -> {
                // Aplicația rulează dar sistemul are memorie scăzută
                // Curăță cache-uri non-esențiale
            }
        }
    }
}
