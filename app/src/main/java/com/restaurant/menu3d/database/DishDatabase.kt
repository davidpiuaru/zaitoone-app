package com.restaurant.menu3d.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.restaurant.menu3d.models.Dish
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Baza de date Room pentru aplicația Restaurant Menu 3D
 * Stochează toate informațiile despre preparate local
 */
@Database(
    entities = [Dish::class],
    version = 1,
    exportSchema = false
)
abstract class DishDatabase : RoomDatabase() {

    /**
     * Returnează DAO-ul pentru operații asupra preparatelor
     */
    abstract fun dishDao(): DishDao

    companion object {
        // Singleton instance pentru a preveni multiple instanțe ale bazei de date
        @Volatile
        private var INSTANCE: DishDatabase? = null

        /**
         * Returnează instanța singleton a bazei de date
         * @param context Context-ul aplicației
         * @return Instanța DishDatabase
         */
        fun getDatabase(context: Context): DishDatabase {
            // Dacă INSTANCE nu este null, o returnează direct
            // Dacă este null, creează baza de date
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DishDatabase::class.java,
                    "restaurant_menu_database"
                )
                    // Callback pentru popularea bazei de date cu date inițiale
                    .addCallback(DishDatabaseCallback())
                    // Permite query-uri pe main thread (doar pentru dezvoltare/demo)
                    // În producție, elimină această linie
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }

