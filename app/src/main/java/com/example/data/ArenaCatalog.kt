package com.example.data

import java.util.Calendar
import java.util.TimeZone

object ArenaCatalog {

    val officialTournaments: List<TournamentDisplayItem> = listOf(
        TournamentDisplayItem(
            id = "ff_free_bermuda_solo_01",
            title = "বারমুডা ফ্রি চ্যাম্পিয়নশিপ #১",
            matchType = MatchType.FREE,
            entryFee = 0,
            prizePool = 500,
            perKill = 10,
            gameMode = GameMode.SOLO,
            mapName = "Bermuda",
            scheduleText = "আজ রাত ৮:৩০টা",
            maxSlots = 48,
            filledSlotsBase = 34,
            rulesNote = "কোনো হ্যাক বা টিমিং নিষিদ্ধ। রুম আইডি ম্যাচের ১৫ মিনিট আগে প্রোফাইলে দেওয়া হবে।"
        ),
        TournamentDisplayItem(
            id = "ff_paid20_bermuda_squad_01",
            title = "৳২০ সুপার স্কোয়াড রুম",
            matchType = MatchType.PAID_20,
            entryFee = 20,
            prizePool = 1000,
            perKill = 15,
            gameMode = GameMode.SQUAD,
            mapName = "Bermuda",
            scheduleText = "আজ রাত ৯:১৫টা",
            maxSlots = 48,
            filledSlotsBase = 41,
            rulesNote = "এন্ট্রি ফি ৳২০। উইনার স্কোয়াড ও সর্বোচ্চ কিল বোনাস বিকাশ/নগদে প্রদান করা হবে।"
        ),
        TournamentDisplayItem(
            id = "ff_paid20_purgatory_solo_02",
            title = "৳২০ পারগেটরি সোলো ফায়ার",
            matchType = MatchType.PAID_20,
            entryFee = 20,
            prizePool = 800,
            perKill = 15,
            gameMode = GameMode.SOLO,
            mapName = "Purgatory",
            scheduleText = "আজ রাত ১০:০০টা",
            maxSlots = 48,
            filledSlotsBase = 29,
            rulesNote = "শুধুমাত্র মোবাইল প্লেয়ার। ইমুলেটর ও আনঅথোরাইজড ফাইল ব্যবহার করলে বাতিল।"
        ),
        TournamentDisplayItem(
            id = "ff_free_kalahari_duo_02",
            title = "কালাহারি ফ্রি ডুও ব্যাটল",
            matchType = MatchType.FREE,
            entryFee = 0,
            prizePool = 300,
            perKill = 5,
            gameMode = GameMode.DUO,
            mapName = "Kalahari",
            scheduleText = "আগামীকাল বিকাল ৫:০০টা",
            maxSlots = 48,
            filledSlotsBase = 22,
            rulesNote = "সম্পূর্ণ ফ্রি এন্ট্রি! নতুন প্লেয়ারদের প্র্যাকটিস ও পুরস্কার জয়ের সেরা সুযোগ।"
        ),
        TournamentDisplayItem(
            id = "ff_paid20_alpine_duo_03",
            title = "৳২০ আলপাইন ডুও শোডাউন",
            matchType = MatchType.PAID_20,
            entryFee = 20,
            prizePool = 900,
            perKill = 12,
            gameMode = GameMode.DUO,
            mapName = "Alpine",
            scheduleText = "আগামীকাল রাত ৮:০০টা",
            maxSlots = 48,
            filledSlotsBase = 18,
            rulesNote = "ম্যাচ শুরুর ১০ মিনিট আগে লবিতে জয়েন করতে হবে। দেরি করলে রিফান্ড প্রযোজ্য নয়।"
        ),
        TournamentDisplayItem(
            id = "ff_free_squad_night_03",
            title = "নাইট ফ্রি স্কোয়াড স্ক্রিম",
            matchType = MatchType.FREE,
            entryFee = 0,
            prizePool = 400,
            perKill = 8,
            gameMode = GameMode.SQUAD,
            mapName = "Bermuda",
            scheduleText = "শুক্রবার বিকাল ৪:০০টা",
            maxSlots = 48,
            filledSlotsBase = 15,
            rulesNote = "প্রতিটি ফ্রি স্ক্রিম শেষে বুইয়া ও টপ ফ্র্যাগার তালিকা প্রকাশ করা হবে।"
        )
    )

