package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ArenaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Firestore অ্যাক্সেসের আগে Google দিয়ে সাইন ইন করুন।")
    }

    private fun handleStreamError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String
    ): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // --- 1. User Profile ---

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "অন্য ব্যবহারকারীর প্রোফাইল দেখা যাবে না।" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error -> handleStreamError(error, OperationType.GET, path, uid) }
        )
    }

    suspend fun saveProfile(
        displayName: String,
        inGameName: String,
        playerUid: String,
        phone: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(60)
            val cleanIgn = inGameName.trim().take(40)
            val cleanUid = playerUid.trim().take(20)
            val cleanPhone = phone.trim().take(20)
            require(cleanName.isNotEmpty()) { "আপনার নাম লিখুন।" }

            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()

            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "inGameName" to cleanIgn,
                    "playerUid" to cleanUid,
                    "phone" to cleanPhone,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updatePayload = mapOf(
                    "displayName" to cleanName,
                    "inGameName" to cleanIgn,
                    "playerUid" to cleanUid,
                    "phone" to cleanPhone,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- 2. Community Tournament Rooms (Publicly Listable) ---

    fun observeCommunityTournaments(userId: String): Flow<List<TournamentRoom>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "tournaments"
        emitAll(
            db.collection("tournaments")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TournamentRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun createCommunityTournament(
        hostName: String,
        title: String,
        matchType: MatchType,
        prizePool: Int,
        perKill: Int,
        gameMode: GameMode,
        mapName: String,
        scheduleText: String,
        maxSlots: Int
    ): Result<Unit> {
        var docPath = "tournaments"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(80)
            val cleanHostName = hostName.trim().ifBlank { "Player" }.take(60)
            val cleanMap = mapName.trim().ifBlank { "Bermuda" }.take(40)
            val cleanSchedule = scheduleText.trim().take(60)
            require(cleanTitle.length >= 3) { "টুর্নামেন্টের নাম কমপক্ষে ৩ অক্ষরের হতে হবে।" }
            require(cleanSchedule.length >= 2) { "ম্যাচের সময় লিখুন।" }
            require(prizePool in 0..500000) { "সঠিক প্রাইজপুল লিখুন।" }
            require(perKill in 0..10000) { "সঠিক পার-কিল পুরস্কার লিখুন।" }
            require(maxSlots in 2..100) { "স্লট সংখ্যা ২ থেকে ১০০-এর মধ্যে হতে হবে।" }

            val entryFee = if (matchType == MatchType.FREE) 0 else 20
            val docRef = db.collection("tournaments").document()
            docPath = docRef.path

            val payload = mapOf(
                "hostUserId" to uid,
                "hostName" to cleanHostName,
                "title" to cleanTitle,
                "matchType" to matchType.wireValue,
                "entryFee" to entryFee,
                "prizePool" to prizePool,
                "perKill" to perKill,
                "gameMode" to gameMode.wireValue,
                "mapName" to cleanMap,
                "scheduleText" to cleanSchedule,
                "maxSlots" to maxSlots,
                "visibility" to "PUBLIC",
                "status" to RoomStatus.OPEN.wireValue,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCommunityTournament(tournamentId: String): Result<Unit> {
        var docPath = "tournaments/$tournamentId"
        return try {
            requireUserId()
            require(tournamentId.isNotBlank())
            val docRef = db.collection("tournaments").document(tournamentId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- 3. Tournament Registrations ---

    fun observeRegistrations(userId: String): Flow<List<TournamentRegistration>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/registrations"
        emitAll(
            db.collection("users").document(uid).collection("registrations")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TournamentRegistration::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun registerForTournament(
        tournament: TournamentDisplayItem,
        playerUid: String,
        inGameName: String,
        paymentMethod: PaymentMethod,
        transactionId: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/registrations/${tournament.id}"
        return try {
            val uid = requireUserId()
            val cleanUid = playerUid.trim().take(20)
            val cleanIgn = inGameName.trim().take(40)
            val cleanTrx = transactionId.trim().take(40)

            require(cleanUid.length in 5..20) { "সঠিক Free Fire UID লিখুন (কমপক্ষে ৫ সংখ্যা)।" }
            require(cleanIgn.length in 2..40) { "ইন-গেম নাম (IGN) কমপক্ষে ২ অক্ষরের হতে হবে।" }

            val isFree = tournament.matchType == MatchType.FREE
            val finalMethod = if (isFree) PaymentMethod.FREE else paymentMethod
            if (!isFree) {
                require(finalMethod in PaymentMethod.paidMethods) {
                    "বিকাশ, নগদ অথবা রকেট নির্বাচন করুন।"
                }
                require(cleanTrx.length >= 4) {
                    "৳২০ ম্যাচের জন্য পেমেন্ট TrxID লিখুন।"
                }
            }

            val finalStatus = if (isFree) {
                RegistrationStatus.CONFIRMED
            } else {
                RegistrationStatus.PENDING_PAYMENT
            }

            val docRef = db.collection("users").document(uid)
                .collection("registrations").document(tournament.id)
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "tournamentId" to tournament.id,
                "tournamentTitle" to tournament.title.take(80),
                "matchType" to tournament.matchType.wireValue,
                "entryFee" to if (isFree) 0 else 20,
                "gameMode" to tournament.gameMode.wireValue,
                "mapName" to tournament.mapName.take(40),
                "scheduleText" to tournament.scheduleText.take(60),
                "playerUid" to cleanUid,
                "inGameName" to cleanIgn,
                "paymentMethod" to finalMethod.wireValue,
                "transactionId" to if (isFree) "" else cleanTrx,
                "status" to finalStatus.wireValue,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelRegistration(tournamentId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/registrations/$tournamentId"
        return try {
            val uid = requireUserId()
            require(tournamentId.isNotBlank())
            val docRef = db.collection("users").document(uid)
                .collection("registrations").document(tournamentId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to RegistrationStatus.CANCELLED.wireValue,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- 4. Diamond Top-Up Orders ---

    fun observeTopupOrders(userId: String): Flow<List<TopupOrder>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/topupOrders"
        emitAll(
            db.collection("users").document(uid).collection("topupOrders")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TopupOrder::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun placeTopupOrder(
        pack: TopupPackage,
        playerUid: String,
        playerName: String,
        paymentMethod: PaymentMethod,
        senderPhone: String,
        transactionId: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/topupOrders"
        return try {
            val uid = requireUserId()
            val cleanUid = playerUid.trim().take(20)
            val cleanName = playerName.trim().take(40)
            val cleanPhone = senderPhone.trim().take(20)
            val cleanTrx = transactionId.trim().take(40)

            require(cleanUid.length in 5..20) { "সঠিক Free Fire UID লিখুন।" }
            require(paymentMethod in PaymentMethod.paidMethods) { "পেমেন্ট মাধ্যম নির্বাচন করুন।" }
            require(cleanPhone.length in 8..20) { "সঠিক মোবাইল ব্যাংকিং নম্বর লিখুন।" }
            require(cleanTrx.length in 4..40) { "সঠিক Transaction ID (TrxID) লিখুন।" }

            val docRef = db.collection("users").document(uid).collection("topupOrders").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "packageId" to pack.id,
                "packageName" to pack.nameBn.take(80),
                "diamonds" to pack.diamonds,
                "priceBdt" to pack.priceBdt,
                "playerUid" to cleanUid,
                "playerName" to cleanName,
                "paymentMethod" to paymentMethod.wireValue,
                "senderPhone" to cleanPhone,
                "transactionId" to cleanTrx,
                "status" to OrderStatus.PENDING.wireValue,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePendingTopupOrder(orderId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/topupOrders/$orderId"
        return try {
            val uid = requireUserId()
            require(orderId.isNotBlank())
            val docRef = db.collection("users").document(uid)
                .collection("topupOrders").document(orderId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- 5. Weekly Giveaway Entries ---

    fun observeGiveawayEntries(userId: String): Flow<List<GiveawayEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/giveawayEntries"
        emitAll(
            db.collection("users").document(uid).collection("giveawayEntries")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GiveawayEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun enterWeeklyGiveaway(
        campaign: GiveawayCampaign,
        playerUid: String,
        inGameName: String
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/giveawayEntries/${campaign.id}"
        return try {
            val uid = requireUserId()
            val cleanUid = playerUid.trim().take(20)
            val cleanIgn = inGameName.trim().take(40)
            require(cleanUid.length in 5..20) { "সঠিক Free Fire UID লিখুন।" }
            require(cleanIgn.length in 2..40) { "সঠিক ইন-গেম নাম লিখুন।" }

            val ticketCode = "FA-" + UUID.randomUUID().toString()
                .replace("-", "")
                .take(6)
                .uppercase()

            val docRef = db.collection("users").document(uid)
                .collection("giveawayEntries").document(campaign.id)
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "giveawayId" to campaign.id,
                "giveawayTitle" to campaign.titleBn.take(80),
                "prizeLabel" to campaign.prizeLabelBn.take(60),
                "playerUid" to cleanUid,
                "inGameName" to cleanIgn,
                "drawDateText" to campaign.drawDateTextBn.take(60),
                "ticketCode" to ticketCode,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(ticketCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
