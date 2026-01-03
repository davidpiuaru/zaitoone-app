package com.restaurant.menu3d.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.restaurant.menu3d.models.Dish

/**
 * Data Access Object (DAO) pentru operații asupra tabelei de preparate
 * Definește metodele pentru interacțiunea cu baza de date Room
 */
@Dao
interface DishDao {

    /**
     * Inserează un preparat nou în baza de date
     * @param dish Preparatul de inserat
     * @return ID-ul preparatului inserat
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(dish: Dish): Long

    /**
     * Inserează multiple preparate simultan
     * @param dishes Lista de preparate de inserat
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(dishes: List<Dish>)

    /**
     * Actualizează un preparat existent
     * @param dish Preparatul cu datele actualizate
     */
    @Update
    suspend fun update(dish: Dish)

    /**
     * Șterge un preparat din baza de date
     * @param dish Preparatul de șters
     */
    @Delete
    suspend fun delete(dish: Dish)

    /**
     * Șterge toate preparatele din baza de date
     * Util pentru resetarea aplicației
     */
    @Query("DELETE FROM dishes")
    suspend fun deleteAll()

    /**
     * Returnează toate preparatele din baza de date
     * LiveData pentru actualizare automată a UI-ului
     */
    @Query("SELECT * FROM dishes ORDER BY category, name")
    fun getAllDishes(): LiveData<List<Dish>>

    /**
     * Returnează un preparat specific pe bază de ID
     * @param dishId ID-ul preparatului căutat
     */
    @Query("SELECT * FROM dishes WHERE id = :dishId")
    suspend fun getDishById(dishId: Int): Dish?

    /**
     * Returnează preparate filtrate pe bază de categorie
     * @param category Categoria dorită
     */
    @Query("SELECT * FROM dishes WHERE category = :category ORDER BY name")
    fun getDishesByCategory(category: String): LiveData<List<Dish>>

    /**
     * Caută preparate pe bază de nume (case-insensitive)
     * @param searchQuery Query-ul de căutare
     */
    @Query("SELECT * FROM dishes WHERE name LIKE '%' || :searchQuery || '%' ORDER BY name")
    fun searchDishes(searchQuery: String): LiveData<List<Dish>>

    /**
     * Caută preparate în mai multe câmpuri (nume, ingrediente, descriere)
     * @param searchQuery Query-ul de căutare
     */
    @Query("""
        SELECT * FROM dishes
        WHERE name LIKE '%' || :searchQuery || '%'
           OR ingredients LIKE '%' || :searchQuery || '%'
           OR description LIKE '%' || :searchQuery || '%'
        ORDER BY name
    """)
    fun searchDishesExtended(searchQuery: String): LiveData<List<Dish>>

    /**
     * Returnează doar preparatele disponibile
     */
    @Query("SELECT * FROM dishes WHERE isAvailable = 1 ORDER BY category, name")
    fun getAvailableDishes(): LiveData<List<Dish>>

    /**
     * Returnează preparate filtrate pe bază de categorie și disponibilitate
     * @param category Categoria dorită
     */
    @Query("SELECT * FROM dishes WHERE category = :category AND isAvailable = 1 ORDER BY name")
    fun getAvailableDishesByCategory(category: String): LiveData<List<Dish>>

    /**
     * Returnează numărul total de preparate
     */
    @Query("SELECT COUNT(*) FROM dishes")
    suspend fun getDishCount(): Int

    /**
     * Returnează preparatele sortate după preț (crescător)
     */
    @Query("SELECT * FROM dishes ORDER BY price ASC")
    fun getDishesSortedByPrice(): LiveData<List<Dish>>

    /**
     * Returnează preparatele sortate după timpul de preparare
     */
    @Query("SELECT * FROM dishes ORDER BY preparationTime ASC")
    fun getDishesSortedByPreparationTime(): LiveData<List<Dish>>

    /**
     * Returnează toate categoriile distincte din baza de date
     */
    @Query("SELECT DISTINCT category FROM dishes ORDER BY category")
    suspend fun getAllCategories(): List<String>

    /**
     * Actualizează disponibilitatea unui preparat
     * @param dishId ID-ul preparatului
     * @param isAvailable Noua stare de disponibilitate
     */
    @Query("UPDATE dishes SET isAvailable = :isAvailable WHERE id = :dishId")
    suspend fun updateAvailability(dishId: Int, isAvailable: Boolean)

    /**
     * Returnează preparate care conțin un anumit alergen
     * @param allergen Alergenul căutat
     */
    @Query("SELECT * FROM dishes WHERE allergens LIKE '%' || :allergen || '%' ORDER BY name")
    fun getDishesByAllergen(allergen: String): LiveData<List<Dish>>

    /**
     * Returnează preparatele într-un interval de preț
     * @param minPrice Prețul minim
     * @param maxPrice Prețul maxim
     */
    @Query("SELECT * FROM dishes WHERE price BETWEEN :minPrice AND :maxPrice ORDER BY price")
    fun getDishesByPriceRange(minPrice: Double, maxPrice: Double): LiveData<List<Dish>>
}
