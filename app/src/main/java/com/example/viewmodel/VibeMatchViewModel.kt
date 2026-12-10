package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChallengeCodec
import com.example.data.PlayerStatsSnapshot
import com.example.data.VibePackRepository
import com.example.data.VibePreferencesRepository
import com.example.firebase.GoogleAuthHelper
import com.example.firebase.VibeAiRepository
import com.example.firebase.VibeCloudRepository
import com.example.firebase.authStateFlow
import com.example.model.AiVipReport
import com.example.model.CardReactionSticker
import com.example.model.CardThemeStyle
import com.example.model.ChallengePayload
import com.example.model.CompatibilityResult
import com.example.model.CustomPackData
import com.example.model.MatchHistoryEntry
import com.example.model.PointsRewardSummary
import com.example.model.QuizPlayMode
import com.example.model.SquadRoom
import com.example.model.VibeAvatar
import com.example.model.VibeBadge
import com.example.model.VibePack
import com.example.model.VibeQuestion
import com.example.util.VibeSoundEngine
import com.example.util.WeeklyChallengeTimer
import com.example.util.WeeklyCountdown
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class MainTab(val titleAr: String) {
    HOME("الرئيسية"),
    PACKS("الباقات"),
    WEEKLY("الأسبوعي"),
    BADGES("إنجازاتي")
}

sealed interface AiVipState {
    data object Idle : AiVipState
    data object Loading : AiVipState
    data class Streaming(val charsReceived: Int) : AiVipState
    data class Success(val report: AiVipReport) : AiVipState
    data class Error(val message: String) : AiVipState
}

sealed interface VibeScreen {
    data object Start : VibeScreen
    data object Home : VibeScreen
    data class PartnerJoin(val challenge: ChallengePayload) : VibeScreen
    data object Quiz : VibeScreen
    data class ShareReady(
        val payload: ChallengePayload,
        val shareUrl: String,
        val shareCode: String,
        val rewardSummary: PointsRewardSummary
    ) : VibeScreen

    data class Result(
        val result: CompatibilityResult,
        val rewardSummary: PointsRewardSummary
    ) : VibeScreen

    data object CustomPackBuilder : VibeScreen
    data object Squad : VibeScreen
}

data class VibeUiState(
    val screen: VibeScreen = VibeScreen.Start,
    val activeTab: MainTab = MainTab.HOME,
    val playerNameInput: String = "",
    val partnerNameInput: String = "",
    val nameError: String? = null,
    val selectedPack: VibePack = VibePack.FRIENDS,
    val selectedCustomPack: CustomPackData? = null,
    val questions: List<VibeQuestion> = VibePackRepository.getQuestions(VibePack.FRIENDS),
    val currentQuestionIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val pendingHighlightOptionId: Int? = null,
    val incomingChallenge: ChallengePayload? = null,
    val incomingSquadRoom: SquadRoom? = null,
    val isSimulationMode: Boolean = false,
    val selectedPlayMode: QuizPlayMode = QuizPlayMode.NORMAL,
    val timedModeEnabled: Boolean = false,
    val remainingSecondsFloat: Float = 5f,
    val hadTimeoutInQuiz: Boolean = false,
    val showJoinDialog: Boolean = false,
    val joinInput: String = "",
    val joinError: String? = null,
    val showVipModal: Boolean = false,
    val vipPreviewUnlocked: Boolean = false,
    val aiVipState: AiVipState = AiVipState.Idle,
    val showStatsModal: Boolean = false,
    val isExportingPng: Boolean = false,
    val selectedCardTheme: CardThemeStyle = CardThemeStyle.MIDNIGHT_VIOLET,
    val selectedSticker: CardReactionSticker = CardReactionSticker.NONE,
    val stats: PlayerStatsSnapshot = PlayerStatsSnapshot(),
    val weeklyCountdown: WeeklyCountdown = WeeklyChallengeTimer.currentCountdown(),
    // Google Auth & Cloud Sync & Squad
    val currentUser: FirebaseUser? = null,
    val isSigningIn: Boolean = false,
    val authError: String? = null,
    val cloudSyncMessage: String? = null,
    val cloudCustomPacks: List<CustomPackData> = emptyList(),
    val squadRooms: List<SquadRoom> = emptyList(),
    val activeSquadRoom: SquadRoom? = null,
    val isSquadLoading: Boolean = false,
    val squadError: String? = null
)

class VibeMatchViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val prefsRepo = VibePreferencesRepository(application.applicationContext)
    private val cloudRepo = VibeCloudRepository(application.applicationContext)
    private val aiRepo = VibeAiRepository()
    val soundEngine = VibeSoundEngine()

    private val _uiState = MutableStateFlow(VibeUiState())
    val uiState: StateFlow<VibeUiState> = _uiState.asStateFlow()

    private var questionTimerJob: Job? = null
    private var cloudObserversJob: Job? = null

    init {
        viewModelScope.launch {
            prefsRepo.statsFlow.collect { snapshot ->
                soundEngine.isMuted = snapshot.isMuted
                _uiState.update { state ->
                    val mergedCustom = mergeCustomPackLists(snapshot.customPacks, state.cloudCustomPacks)
                    state.copy(stats = snapshot.copy(customPacks = mergedCustom))
                }
            }
        }
        viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val current = _uiState.value
                if (current.screen is VibeScreen.Home &&
                    (current.activeTab == MainTab.HOME || current.activeTab == MainTab.WEEKLY)
                ) {
                    _uiState.update { it.copy(weeklyCountdown = WeeklyChallengeTimer.currentCountdown()) }
                }
            }
        }
        viewModelScope.launch {
            // Let the first frame commit cleanly before initializing FirebaseAuth & cloud listeners.
            delay(150L)
            Firebase.auth.authStateFlow().collect { user ->
                _uiState.update { it.copy(currentUser = user) }
                if (user != null) {
                    startCloudObservers(user.uid)
                    pullAndMergeCloudProfile(user.uid)
                } else {
                    stopCloudObservers()
                }
            }
        }
    }

    private fun mergeCustomPackLists(
        local: List<CustomPackData>,
        cloud: List<CustomPackData>
    ): List<CustomPackData> {
        val byId = LinkedHashMap<String, CustomPackData>()
        local.forEach { byId[it.id] = it }
        cloud.forEach { if (!byId.containsKey(it.id)) byId[it.id] = it }
        return byId.values.toList()
    }

    private fun startCloudObservers(uid: String) {
        if (uid.isBlank() || Firebase.auth.currentUser?.uid != uid) return
        cloudObserversJob?.cancel()
        cloudObserversJob = viewModelScope.launch {
            launch {
                cloudRepo.observeMySquadRooms(uid)
                    .catch { error ->
                        if (error is CancellationException) throw error
                        Log.e("VibeVM", "Squad rooms listener failed", error)
                        _uiState.update {
                            it.copy(squadError = error.localizedMessage ?: "تعذر تحميل غرف الشلة.")
                        }
                    }
                    .collect { rooms ->
                        _uiState.update { state ->
                            val refreshedActive = state.activeSquadRoom?.let { active ->
                                rooms.firstOrNull { it.id == active.id } ?: active
                            }
                            state.copy(squadRooms = rooms, activeSquadRoom = refreshedActive)
                        }
                    }
            }
            launch {
                cloudRepo.observeCustomPacks(uid)
                    .catch { error ->
                        if (error is CancellationException) throw error
                        Log.e("VibeVM", "Custom packs listener failed", error)
                    }
                    .collect { cloudPacks ->
                        _uiState.update { state ->
                            val merged = mergeCustomPackLists(state.stats.customPacks, cloudPacks)
                            state.copy(
                                cloudCustomPacks = cloudPacks,
                                stats = state.stats.copy(customPacks = merged)
                            )
                        }
                    }
            }
        }
    }

    private fun stopCloudObservers() {
        cloudObserversJob?.cancel()
        cloudObserversJob = null
        _uiState.update {
            it.copy(
                cloudCustomPacks = emptyList(),
                squadRooms = emptyList(),
                activeSquadRoom = null
            )
        }
    }

    private suspend fun pullAndMergeCloudProfile(uid: String) {
        cloudRepo.fetchUserStats(uid).onSuccess { cloud ->
            if (cloud != null) {
                prefsRepo.mergeCloudStats(
                    cloudPoints = cloud.points,
                    cloudBadges = cloud.unlockedBadgeIds,
                    cloudQuizzes = cloud.quizzesCompleted,
                    cloudComparisons = cloud.comparisonsCompleted,
                    cloudStreak = cloud.dailyStreak,
                    cloudAvatarId = cloud.avatarId,
                    cloudWeeklyId = cloud.completedWeeklyId,
                    cloudSpontaneity = cloud.spontaneityScore,
                    cloudSocial = cloud.socialScore,
                    cloudBoldness = cloud.boldnessScore
                )
            }
        }
    }

    fun attemptStartupAutoSignIn(context: Context) {
        val cm = CredentialManager.create(context)
        GoogleAuthHelper.attemptAutoSignIn(
            context = context,
            credentialManager = cm,
            scope = viewModelScope,
            onAuthSuccess = { user ->
                _uiState.update {
                    it.copy(
                        currentUser = user,
                        authError = null,
                        playerNameInput = it.playerNameInput.ifBlank { user.displayName.orEmpty() }
                    )
                }
            },
            onUnauthenticated = { /* Stay seamlessly in offline/local mode until user clicks Sign-In */ }
        )
    }

    fun signInWithGoogle(context: Context) {
        val cm = CredentialManager.create(context)
        _uiState.update { it.copy(isSigningIn = true, authError = null) }
        GoogleAuthHelper.onGoogleSignInClicked(
            context = context,
            credentialManager = cm,
            scope = viewModelScope,
            onAuthSuccess = { user ->
                soundEngine.playCelebrationChord()
                _uiState.update {
                    it.copy(
                        currentUser = user,
                        isSigningIn = false,
                        authError = null,
                        cloudSyncMessage = "تم تسجيل الدخول والمزامنة السحابية ✓",
                        playerNameInput = it.playerNameInput.ifBlank { user.displayName.orEmpty() }
                    )
                }
                syncToCloudIfSignedIn()
            },
            onAuthError = { msg ->
                _uiState.update { it.copy(isSigningIn = false, authError = msg) }
            },
            onAuthCancelled = {
                _uiState.update { it.copy(isSigningIn = false) }
            }
        )
    }

    fun signOutGoogle(context: Context) {
        val cm = CredentialManager.create(context)
        GoogleAuthHelper.signOut(
            credentialManager = cm,
            scope = viewModelScope,
            onBeforeSignOut = {
                cloudObserversJob?.cancel()
                cloudObserversJob = null
            },
            onSignOutComplete = {
                _uiState.update {
                    it.copy(
                        currentUser = null,
                        cloudSyncMessage = "تم تسجيل الخروج بأمان",
                        squadRooms = emptyList(),
                        activeSquadRoom = null
                    )
                }
            }
        )
    }

    fun syncToCloudIfSignedIn() {
        val user = Firebase.auth.currentUser ?: return
        viewModelScope.launch {
            val state = _uiState.value
            val display = state.playerNameInput.trim().ifBlank { user.displayName.orEmpty() }
            val result = cloudRepo.syncUserStats(displayName = display, stats = state.stats)
            result.onSuccess {
                _uiState.update { it.copy(cloudSyncMessage = "تمت مزامنة النقاط والإنجازات ✓") }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(cloudSyncMessage = err.localizedMessage ?: "تعذر المزامنة السحابية")
                }
            }
        }
    }

    fun enterAppFromStart() {
        soundEngine.playPop()
        _uiState.update { it.copy(screen = VibeScreen.Home, activeTab = MainTab.HOME) }
    }

    fun openStartScreen() {
        soundEngine.playTickWhoosh()
        _uiState.update { it.copy(screen = VibeScreen.Start) }
    }

    fun toggleSoundMute() {
        val nextMuted = !_uiState.value.stats.isMuted
        soundEngine.isMuted = nextMuted
        viewModelScope.launch {
            prefsRepo.setMuted(nextMuted)
        }
        if (!nextMuted) {
            soundEngine.playPop()
        }
    }

    fun toggleTimedMode() {
        soundEngine.playPop()
        _uiState.update { it.copy(timedModeEnabled = !it.timedModeEnabled) }
    }

    fun setPartnerPlayMode(mode: QuizPlayMode) {
        soundEngine.playPop()
        _uiState.update { it.copy(selectedPlayMode = mode) }
    }

    fun selectCardTheme(theme: CardThemeStyle) {
        soundEngine.playPop()
        _uiState.update { it.copy(selectedCardTheme = theme) }
    }

    fun selectCardSticker(sticker: CardReactionSticker) {
        soundEngine.playPop()
        _uiState.update { it.copy(selectedSticker = sticker) }
    }

    fun selectAvatar(avatar: VibeAvatar) {
        soundEngine.playPop()
        viewModelScope.launch {
            prefsRepo.setAvatar(avatar.id)
            syncToCloudIfSignedIn()
        }
    }

    fun onCreatorNameChanged(name: String) {
        _uiState.update { it.copy(playerNameInput = name, nameError = null) }
    }

    fun onPartnerNameChanged(name: String) {
        _uiState.update { it.copy(partnerNameInput = name, nameError = null) }
    }

    fun onSelectPack(pack: VibePack) {
        if (_uiState.value.selectedPack != pack) {
            soundEngine.playTickWhoosh()
        }
        _uiState.update {
            it.copy(
                selectedPack = pack,
                selectedCustomPack = null,
                questions = VibePackRepository.getQuestions(pack)
            )
        }
    }

    fun selectCustomPack(customPack: CustomPackData) {
        soundEngine.playTickWhoosh()
        _uiState.update {
            it.copy(
                selectedPack = VibePack.CUSTOM,
                selectedCustomPack = customPack,
                questions = customPack.questions
            )
        }
    }

    fun deleteCustomPack(packId: String) {
        soundEngine.playTickWhoosh()
        viewModelScope.launch {
            prefsRepo.deleteCustomPack(packId)
            _uiState.update { state ->
                if (state.selectedCustomPack?.id == packId) {
                    state.copy(
                        selectedPack = VibePack.FRIENDS,
                        selectedCustomPack = null,
                        questions = VibePackRepository.getQuestions(VibePack.FRIENDS)
                    )
                } else {
                    state
                }
            }
        }
    }

    fun openCustomPackBuilder() {
        soundEngine.playPop()
        _uiState.update { it.copy(screen = VibeScreen.CustomPackBuilder) }
    }

    fun saveCustomPack(
        title: String,
        emoji: String,
        questions: List<VibeQuestion>,
        startQuizNow: Boolean
    ) {
        val cleanTitle = title.trim().ifBlank { "باقتي الخاصة" }
        val pack = CustomPackData(
            id = "cp_${System.currentTimeMillis()}",
            title = cleanTitle,
            emoji = emoji.ifBlank { "✍️" },
            questions = questions
        )
        soundEngine.playCelebrationChord()
        viewModelScope.launch {
            prefsRepo.saveCustomPack(pack)
            if (Firebase.auth.currentUser != null) {
                cloudRepo.saveCustomPack(pack)
            }
        }
        _uiState.update {
            it.copy(
                selectedPack = VibePack.CUSTOM,
                selectedCustomPack = pack,
                questions = pack.questions,
                screen = if (startQuizNow && it.playerNameInput.isNotBlank()) VibeScreen.Quiz else VibeScreen.Home,
                activeTab = MainTab.PACKS,
                currentQuestionIndex = 0,
                selectedAnswers = emptyMap(),
                pendingHighlightOptionId = null,
                incomingChallenge = null,
                incomingSquadRoom = null
            )
        }
        if (startQuizNow && _uiState.value.playerNameInput.isNotBlank()) {
            startTimerForCurrentQuestionIfEnabled()
        }
    }

    fun pickRandomPack() {
        val candidates = VibePack.standardPacks.filter { it != _uiState.value.selectedPack }
        val picked = candidates.randomOrNull() ?: VibePack.FRIENDS
        soundEngine.playCopyChime()
        _uiState.update {
            it.copy(
                selectedPack = picked,
                selectedCustomPack = null,
                questions = VibePackRepository.getQuestions(picked)
            )
        }
    }

    fun selectMainTab(tab: MainTab) {
        if (_uiState.value.activeTab != tab) {
            soundEngine.playTickWhoosh()
        }
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun startCreatorQuiz() {
        val trimmed = _uiState.value.playerNameInput.trim()
        if (trimmed.isEmpty()) {
            _uiState.update {
                it.copy(
                    screen = VibeScreen.Home,
                    activeTab = MainTab.HOME,
                    nameError = "اكتب اسمك أو لقبك أولاً لنبدأ التحدي"
                )
            }
            return
        }
        soundEngine.playPop()
        val state = _uiState.value
        val qs = if (state.selectedPack == VibePack.CUSTOM && state.selectedCustomPack != null) {
            state.selectedCustomPack.questions
        } else {
            VibePackRepository.getQuestions(state.selectedPack)
        }
        _uiState.update {
            it.copy(
                screen = VibeScreen.Quiz,
                questions = qs,
                currentQuestionIndex = 0,
                selectedAnswers = emptyMap(),
                pendingHighlightOptionId = null,
                incomingChallenge = null,
                incomingSquadRoom = null,
                isSimulationMode = false,
                selectedPlayMode = QuizPlayMode.NORMAL,
                hadTimeoutInQuiz = false,
                remainingSecondsFloat = 5f,
                nameError = null
            )
        }
        startTimerForCurrentQuestionIfEnabled()
    }

    fun startWeeklyChallenge() {
        soundEngine.playPop()
        val effectiveName = _uiState.value.playerNameInput.trim().ifEmpty { "متحدي الأسبوع" }
        _uiState.update {
            it.copy(
                playerNameInput = effectiveName,
                selectedPack = VibePack.WEEKLY_CHALLENGE,
                selectedCustomPack = null,
                questions = VibePackRepository.getQuestions(VibePack.WEEKLY_CHALLENGE),
                currentQuestionIndex = 0,
                selectedAnswers = emptyMap(),
                pendingHighlightOptionId = null,
                incomingChallenge = null,
                incomingSquadRoom = null,
                isSimulationMode = false,
                selectedPlayMode = QuizPlayMode.NORMAL,
                hadTimeoutInQuiz = false,
                remainingSecondsFloat = 5f,
                nameError = null,
                screen = VibeScreen.Quiz
            )
        }
        startTimerForCurrentQuestionIfEnabled()
    }

    fun openSquadScreen() {
        soundEngine.playPop()
        _uiState.update {
            it.copy(
                squadError = null,
                screen = VibeScreen.Squad
            )
        }
    }

    fun convertShareReadyToSquad(roomTitle: String) {
        val share = _uiState.value.screen as? VibeScreen.ShareReady ?: return
        val user = Firebase.auth.currentUser
        if (user == null) {
            _uiState.update { it.copy(screen = VibeScreen.Squad) }
            return
        }
        _uiState.update { it.copy(isSquadLoading = true, squadError = null) }
        viewModelScope.launch {
            val res = cloudRepo.createSquadRoom(
                hostName = share.payload.creatorName,
                hostAvatarId = _uiState.value.stats.selectedAvatarId,
                pack = share.payload.pack,
                roomTitle = roomTitle,
                answers = share.payload.answers,
                customPackTitle = share.payload.customPackTitle,
                customQuestions = share.payload.customQuestions
            )
            res.onSuccess { room ->
                soundEngine.playCelebrationChord()
                _uiState.update {
                    it.copy(
                        isSquadLoading = false,
                        activeSquadRoom = room,
                        screen = VibeScreen.Squad
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSquadLoading = false,
                        squadError = err.localizedMessage ?: "تعذر إنشاء غرفة الشلة.",
                        screen = VibeScreen.Squad
                    )
                }
            }
        }
    }

    fun openSquadRoomById(rawInput: String) {
        val extracted = ChallengeCodec.extractSquadRoomId(rawInput) ?: rawInput.trim()
        if (extracted.isBlank()) {
            _uiState.update { it.copy(squadError = "أدخل كود غرفة الشلة أولاً.") }
            return
        }
        if (Firebase.auth.currentUser == null) {
            _uiState.update {
                it.copy(
                    squadError = "سجّل الدخول بحساب Google أولاً للانضمام إلى غرف الشلة.",
                    screen = VibeScreen.Squad
                )
            }
            return
        }
        _uiState.update { it.copy(isSquadLoading = true, squadError = null) }
        viewModelScope.launch {
            cloudRepo.fetchSquadRoom(extracted)
                .onSuccess { room ->
                    soundEngine.playCopyChime()
                    _uiState.update {
                        it.copy(
                            isSquadLoading = false,
                            activeSquadRoom = room,
                            screen = VibeScreen.Squad
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSquadLoading = false,
                            squadError = err.localizedMessage ?: "لم يتم العثور على غرفة الشلة."
                        )
                    }
                }
        }
    }

    fun selectSquadRoom(room: SquadRoom) {
        soundEngine.playPop()
        _uiState.update { it.copy(activeSquadRoom = room, squadError = null) }
    }

    fun clearActiveSquadRoom() {
        _uiState.update { it.copy(activeSquadRoom = null, squadError = null) }
    }

    fun playActiveSquadRoom(room: SquadRoom) {
        val pack = VibePack.fromId(room.packId)
        val payload = ChallengePayload(
            creatorName = room.hostName,
            pack = pack,
            answers = room.answers,
            customPackTitle = room.customPackTitle,
            customQuestions = room.customQuestions,
            squadRoomId = room.id
        )
        soundEngine.playPop()
        _uiState.update {
            it.copy(
                incomingChallenge = payload,
                incomingSquadRoom = room,
                partnerNameInput = _uiState.value.playerNameInput.ifBlank {
                    _uiState.value.currentUser?.displayName.orEmpty()
                },
                selectedPlayMode = QuizPlayMode.NORMAL,
                isSimulationMode = false,
                nameError = null,
                screen = VibeScreen.PartnerJoin(payload)
            )
        }
    }

    fun openJoinDialog() {
        soundEngine.playPop()
        _uiState.update { it.copy(showJoinDialog = true, joinInput = "", joinError = null) }
    }

    fun closeJoinDialog() {
        _uiState.update { it.copy(showJoinDialog = false, joinError = null) }
    }

    fun onJoinInputChanged(text: String) {
        _uiState.update { it.copy(joinInput = text, joinError = null) }
    }

    fun submitJoinInput() {
        val raw = _uiState.value.joinInput
        val squadId = ChallengeCodec.extractSquadRoomId(raw)
        if (squadId != null) {
            _uiState.update { it.copy(showJoinDialog = false, joinError = null) }
            openSquadRoomById(squadId)
            return
        }

        val payload = ChallengeCodec.decodeFromInput(raw)
        if (payload == null) {
            _uiState.update {
                it.copy(joinError = "الرابط أو الكود غير صالح، تأكد من نسخه بالكامل.")
            }
            return
        }
        soundEngine.playPop()
        _uiState.update {
            it.copy(
                showJoinDialog = false,
                joinError = null,
                partnerNameInput = "",
                nameError = null,
                incomingChallenge = payload,
                incomingSquadRoom = null,
                selectedPlayMode = QuizPlayMode.NORMAL,
                isSimulationMode = false,
                screen = VibeScreen.PartnerJoin(payload)
            )
        }
    }

    fun handleDeepLink(rawUri: String) {
        val squadId = ChallengeCodec.extractSquadRoomId(rawUri)
        if (squadId != null) {
            openSquadRoomById(squadId)
            return
        }
        val payload = ChallengeCodec.decodeFromInput(rawUri) ?: return
        _uiState.update {
            it.copy(
                incomingChallenge = payload,
                incomingSquadRoom = null,
                partnerNameInput = "",
                selectedPlayMode = QuizPlayMode.NORMAL,
                nameError = null,
                isSimulationMode = false,
                screen = VibeScreen.PartnerJoin(payload)
            )
        }
    }

    fun startSimulationAsPartnerB() {
        val shareScreen = _uiState.value.screen as? VibeScreen.ShareReady ?: return
        soundEngine.playPop()
        _uiState.update {
            it.copy(
                incomingChallenge = shareScreen.payload,
                incomingSquadRoom = null,
                partnerNameInput = "",
                selectedPlayMode = QuizPlayMode.NORMAL,
                nameError = null,
                isSimulationMode = true,
                screen = VibeScreen.PartnerJoin(shareScreen.payload)
            )
        }
    }

    fun startPartnerQuiz() {
        val challenge = _uiState.value.incomingChallenge ?: return
        val partnerName = _uiState.value.partnerNameInput.trim()
        if (partnerName.isEmpty()) {
            _uiState.update { it.copy(nameError = "اكتب اسمك كطرف ثاني قبل بدء المقارنة") }
            return
        }
        soundEngine.playPop()
        val qs = if (challenge.customQuestions.isNotEmpty()) {
            challenge.customQuestions
        } else {
            VibePackRepository.getQuestions(challenge.pack)
        }
        _uiState.update {
            it.copy(
                screen = VibeScreen.Quiz,
                selectedPack = challenge.pack,
                questions = qs,
                currentQuestionIndex = 0,
                selectedAnswers = emptyMap(),
                pendingHighlightOptionId = null,
                hadTimeoutInQuiz = false,
                remainingSecondsFloat = 5f,
                nameError = null
            )
        }
        startTimerForCurrentQuestionIfEnabled()
    }

    private fun startTimerForCurrentQuestionIfEnabled() {
        questionTimerJob?.cancel()
        val state = _uiState.value
        if (!state.timedModeEnabled || state.screen !is VibeScreen.Quiz) {
            _uiState.update { it.copy(remainingSecondsFloat = 5f) }
            return
        }
        val targetIndex = state.currentQuestionIndex
        _uiState.update { it.copy(remainingSecondsFloat = 5f) }

        questionTimerJob = viewModelScope.launch {
            var remainingMs = 5000L
            while (remainingMs > 0L && isActive) {
                delay(100L)
                remainingMs -= 100L
                val cur = _uiState.value
                if (cur.screen !is VibeScreen.Quiz || cur.currentQuestionIndex != targetIndex || cur.pendingHighlightOptionId != null) {
                    return@launch
                }
                _uiState.update { it.copy(remainingSecondsFloat = (remainingMs / 1000f).coerceAtLeast(0f)) }
            }
            val latest = _uiState.value
            if (latest.screen is VibeScreen.Quiz && latest.currentQuestionIndex == targetIndex && latest.pendingHighlightOptionId == null) {
                _uiState.update { it.copy(hadTimeoutInQuiz = true) }
                selectOptionInternal(optionId = 0)
            }
        }
    }

    fun selectOption(optionId: Int) {
        selectOptionInternal(optionId)
    }

    private fun selectOptionInternal(optionId: Int) {
        val state = _uiState.value
        if (state.screen !is VibeScreen.Quiz || state.pendingHighlightOptionId != null) return
        questionTimerJob?.cancel()
        val index = state.currentQuestionIndex
        val updatedAnswers = state.selectedAnswers + (index to optionId)

        soundEngine.playPop()
        _uiState.update {
            it.copy(
                selectedAnswers = updatedAnswers,
                pendingHighlightOptionId = optionId
            )
        }

        viewModelScope.launch {
            delay(180L)
            val latest = _uiState.value
            if (latest.screen !is VibeScreen.Quiz) return@launch

            if (index < latest.questions.lastIndex) {
                soundEngine.playTickWhoosh()
                _uiState.update {
                    it.copy(
                        currentQuestionIndex = index + 1,
                        pendingHighlightOptionId = null,
                        remainingSecondsFloat = 5f
                    )
                }
                startTimerForCurrentQuestionIfEnabled()
            } else {
                finishQuiz(updatedAnswers)
            }
        }
    }

    private fun finishQuiz(answersMap: Map<Int, Int>) {
        questionTimerJob?.cancel()
        val state = _uiState.value
        val orderedAnswers = state.questions.indices.map { idx -> answersMap[idx] ?: 0 }
        val challenge = state.incomingChallenge
        val currentStats = state.stats
        val activeWeekId = state.weeklyCountdown.weekId

        soundEngine.playCelebrationChord()

        if (challenge == null) {
            val customPack = if (state.selectedPack == VibePack.CUSTOM) state.selectedCustomPack else null
            val payload = ChallengePayload(
                creatorName = state.playerNameInput.trim(),
                pack = state.selectedPack,
                answers = orderedAnswers,
                customPackTitle = customPack?.title,
                customPackEmoji = customPack?.emoji,
                customQuestions = customPack?.questions.orEmpty()
            )

            val reward = computeAndPersistReward(
                currentStats = currentStats,
                isComparison = false,
                compatibilityPercent = 0,
                isWeeklyPack = state.selectedPack == VibePack.WEEKLY_CHALLENGE,
                activeWeekId = activeWeekId,
                playMode = QuizPlayMode.NORMAL,
                earnedSpeedBonus = state.timedModeEnabled && !state.hadTimeoutInQuiz,
                historyEntry = null,
                orderedAnswers = orderedAnswers
            )

            _uiState.update {
                it.copy(
                    pendingHighlightOptionId = null,
                    screen = VibeScreen.ShareReady(
                        payload = payload,
                        shareUrl = ChallengeCodec.buildShareUrl(payload),
                        shareCode = ChallengeCodec.encodeToken(payload),
                        rewardSummary = reward
                    )
                )
            }
        } else {
            val result = ChallengeCodec.calculateResult(
                payload = challenge,
                playerBName = state.partnerNameInput.trim(),
                playerBAnswers = orderedAnswers,
                playMode = state.selectedPlayMode
            )

            val historyItem = MatchHistoryEntry(
                id = "${System.currentTimeMillis()}",
                playerAName = result.playerAName,
                playerBName = result.playerBName,
                pack = result.pack,
                percentage = result.percentage,
                chemistryTitle = result.chemistryTitle,
                timestampMs = System.currentTimeMillis()
            )

            val reward = computeAndPersistReward(
                currentStats = currentStats,
                isComparison = true,
                compatibilityPercent = result.percentage,
                isWeeklyPack = challenge.pack == VibePack.WEEKLY_CHALLENGE,
                activeWeekId = activeWeekId,
                playMode = state.selectedPlayMode,
                earnedSpeedBonus = state.timedModeEnabled && !state.hadTimeoutInQuiz,
                historyEntry = historyItem,
                orderedAnswers = orderedAnswers
            )

            val squadRoom = state.incomingSquadRoom
            if (squadRoom != null && Firebase.auth.currentUser != null) {
                viewModelScope.launch {
                    cloudRepo.submitSquadAttempt(
                        room = squadRoom,
                        participantName = result.playerBName,
                        avatarId = state.stats.selectedAvatarId,
                        answers = orderedAnswers,
                        result = result
                    ).onSuccess { updated ->
                        _uiState.update { it.copy(activeSquadRoom = updated) }
                    }
                }
            }

            _uiState.update {
                it.copy(
                    pendingHighlightOptionId = null,
                    vipPreviewUnlocked = false,
                    aiVipState = AiVipState.Idle,
                    screen = VibeScreen.Result(result = result, rewardSummary = reward)
                )
            }
        }
    }

    private fun computeAndPersistReward(
        currentStats: PlayerStatsSnapshot,
        isComparison: Boolean,
        compatibilityPercent: Int,
        isWeeklyPack: Boolean,
        activeWeekId: String,
        playMode: QuizPlayMode,
        earnedSpeedBonus: Boolean,
        historyEntry: MatchHistoryEntry?,
        orderedAnswers: List<Int>
    ): PointsRewardSummary {
        var addedPoints = 0
        val lines = mutableListOf<String>()
        val candidateBadges = mutableSetOf<VibeBadge>()

        addedPoints += 50
        lines += "+50 نقطة لإكمال الاختبار"
        candidateBadges += VibeBadge.ICE_BREAKER

        if (isComparison) {
            addedPoints += 100
            lines += "+100 نقطة لإتمام مقارنة مع طرف آخر"
            candidateBadges += VibeBadge.FIRST_COMPARISON

            if (compatibilityPercent >= 80) {
                addedPoints += 75
                lines += "+75 نقطة مكافأة انسجام عالي (80%+)"
                candidateBadges += VibeBadge.HIGH_HARMONY
            }

            if (playMode == QuizPlayMode.GUESS_CREATOR && compatibilityPercent >= 70) {
                addedPoints += 40
                lines += "+40 نقطة لإتقان التحدي العكسي (70%+)"
                candidateBadges += VibeBadge.MIND_READER
            }
        }

        if (earnedSpeedBonus) {
            addedPoints += 30
            lines += "+30 نقطة لإتمام تحدي الـ 5 ثواني ⚡"
            candidateBadges += VibeBadge.SPEED_DEMON
        }

        val awardWeekly = isWeeklyPack && currentStats.completedWeeklyId != activeWeekId
        if (awardWeekly) {
            addedPoints += 120
            lines += "+120 نقطة لإنجاز تحدي الأسبوع"
            candidateBadges += VibeBadge.WEEKLY_CHAMPION
        }

        val totalCompletedAfter = currentStats.quizzesCompleted + 1
        if (totalCompletedAfter >= 3) {
            candidateBadges += VibeBadge.PACK_EXPLORER
        }

        val newlyUnlocked = candidateBadges.filter { it.id !in currentStats.unlockedBadgeIds }

        viewModelScope.launch {
            prefsRepo.recordProgress(
                addedPoints = addedPoints,
                newBadgeIds = candidateBadges.map { it.id }.toSet(),
                incrementQuizCount = true,
                incrementComparisonCount = isComparison,
                completedWeeklyId = if (awardWeekly) activeWeekId else null,
                historyEntry = historyEntry,
                answersForTraits = orderedAnswers
            )
            syncToCloudIfSignedIn()
        }

        return PointsRewardSummary(
            addedPoints = addedPoints,
            breakdownLines = lines,
            newlyUnlockedBadges = newlyUnlocked
        )
    }

    fun requestAiVipAnalysis(result: CompatibilityResult) {
        val currentAi = _uiState.value.aiVipState
        if (currentAi is AiVipState.Loading || currentAi is AiVipState.Streaming) return

        soundEngine.playPop()
        _uiState.update { it.copy(aiVipState = AiVipState.Loading) }

        viewModelScope.launch {
            try {
                val report = aiRepo.generateVipAnalysis(result) { chars ->
                    _uiState.update { it.copy(aiVipState = AiVipState.Streaming(chars)) }
                }
                soundEngine.playCelebrationChord()
                _uiState.update {
                    it.copy(
                        vipPreviewUnlocked = true,
                        aiVipState = AiVipState.Success(report)
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("VibeVM", "AI VIP generation timed out", e)
                _uiState.update {
                    it.copy(aiVipState = AiVipState.Error("استغرق التحليل وقتاً أطول من المعتاد. حاول مرة أخرى."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("VibeVM", "AI VIP generation failed", e)
                _uiState.update {
                    it.copy(
                        aiVipState = AiVipState.Error(
                            e.localizedMessage ?: "تعذر إنشاء تحليل الذكاء الاصطناعي حالياً."
                        )
                    )
                }
            }
        }
    }

    fun goToPreviousQuestion() {
        val state = _uiState.value
        if (state.screen !is VibeScreen.Quiz || state.currentQuestionIndex <= 0) return
        questionTimerJob?.cancel()
        soundEngine.playTickWhoosh()
        _uiState.update {
            it.copy(
                currentQuestionIndex = state.currentQuestionIndex - 1,
                pendingHighlightOptionId = null,
                remainingSecondsFloat = 5f
            )
        }
        startTimerForCurrentQuestionIfEnabled()
    }

    fun navigateBack() {
        questionTimerJob?.cancel()
        val state = _uiState.value
        when (val screen = state.screen) {
            is VibeScreen.Start -> Unit
            is VibeScreen.Home -> {
                if (state.activeTab != MainTab.HOME) {
                    _uiState.update { it.copy(activeTab = MainTab.HOME) }
                } else {
                    _uiState.update { it.copy(screen = VibeScreen.Start) }
                }
            }
            is VibeScreen.PartnerJoin -> {
                if (state.isSimulationMode) {
                    val payload = screen.challenge
                    _uiState.update {
                        it.copy(
                            isSimulationMode = false,
                            screen = VibeScreen.ShareReady(
                                payload = payload,
                                shareUrl = ChallengeCodec.buildShareUrl(payload),
                                shareCode = ChallengeCodec.encodeToken(payload),
                                rewardSummary = PointsRewardSummary()
                            )
                        )
                    }
                } else if (state.incomingSquadRoom != null) {
                    _uiState.update { it.copy(screen = VibeScreen.Squad) }
                } else {
                    resetToHome()
                }
            }
            is VibeScreen.Quiz -> {
                if (state.currentQuestionIndex > 0) {
                    goToPreviousQuestion()
                } else if (state.incomingChallenge != null) {
                    _uiState.update {
                        it.copy(screen = VibeScreen.PartnerJoin(state.incomingChallenge))
                    }
                } else {
                    _uiState.update { it.copy(screen = VibeScreen.Home) }
                }
            }
            is VibeScreen.ShareReady -> resetToHome()
            is VibeScreen.Result -> resetToHome()
            is VibeScreen.CustomPackBuilder -> _uiState.update { it.copy(screen = VibeScreen.Home, activeTab = MainTab.PACKS) }
            is VibeScreen.Squad -> _uiState.update { it.copy(screen = VibeScreen.Home, activeTab = MainTab.HOME) }
        }
    }

    fun openVipModal() {
        soundEngine.playPop()
        _uiState.update { it.copy(showVipModal = true) }
    }

    fun dismissVipModal() {
        _uiState.update { it.copy(showVipModal = false) }
    }

    fun toggleVipPreview() {
        soundEngine.playPop()
        _uiState.update { it.copy(vipPreviewUnlocked = !it.vipPreviewUnlocked) }
    }

    fun openStatsModal() {
        soundEngine.playPop()
        _uiState.update { it.copy(showStatsModal = true) }
    }

    fun dismissStatsModal() {
        _uiState.update { it.copy(showStatsModal = false) }
    }

    fun resetPlayerStats() {
        soundEngine.playTickWhoosh()
        viewModelScope.launch {
            prefsRepo.resetStats()
            syncToCloudIfSignedIn()
        }
    }

    fun setExportingPng(exporting: Boolean) {
        _uiState.update { it.copy(isExportingPng = exporting) }
    }

    fun resetToHome() {
        questionTimerJob?.cancel()
        val current = _uiState.value
        val fallbackPack = if (current.selectedPack.showInStandardSelector) {
            current.selectedPack
        } else {
            VibePack.FRIENDS
        }
        val qs = if (fallbackPack == VibePack.CUSTOM && current.selectedCustomPack != null) {
            current.selectedCustomPack.questions
        } else {
            VibePackRepository.getQuestions(fallbackPack)
        }
        _uiState.update {
            it.copy(
                screen = VibeScreen.Home,
                activeTab = MainTab.HOME,
                selectedPack = fallbackPack,
                questions = qs,
                currentQuestionIndex = 0,
                selectedAnswers = emptyMap(),
                pendingHighlightOptionId = null,
                incomingChallenge = null,
                incomingSquadRoom = null,
                isSimulationMode = false,
                selectedPlayMode = QuizPlayMode.NORMAL,
                partnerNameInput = "",
                nameError = null,
                showVipModal = false,
                vipPreviewUnlocked = false,
                aiVipState = AiVipState.Idle
            )
        }
    }
}
