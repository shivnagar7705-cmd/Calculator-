package com.example

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calculator.ads.InterstitialAdManager
import com.example.calculator.ui.CalculatorViewModel
import com.example.calculator.ui.navigation.ProCalcApp
import com.example.ui.theme.ProCalcTheme
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private lateinit var interstitialAdManager: InterstitialAdManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        interstitialAdManager = InterstitialAdManager(applicationContext)

        // Initialize Mobile Ads SDK off the main thread to avoid startup stalls/ANRs
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                MobileAds.initialize(applicationContext) {}
                withContext(Dispatchers.Main) {
                    if (!isFinishing && !isDestroyed) {
                        interstitialAdManager.loadAd()
                    }
                }
            } catch (e: Exception) {
                Log.w("MainActivity", "MobileAds initialization failed", e)
            }
        }

        setContent {
            val context = androidx.compose.ui.platform.LocalContext.current.applicationContext as android.app.Application
            val viewModel: CalculatorViewModel = viewModel(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        return CalculatorViewModel(context) as T
                    }
                }
            )
            val userSettings by viewModel.userSettings.collectAsStateWithLifecycle()

            ProCalcTheme(themeMode = userSettings.themeMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ProCalcApp(
                        viewModel = viewModel,
                        interstitialAdManager = interstitialAdManager
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        if (::interstitialAdManager.isInitialized) {
            interstitialAdManager.release()
        }
        super.onDestroy()
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    androidx.compose.material3.Text(text = "Hello $name!", modifier = modifier)
}
