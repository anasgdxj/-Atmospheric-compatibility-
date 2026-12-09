package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChallengeCodec
import com.example.data.PlayerStatsSnapshot
import com.example.data.VibePackRepository
import com.example.data.VibePreferencesRepository
import com.example.model.ChallengePayload
import com.example.model.CompatibilityResult
import com.example.model.PointsRewardSummary
import com.example.model.VibeBadge
import com.example.model.VibePack
import com.example.model.VibeQuestion
import com.example.util.VibeSoundEngine
import com.example.util.WeeklyChallengeTimer
import com.example.util.WeeklyCountdown
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class MainTab(val titleAr: String) {
    HOME("الرئيسية"),
    PACKS("الباقات"),
    WEEKLY("الأسبوعي"),
    BADGES("إنجازاتي")
}

sealed interface VibeScreen {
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
}

data class VibeUiState(
    val screen: VibeScreen = VibeScreen.Home,
    val activeTab: MainTab = MainTab.HOME,
    val playerNameInput: String = "",
    val partnerNameInput: String = "",
    val nameError: String? = null,
    val selectedPack: VibePack = VibePack.FRIENDS,
    val questions: List<VibeQuestion> = VibePackRepository.getQuestions(VibePack.FRIENDS),
    val currentQuestionIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val pendingHighlightOptionId: Int? = null,
    val incomingChallenge: ChallengePayload? = null,
    val isSimulationMode: Boolean = false,
    val showJoinDialog: Boolean = false,
    val joinInput: String = "",
    val joinError: String? = null,
    val showVipModal: Boolean = false,
    val vipPreviewUnlocked: Boolean = false,
    val showStatsModal: Boolean = false,
    val isExportingPng: Boolean = false,
    val stats: PlayerStatsSnapshot = PlayerStatsSnapshot(),
    val weeklyCountdown: WeeklyCountdown = WeeklyChallengeTimer.currentCountdown()
)

class VibeMatchViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = VibePreferencesRepository(application.applicationContext)
    val soundEngine = VibeSoundEngine()

    private val _uiState = MutableStateFlow(VibeUiState())
    val uiState: StateFlow<VibeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefsRepo.statsFlow.collect { snapshot ->
                soundEngine.isMuted = snapshot.isMuted
                _uiState.update { it.copy(stats = snapshot) }
            }
        }
        viewModelScope.launch {
            while (isActive) {
                _uiState.update { it.copy(weeklyCountdown = WeeklyChallengeTimer.currentCountdown()) }
                delay(1000L)
            }
        }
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
                questions = VibePackRepository.getQuestions(pack)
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
                    activeTab = MainTab.HOME,
                    nameError = "اكتب اسمك أو لقبك أولاً لنبدأ التحدي"
                )
            }
            return
        }
        soundEngine.playPop()
        val pack = _uiState.value.selectedPack
        _uiState.update {
            it.copy(
                screen = VibeScreen.Quiz,
                questions = VibePackRepository.getQuestions(pack),
                currentQuestionIndex = 0,
                selectedAnswers = emptyMap(),
                pendingHighlightOptionId = null,
                incomingChallenge = null,
                isSimulationMode = false,
                nameError = null
            )
        }
    }

    fun startWeeklyChallenge() {
        soundEngine.playPop()
        val effectiveName = _uiState.value.playerNameInput.trim().ifEmpty { "متحدي الأسبوع" }
        _uiState.update {
            it.copy(
                playerNameInput = effectiveName,
                selectedPack = VibePack.WEEKLY_CHALLENGE,
                questions = VibePackRepository.getQuestions(VibePack.WEEKLY_CHALLENGE),
                currentQuestionIndex = 0,
                selectedAnswers = emptyMap(),
                pendingHighlightOptionId = null,
                incomingChallenge = null,
                isSimulationMode = false,
                nameError = null,
                screen = VibeScreen.Quiz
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
                isSimulationMode = false,
                screen = VibeScreen.PartnerJoin(payload)
            )
        }
    }

    fun handleDeepLink(rawUri: String) {
        val payload = ChallengeCodec.decodeFromInput(rawUri) ?: return
        _uiState.update {
            it.copy(
                incomingChallenge = payload,
                partnerNameInput = "",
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
                partnerNameInput = "",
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
        _uiState.update {
            it.copy(
                screen = VibeScreen.Quiz,
                selectedPack = challenge.pack,
                questions = VibePackRepository.getQuestions(challenge.pack),
                currentQuestionIndex = 0,
                selectedAnswers = emptyMap(),
                pendingHighlightOptionId = null,
                nameError = null
            )
        }
    }

    fun selectOption(optionId: Int) {
        val state = _uiState.value
        if (state.screen !is VibeScreen.Quiz || state.pendingHighlightOptionId != null) return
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
            delay(200L)
            val latest = _uiState.value
            if (latest.screen !is VibeScreen.Quiz) return@launch

            if (index < latest.questions.lastIndex) {
                soundEngine.playTickWhoosh()
                _uiState.update {
                    it.copy(
                        currentQuestionIndex = index + 1,
                        pendingHighlightOptionId = null
                    )
                }
            } else {
                finishQuiz(updatedAnswers)
            }
        }
    }

    private fun finishQuiz(answersMap: Map<Int, Int>) {
        val state = _uiState.value
        val orderedAnswers = state.questions.indices.map { idx -> answersMap[idx] ?: 0 }
        val challenge = state.incomingChallenge
        val currentStats = state.stats
        val activeWeekId = state.weeklyCountdown.weekId

        soundEngine.playCelebrationChord()

        if (challenge == null) {
            val payload = ChallengePayload(
                creatorName = state.playerNameInput.trim(),
                pack = state.selectedPack,
                answers = orderedAnswers
            )

            val reward = computeAndPersistReward(
                currentStats = currentStats,
                isComparison = false,
                compatibilityPercent = 0,
                isWeeklyPack = state.selectedPack == VibePack.WEEKLY_CHALLENGE,
                activeWeekId = activeWeekId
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
                playerBAnswers = orderedAnswers
            )

            val reward = computeAndPersistReward(
                currentStats = currentStats,
                isComparison = true,
                compatibilityPercent = result.percentage,
                isWeeklyPack = challenge.pack == VibePack.WEEKLY_CHALLENGE,
                activeWeekId = activeWeekId
            )

            _uiState.update {
                it.copy(
                    pendingHighlightOptionId = null,
                    vipPreviewUnlocked = false,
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
        activeWeekId: String
    ): PointsRewardSummary {
        var addedPoints = 0
        val lines = mutableListOf<String>()
        val candidateBadges = mutableSetOf<VibeBadge>()

        // +50 pts for completing a 10-question quiz
        addedPoints += 50
        lines += "+50 نقطة لإكمال اختبار الـ 10 أسئلة"
        candidateBadges += VibeBadge.ICE_BREAKER

        if (isComparison) {
            // +100 pts for completing a full comparison
            addedPoints += 100
            lines += "+100 نقطة لإتمام مقارنة مع طرف آخر"
            candidateBadges += VibeBadge.FIRST_COMPARISON

            // +75 bonus pts if compatibility >= 80%
            if (compatibilityPercent >= 80) {
                addedPoints += 75
                lines += "+75 نقطة مكافأة انسجام عالي (80%+)"
                candidateBadges += VibeBadge.HIGH_HARMONY
            }
        }

        // +120 pts for completing the Weekly Challenge (awarded once per weekId)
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
                completedWeeklyId = if (awardWeekly) activeWeekId else null
            )
        }

        return PointsRewardSummary(
            addedPoints = addedPoints,
            breakdownLines = lines,
            newlyUnlockedBadges = newlyUnlocked
        )
    }

    fun goToPreviousQuestion() {
        val state = _uiState.value
        if (state.screen !is VibeScreen.Quiz || state.currentQuestionIndex <= 0) return
        soundEngine.playTickWhoosh()
        _uiState.update {
            it.copy(
                currentQuestionIndex = state.currentQuestionIndex - 1,
                pendingHighlightOptionId = null
            )
        }
    }

    fun navigateBack() {
        val state = _uiState.value
        when (val screen = state.screen) {
            is VibeScreen.Home -> Unit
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
        }
    }

    fun setExportingPng(exporting: Boolean) {
        _uiState.update { it.copy(isExportingPng = exporting) }
    }

    fun resetToHome() {
        val current = _uiState.value
        val fallbackPack = if (current.selectedPack.showInStandardSelector) {
            current.selectedPack
        } else {
            VibePack.FRIENDS
        }
        _uiState.update {
            it.copy(
                screen = VibeScreen.Home,
                selectedPack = fallbackPack,
                questions = VibePackRepository.getQuestions(fallbackPack),
                currentQuestionIndex = 0,
                selectedAnswers = emptyMap(),
                pendingHighlightOptionId = null,
                incomingChallenge = null,
                isSimulationMode = false,
                partnerNameInput = "",
                nameError = null,
                showVipModal = false,
                vipPreviewUnlocked = false
            )
        }
    }
}
