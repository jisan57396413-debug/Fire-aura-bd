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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ArenaCatalog
import com.example.data.MatchType
import com.example.ui.components.ArenaBannerImage
import com.example.ui.components.StatusPill
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.DiamondContainer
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
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TrophyGoldContainer
import kotlinx.coroutines.delay

@Composable
fun HomeHubScreen(
    displayName: String,
    isGuestMode: Boolean,
    totalMatchesCount: Int,
    freeMatchesCount: Int,
    paidMatchesCount: Int,
    activeJoinedCount: Int,
    topupOrderCount: Int,
    giveawayTicketCount: Int,
    onOpenTournaments: () -> Unit,
    onOpenTopup: () -> Unit,
    onOpenGiveaway: () -> Unit,
    onOpenProfile: () -> Unit,
    onSignInClick: () -> Unit = {}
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Welcome Hero Banner
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, ObsidianOutline),
                color = ObsidianSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 8.8f)
                ) {
                    ArenaBannerImage(
                        resId = R.drawable.img_arena_hero,
                        contentDescription = "FireArena BD ড্যাশবোর্ড ব্যানার",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x440A0D14),
                                        Color(0xBF0A0D14),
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
                                label = if (isGuestMode) "গেস্ট মোড" else "ভেরিফায়েড প্লেয়ার",
                                containerColor = if (isGuestMode) {
                                    TrophyGoldContainer
                                } else {
                                    FreeEmeraldContainer
                                },
                                contentColor = if (isGuestMode) TrophyGold else FreeEmerald
                            )
                            Text(
                                text = "FIREARENA BD",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = ChakraPetchFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = FlameBright
                            )
                        }

                        Column {
                            Text(
                                text = if (isGuestMode) {
                                    "স্বাগতম, প্লেয়ার!"
                                } else {
                                    "স্বাগতম, ${displayName.ifBlank { "Player" }}"
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                text = "নিচের যেকোনো অপশনে ট্যাপ করে টুর্নামেন্ট, টপ-আপ বা গিভওয়ে খুলুন।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFD6E0F2)
                            )
                        }
                    }
                }
            }
        }

        // 2. Guest Mode Banner (compact sign-in prompt)
        if (isGuestMode) {
            item {
                Surface(
                    color = TrophyGoldContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "গেস্ট হিসেবে দেখছেন",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TrophyGold
                            )
                            Text(
                                text = "ম্যাচে জয়েন বা টপ-আপ অর্ডার করতে সাইন ইন করুন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFFEBA8)
                            )
                        }
                        Button(
                            onClick = onSignInClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TrophyGold,
                                contentColor = Color(0xFF2B1D00)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("home_guest_signin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Login,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("সাইন ইন", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // 3. Quick Status Strip
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                HubStatCard(
                    label = if (isGuestMode) "মোট ম্যাচ" else "আমার ম্যাচ",
                    value = if (isGuestMode) "$totalMatchesCount" else "$activeJoinedCount",
                    accent = FlamePrimary,
                    modifier = Modifier.weight(1f)
                )
                HubStatCard(
                    label = if (isGuestMode) "টপ-আপ প্যাক" else "টপ-আপ অর্ডার",
                    value = if (isGuestMode) "${ArenaCatalog.topupPackages.size}" else "$topupOrderCount",
                    accent = DiamondCyan,
                    modifier = Modifier.weight(1f)
                )
                HubStatCard(
                    label = if (isGuestMode) "সাপ্তাহিক ড্র" else "গিভওয়ে টিকিট",
                    value = if (isGuestMode) "${countdown.days}দি" else "$giveawayTicketCount",
                    accent = TrophyGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. Section Title
        item {
            Text(
                text = "প্রধান অপশনসমূহ",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // 5. Primary Action Card: Tournaments (Free & ৳20)
        item {
            HubFeatureCard(
                title = "ফ্রি ও ৳২০ টুর্নামেন্ট",
                subtitle = "$freeMatchesCount টি ফ্রি ম্যাচ • $paidMatchesCount টি ৳২০ ম্যাচ এখন খোলা আছে",
                badgeText = "LIVE MATCH",
                ctaText = "টুর্নামেন্ট খুলুন",
                icon = Icons.Filled.EmojiEvents,
                accent = FlamePrimary,
                badgeContainer = FlameContainer,
                badgeContent = FlameBright,
                bannerRes = R.drawable.img_arena_hero,
                testTag = "home_open_tournaments",
                onClick = onOpenTournaments
            )
        }

        // 6. Primary Action Card: Diamond Top-Up
        item {
            HubFeatureCard(
                title = "ডায়মন্ড টপ-আপ",
                subtitle = "বিকাশ • নগদ • রকেট দিয়ে দ্রুত UID টপ-আপ ও মেম্বারশিপ",
                badgeText = "UID TOP-UP",
                ctaText = "টপ-আপ খুলুন",
                icon = Icons.Filled.Diamond,
                accent = DiamondCyan,
                badgeContainer = DiamondContainer,
                badgeContent = DiamondCyan,
                bannerRes = R.drawable.img_topup_gems,
                testTag = "home_open_topup",
                onClick = onOpenTopup
            )
        }

        // 7. Secondary Action Card: Weekly Giveaway
        item {
            val timerText = "${countdown.days}দি ${countdown.hours.toString().padStart(2, '0')}ঘ ${countdown.minutes.toString().padStart(2, '0')}মি"
            HubFeatureCard(
                title = "সাপ্তাহিক গিভওয়ে",
                subtitle = "প্রতি শুক্রবার রাত ৯:০০টায় ফ্রি ড্র • বাকি: $timerText",
                badgeText = "FREE TICKET",
                ctaText = "গিভওয়ে দেখুন",
                icon = Icons.Filled.CardGiftcard,
                accent = TrophyGold,
                badgeContainer = TrophyGoldContainer,
                badgeContent = TrophyGold,
                bannerRes = R.drawable.img_giveaway_chest,
                testTag = "home_open_giveaway",
                onClick = onOpenGiveaway
            )
        }

        // 8. Secondary Action Card: Profile & My Entries
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenProfile)
                    .testTag("home_open_profile"),
                color = ObsidianSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, FreeEmerald.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(FreeEmerald.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isGuestMode) Icons.Filled.Login else Icons.Filled.Person,
                            contentDescription = "প্রোফাইল ও আমার ম্যাচ",
                            tint = FreeEmerald,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isGuestMode) "প্রোফাইল ও Google সাইন-ইন" else "আমার প্রোফাইল ও ম্যাচ",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = if (isGuestMode) {
                                "অ্যাকাউন্ট যুক্ত করে সব ম্যাচ ও অর্ডার সংরক্ষণ করুন"
                            } else {
                                "FF UID, বিকাশ নম্বর ও জয়েন করা ম্যাচ দেখুন"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = FreeEmerald
                    )
                }
            }
        }

        // 9. Small Footer Note
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ম্যাচের ১৫ মিনিট আগে রুম আইডি প্রোফাইলে দেওয়া হবে",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun HubStatCard(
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
private fun HubFeatureCard(
    title: String,
    subtitle: String,
    badgeText: String,
    ctaText: String,
    icon: ImageVector,
    accent: Color,
    badgeContainer: Color,
    badgeContent: Color,
    bannerRes: Int,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = ObsidianSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle right-side visual artwork
            Box(
                modifier = Modifier
                    .matchParentSize()
            ) {
                ArenaBannerImage(
                    resId = bannerRes,
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ObsidianSurface.copy(alpha = 0.96f),
                                    ObsidianSurface.copy(alpha = 0.88f),
                                    ObsidianSurface.copy(alpha = 0.58f)
                                )
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    StatusPill(
                        label = badgeText,
                        containerColor = badgeContainer,
                        contentColor = badgeContent
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD6E0F2)
                )

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = accent.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = ctaText,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = accent
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