        /**
         * Callback pentru inițializarea bazei de date cu date sample
         */
        private class DishDatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Populează baza de date cu date sample într-un thread separat
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(database.dishDao())
                    }
                }
            }
        }

        /**
         * Populează baza de date cu preparatele tale reale
         * Bazat pe modelele GLB din assets/models/
         */
        private suspend fun populateDatabase(dishDao: DishDao) {
            // Șterge toate datele existente pentru a reîncărca cu preparatele noi
            dishDao.deleteAll()

            // Preparatele tale reale din restaurant - bazate pe modelele GLB
            val sampleDishes = listOf(
                // PASTE
                Dish(
                    name = "Carbonara",
                    category = "Feluri Principale",
                    description = "Paste italiene tradiționale cu sos cremos, bacon și parmezan",
                    ingredients = "Paste, Bacon, Ouă, Parmezan, Piper negru",
                    allergens = "Gluten, Ouă, Lactoză",
                    price = 42.00,
                    modelFileName = "placeholder-carbonara.glb",
                    thumbnailPath = "file:///android_asset/images/placeholder-carbonara.jpg",
                    isAvailable = true,
                    preparationTime = 20,
                    servingSize = "350g"
                ),
                Dish(
                    name = "Pappardelle cu Porcini",
                    category = "Feluri Principale",
                    description = "Pappardelle cu ciuperci porcini proaspete și parmezan",
                    ingredients = "Pappardelle, Ciuperci porcini, Parmezan, Usturoi, Vin alb",
                    allergens = "Gluten, Lactoză",
                    price = 48.00,
                    modelFileName = "placeholder-pappardelle-porcini.glb",
                    thumbnailPath = "file:///android_asset/images/placeholder-pappardelle-porcini.jpg",
                    isAvailable = true,
                    preparationTime = 25,
                    servingSize = "350g"
                ),
                Dish(
                    name = "Tagliolini Nero",
                    category = "Feluri Principale",
                    description = "Paste negre cu sepia și fructe de mare",
                    ingredients = "Tagliolini nero, Sepia, Fructe de mare, Usturoi, Vin alb",
                    allergens = "Gluten, Fructe de mare",
                    price = 52.00,
                    modelFileName = "placeholder-tagliolini-nero.glb",
                    thumbnailPath = "file:///android_asset/images/placeholder-tagliolini-nero.jpg",
                    isAvailable = true,
                    preparationTime = 25,
                    servingSize = "350g"
                ),
                Dish(
                    name = "Tortelloni Neri",
                    category = "Feluri Principale",
                    description = "Tortelloni negri cu umpluture delicată",
                    ingredients = "Tortelloni negri, Ricotta, Spanac, Parmezan",
                    allergens = "Gluten, Ouă, Lactoză",
                    price = 46.00,
                    modelFileName = "placeholder-tortelloni-neri.glb",
                    thumbnailPath = "file:///android_asset/images/placeholder-tortelloni-neri.jpg",
                    isAvailable = true,
                    preparationTime = 20,
                    servingSize = "350g"
                ),
                Dish(
                    name = "Tortelloni cu Ricotta",
                    category = "Feluri Principale",
                    description = "Tortelloni cu ricotta și spanac, sos de unt și salvie",
                    ingredients = "Tortelloni, Ricotta, Spanac, Unt, Salvie, Parmezan",
                    allergens = "Gluten, Ouă, Lactoză",
                    price = 44.00,
                    modelFileName = "placeholder-tortelloni-ricotta.glb",
                    thumbnailPath = "file:///android_asset/images/placeholder-tortelloni-ricotta.jpg",
                    isAvailable = true,
                    preparationTime = 20,
                    servingSize = "350g"
                ),
                Dish(
                    name = "Gnocchi ai Gamberi e Zucchine",
                    category = "Feluri Principale",
                    description = "Gnocchi cu creveți și zucchini, sos de roșii",
                    ingredients = "Gnocchi, Creveți, Zucchini, Roșii cherry, Usturoi",
                    allergens = "Gluten, Crustacee, Lactoză",
                    price = 50.00,
                    modelFileName = "gnocchi-ai-gamberi-zucchine.glb",
                    thumbnailPath = "file:///android_asset/images/gnocchi-ai-gamberi-zucchine.jpg",
                    isAvailable = true,
                    preparationTime = 25,
                    servingSize = "350g"
                ),
                Dish(
                    name = "Gnocchi alla Sorrentina",
                    category = "Feluri Principale",
                    description = "Gnocchi cu sos de roșii, mozzarella și busuioc",
                    ingredients = "Gnocchi, Sos roșii, Mozzarella, Busuioc, Parmezan",
                    allergens = "Gluten, Lactoză",
                    price = 42.00,
                    modelFileName = "gnocchi_alla_sorrentina.glb",
                    thumbnailPath = "file:///android_asset/images/gnocchi_alla_sorrentina.jpg",
                    isAvailable = true,
                    preparationTime = 20,
                    servingSize = "350g"
                ),
                Dish(
                    name = "Tagliatelle Profumo di Mare",
                    category = "Feluri Principale",
                    description = "Tagliatelle cu fructe de mare proaspete",
                    ingredients = "Tagliatelle, Fructe de mare mixte, Vin alb, Usturoi, Pătrunjel",
                    allergens = "Gluten, Fructe de mare",
                    price = 54.00,
                    modelFileName = "tagliatelle-profumo-di-mare.glb",
                    thumbnailPath = "file:///android_asset/images/tagliatelle-profumo-di-mare.jpg",
                    isAvailable = true,
                    preparationTime = 25,
                    servingSize = "350g"
                ),
                Dish(
                    name = "Tagliatelle Ragù Bolognese",
                    category = "Feluri Principale",
                    description = "Tagliatelle cu ragù bolognese autentic",
                    ingredients = "Tagliatelle, Carne de vită, Roșii, Morcov, Țelină, Vin roșu",
                    allergens = "Gluten, Lactoză",
                    price = 46.00,
                    modelFileName = "tagliatelle-ragu-bolognese.glb",
                    thumbnailPath = "file:///android_asset/images/tagliatelle-ragu-bolognese.jpg",
                    isAvailable = true,
                    preparationTime = 30,
                    servingSize = "350g"
                ),
                Dish(
                    name = "Tortelloni Giganti ai Funghi Porcini",
                    category = "Feluri Principale",
                    description = "Tortelloni giganti cu ciuperci porcini",
                    ingredients = "Tortelloni giganti, Ciuperci porcini, Smântână, Parmezan",
                    allergens = "Gluten, Ouă, Lactoză",
                    price = 52.00,
                    modelFileName = "tortelloni-giganti ai-funghi-porcini.glb",
                    thumbnailPath = "file:///android_asset/images/tortelloni-giganti-ai-funghi-porcini.jpg",
                    isAvailable = true,
                    preparationTime = 25,
                    servingSize = "350g"
                ),
                Dish(
                    name = "Fagottini ai Formaggio e Pere",
                    category = "Feluri Principale",
                    description = "Fagottini cu brânză și pere, sos de unt și nuci",
                    ingredients = "Fagottini, Brânză gorgonzola, Pere, Unt, Nuci",
                    allergens = "Gluten, Ouă, Lactoză, Nuci",
                    price = 48.00,
                    modelFileName = "fagottini-ai-formaggio-e-pere.glb",
                    thumbnailPath = "file:///android_asset/images/fagottini-ai-formaggio-e-pere.jpg",
                    isAvailable = true,
                    preparationTime = 25,
                    servingSize = "350g"
                ),

                // SANDWICHURI
                Dish(
                    name = "Pulled Pork Sandwich",
                    category = "Feluri Principale",
                    description = "Sandwich cu carne de porc marinată și coleslaw",
                    ingredients = "Pâine artizanală, Carne de porc, Sos BBQ, Coleslaw",
                    allergens = "Gluten",
                    price = 38.00,
                    modelFileName = "PULLED PORK SANDWICH.glb",
                    thumbnailPath = "file:///android_asset/images/pulled-pork-sandwich.jpg",
                    isAvailable = true,
                    preparationTime = 15,
                    servingSize = "1 bucată"
                ),
                Dish(
                    name = "Brisket Sandwich",
                    category = "Feluri Principale",
                    description = "Sandwich cu piept de vită afumat",
                    ingredients = "Pâine artizanală, Piept de vită afumat, Ceapă caramelizată",
                    allergens = "Gluten",
                    price = 42.00,
                    modelFileName = "brisket-sandwich.glb",
                    thumbnailPath = "file:///android_asset/images/brisket-sandwich.jpg",
                    isAvailable = true,
                    preparationTime = 15,
                    servingSize = "1 bucată"
                ),
                Dish(
                    name = "Tacchino Sandwich",
                    category = "Feluri Principale",
                    description = "Sandwich cu curcan, salată și roșii",
                    ingredients = "Pâine, Curcan, Salată, Roșii, Maioneză",
                    allergens = "Gluten, Ouă",
                    price = 32.00,
                    modelFileName = "tacchino-sandwich.glb",
                    thumbnailPath = "file:///android_asset/images/tacchino-sandwich.jpg",
                    isAvailable = true,
                    preparationTime = 10,
                    servingSize = "1 bucată"
                ),
                Dish(
                    name = "Panini Bologna",
                    category = "Feluri Principale",
                    description = "Panini cu mortadella Bologna și mozzarella",
                    ingredients = "Pâine panini, Mortadella, Mozzarella, Roșii",
                    allergens = "Gluten, Lactoză",
                    price = 34.00,
                    modelFileName = "panini-bologna.glb",
                    thumbnailPath = "file:///android_asset/images/panini-bologna.jpg",
                    isAvailable = true,
                    preparationTime = 10,
                    servingSize = "1 bucată"
                ),
                Dish(
                    name = "Panini Caprese",
                    category = "Feluri Principale",
                    description = "Panini cu mozzarella, roșii și busuioc",
                    ingredients = "Pâine panini, Mozzarella, Roșii, Busuioc, Ulei măsline",
                    allergens = "Gluten, Lactoză",
                    price = 32.00,
                    modelFileName = "panini-caprese.glb",
                    thumbnailPath = "file:///android_asset/images/panini-caprese.jpg",
                    isAvailable = true,
                    preparationTime = 10,
                    servingSize = "1 bucată"
                ),
                Dish(
                    name = "Panini Parma",
                    category = "Feluri Principale",
                    description = "Panini cu prosciutto di Parma și rucola",
                    ingredients = "Pâine panini, Prosciutto di Parma, Rucola, Parmezan",
                    allergens = "Gluten, Lactoză",
                    price = 38.00,
                    modelFileName = "panini-parma.glb",
                    thumbnailPath = "file:///android_asset/images/parma-panini.jpg",
                    isAvailable = true,
                    preparationTime = 10,
                    servingSize = "1 bucată"
                ),

                // SUPE ȘI DESERTURI
                Dish(
                    name = "Supă de Midii",
                    category = "Supe și Ciorbe",
                    description = "Supă de midii cu vin alb și roșii cherry",
                    ingredients = "Midii, Vin alb, Roșii cherry, Usturoi, Pătrunjel",
                    allergens = "Fructe de mare",
                    price = 36.00,
                    modelFileName = "supa-midii.glb",
                    thumbnailPath = "file:///android_asset/images/supa-midii.jpg",
                    isAvailable = true,
                    preparationTime = 20,
                    servingSize = "400ml"
                ),
                Dish(
                    name = "Bon-Bon Tricolore",
                    category = "Deserturi",
                    description = "Desert tricolor italian delicat",
                    ingredients = "Ciocolată, Cremă, Fructe",
                    allergens = "Lactoză, Ouă",
                    price = 26.00,
                    modelFileName = "bon-bon-tricolore.glb",
                    thumbnailPath = "file:///android_asset/images/bon-bon-tricolore.jpg",
                    isAvailable = true,
                    preparationTime = 10,
                    servingSize = "150g"
                ),
                Dish(
                    name = "Limbă de Vită cu Măsline",
                    category = "Feluri Principale",
                    description = "Limbă de vită preparată cu măsline șisos",
                    ingredients = "Limbă de vită, Măsline, Vin roșu, Legume",
                    allergens = "",
                    price = 48.00,
                    modelFileName = "limba-de-vita-cu-masline.glb",
                    thumbnailPath = "file:///android_asset/images/limba-de-vite-cu-masline.jpg",
                    isAvailable = true,
                    preparationTime = 35,
                    servingSize = "300g"
                )
            )

            // Inserează toate preparatele sample
            dishDao.insertAll(sampleDishes)
        }

        /**
         * Șterge instanța bazei de date
         * Folosit în timpul testării sau pentru resetare completă
         */
        fun destroyInstance() {
            INSTANCE = null
        }
    }
}
