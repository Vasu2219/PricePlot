package com.example.price_plot

import com.example.price_plot.ui.theme.ContentBg
import com.example.price_plot.ui.theme.DeepBlue
import com.example.price_plot.ui.theme.priceLensHeader
import com.example.price_plot.ui.theme.SunshineGradient
import androidx.compose.material.icons.filled.Person
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.price_plot.viewmodel.PriceViewModel

private val ProfBg        = ContentBg
private val ProfCardWhite = Color(0xFFFFFFFF)
private val ProfTextDark  = DeepBlue
private val ProfTextGray  = Color(0xFF6B7280)
private val ProfGreen     = Color(0xFF16A34A)
private val ProfRed       = Color(0xFFEF4444)
private val ProfDivider   = Color(0xFFE5E7EB)

data class ProfileMenuItem(
    val icon: ImageVector,
    val label: String,
    val tint: Color = Color(0xFF4B5563),
    val bgTint: Color = Color.Transparent,
    val isDestructive: Boolean = false
)

private val menuItems = listOf(
    ProfileMenuItem(Icons.Outlined.FavoriteBorder,    "My Wishlist",    tint = Color(0xFFEF4444)),
    ProfileMenuItem(Icons.Outlined.NotificationsNone, "Price Alerts",   tint = Color(0xFFF59E0B)),
    ProfileMenuItem(Icons.Outlined.BarChart,          "AI Analysis",    tint = Color(0xFF6366F1)),
    ProfileMenuItem(Icons.Outlined.Settings,          "Settings"),
    ProfileMenuItem(Icons.Outlined.HelpOutline,       "Help & Support"),
    ProfileMenuItem(Icons.AutoMirrored.Outlined.Logout, "Logout", tint = ProfRed, bgTint = Color(0xFFFEF2F2), isDestructive = true)
)

@Composable
fun ProfileScreen(
    onMyWishlist:  () -> Unit = {},
    onPriceAlerts: () -> Unit = {},
    onAiAnalysis:  () -> Unit = {},
    onSettings:    () -> Unit = {},
    onHelpSupport: () -> Unit = {},
    onLogout:      () -> Unit = {}
) {
    val vm: PriceViewModel = viewModel(LocalContext.current as ComponentActivity)

    val userName      by vm.username.collectAsState(initial = "")
    val email         by vm.email.collectAsState(initial = "")
    val profilePicUri by vm.profilePicUri.collectAsState(initial = null)
    val updateState   by vm.updateProfileState.collectAsState()
    val cart          by vm.cart.collectAsState()
    val wishlist      by vm.wishlist.collectAsState()
    val searchHistory by vm.searchHistory.collectAsState()

    val displayName  = userName?.takeIf { it.isNotBlank() } ?: "User"
    val displayEmail = email?.takeIf  { it.isNotBlank() } ?: ""

    var showEditDialog by remember { mutableStateOf(false) }

    LaunchedEffect(updateState) {
        if (updateState == "success") {
            showEditDialog = false
            vm.clearUpdateProfileState()
        }
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { vm.saveProfilePicUri(it.toString()) }
    }

    if (showEditDialog) {
        EditProfileDialog(
            currentUsername = displayName,
            currentEmail    = displayEmail,
            errorMessage    = if (updateState != null && updateState != "success") updateState else null,
            onDismiss = {
                showEditDialog = false
                vm.clearUpdateProfileState()
            },
            onSave = { newUsername, newEmail ->
                vm.updateProfile(newUsername, newEmail)
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfBg)
    ) {
        // Match the home banner.
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .priceLensHeader()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 20.dp)
            ) {
                // Avatar + name row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(DeepBlue)
                            .clickable { pickImageLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!profilePicUri.isNullOrBlank()) {
                            AsyncImage(
                                model = profilePicUri,
                                contentDescription = "Profile picture",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(Icons.Filled.Person, "Choose profile picture", Modifier.size(32.dp), tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName,
                            color = DeepBlue,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (displayEmail.isNotBlank()) {
                            Text(
                                text = displayEmail,
                                color = DeepBlue.copy(alpha = 0.86f),
                                fontSize = 12.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(DeepBlue)
                            .clickable { showEditDialog = true }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Edit",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Stats row — real counts
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        Triple(Icons.Outlined.TrackChanges, "${searchHistory.size}", "Tracked"),
                        Triple(Icons.Outlined.FavoriteBorder, "${wishlist.size}", "Wishlist"),
                        Triple(Icons.Outlined.ShoppingBag, "${cart.size}", "In Cart")
                    ).forEach { (icon, value, label) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.36f))
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(icon, contentDescription = label,
                                tint = DeepBlue, modifier = Modifier.size(22.dp))
                            Text(
                                text = value,
                                color = DeepBlue,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = label,
                                color = DeepBlue,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // Menu items
        item {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ProfCardWhite)
            ) {
                menuItems.forEachIndexed { index, item ->
                    val onClick: () -> Unit = when (item.label) {
                        "My Wishlist"    -> onMyWishlist
                        "Price Alerts"   -> onPriceAlerts
                        "AI Analysis"    -> onAiAnalysis
                        "Settings"       -> onSettings
                        "Help & Support" -> onHelpSupport
                        "Logout"         -> onLogout
                        else             -> ({})
                    }
                    ProfileMenuRow(item = item, onClick = onClick)
                    if (index < menuItems.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = ProfDivider,
                            thickness = 0.5.dp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun EditProfileDialog(
    currentUsername: String,
    currentEmail: String,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSave: (username: String, email: String) -> Unit
) {
    var username by remember { mutableStateOf(currentUsername) }
    var email    by remember { mutableStateOf(currentEmail) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Edit Profile", fontWeight = FontWeight.Bold, color = DeepBlue,
                modifier = Modifier.fillMaxWidth().background(SunshineGradient, RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!errorMessage.isNullOrBlank()) {
                    Text(errorMessage, color = ProfRed, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(username.trim(), email.trim()) },
                enabled = username.isNotBlank() && email.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ProfileMenuRow(item: ProfileMenuItem, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (item.bgTint != Color.Transparent)
                    Modifier.background(item.bgTint)
                else Modifier
            )
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    if (item.isDestructive) Color(0xFFFEE2E2) else Color(0xFFF3F4F6)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(item.icon, contentDescription = item.label,
                tint = item.tint, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = item.label,
            color = if (item.isDestructive) ProfRed else ProfTextDark,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Text("\u203A", color = ProfTextGray, fontSize = 18.sp)
    }
}
