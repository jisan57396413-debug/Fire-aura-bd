package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ArenaCatalog
import com.example.data.GameMode
import com.example.data.GiveawayCampaign
import com.example.data.MatchType
import com.example.data.PaymentMethod
import com.example.data.TopupPackage
import com.example.data.TournamentDisplayItem
import com.example.ui.theme.BkashPink
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.FlamePrimary
import com.example.ui.theme.FreeEmerald
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.RocketPurple
import com.example.ui.theme.TrophyGold

@Composable
fun ArenaBannerImage(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

@Composable
fun StatusPill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun EmptyArenaState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ObsidianSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ObsidianOutline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(ObsidianSurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun paymentAccent(method: PaymentMethod): Color = when (method) {
    PaymentMethod.BKASH -> BkashPink
    PaymentMethod.NAGAD -> NagadOrange
    PaymentMethod.ROCKET -> RocketPurple
    PaymentMethod.FREE -> FreeEmerald
}

@Composable
fun PaymentMethodSelector(
    selected: PaymentMethod,
    onSelected: (PaymentMethod) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        PaymentMethod.paidMethods.forEach { method ->
            val isSelected = selected == method
            val accent = paymentAccent(method)
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelected(method) }
                    .testTag("payment_method_${method.wireValue.lowercase()}"),
                color = if (isSelected) accent.copy(alpha = 0.22f) else ObsidianSurfaceVariant,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) accent else ObsidianOutline
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = null,
                        tint = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = method.labelBn,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun arenaTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = FlamePrimary,
    unfocusedBorderColor = ObsidianOutline,
    focusedLabelColor = FlamePrimary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    cursorColor = FlamePrimary,
    focusedContainerColor = ObsidianSurfaceVariant.copy(alpha = 0.55f),
    unfocusedContainerColor = ObsidianSurfaceVariant.copy(alpha = 0.35f)
)

// --- 1. Tournament Join Bottom Sheet ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JoinTournamentSheet(
    tournament: TournamentDisplayItem,
    defaultUid: String,
    defaultIgn: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (playerUid: String, ign: String, method: PaymentMethod, trxId: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var playerUid by remember(tournament.id) { mutableStateOf(defaultUid) }
    var inGameName by remember(tournament.id) { mutableStateOf(defaultIgn) }
    var paymentMethod by remember(tournament.id) { mutableStateOf(PaymentMethod.BKASH) }
    var trxId by remember(tournament.id) { mutableStateOf("") }
    var localError by remember(tournament.id) { mutableStateOf<String?>(null) }

    val isPaid = tournament.matchType == MatchType.PAID_20

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isPaid) "৳২০ টুর্নামেন্টে জয়েন" else "ফ্রি টুর্নামেন্টে জয়েন",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_join_sheet")) {
                    Icon(Icons.Filled.Close, contentDescription = "বন্ধ করুন")
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${tournament.title} • ${tournament.gameMode.labelBn} • ${tournament.mapName}",
                style = MaterialTheme.typography.bodyMedium,
                color = DiamondCyan
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = tournament.rulesNote,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = playerUid,
                onValueChange = { playerUid = it.filter { ch -> ch.isDigit() }.take(20); localError = null },
                label = { Text("Free Fire UID") },
                placeholder = { Text("উদাহরণ: 1234567890") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = arenaTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("join_uid_input")
            )

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = inGameName,
                onValueChange = { inGameName = it.take(40); localError = null },
                label = { Text("ইন-গেম নাম (IGN)") },
                placeholder = { Text("উদাহরণ: SK_SABBIR_FF") },
                singleLine = true,
                colors = arenaTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("join_ign_input")
            )

            if (isPaid) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "পেমেন্ট মাধ্যম (এন্ট্রি ফি: ৳২০)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                PaymentMethodSelector(
                    selected = paymentMethod,
                    onSelected = { paymentMethod = it; localError = null }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = ObsidianSurfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = TrophyGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "অ্যাডমিন নম্বরে ৳২০ পাঠিয়ে TrxID দিন। এটি ম্যানুয়াল ভেরিফিকেশনের জন্য পেন্ডিং হিসেবে জমা হবে।\n${paymentMethod.numberHint}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = trxId,
                    onValueChange = { trxId = it.take(40); localError = null },
                    label = { Text("Transaction ID (TrxID)") },
                    placeholder = { Text("উদাহরণ: 9AB7X3K2P1") },
                    singleLine = true,
                    colors = arenaTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("join_trx_input")
                )
            }

            if (localError != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = localError ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    val cleanUid = playerUid.trim()
                    val cleanIgn = inGameName.trim()
                    val cleanTrx = trxId.trim()
                    when {
                        cleanUid.length < 5 -> localError = "কমপক্ষে ৫ সংখ্যার Free Fire UID দিন।"
                        cleanIgn.length < 2 -> localError = "ইন-গেম নাম কমপক্ষে ২ অক্ষরের দিন।"
                        isPaid && cleanTrx.length < 4 -> localError = "সঠিক পেমেন্ট Transaction ID দিন।"
                        else -> onConfirm(cleanUid, cleanIgn, if (isPaid) paymentMethod else PaymentMethod.FREE, cleanTrx)
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPaid) FlamePrimary else FreeEmerald,
                    contentColor = if (isPaid) Color.White else Color(0xFF00210D)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_join_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(
                        text = if (isPaid) "৳২০ ম্যাচ কনফার্ম করুন" else "ফ্রি এন্ট্রি নিশ্চিত করুন",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

// --- 2. Host Custom Online Tournament Sheet ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HostTournamentSheet(
    defaultHostName: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onCreate: (
        title: String,
        matchType: MatchType,
        prizePool: Int,
        perKill: Int,
        gameMode: GameMode,
        mapName: String,
        scheduleText: String,
        maxSlots: Int
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var matchType by remember { mutableStateOf(MatchType.FREE) }
    var gameMode by remember { mutableStateOf(GameMode.SQUAD) }
    var mapName by remember { mutableStateOf(ArenaCatalog.availableMaps.first()) }
    var prizePool by remember { mutableStateOf("500") }
    var perKill by remember { mutableStateOf("10") }
    var scheduleText by remember { mutableStateOf("আজ রাত ১০:০০টা") }
    var maxSlots by remember { mutableStateOf("48") }
    var localError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "নতুন অনলাইন রুম তৈরি",
                    style = MaterialTheme.typography.headlineSmall
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "বন্ধ করুন")
                }
            }
            Text(
                text = "হোস্ট: $defaultHostName • সবার জন্য অনলাইনে প্রকাশিত হবে",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(80); localError = null },
                label = { Text("টুর্নামেন্টের নাম") },
                placeholder = { Text("উদাহরণ: ফ্রেন্ডলি স্কোয়াড কাস্টম রুম") },
                singleLine = true,
                colors = arenaTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("host_title_input")
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text("ম্যাচের ধরন", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MatchType.entries.forEach { type ->
                    FilterChip(
                        selected = matchType == type,
                        onClick = { matchType = type },
                        label = { Text(type.labelBn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (type == MatchType.FREE) FreeEmerald.copy(alpha = 0.2f) else FlamePrimary.copy(alpha = 0.25f),
                            selectedLabelColor = if (type == MatchType.FREE) FreeEmerald else FlamePrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text("গেম মোড", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GameMode.entries.forEach { mode ->
                    FilterChip(
                        selected = gameMode == mode,
                        onClick = { gameMode = mode },
                        label = { Text(mode.labelBn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DiamondCyan.copy(alpha = 0.2f),
                            selectedLabelColor = DiamondCyan
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text("ম্যাপ", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ArenaCatalog.availableMaps.take(3).forEach { m ->
                    FilterChip(
                        selected = mapName == m,
                        onClick = { mapName = m },
                        label = { Text(m, maxLines = 1) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = prizePool,
                    onValueChange = { prizePool = it.filter(Char::isDigit).take(6) },
                    label = { Text("প্রাইজপুল (৳)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = arenaTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = perKill,
                    onValueChange = { perKill = it.filter(Char::isDigit).take(4) },
                    label = { Text("পার কিল (৳)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = arenaTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = scheduleText,
                    onValueChange = { scheduleText = it.take(60) },
                    label = { Text("ম্যাচের সময়") },
                    singleLine = true,
                    colors = arenaTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.4f)
                )
                OutlinedTextField(
                    value = maxSlots,
                    onValueChange = { maxSlots = it.filter(Char::isDigit).take(3) },
                    label = { Text("স্লট") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = arenaTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(0.8f)
                )
            }

            if (localError != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(localError ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    val cleanTime = scheduleText.trim()
                    val prize = prizePool.toIntOrNull() ?: 0
                    val kill = perKill.toIntOrNull() ?: 0
                    val slots = maxSlots.toIntOrNull() ?: 48
                    when {
                        cleanTitle.length < 3 -> localError = "রুমের নাম কমপক্ষে ৩ অক্ষরের দিন।"
                        cleanTime.length < 2 -> localError = "ম্যাচের সময় লিখুন।"
                        slots !in 2..100 -> localError = "স্লট ২ থেকে ১০০-এর মধ্যে রাখুন।"
                        else -> onCreate(cleanTitle, matchType, prize, kill, gameMode, mapName, cleanTime, slots)
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = FlamePrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_host_room_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text("রুম প্রকাশ করুন", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

// --- 3. Diamond Top-Up Checkout Sheet ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopupCheckoutSheet(
    pack: TopupPackage,
    defaultUid: String,
    defaultIgn: String,
    defaultPhone: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (uid: String, ign: String, method: PaymentMethod, phone: String, trxId: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var playerUid by remember(pack.id) { mutableStateOf(defaultUid) }
    var playerName by remember(pack.id) { mutableStateOf(defaultIgn) }
    var paymentMethod by remember(pack.id) { mutableStateOf(PaymentMethod.BKASH) }
    var senderPhone by remember(pack.id) { mutableStateOf(defaultPhone) }
    var trxId by remember(pack.id) { mutableStateOf("") }
    var localError by remember(pack.id) { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Diamond, contentDescription = null, tint = DiamondCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("টপ-আপ অর্ডার", style = MaterialTheme.typography.headlineSmall)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "বন্ধ করুন")
                }
            }

            Surface(
                color = DiamondCyan.copy(alpha = 0.12f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DiamondCyan.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(pack.nameBn, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(
                            text = "${pack.diamonds} ডায়মন্ড প্যাক",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DiamondCyan
                        )
                    }
                    Text(
                        text = "৳${pack.priceBdt}",
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = ChakraPetchFontFamily),
                        color = TrophyGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = playerUid,
                onValueChange = { playerUid = it.filter(Char::isDigit).take(20); localError = null },
                label = { Text("Free Fire UID (যে আইডিতে ডায়মন্ড যাবে)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = arenaTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("topup_uid_input")
            )

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = playerName,
                onValueChange = { playerName = it.take(40) },
                label = { Text("ইন-গেম নাম (ঐচ্ছিক)") },
                singleLine = true,
                colors = arenaTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))
            Text("পেমেন্ট পদ্ধতি বেছে নিন", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(8.dp))
            PaymentMethodSelector(selected = paymentMethod, onSelected = { paymentMethod = it })

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = ObsidianSurfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "নম্বর: ${paymentMethod.numberHint}\n৳${pack.priceBdt} পাঠিয়ে নিচে আপনার নম্বর ও TrxID দিন। ভেরিফিকেশনের পর ডায়মন্ড পাঠানো হবে।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = senderPhone,
                onValueChange = { senderPhone = it.take(20); localError = null },
                label = { Text("যে নম্বর থেকে টাকা পাঠিয়েছেন") },
                placeholder = { Text("01XXXXXXXXX") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = arenaTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("topup_phone_input")
            )

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = trxId,
                onValueChange = { trxId = it.take(40); localError = null },
                label = { Text("Transaction ID (TrxID)") },
                placeholder = { Text("উদাহরণ: 8CD4R2K9P0") },
                singleLine = true,
                colors = arenaTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("topup_trx_input")
            )

            if (localError != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(localError ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = {
                    val cleanUid = playerUid.trim()
                    val cleanPhone = senderPhone.trim()
                    val cleanTrx = trxId.trim()
                    when {
                        cleanUid.length < 5 -> localError = "সঠিক Free Fire UID দিন।"
                        cleanPhone.length < 8 -> localError = "সঠিক মোবাইল নম্বর দিন।"
                        cleanTrx.length < 4 -> localError = "সঠিক Transaction ID দিন।"
                        else -> onSubmit(cleanUid, playerName.trim(), paymentMethod, cleanPhone, cleanTrx)
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DiamondCyan,
                    contentColor = Color(0xFF002026)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_topup_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color(0xFF002026), strokeWidth = 2.dp)
                } else {
                    Text("টপ-আপ রিকোয়েস্ট জমা দিন", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

// --- 4. Weekly Giveaway Entry Sheet ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GiveawayEntrySheet(
    campaign: GiveawayCampaign,
    defaultUid: String,
    defaultIgn: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onEnter: (uid: String, ign: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var playerUid by remember(campaign.id) { mutableStateOf(defaultUid) }
    var inGameName by remember(campaign.id) { mutableStateOf(defaultIgn) }
    var localError by remember(campaign.id) { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Verified, contentDescription = null, tint = TrophyGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ফ্রি গিভওয়ে টিকিট নিন", style = MaterialTheme.typography.headlineSmall)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "বন্ধ করুন")
                }
            }

            Text(
                text = "${campaign.titleBn} • পুরস্কার: ${campaign.prizeLabelBn}",
                style = MaterialTheme.typography.bodyMedium,
                color = TrophyGold
            )
            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = playerUid,
                onValueChange = { playerUid = it.filter(Char::isDigit).take(20); localError = null },
                label = { Text("Free Fire UID") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = arenaTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("giveaway_uid_input")
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = inGameName,
                onValueChange = { inGameName = it.take(40); localError = null },
                label = { Text("ইন-গেম নাম (IGN)") },
                singleLine = true,
                colors = arenaTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("giveaway_ign_input")
            )

            if (localError != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(localError ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = {
                    val cleanUid = playerUid.trim()
                    val cleanIgn = inGameName.trim()
                    when {
                        cleanUid.length < 5 -> localError = "কমপক্ষে ৫ সংখ্যার UID দিন।"
                        cleanIgn.length < 2 -> localError = "কমপক্ষে ২ অক্ষরের ইন-গেম নাম দিন।"
                        else -> onEnter(cleanUid, cleanIgn)
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TrophyGold,
                    contentColor = Color(0xFF2B1D00)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_giveaway_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color(0xFF2B1D00), strokeWidth = 2.dp)
                } else {
                    Text("ফ্রি টিকিট নিশ্চিত করুন", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
