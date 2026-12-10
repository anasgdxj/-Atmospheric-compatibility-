package com.example.firebase

import android.content.Context
import com.example.R
import com.example.data.PlayerStatsSnapshot
import com.example.model.CompatibilityResult
import com.example.model.CustomPackData
import com.example.model.SquadRoom
import com.example.model.SquadScoreEntry
import com.example.model.VibeAvatar
import com.example.model.VibeOption
import com.example.model.VibePack
import com.example.model.VibeQuestion
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

data class CloudUserStats(
    val points: Int,
    val unlockedBadgeIds: Set<String>,
    val quizzesCompleted: Int,
    val comparisonsCompleted: Int,
    val dailyStreak: Int,
    val avatarId: String,
    val completedWeeklyId: String,
    val spontaneityScore: Int,
    val socialScore: Int,
    val boldnessScore: Int
)

class VibeCloudRepository(
    dbProvider: () -> FirebaseFirestore,
    authProvider: () -> FirebaseAuth = { Firebase.auth }
) {
    private val db: FirebaseFirestore by lazy(dbProvider)
    private val auth: FirebaseAuth by lazy(authProvider)

    constructor(db: FirebaseFirestore, auth: FirebaseAuth = Firebase.auth) : this(
        dbProvider = { db },
        authProvider = { auth }
    )

    constructor(context: Context) : this(
        dbProvider = {
            FirebaseFirestore.getInstance(
                context.applicationContext.getString(R.string.firestore_database_id)
            )
        }
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google أولاً للمزامنة.")

    suspend fun fetchUserStats(uid: String): Result<CloudUserStats?> {
        if (uid.isBlank() || auth.currentUser?.uid != uid) {
            return Result.failure(IllegalStateException("المستخدم غير مسجل الدخول."))
        }
        val path = "users/$uid"
        return try {
            val snap = db.collection("users").document(uid).get().await()
            if (!snap.exists()) {
                return Result.success(null)
            }
            val data = snap.data.orEmpty()
            val badgesRaw = (data["unlockedBadgeIds"] as? List<*>)
                ?.mapNotNull { it as? String }
                ?.toSet()
                ?: emptySet()
            Result.success(
                CloudUserStats(
                    points = (data["points"] as? Number)?.toInt() ?: 0,
                    unlockedBadgeIds = badgesRaw,
                    quizzesCompleted = (data["quizzesCompleted"] as? Number)?.toInt() ?: 0,
                    comparisonsCompleted = (data["comparisonsCompleted"] as? Number)?.toInt() ?: 0,
                    dailyStreak = (data["dailyStreak"] as? Number)?.toInt() ?: 1,
                    avatarId = (data["avatarId"] as? String)?.take(30)?.ifBlank { VibeAvatar.SPARK.id }
                        ?: VibeAvatar.SPARK.id,
                    completedWeeklyId = (data["completedWeeklyId"] as? String).orEmpty(),
                    spontaneityScore = (data["spontaneityScore"] as? Number)?.toInt() ?: 0,
                    socialScore = (data["socialScore"] as? Number)?.toInt() ?: 0,
                    boldnessScore = (data["boldnessScore"] as? Number)?.toInt() ?: 0
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun syncUserStats(
        displayName: String,
        stats: PlayerStatsSnapshot
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("يجب تسجيل الدخول أولاً للمزامنة."))
        val docRef = db.collection("users").document(uid)
        val path = docRef.path
        return try {
            val existing = docRef.get().await()
            val cleanName = displayName.trim().take(60).takeIf { it.isNotEmpty() }
            val cleanBadges = stats.unlockedBadgeIds.toList().take(20)
            val cleanWeekly = stats.completedWeeklyId.trim().take(30).takeIf { it.isNotEmpty() }
            val cleanAvatar = stats.selectedAvatarId.trim().take(30).ifBlank { VibeAvatar.SPARK.id }

            if (!existing.exists()) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "avatarId" to cleanAvatar,
                    "points" to stats.points.coerceIn(0, 1_000_000),
                    "unlockedBadgeIds" to cleanBadges,
                    "quizzesCompleted" to stats.quizzesCompleted.coerceAtLeast(0),
                    "comparisonsCompleted" to stats.comparisonsCompleted.coerceAtLeast(0),
                    "dailyStreak" to stats.dailyStreak.coerceAtLeast(0),
                    "completedWeeklyId" to cleanWeekly,
                    "spontaneityScore" to stats.personalityTraits.spontaneityScore.coerceAtLeast(0),
                    "socialScore" to stats.personalityTraits.socialScore.coerceAtLeast(0),
                    "boldnessScore" to stats.personalityTraits.boldnessScore.coerceAtLeast(0),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "displayName" to cleanName,
                    "avatarId" to cleanAvatar,
                    "points" to stats.points.coerceIn(0, 1_000_000),
                    "unlockedBadgeIds" to cleanBadges,
                    "quizzesCompleted" to stats.quizzesCompleted.coerceAtLeast(0),
                    "comparisonsCompleted" to stats.comparisonsCompleted.coerceAtLeast(0),
                    "dailyStreak" to stats.dailyStreak.coerceAtLeast(0),
                    "completedWeeklyId" to cleanWeekly,
                    "spontaneityScore" to stats.personalityTraits.spontaneityScore.coerceAtLeast(0),
                    "socialScore" to stats.personalityTraits.socialScore.coerceAtLeast(0),
                    "boldnessScore" to stats.personalityTraits.boldnessScore.coerceAtLeast(0),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeCustomPacks(uid: String): Flow<List<CustomPackData>> = flow {
        if (uid.isBlank() || auth.currentUser?.uid != uid) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/custom_packs"
        emitAll(
            db.collection("users").document(uid).collection("custom_packs")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc -> decodeCustomPackDoc(doc) }
                }
                .catch { error ->
                    val unwrapped = unwrapFirestoreThrowable(error)
                    if (unwrapped is CancellationException) throw unwrapped
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(unwrapped, OperationType.LIST, path)
                    }
                    throw unwrapped
                }
        )
    }

    suspend fun saveCustomPack(pack: CustomPackData): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("يجب تسجيل الدخول لحفظ الباقة في السحابة."))
        val safePackId = pack.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64).ifBlank {
            "cp_${System.currentTimeMillis()}"
        }
        val docRef = db.collection("users").document(uid).collection("custom_packs").document(safePackId)
        val path = docRef.path
        return try {
            val questionMaps = pack.questions.take(10).map { q ->
                mapOf(
                    "id" to q.id,
                    "promptAr" to q.promptAr.trim().take(180),
                    "topicTagAr" to q.topicTagAr.trim().take(40).ifBlank { "مخصص" },
                    "options" to q.options.map { opt ->
                        mapOf(
                            "id" to opt.id,
                            "emoji" to opt.emoji.ifBlank { "✨" },
                            "labelAr" to opt.labelAr.trim().take(100)
                        )
                    }
                )
            }
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "title" to pack.title.trim().take(80),
                    "emoji" to pack.emoji.trim().take(16).ifBlank { "✍️" },
                    "questions" to questionMaps,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updatePayload = mapOf(
                    "title" to pack.title.trim().take(80),
                    "emoji" to pack.emoji.trim().take(16).ifBlank { "✍️" },
                    "questions" to questionMaps,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeMySquadRooms(uid: String): Flow<List<SquadRoom>> = flow {
        if (uid.isBlank() || auth.currentUser?.uid != uid) {
            emit(emptyList())
            return@flow
        }
        val path = "group_challenges"
        emitAll(
            db.collection("group_challenges")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents
                        .mapNotNull { decodeSquadRoomDoc(it) }
                        .sortedByDescending { it.participantCount }
                }
                .catch { error ->
                    val unwrapped = unwrapFirestoreThrowable(error)
                    if (unwrapped is CancellationException) throw unwrapped
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(unwrapped, OperationType.LIST, path)
                    }
                    throw unwrapped
                }
        )
    }

    suspend fun createSquadRoom(
        hostName: String,
        hostAvatarId: String,
        pack: VibePack,
        roomTitle: String,
        answers: List<Int>,
        customPackTitle: String? = null,
        customQuestions: List<VibeQuestion> = emptyList()
    ): Result<SquadRoom> {
        var path = "group_challenges"
        return try {
            val uid = requireUserId()
            val roomId = "SQ" + (100_000..999_999).random().toString()
            val docRef = db.collection("group_challenges").document(roomId)
            path = docRef.path

            val safeHostName = hostName.trim().take(50).ifBlank { "المضيف" }
            val safeAvatar = hostAvatarId.trim().take(30).ifBlank { VibeAvatar.SPARK.id }
            val safePackTitle = (customPackTitle?.takeIf { it.isNotBlank() } ?: pack.titleAr).take(80)
            val safeTitle = roomTitle.trim().take(80).ifBlank { "شلة $safeHostName" }
            val safeAnswers = answers.take(10).map { it.coerceIn(0, 3) }
            require(safeAnswers.size in 5..10) { "عدد الإجابات يجب أن يكون بين 5 و 10." }

            val customQMaps = if (customQuestions.isNotEmpty()) {
                customQuestions.take(10).map { q ->
                    mapOf(
                        "id" to q.id,
                        "promptAr" to q.promptAr.take(180),
                        "topicTagAr" to q.topicTagAr.take(40),
                        "options" to q.options.map { opt ->
                            mapOf("id" to opt.id, "emoji" to opt.emoji, "labelAr" to opt.labelAr.take(100))
                        }
                    )
                }
            } else {
                null
            }

            val payload = mapOf(
                "hostUid" to uid,
                "hostName" to safeHostName,
                "hostAvatarId" to safeAvatar,
                "packId" to pack.id.take(50),
                "packTitle" to safePackTitle,
                "title" to safeTitle,
                "answers" to safeAnswers,
                "customPackTitle" to customPackTitle?.trim()?.take(80)?.takeIf { it.isNotEmpty() },
                "customQuestions" to customQMaps,
                "participantCount" to 0,
                "memberUids" to listOf(uid),
                "scoreboard" to emptyList<Map<String, Any>>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()

            Result.success(
                SquadRoom(
                    id = roomId,
                    hostUid = uid,
                    hostName = safeHostName,
                    hostAvatarId = safeAvatar,
                    packId = pack.id,
                    packTitle = safePackTitle,
                    title = safeTitle,
                    answers = safeAnswers,
                    customPackTitle = customPackTitle,
                    customQuestions = customQuestions,
                    participantCount = 0,
                    memberUids = listOf(uid),
                    scoreboard = emptyList()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchSquadRoom(roomId: String): Result<SquadRoom> {
        val cleanId = roomId.trim()
        if (!cleanId.matches(Regex("^[a-zA-Z0-9_\\-]{1,128}$"))) {
            return Result.failure(IllegalArgumentException("كود غرفة الشلة غير صالح."))
        }
        val docRef = db.collection("group_challenges").document(cleanId)
        val path = docRef.path
        return try {
            val snap = docRef.get().await()
            val room = decodeSquadRoomDoc(snap)
                ?: return Result.failure(IllegalStateException("لم يتم العثور على غرفة الشلة بهذا الكود."))
            Result.success(room)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun submitSquadAttempt(
        room: SquadRoom,
        participantName: String,
        avatarId: String,
        answers: List<Int>,
        result: CompatibilityResult
    ): Result<SquadRoom> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("يجب تسجيل الدخول لحفظ نتيجتك في لوحة الشلة."))
        if (uid in room.memberUids) {
            return Result.success(room)
        }
        if (room.participantCount >= 12 || room.memberUids.size >= 12) {
            return Result.failure(IllegalStateException("اكتمل الحد الأقصى للاعبين في هذه الغرفة (12 لاعب)."))
        }

        val roomRef = db.collection("group_challenges").document(room.id)
        val subRef = roomRef.collection("submissions").document(uid)
        val path = subRef.path
        val cleanName = participantName.trim().take(50).ifBlank { "لاعب" }
        val cleanAvatar = avatarId.trim().take(30).ifBlank { VibeAvatar.SPARK.id }
        val cleanAnswers = answers.take(10).map { it.coerceIn(0, 3) }
        val safePercent = result.percentage.coerceIn(0, 100)
        val safeMatches = result.matchesCount.coerceIn(0, 10)
        val safeChemTitle = result.chemistryTitle.trim().take(80).ifBlank { "توافق الأجواء" }

        return try {
            val batch = db.batch()
            val submissionPayload = mapOf(
                "userId" to uid,
                "hostUid" to room.hostUid,
                "participantName" to cleanName,
                "avatarId" to cleanAvatar,
                "answers" to cleanAnswers,
                "matchPercentage" to safePercent,
                "matchesCount" to safeMatches,
                "chemistryTitle" to safeChemTitle,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(subRef, submissionPayload)

            val scoreEntryMap = mapOf(
                "uid" to uid,
                "name" to cleanName,
                "avatarId" to cleanAvatar,
                "percentage" to safePercent,
                "matchesCount" to safeMatches,
                "chemistryTitle" to safeChemTitle
            )
            batch.update(
                roomRef,
                mapOf(
                    "memberUids" to FieldValue.arrayUnion(uid),
                    "participantCount" to FieldValue.increment(1L),
                    "scoreboard" to FieldValue.arrayUnion(scoreEntryMap),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            val updatedSnap = roomRef.get().await()
            val updatedRoom = decodeSquadRoomDoc(updatedSnap) ?: room.copy(
                participantCount = room.participantCount + 1,
                memberUids = room.memberUids + uid,
                scoreboard = room.scoreboard + SquadScoreEntry(
                    uid = uid,
                    name = cleanName,
                    avatarId = cleanAvatar,
                    percentage = safePercent,
                    matchesCount = safeMatches,
                    chemistryTitle = safeChemTitle
                )
            )
            Result.success(updatedRoom)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun decodeCustomPackDoc(doc: DocumentSnapshot): CustomPackData? {
        if (!doc.exists()) return null
        val data = doc.data ?: return null
        val title = (data["title"] as? String).orEmpty()
        val emoji = (data["emoji"] as? String).orEmpty().ifBlank { "✍️" }
        val qsRaw = data["questions"] as? List<*> ?: return null
        val questions = decodeQuestionMaps(qsRaw)
        if (title.isBlank() || questions.isEmpty()) return null
        return CustomPackData(
            id = doc.id,
            title = title,
            emoji = emoji,
            questions = questions
        )
    }

    private fun decodeSquadRoomDoc(doc: DocumentSnapshot): SquadRoom? {
        if (!doc.exists()) return null
        val data = doc.data ?: return null
        val hostUid = (data["hostUid"] as? String).orEmpty()
        val hostName = (data["hostName"] as? String).orEmpty()
        if (hostUid.isBlank() || hostName.isBlank()) return null

        val answers = (data["answers"] as? List<*>)
            ?.mapNotNull { (it as? Number)?.toInt() }
            ?: emptyList()
        val memberUids = (data["memberUids"] as? List<*>)
            ?.mapNotNull { it as? String }
            ?: emptyList()
        val customQuestions = (data["customQuestions"] as? List<*>)
            ?.let { decodeQuestionMaps(it) }
            ?: emptyList()

        val scoreboard = (data["scoreboard"] as? List<*>)?.mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            SquadScoreEntry(
                uid = (m["uid"] as? String).orEmpty(),
                name = (m["name"] as? String).orEmpty(),
                avatarId = (m["avatarId"] as? String).orEmpty().ifBlank { VibeAvatar.SPARK.id },
                percentage = (m["percentage"] as? Number)?.toInt() ?: 0,
                matchesCount = (m["matchesCount"] as? Number)?.toInt() ?: 0,
                chemistryTitle = (m["chemistryTitle"] as? String).orEmpty()
            )
        }?.sortedByDescending { it.percentage } ?: emptyList()

        return SquadRoom(
            id = doc.id,
            hostUid = hostUid,
            hostName = hostName,
            hostAvatarId = (data["hostAvatarId"] as? String).orEmpty().ifBlank { VibeAvatar.SPARK.id },
            packId = (data["packId"] as? String).orEmpty().ifBlank { VibePack.FRIENDS.id },
            packTitle = (data["packTitle"] as? String).orEmpty(),
            title = (data["title"] as? String).orEmpty(),
            answers = answers,
            customPackTitle = data["customPackTitle"] as? String,
            customQuestions = customQuestions,
            participantCount = (data["participantCount"] as? Number)?.toInt() ?: 0,
            memberUids = memberUids,
            scoreboard = scoreboard
        )
    }

    private fun decodeQuestionMaps(rawList: List<*>): List<VibeQuestion> {
        val defaultEmojis = listOf("✨", "🔥", "💜", "🎯")
        return rawList.mapIndexedNotNull { idx, item ->
            val m = item as? Map<*, *> ?: return@mapIndexedNotNull null
            val prompt = (m["promptAr"] as? String).orEmpty()
            val topic = (m["topicTagAr"] as? String).orEmpty().ifBlank { "موقف ${idx + 1}" }
            val optsRaw = m["options"] as? List<*> ?: return@mapIndexedNotNull null
            val opts = optsRaw.mapIndexedNotNull { optIdx, optItem ->
                val om = optItem as? Map<*, *> ?: return@mapIndexedNotNull null
                val label = (om["labelAr"] as? String).orEmpty()
                if (label.isBlank()) return@mapIndexedNotNull null
                VibeOption(
                    id = (om["id"] as? Number)?.toInt() ?: optIdx,
                    emoji = (om["emoji"] as? String).orEmpty().ifBlank { defaultEmojis.getOrElse(optIdx) { "•" } },
                    labelAr = label
                )
            }
            if (prompt.isBlank() || opts.size != 4) return@mapIndexedNotNull null
            VibeQuestion(
                id = (m["id"] as? Number)?.toInt() ?: (idx + 1),
                promptAr = prompt,
                topicTagAr = topic,
                options = opts
            )
        }
    }
}
