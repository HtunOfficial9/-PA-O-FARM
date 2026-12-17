package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.data.repository.AuthRepository
import com.example.data.repository.CommunityRepository
import com.example.data.repository.CropRepository
import com.example.data.repository.FarmRepository
import com.example.data.repository.MarketRepository
import com.example.data.repository.PlantHealthRepository
import com.example.ui.screens.MainScreen
import com.example.ui.theme.PaoFarmTheme

class MainActivity : ComponentActivity() {

    private lateinit var authRepository: AuthRepository
    private lateinit var cropRepository: CropRepository
    private lateinit var marketRepository: MarketRepository
    private lateinit var farmRepository: FarmRepository
    private lateinit var communityRepository: CommunityRepository
    private lateinit var plantHealthRepository: PlantHealthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize production repositories with clean dependency architecture
        authRepository = AuthRepository(applicationContext)
        cropRepository = CropRepository(applicationContext)
        marketRepository = MarketRepository(applicationContext)
        farmRepository = FarmRepository(applicationContext)
        communityRepository = CommunityRepository(applicationContext)
        plantHealthRepository = PlantHealthRepository(applicationContext)

        setContent {
            PaoFarmTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen(
                        authRepo = authRepository,
                        cropRepo = cropRepository,
                        marketRepo = marketRepository,
                        farmRepo = farmRepository,
                        communityRepo = communityRepository,
                        healthRepo = plantHealthRepository
                    )
                }
            }
        }
    }
}
