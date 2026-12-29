package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ArenaCatalog
import com.example.data.GameMode
import com.example.data.MatchType
import com.example.data.RegistrationStatus
import com.example.data.RoomStatus
import com.example.data.TournamentDisplayItem
import com.example.data.TournamentRegistration
import com.example.data.TournamentRoom
import com.example.data.UiState
import com.example.ui.components.ArenaBannerImage
import com.example.ui.components.EmptyArenaState
import com.example.ui.components.StatusPill
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.FlameBright
import com.example.ui.theme.FlameContainer
import com.example.ui.theme.FlamePrimary
import com.example.ui.theme.FreeEmerald
import com.example.ui.theme.FreeEmeraldContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TrophyGoldContainer

private enum class TournamentFilter(val labelBn: String) {
    ALL("সব ম্যাচ"),
    FREE("ফ্রি"),
    PAID_20("৳২০ ম্যাচ"),
    COMMUNITY("কমিউনিটি"),
    JOINED("আমার ম্যাচ")
}

@Composable
fun TournamentsScreen(
    currentUserId: String,
    communityRoomsState: UiState<List<TournamentRoom>>,
    registrationsState: UiState<List<TournamentRegistration>>,
    onJoinClick: (TournamentDisplayItem) -> Unit,
    onCancelJoinClick: (String) -> Unit,
    onHostClick: () -> Unit,
    onDeleteRoomClick: (String) -> Unit,
    onOpenTopup: () -> Unit,
    onOpenGiveaway: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf(TournamentFilter.ALL) }

    val registrations = (registrationsState as? UiState.Success)?.data.orEmpty()
    val registrationMap = remember(registrations) {
        registrations.associateBy { it.tournamentId }
    }

    val communityRooms = (communityRoomsState as? UiState.Success)?.data.orEmpty()
    val allTournaments = remember(communityRooms) {
        val converted = communityRooms.map { room ->
            TournamentDisplayItem(
                id = room.id,
                title = room.title,
                matchType = MatchType.fromWire(room.matchType),
                entryFee = room.entryFee.toInt(),
                prizePool = room.prizePool.toInt(),
                perKill = room.perKill.toInt(),
                gameMode = GameMode.fromWire(room.gameMode),
                mapName = room.mapName,
                scheduleText = room.scheduleText,
                maxSlots = room.maxSlots.toInt().coerceAtLeast(2),
                filledSlotsBase = 1,
                rulesNote = "কমিউনিটি হোস্ট: ${room.hostName}। ম্যাচ শুরুর আগে রুম নিয়ম মেনে খেলুন।",
                hostName = room.hostName,
                hostUserId = room.hostUserId,
                isCommunityRoom = true,
                roomStatus = RoomStatus.fromWire(room.status)
            )
        }
        converted + ArenaCatalog.officialTournaments
    }

    val filteredList = remember(allTournaments, selectedFilter, registrationMap) {
        when (selectedFilter) {
            TournamentFilter.ALL -> allTournaments
            TournamentFilter.FREE -> allTournaments.filter { it.matchType == MatchType.FREE }
            TournamentFilter.PAID_20 -> allTournaments.filter { it.matchType == MatchType.PAID_20 }
            TournamentFilter.COMMUNITY -> allTournaments.filter { it.isCommunityRoom }
            TournamentFilter.JOINED -> allTournaments.filter {
                val reg = registrationMap[it.id]
                reg != null && RegistrationStatus.fromWire(reg.status) != RegistrationStatus.CANCELLED
            }
        }
    }

    val activeJoinedCount = remember(registrations) {
        registrations.count { RegistrationStatus.fromWire(it.status) != RegistrationStatus.CANCELLED }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Hero Banner
            item {
                ArenaHeroCard(
                    activeJoinedCount = activeJoinedCount,
                    onOpenTopup = onOpenTopup,
                    onOpenGiveaway = onOpenGiveaway
                )
            }

            // 2. Quick Stat Row
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuickSummaryPill(
                        label = "ফ্রি ম্যাচ",
                        value = "${allTournaments.count { it.matchType == MatchType.FREE }}টি",
                        accent = FreeEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    QuickSummaryPill(
                        label = "৳২০ ম্যাচ",
                        value = "${allTournaments.count { it.matchType == MatchType.PAID_20 }}টি",
                        accent = FlamePrimary,
                        modifier = Modifier.weight(1f)
                    )
                    QuickSummaryPill(
                        label = "আমার এন্ট্রি",
                        value = "${activeJoinedCount}টি",
                        accent = DiamondCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TournamentFilter.entries.forEach { filter ->
                        val selected = selectedFilter == filter
                        FilterChip(
                            selected = selected,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter.labelBn, style = MaterialTheme.typography.labelLarge) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ObsidianSurface,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedContainerColor = FlamePrimary.copy(alpha = 0.22f),
                                selectedLabelColor = FlameBright
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = ObsidianOutline,
                                selectedBorderColor = FlamePrimary
                            ),
                            modifier = Modifier.testTag("filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            // Error / Loading notice for community rooms
            if (communityRoomsState is UiState.Loading && selectedFilter == TournamentFilter.COMMUNITY) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = FlamePrimary)
                    }
                }
            } else if (filteredList.isEmpty()) {
                item {
                    EmptyArenaState(
                        icon = Icons.Filled.SportsEsports,
                        title = when (selectedFilter) {
                            TournamentFilter.JOINED -> "এখনো কোনো ম্যাচে জয়েন করেননি"
                            TournamentFilter.COMMUNITY -> "কোনো কমিউনিটি রুম নেই"
                            else -> "কোনো টুর্নামেন্ট পাওয়া যায়নি"
                        },
                        subtitle = when (selectedFilter) {
                            TournamentFilter.JOINED -> "ফ্রি অথবা ৳২০ যেকোনো ম্যাচে জয়েন করে শুরু করুন!"
                            TournamentFilter.COMMUNITY -> "নিচের 'রুম তৈরি' বাটনে ট্যাপ করে প্রথম অনলাইন রুম প্রকাশ করুন।"
                            else -> "অন্য ফিল্টার নির্বাচন করে দেখুন।"
                        }
                    )
                }
            } else {
                items(filteredList, key = { it.id }) { tournament ->
                    val reg = registrationMap[tournament.id]
                    val activeReg = reg?.takeIf {
                        RegistrationStatus.fromWire(it.status) != RegistrationStatus.CANCELLED
                    }
                    TournamentCard(
                        tournament = tournament,
                        registration = activeReg,
                        isHost = tournament.isCommunityRoom && tournament.hostUserId == currentUserId,
                        onJoinClick = { onJoinClick(tournament) },
                        onCancelJoinClick = { onCancelJoinClick(tournament.id) },
                        onDeleteRoomClick = { onDeleteRoomClick(tournament.id) }
                    )
                }
            }
        }

        // FAB to host a custom online room
        ExtendedFloatingActionButton(
            onClick = onHostClick,
            containerColor = FlamePrimary,
            contentColor = Color.White,
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text(stringResource(R.string.host_tournament)) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp)
                .testTag("host_room_fab")
        )
    }
}

