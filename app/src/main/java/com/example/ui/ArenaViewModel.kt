package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ArenaRepository
import com.example.data.GameMode
import com.example.data.GiveawayCampaign
import com.example.data.GiveawayEntry
import com.example.data.MatchType
import com.example.data.PaymentMethod
import com.example.data.TopupOrder
import com.example.data.TopupPackage
import com.example.data.TournamentDisplayItem
import com.example.data.TournamentRegistration
import com.example.data.TournamentRoom
import com.example.data.UiState
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ArenaMessage {
    data class Success(val text: String) : ArenaMessage
    data class Error(val text: String) : ArenaMessage
}

class ArenaViewModel(
    private val repository: ArenaRepository,
    val currentUserId: String
) : ViewModel() {

    private fun <T> Flow<T>.toUiStateFlow(tag: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $tag", rootError)
                emit(UiState.Error(rootError.message ?: "ডেটা লোড করতে সমস্যা হয়েছে।"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId).toUiStateFlow("profile")

    val communityRoomsState: StateFlow<UiState<List<TournamentRoom>>> =
        repository.observeCommunityTournaments(currentUserId).toUiStateFlow("communityRooms")

    val registrationsState: StateFlow<UiState<List<TournamentRegistration>>> =
        repository.observeRegistrations(currentUserId).toUiStateFlow("registrations")

    val topupOrdersState: StateFlow<UiState<List<TopupOrder>>> =
        repository.observeTopupOrders(currentUserId).toUiStateFlow("topupOrders")

    val giveawayEntriesState: StateFlow<UiState<List<GiveawayEntry>>> =
        repository.observeGiveawayEntries(currentUserId).toUiStateFlow("giveawayEntries")

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _messages = MutableSharedFlow<ArenaMessage>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    fun saveProfile(
        displayName: String,
        inGameName: String,
        playerUid: String,
        phone: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.saveProfile(displayName, inGameName, playerUid, phone)
            _isSubmitting.value = false
            result.onSuccess {
                _messages.tryEmit(ArenaMessage.Success("প্রোফাইল সফলভাবে সংরক্ষিত হয়েছে!"))
                onSuccess()
            }.onFailure { err ->
                _messages.tryEmit(ArenaMessage.Error(err.localizedMessage ?: "প্রোফাইল সেভ করা যায়নি।"))
            }
        }
    }

    fun registerForTournament(
        tournament: TournamentDisplayItem,
        playerUid: String,
        inGameName: String,
        paymentMethod: PaymentMethod,
        transactionId: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.registerForTournament(
                tournament = tournament,
                playerUid = playerUid,
                inGameName = inGameName,
                paymentMethod = paymentMethod,
                transactionId = transactionId
            )
            _isSubmitting.value = false
            result.onSuccess {
                val msg = if (tournament.matchType == MatchType.FREE) {
                    "ফ্রি টুর্নামেন্টে সফলভাবে জয়েন করেছেন!"
                } else {
                    "৳২০ ম্যাচের আবেদন জমা হয়েছে! যাচাই শেষে নিশ্চিত হবে।"
                }
                _messages.tryEmit(ArenaMessage.Success(msg))
                onSuccess()
            }.onFailure { err ->
                _messages.tryEmit(ArenaMessage.Error(err.localizedMessage ?: "রেজিস্ট্রেশন ব্যর্থ হয়েছে।"))
            }
        }
    }

    fun cancelRegistration(tournamentId: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.cancelRegistration(tournamentId)
            _isSubmitting.value = false
            result.onSuccess {
                _messages.tryEmit(ArenaMessage.Success("টুর্নামেন্ট রেজিস্ট্রেশন বাতিল করা হয়েছে।"))
            }.onFailure { err ->
                _messages.tryEmit(ArenaMessage.Error(err.localizedMessage ?: "বাতিল করা যায়নি।"))
            }
        }
    }

    fun createCommunityTournament(
        hostName: String,
        title: String,
        matchType: MatchType,
        prizePool: Int,
        perKill: Int,
        gameMode: GameMode,
        mapName: String,
        scheduleText: String,
        maxSlots: Int,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.createCommunityTournament(
                hostName = hostName,
                title = title,
                matchType = matchType,
                prizePool = prizePool,
                perKill = perKill,
                gameMode = gameMode,
                mapName = mapName,
                scheduleText = scheduleText,
                maxSlots = maxSlots
            )
            _isSubmitting.value = false
            result.onSuccess {
                _messages.tryEmit(ArenaMessage.Success("নতুন অনলাইন রুম প্রকাশিত হয়েছে!"))
                onSuccess()
            }.onFailure { err ->
                _messages.tryEmit(ArenaMessage.Error(err.localizedMessage ?: "রুম তৈরি করা যায়নি।"))
            }
        }
    }

    fun deleteCommunityTournament(tournamentId: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.deleteCommunityTournament(tournamentId)
            _isSubmitting.value = false
            result.onSuccess {
                _messages.tryEmit(ArenaMessage.Success("আপনার তৈরি করা রুম মুছে ফেলা হয়েছে।"))
            }.onFailure { err ->
                _messages.tryEmit(ArenaMessage.Error(err.localizedMessage ?: "রুম মুছা যায়নি।"))
            }
        }
    }

    fun placeTopupOrder(
        pack: TopupPackage,
        playerUid: String,
        playerName: String,
        paymentMethod: PaymentMethod,
        senderPhone: String,
        transactionId: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.placeTopupOrder(
                pack = pack,
                playerUid = playerUid,
                playerName = playerName,
                paymentMethod = paymentMethod,
                senderPhone = senderPhone,
                transactionId = transactionId
            )
            _isSubmitting.value = false
            result.onSuccess {
                _messages.tryEmit(ArenaMessage.Success("টপ-আপ রিকোয়েস্ট জমা হয়েছে! যাচাই শেষে ডায়মন্ড পাঠানো হবে।"))
                onSuccess()
            }.onFailure { err ->
                _messages.tryEmit(ArenaMessage.Error(err.localizedMessage ?: "টপ-আপ অর্ডার ব্যর্থ হয়েছে।"))
            }
        }
    }

    fun deletePendingTopupOrder(orderId: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.deletePendingTopupOrder(orderId)
            _isSubmitting.value = false
            result.onSuccess {
                _messages.tryEmit(ArenaMessage.Success("পেন্ডিং অর্ডার বাতিল করা হয়েছে।"))
            }.onFailure { err ->
                _messages.tryEmit(ArenaMessage.Error(err.localizedMessage ?: "অর্ডার বাতিল করা যায়নি।"))
            }
        }
    }

    fun enterWeeklyGiveaway(
        campaign: GiveawayCampaign,
        playerUid: String,
        inGameName: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.enterWeeklyGiveaway(
                campaign = campaign,
                playerUid = playerUid,
                inGameName = inGameName
            )
            _isSubmitting.value = false
            result.onSuccess { ticketCode ->
                _messages.tryEmit(ArenaMessage.Success("অভিনন্দন! আপনার গিভওয়ে টিকিট: $ticketCode"))
                onSuccess()
            }.onFailure { err ->
                _messages.tryEmit(ArenaMessage.Error(err.localizedMessage ?: "গিভওয়েতে এন্ট্রি করা যায়নি।"))
            }
        }
    }

    private companion object {
        const val TAG = "ArenaVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
