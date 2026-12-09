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
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.VibeOption
import com.example.model.VibePack
import com.example.model.VibeQuestion
import com.example.ui.components.VibeProgressHeader
import com.example.ui.components.VibeScreenScaffold
import com.example.ui.components.VibeSecondaryButton
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVibrant
import com.example.ui.theme.ForestDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.TextMutedOnDark
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmOffWhite
import com.example.util.rememberReducedMotion

@Composable
fun QuizScreen(
    pack: VibePack,
    questions: List<VibeQuestion>,
    currentIndex: Int,
    selectedOptionId: Int?,
    pendingHighlightOptionId: Int?,
    partnerChallengeCreator: String?,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onPreviousQuestion: () -> Unit,
    onNavigateBack: () -> Unit
) {
    questions.getOrNull(currentIndex) ?: return
    val reducedMotion = rememberReducedMotion()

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
                packTitle = "${pack.emoji} ${pack.titleAr}",
                isMuted = isMuted,
                onToggleMute = onToggleMute,
                onBackClick = onNavigateBack
            )

            if (partnerChallengeCreator != null) {
                Text(
                    text = "تحدي مشترك مع $partnerChallengeCreator",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMutedOnDark,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }

            AnimatedContent(
                targetState = currentIndex,
                transitionSpec = {
                    if (reducedMotion) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        // RTL directional slide: advancing slides in from left (-width/3)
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
                        color = WarmOffWhite,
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
                                color = EmeraldSoft
                            ) {
                                Text(
                                    text = activeQuestion.topicTagAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldVibrant,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }

                            Text(
                                text = activeQuestion.promptAr,
                                style = MaterialTheme.typography.headlineMedium,
                                color = InkPrimary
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
                                onClick = { onSelectOption(option.id) }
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
                    contentColor = TextOnDark,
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
        targetValue = if (selected) EmeraldVibrant else WarmOffWhite,
        animationSpec = if (reducedMotion) snap() else tween(160),
        label = "option_bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) WarmOffWhite else InkPrimary,
        animationSpec = if (reducedMotion) snap() else tween(160),
        label = "option_text"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) EmeraldVibrant else WarmBorder,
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
        border = BorderStroke(1.5.dp, borderColor),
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
                        else ForestDark.copy(alpha = 0.07f)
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
                    tint = WarmOffWhite,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
