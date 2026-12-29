package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GiveawayEntry
import com.example.data.RegistrationStatus
import com.example.data.TopupOrder
import com.example.data.TournamentRegistration
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.EmptyArenaState
import com.example.ui.components.StatusPill
import com.example.ui.components.arenaTextFieldColors
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.FlamePrimary
import com.example.ui.theme.FreeEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TrophyGold

@Composable
fun ProfileScreen(
    userEmail: String,
    defaultDisplayName: String,
    profileState: UiState<UserProfile?>,
    registrationsState: UiState<List<TournamentRegistration>>,
    ordersState: UiState<List<TopupOrder>>,
    entriesState: UiState<List<GiveawayEntry>>,
    isSubmitting: Boolean,
    onSaveProfile: (name: String, ign: String, uid: String, phone: String) -> Unit,
    onCancelRegistration: (String) -> Unit,
    onSignOutClick: () -> Unit,
    isGuestMode: Boolean = false,
    isAuthLoading: Boolean = false,
    authErrorMessage: String? = null,
    onGoogleSignInClick: () -> Unit = {}
) {
    val profile = (profileState as? UiState.Success)?.data
    val registrations = (registrationsState as? UiState.Success)?.data.orEmpty()
    val orders = (ordersState as? UiState.Success)?.data.orEmpty()
    val entries = (entriesState as? UiState.Success)?.data.orEmpty()

    var displayName by remember { mutableStateOf(defaultDisplayName.ifBlank { "Player" }) }
    var inGameName by remember { mutableStateOf("") }
    var playerUid by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    LaunchedEffect(profile) {
        if (profile != null) {
            displayName = profile.displayName.ifBlank { defaultDisplayName.ifBlank { "Player" } }
            inGameName = profile.inGameName
            playerUid = profile.playerUid
            phone = profile.phone
        }
    }

    val activeMatches = remember(registrations) {
        registrations.filter { RegistrationStatus.fromWire(it.status) != RegistrationStatus.CANCELLED }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header Account Card
        item {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(FlamePrimary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = FlamePrimary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isGuestMode) "গেস্ট প্লেয়ার" else displayName.ifBlank { "Player" },
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        if (isGuestMode) {
                            Text(
                                text = "টুর্নামেন্ট ও টপ-আপ সেভ করতে Google দিয়ে সাইন ইন করুন।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TrophyGold
                            )
                        } else if (userEmail.isNotBlank()) {
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!isGuestMode && playerUid.isNotBlank()) {
                            Text(
                                text = "FF UID: $playerUid",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = ChakraPetchFontFamily),
                                color = DiamondCyan
                            )
                        }
                    }
                }
            }
        }

        // 2. Live Summary Metrics
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ProfileStatCard("সক্রিয় ম্যাচ", "${activeMatches.size}", FlamePrimary, Modifier.weight(1f))
                ProfileStatCard("টপ-আপ অর্ডার", "${orders.size}", DiamondCyan, Modifier.weight(1f))
                ProfileStatCard("গিভওয়ে টিকিট", "${entries.size}", TrophyGold, Modifier.weight(1f))
            }
        }

        // 3. Guest Sign-In Card OR Editable Gaming Info Form
        if (isGuestMode) {
            item {
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "অ্যাকাউন্ট যুক্ত করুন",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Google দিয়ে সাইন ইন করলে আপনার ম্যাচ এন্ট্রি, টপ-আপ অর্ডার ও গিভওয়ে টিকিট নিরাপদে ক্লাউডে সংরক্ষিত থাকবে।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!authErrorMessage.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = authErrorMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onGoogleSignInClick,
                            enabled = !isAuthLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FlamePrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("profile_google_sign_in_button")
                        ) {
                            if (isAuthLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.sign_in_with_google), style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "গেমিং প্রোফাইল তথ্য",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "একবার সেভ করলে ম্যাচ ও টপ-আপে স্বয়ংক্রিয়ভাবে বসে যাবে।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it.take(60) },
                            label = { Text("আপনার নাম") },
                            singleLine = true,
                            colors = arenaTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_name_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = inGameName,
                            onValueChange = { inGameName = it.take(40) },
                            label = { Text("ইন-গেম নাম (IGN)") },
                            singleLine = true,
                            colors = arenaTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_ign_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = playerUid,
                            onValueChange = { playerUid = it.filter(Char::isDigit).take(20) },
                            label = { Text("Free Fire UID") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = arenaTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_uid_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it.take(20) },
                            label = { Text("বিকাশ / নগদ নম্বর") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = arenaTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_phone_input")
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { onSaveProfile(displayName, inGameName, playerUid, phone) },
                            enabled = !isSubmitting && displayName.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = FlamePrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("save_profile_button")
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("প্রোফাইল সেভ করুন", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
            }
        }

        // 4. My Active Tournament Registrations
        item {
            Text(
                text = "আমার টুর্নামেন্ট তালিকা",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        }

        if (activeMatches.isEmpty()) {
            item {
                EmptyArenaState(
                    icon = Icons.Filled.SportsEsports,
                    title = "কোনো সক্রিয় ম্যাচ নেই",
                    subtitle = "টুর্নামেন্ট ট্যাব থেকে ফ্রি অথবা ৳২০ ম্যাচে জয়েন করুন।"
                )
            }
        } else {
            items(activeMatches, key = { it.id }) { reg ->
                val status = RegistrationStatus.fromWire(reg.status)
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = if (status == RegistrationStatus.CONFIRMED) FreeEmerald else TrophyGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = reg.tournamentTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = "${reg.scheduleText} • ${reg.mapName} • UID: ${reg.playerUid}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            StatusPill(
                                label = status.labelBn,
                                containerColor = if (status == RegistrationStatus.CONFIRMED) {
                                    FreeEmerald.copy(alpha = 0.16f)
                                } else {
                                    TrophyGold.copy(alpha = 0.16f)
                                },
                                contentColor = if (status == RegistrationStatus.CONFIRMED) FreeEmerald else TrophyGold
                            )
                        }
                        OutlinedButton(
                            onClick = { onCancelRegistration(reg.tournamentId) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("বাতিল", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // 5. Sign Out / Back to Login Button
        item {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onSignOutClick,
                border = BorderStroke(
                    1.dp,
                    if (isGuestMode) DiamondCyan.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (isGuestMode) DiamondCyan else MaterialTheme.colorScheme.error
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag(if (isGuestMode) "back_to_login_button" else "sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isGuestMode) "লগইন স্ক্রিনে ফিরুন" else stringResource(R.string.sign_out),
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun ProfileStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = ObsidianSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ObsidianOutline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = ChakraPetchFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
