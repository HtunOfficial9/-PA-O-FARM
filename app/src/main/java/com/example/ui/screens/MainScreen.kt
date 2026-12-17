package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.data.repository.AuthRepository
import com.example.data.repository.CommunityRepository
import com.example.data.repository.CropRepository
import com.example.data.repository.FarmRepository
import com.example.data.repository.MarketRepository
import com.example.data.repository.PlantHealthRepository
import com.example.ui.components.AppHeaderBar
import com.example.ui.components.LanguageSelectionDialog
import com.example.ui.screens.account.AccountScreen
import com.example.ui.screens.community.CommunityScreen
import com.example.ui.screens.crop.CropDetailScreen
import com.example.ui.screens.crop.CropGuideScreen
import com.example.ui.screens.farm.MyFarmScreen
import com.example.ui.screens.health.PlantHealthScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.market.MarketPricesScreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.FreshGreen
import com.example.utils.AppLanguage
import com.example.utils.AppStrings
import kotlinx.coroutines.launch

enum class MainDestination(
    val titleMy: String,
    val titlePao: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("ပင်မ", "လမ်းအွဉ်", Icons.Filled.Home, Icons.Outlined.Home),
    CROPS("သီးနှံ", "သီးနှံ", Icons.Filled.Grass, Icons.Outlined.Grass),
    MARKET("ပေါက်ဈေး", "ဆေꩪနုံꩪ", Icons.Filled.TrendingUp, Icons.Outlined.TrendingUp),
    HEALTH("ကျန်းမာရေး", "ခြွိုင်ႏသန်ꩪ", Icons.Filled.CameraAlt, Icons.Outlined.CameraAlt),
    FARM("ကျွန်ုပ်ခြံ", "နမ်းခြံ", Icons.Filled.Eco, Icons.Outlined.Eco)
}

