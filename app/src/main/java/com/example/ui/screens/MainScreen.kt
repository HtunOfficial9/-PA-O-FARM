package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.AiAssistantRepository
import com.example.data.repository.AuthRepository
import com.example.data.repository.CommunityRepository
import com.example.data.repository.CropRepository
import com.example.data.repository.FarmRepository
import com.example.data.repository.MarketRepository
import com.example.data.repository.PlantHealthRepository
import com.example.ui.components.AppHeaderBar
import com.example.ui.components.LanguageSelectionDialog
import com.example.ui.screens.account.AccountScreen
import com.example.ui.screens.ai.AiAssistantScreen
import com.example.ui.screens.community.CommunityScreen
import com.example.ui.screens.crop.CropDetailScreen
import com.example.ui.screens.crop.CropGuideScreen
import com.example.ui.screens.farm.FieldDetailScreen
import com.example.ui.screens.farm.MyFarmScreen
import com.example.ui.screens.health.PlantHealthScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.market.MarketPricesScreen
import com.example.ui.screens.welcome.WelcomeScreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.HarvestGold
import com.example.utils.AppLanguage
import com.example.utils.AppStrings
import kotlinx.coroutines.launch

enum class MainDestination(
    val titleMy: String,
    val titlePao: String,
    val titleEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("ပင်မ", "လမ်းအွဉ်", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    FIELDS("စိုက်ခင်း", "နမ်းခြံ", "Fields", Icons.Filled.Eco, Icons.Outlined.Eco),
    AI("AI လက်ထောက်", "AI အကူ", "AI", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    MORE("အခြား", "အလင်ꩪ", "More", Icons.Filled.GridView, Icons.Outlined.GridView)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    authRepo: AuthRepository,
    cropRepo: CropRepository,
    marketRepo: MarketRepository,
    farmRepo: FarmRepository,
    communityRepo: CommunityRepository,
    healthRepo: PlantHealthRepository,
    aiRepo: AiAssistantRepository,
    currentThemeMode: com.example.ui.theme.AppThemeMode = com.example.ui.theme.AppThemeMode.SYSTEM,
    onThemeChange: (com.example.ui.theme.AppThemeMode) -> Unit = {}
) {
    val scope = rememberCoroutineScope()

    // Screen States
    var showWelcomeScreen by remember { mutableStateOf(true) }
    var currentDestination by remember { mutableStateOf(MainDestination.HOME) }
    var selectedCropDetailId by remember { mutableStateOf<String?>(null) }
    var selectedFieldData by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    var moreSubTabIndex by remember { mutableStateOf(0) } // 0: Crops, 1: Market, 2: Health, 3: Community, 4: Account
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showQuickActionSheet by remember { mutableStateOf(false) }

    // Observed Data
    val currentUser by authRepo.currentUser.collectAsState()
    val isFirebaseConnected by authRepo.firebaseConfigured.collectAsState()
    val crops by cropRepo.crops.collectAsState(initial = emptyList())
    val marketPrices by marketRepo.prices.collectAsState(initial = emptyList())
    val farmRecords by farmRepo.getRecords(currentUser?.uid ?: "").collectAsState(initial = emptyList())
    val communityPosts by communityRepo.posts.collectAsState(initial = emptyList())

    var activeLanguage by remember { mutableStateOf(AppStrings.currentLanguage) }

    // Onboarding / Welcome Screen (matches Screen 1 in mockup)
    if (showWelcomeScreen) {
        WelcomeScreen(
            currentLanguage = activeLanguage,
            onLanguageToggle = {
                val nextLang = if (activeLanguage == AppLanguage.BURMESE) AppLanguage.PAO else AppLanguage.BURMESE
                authRepo.setLanguage(nextLang)
                activeLanguage = nextLang
            },
            onGetStarted = {
                showWelcomeScreen = false
            }
        )
        return
    }

    // Handle Hardware / Gesture Back Navigation
    BackHandler(enabled = selectedFieldData != null || selectedCropDetailId != null || currentDestination != MainDestination.HOME) {
        when {
            selectedFieldData != null -> selectedFieldData = null
            selectedCropDetailId != null -> selectedCropDetailId = null
            currentDestination != MainDestination.HOME -> currentDestination = MainDestination.HOME
        }
    }

    Scaffold(
        containerColor = Color(0xFF09170E),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            if (selectedCropDetailId == null && selectedFieldData == null &&
                currentDestination != MainDestination.HOME && currentDestination != MainDestination.AI
            ) {
                AppHeaderBar(
                    title = when (currentDestination) {
                        MainDestination.FIELDS -> AppStrings.navMyFarm
                        MainDestination.MORE -> when (moreSubTabIndex) {
                            0 -> AppStrings.navCrops
                            1 -> AppStrings.navMarket
                            2 -> AppStrings.navHealth
                            3 -> AppStrings.navCommunity
                            else -> AppStrings.navAccount
                        }
                        else -> AppStrings.appName
                    },
                    subtitle = if (currentDestination == MainDestination.FIELDS) "Southern Shan State" else null,
                    onLanguageClick = { showLanguageDialog = true },
                    currentLanguage = activeLanguage
                )
            }
        },
        bottomBar = {
            if (selectedCropDetailId == null && selectedFieldData == null) {
                // Sleek Precision Agriculture Dark Bottom Bar (matches Center Screen in reference mockup)
                Surface(
                    color = Color(0xFF0C1F13),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1B3B26)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. HOME
                        val isHome = (currentDestination == MainDestination.HOME)
                        BottomNavItem(
                            icon = if (isHome) Icons.Filled.Home else Icons.Outlined.Home,
                            label = if (activeLanguage == AppLanguage.PAO) "လမ်းအွဉ်" else "Home",
                            isSelected = isHome,
                            onClick = { currentDestination = MainDestination.HOME },
                            tag = "nav_home"
                        )

                        // 2. FIELDS / FARM
                        val isFields = (currentDestination == MainDestination.FIELDS)
                        BottomNavItem(
                            icon = if (isFields) Icons.Filled.Eco else Icons.Outlined.Eco,
                            label = if (activeLanguage == AppLanguage.PAO) "နမ်းခြံ" else "Fields",
                            isSelected = isFields,
                            onClick = { currentDestination = MainDestination.FIELDS },
                            tag = "nav_fields"
                        )

                        // 3. CENTER BIG FLOATING ROUND ACTION BUTTON (+)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            FloatingActionButton(
                                onClick = { showQuickActionSheet = true },
                                containerColor = Color(0xFF45B96B),
                                contentColor = Color.White,
                                shape = CircleShape,
                                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                                modifier = Modifier
                                    .size(52.dp)
                                    .testTag("nav_fab_action")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Quick Actions",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        // 4. AI ALERTS
                        val isAi = (currentDestination == MainDestination.AI)
                        BottomNavItem(
                            icon = if (isAi) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                            label = "AI",
                            isSelected = isAi,
                            onClick = { currentDestination = MainDestination.AI },
                            tag = "nav_ai"
                        )

                        // 5. MORE
                        val isMore = (currentDestination == MainDestination.MORE)
                        BottomNavItem(
                            icon = if (isMore) Icons.Filled.GridView else Icons.Outlined.GridView,
                            label = if (activeLanguage == AppLanguage.PAO) "အလင်ꩪ" else "More",
                            isSelected = isMore,
                            onClick = { currentDestination = MainDestination.MORE },
                            tag = "nav_more"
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
            when {
                // Precision Agriculture Field Detail Screen (matches Screen 3 in mockup)
                selectedFieldData != null -> {
                    FieldDetailScreen(
                        fieldName = selectedFieldData!!.first,
                        cropType = selectedFieldData!!.second,
                        areaSize = selectedFieldData!!.third,
                        onBackClick = { selectedFieldData = null }
                    )
                }

                // Crop Detail Screen
                selectedCropDetailId != null -> {
                    val crop = cropRepo.getCropById(selectedCropDetailId!!)
                    CropDetailScreen(
                        crop = crop,
                        onBack = { selectedCropDetailId = null }
                    )
                }

                // Main Navigation Destinations
                else -> {
                    when (currentDestination) {
                        MainDestination.HOME -> {
                            HomeScreen(
                                currentUser = currentUser,
                                crops = crops,
                                marketPrices = marketPrices,
                                posts = communityPosts,
                                isFirebaseConnected = isFirebaseConnected,
                                onNavigateToCropDetail = { selectedCropDetailId = it },
                                onNavigateToCrops = {
                                    currentDestination = MainDestination.MORE
                                    moreSubTabIndex = 0
                                },
                                onNavigateToMarket = {
                                    currentDestination = MainDestination.MORE
                                    moreSubTabIndex = 1
                                },
                                onNavigateToHealth = {
                                    currentDestination = MainDestination.MORE
                                    moreSubTabIndex = 2
                                },
                                onNavigateToAi = { currentDestination = MainDestination.AI },
                                onNavigateToMyFarm = { currentDestination = MainDestination.FIELDS },
                                onNavigateToCommunity = {
                                    currentDestination = MainDestination.MORE
                                    moreSubTabIndex = 3
                                },
                                onNavigateToAccount = {
                                    currentDestination = MainDestination.MORE
                                    moreSubTabIndex = 4
                                },
                                onNavigateToFieldDetail = { fieldName, crop, area ->
                                    selectedFieldData = Triple(fieldName, crop, area)
                                },
                                onOpenLanguage = { showLanguageDialog = true },
                                onReplayWelcome = { showWelcomeScreen = true }
                            )
                        }

                        MainDestination.FIELDS -> {
                            MyFarmScreen(
                                records = farmRecords,
                                currentUser = currentUser,
                                onSaveRecord = { record ->
                                    scope.launch { farmRepo.saveRecord(record) }
                                },
                                onDeleteRecord = { recordId ->
                                    scope.launch { farmRepo.deleteRecord(recordId, currentUser?.uid ?: "") }
                                }
                            )
                        }

                        MainDestination.AI -> {
                            AiAssistantScreen(
                                aiRepo = aiRepo,
                                currentUser = currentUser,
                                currentLanguage = activeLanguage
                            )
                        }

                        MainDestination.MORE -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                ScrollableTabRow(
                                    selectedTabIndex = moreSubTabIndex,
                                    containerColor = Color(0xFF0F2618),
                                    contentColor = FreshGreen,
                                    edgePadding = 16.dp,
                                    indicator = { tabPositions ->
                                        TabRowDefaults.SecondaryIndicator(
                                            modifier = Modifier.tabIndicatorOffset(tabPositions[moreSubTabIndex]),
                                            color = FreshGreen
                                        )
                                    }
                                ) {
                                    Tab(
                                        selected = moreSubTabIndex == 0,
                                        onClick = { moreSubTabIndex = 0 },
                                        text = { Text(AppStrings.navCrops, fontWeight = FontWeight.SemiBold, color = if (moreSubTabIndex == 0) FreshGreen else Color(0xFFA5B8AB)) }
                                    )
                                    Tab(
                                        selected = moreSubTabIndex == 1,
                                        onClick = { moreSubTabIndex = 1 },
                                        text = { Text(AppStrings.navMarket, fontWeight = FontWeight.SemiBold, color = if (moreSubTabIndex == 1) FreshGreen else Color(0xFFA5B8AB)) }
                                    )
                                    Tab(
                                        selected = moreSubTabIndex == 2,
                                        onClick = { moreSubTabIndex = 2 },
                                        text = { Text(AppStrings.navHealth, fontWeight = FontWeight.SemiBold, color = if (moreSubTabIndex == 2) FreshGreen else Color(0xFFA5B8AB)) }
                                    )
                                    Tab(
                                        selected = moreSubTabIndex == 3,
                                        onClick = { moreSubTabIndex = 3 },
                                        text = { Text(AppStrings.navCommunity, fontWeight = FontWeight.SemiBold, color = if (moreSubTabIndex == 3) FreshGreen else Color(0xFFA5B8AB)) }
                                    )
                                    Tab(
                                        selected = moreSubTabIndex == 4,
                                        onClick = { moreSubTabIndex = 4 },
                                        text = { Text(if (activeLanguage == AppLanguage.PAO) "မီနူး / နမ်းအကောင့်" else "မီနူး / အကောင့် (Menu)", fontWeight = FontWeight.SemiBold, color = if (moreSubTabIndex == 4) FreshGreen else Color(0xFFA5B8AB)) }
                                    )
                                }

                                when (moreSubTabIndex) {
                                    0 -> CropGuideScreen(
                                        crops = crops,
                                        onCropClick = { selectedCropDetailId = it }
                                    )
                                    1 -> MarketPricesScreen(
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
                                    2 -> PlantHealthScreen(repository = healthRepo)
                                    3 -> CommunityScreen(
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
                                            moreSubTabIndex = 4
                                        }
                                    )
                                    4 -> AccountScreen(
                                        currentUser = currentUser,
                                        isFirebaseConnected = isFirebaseConnected,
                                        currentLanguage = activeLanguage,
                                        currentThemeMode = currentThemeMode,
                                        onThemeChange = onThemeChange,
                                        onNavigateToAiChat = {
                                            currentDestination = MainDestination.AI
                                        },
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
    }

    // Quick Action Bottom Sheet triggered from center (+) button
    if (showQuickActionSheet) {
        val sheetState = rememberModalBottomSheetState()
        ModalBottomSheet(
            onDismissRequest = { showQuickActionSheet = false },
            sheetState = sheetState,
            containerColor = Color(0xFF0F2618),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .size(width = 36.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF285638))
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    text = if (activeLanguage == AppLanguage.PAO) "လျင်မြန်သော လုပ်ဆောင်ချက်များ" else "လျင်မြန်သော လုပ်ဆောင်ချက်များ (Quick Actions)",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                QuickActionItem(
                    icon = Icons.Default.AutoAwesome,
                    iconTint = Color(0xFF68E08F),
                    title = "Ask AI Assistant",
                    subtitle = "စိုက်ပျိုးရေးမေးခွန်းများ AI အား မေးမြန်းမည်",
                    onClick = {
                        showQuickActionSheet = false
                        currentDestination = MainDestination.AI
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                QuickActionItem(
                    icon = Icons.Default.CameraAlt,
                    iconTint = Color(0xFF389BFF),
                    title = "Plant Health Scanner",
                    subtitle = "သီးနှံအရွက် ရောဂါလက္ခဏာ စစ်ဆေးမည်",
                    onClick = {
                        showQuickActionSheet = false
                        currentDestination = MainDestination.MORE
                        moreSubTabIndex = 2
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                QuickActionItem(
                    icon = Icons.Default.Eco,
                    iconTint = FreshGreen,
                    title = "Add Farm Record",
                    subtitle = "စိုက်ပျိုးမြေ စိုက်ခင်းမှတ်တမ်းသစ် ထည့်မည်",
                    onClick = {
                        showQuickActionSheet = false
                        currentDestination = MainDestination.FIELDS
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                QuickActionItem(
                    icon = Icons.Default.TrendingUp,
                    iconTint = HarvestGold,
                    title = "Submit Market Price",
                    subtitle = "ဒေသတွင်း သီးနှံပေါက်ဈေး အသစ်တင်ပြမည်",
                    onClick = {
                        showQuickActionSheet = false
                        currentDestination = MainDestination.MORE
                        moreSubTabIndex = 1
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                QuickActionItem(
                    icon = Icons.Default.GridView,
                    iconTint = Color(0xFF389BFF),
                    title = "App Menu & Settings",
                    subtitle = "Dark/Light မုဒ်၊ Update၊ Share၊ Contact နှင့် ဆော့ဖ်ဝဲအကြောင်း",
                    onClick = {
                        showQuickActionSheet = false
                        currentDestination = MainDestination.MORE
                        moreSubTabIndex = 4
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Language Selection Dialog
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

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) Color(0xFF45B96B) else Color(0xFF7E9786),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = if (isSelected) Color(0xFF45B96B) else Color(0xFF7E9786),
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun QuickActionItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        color = Color(0xFF142F1F),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF224831)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color(0xFF1B4029),
                shape = CircleShape,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = Color(0xFF8BA694),
                    fontSize = 11.sp
                )
            }
        }
    }
}
