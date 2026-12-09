package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PartnerJoinScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.ShareReadyScreen
import com.example.ui.theme.EmeraldVibrant
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.VibeMatchTheme
import com.example.ui.theme.WarmOffWhite
import com.example.util.VibeCardExporter
import com.example.util.rememberReducedMotion
import com.example.viewmodel.VibeMatchViewModel
import com.example.viewmodel.VibeScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: VibeMatchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        handleIncomingIntent(intent)

        setContent {
            VibeMatchTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                val reducedMotion = rememberReducedMotion()

                Scaffold(
                    containerColor = ForestDeep,
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp)
                        ) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = EmeraldVibrant,
                                contentColor = WarmOffWhite
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding().coerceAtMost(0.dp))
                    ) {
                        AnimatedContent(
                            targetState = uiState.screen,
                            transitionSpec = {
                                if (reducedMotion) {
                                    EnterTransition.None togetherWith ExitTransition.None
                                } else {
                                    fadeIn(animationSpec = tween(220)) togetherWith
                                        fadeOut(animationSpec = tween(180))
                                }
                            },
                            label = "screen_router"
                        ) { currentScreen ->
                            when (currentScreen) {
                                is VibeScreen.Home -> {
                                    HomeScreen(
                                        activeTab = uiState.activeTab,
                                        playerName = uiState.playerNameInput,
                                        nameError = uiState.nameError,
                                        selectedPack = uiState.selectedPack,
                                        stats = uiState.stats,
                                        weeklyCountdown = uiState.weeklyCountdown,
                                        showJoinDialog = uiState.showJoinDialog,
                                        joinInput = uiState.joinInput,
                                        joinError = uiState.joinError,
                                        onSelectTab = viewModel::selectMainTab,
                                        onNameChanged = viewModel::onCreatorNameChanged,
                                        onSelectPack = viewModel::onSelectPack,
                                        onStartChallenge = viewModel::startCreatorQuiz,
                                        onStartWeeklyChallenge = viewModel::startWeeklyChallenge,
                                        onToggleMute = viewModel::toggleSoundMute,
                                        onResetStats = viewModel::resetPlayerStats,
                                        onOpenJoinDialog = viewModel::openJoinDialog,
                                        onDismissJoinDialog = viewModel::closeJoinDialog,
                                        onJoinInputChanged = viewModel::onJoinInputChanged,
                                        onSubmitJoinInput = viewModel::submitJoinInput
                                    )
                                }

                                is VibeScreen.PartnerJoin -> {
                                    PartnerJoinScreen(
                                        challenge = currentScreen.challenge,
                                        partnerName = uiState.partnerNameInput,
                                        nameError = uiState.nameError,
                                        isSimulationMode = uiState.isSimulationMode,
                                        onPartnerNameChanged = viewModel::onPartnerNameChanged,
                                        onStartPartnerQuiz = viewModel::startPartnerQuiz,
                                        onBack = viewModel::navigateBack
                                    )
                                }

                                is VibeScreen.Quiz -> {
                                    QuizScreen(
                                        pack = uiState.selectedPack,
                                        questions = uiState.questions,
                                        currentIndex = uiState.currentQuestionIndex,
                                        selectedOptionId = uiState.selectedAnswers[uiState.currentQuestionIndex],
                                        pendingHighlightOptionId = uiState.pendingHighlightOptionId,
                                        partnerChallengeCreator = uiState.incomingChallenge?.creatorName,
                                        isMuted = uiState.stats.isMuted,
                                        onToggleMute = viewModel::toggleSoundMute,
                                        onSelectOption = viewModel::selectOption,
                                        onPreviousQuestion = viewModel::goToPreviousQuestion,
                                        onNavigateBack = viewModel::navigateBack
                                    )
                                }

                                is VibeScreen.ShareReady -> {
                                    ShareReadyScreen(
                                        payload = currentScreen.payload,
                                        shareUrl = currentScreen.shareUrl,
                                        shareCode = currentScreen.shareCode,
                                        rewardSummary = currentScreen.rewardSummary,
                                        stats = uiState.stats,
                                        onToggleMute = viewModel::toggleSoundMute,
                                        onCopyLink = { url ->
                                            copyToClipboard(url)
                                            viewModel.soundEngine.playCopyChime()
                                            scope.launch {
                                                snackbarHostState.showSnackbar("تم نسخ رابط التحدي بنجاح!")
                                            }
                                        },
                                        onShareChallenge = { url ->
                                            viewModel.soundEngine.playPop()
                                            shareChallengeText(
                                                creatorName = currentScreen.payload.creatorName,
                                                packTitle = currentScreen.payload.pack.titleAr,
                                                url = url
                                            )
                                        },
                                        onSimulatePartnerB = viewModel::startSimulationAsPartnerB,
                                        onResetHome = viewModel::resetToHome
                                    )
                                }

                                is VibeScreen.Result -> {
                                    ResultScreen(
                                        result = currentScreen.result,
                                        rewardSummary = currentScreen.rewardSummary,
                                        stats = uiState.stats,
                                        showVipModal = uiState.showVipModal,
                                        vipPreviewUnlocked = uiState.vipPreviewUnlocked,
                                        showStatsModal = uiState.showStatsModal,
                                        isExportingPng = uiState.isExportingPng,
                                        onToggleMute = viewModel::toggleSoundMute,
                                        onOpenStatsModal = viewModel::openStatsModal,
                                        onDismissStatsModal = viewModel::dismissStatsModal,
                                        onResetStats = viewModel::resetPlayerStats,
                                        onOpenVipModal = viewModel::openVipModal,
                                        onDismissVipModal = viewModel::dismissVipModal,
                                        onToggleVipPreview = viewModel::toggleVipPreview,
                                        onDownloadPng = {
                                            viewModel.soundEngine.playPop()
                                            viewModel.setExportingPng(true)
                                            scope.launch {
                                                val outcome = VibeCardExporter.saveCardPng(
                                                    this@MainActivity,
                                                    currentScreen.result
                                                )
                                                viewModel.setExportingPng(false)
                                                val msg = outcome.getOrElse {
                                                    "تعذر حفظ الصورة: ${it.localizedMessage ?: "خطأ غير متوقع"}"
                                                }
                                                snackbarHostState.showSnackbar(msg)
                                            }
                                        },
                                        onSharePng = {
                                            viewModel.soundEngine.playPop()
                                            viewModel.setExportingPng(true)
                                            scope.launch {
                                                val uriOutcome = VibeCardExporter.createShareablePngUri(
                                                    this@MainActivity,
                                                    currentScreen.result
                                                )
                                                viewModel.setExportingPng(false)
                                                uriOutcome.onSuccess { uri ->
                                                    VibeCardExporter.launchShareImageIntent(
                                                        this@MainActivity,
                                                        uri,
                                                        currentScreen.result
                                                    )
                                                }.onFailure {
                                                    snackbarHostState.showSnackbar("تعذر تجهيز البطاقة للمشاركة")
                                                }
                                            }
                                        },
                                        onPlayAgain = viewModel::resetToHome
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        val dataUri = intent?.dataString ?: return
        viewModel.handleDeepLink(dataUri)
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Vibe Match Link", text))
    }

    private fun shareChallengeText(creatorName: String, packTitle: String, url: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "أنا $creatorName وأتحداك في باقة «$packTitle» على تطبيق تطابق الأجواء!\nافتح الرابط واكتشف نسبة التوافق بيننا:\n$url"
            )
        }
        startActivity(Intent.createChooser(shareIntent, "مشاركة رابط التحدي"))
    }
}
