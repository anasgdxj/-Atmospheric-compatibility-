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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.firebase.configureAppCheck
import com.example.ui.components.JoinChallengeDialog
import com.example.ui.screens.CustomPackBuilderScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PartnerJoinScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.ShareReadyScreen
import com.example.ui.screens.SquadScreen
import com.example.ui.screens.StartScreen
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.TextLight
import com.example.ui.theme.VibeMatchTheme
import com.example.ui.theme.VioletPrimary
import com.example.util.VibeCardExporter
import com.example.util.rememberReducedMotion
import com.example.viewmodel.VibeMatchViewModel
import com.example.viewmodel.VibeScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: VibeMatchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI, ViewModel, or Firebase calls.
        configureAppCheck(this, intent)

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

                LaunchedEffect(Unit) {
                    // Let initial SurfaceSyncGroup frame transaction complete before CredentialManager IPC.
                    withFrameNanos { }
                    delay(350L)
                    viewModel.attemptStartupAutoSignIn(this@MainActivity)
                }

                Scaffold(
                    containerColor = MidnightDeep,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp)
                        ) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = VioletPrimary,
                                contentColor = TextLight
                            )
                        }
                    }
                ) { _ ->
                    Box(modifier = Modifier.fillMaxSize()) {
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
                                is VibeScreen.Start -> {
                                    StartScreen(
                                        stats = uiState.stats,
                                        onEnterApp = viewModel::enterAppFromStart,
                                        onOpenJoinDialog = viewModel::openJoinDialog,
                                        onToggleMute = viewModel::toggleSoundMute
                                    )
                                }

                                is VibeScreen.Home -> {
                                    HomeScreen(
                                        activeTab = uiState.activeTab,
                                        playerName = uiState.playerNameInput,
                                        nameError = uiState.nameError,
                                        selectedPack = uiState.selectedPack,
                                        selectedCustomPack = uiState.selectedCustomPack,
                                        timedModeEnabled = uiState.timedModeEnabled,
                                        stats = uiState.stats,
                                        weeklyCountdown = uiState.weeklyCountdown,
                                        showJoinDialog = uiState.showJoinDialog,
                                        joinInput = uiState.joinInput,
                                        joinError = uiState.joinError,
                                        currentUser = uiState.currentUser,
                                        isSigningIn = uiState.isSigningIn,
                                        authError = uiState.authError,
                                        cloudSyncMessage = uiState.cloudSyncMessage,
                                        onSelectTab = viewModel::selectMainTab,
                                        onNameChanged = viewModel::onCreatorNameChanged,
                                        onSelectAvatar = viewModel::selectAvatar,
                                        onSelectPack = viewModel::onSelectPack,
                                        onSelectCustomPack = viewModel::selectCustomPack,
                                        onDeleteCustomPack = viewModel::deleteCustomPack,
                                        onOpenCustomPackBuilder = viewModel::openCustomPackBuilder,
                                        onOpenSquad = viewModel::openSquadScreen,
                                        onToggleTimedMode = viewModel::toggleTimedMode,
                                        onPickRandomPack = viewModel::pickRandomPack,
                                        onStartChallenge = viewModel::startCreatorQuiz,
                                        onStartWeeklyChallenge = viewModel::startWeeklyChallenge,
                                        onRevisitStart = viewModel::openStartScreen,
                                        onToggleMute = viewModel::toggleSoundMute,
                                        onResetStats = viewModel::resetPlayerStats,
                                        onGoogleSignIn = { viewModel.signInWithGoogle(this@MainActivity) },
                                        onGoogleSignOut = { viewModel.signOutGoogle(this@MainActivity) },
                                        onSyncCloudNow = viewModel::syncToCloudIfSignedIn,
                                        onOpenJoinDialog = viewModel::openJoinDialog,
                                        onDismissJoinDialog = viewModel::closeJoinDialog,
                                        onJoinInputChanged = viewModel::onJoinInputChanged,
                                        onSubmitJoinInput = viewModel::submitJoinInput
                                    )
                                }

                                is VibeScreen.CustomPackBuilder -> {
                                    CustomPackBuilderScreen(
                                        hasCreatorName = uiState.playerNameInput.isNotBlank(),
                                        onSavePack = viewModel::saveCustomPack,
                                        onBack = viewModel::navigateBack
                                    )
                                }

                                is VibeScreen.Squad -> {
                                    SquadScreen(
                                        currentUser = uiState.currentUser,
                                        isSigningIn = uiState.isSigningIn,
                                        authError = uiState.authError,
                                        squadRooms = uiState.squadRooms,
                                        activeRoom = uiState.activeSquadRoom,
                                        isSquadLoading = uiState.isSquadLoading,
                                        squadError = uiState.squadError,
                                        onGoogleSignIn = { viewModel.signInWithGoogle(this@MainActivity) },
                                        onJoinRoomByCode = viewModel::openSquadRoomById,
                                        onSelectRoom = viewModel::selectSquadRoom,
                                        onPlayRoom = viewModel::playActiveSquadRoom,
                                        onCopyInvite = { url ->
                                            copyToClipboard(url)
                                            viewModel.soundEngine.playCopyChime()
                                            scope.launch {
                                                snackbarHostState.showSnackbar("تم نسخ رابط غرفة الشلة بنجاح!")
                                            }
                                        },
                                        onShareInvite = { room, url ->
                                            viewModel.soundEngine.playPop()
                                            shareSquadInviteText(room.title, room.id, url)
                                        },
                                        onStartNewQuizForSquad = viewModel::resetToHome,
                                        onBack = viewModel::navigateBack
                                    )
                                }

                                is VibeScreen.PartnerJoin -> {
                                    PartnerJoinScreen(
                                        challenge = currentScreen.challenge,
                                        partnerName = uiState.partnerNameInput,
                                        nameError = uiState.nameError,
                                        isSimulationMode = uiState.isSimulationMode,
                                        selectedPlayMode = uiState.selectedPlayMode,
                                        onSelectPlayMode = viewModel::setPartnerPlayMode,
                                        onPartnerNameChanged = viewModel::onPartnerNameChanged,
                                        onStartPartnerQuiz = viewModel::startPartnerQuiz,
                                        onBack = viewModel::navigateBack
                                    )
                                }

                                is VibeScreen.Quiz -> {
                                    val customTitle = uiState.incomingChallenge?.customPackTitle
                                        ?: uiState.selectedCustomPack?.title
                                    QuizScreen(
                                        pack = uiState.selectedPack,
                                        customPackTitle = customTitle,
                                        questions = uiState.questions,
                                        currentIndex = uiState.currentQuestionIndex,
                                        selectedOptionId = uiState.selectedAnswers[uiState.currentQuestionIndex],
                                        pendingHighlightOptionId = uiState.pendingHighlightOptionId,
                                        partnerChallengeCreator = uiState.incomingChallenge?.creatorName,
                                        playMode = uiState.selectedPlayMode,
                                        timedModeEnabled = uiState.timedModeEnabled,
                                        remainingSecondsFloat = uiState.remainingSecondsFloat,
                                        isMuted = uiState.stats.isMuted,
                                        onToggleMute = viewModel::toggleSoundMute,
                                        onSelectOption = viewModel::selectOption,
                                        onPreviousQuestion = viewModel::goToPreviousQuestion,
                                        onNavigateBack = viewModel::navigateBack
                                    )
                                }

                                is VibeScreen.ShareReady -> {
                                    val packTitle = currentScreen.payload.customPackTitle?.takeIf { it.isNotBlank() }
                                        ?: currentScreen.payload.pack.titleAr
                                    ShareReadyScreen(
                                        payload = currentScreen.payload,
                                        shareUrl = currentScreen.shareUrl,
                                        shareCode = currentScreen.shareCode,
                                        rewardSummary = currentScreen.rewardSummary,
                                        stats = uiState.stats,
                                        isSquadLoading = uiState.isSquadLoading,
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
                                                packTitle = packTitle,
                                                qCount = currentScreen.payload.answers.size,
                                                url = url
                                            )
                                        },
                                        onConvertToSquad = viewModel::convertShareReadyToSquad,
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
                                        aiVipState = uiState.aiVipState,
                                        selectedCardTheme = uiState.selectedCardTheme,
                                        selectedSticker = uiState.selectedSticker,
                                        activeSquadRoom = uiState.activeSquadRoom,
                                        showStatsModal = uiState.showStatsModal,
                                        isExportingPng = uiState.isExportingPng,
                                        onToggleMute = viewModel::toggleSoundMute,
                                        onOpenStatsModal = viewModel::openStatsModal,
                                        onDismissStatsModal = viewModel::dismissStatsModal,
                                        onResetStats = viewModel::resetPlayerStats,
                                        onOpenVipModal = viewModel::openVipModal,
                                        onDismissVipModal = viewModel::dismissVipModal,
                                        onGenerateAiVip = { viewModel.requestAiVipAnalysis(currentScreen.result) },
                                        onSelectCardTheme = viewModel::selectCardTheme,
                                        onSelectSticker = viewModel::selectCardSticker,
                                        onOpenSquadLeaderboard = viewModel::openSquadScreen,
                                        onDownloadPng = {
                                            viewModel.soundEngine.playPop()
                                            viewModel.setExportingPng(true)
                                            scope.launch {
                                                val outcome = VibeCardExporter.saveCardPng(
                                                    context = this@MainActivity,
                                                    result = currentScreen.result,
                                                    themeStyle = uiState.selectedCardTheme,
                                                    sticker = uiState.selectedSticker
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
                                                    context = this@MainActivity,
                                                    result = currentScreen.result,
                                                    themeStyle = uiState.selectedCardTheme,
                                                    sticker = uiState.selectedSticker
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

                        if (uiState.screen is VibeScreen.Start && uiState.showJoinDialog) {
                            JoinChallengeDialog(
                                joinInput = uiState.joinInput,
                                joinError = uiState.joinError,
                                onJoinInputChanged = viewModel::onJoinInputChanged,
                                onSubmit = viewModel::submitJoinInput,
                                onDismiss = viewModel::closeJoinDialog
                            )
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

    private fun shareChallengeText(creatorName: String, packTitle: String, qCount: Int, url: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "⚡ تحدي جديد في تطابق الأجواء | Vibe Match!\n" +
                    "أنا $creatorName وأتحداك في باقة «$packTitle» ($qCount أسئلة).\n" +
                    "تتوقع كم نسبة التوافق بيننا؟ افتح الرابط وجاوب الآن:\n$url"
            )
        }
        startActivity(Intent.createChooser(shareIntent, "مشاركة رابط التحدي"))
    }

    private fun shareSquadInviteText(roomTitle: String, roomId: String, url: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "👥 تعال شارك معنا في غرفة الشلة «$roomTitle» على تطابق الأجواء!\n" +
                    "كود الغرفة: $roomId\n" +
                    "افتح الرابط أو الصق الكود لتدخل لوحة الترتيب المباشرة:\n$url"
            )
        }
        startActivity(Intent.createChooser(shareIntent, "مشاركة دعوة الشلة"))
    }
}
