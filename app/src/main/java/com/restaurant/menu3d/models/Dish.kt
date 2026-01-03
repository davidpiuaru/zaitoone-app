package com.restaurant.menu3d.models

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Model de date pentru un preparat din meniu
 * Folosit ca Entity în Room Database pentru stocare locală
 */
@Entity(tableName = "dishes")
data class Dish(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Informații de bază
    val name: String,                    // Numele preparatului (ex: "Spaghetti Carbonara")
    val category: String,                // Categoria (ex: "Feluri Principale")
    val description: String,             // Descriere scurtă a preparatului

    // Detalii pentru clienți
    val ingredients: String,             // Lista ingredientelor (separate prin virgulă)
    val allergens: String,               // Alergeni (ex: "Gluten, Lactoză, Ouă")
    val price: Double,                   // Prețul în RON

    // Referințe către fișiere
    val modelFileName: String,           // Numele fișierului GLB (ex: "spaghetti_carbonara.glb")
    val thumbnailPath: String,           // Calea către thumbnail (pentru grid view)

    // Metadata
    val isAvailable: Boolean = true,     // Dacă preparatul este disponibil astăzi
    val preparationTime: Int = 0,        // Timp de preparare în minute
    val servingSize: String = "1 porție" // Dimensiunea porției
) {
    /**
     * Returnează calea completă către fișierul modelului 3D din assets
     */
    fun getModelPath(): String = "models/$modelFileName"

    /**
     * Verifică dacă preparatul conține un anumit alergen
     */
    fun hasAllergen(allergen: String): Boolean {
        return allergens.contains(allergen, ignoreCase = true)
    }

    /**
     * Returnează prețul formatat cu simbolul monedei
     */
    fun getFormattedPrice(): String = "%.2f RON".format(price)

    /**
     * Returnează o listă cu ingredientele separate
     */
    fun getIngredientsList(): List<String> {
        return ingredients.split(",").map { it.trim() }
    }

    /**
     * Returnează o listă cu alergenii separați
     */
    fun getAllergensList(): List<String> {
        return if (allergens.isEmpty()) {
            emptyList()
        } else {
            allergens.split(",").map { it.trim() }
        }
    }
}

/**
 * Enum pentru categoriile de preparate
 * Folosit pentru filtrare în UI
 */
enum class DishCategory(val displayName: String) {
    ALL("Toate"),
    APPETIZERS("Aperitive"),
    SOUPS("Supe și Ciorbe"),
    MAIN_COURSES("Feluri Principale"),
    SIDES("Garnituri"),
    SALADS("Salate"),
    DESSERTS("Deserturi"),
    BEVERAGES("Băuturi");

    companion object {
        /**
         * Returnează categoria bazată pe displayName
         */
        fun fromDisplayName(name: String): DishCategory? {
            return values().find { it.displayName == name }
        }

        /**
         * Returnează toate categoriile ca listă de string-uri
         */
        fun getAllDisplayNames(): List<String> {
            return values().map { it.displayName }
        }
    }
}
