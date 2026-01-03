package com.restaurant.menu3d.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.restaurant.menu3d.database.DishDatabase
import com.restaurant.menu3d.database.DishDao
import com.restaurant.menu3d.models.Dish
import com.restaurant.menu3d.models.DishCategory
import kotlinx.coroutines.launch

/**
 * ViewModel pentru gestionarea preparatelor în aplicație
 * Separă logica de business de UI conform arhitecturii MVVM
 */
class DishViewModel(application: Application) : AndroidViewModel(application) {

    // DAO pentru accesarea bazei de date
    private val dishDao: DishDao

    // LiveData pentru lista completă de preparate
    val allDishes: LiveData<List<Dish>>

    // LiveData pentru categoria selectată curent
    private val _selectedCategory = MutableLiveData<String>()
    val selectedCategory: LiveData<String> = _selectedCategory

    // LiveData pentru query-ul de căutare
    private val _searchQuery = MutableLiveData<String>()
    val searchQuery: LiveData<String> = _searchQuery

    // LiveData pentru preparatele filtrate (pe bază de categorie și căutare)
    val filteredDishes: LiveData<List<Dish>>

    // LiveData pentru starea de încărcare
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // LiveData pentru erori
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    // Cache pentru numărul de preparate pe categorie
    private val _categoryCount = MutableLiveData<Map<String, Int>>()
    val categoryCount: LiveData<Map<String, Int>> = _categoryCount

    init {
        // Inițializează baza de date
        val database = DishDatabase.getDatabase(application)
        dishDao = database.dishDao()

        // Încarcă toate preparatele
        allDishes = dishDao.getAllDishes()

        // Setează categoria inițială la "Toate"
        _selectedCategory.value = DishCategory.ALL.displayName
        _searchQuery.value = ""

        // Configurează filtrarea dinamică bazată pe categorie și căutare
        filteredDishes = _searchQuery.switchMap { query ->
            _selectedCategory.switchMap { category ->
                when {
                    // Căutare activă - ignoră categoria
                    !query.isNullOrEmpty() -> {
                        dishDao.searchDishesExtended(query)
                    }
                    // Categorie selectată (nu "Toate")
                    category != DishCategory.ALL.displayName -> {
                        dishDao.getAvailableDishesByCategory(category)
                    }
                    // Afișează toate preparatele disponibile
                    else -> {
                        dishDao.getAvailableDishes()
                    }
                }
            }
        }

        // Calculează numărul de preparate pe categorie
        updateCategoryCount()
    }

    /**
     * Inserează un preparat nou în baza de date
     */
    fun insert(dish: Dish) = viewModelScope.launch {
        try {
            _isLoading.value = true
            dishDao.insert(dish)
            _errorMessage.value = null
            updateCategoryCount()
        } catch (e: Exception) {
            _errorMessage.value = "Eroare la adăugarea preparatului: ${e.message}"
        } finally {
            _isLoading.value = false
        }
    }

    /**
     * Actualizează un preparat existent
     */
    fun update(dish: Dish) = viewModelScope.launch {
        try {
            _isLoading.value = true
            dishDao.update(dish)
            _errorMessage.value = null
            updateCategoryCount()
        } catch (e: Exception) {
            _errorMessage.value = "Eroare la actualizarea preparatului: ${e.message}"
        } finally {
            _isLoading.value = false
        }
    }

    /**
     * Șterge un preparat din baza de date
     */
    fun delete(dish: Dish) = viewModelScope.launch {
        try {
            _isLoading.value = true
            dishDao.delete(dish)
            _errorMessage.value = null
            updateCategoryCount()
        } catch (e: Exception) {
            _errorMessage.value = "Eroare la ștergerea preparatului: ${e.message}"
        } finally {
            _isLoading.value = false
        }
    }

    /**
     * Setează categoria selectată pentru filtrare
     */
    fun selectCategory(category: String) {
        _selectedCategory.value = category
        // Resetează căutarea când se schimbă categoria
        if (!_searchQuery.value.isNullOrEmpty()) {
            _searchQuery.value = ""
        }
    }

    /**
     * Setează query-ul de căutare
     */
    fun searchDishes(query: String) {
        _searchQuery.value = query
    }

    /**
     * Resetează filtrele și afișează toate preparatele
     */
    fun resetFilters() {
        _selectedCategory.value = DishCategory.ALL.displayName
        _searchQuery.value = ""
    }

    /**
     * Returnează un preparat pe bază de ID
     */
    suspend fun getDishById(dishId: Int): Dish? {
        return try {
            dishDao.getDishById(dishId)
        } catch (e: Exception) {
            _errorMessage.value = "Eroare la încărcarea preparatului: ${e.message}"
            null
        }
    }

    /**
     * Actualizează disponibilitatea unui preparat
     */
    fun updateDishAvailability(dishId: Int, isAvailable: Boolean) = viewModelScope.launch {
        try {
            dishDao.updateAvailability(dishId, isAvailable)
            _errorMessage.value = null
        } catch (e: Exception) {
            _errorMessage.value = "Eroare la actualizarea disponibilității: ${e.message}"
        }
    }

    /**
     * Returnează numărul total de preparate
     */
    suspend fun getTotalDishCount(): Int {
        return try {
            dishDao.getDishCount()
        } catch (e: Exception) {
            _errorMessage.value = "Eroare la numărarea preparatelor: ${e.message}"
            0
        }
    }

    /**
     * Returnează toate categoriile disponibile
     */
    suspend fun getAllCategories(): List<String> {
        return try {
            dishDao.getAllCategories()
        } catch (e: Exception) {
            _errorMessage.value = "Eroare la încărcarea categoriilor: ${e.message}"
            emptyList()
        }
    }

    /**
     * Actualizează numărul de preparate pe fiecare categorie
     */
    private fun updateCategoryCount() = viewModelScope.launch {
        try {
            val dishes = dishDao.getAllDishes().value ?: return@launch
            val countMap = mutableMapOf<String, Int>()

            // Numără preparatele pe categorie
            DishCategory.values().forEach { category ->
                if (category != DishCategory.ALL) {
                    val count = dishes.count { it.category == category.displayName }
                    countMap[category.displayName] = count
                }
            }

            // Adaugă numărul total
            countMap[DishCategory.ALL.displayName] = dishes.size

            _categoryCount.value = countMap
        } catch (e: Exception) {
            _errorMessage.value = "Eroare la calcularea numărului de preparate: ${e.message}"
        }
    }

    /**
     * Șterge mesajul de eroare
     */
    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    /**
     * Reîmprospătează datele din baza de date
     */
    fun refreshData() = viewModelScope.launch {
        try {
            _isLoading.value = true
            updateCategoryCount()
            _errorMessage.value = null
        } catch (e: Exception) {
            _errorMessage.value = "Eroare la reîmprospătarea datelor: ${e.message}"
        } finally {
            _isLoading.value = false
        }
    }

    /**
     * Verifică dacă există preparate cu un anumit alergen
     */
    fun getDishesByAllergen(allergen: String): LiveData<List<Dish>> {
        return dishDao.getDishesByAllergen(allergen)
    }

    /**
     * Returnează preparate într-un interval de preț
     */
    fun getDishesByPriceRange(minPrice: Double, maxPrice: Double): LiveData<List<Dish>> {
        return dishDao.getDishesByPriceRange(minPrice, maxPrice)
    }
}
