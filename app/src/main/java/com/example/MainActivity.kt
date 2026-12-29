package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.TextButton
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
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOut
import com.example.data.ArenaCatalog
import com.example.data.ArenaRepository
import com.example.data.GiveawayCampaign
import com.example.data.MatchType
import com.example.data.RegistrationStatus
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
import com.example.ui.screens.HomeHubScreen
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
    HOME("home", R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, FlameBright),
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
    var isGuestMode by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            val updatedUser = auth.currentUser
            currentUser = updatedUser
            if (updatedUser != null) {
                isGuestMode = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    when {
        user != null -> {
            val uid = user.uid
            key(uid) {
                FireArenaMainShell(
                    currentUserId = uid,
                    userEmail = user.email.orEmpty(),
                    defaultDisplayName = user.displayName.orEmpty()
                )
            }
        }
        isGuestMode -> {
            FireArenaGuestShell(
                onAuthSuccess = {
                    isGuestMode = false
                    currentUser = Firebase.auth.currentUser
                },
                onExitGuestMode = { isGuestMode = false }
            )
        }
        else -> {
            AuthScreen(
                onAuthSuccess = {
                    isGuestMode = false
                    currentUser = Firebase.auth.currentUser
                },
                onContinueAsGuest = { isGuestMode = true }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArenaAdaptiveScaffold(
    activeTab: ArenaTab,
    onSelectTab: (ArenaTab) -> Unit,
    snackbarHostState: SnackbarHostState,
    content: @Composable () -> Unit
) {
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
                            text = if (activeTab == ArenaTab.HOME) {
                                "FIREARENA BD"
                            } else {
                                stringResource(activeTab.labelRes)
                            },
                            style = if (activeTab == ArenaTab.HOME) {
                                MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = ChakraPetchFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                MaterialTheme.typography.titleLarge
                            },
                            color = if (activeTab == ArenaTab.HOME) FlameBright else Color.White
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
                    NavigationBar(containerColor = ObsidianSurface) {
                        ArenaTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onSelectTab(tab) },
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
                                onClick = { onSelectTab(tab) },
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
                    content()
                }
            }
        }
    }
}

