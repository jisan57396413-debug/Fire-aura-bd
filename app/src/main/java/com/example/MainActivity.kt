package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOut
import com.example.data.ArenaRepository
import com.example.data.GiveawayCampaign
import com.example.data.TopupPackage
import com.example.data.TournamentDisplayItem
import com.example.data.UiState
import com.example.ui.ArenaMessage
import com.example.ui.ArenaViewModel
import com.example.ui.components.GiveawayEntrySheet
import com.example.ui.components.HostTournamentSheet
import com.example.ui.components.JoinTournamentSheet
import com.example.ui.components.TopupCheckoutSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GiveawayScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TopupScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.FireArenaTheme
import com.example.ui.theme.FlameBright
import com.example.ui.theme.FlamePrimary
import com.example.ui.theme.FreeEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TrophyGold
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class ArenaTab(
    val routeTag: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val accent: Color
) {
    TOURNAMENTS("tournaments", R.string.nav_tournaments, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, FlamePrimary),
    TOPUP("topup", R.string.nav_topup, Icons.Filled.Diamond, Icons.Outlined.Diamond, DiamondCyan),
    GIVEAWAY("giveaway", R.string.nav_giveaway, Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard, TrophyGold),
    PROFILE("profile", R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person, FreeEmerald)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FireArenaTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        key(uid) {
            FireArenaMainShell(
                currentUserId = uid,
                userEmail = user.email.orEmpty(),
                defaultDisplayName = user.displayName.orEmpty()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FireArenaMainShell(
    currentUserId: String,
    userEmail: String,
    defaultDisplayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: ArenaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                ArenaViewModel(ArenaRepository(db), currentUserId)
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val communityRoomsState by viewModel.communityRoomsState.collectAsStateWithLifecycle()
    val registrationsState by viewModel.registrationsState.collectAsStateWithLifecycle()
    val topupOrdersState by viewModel.topupOrdersState.collectAsStateWithLifecycle()
    val giveawayEntriesState by viewModel.giveawayEntriesState.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

    val savedProfile = (profileState as? UiState.Success)?.data
    val defaultUid = savedProfile?.playerUid.orEmpty()
    val defaultIgn = savedProfile?.inGameName.orEmpty()
    val defaultPhone = savedProfile?.phone.orEmpty()

    var activeTab by remember { mutableStateOf(ArenaTab.TOURNAMENTS) }
    var selectedTournamentToJoin by remember { mutableStateOf<TournamentDisplayItem?>(null) }
    var showHostSheet by remember { mutableStateOf(false) }
    var selectedTopupPack by remember { mutableStateOf<TopupPackage?>(null) }
    var selectedGiveaway by remember { mutableStateOf<GiveawayCampaign?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            val text = when (message) {
                is ArenaMessage.Success -> message.text
                is ArenaMessage.Error -> message.text
            }
            snackbarHostState.showSnackbar(text)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBg,
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = ObsidianSurface,
                        titleContentColor = Color.White
                    ),
                    title = {
                        Text(
                            text = if (activeTab == ArenaTab.TOURNAMENTS) {
                                "FIREARENA BD"
                            } else {
                                stringResource(activeTab.labelRes)
                            },
                            style = if (activeTab == ArenaTab.TOURNAMENTS) {
                                MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = ChakraPetchFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                MaterialTheme.typography.titleLarge
                            },
                            color = if (activeTab == ArenaTab.TOURNAMENTS) FlameBright else Color.White
                        )
                    }
                )
            },
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ObsidianSurfaceVariant,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = ObsidianSurface
                    ) {
                        ArenaTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = tab.accent,
                                    selectedTextColor = tab.accent,
                                    indicatorColor = tab.accent.copy(alpha = 0.16f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${tab.routeTag}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = ObsidianSurface) {
                        ArenaTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = tab.accent,
                                    selectedTextColor = tab.accent,
                                    indicatorColor = tab.accent.copy(alpha = 0.16f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("rail_${tab.routeTag}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (activeTab) {
                        ArenaTab.TOURNAMENTS -> TournamentsScreen(
                            currentUserId = currentUserId,
                            communityRoomsState = communityRoomsState,
                            registrationsState = registrationsState,
                            onJoinClick = { selectedTournamentToJoin = it },
                            onCancelJoinClick = { viewModel.cancelRegistration(it) },
                            onHostClick = { showHostSheet = true },
                            onDeleteRoomClick = { viewModel.deleteCommunityTournament(it) },
                            onOpenTopup = { activeTab = ArenaTab.TOPUP },
                            onOpenGiveaway = { activeTab = ArenaTab.GIVEAWAY }
                        )
                        ArenaTab.TOPUP -> TopupScreen(
                            ordersState = topupOrdersState,
                            onSelectPackage = { selectedTopupPack = it },
                            onCancelPendingOrder = { viewModel.deletePendingTopupOrder(it) }
                        )
                        ArenaTab.GIVEAWAY -> GiveawayScreen(
                            entriesState = giveawayEntriesState,
                            onEnterGiveaway = { selectedGiveaway = it }
                        )
                        ArenaTab.PROFILE -> ProfileScreen(
                            userEmail = userEmail,
                            defaultDisplayName = defaultDisplayName,
                            profileState = profileState,
                            registrationsState = registrationsState,
                            ordersState = topupOrdersState,
                            entriesState = giveawayEntriesState,
                            isSubmitting = isSubmitting,
                            onSaveProfile = { name, ign, uid, phone ->
                                viewModel.saveProfile(name, ign, uid, phone)
                            },
                            onCancelRegistration = { viewModel.cancelRegistration(it) },
                            onSignOutClick = {
                                signOut(credentialManager = credentialManager, scope = scope)
                            }
                        )
                    }
                }
            }
        }
    }

    // --- Modal Bottom Sheets ---
    selectedTournamentToJoin?.let { tournament ->
        JoinTournamentSheet(
            tournament = tournament,
            defaultUid = defaultUid,
            defaultIgn = defaultIgn.ifBlank { defaultDisplayName },
            isSubmitting = isSubmitting,
            onDismiss = { selectedTournamentToJoin = null },
            onConfirm = { uid, ign, method, trxId ->
                viewModel.registerForTournament(
                    tournament = tournament,
                    playerUid = uid,
                    inGameName = ign,
                    paymentMethod = method,
                    transactionId = trxId,
                    onSuccess = { selectedTournamentToJoin = null }
                )
            }
        )
    }

    if (showHostSheet) {
        HostTournamentSheet(
            defaultHostName = savedProfile?.displayName?.ifBlank { defaultDisplayName }
                ?: defaultDisplayName.ifBlank { "Player" },
            isSubmitting = isSubmitting,
            onDismiss = { showHostSheet = false },
            onCreate = { title, matchType, prizePool, perKill, gameMode, mapName, scheduleText, maxSlots ->
                viewModel.createCommunityTournament(
                    hostName = savedProfile?.displayName?.ifBlank { defaultDisplayName }
                        ?: defaultDisplayName.ifBlank { "Player" },
                    title = title,
                    matchType = matchType,
                    prizePool = prizePool,
                    perKill = perKill,
                    gameMode = gameMode,
                    mapName = mapName,
                    scheduleText = scheduleText,
                    maxSlots = maxSlots,
                    onSuccess = { showHostSheet = false }
                )
            }
        )
    }

    selectedTopupPack?.let { pack ->
        TopupCheckoutSheet(
            pack = pack,
            defaultUid = defaultUid,
            defaultIgn = defaultIgn,
            defaultPhone = defaultPhone,
            isSubmitting = isSubmitting,
            onDismiss = { selectedTopupPack = null },
            onSubmit = { uid, ign, method, phone, trxId ->
                viewModel.placeTopupOrder(
                    pack = pack,
                    playerUid = uid,
                    playerName = ign,
                    paymentMethod = method,
                    senderPhone = phone,
                    transactionId = trxId,
                    onSuccess = { selectedTopupPack = null }
                )
            }
        )
    }

    selectedGiveaway?.let { campaign ->
        GiveawayEntrySheet(
            campaign = campaign,
            defaultUid = defaultUid,
            defaultIgn = defaultIgn.ifBlank { defaultDisplayName },
            isSubmitting = isSubmitting,
            onDismiss = { selectedGiveaway = null },
            onEnter = { uid, ign ->
                viewModel.enterWeeklyGiveaway(
                    campaign = campaign,
                    playerUid = uid,
                    inGameName = ign,
                    onSuccess = { selectedGiveaway = null }
                )
            }
        )
    }
}
