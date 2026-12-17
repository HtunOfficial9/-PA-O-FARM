package com.example.ui.screens.account

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.HarvestGold
import com.example.utils.AppLanguage
import com.example.utils.AppStrings

private const val APK_DOWNLOAD_URL = "https://github.com/hhtun4001-glitch/PaoFarm/releases"
private const val CONTACT_EMAIL = "htunofficial9@gmail.com"
private const val CONTACT_FACEBOOK = "https://www.facebook.com/share/1Ct7ps9Vcj/"

@Composable
fun AccountScreen(
    currentUser: UserProfile?,
    isFirebaseConnected: Boolean,
    currentLanguage: AppLanguage,
    currentThemeMode: AppThemeMode,
    onThemeChange: (AppThemeMode) -> Unit,
    onNavigateToAiChat: () -> Unit,
    onOpenLanguageDialog: () -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String) -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var showAuthDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showFirebaseGuideDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showAboutUsDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // User Profile Header Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentUser?.displayName ?: "ဧည့်သည် တောင်သူ",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            text = currentUser?.email?.ifBlank { "အကောင့်ဖွင့်လှစ်ထားခြင်းမရှိသေးပါ" }
                                ?: "စက်တွင်း အော့ဖ်လိုင်းအသုံးပြုမှု",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        if (currentUser?.isAdmin == true) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFE8F5E9),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = ForestGreen,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Admin Verified",
                                        color = ForestGreen,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    if (currentUser == null) {
                        Button(
                            onClick = { showAuthDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("account_login_trigger")
                        ) {
                            Text(AppStrings.loginButton, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // 1. THEME MODE SELECTION (Dark Mode / Light Mode / System Default)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SettingsBrightness,
                            contentDescription = null,
                            tint = ForestGreen,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Theme / အသွင်အပြင် ရွေးချယ်မှု",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Light Mode Option
                        ThemeOptionChip(
                            title = "Light Mode",
                            burmese = "အလင်း",
                            icon = Icons.Default.LightMode,
                            isSelected = currentThemeMode == AppThemeMode.LIGHT,
                            onClick = { onThemeChange(AppThemeMode.LIGHT) },
                            modifier = Modifier.weight(1f)
                        )

                        // Dark Mode Option
                        ThemeOptionChip(
                            title = "Dark Mode",
                            burmese = "အမှောင်",
                            icon = Icons.Default.DarkMode,
                            isSelected = currentThemeMode == AppThemeMode.DARK,
                            onClick = { onThemeChange(AppThemeMode.DARK) },
                            modifier = Modifier.weight(1f)
                        )

                        // System Default Option
                        ThemeOptionChip(
                            title = "System",
                            burmese = "စနစ်ပုံသေ",
                            icon = Icons.Default.SettingsBrightness,
                            isSelected = currentThemeMode == AppThemeMode.SYSTEM,
                            onClick = { onThemeChange(AppThemeMode.SYSTEM) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 2. AI CHAT & UPDATE SHORTCUTS
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // AI Chat
                    MenuActionRow(
                        icon = Icons.Default.AutoAwesome,
                        iconTint = Color(0xFF45B96B),
                        title = "Ai Chat / AI စိုက်ပျိုးရေးလက်ထောက်",
                        subtitle = "သီးနှံပြဿနာနှင့် စိုက်ပျိုးနည်းများ AI အား မေးမြန်းမည်",
                        badge = "Smart AI",
                        onClick = onNavigateToAiChat
                    )

                    Divider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    // Update
                    MenuActionRow(
                        icon = Icons.Default.SystemUpdate,
                        iconTint = Color(0xFF389BFF),
                        title = "Update / အက်ပ် ဗားရှင်းစစ်ဆေးခြင်း",
                        subtitle = "Version 1.0.0 (Release Build)",
                        badge = "v1.0.0",
                        onClick = { showUpdateDialog = true }
                    )
                }
            }
        }

        // 3. APP SHARE, APK DOWNLOAD, APK COPY LINK
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // APP Share
                    MenuActionRow(
                        icon = Icons.Default.Share,
                        iconTint = ForestGreen,
                        title = "APP Share / အက်ပ် မျှဝေမည်",
                        subtitle = "တောင်သူမိတ်ဆွေများထံ အက်ပ်ဒေါင်းလုဒ်လင့်ခ် မျှဝေပါ",
                        onClick = {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_SUBJECT, "PA.O FARM Android Application")
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "PA.O FARM – ရှမ်းပြည်နယ်တောင်ပိုင်းနှင့် ပအိုဝ်းဒေသ တောင်သူဦးကြီးများအတွက် ခေတ်မီစမတ်စိုက်ပျိုးရေး နည်းပညာလက်ထောက် အက်ပ်ကို အခမဲ့ ရယူအသုံးပြုနိုင်ပါပြီ။\n\nAPK ဒေါင်းလုဒ်ရယူရန်: $APK_DOWNLOAD_URL\nဆက်သွယ်ရန် Email: $CONTACT_EMAIL"
                                )
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share PA.O FARM"))
                        }
                    )

                    Divider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    // APK Download
                    MenuActionRow(
                        icon = Icons.Default.Download,
                        iconTint = Color(0xFFE5A11E),
                        title = "APK Download / တိုက်ရိုက်ဒေါင်းလုဒ်ရယူရန်",
                        subtitle = "GitHub Release မှ နောက်ဆုံးထွက် APK ဖိုင်ကို ရယူမည်",
                        onClick = {
                            val downloadIntent = Intent(Intent.ACTION_VIEW, Uri.parse(APK_DOWNLOAD_URL))
                            context.startActivity(downloadIntent)
                        }
                    )

                    Divider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    // APK Copy Link
                    MenuActionRow(
                        icon = Icons.Default.ContentCopy,
                        iconTint = Color(0xFF8E44AD),
                        title = "APK Copy Link / ဒေါင်းလုဒ်လင့်ခ် ကူးယူမည်",
                        subtitle = APK_DOWNLOAD_URL,
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("PA.O FARM APK Link", APK_DOWNLOAD_URL)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "APK ဒေါင်းလုဒ်လင့်ခ်ကို ကူးယူပြီးပါပြီ (Link copied)", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        // 4. CONTACT & ABOUT US (htunofficial9@gmail.com, Facebook, hkun aye Htun)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // Contact Email
                    MenuActionRow(
                        icon = Icons.Default.Email,
                        iconTint = Color(0xFFD32F2F),
                        title = "Contact Email",
                        subtitle = CONTACT_EMAIL,
                        onClick = {
                            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:$CONTACT_EMAIL?subject=PA.O FARM Application Inquiry")
                            }
                            try {
                                context.startActivity(emailIntent)
                            } catch (e: Exception) {
                                Toast.makeText(context, CONTACT_EMAIL, Toast.LENGTH_LONG).show()
                            }
                        }
                    )

                    Divider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    // Contact Facebook
                    MenuActionRow(
                        icon = Icons.Default.Public,
                        iconTint = Color(0xFF1877F2),
                        title = "Contact Facebook",
                        subtitle = "https://www.facebook.com/share/1Ct7ps9Vcj/",
                        onClick = {
                            val fbIntent = Intent(Intent.ACTION_VIEW, Uri.parse(CONTACT_FACEBOOK))
                            context.startActivity(fbIntent)
                        }
                    )

                    Divider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    // About Us (hkun aye Htun)
                    MenuActionRow(
                        icon = Icons.Default.Info,
                        iconTint = ForestGreen,
                        title = "About Us / ဆော့ဖ်ဝဲအကြောင်း",
                        subtitle = "Developer: Hkun Aye Htun (ခွန်အေးထွန်း)",
                        badge = "About",
                        onClick = { showAboutUsDialog = true }
                    )
                }
            }
        }

        // 5. LANGUAGE & CLOUD STATUS
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenLanguageDialog() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = null,
                            tint = ForestGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = AppStrings.switchLanguage,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "လက်ရှိ - ${currentLanguage.nativeName}",
                                style = MaterialTheme.typography.bodySmall.copy(color = ForestGreen)
                            )
                        }
                    }

                    Text(
                        text = "ပြောင်းမည်",
                        style = MaterialTheme.typography.labelMedium.copy(color = ForestGreen, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Firebase Cloud Connection Status Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isFirebaseConnected) Color(0xFFE8F5E9) else Color(0xFFFFF8E1)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isFirebaseConnected) Icons.Default.CloudDone else Icons.Default.CloudQueue,
                            contentDescription = null,
                            tint = if (isFirebaseConnected) ForestGreen else Color(0xFFE65100),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isFirebaseConnected) "Firebase Cloud Connected" else "Firebase Offline / Local Mode",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isFirebaseConnected) Color(0xFF1B5E20) else Color(0xFFBF360C)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isFirebaseConnected) {
                            "Firestore နှင့် အွန်လိုင်းဒေတာ အချိန်နှင့်တပြေးညီ ချိတ်ဆက်ထားပါသည်။ ဒေတာများ လုံခြုံစွာ သိမ်းဆည်းနေပါသည်။"
                        } else {
                            "အော့ဖ်လိုင်း စက်တွင်းမှတ်တမ်းစနစ်ဖြင့် ချောမွေ့စွာ အသုံးပြုနေပါသည်။ အွန်လိုင်း Cloud Sync ရယူရန် Firebase ချိတ်ဆက်နည်းကို ကြည့်ရှုနိုင်ပါသည်။"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (isFirebaseConnected) Color(0xFF2E7D32) else Color(0xFF5D4037)
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { showFirebaseGuideDialog = true },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Firebase ချိတ်ဆက်နည်း လမ်းညွှန်ဖတ်မည်", fontSize = 12.sp)
                    }
                }
            }
        }

        // Account Logout & Delete Buttons
        if (currentUser != null) {
            item {
                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("logout_button")
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppStrings.logoutButton,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                TextButton(
                    onClick = { showDeleteConfirmDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delete_account_button")
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.deleteAccount,
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }

    // ABOUT US DIALOG (hkun aye Htun)
    if (showAboutUsDialog) {
        AlertDialog(
            onDismissRequest = { showAboutUsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("About Us (ဆော့ဖ်ဝဲအကြောင်း)", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "PA.O FARM – Native Android App",
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Developer & Architect: Hkun Aye Htun (ခွန်အေးထွန်း)",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Version: 1.0.0 (Southern Shan State AgTech)",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Text(
                        text = "ဆော့ဖ်ဝဲရည်ရွယ်ချက်နှင့် အကြောင်းရင်း -",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    Text(
                        text = "PA.O FARM အက်ပ်ကို ရှမ်းပြည်နယ်တောင်ပိုင်းနှင့် ပအိုဝ်းကိုယ်ပိုင်အုပ်ချုပ်ခွင့်ရဒေသရှိ တောင်သူဦးကြီးများအတွက် ခေတ်မီစမတ်နည်းပညာများဖြင့် စိုက်ပျိုးထုတ်လုပ်မှု အဆင့်အတန်းမြင့်မားလာစေရန် ရည်ရွယ်၍ Hkun Aye Htun မှ ဖန်တီးတည်ဆောက်ထားခြင်း ဖြစ်ပါသည်။\n\nဤဆော့ဖ်ဝဲတွင် သီးနှံစိုက်ပျိုးနည်းလမ်းညွှန်ချက်များ၊ အောင်ပန်း/တောင်ကြီး ဒေသပေါက်ဈေးများ၊ Google Gemini AI နည်းပညာသုံး အပင်ရောဂါစစ်ဆေးမှုနှင့် လယ်ယာစိုက်ခင်းစီမံခန့်ခွဲမှုစနစ်များကို မြန်မာနှင့် ပအိုဝ်း ဘာသာစကားနှစ်မျိုးစလုံးဖြင့် စုံလင်စွာ ထည့်သွင်းပေးထားပါသည်။",
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("ဆက်သွယ်ရန်လိပ်စာ:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("📧 $CONTACT_EMAIL", fontSize = 11.sp)
                            Text("🌐 Facebook Page: facebook.com/share/1Ct7ps9Vcj/", fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAboutUsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Text("နားလည်ပါပြီ")
                }
            }
        )
    }

    // UPDATE CHECK DIALOG
    if (showUpdateDialog) {
        AlertDialog(
            onDismissRequest = { showUpdateDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("App Update Check", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "လက်ရှိအသုံးပြုနေသော PA.O FARM ဗားရှင်း (v1.0.0) သည် နောက်ဆုံးထွက် ဗားရှင်းဖြစ်ပါသည်!",
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "GitHub Release မှ အသစ်ထွက်ရှိသော APK ဗားရှင်းများကိုလည်း အောက်ပါ ခလုတ်မှတစ်ဆင့် စစ်ဆေးရယူနိုင်ပါသည်။",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showUpdateDialog = false
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(APK_DOWNLOAD_URL))
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Check Online Release")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showUpdateDialog = false }) {
                    Text("ပိတ်မည်")
                }
            }
        )
    }

    // FIREBASE GUIDE DIALOG
    if (showFirebaseGuideDialog) {
        AlertDialog(
            onDismissRequest = { showFirebaseGuideDialog = false },
            title = { Text("Firebase ချိတ်ဆက်နည်း", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "PA.O FARM တွင် Cloud Firestore နှင့် Auth ကို စနစ်တကျ ထည့်သွင်းထားပြီး ဖြစ်ပါသည်။",
                        fontSize = 13.sp
                    )
                    Text(
                        text = "1. Firebase Console တွင် 'PA.O FARM' ပရောဂျက်တစ်ခု ပြုလုပ်ပါ။\n" +
                                "2. google-services.json ဖိုင်ကို app/ ဖိုဒါထဲသို့ ထည့်သွင်းပါ။\n" +
                                "3. Cloud Firestore နှင့် Authentication (Email/Password) ကို ဖွင့်လှစ်ပေးလိုက်ရုံဖြင့် အလိုအလျောက် Cloud Sync ပြုလုပ်ပါမည်။",
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showFirebaseGuideDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Text("နားလည်ပါပြီ")
                }
            }
        )
    }

    // DELETE ACCOUNT CONFIRM DIALOG
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text(AppStrings.deleteAccount, color = MaterialTheme.colorScheme.error) },
            text = {
                Text("သင်၏ အကောင့်နှင့် ကိုယ်ရေးမှတ်တမ်းများကို အပြီးတိုင် ဖျက်သိမ်းမည် ဖြစ်ပါသည်။ ဤလုပ်ဆောင်ချက်ကို ပြန်လည်ပြင်ဆင်၍ မရနိုင်ပါ။ ဆက်လက်လုပ်ဆောင်လိုပါသလား?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("အတည်ပြုသည်", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text(AppStrings.cancel)
                }
            }
        )
    }

    // AUTH (LOGIN / REGISTER) DIALOG
    if (showAuthDialog) {
        var isRegisterMode by remember { mutableStateOf(false) }
        var name by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var errorMessage by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAuthDialog = false },
            title = {
                Text(
                    text = if (isRegisterMode) AppStrings.registerTitle else AppStrings.loginTitle,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isRegisterMode) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(AppStrings.displayNameLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(AppStrings.emailLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(AppStrings.passwordLabel) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }

                    TextButton(
                        onClick = {
                            isRegisterMode = !isRegisterMode
                            errorMessage = null
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(
                            text = if (isRegisterMode) AppStrings.alreadyHaveAccount else AppStrings.needAccount,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (email.isBlank() || password.isBlank()) {
                            errorMessage = "ကျေးဇူးပြု၍ အချက်အလက်များ ပြည့်စုံစွာ ဖြည့်သွင်းပါ"
                            return@Button
                        }
                        if (isRegisterMode) {
                            if (name.isBlank()) {
                                errorMessage = "အမည် ထည့်သွင်းပေးပါ"
                                return@Button
                            }
                            onRegister(name, email, password)
                        } else {
                            onLogin(email, password)
                        }
                        showAuthDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Text(if (isRegisterMode) AppStrings.registerButton else AppStrings.loginButton)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAuthDialog = false }) {
                    Text(AppStrings.cancel)
                }
            }
        )
    }
}

@Composable
private fun ThemeOptionChip(
    title: String,
    burmese: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) ForestGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        ),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) ForestGreen else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = burmese,
                fontSize = 9.sp,
                color = if (isSelected) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MenuActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    badge: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = iconTint.copy(alpha = 0.12f),
            shape = CircleShape,
            modifier = Modifier.size(40.dp)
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

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                if (badge != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        color = ForestGreen.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = badge,
                            color = ForestGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                maxLines = 1
            )
        }
    }
}
