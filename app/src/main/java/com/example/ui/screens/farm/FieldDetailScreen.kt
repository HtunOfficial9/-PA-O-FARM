package com.example.ui.screens.farm

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.FreshGreen
import com.example.utils.AppStrings

@Composable
fun FieldDetailScreen(
    fieldName: String = "North Field",
    cropType: String = "Corn",
    areaSize: String = "32 ha",
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Overview, 1: Irrigation, 2: Scouting, 3: Task
    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF09170E)),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        // Top App Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = statusBarPadding + 8.dp, start = 12.dp, end = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("field_detail_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = fieldName,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$cropType • $areaSize",
                        color = Color(0xFFA5B8AB),
                        fontSize = 12.sp
                    )
                }

                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More",
                        tint = Color.White
                    )
                }
            }
        }

        // Aerial Drone / Satellite NDVI Heatmap Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF132B1C)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F482F)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("field_ndvi_card")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ndvi_field_map),
                        contentDescription = "NDVI Field Scan",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Subtle gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x33000000), Color(0x66000000))
                                )
                            )
                    )

                    // Top Left NDVI Legend Pill
                    Surface(
                        color = Color(0xCC09170E),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(FreshGreen)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "NDVI 0.85 (High Health)",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Bottom Floating Action Controls on Map
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color(0xCC09170E),
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Radar,
                                    contentDescription = "Drone Scout",
                                    tint = FreshGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Surface(
                            color = Color(0xCC09170E),
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Fullscreen,
                                    contentDescription = "Fullscreen",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Action Tabs: Overview, Irrigation, Scouting, Task
        item {
            val tabs = listOf(
                AppStrings.overviewTab,
                AppStrings.irrigationTab,
                AppStrings.scoutingTab,
                AppStrings.taskTab
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { index, label ->
                    val isSelected = selectedTab == index
                    Surface(
                        color = if (isSelected) Color(0xFF1D4A2D) else Color(0xFF102619),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) FreshGreen else Color(0xFF1D3B26)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedTab = index }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) Color.White else Color(0xFFA5B8AB),
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Field Health Index Section (with Bezier Line Curve Chart)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF112619)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F442C)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = AppStrings.fieldHealthIndex,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Info",
                                tint = Color(0xFF7E9786),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "85%",
                                    color = Color.White,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = Color(0x3345B96B),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "Good",
                                        color = FreshGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "+10% vs last week",
                                color = FreshGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Line Chart with Canvas (matching reference design curve)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Draw horizontal reference lines
                            drawLine(
                                color = Color(0x1AFFFFFF),
                                start = Offset(0f, h * 0.2f),
                                end = Offset(w, h * 0.2f),
                                strokeWidth = 1.dp.toPx()
                            )
                            drawLine(
                                color = Color(0x1AFFFFFF),
                                start = Offset(0f, h * 0.6f),
                                end = Offset(w, h * 0.6f),
                                strokeWidth = 1.dp.toPx()
                            )

                            // Smooth curve points representing 85% health trend
                            val points = listOf(
                                Offset(0f, h * 0.75f),
                                Offset(w * 0.25f, h * 0.35f),
                                Offset(w * 0.50f, h * 0.50f),
                                Offset(w * 0.75f, h * 0.20f),
                                Offset(w, h * 0.30f)
                            )

                            // Path for gradient area fill
                            val fillPath = Path().apply {
                                moveTo(0f, h)
                                lineTo(points[0].x, points[0].y)
                                cubicTo(
                                    w * 0.12f, h * 0.55f,
                                    w * 0.18f, h * 0.35f,
                                    points[1].x, points[1].y
                                )
                                cubicTo(
                                    w * 0.32f, h * 0.35f,
                                    w * 0.42f, h * 0.50f,
                                    points[2].x, points[2].y
                                )
                                cubicTo(
                                    w * 0.58f, h * 0.50f,
                                    w * 0.68f, h * 0.20f,
                                    points[3].x, points[3].y
                                )
                                cubicTo(
                                    w * 0.85f, h * 0.20f,
                                    w * 0.92f, h * 0.30f,
                                    points[4].x, points[4].y
                                )
                                lineTo(w, h)
                                close()
                            }

                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    listOf(Color(0x5545B96B), Color(0x0045B96B)),
                                    startY = 0f,
                                    endY = h
                                )
                            )

                            // Stroke Path
                            val strokePath = Path().apply {
                                moveTo(points[0].x, points[0].y)
                                cubicTo(
                                    w * 0.12f, h * 0.55f,
                                    w * 0.18f, h * 0.35f,
                                    points[1].x, points[1].y
                                )
                                cubicTo(
                                    w * 0.32f, h * 0.35f,
                                    w * 0.42f, h * 0.50f,
                                    points[2].x, points[2].y
                                )
                                cubicTo(
                                    w * 0.58f, h * 0.50f,
                                    w * 0.68f, h * 0.20f,
                                    points[3].x, points[3].y
                                )
                                cubicTo(
                                    w * 0.85f, h * 0.20f,
                                    w * 0.92f, h * 0.30f,
                                    points[4].x, points[4].y
                                )
                            }

                            drawPath(
                                path = strokePath,
                                color = Color(0xFF55D480),
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }

                    // X-axis day indicators
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("1", "8", "15", "22", "29").forEach { day ->
                            Text(
                                text = day,
                                color = Color(0xFF7E9786),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // Recent Activity Section
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF112619)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F442C)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.recentActivity,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = AppStrings.viewAll,
                            color = FreshGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Activity 1: Irrigation
                    ActivityRow(
                        icon = Icons.Default.WaterDrop,
                        iconTint = Color(0xFF389BFF),
                        title = "Irrigation Completed",
                        subtitle = "North Field • May 29, 8:30 AM",
                        statusText = "Completed"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Activity 2: Fertilizer
                    ActivityRow(
                        icon = Icons.Default.Eco,
                        iconTint = FreshGreen,
                        title = "Fertilizer Application",
                        subtitle = "North Field • May 28, 2:15 PM",
                        statusText = "Completed"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Activity 3: Drone Scouting
                    ActivityRow(
                        icon = Icons.Default.Radar,
                        iconTint = Color(0xFFE5A11E),
                        title = "Drone Scouting",
                        subtitle = "North Field • May 28, 9:45 AM",
                        statusText = "Completed"
                    )
                }
            }
        }
    }
}

@Composable
private fun ActivityRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    statusText: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = Color(0xFF173824),
                shape = CircleShape,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    color = Color(0xFF8BA694),
                    fontSize = 11.sp
                )
            }
        }

        Surface(
            color = Color(0x3345B96B),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = statusText,
                color = FreshGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