@Composable
private fun ArenaHeroCard(
    activeJoinedCount: Int,
    onOpenTopup: () -> Unit,
    onOpenGiveaway: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, ObsidianOutline),
        color = ObsidianSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            ArenaBannerImage(
                resId = R.drawable.img_arena_hero,
                contentDescription = "FireArena BD টুর্নামেন্ট স্টেডিয়াম",
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x550A0D14),
                                Color(0xCC0A0D14),
                                Color(0xF50A0D14)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        label = "LIVE ONLINE ARENA",
                        containerColor = FlamePrimary.copy(alpha = 0.9f),
                        contentColor = Color.White
                    )
                    if (activeJoinedCount > 0) {
                        StatusPill(
                            label = "$activeJoinedCount ম্যাচ সক্রিয়",
                            containerColor = FreeEmeraldContainer,
                            contentColor = FreeEmerald
                        )
                    }
                }
                Column {
                    Text(
                        text = "ফ্রি ও ৳২০ অনলাইন টুর্নামেন্ট",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Text(
                        text = "প্রতিদিন কাস্টম রুম • দ্রুত টপ-আপ • সাপ্তাহিক গিভওয়ে",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFD6E0F2)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenTopup,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DiamondCyan,
                                contentColor = Color(0xFF002026)
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("hero_topup_button")
                        ) {
                            Text("ডায়মন্ড টপ-আপ", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onOpenGiveaway,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, TrophyGold),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TrophyGold),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("hero_giveaway_button")
                        ) {
                            Text("সাপ্তাহিক গিভওয়ে", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickSummaryPill(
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
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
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

@Composable
private fun TournamentCard(
    tournament: TournamentDisplayItem,
    registration: TournamentRegistration?,
    isHost: Boolean,
    onJoinClick: () -> Unit,
    onCancelJoinClick: () -> Unit,
    onDeleteRoomClick: () -> Unit
) {
    val isPaid = tournament.matchType == MatchType.PAID_20
    val filled = (tournament.filledSlotsBase + if (registration != null) 1 else 0)
        .coerceAtMost(tournament.maxSlots)
    val progress = (filled.toFloat() / tournament.maxSlots.coerceAtLeast(1)).coerceIn(0f, 1f)
    val accent = if (isPaid) FlamePrimary else FreeEmerald

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("tournament_card_${tournament.id}"),
        color = ObsidianSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (registration != null) accent.copy(alpha = 0.65f) else ObsidianOutline
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    StatusPill(
                        label = if (isPaid) "এন্ট্রি ৳২০" else "ফ্রি এন্ট্রি",
                        containerColor = if (isPaid) FlameContainer else FreeEmeraldContainer,
                        contentColor = if (isPaid) FlameBright else FreeEmerald
                    )
                    if (tournament.isCommunityRoom) {
                        StatusPill(
                            label = "কমিউনিটি",
                            containerColor = TrophyGoldContainer,
                            contentColor = TrophyGold
                        )
                    }
                }
                if (isHost) {
                    IconButton(
                        onClick = onDeleteRoomClick,
                        modifier = Modifier.testTag("delete_room_${tournament.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "রুম মুছে ফেলুন",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    Text(
                        text = "${tournament.gameMode.labelBn} • ${tournament.mapName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = DiamondCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tournament.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (tournament.isCommunityRoom) {
                Text(
                    text = "হোস্ট: ${tournament.hostName} • সময়: ${tournament.scheduleText}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            // Mode & Map metadata chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Groups,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = tournament.gameMode.labelBn,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Terrain,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = tournament.mapName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = tournament.scheduleText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            // Prize breakdown row
            Surface(
                color = ObsidianCardElevated,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PrizeMetric("প্রাইজপুল", "৳${tournament.prizePool}", TrophyGold)
                    PrizeMetric("পার কিল", "৳${tournament.perKill}", DiamondCyan)
                    PrizeMetric("এন্ট্রি ফি", ArenaCatalog.formatBdt(tournament.entryFee), accent)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            // Slots Progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "স্লট পূরণ হয়েছে: $filled/${tournament.maxSlots}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${(tournament.maxSlots - filled).coerceAtLeast(0)}টি খালি",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = accent,
                trackColor = ObsidianSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
            )

            Spacer(modifier = Modifier.height(14.dp))
            if (registration != null) {
                val regStatus = RegistrationStatus.fromWire(registration.status)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = if (regStatus == RegistrationStatus.CONFIRMED) FreeEmerald else TrophyGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (regStatus == RegistrationStatus.CONFIRMED) {
                                "জয়েন নিশ্চিত (${registration.inGameName})"
                            } else {
                                "ভেরিফিকেশন পেন্ডিং"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (regStatus == RegistrationStatus.CONFIRMED) FreeEmerald else TrophyGold
                        )
                    }
                    OutlinedButton(
                        onClick = onCancelJoinClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("cancel_join_${tournament.id}")
                    ) {
                        Text("বাতিল", style = MaterialTheme.typography.labelLarge)
                    }
                }
            } else {
                Button(
                    onClick = onJoinClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPaid) FlamePrimary else FreeEmerald,
                        contentColor = if (isPaid) Color.White else Color(0xFF00210D)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("join_button_${tournament.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPaid) "৳২০ দিয়ে জয়েন করুন" else "ফ্রি জয়েন করুন",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun PrizeMetric(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = ChakraPetchFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = valueColor
        )
    }
}
