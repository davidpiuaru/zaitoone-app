package com.restaurant.menu3d

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.webkit.WebViewAssetLoader
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.restaurant.menu3d.databinding.ActivityDishDetailBinding
import com.restaurant.menu3d.models.Dish
import com.restaurant.menu3d.viewmodels.DishViewModel
import kotlinx.coroutines.launch

/**
 * DishDetailActivity - Ecran pentru vizualizarea modelului 3D al preparatului
 * Folosește WebView + model-viewer (FĂRĂ AR, doar rotire cu degetul)
 */
class DishDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_DISH_ID = "extra_dish_id"
        const val EXTRA_DISH_NAME = "extra_dish_name"
        const val EXTRA_MODEL_FILE = "extra_model_file"
    }

    // View Binding
    private lateinit var binding: ActivityDishDetailBinding

    // ViewModel
    private lateinit var dishViewModel: DishViewModel

    // WebView pentru 3D viewer
    private var modelWebView: WebView? = null
    private var assetLoader: WebViewAssetLoader? = null
    private var currentDish: Dish? = null
    private var infoPanelVisible = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDishDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Toolbar
        setupToolbar()

        // Inițializare ViewModel
        dishViewModel = ViewModelProvider(this)[DishViewModel::class.java]

        // Inițializare WebView
        initializeWebView()

        // Setup UI Controls
        setupControls()

        // Încarcă preparatul
        loadDishData()
    }

    /**
     * Configurează toolbar-ul cu buton înapoi
     */
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = intent.getStringExtra(EXTRA_DISH_NAME) ?: getString(R.string.view_3d_model)
        }

        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    /**
     * Inițializează WebView pentru rendering 3D
     * Vizualizare simplă 3D cu rotire
     */
    @SuppressLint("SetJavaScriptEnabled")
    private fun initializeWebView() {
        // Creează WebViewAssetLoader pentru a mapa assets la URL-uri HTTP
        assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        modelWebView = binding.modelWebView

        modelWebView?.apply {
            // Setări JavaScript și DOM
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true

            // Setări pentru acces la fișiere
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.allowFileAccessFromFileURLs = true
            settings.allowUniversalAccessFromFileURLs = true

            // Setări pentru afișare
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.setSupportZoom(false)
            settings.builtInZoomControls = false
            settings.displayZoomControls = false

            // Setări pentru performanță
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

            // WebViewClient cu AssetLoader
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: android.webkit.WebResourceRequest
                ): android.webkit.WebResourceResponse? {
                    return assetLoader?.shouldInterceptRequest(request.url)
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    android.util.Log.d("DishDetail", "Page finished loading: $url")
                    showLoading(false)
                }

                override fun onReceivedError(
                    view: WebView?,
                    errorCode: Int,
                    description: String?,
                    failingUrl: String?
                ) {
                    super.onReceivedError(view, errorCode, description, failingUrl)
                    android.util.Log.e("DishDetail", "WebView error: $description at $failingUrl")
                    showError("WebView error: $description")
                }
            }

            // WebChromeClient pentru console.log debugging
            webChromeClient = object : android.webkit.WebChromeClient() {
                override fun onConsoleMessage(message: android.webkit.ConsoleMessage?): Boolean {
                    message?.let {
                        android.util.Log.d("DishDetail-Console",
                            "${it.message()} -- From line ${it.lineNumber()} of ${it.sourceId()}")
                    }
                    return true
                }
            }

            setBackgroundColor(0xFF1a1a1a.toInt())
        }
    }

    /**
     * Setup controale UI (butoane, gesturi)
     */
    private fun setupControls() {
        // FAB pentru toggle info panel
        binding.toggleInfoFab.setOnClickListener {
            toggleInfoPanel()
        }

        // Buton Retry (în caz de eroare)
        binding.retryButton.setOnClickListener {
            loadDishData()
        }
    }

    /**
     * Toggle vizibilitate info panel
     */
    private fun toggleInfoPanel() {
        infoPanelVisible = !infoPanelVisible

        val infoView = binding.infoPanelLayout.root

        infoView.animate()
            .alpha(if (infoPanelVisible) 1f else 0f)
            .setDuration(300)
            .withStartAction {
                if (infoPanelVisible) {
                    infoView.visibility = View.VISIBLE
                }
            }
            .withEndAction {
                if (!infoPanelVisible) {
                    infoView.visibility = View.GONE
                }
            }
            .start()
    }

    /**
     * Încarcă datele preparatului din database
     */
    private fun loadDishData() {
        val dishId = intent.getIntExtra(EXTRA_DISH_ID, -1)
        if (dishId == -1) {
            showError(getString(R.string.error_loading_data))
            return
        }

        showLoading(true)

        lifecycleScope.launch {
            try {
                val dish = dishViewModel.getDishById(dishId)
                if (dish != null) {
                    currentDish = dish
                    displayDishInfo(dish)
                    load3DModel(dish.modelFileName)
                } else {
                    showError(getString(R.string.error_loading_data))
                }
            } catch (e: Exception) {
                showError(e.message ?: getString(R.string.error_generic))
            }
        }
    }

    /**
     * Afișează informațiile despre preparat în info panel
     */
    private fun displayDishInfo(dish: Dish) {
        val infoView = binding.infoPanelLayout

        infoView.dishNameText.text = dish.name
        infoView.priceText.text = dish.getFormattedPrice()
        infoView.categoryChip.text = dish.category
        infoView.descriptionText.text = dish.description
        infoView.ingredientsText.text = dish.ingredients
        infoView.preparationTimeText.text =
            "${dish.preparationTime} ${getString(R.string.minutes_short)}"
        infoView.servingSizeText.text = dish.servingSize

        // Alergeni (afișează doar dacă există)
        if (dish.allergens.isNotEmpty()) {
            infoView.allergensLayout.visibility = View.VISIBLE
            infoView.allergensText.text = dish.allergens
        } else {
            infoView.allergensLayout.visibility = View.GONE
        }
    }

    /**
     * Încarcă modelul 3D folosind model-viewer
     * Vizualizare simplă 3D - FĂRĂ AR, doar rotire cu degetul
     */
    private fun load3DModel(modelFileName: String) {
        try {
            // Calea către modelul GLB folosind WebViewAssetLoader
            // Mapează assets la https://appassets.androidplatform.net/assets/
            val modelPath = "https://appassets.androidplatform.net/assets/models/$modelFileName"
            android.util.Log.d("DishDetail", "Loading model: $modelFileName")
            android.util.Log.d("DishDetail", "Full path: $modelPath")

            // HTML cu model-viewer (versiunea 4.0.0) + debugging
            val html = """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="utf-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no">
                    <title>3D Model Viewer</title>
                    <style>
                        * {
                            margin: 0;
                            padding: 0;
                            box-sizing: border-box;
                        }
                        body {
                            width: 100%;
                            height: 100vh;
                            background-color: #1a1a1a;
                            overflow: hidden;
                        }
                        model-viewer {
                            width: 100%;
                            height: 100%;
                            background-color: #1a1a1a;
                        }
                    </style>
                </head>
                <body>
                    <!-- Import model-viewer component -->
                    <script type="module" src="https://ajax.googleapis.com/ajax/libs/model-viewer/4.0.0/model-viewer.min.js"></script>

                    <!-- Model Viewer - cu limitare rotație verticală -->
                    <model-viewer
                        id="viewer"
                        src="$modelPath"
                        alt="${currentDish?.name ?: "Model 3D"}"
                        camera-controls
                        touch-action="pan-y"
                        auto-rotate
                        rotation-per-second="30deg"
                        min-camera-orbit="auto 10deg auto"
                        max-camera-orbit="auto 90deg auto"
                        loading="eager">
                    </model-viewer>

                    <script>
                        console.log('Model path: $modelPath');

                        const viewer = document.querySelector('#viewer');

                        viewer.addEventListener('load', () => {
                            console.log('Model loaded successfully!');
                        });

                        viewer.addEventListener('error', (event) => {
                            console.error('Model failed to load:', event);
                        });

                        viewer.addEventListener('model-visibility', (event) => {
                            console.log('Model visibility:', event.detail.visible);
                        });

                        // Check if model-viewer is defined
                        setTimeout(() => {
                            console.log('model-viewer defined:', typeof customElements.get('model-viewer'));
                        }, 1000);
                    </script>
                </body>
                </html>
            """.trimIndent()

            // Încarcă HTML-ul în WebView cu baseURL corect pentru AssetLoader
            modelWebView?.loadDataWithBaseURL(
                "https://appassets.androidplatform.net/assets/",
                html,
                "text/html",
                "UTF-8",
                null
            )

        } catch (e: Exception) {
            showError("${getString(R.string.error_loading_model)}: ${e.message}")
        }
    }

    /**
     * Afișează/ascunde loading indicator
     */
    private fun showLoading(loading: Boolean) {
        binding.loadingLayout.visibility = if (loading) View.VISIBLE else View.GONE
        binding.errorLayout.visibility = View.GONE
    }

    /**
     * Afișează eroare
     */
    private fun showError(message: String) {
        binding.loadingLayout.visibility = View.GONE
        binding.errorLayout.visibility = View.VISIBLE
        binding.errorTextView.text = message
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        modelWebView?.destroy()
        modelWebView = null
    }
}
