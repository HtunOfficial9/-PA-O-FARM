package com.example.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shower
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CommunityPost
import com.example.data.model.CropGuide
import com.example.data.model.MarketPrice
import com.example.data.model.UserProfile
import com.example.ui.components.MarketPriceItemCard
import com.example.ui.components.StatusBanner
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.HarvestGold
import com.example.utils.AppStrings

@Composable
fun HomeScreen(
    currentUser: UserProfile?,
    crops: List<CropGuide>,
    marketPrices: List<MarketPrice>,
    posts: List<CommunityPost>,
    isFirebaseConnected: Boolean,
    onNavigateToCropDetail: (String) -> Unit,
    onNavigateToCrops: () -> Unit,
    onNavigateToMarket: () -> Unit,
    onNavigateToHealth: () -> Unit,
    onNavigateToAi: () -> Unit,
    onNavigateToMyFarm: () -> Unit,
    onNavigateToCommunity: () -> Unit,
    onNavigateToAccount: () -> Unit,
    onNavigateToFieldDetail: (fieldName: String, crop: String, area: String) -> Unit = { _, _, _ -> },
    onOpenLanguage: () -> Unit = {},
    onReplayWelcome: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF09170E)),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // TOP BAR: Farmer Profile Avatar, Greeting, Language & Notification Bell
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onNavigateToAccount() }
                ) {
                    // Profile Photo Avatar
                    Surface(
                        color = Color(0xFF143320),
                        shape = CircleShape,
                        border = androidx.compose.foundation.BorderStroke(2.dp, FreshGreen),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Hi, ${currentUser?.displayName ?: "Farmer"}👋",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Here's what's happening today",
                            color = Color(0xFFA5B8AB),
                            fontSize = 12.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Language Switcher Chip
                    Surface(
                        color = Color(0xFF12281B),
                        shape = CircleShape,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF234C32)),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onOpenLanguage() }
                            .testTag("home_lang_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = "Language",
                                tint = FreshGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (AppStrings.currentLanguage.code == "blk") "ပအိုဝ်ႏ" else "MY",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Notification Bell with indicator dot
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF12281B))
                            .border(1.dp, Color(0xFF234C32), CircleShape)
                            .clickable { onNavigateToCommunity() }
                            .testTag("home_notification_bell"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        // Green alert dot
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF55D480))
                                .align(Alignment.TopEnd)
                                .padding(2.dp)
                        )
                    }
                }
            }
        }

        // WEATHER CARD (matching Center Screen in reference)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF132B1C)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F482F)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .testTag("home_weather_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Weather: Icon, Temp, City
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.WbSunny,
                            contentDescription = "Weather",
                            tint = Color(0xFFF9D038),
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "28°",
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Raining",
                                    color = Color(0xFFC7EBD2),
                                    fontSize = 13.sp
                                )
                            }
                            Text(
                                text = "တောင်ကြီး • Shan State",
                                color = Color(0xFF8BA694),
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Right Weather Stats: Humidity, Wind, Rain chance
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Humidity", color = Color(0xFF8BA694), fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "65%", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Wind", color = Color(0xFF8BA694), fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "12 km/h", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Rain chance", color = Color(0xFF8BA694), fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "10%", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // FARM OVERVIEW SECTION (Header + 2x2 Metric Cards Grid)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.farmOverview,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = AppStrings.viewAll,
                        color = FreshGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onNavigateToMyFarm() }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Row 1 of 2x2 Grid: Total Area & Crops
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Total Area Card
                    MetricCard(
                        title = AppStrings.totalArea,
                        primaryValue = "125 ha",
                        subtitle = "+5 ha this month",
                        icon = Icons.Default.Eco,
                        iconBackground = Color(0xFF1B4029),
                        iconTint = FreshGreen,
                        modifier = Modifier.weight(1f)
                    )

                    // Crops Count Card
                    MetricCard(
                        title = AppStrings.activeCropsCount,
                        primaryValue = "4",
                        subtitle = AppStrings.activeCropsSubtitle,
                        icon = Icons.Default.Grass,
                        iconBackground = Color(0xFF1B4029),
                        iconTint = FreshGreen,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Row 2 of 2x2 Grid: Field Health & Estimated Yield
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Field Health Card
                    MetricCard(
                        title = AppStrings.fieldHealthLabel,
                        primaryValue = "85%",
                        subtitle = "Good condition",
                        icon = Icons.Default.Favorite,
                        iconBackground = Color(0xFF1B4029),
                        iconTint = Color(0xFF55D480),
                        modifier = Modifier.weight(1f)
                    )

                    // Estimated Yield Card
                    MetricCard(
                        title = AppStrings.estimatedYieldLabel,
                        primaryValue = "8.4 t/ha",
                        subtitle = "+12% vs last season",
                        icon = Icons.Default.TrendingUp,
                        iconBackground = Color(0xFF1B4029),
                        iconTint = FreshGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // ACTIVE FIELDS SECTION (Header + Active Field Cards)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.activeFields,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = AppStrings.viewAll,
                        color = FreshGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onNavigateToMyFarm() }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Field 1: North Field (Corn)
                ActiveFieldCard(
                    imageResId = R.drawable.img_field_corn,
                    fieldName = "North Field",
                    burmeseName = "မြောက်ဘက် စိုက်ခင်း (၁)",
                    cropName = "🌽 Corn",
                    area = "32 ha",
                    health = "Good",
                    status = "On Track",
                    isWarning = false,
                    onClick = {
                        onNavigateToFieldDetail("North Field", "Corn", "32 ha")
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Field 2: East Field (Soybean)
                ActiveFieldCard(
                    imageResId = R.drawable.shan_farm_hero,
                    fieldName = "East Field",
                    burmeseName = "အရှေ့ဘက် စိုက်ခင်း (၂)",
                    cropName = "🌱 Soybean",
                    area = "28 ha",
                    health = "Moderate",
                    status = "Need Attention",
                    isWarning = true,
                    onClick = {
                        onNavigateToFieldDetail("East Field", "Soybean", "28 ha")
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Field 3: Veg Ground (Highland Vegetables)
                ActiveFieldCard(
                    imageResId = R.drawable.pao_farm_logo,
                    fieldName = "Veg Ground",
                    burmeseName = "တောင်ပေါ် ဟင်းသီးဟင်းရွက်ခင်း",
                    cropName = "🥬 Spinach & Potato",
                    area = "10 ha",
                    health = "Good",
                    status = "On Track",
                    isWarning = false,
                    onClick = {
                        onNavigateToFieldDetail("Veg Ground", "Spinach & Potato", "10 ha")
                    }
                )
            }
        }

        // QUICK ACTION SHORTCUTS
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Quick Tools & AI",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickToolButton(
                        title = "AI Assistant",
                        icon = Icons.Default.AutoAwesome,
                        tint = Color(0xFF68E08F),
                        onClick = onNavigateToAi,
                        modifier = Modifier.weight(1f)
                    )

                    QuickToolButton(
                        title = "Plant Health",
                        icon = Icons.Default.CameraAlt,
                        tint = Color(0xFF389BFF),
                        onClick = onNavigateToHealth,
                        modifier = Modifier.weight(1f)
                    )

                    QuickToolButton(
                        title = "Market Prices",
                        icon = Icons.Default.TrendingUp,
                        tint = HarvestGold,
                        onClick = onNavigateToMarket,
                        modifier = Modifier.weight(1f)
                    )

                    QuickToolButton(
                        title = "Crop Guide",
                        icon = Icons.Default.Grass,
                        tint = FreshGreen,
                        onClick = onNavigateToCrops,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // REPLAY ONBOARDING / WELCOME TOUR BUTTON
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = Color(0xFF0F2618),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x3345B96B)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onReplayWelcome() }
                        .testTag("view_welcome_tour")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "✨ " + if (AppStrings.currentLanguage.code == "blk") "ထွားချာ လမ်းအွဉ်မိတ်ဆက် (Welcome Screen)" else "စတင်မိတ်ဆက် မျက်နှာပြင် ပြန်ကြည့်မည် (Welcome Screen)",
                            color = Color(0xFF90F7B4),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    primaryValue: String,
    subtitle: String,
    icon: ImageVector,
    iconBackground: Color,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF112619)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E432A)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = title,
                    color = Color(0xFF8BA694),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Surface(
                    color = iconBackground,
                    shape = CircleShape,
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = iconTint,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = primaryValue,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                color = FreshGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Composable
private fun ActiveFieldCard(
    imageResId: Int,
    fieldName: String,
    burmeseName: String,
    cropName: String,
    area: String,
    health: String,
    status: String,
    isWarning: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF112619)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F442C)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .testTag("active_field_${fieldName.replace(" ", "_")}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Field Image Thumbnail
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = fieldName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = fieldName,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = if (isWarning) Color(0x33E5A11E) else Color(0x3345B96B),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = status,
                            color = if (isWarning) HarvestGold else FreshGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = cropName,
                    color = Color(0xFF8BA694),
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Area", color = Color(0xFF6B8A74), fontSize = 10.sp)
                        Text(text = area, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Column {
                        Text(text = "Health", color = Color(0xFF6B8A74), fontSize = 10.sp)
                        Text(
                            text = health,
                            color = if (isWarning) HarvestGold else FreshGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column {
                        Text(text = "Status", color = Color(0xFF6B8A74), fontSize = 10.sp)
                        Text(text = status, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickToolButton(
    title: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFF112619),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E432A)),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
