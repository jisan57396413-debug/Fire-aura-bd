package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ArenaCatalog
import com.example.data.OrderStatus
import com.example.data.PaymentMethod
import com.example.data.TopupOrder
import com.example.data.TopupPackage
import com.example.data.UiState
import com.example.ui.components.ArenaBannerImage
import com.example.ui.components.EmptyArenaState
import com.example.ui.components.StatusPill
import com.example.ui.components.paymentAccent
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.DiamondContainer
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.FreeEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TrophyGoldContainer

@Composable
fun TopupScreen(
    ordersState: UiState<List<TopupOrder>>,
    onSelectPackage: (TopupPackage) -> Unit,
    onCancelPendingOrder: (String) -> Unit
) {
    val packages = ArenaCatalog.topupPackages
    val packageRows = packages.chunked(2)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top-Up Hero Banner
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, DiamondCyan.copy(alpha = 0.4f)),
                color = ObsidianSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 8.5f)
                ) {
                    ArenaBannerImage(
                        resId = R.drawable.img_topup_gems,
                        contentDescription = "ডায়মন্ড টপ-আপ",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x330A0D14),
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
                        StatusPill(
                            label = "UID TOP-UP",
                            containerColor = DiamondCyan,
                            contentColor = Color(0xFF002026)
                        )
                        Column {
                            Text(
                                text = "দ্রুত ডায়মন্ড টপ-আপ",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                text = "বিকাশ • নগদ • রকেট পেমেন্ট যাচাই শেষে ডায়মন্ড ডেলিভারি",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFCCEEF5)
                            )
                        }
                    }
                }
            }
        }

        // 2. Trust / Instruction strip
        item {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = FreeEmerald,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "যেকোনো প্যাক নির্বাচন করে আপনার Free Fire UID ও পেমেন্ট TrxID দিন। কোনো পাসওয়ার্ড প্রয়োজন নেই!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 3. Section Header: Packages
        item {
            Text(
                text = "ডায়মন্ড ও মেম্বারশিপ প্যাক",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // 4. 2-Column Package Grid
        items(packageRows) { rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                rowItems.forEach { pack ->
                    TopupPackageCard(
                        pack = pack,
                        onClick = { onSelectPackage(pack) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // 5. Recent Top-up Orders Header
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ReceiptLong,
                    contentDescription = null,
                    tint = DiamondCyan,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "আমার টপ-আপ অর্ডার",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        when (ordersState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = DiamondCyan)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    EmptyArenaState(
                        icon = Icons.Filled.ReceiptLong,
                        title = "অর্ডার লোড হয়নি",
                        subtitle = ordersState.message
                    )
                }
            }
            is UiState.Success -> {
                if (ordersState.data.isEmpty()) {
                    item {
                        EmptyArenaState(
                            icon = Icons.Filled.Diamond,
                            title = "কোনো টপ-আপ অর্ডার নেই",
                            subtitle = "উপরের যেকোনো প্যাক বেছে নিয়ে আপনার প্রথম টপ-আপ রিকোয়েস্ট পাঠান।"
                        )
                    }
                } else {
                    items(ordersState.data, key = { it.id }) { order ->
                        TopupOrderCard(
                            order = order,
                            onCancelPending = { onCancelPendingOrder(order.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopupPackageCard(
    pack: TopupPackage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (pack.isMembership) TrophyGold else DiamondCyan
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("topup_pack_${pack.id}"),
        color = ObsidianSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (pack.tagBn != null) accent.copy(alpha = 0.55f) else ObsidianOutline
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (pack.isMembership) Icons.Filled.CardMembership else Icons.Filled.Diamond,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (pack.tagBn != null) {
                    StatusPill(
                        label = pack.tagBn,
                        containerColor = if (pack.isMembership) TrophyGoldContainer else DiamondContainer,
                        contentColor = accent
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = pack.nameBn,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = pack.bonusLabel ?: "${pack.diamonds} ডায়মন্ড",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = ObsidianCardElevated,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "৳${pack.priceBdt}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun TopupOrderCard(
    order: TopupOrder,
    onCancelPending: () -> Unit
) {
    val status = OrderStatus.fromWire(order.status)
    val method = PaymentMethod.fromWire(order.paymentMethod)
    val statusColor = when (status) {
        OrderStatus.COMPLETED -> FreeEmerald
        OrderStatus.PROCESSING -> DiamondCyan
        OrderStatus.PENDING -> TrophyGold
        OrderStatus.REJECTED -> MaterialTheme.colorScheme.error
    }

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
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = order.packageName,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    StatusPill(
                        label = status.labelBn,
                        containerColor = statusColor.copy(alpha = 0.16f),
                        contentColor = statusColor
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "UID: ${order.playerUid} • ৳${order.priceBdt}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DiamondCyan
                )
                Text(
                    text = "${method.labelBn} • TrxID: ${order.transactionId}",
                    style = MaterialTheme.typography.labelMedium,
                    color = paymentAccent(method)
                )
            }
            if (status == OrderStatus.PENDING) {
                IconButton(
                    onClick = onCancelPending,
                    modifier = Modifier.testTag("cancel_order_${order.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "পেন্ডিং অর্ডার বাতিল",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
