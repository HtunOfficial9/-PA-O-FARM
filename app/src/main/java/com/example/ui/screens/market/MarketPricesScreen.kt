package com.example.ui.screens.market

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MarketPrice
import com.example.data.model.UserProfile
import com.example.ui.components.MarketPriceItemCard
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.FreshGreen
import com.example.utils.AppStrings

@Composable
fun MarketPricesScreen(
    prices: List<MarketPrice>,
    currentUser: UserProfile?,
    onSubmitPrice: (String, Long, String, String) -> Unit,
    onVerifyPrice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: All, 1: Verified Only, 2: Proposed
    var showProposeDialog by remember { mutableStateOf(false) }

    val filteredPrices = prices.filter { price ->
        when (selectedTab) {
            1 -> price.verified
            2 -> !price.verified
            else -> true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Market notice card
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = ForestGreen
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = AppStrings.marketNotice,
                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF1B5E20))
                )
            }
        }

        // Tab Row (All, Verified, Proposed)
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = ForestGreen
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("အားလုံး (${prices.size})", fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("အတည်ပြုပြီး (${prices.count { it.verified }})", fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("တောင်သူတင်ပြ (${prices.count { !it.verified }})", fontWeight = FontWeight.SemiBold) }
            )
        }

        // Action Row for Proposing Price
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "စုစုပေါင်း: ${filteredPrices.size} မျိုး",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            Button(
                onClick = { showProposeDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("propose_price_button")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(AppStrings.proposeNewPrice, fontSize = 12.sp)
            }
        }

        // Prices List
        LazyColumn(
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            items(filteredPrices) { price ->
                MarketPriceItemCard(
                    price = price,
                    isAdmin = currentUser?.isAdmin == true,
                    onVerifyClick = { onVerifyPrice(price.id) }
                )
            }
        }
    }

    if (showProposeDialog) {
        ProposePriceDialog(
            onDismiss = { showProposeDialog = false },
            onSubmit = { cropName, price, unit, market ->
                onSubmitPrice(cropName, price, unit, market)
                showProposeDialog = false
            }
        )
    }
}

@Composable
fun ProposePriceDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, Long, String, String) -> Unit
) {
    var cropName by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("၁ ပိဿာ") }
    var marketName by remember { mutableStateOf("အောင်ပန်း ကုန်စည်ဒိုင်") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = AppStrings.proposeNewPrice,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = cropName,
                    onValueChange = { cropName = it },
                    label = { Text(AppStrings.cropName) },
                    placeholder = { Text("ဥပမာ - အာလူး S1") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("propose_crop_name_field")
                )

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text(AppStrings.priceAmount) },
                    placeholder = { Text("ဥပမာ - 3800") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("propose_price_field")
                )

                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text(AppStrings.unitLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = marketName,
                    onValueChange = { marketName = it },
                    label = { Text(AppStrings.marketLocation) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toLongOrNull()
                    if (cropName.isBlank()) {
                        errorMessage = "သီးနှံအမည် ဖြည့်သွင်းပါ"
                    } else if (price == null || price <= 0) {
                        errorMessage = "မှန်ကန်သော ဈေးနှုန်း ထည့်သွင်းပါ"
                    } else {
                        onSubmit(cropName, price, unit, marketName)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier.testTag("submit_propose_price_button")
            ) {
                Text(AppStrings.submit)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(AppStrings.cancel)
            }
        }
    )
}
