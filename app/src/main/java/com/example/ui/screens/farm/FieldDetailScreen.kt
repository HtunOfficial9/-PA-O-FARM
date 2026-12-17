package com.example.ui.screens.farm

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.HarvestGold
import com.example.utils.AppStrings

@Composable
fun FieldDetailScreen(
    fieldName: String = "Veg Ground",
    cropType: String = "Spinach & Potato",
    areaSize: String = "10 ha",
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) } // 0: Overview, 1: Irrigation, 2: Scouting, 3: Task
    var showFullscreenMapDialog by remember { mutableStateOf(false) }
    var showDroneScoutDialog by remember { mutableStateOf(false) }
    var isIrrigating by remember { mutableStateOf(false) }

    val taskItems = remember {
        mutableStateListOf(
            TaskState("ရေစက်နှင့် အစက်ချပိုက်လိုင်း စစ်ဆေးရန်", isDone = true),
            TaskState("ဇုန် B အတွက် သဘာဝမြေဆွေးနှင့် အာဟာရကျွေးရန်", isDone = false),
            TaskState("အရွက်လောင်ရောဂါနှင့် ငမြှောင်တောင်ပိုး စစ်ဆေးရန်", isDone = false),
            TaskState("ခန့်မှန်းရိတ်သိမ်းရက် မှတ်တမ်းတင်ရန်", isDone = false)
        )
    }

    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF09170E)),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Top App Bar (Compact Mobile Header)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = statusBarPadding + 6.dp, start = 8.dp, end = 8.dp, bottom = 4.dp),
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
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$cropType • $areaSize",
                        color = Color(0xFFA5B8AB),
                        fontSize = 11.sp
                    )
                }

                IconButton(onClick = {
                    Toast.makeText(context, "$fieldName ($cropType)", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More",
                        tint = Color.White
                    )
                }
            }
        }

        // Aerial Drone / Satellite NDVI Heatmap Card (Mobile Sized: height 180dp)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF132B1C)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F482F)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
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
                                    listOf(Color(0x22000000), Color(0x66000000))
                                )
                            )
                    )

                    // Top Left NDVI Legend Pill
                    Surface(
                        color = Color(0xCC09170E),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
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
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Bottom Floating Action Controls on Map (ACTIVE & CLICKABLE)
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // 1. Drone Scout Button (Opens Drone Telemetry)
                        Surface(
                            color = Color(0xE609170E),
                            shape = CircleShape,
                            border = androidx.compose.foundation.BorderStroke(1.dp, FreshGreen),
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { showDroneScoutDialog = true }
                                .testTag("btn_drone_scout")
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

                        // 2. Fullscreen Zoom Button (Opens Fullscreen Zoomable View)
                        Surface(
                            color = Color(0xE609170E),
                            shape = CircleShape,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF389BFF)),
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { showFullscreenMapDialog = true }
                                .testTag("btn_fullscreen_map")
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

        // Action Tabs: Overview, Irrigation, Scouting, Task (Functional Switching)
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
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tabs.forEachIndexed { index, label ->
                    val isSelected = selectedTab == index
                    Surface(
                        color = if (isSelected) Color(0xFF1D4A2D) else Color(0xFF102619),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) FreshGreen else Color(0xFF1D3B26)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedTab = index }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) Color.White else Color(0xFFA5B8AB),
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // TAB CONTENT 0: OVERVIEW
        if (selectedTab == 0) {
            // Field Health Index Section (Mobile-Tuned Compact Card)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF112619)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F442C)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = AppStrings.fieldHealthIndex,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Info",
                                    tint = Color(0xFF7E9786),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "85%",
                                    color = Color.White,
                                    fontSize = 24.sp,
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
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "+10% vs last week",
                                color = FreshGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Compact Smooth Bezier Line Curve (Height: 85dp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(85.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height

                                drawLine(
                                    color = Color(0x1AFFFFFF),
                                    start = Offset(0f, h * 0.3f),
                                    end = Offset(w, h * 0.3f),
                                    strokeWidth = 1.dp.toPx()
                                )
                                drawLine(
                                    color = Color(0x1AFFFFFF),
                                    start = Offset(0f, h * 0.7f),
                                    end = Offset(w, h * 0.7f),
                                    strokeWidth = 1.dp.toPx()
                                )

                                val points = listOf(
                                    Offset(0f, h * 0.75f),
                                    Offset(w * 0.25f, h * 0.35f),
                                    Offset(w * 0.50f, h * 0.50f),
                                    Offset(w * 0.75f, h * 0.20f),
                                    Offset(w, h * 0.30f)
                                )

                                val fillPath = Path().apply {
                                    moveTo(0f, h)
                                    lineTo(points[0].x, points[0].y)
                                    cubicTo(w * 0.12f, h * 0.55f, w * 0.18f, h * 0.35f, points[1].x, points[1].y)
                                    cubicTo(w * 0.32f, h * 0.35f, w * 0.42f, h * 0.50f, points[2].x, points[2].y)
                                    cubicTo(w * 0.58f, h * 0.50f, w * 0.68f, h * 0.20f, points[3].x, points[3].y)
                                    cubicTo(w * 0.85f, h * 0.20f, w * 0.92f, h * 0.30f, points[4].x, points[4].y)
                                    lineTo(w, h)
                                    close()
                                }

                                drawPath(
                                    path = fillPath,
                                    brush = Brush.verticalGradient(
                                        listOf(Color(0x4445B96B), Color(0x0045B96B)),
                                        startY = 0f,
                                        endY = h
                                    )
                                )

                                val strokePath = Path().apply {
                                    moveTo(points[0].x, points[0].y)
                                    cubicTo(w * 0.12f, h * 0.55f, w * 0.18f, h * 0.35f, points[1].x, points[1].y)
                                    cubicTo(w * 0.32f, h * 0.35f, w * 0.42f, h * 0.50f, points[2].x, points[2].y)
                                    cubicTo(w * 0.58f, h * 0.50f, w * 0.68f, h * 0.20f, points[3].x, points[3].y)
                                    cubicTo(w * 0.85f, h * 0.20f, w * 0.92f, h * 0.30f, points[4].x, points[4].y)
                                }

                                drawPath(
                                    path = strokePath,
                                    color = Color(0xFF55D480),
                                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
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
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }

            // Soil & Microclimate Snapshot Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MicroMetric(
                        icon = Icons.Default.WaterDrop,
                        tint = Color(0xFF389BFF),
                        label = "မြေဆီလွှာအစိုဓာတ်",
                        value = "42%",
                        status = "ပုံမှန်",
                        modifier = Modifier.weight(1f)
                    )
                    MicroMetric(
                        icon = Icons.Default.Thermostat,
                        tint = HarvestGold,
                        label = "အပူချိန်",
                        value = "24°C",
                        status = "သင့်တော်",
                        modifier = Modifier.weight(1f)
                    )
                    MicroMetric(
                        icon = Icons.Default.Air,
                        tint = FreshGreen,
                        label = "လေတိုက်နှုန်း",
                        value = "8 km/h",
                        status = "သာယာ",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Recent Activity Section
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF112619)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F442C)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = AppStrings.recentActivity,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = AppStrings.viewAll,
                                color = FreshGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        ActivityRow(
                            icon = Icons.Default.WaterDrop,
                            iconTint = Color(0xFF389BFF),
                            title = "Irrigation Completed",
                            subtitle = "$fieldName • May 29, 8:30 AM",
                            statusText = "Completed"
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        ActivityRow(
                            icon = Icons.Default.Eco,
                            iconTint = FreshGreen,
                            title = "Fertilizer Application",
                            subtitle = "$fieldName • May 28, 2:15 PM",
                            statusText = "Completed"
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        ActivityRow(
                            icon = Icons.Default.Radar,
                            iconTint = Color(0xFFE5A11E),
                            title = "Drone Scouting",
                            subtitle = "$fieldName • May 28, 9:45 AM",
                            statusText = "Completed"
                        )
                    }
                }
            }
        }

        // TAB CONTENT 1: IRRIGATION (Interactive Controller)
        if (selectedTab == 1) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF112619)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F442C)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "စမတ် အစက်ချရေသွင်းစနစ်",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = if (isIrrigating) Color(0x3345B96B) else Color(0x337E9786),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (isIrrigating) "ရေသွင်းနေသည်" else "အသင့်အနေအထား",
                                    color = if (isIrrigating) FreshGreen else Color(0xFFA5B8AB),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("ရေစီးဆင်းမှု", color = Color(0xFF8BA694), fontSize = 11.sp)
                                Text("850 L/hr", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("မြေဆီအစိုဓာတ်", color = Color(0xFF8BA694), fontSize = 11.sp)
                                Text("42% (သင့်တော်)", color = FreshGreen, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("လည်ပတ်ချိန်", color = Color(0xFF8BA694), fontSize = 11.sp)
                                Text("45 mins", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = {
                                isIrrigating = !isIrrigating
                                Toast.makeText(
                                    context,
                                    if (isIrrigating) "အစက်ချရေသွင်းစနစ် စတင်လည်ပတ်နေပါသည်" else "ရေသွင်းစနစ် ရပ်တန့်လိုက်ပါပြီ",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isIrrigating) Color(0xFFD32F2F) else Color(0xFF16834A)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = if (isIrrigating) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isIrrigating) "ရေသွင်းစနစ် ရပ်တန့်မည်" else "ရေသွင်းစနစ် စတင်မည်",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // TAB CONTENT 2: SCOUTING (Drone Anomaly Reports)
        if (selectedTab == 2) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF112619)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F442C)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ဒရုန်း ကွင်းဆင်းစစ်ဆေးချက်များ",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { showDroneScoutDialog = true }) {
                                Icon(Icons.Default.Radar, contentDescription = "Scan", tint = FreshGreen)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        ScoutReportItem(
                            zone = "ဇုန် A (အနောက်ဘက်)",
                            status = "ကျန်းမာသန်စွမ်း (NDVI 0.88)",
                            detail = "အရွက်များ စိမ်းလန်းပြီး သီးနှံကြီးထွားမှု ကောင်းမွန်ပါသည်။",
                            isWarning = false
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        ScoutReportItem(
                            zone = "ဇုန် B (မြောက်ဘက်)",
                            status = "အာဟာရလိုအပ်ချက်ရှိ (NDVI 0.65)",
                            detail = "နိုက်ထရိုဂျင် အနည်းငယ် လိုအပ်နိုင်ပါသည်။ သဘာဝမြေဆွေး ကျွေးပေးရန် အကြံပြုပါသည်။",
                            isWarning = true
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        ScoutReportItem(
                            zone = "ဇုန် C (တောင်ဘက်)",
                            status = "ရေသွင်းလုံလောက် (NDVI 0.82)",
                            detail = "အစိုဓာတ် မျှတပြီး ပိုးမွှားလက္ခဏာ မတွေ့ရှိရပါ။",
                            isWarning = false
                        )
                    }
                }
            }
        }

        // TAB CONTENT 3: TASK CHECKLIST (Interactive Farm Work)
        if (selectedTab == 3) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF112619)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F442C)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "$fieldName လုပ်ငန်းတာဝန်များ (Tasks)",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        taskItems.forEachIndexed { index, task ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        taskItems[index] = task.copy(isDone = !task.isDone)
                                    }
                            ) {
                                Checkbox(
                                    checked = task.isDone,
                                    onCheckedChange = { isChecked ->
                                        taskItems[index] = task.copy(isDone = isChecked)
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = FreshGreen,
                                        uncheckedColor = Color(0xFF7E9786)
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = task.title,
                                    color = if (task.isDone) Color(0xFF7E9786) else Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = if (task.isDone) FontWeight.Normal else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // FULLSCREEN NDVI MAP DIALOG
    if (showFullscreenMapDialog) {
        Dialog(
            onDismissRequest = { showFullscreenMapDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_ndvi_field_map),
                    contentDescription = "Full NDVI Satellite Map",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )

                // Top Close Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = statusBarPadding + 16.dp, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(0xCC09170E),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "NDVI Heatmap: $fieldName ($cropType)",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    IconButton(
                        onClick = { showFullscreenMapDialog = false },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xCC09170E))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
            }
        }
    }

    // DRONE SCOUTING TELEMETRY DIALOG
    if (showDroneScoutDialog) {
        AlertDialog(
            onDismissRequest = { showDroneScoutDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FlightTakeoff, contentDescription = null, tint = FreshGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ဒရုန်းပျံသန်းစစ်ဆေးမှု (DJI Agras)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("စိုက်ခင်း: $fieldName ($areaSize)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("သီးနှံ: $cropType", fontSize = 12.sp, color = Color.Gray)

                    Surface(
                        color = Color(0xFF143020),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("ဘက်ထရီ:", color = Color.LightGray, fontSize = 12.sp)
                                Text("88% (လုံလောက်)", color = FreshGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("ပျံသန်းအမြင့်:", color = Color.LightGray, fontSize = 12.sp)
                                Text("35 m", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("ကင်မရာအာရုံခံစနစ်:", color = Color.LightGray, fontSize = 12.sp)
                                Text("Multi-spectral NDVI", color = Color(0xFF389BFF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("ကွင်းဆင်းအခြေအနေ:", color = Color.LightGray, fontSize = 12.sp)
                                Text("စစ်ဆေးမှု ပြီးဆုံးပါပြီ", color = FreshGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Text(
                        text = "သီးနှံကြီးထွားမှု ၈၅% ကောင်းမွန်ပြီး ဇုန် A နှင့် C တွင် အထူးကောင်းမွန်ပါသည်။",
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showDroneScoutDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16834A))
                ) {
                    Text("နားလည်ပါပြီ")
                }
            }
        )
    }
}

private data class TaskState(val title: String, var isDone: Boolean)

@Composable
private fun MicroMetric(
    icon: ImageVector,
    tint: Color,
    label: String,
    value: String,
    status: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFF112619),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E432A)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(text = label, color = Color(0xFF8BA694), fontSize = 9.sp, maxLines = 1)
        }
    }
}

@Composable
private fun ScoutReportItem(
    zone: String,
    status: String,
    detail: String,
    isWarning: Boolean
) {
    Surface(
        color = if (isWarning) Color(0x1AE5A11E) else Color(0x1A45B96B),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isWarning) HarvestGold else FreshGreen),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = zone, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(
                    text = status,
                    color = if (isWarning) HarvestGold else FreshGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = detail, color = Color(0xFFD4E5D8), fontSize = 11.sp)
        }
    }
}

@Composable
private fun ActivityRow(
    icon: ImageVector,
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
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    color = Color(0xFF8BA694),
                    fontSize = 10.sp
                )
            }
        }

        Surface(
            color = Color(0x3345B96B),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = statusText,
                color = FreshGreen,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}
