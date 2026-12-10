package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.QuizPlayMode
import com.example.model.VibeOption
import com.example.model.VibePack
import com.example.model.VibeQuestion
import com.example.ui.components.VibeProgressHeader
import com.example.ui.components.VibeScreenScaffold
import com.example.ui.components.VibeSecondaryButton
import com.example.ui.theme.CoralPop
import com.example.ui.theme.InkDark
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MintBright
import com.example.ui.theme.PorcelainBorder
import com.example.ui.theme.PorcelainCard
import com.example.ui.theme.PorcelainMuted
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletSoft
import com.example.util.rememberReducedMotion
import java.util.Locale

@Composable
fun QuizScreen(
    pack: VibePack,
    customPackTitle: String?,
    questions: List<VibeQuestion>,
    currentIndex: Int,
    selectedOptionId: Int?,
    pendingHighlightOptionId: Int?,
    partnerChallengeCreator: String?,
    playMode: QuizPlayMode,
    timedModeEnabled: Boolean,
    remainingSecondsFloat: Float,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onPreviousQuestion: () -> Unit,
    onNavigateBack: () -> Unit
) {
    questions.getOrNull(currentIndex) ?: return
    val reducedMotion = rememberReducedMotion()
    val haptic = LocalHapticFeedback.current

    val packDisplayTitle = customPackTitle?.takeIf { it.isNotBlank() }?.let { "✍️ $it" }
        ?: "${pack.emoji} ${pack.titleAr}"

    val paceLabel = when {
        currentIndex >= questions.lastIndex -> "السؤال الأخير 🎯"
        currentIndex >= questions.size - 3 -> "أوشكت على النهاية 🚀"
        currentIndex >= 3 -> "ماشي صح ⚡"
        else -> "بداية قوية 🔥"
    }

    BackHandler(onBack = onNavigateBack)

    VibeScreenScaffold {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 20.dp)
        ) {
            VibeProgressHeader(
                currentStep = currentIndex + 1,
                totalSteps = questions.size,
                packTitle = packDisplayTitle,
                isMuted = isMuted,
                onToggleMute = onToggleMute,
                onBackClick = onNavigateBack
            )

            // Optional 5-Second Blitz Timer Strip
            if (timedModeEnabled) {
                val timerFraction = (remainingSecondsFloat / 5f).coerceIn(0f, 1f)
                val urgent = remainingSecondsFloat <= 2.0f
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = if (urgent) CoralPop else SolarGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "مؤقت السرعة",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (urgent) CoralPop else TextLight,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = String.format(Locale.US, "%.1f ث", remainingSecondsFloat),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (urgent) CoralPop else SolarGold,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.testTag("quiz_timer_text")
                        )
                    }

                    LinearProgressIndicator(
                        progress = { timerFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = if (urgent) CoralPop else SolarGold,
                        trackColor = MidnightSurface,
                        strokeCap = StrokeCap.Round
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (partnerChallengeCreator != null) {
                    Text(
                        text = if (playMode == QuizPlayMode.GUESS_CREATOR) {
                            "🔮 خمّن كيف جاوب $partnerChallengeCreator!"
                        } else {
                            "تحدي مشترك مع $partnerChallengeCreator"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (playMode == QuizPlayMode.GUESS_CREATOR) MintBright else TextMutedLight,
                        fontWeight = if (playMode == QuizPlayMode.GUESS_CREATOR) FontWeight.Bold else FontWeight.Normal
                    )
                } else {
                    Text(
                        text = "اختبر ذوقك الحقيقي",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMutedLight
                    )
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MidnightSurface,
                    border = BorderStroke(1.dp, MidnightBorder)
                ) {
                    Text(
                        text = paceLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (currentIndex >= questions.size - 3) SolarGold else MintBright,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            AnimatedContent(
                targetState = currentIndex,
                transitionSpec = {
                    if (reducedMotion) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        val direction = if (targetState > initialState) -1 else 1
                        (slideInHorizontally(animationSpec = tween(230)) { width -> direction * (width / 3) } +
                            fadeIn(animationSpec = tween(190))) togetherWith
                            (slideOutHorizontally(animationSpec = tween(190)) { width -> -direction * (width / 3) } +
                                fadeOut(animationSpec = tween(150)))
                    }
                },
                label = "question_transition",
                modifier = Modifier.weight(1f)
            ) { targetIndex ->
                val activeQuestion = questions[targetIndex]
                val scrollState = rememberScrollState()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = PorcelainCard,
                        tonalElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = VioletSoft
                            ) {
                                Text(
                                    text = activeQuestion.topicTagAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = VioletPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }

                            Text(
                                text = activeQuestion.promptAr,
                                style = MaterialTheme.typography.headlineMedium,
                                color = InkDark
                            )
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        activeQuestion.options.forEach { option ->
                            val isSelected = pendingHighlightOptionId == option.id ||
                                (pendingHighlightOptionId == null && selectedOptionId == option.id)

                            QuizOptionCard(
                                option = option,
                                selected = isSelected,
                                reducedMotion = reducedMotion,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectOption(option.id)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (currentIndex > 0) {
                VibeSecondaryButton(
                    text = stringResource(id = R.string.previous_question),
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = onPreviousQuestion,
                    contentColor = TextLight,
                    modifier = Modifier.testTag("previous_question_button")
                )
            }
        }
    }
}

@Composable
private fun QuizOptionCard(
    option: VibeOption,
    selected: Boolean,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val bgColor by animateColorAsState(
        targetValue = if (selected) VioletPrimary else PorcelainCard,
        animationSpec = if (reducedMotion) snap() else tween(160),
        label = "option_bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) TextLight else InkDark,
        animationSpec = if (reducedMotion) snap() else tween(160),
        label = "option_text"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MintBright else PorcelainBorder,
        animationSpec = if (reducedMotion) snap() else tween(160),
        label = "option_border"
    )
    val scale by animateFloatAsState(
        targetValue = when {
            reducedMotion -> 1f
            pressed -> 0.965f
            selected -> 0.985f
            else -> 1f
        },
        animationSpec = if (reducedMotion) snap() else spring(stiffness = Spring.StiffnessMedium),
        label = "option_scale"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 2.dp else 1.5.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("quiz_option_${option.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (selected) Color.White.copy(alpha = 0.2f)
                        else PorcelainMuted
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option.emoji,
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = option.labelAr,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = textColor,
                modifier = Modifier.weight(1f)
            )

            if (selected) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "تم الاختيار",
                    tint = MintBright,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