@Composable
private fun FireArenaGuestShell(
    onAuthSuccess: () -> Unit,
    onExitGuestMode: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(ArenaTab.HOME) }
    var signInPromptReason by remember { mutableStateOf<String?>(null) }
    var isAuthLoading by remember { mutableStateOf(false) }
    var authErrorMessage by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = activeTab != ArenaTab.HOME) {
        activeTab = ArenaTab.HOME
    }

    fun triggerGoogleSignIn() {
        authErrorMessage = null
        isAuthLoading = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isAuthLoading = false
                signInPromptReason = null
                onAuthSuccess()
            },
            onAuthError = { msg ->
                isAuthLoading = false
                authErrorMessage = msg
            },
            scope = scope,
            onAuthCancelled = {
                isAuthLoading = false
                authErrorMessage = "Google সাইন-ইন সম্পন্ন হয়নি। এই APK-তে Firebase কনফিগারেশন না থাকলে আপনি গেস্ট মোডে সব ফিচার ব্রাউজ করতে পারবেন।"
            }
        )
    }

    val freeCount = remember {
        ArenaCatalog.officialTournaments.count { it.matchType == MatchType.FREE }
    }
    val paidCount = remember {
        ArenaCatalog.officialTournaments.count { it.matchType == MatchType.PAID_20 }
    }

    ArenaAdaptiveScaffold(
        activeTab = activeTab,
        onSelectTab = { activeTab = it },
        snackbarHostState = snackbarHostState
    ) {
        when (activeTab) {
            ArenaTab.HOME -> HomeHubScreen(
                displayName = "",
                isGuestMode = true,
                totalMatchesCount = ArenaCatalog.officialTournaments.size,
                freeMatchesCount = freeCount,
                paidMatchesCount = paidCount,
                activeJoinedCount = 0,
                topupOrderCount = 0,
                giveawayTicketCount = 0,
                onOpenTournaments = { activeTab = ArenaTab.TOURNAMENTS },
                onOpenTopup = { activeTab = ArenaTab.TOPUP },
                onOpenGiveaway = { activeTab = ArenaTab.GIVEAWAY },
                onOpenProfile = { activeTab = ArenaTab.PROFILE },
                onSignInClick = {
                    authErrorMessage = null
                    signInPromptReason = "আপনার ম্যাচ এন্ট্রি, টপ-আপ অর্ডার ও গিভওয়ে টিকিট সংরক্ষণ করতে Google দিয়ে সাইন ইন করুন।"
                }
            )
            ArenaTab.TOURNAMENTS -> TournamentsScreen(
                currentUserId = "",
                communityRoomsState = UiState.Success(emptyList()),
                registrationsState = UiState.Success(emptyList()),
                onJoinClick = {
                    authErrorMessage = null
                    signInPromptReason = "টুর্নামেন্টে জয়েন করতে আপনার Google অ্যাকাউন্ট দিয়ে সাইন ইন করুন।"
                },
                onCancelJoinClick = {},
                onHostClick = {
                    authErrorMessage = null
                    signInPromptReason = "নতুন অনলাইন রুম তৈরি করতে Google দিয়ে সাইন ইন করুন।"
                },
                onDeleteRoomClick = {},
                onOpenTopup = { activeTab = ArenaTab.TOPUP },
                onOpenGiveaway = { activeTab = ArenaTab.GIVEAWAY }
            )
            ArenaTab.TOPUP -> TopupScreen(
                ordersState = UiState.Success(emptyList()),
                onSelectPackage = { pack ->
                    authErrorMessage = null
                    signInPromptReason = "${pack.nameBn} (৳${pack.priceBdt}) টপ-আপ অর্ডার পাঠাতে Google দিয়ে সাইন ইন করুন।"
                },
                onCancelPendingOrder = {}
            )
            ArenaTab.GIVEAWAY -> GiveawayScreen(
                entriesState = UiState.Success(emptyList()),
                onEnterGiveaway = {
                    authErrorMessage = null
                    signInPromptReason = "সাপ্তাহিক গিভওয়ে ফ্রি টিকিট নিতে Google দিয়ে সাইন ইন করুন।"
                }
            )
            ArenaTab.PROFILE -> ProfileScreen(
                userEmail = "",
                defaultDisplayName = "",
                profileState = UiState.Success(null),
                registrationsState = UiState.Success(emptyList()),
                ordersState = UiState.Success(emptyList()),
                entriesState = UiState.Success(emptyList()),
                isSubmitting = false,
                onSaveProfile = { _, _, _, _ -> },
                onCancelRegistration = {},
                onSignOutClick = onExitGuestMode,
                isGuestMode = true,
                isAuthLoading = isAuthLoading,
                authErrorMessage = authErrorMessage,
                onGoogleSignInClick = { triggerGoogleSignIn() }
            )
        }
    }

    signInPromptReason?.let { reason ->
        AlertDialog(
            onDismissRequest = { if (!isAuthLoading) signInPromptReason = null },
            containerColor = ObsidianSurface,
            titleContentColor = Color.White,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            title = { Text("Google সাইন-ইন প্রয়োজন") },
            text = {
                Column {
                    Text(reason, style = MaterialTheme.typography.bodyMedium)
                    if (!authErrorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = authErrorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { triggerGoogleSignIn() },
                    enabled = !isAuthLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FlamePrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("dialog_google_sign_in_button")
                ) {
                    if (isAuthLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Filled.Login, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("সাইন ইন করুন")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { signInPromptReason = null },
                    enabled = !isAuthLoading
                ) {
                    Text("পরে করব", color = DiamondCyan)
                }
            }
        )
    }
}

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
    val effectiveName = savedProfile?.displayName?.ifBlank { defaultDisplayName }
        ?: defaultDisplayName.ifBlank { "Player" }

    val communityRooms = (communityRoomsState as? UiState.Success)?.data.orEmpty()
    val registrations = (registrationsState as? UiState.Success)?.data.orEmpty()
    val orders = (topupOrdersState as? UiState.Success)?.data.orEmpty()
    val entries = (giveawayEntriesState as? UiState.Success)?.data.orEmpty()

    val activeJoinedCount = remember(registrations) {
        registrations.count { RegistrationStatus.fromWire(it.status) != RegistrationStatus.CANCELLED }
    }
    val freeCount = remember(communityRooms) {
        ArenaCatalog.officialTournaments.count { it.matchType == MatchType.FREE } +
            communityRooms.count { MatchType.fromWire(it.matchType) == MatchType.FREE }
    }
    val paidCount = remember(communityRooms) {
        ArenaCatalog.officialTournaments.count { it.matchType == MatchType.PAID_20 } +
            communityRooms.count { MatchType.fromWire(it.matchType) == MatchType.PAID_20 }
    }

    var activeTab by remember { mutableStateOf(ArenaTab.HOME) }
    var selectedTournamentToJoin by remember { mutableStateOf<TournamentDisplayItem?>(null) }
    var showHostSheet by remember { mutableStateOf(false) }
    var selectedTopupPack by remember { mutableStateOf<TopupPackage?>(null) }
    var selectedGiveaway by remember { mutableStateOf<GiveawayCampaign?>(null) }

    BackHandler(enabled = activeTab != ArenaTab.HOME) {
        activeTab = ArenaTab.HOME
    }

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

    ArenaAdaptiveScaffold(
        activeTab = activeTab,
        onSelectTab = { activeTab = it },
        snackbarHostState = snackbarHostState
    ) {
        when (activeTab) {
            ArenaTab.HOME -> HomeHubScreen(
                displayName = effectiveName,
                isGuestMode = false,
                totalMatchesCount = freeCount + paidCount,
                freeMatchesCount = freeCount,
                paidMatchesCount = paidCount,
                activeJoinedCount = activeJoinedCount,
                topupOrderCount = orders.size,
                giveawayTicketCount = entries.size,
                onOpenTournaments = { activeTab = ArenaTab.TOURNAMENTS },
                onOpenTopup = { activeTab = ArenaTab.TOPUP },
                onOpenGiveaway = { activeTab = ArenaTab.GIVEAWAY },
                onOpenProfile = { activeTab = ArenaTab.PROFILE }
            )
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
            defaultHostName = effectiveName,
            isSubmitting = isSubmitting,
            onDismiss = { showHostSheet = false },
            onCreate = { title, matchType, prizePool, perKill, gameMode, mapName, scheduleText, maxSlots ->
                viewModel.createCommunityTournament(
                    hostName = effectiveName,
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