    val topupPackages: List<TopupPackage> = listOf(
        TopupPackage(
            id = "pack_25",
            nameBn = "২৫ ডায়মন্ড",
            diamonds = 25,
            priceBdt = 25
        ),
        TopupPackage(
            id = "pack_50",
            nameBn = "৫০ ডায়মন্ড",
            diamonds = 50,
            priceBdt = 45
        ),
        TopupPackage(
            id = "pack_115",
            nameBn = "১১৫ ডায়মন্ড",
            diamonds = 115,
            bonusLabel = "জনপ্রিয়",
            priceBdt = 85,
            tagBn = "বেস্ট ভ্যালু"
        ),
        TopupPackage(
            id = "pack_240",
            nameBn = "২৪০ ডায়মন্ড",
            diamonds = 240,
            priceBdt = 170
        ),
        TopupPackage(
            id = "pack_610",
            nameBn = "৬১০ ডায়মন্ড",
            diamonds = 610,
            bonusLabel = "হট ডিল",
            priceBdt = 420,
            tagBn = "জনপ্রিয়"
        ),
        TopupPackage(
            id = "pack_1240",
            nameBn = "১২৪০ ডায়মন্ড",
            diamonds = 1240,
            priceBdt = 830
        ),
        TopupPackage(
            id = "pack_weekly",
            nameBn = "উইকলি মেম্বারশিপ",
            diamonds = 450,
            bonusLabel = "মোট ৪৫০💎",
            priceBdt = 165,
            tagBn = "মেম্বারশিপ",
            isMembership = true
        ),
        TopupPackage(
            id = "pack_monthly",
            nameBn = "মান্থলি মেম্বারশিপ",
            diamonds = 2600,
            bonusLabel = "মোট ২৬০০💎",
            priceBdt = 790,
            tagBn = "মেগা প্যাক",
            isMembership = true
        )
    )

    val weeklyGiveaways: List<GiveawayCampaign> = listOf(
        GiveawayCampaign(
            id = "giveaway_weekly_current",
            titleBn = "সাপ্তাহিক মেগা ডায়মন্ড গিভওয়ে",
            subtitleBn = "প্রতি সপ্তাহে নিশ্চিত ১ বার ফ্রি গিভওয়ে ড্র!",
            prizeLabelBn = "১,১৫০ ডায়মন্ড + ৩x উইকলি",
            prizePoolDetailBn = "১ম বিজয়ী: ৫০০💎 • ২য়: ৩৫০💎 • ৩য়: ৩০০💎 • ৩ জন: উইকলি মেম্বারশিপ",
            drawDateTextBn = "প্রতি শুক্রবার রাত ৯:০০টা",
            winnersCount = 6,
            entryLabelBn = "সম্পূর্ণ ফ্রি এন্ট্রি",
            rulesBn = listOf(
                "প্রতি অ্যাকাউন্ট থেকে সপ্তাহে ১টি ফ্রি টিকিট নেওয়া যাবে।",
                "সঠিক Free Fire UID এবং ইন-গেম নাম অবশ্যই দিতে হবে।",
                "প্রতি শুক্রবার রাত ৯:০০টায় র‍্যান্ডম ড্র অনুষ্ঠিত হবে।",
                "বিজয়ীদের আইডিতে ২৪ ঘণ্টার মধ্যে ডায়মন্ড পাঠানো হবে।"
            ),
            isFeatured = true
        ),
        GiveawayCampaign(
            id = "giveaway_weekly_next",
            titleBn = "পরবর্তী সপ্তাহের বুইয়া রিওয়ার্ড ড্র",
            subtitleBn = "টপ-আপ ও ফ্রি ম্যাচ প্লেয়ারদের জন্য অতিরিক্ত বোনাস",
            prizeLabelBn = "৬১০ ডায়মন্ড পুল",
            prizePoolDetailBn = "৫ জন ভাগ্যবান বিজয়ী পাবেন ১১৫💎 করে বোনাস ডায়মন্ড",
            drawDateTextBn = "পরবর্তী শুক্রবার রাত ৯:০০টা",
            winnersCount = 5,
            entryLabelBn = "আর্লি এন্ট্রি খোলা",
            rulesBn = listOf(
                "আগাম রেজিস্ট্রেশন করে আপনার লাকি টিকিট নিশ্চিত করুন।",
                "একাধিক ফেক অ্যাকাউন্ট ব্যবহার করলে এন্ট্রি বাতিল হবে।"
            ),
            isFeatured = false
        )
    )

    val availableMaps: List<String> = listOf("Bermuda", "Purgatory", "Kalahari", "Alpine", "NeXTerra")

    data class CountdownParts(
        val days: Long,
        val hours: Long,
        val minutes: Long,
        val seconds: Long
    )

    /**
     * Computes live remaining time until the next Friday 9:00 PM Asia/Dhaka (UTC+6).
     */
    fun getNextWeeklyDrawCountdown(nowMillis: Long = System.currentTimeMillis()): CountdownParts {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val target = Calendar.getInstance(tz).apply {
            timeInMillis = nowMillis
            set(Calendar.DAY_OF_WEEK, Calendar.FRIDAY)
            set(Calendar.HOUR_OF_DAY, 21)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis) {
                add(Calendar.WEEK_OF_YEAR, 1)
            }
        }
        val diffSeconds = ((target.timeInMillis - nowMillis) / 1000L).coerceAtLeast(0L)
        val days = diffSeconds / 86_400L
        val hours = (diffSeconds % 86_400L) / 3_600L
        val minutes = (diffSeconds % 3_600L) / 60L
        val seconds = diffSeconds % 60L
        return CountdownParts(days, hours, minutes, seconds)
    }

    fun formatBdt(amount: Int): String = if (amount <= 0) "ফ্রি" else "৳$amount"
}
