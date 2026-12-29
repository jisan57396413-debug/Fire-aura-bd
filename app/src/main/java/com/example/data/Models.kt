package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class MatchType(val wireValue: String, val labelBn: String) {
    FREE("FREE", "ফ্রি ম্যাচ"),
    PAID_20("PAID_20", "৳২০ ম্যাচ");

    companion object {
        fun fromWire(raw: String?): MatchType =
            entries.firstOrNull { it.wireValue == raw } ?: FREE
    }
}

enum class GameMode(val wireValue: String, val labelBn: String) {
    SOLO("SOLO", "সোলো"),
    DUO("DUO", "ডুও"),
    SQUAD("SQUAD", "স্কোয়াড");

    companion object {
        fun fromWire(raw: String?): GameMode =
            entries.firstOrNull { it.wireValue == raw } ?: SQUAD
    }
}

enum class PaymentMethod(val wireValue: String, val labelBn: String, val numberHint: String) {
    FREE("FREE", "ফ্রি এন্ট্রি", ""),
    BKASH("BKASH", "বিকাশ", "017XX-XXXXXX (বিকাশ Send Money)"),
    NAGAD("NAGAD", "নগদ", "018XX-XXXXXX (নগদ Send Money)"),
    ROCKET("ROCKET", "রকেট", "019XX-XXXXXX-X (রকেট Send Money)");

    companion object {
        val paidMethods: List<PaymentMethod> = listOf(BKASH, NAGAD, ROCKET)

        fun fromWire(raw: String?): PaymentMethod =
            entries.firstOrNull { it.wireValue == raw } ?: BKASH
    }
}

enum class RegistrationStatus(val wireValue: String, val labelBn: String) {
    CONFIRMED("CONFIRMED", "নিশ্চিত"),
    PENDING_PAYMENT("PENDING_PAYMENT", "যাচাইকরণ অপেক্ষমান"),
    CANCELLED("CANCELLED", "বাতিল");

    companion object {
        fun fromWire(raw: String?): RegistrationStatus =
            entries.firstOrNull { it.wireValue == raw } ?: PENDING_PAYMENT
    }
}

enum class OrderStatus(val wireValue: String, val labelBn: String) {
    PENDING("PENDING", "যাচাইকরণ অপেক্ষমান"),
    PROCESSING("PROCESSING", "প্রক্রিয়াধীন"),
    COMPLETED("COMPLETED", "সম্পন্ন"),
    REJECTED("REJECTED", "বাতিল");

    companion object {
        fun fromWire(raw: String?): OrderStatus =
            entries.firstOrNull { it.wireValue == raw } ?: PENDING
    }
}

enum class RoomStatus(val wireValue: String, val labelBn: String) {
    OPEN("OPEN", "খোলা"),
    CLOSED("CLOSED", "বন্ধ"),
    COMPLETED("COMPLETED", "সমাপ্ত");

    companion object {
        fun fromWire(raw: String?): RoomStatus =
            entries.firstOrNull { it.wireValue == raw } ?: OPEN
    }
}

// --- Firestore Persisted Models ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val inGameName: String = "",
    val playerUid: String = "",
    val phone: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TournamentRoom(
    @DocumentId val id: String = "",
    val hostUserId: String = "",
    val hostName: String = "",
    val title: String = "",
    val matchType: String = MatchType.FREE.wireValue,
    val entryFee: Long = 0L,
    val prizePool: Long = 0L,
    val perKill: Long = 0L,
    val gameMode: String = GameMode.SQUAD.wireValue,
    val mapName: String = "Bermuda",
    val scheduleText: String = "",
    val maxSlots: Long = 48L,
    val visibility: String = "PUBLIC",
    val status: String = RoomStatus.OPEN.wireValue,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TournamentRegistration(
    @DocumentId val id: String = "",
    val userId: String = "",
    val tournamentId: String = "",
    val tournamentTitle: String = "",
    val matchType: String = MatchType.FREE.wireValue,
    val entryFee: Long = 0L,
    val gameMode: String = GameMode.SQUAD.wireValue,
    val mapName: String = "Bermuda",
    val scheduleText: String = "",
    val playerUid: String = "",
    val inGameName: String = "",
    val paymentMethod: String = PaymentMethod.FREE.wireValue,
    val transactionId: String = "",
    val status: String = RegistrationStatus.CONFIRMED.wireValue,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TopupOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val packageId: String = "",
    val packageName: String = "",
    val diamonds: Long = 0L,
    val priceBdt: Long = 0L,
    val playerUid: String = "",
    val playerName: String = "",
    val paymentMethod: String = PaymentMethod.BKASH.wireValue,
    val senderPhone: String = "",
    val transactionId: String = "",
    val status: String = OrderStatus.PENDING.wireValue,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GiveawayEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val giveawayId: String = "",
    val giveawayTitle: String = "",
    val prizeLabel: String = "",
    val playerUid: String = "",
    val inGameName: String = "",
    val drawDateText: String = "",
    val ticketCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- Unified UI Display Catalog Models ---

data class TournamentDisplayItem(
    val id: String,
    val title: String,
    val matchType: MatchType,
    val entryFee: Int,
    val prizePool: Int,
    val perKill: Int,
    val gameMode: GameMode,
    val mapName: String,
    val scheduleText: String,
    val maxSlots: Int,
    val filledSlotsBase: Int,
    val rulesNote: String,
    val hostName: String = "FireArena Official",
    val hostUserId: String = "",
    val isCommunityRoom: Boolean = false,
    val roomStatus: RoomStatus = RoomStatus.OPEN
)

data class TopupPackage(
    val id: String,
    val nameBn: String,
    val diamonds: Int,
    val bonusLabel: String? = null,
    val priceBdt: Int,
    val tagBn: String? = null,
    val isMembership: Boolean = false
)

data class GiveawayCampaign(
    val id: String,
    val titleBn: String,
    val subtitleBn: String,
    val prizeLabelBn: String,
    val prizePoolDetailBn: String,
    val drawDateTextBn: String,
    val winnersCount: Int,
    val entryLabelBn: String,
    val rulesBn: List<String>,
    val isFeatured: Boolean = false
)