@Composable
fun MainScreen(
    authRepo: AuthRepository,
    cropRepo: CropRepository,
    marketRepo: MarketRepository,
    farmRepo: FarmRepository,
    communityRepo: CommunityRepository,
    healthRepo: PlantHealthRepository
) {
    val scope = rememberCoroutineScope()

    var currentDestination by remember { mutableStateOf(MainDestination.HOME) }
    var selectedCropDetailId by remember { mutableStateOf<String?>(null) }
    var farmTabSubIndex by remember { mutableStateOf(0) } // 0: My Farm, 1: Community, 2: Account
    var showLanguageDialog by remember { mutableStateOf(false) }

    // Observed Data
    val currentUser by authRepo.currentUser.collectAsState()
    val isFirebaseConnected by authRepo.firebaseConfigured.collectAsState()
    val crops by cropRepo.crops.collectAsState(initial = emptyList())
    val marketPrices by marketRepo.prices.collectAsState(initial = emptyList())
    val farmRecords by farmRepo.getRecords(currentUser?.uid ?: "").collectAsState(initial = emptyList())
    val communityPosts by communityRepo.posts.collectAsState(initial = emptyList())

    var activeLanguage by remember { mutableStateOf(AppStrings.currentLanguage) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            if (selectedCropDetailId == null) {
                AppHeaderBar(
                    title = when (currentDestination) {
                        MainDestination.HOME -> AppStrings.appName
                        MainDestination.CROPS -> AppStrings.navCrops
                        MainDestination.MARKET -> AppStrings.navMarket
                        MainDestination.HEALTH -> AppStrings.navHealth
                        MainDestination.FARM -> if (farmTabSubIndex == 0) AppStrings.navMyFarm else if (farmTabSubIndex == 1) AppStrings.navCommunity else AppStrings.navAccount
                    },
                    subtitle = if (currentDestination == MainDestination.HOME) "Southern Shan State" else null,
                    onLanguageClick = { showLanguageDialog = true },
                    currentLanguage = activeLanguage
                )
            }
        },
        bottomBar = {
            if (selectedCropDetailId == null) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    MainDestination.values().forEach { dest ->
                        val isSelected = (currentDestination == dest)
                        val label = if (activeLanguage == AppLanguage.PAO) dest.titlePao else dest.titleMy
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                currentDestination = dest
                            },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = label
                                )
                            },
                            label = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ForestGreen,
                                selectedTextColor = ForestGreen,
                                indicatorColor = Color(0xFFD4F4DC)
                            ),
                            modifier = Modifier.testTag("nav_item_${dest.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (selectedCropDetailId != null) {
                val crop = cropRepo.getCropById(selectedCropDetailId!!)
                CropDetailScreen(
                    crop = crop,
                    onBack = { selectedCropDetailId = null }
                )
            } else {
                when (currentDestination) {
                    MainDestination.HOME -> {
                        HomeScreen(
                            currentUser = currentUser,
                            crops = crops,
                            marketPrices = marketPrices,
                            posts = communityPosts,
                            isFirebaseConnected = isFirebaseConnected,
                            onNavigateToCropDetail = { selectedCropDetailId = it },
                            onNavigateToCrops = { currentDestination = MainDestination.CROPS },
                            onNavigateToMarket = { currentDestination = MainDestination.MARKET },
                            onNavigateToHealth = { currentDestination = MainDestination.HEALTH },
                            onNavigateToMyFarm = {
                                currentDestination = MainDestination.FARM
                                farmTabSubIndex = 0
                            },
                            onNavigateToCommunity = {
                                currentDestination = MainDestination.FARM
                                farmTabSubIndex = 1
                            },
                            onNavigateToAccount = {
                                currentDestination = MainDestination.FARM
                                farmTabSubIndex = 2
                            }
                        )
                    }
                    MainDestination.CROPS -> {
                        CropGuideScreen(
                            crops = crops,
                            onCropClick = { selectedCropDetailId = it }
                        )
                    }
                    MainDestination.MARKET -> {
                        MarketPricesScreen(
                            prices = marketPrices,
                            currentUser = currentUser,
                            onSubmitPrice = { cropName, price, unit, market ->
                                scope.launch {
                                    marketRepo.submitProposedPrice(
                                        cropName = cropName,
                                        price = price,
                                        unit = unit,
                                        marketName = market,
                                        submittedBy = currentUser?.uid ?: "local_farmer",
                                        submittedByName = currentUser?.displayName ?: "တောင်သူ"
                                    )
                                }
                            },
                            onVerifyPrice = { priceId ->
                                scope.launch {
                                    marketRepo.verifyPrice(priceId)
                                }
                            }
                        )
                    }
                    MainDestination.HEALTH -> {
                        PlantHealthScreen(repository = healthRepo)
                    }
                    MainDestination.FARM -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            TabRow(
                                selectedTabIndex = farmTabSubIndex,
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = ForestGreen
                            ) {
                                Tab(
                                    selected = farmTabSubIndex == 0,
                                    onClick = { farmTabSubIndex = 0 },
                                    text = { Text(AppStrings.navMyFarm, fontWeight = FontWeight.SemiBold) }
                                )
                                Tab(
                                    selected = farmTabSubIndex == 1,
                                    onClick = { farmTabSubIndex = 1 },
                                    text = { Text(AppStrings.navCommunity, fontWeight = FontWeight.SemiBold) }
                                )
                                Tab(
                                    selected = farmTabSubIndex == 2,
                                    onClick = { farmTabSubIndex = 2 },
                                    text = { Text(AppStrings.navAccount, fontWeight = FontWeight.SemiBold) }
                                )
                            }

                            when (farmTabSubIndex) {
                                0 -> MyFarmScreen(
                                    records = farmRecords,
                                    currentUser = currentUser,
                                    onSaveRecord = { record ->
                                        scope.launch { farmRepo.saveRecord(record) }
                                    },
                                    onDeleteRecord = { recordId ->
                                        scope.launch { farmRepo.deleteRecord(recordId, currentUser?.uid ?: "") }
                                    }
                                )
                                1 -> CommunityScreen(
                                    posts = communityPosts,
                                    currentUser = currentUser,
                                    commentsProvider = { postId -> communityRepo.getComments(postId) },
                                    onCreatePost = { text, imageUrl ->
                                        scope.launch {
                                            communityRepo.createPost(
                                                text = text,
                                                imageUrl = imageUrl,
                                                authorUid = currentUser?.uid ?: "guest",
                                                authorName = currentUser?.displayName ?: "တောင်သူ"
                                            )
                                        }
                                    },
                                    onToggleLike = { postId -> communityRepo.toggleLike(postId) },
                                    onAddComment = { postId, text ->
                                        scope.launch {
                                            communityRepo.addComment(
                                                postId = postId,
                                                text = text,
                                                authorUid = currentUser?.uid ?: "guest",
                                                authorName = currentUser?.displayName ?: "တောင်သူ"
                                            )
                                        }
                                    },
                                    onDeletePost = { postId ->
                                        communityRepo.deletePost(
                                            postId = postId,
                                            currentUid = currentUser?.uid ?: "",
                                            isAdmin = currentUser?.isAdmin == true
                                        )
                                    },
                                    onRequireLogin = {
                                        farmTabSubIndex = 2
                                    }
                                )
                                2 -> AccountScreen(
                                    currentUser = currentUser,
                                    isFirebaseConnected = isFirebaseConnected,
                                    currentLanguage = activeLanguage,
                                    onOpenLanguageDialog = { showLanguageDialog = true },
                                    onLogin = { email, pass ->
                                        scope.launch { authRepo.login(email, pass) }
                                    },
                                    onRegister = { name, email, pass ->
                                        scope.launch { authRepo.register(name, email, pass) }
                                    },
                                    onLogout = { authRepo.logout() },
                                    onDeleteAccount = {
                                        scope.launch { authRepo.deleteAccount() }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLanguageDialog) {
        LanguageSelectionDialog(
            currentLanguage = activeLanguage,
            onSelectLanguage = { lang ->
                authRepo.setLanguage(lang)
                activeLanguage = lang
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false }
        )
    }
}
