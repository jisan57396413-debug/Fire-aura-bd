package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ArenaCatalog
import com.example.data.GiveawayCampaign
import com.example.data.GiveawayEntry
import com.example.data.UiState
import com.example.ui.components.ArenaBannerImage
import com.example.ui.components.EmptyArenaState
import com.example.ui.components.StatusPill
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.FreeEmerald
import com.example.ui.theme.FreeEmeraldContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TrophyGoldContainer
import kotlinx.coroutines.delay

@Composable
fun GiveawayScreen(
    entriesState: UiState<List<GiveawayEntry>>,
    onEnterGiveaway: (GiveawayCampaign) -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }
    val countdown = remember(nowMillis) {
        ArenaCatalog.getNextWeeklyDrawCountdown(nowMillis)
    }

    val entries = (entriesState as? UiState.Success)?.data.orEmpty()
    val entryMap = remember(entries) { entries.associateBy { it.giveawayId } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Giveaway Hero Banner
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.5f)),
                color = ObsidianSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                ) {
                    ArenaBannerImage(
                        resId = R.drawable.img_giveaway_chest,
                        contentDescription = "সাপ্তাহিক গিভওয়ে পুরস্কার",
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
                            label = "সপ্তাহে নিশ্চিত ১ বার গিভওয়ে",
                            containerColor = TrophyGold,
                            contentColor = Color(0xFF2B1D00)
                        )
                        Column {
                            Text(
                                text = "সাপ্তাহিক ফ্রি ডায়মন্ড গিভওয়ে",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                text = "প্রতি শুক্রবার রাত ৯:০০টায় সরাসরি ড্র • সম্পূর্ণ ফ্রি টিকিট!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFFFEBA8)
                            )
                        }
                    }
                }
            }
        }

        // 2. Live Countdown Card
        item {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = TrophyGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "পরবর্তী সাপ্তাহিক ড্র শুরু হতে বাকি",
                            style = MaterialTheme.typography.labelLarge,
                            color = TrophyGold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CountdownBox(countdown.days.toString().padStart(2, '0'), "দিন", Modifier.weight(1f))
                        CountdownBox(countdown.hours.toString().padStart(2, '0'), "ঘণ্টা", Modifier.weight(1f))
                        CountdownBox(countdown.minutes.toString().padStart(2, '0'), "মিনিট", Modifier.weight(1f))
                        CountdownBox(countdown.seconds.toString().padStart(2, '0'), "সেকেন্ড", Modifier.weight(1f))
                    }
                }
            }
        }

        // 3. Giveaway Campaign Cards
        items(ArenaCatalog.weeklyGiveaways, key = { it.id }) { campaign ->
            val existingEntry = entryMap[campaign.id]
            GiveawayCampaignCard(
                campaign = campaign,
                entry = existingEntry,
                onEnterClick = { onEnterGiveaway(campaign) }
            )
        }

        // 4. My Tickets Section
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ConfirmationNumber,
                    contentDescription = null,
                    tint = TrophyGold,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "আমার গিভওয়ে টিকিট",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        if (entries.isEmpty()) {
            item {
                EmptyArenaState(
                    icon = Icons.Filled.CardGiftcard,
                    title = "এখনো কোনো গিভওয়ে টিকিট নেই",
                    subtitle = "উপরের 'ফ্রি টিকিট নিন' বাটনে ক্লিক করে সাপ্তাহিক ড্র-তে অংশ নিন!"
                )
            }
        } else {
            items(entries, key = { it.id }) { entry ->
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.giveawayTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = "UID: ${entry.playerUid} • ${entry.inGameName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "ড্র: ${entry.drawDateText}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TrophyGold
                            )
                        }
                        Surface(
                            color = TrophyGoldContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = entry.ticketCode,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = ChakraPetchFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TrophyGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CountdownBox(
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = ObsidianCardElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ObsidianOutline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = ChakraPetchFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GiveawayCampaignCard(
    campaign: GiveawayCampaign,
    entry: GiveawayEntry?,
    onEnterClick: () -> Unit
) {
    Surface(
        color = ObsidianSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (campaign.isFeatured) TrophyGold.copy(alpha = 0.6f) else ObsidianOutline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    label = campaign.entryLabelBn,
                    containerColor = FreeEmeraldContainer,
                    contentColor = FreeEmerald
                )
                Text(
                    text = "${campaign.winnersCount} জন বিজয়ী",
                    style = MaterialTheme.typography.labelMedium,
                    color = DiamondCyan
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = campaign.titleBn,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Text(
                text = campaign.subtitleBn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = TrophyGoldContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = campaign.prizeLabelBn,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TrophyGold
                    )
                    Text(
                        text = campaign.prizePoolDetailBn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFFFEBA8)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            campaign.rulesBn.forEach { rule ->
                Text(
                    text = "• $rule",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            if (entry != null) {
                Surface(
                    color = FreeEmeraldContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = FreeEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "অংশগ্রহণ নিশ্চিত! টিকিট: ${entry.ticketCode}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = FreeEmerald
                        )
                    }
                }
            } else {
                Button(
                    onClick = onEnterClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TrophyGold,
                        contentColor = Color(0xFF2B1D00)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("enter_giveaway_${campaign.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ফ্রি টিকিট নিন",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
