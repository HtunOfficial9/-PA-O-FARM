package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.data.remote.configureAppCheck
import com.example.data.repository.AiAssistantRepository
import com.example.data.repository.AuthRepository
import com.example.data.repository.CommunityRepository
import com.example.data.repository.CropRepository
import com.example.data.repository.FarmRepository
import com.example.data.repository.MarketRepository
import com.example.data.repository.PlantHealthRepository
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.ui.screens.MainScreen
import com.example.ui.theme.PaoFarmTheme

class MainActivity : ComponentActivity() {

    private lateinit var authRepository: AuthRepository
    private lateinit var cropRepository: CropRepository
    private lateinit var marketRepository: MarketRepository
    private lateinit var farmRepository: FarmRepository
    private lateinit var communityRepository: CommunityRepository
    private lateinit var plantHealthRepository: PlantHealthRepository
    private lateinit var aiAssistantRepository: AiAssistantRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        // Initialize production repositories with clean dependency architecture
        authRepository = AuthRepository(applicationContext)
        cropRepository = CropRepository(applicationContext)
        marketRepository = MarketRepository(applicationContext)
        farmRepository = FarmRepository(applicationContext)
        communityRepository = CommunityRepository(applicationContext)
        plantHealthRepository = PlantHealthRepository(applicationContext)
        aiAssistantRepository = AiAssistantRepository(applicationContext)

        setContent {
            var currentThemeMode by remember {
                mutableStateOf(com.example.ui.theme.ThemePreference.getThemeMode(applicationContext))
            }

            PaoFarmTheme(themeMode = currentThemeMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen(
                        authRepo = authRepository,
                        cropRepo = cropRepository,
                        marketRepo = marketRepository,
                        farmRepo = farmRepository,
                        communityRepo = communityRepository,
                        healthRepo = plantHealthRepository,
                        aiRepo = aiAssistantRepository,
                        currentThemeMode = currentThemeMode,
                        onThemeChange = { newMode ->
                            currentThemeMode = newMode
                            com.example.ui.theme.ThemePreference.setThemeMode(applicationContext, newMode)
                        }
                    )
                }
            }
        }
    }
}
