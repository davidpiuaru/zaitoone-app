package com.restaurant.menu3d

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.restaurant.menu3d.adapters.DishAdapter
import com.restaurant.menu3d.databinding.ActivityMainBinding
import com.restaurant.menu3d.models.Dish
import com.restaurant.menu3d.models.DishCategory
import com.restaurant.menu3d.viewmodels.DishViewModel

/**
 * MainActivity - Ecranul principal al aplicației
 * Afișează grid-ul cu preparate, filtrare pe categorii și căutare
 */
class MainActivity : AppCompatActivity() {

    // View Binding pentru acces eficient la view-uri
    private lateinit var binding: ActivityMainBinding

    // ViewModel pentru gestionarea datelor
    private lateinit var dishViewModel: DishViewModel

    // Adapter pentru RecyclerView
    private lateinit var dishAdapter: DishAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inițializare View Binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configurare Toolbar
        setupToolbar()

        // Inițializare ViewModel
        dishViewModel = ViewModelProvider(this)[DishViewModel::class.java]

        // Configurare RecyclerView
        setupRecyclerView()

        // Configurare Filtre Categorii
        setupCategoryFilters()

        // Configurare Căutare
        setupSearch()

        // Observă datele din ViewModel
        observeViewModel()
    }

    /**
     * Configurează toolbar-ul
     */
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.app_name)
    }

    /**
     * Configurează RecyclerView cu GridLayoutManager
     */
    private fun setupRecyclerView() {
        // Creează adapter-ul cu click listener
        dishAdapter = DishAdapter { dish ->
            onDishClicked(dish)
        }

        // Configurare GridLayoutManager
        // 3 coloane pe tablete în landscape, 2 în portrait
        val spanCount = if (resources.configuration.orientation ==
            android.content.res.Configuration.ORIENTATION_LANDSCAPE) 4 else 2

        val layoutManager = GridLayoutManager(this, spanCount)

        binding.dishesRecyclerView.apply {
            adapter = dishAdapter
            this.layoutManager = layoutManager
            setHasFixedSize(true)

            // Animații pentru items
            itemAnimator?.apply {
                addDuration = 300
                removeDuration = 300
                moveDuration = 300
                changeDuration = 300
            }
        }
    }

    /**
     * Configurează filtrele de categorii cu chip-uri
     */
    private fun setupCategoryFilters() {
        val chipGroup = binding.categoryChipGroup

        // Adaugă chip pentru fiecare categorie
        DishCategory.values().forEach { category ->
            val chip = createCategoryChip(category)
            chipGroup.addView(chip)
        }

        // Selectează "Toate" by default
        (chipGroup.getChildAt(0) as? Chip)?.isChecked = true

        // Listener pentru schimbarea categoriei
        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val selectedChip = group.findViewById<Chip>(checkedIds[0])
                val category = selectedChip.text.toString()
                dishViewModel.selectCategory(category)
            }
        }
    }

    /**
     * Creează un Chip pentru o categorie
     */
    private fun createCategoryChip(category: DishCategory): Chip {
        return Chip(this).apply {
            text = category.displayName
            isCheckable = true
            chipBackgroundColor = getColorStateList(R.color.chip_background)
            setTextColor(getColor(R.color.text_primary))
            chipStrokeWidth = 2f
            chipStrokeColor = getColorStateList(R.color.chip_stroke)
        }
    }

    /**
     * Configurează funcționalitatea de căutare
     */
    private fun setupSearch() {
        // Convertim SearchBar în SearchView pentru funcționalitate
        val searchView = SearchView(this)
        searchView.queryHint = getString(R.string.search_hint)
        searchView.maxWidth = Integer.MAX_VALUE

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let {
                    dishViewModel.searchDishes(it)
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                newText?.let {
                    dishViewModel.searchDishes(it)
                }
                return true
            }
        })

        // Adaugă SearchView în toolbar
        binding.toolbar.apply {
            val params = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(16, 0, 16, 0)
            searchView.layoutParams = params
        }
    }

    /**
     * Observă schimbările în ViewModel și actualizează UI-ul
     */
    private fun observeViewModel() {
        // Observă lista de preparate filtrate
        dishViewModel.filteredDishes.observe(this) { dishes ->
            updateDishList(dishes)
        }

        // Observă starea de loading
        dishViewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        // Observă erorile
        dishViewModel.errorMessage.observe(this) { errorMessage ->
            errorMessage?.let {
                showError(it)
                dishViewModel.clearErrorMessage()
            }
        }
    }

    /**
     * Actualizează lista de preparate în RecyclerView
     */
    private fun updateDishList(dishes: List<Dish>) {
        dishAdapter.submitList(dishes)

        // Afișează/ascunde empty state
        if (dishes.isEmpty()) {
            binding.emptyStateLayout.visibility = View.VISIBLE
            binding.dishesRecyclerView.visibility = View.GONE
        } else {
            binding.emptyStateLayout.visibility = View.GONE
            binding.dishesRecyclerView.visibility = View.VISIBLE
        }
    }

    /**
     * Handler pentru click pe un preparat
     * Deschide DishDetailActivity pentru vizualizare 3D
     */
    private fun onDishClicked(dish: Dish) {
        val intent = Intent(this, DishDetailActivity::class.java).apply {
            putExtra(DishDetailActivity.EXTRA_DISH_ID, dish.id)
            putExtra(DishDetailActivity.EXTRA_DISH_NAME, dish.name)
            putExtra(DishDetailActivity.EXTRA_MODEL_FILE, dish.modelFileName)
        }
        startActivity(intent)

        // Animație de tranziție
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    /**
     * Afișează un mesaj de eroare
     */
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onResume() {
        super.onResume()
        // Refresh data când revenim la acest ecran
        dishViewModel.refreshData()
    }
}
