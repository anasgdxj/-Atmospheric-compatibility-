package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlayerStatsSnapshot
import com.example.model.AiVipReport
import com.example.model.CardReactionSticker
import com.example.model.CardThemeStyle
import com.example.model.CompatibilityResult
import com.example.model.MatchPoint
import com.example.model.PointsRewardSummary
import com.example.model.QuizPlayMode
import com.example.model.SquadRoom
import com.example.model.VibeBadge
import com.example.ui.components.RewardEarnedBanner
import com.example.ui.components.StatsAndBadgesDialog
import com.example.ui.components.VibeCelebrationOverlay
import com.example.ui.components.VibePrimaryButton
import com.example.ui.components.VibeScreenScaffold
import com.example.ui.components.VibeSecondaryButton
import com.example.ui.components.VibeTopBar
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintBright
import com.example.ui.theme.MintSoft
import com.example.ui.theme.PorcelainBorder
import com.example.ui.theme.PorcelainCard
import com.example.ui.theme.PorcelainMuted
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletSoft
import com.example.util.rememberReducedMotion
import com.example.viewmodel.AiVipState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultScreen(
    result: CompatibilityResult,
    rewardSummary: PointsRewardSummary,
    stats: PlayerStatsSnapshot,
    showVipModal: Boolean,
    aiVipState: AiVipState,
    selectedCardTheme: CardThemeStyle,
    selectedSticker: CardReactionSticker,
    activeSquadRoom: SquadRoom?,
    showStatsModal: Boolean,
    isExportingPng: Boolean,
    onToggleMute: () -> Unit,
    onOpenStatsModal: () -> Unit,
    onDismissStatsModal: () -> Unit,
    onResetStats: () -> Unit,
    onOpenVipModal: () -> Unit,
    onDismissVipModal: () -> Unit,
    onGenerateAiVip: () -> Unit,
    onSelectCardTheme: (CardThemeStyle) -> Unit,
    onSelectSticker: (CardReactionSticker) -> Unit,
    onOpenSquadLeaderboard: () -> Unit,
    onDownloadPng: () -> Unit,
    onSharePng: () -> Unit,
    onPlayAgain: () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    var startAnim by remember { mutableStateOf(false) }
    var showAllQuestions by remember { mutableStateOf(false) }
    LaunchedEffect(result) { startAnim = true }

    val animatedPercent by animateIntAsState(
        targetValue = if (startAnim || reducedMotion) result.percentage else 0,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 1050, easing = FastOutSlowInEasing),
        label = "percent_anim"
    )
    val animatedSweep by animateFloatAsState(
        targetValue = if (startAnim || reducedMotion) (result.percentage / 100f) * 360f else 0f,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 1100, easing = FastOutSlowInEasing),
        label = "sweep_anim"
    )

    val isHighHarmony = result.percentage >= 80
    val pulseTransition = rememberInfiniteTransition(label = "high_harmony_pulse")
    val highHarmonyScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isHighHarmony && !reducedMotion) 1.04f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "harmony_scale"
    )

    val packDisplay = result.customPackTitle?.takeIf { it.isNotBlank() }?.let { "✍️ $it" }
        ?: "${result.pack.emoji} ${result.pack.titleAr}"

    val scrollState = rememberScrollState()

    BackHandler(onBack = onPlayAgain)

    Box(modifier = Modifier.fillMaxSize()) {
        VibeScreenScaffold {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                VibeTopBar(
                    stats = stats,
                    onOpenStats = onOpenStatsModal,
                    onToggleMute = onToggleMute
                )

                // Hero Compatibility Score Card
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MidnightSurface,
                    border = BorderStroke(
                        width = if (isHighHarmony) 2.dp else 1.2.dp,
                        color = if (isHighHarmony) SolarGold else VioletPrimary.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(MidnightSurface, MidnightDeep)
                                )
                            )
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = VioletPrimary.copy(alpha = 0.35f)
                        ) {
                            Text(
                                text = "${result.playerAName}  ×  ${result.playerBName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextLight,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }

                        Text(
                            text = packDisplay,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMutedLight
                        )

                        if (result.playMode == QuizPlayMode.GUESS_CREATOR) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = MintAccent.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, MintBright)
                            ) {
                                Text(
                                    text = "🔮 نتيجة التحدي العكسي (تخمين الإجابات)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MintBright,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (isHighHarmony) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = SolarGold,
                                modifier = Modifier
                                    .scale(highHarmonyScale)
                                    .testTag("high_harmony_highlight")
                            ) {
                                Text(
                                    text = "✨ انسجام عالي! (+75 نقطة مكافأة)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MidnightDeep,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(164.dp)
                                .scale(if (isHighHarmony) highHarmonyScale else 1f),
                            contentAlignment = Alignment.Center
                        ) {
                            val gaugeColor = when {
                                result.percentage >= 80 -> SolarGold
                                result.percentage >= 60 -> MintBright
                                result.percentage >= 40 -> VioletPrimary
                                else -> CoralPop
                            }
                            Canvas(modifier = Modifier.size(164.dp)) {
                                val stroke = 16.dp.toPx()
                                drawArc(
                                    color = Color.White.copy(alpha = 0.12f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = gaugeColor,
                                    startAngle = -90f,
                                    sweepAngle = animatedSweep,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$animatedPercent%",
                                    style = MaterialTheme.typography.displayLarge,
                                    color = TextLight
                                )
                                Text(
                                    text = "${result.matchesCount} من ${result.totalQuestions} تطابق",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMutedLight
                                )
                            }
                        }

                        Text(
                            text = result.chemistryTitle,
                            style = MaterialTheme.typography.headlineLarge,
                            color = if (isHighHarmony) SolarGold else MintBright,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = result.chemistrySubtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextLight.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (activeSquadRoom != null) {
                    VibePrimaryButton(
                        text = "عرض لوحة ترتيب الشلة (${activeSquadRoom.scoreboard.size}/12) 🏆",
                        icon = Icons.Rounded.Groups,
                        onClick = onOpenSquadLeaderboard,
                        containerColor = MintAccent,
                        contentColor = MidnightDeep,
                        modifier = Modifier.testTag("result_squad_leaderboard_button")
                    )
                }

                RewardEarnedBanner(
                    reward = rewardSummary,
                    totalPoints = stats.points
                )

                // Earned Badges Summary Strip
                if (stats.unlockedBadgeIds.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MidnightSurface,
                        border = BorderStroke(1.dp, MidnightBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = SolarGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "شاراتك المكتسبة (${stats.unlockedBadgeIds.size}/${VibeBadge.entries.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextLight,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                stats.unlockedBadgeIds.mapNotNull { VibeBadge.fromId(it) }.forEach { badge ->
                                    Surface(
                                        shape = RoundedCornerShape(99.dp),
                                        color = MidnightDeep,
                                        border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.4f))
                                    ) {
                                        Text(
                                            text = "${badge.emoji} ${badge.titleAr}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextLight,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                BreakdownSectionCard(
                    title = stringResource(id = R.string.top_matches_title),
                    emptyMessage = "ما طلع تطابق مباشر هالمرة.. اختلافكم هو قصتكم!",
                    points = result.topMatches,
                    isMatchSection = true
                )

                BreakdownSectionCard(
                    title = stringResource(id = R.string.top_differences_title),
                    emptyMessage = "ما فيه أي اختلافات! نسخة كربونية بالأجواء 100%!",
                    points = result.topDifferences,
                    isMatchSection = false
                )

                // Expandable Full Breakdown
                if (result.allPoints.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MidnightSurface,
                        border = BorderStroke(1.dp, MidnightBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                color = Color.Transparent,
                                onClick = { showAllQuestions = !showAllQuestions },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("toggle_all_questions_button")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "استعراض جميع الإجابات الـ ${result.allPoints.size}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextLight,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        imageVector = if (showAllQuestions) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (showAllQuestions) "إخفاء التفاصيل" else "عرض التفاصيل",
                                        tint = MintBright
                                    )
                                }
                            }

                            AnimatedVisibility(visible = showAllQuestions) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    result.allPoints.forEachIndexed { idx, point ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MidnightDeep,
                                            border = BorderStroke(
                                                1.dp,
                                                if (point.isMatch) MintAccent.copy(alpha = 0.5f) else CoralPop.copy(alpha = 0.45f)
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "${idx + 1}. ${point.topicTag}",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = TextLight
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(99.dp),
                                                        color = if (point.isMatch) MintSoft else CoralSoft
                                                    ) {
                                                        Text(
                                                            text = if (point.isMatch) "تطابق ✓" else "اختلاف ⚡",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = if (point.isMatch) MintAccent else CoralPop,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                                if (point.isMatch) {
                                                    Text(
                                                        text = "اتفقتم على: ${point.playerAChoice}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MintBright
                                                    )
                                                } else {
                                                    Text(
                                                        text = "${result.playerAName}: ${point.playerAChoice}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = TextMutedLight
                                                    )
                                                    Text(
                                                        text = "${result.playerBName}: ${point.playerBChoice}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = CoralPop
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Gemini AI VIP Deep Analysis Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = PorcelainCard,
                    border = BorderStroke(1.5.dp, SolarGold),
                    onClick = {
                        when (aiVipState) {
                            is AiVipState.Idle -> {
                                onOpenVipModal()
                                onGenerateAiVip()
                            }
                            else -> onOpenVipModal()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vip_teaser_button")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(GoldSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Psychology,
                                        contentDescription = null,
                                        tint = InkDark,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Text(
                                    text = "تحليل الكيمياء العميق بالذكاء الاصطناعي ✨",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkDark,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = SolarGold
                            ) {
                                Text(
                                    text = if (aiVipState is AiVipState.Success) "جاهز ✓" else "AI VIP",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MidnightDeep,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }

                        when (aiVipState) {
                            is AiVipState.Idle -> {
                                Text(
                                    text = "اضغط لتوليد قراءة ذكية فورية لشخصيتيكما بين ${result.playerAName} و${result.playerBName} + تحدٍ مشترك لكما هذا الأسبوع.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted
                                )
                            }
                            is AiVipState.Loading -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = VioletPrimary,
                                        strokeWidth = 2.dp
                                    )
                                    Text(
                                        text = "جاري تحليل إجاباتكما بالذكاء الاصطناعي...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = VioletPrimary
                                    )
                                }
                            }
                            is AiVipState.Streaming -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = MintAccent,
                                        strokeWidth = 2.dp
                                    )
                                    Text(
                                        text = "جاري صياغة التقرير المخصص (${aiVipState.charsReceived} حرف)...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = VioletPrimary
                                    )
                                }
                            }
                            is AiVipState.Success -> {
                                Text(
                                    text = aiVipState.report.communicationDynamic,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkDark
                                )
                                Text(
                                    text = "اضغط لعرض التقرير الكامل ←",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = VioletPrimary
                                )
                            }
                            is AiVipState.Error -> {
                                Text(
                                    text = aiVipState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CoralPop
                                )
                            }
                        }
                    }
                }

                // Customizable Story Card Theme & Reaction Sticker Picker
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MidnightSurface,
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = MintBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "خصّص ستايل بطاقة النتيجة للستوري 🎨",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextLight,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CardThemeStyle.entries.forEach { theme ->
                                val selected = theme == selectedCardTheme
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (selected) VioletPrimary else MidnightDeep,
                                    border = BorderStroke(1.dp, if (selected) MintBright else MidnightBorder),
                                    onClick = { onSelectCardTheme(theme) },
                                    modifier = Modifier.testTag("card_theme_${theme.id}")
                                ) {
                                    Text(
                                        text = theme.titleAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextLight,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CardReactionSticker.entries.forEach { sticker ->
                                val selected = sticker == selectedSticker
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (selected) CoralPop else MidnightDeep,
                                    border = BorderStroke(1.dp, if (selected) SolarGold else MidnightBorder),
                                    onClick = { onSelectSticker(sticker) },
                                    modifier = Modifier.testTag("card_sticker_${sticker.id}")
                                ) {
                                    Text(
                                        text = sticker.labelAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextLight,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Export & Share PNG Card Actions
                VibePrimaryButton(
                    text = if (isExportingPng) "جاري تجهيز الصورة..." else stringResource(id = R.string.download_png_cta),
                    icon = Icons.Rounded.Download,
                    enabled = !isExportingPng,
                    onClick = onDownloadPng,
                    modifier = Modifier.testTag("download_png_button")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VibeSecondaryButton(
                        text = stringResource(id = R.string.share_card_cta),
                        icon = Icons.Rounded.Share,
                        onClick = onSharePng,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_card_button")
                    )

                    VibeSecondaryButton(
                        text = stringResource(id = R.string.play_again_cta),
                        icon = Icons.Rounded.Refresh,
                        onClick = onPlayAgain,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("play_again_button")
                    )
                }
            }
        }

        if (result.percentage >= 60 || rewardSummary.newlyUnlockedBadges.isNotEmpty()) {
            VibeCelebrationOverlay(triggerKey = result)
        }
    }

    if (showStatsModal) {
        StatsAndBadgesDialog(
            stats = stats,
            onDismiss = onDismissStatsModal,
            onResetStats = onResetStats
        )
    }

    if (showVipModal) {
        AiVipReportDialog(
            aiVipState = aiVipState,
            onRetryOrGenerate = onGenerateAiVip,
            onDismiss = onDismissVipModal
        )
    }
}

@Composable
private fun AiVipReportDialog(
    aiVipState: AiVipState,
    onRetryOrGenerate: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PorcelainCard,
        titleContentColor = InkDark,
        textContentColor = InkMuted,
        icon = {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = SolarGold,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "تقرير الكيمياء الذكي VIP ✨",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (aiVipState) {
                    is AiVipState.Idle -> {
                        Text(
                            text = "اضغط على زر التوليد لتحليل نقاط التوافق والاختلاف الحقيقية بينكما باستخدام الذكاء الاصطناعي.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    is AiVipState.Loading, is AiVipState.Streaming -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = VioletPrimary,
                                strokeWidth = 2.5.dp
                            )
                            Text(
                                text = if (aiVipState is AiVipState.Streaming) {
                                    "جاري كتابة التحليل (${aiVipState.charsReceived} حرف)..."
                                } else {
                                    "جاري قراءة إجاباتكما وتحليل الكيمياء..."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = VioletPrimary
                            )
                        }
                    }
                    is AiVipState.Success -> {
                        AiReportBlock(report = aiVipState.report)
                    }
                    is AiVipState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CoralSoft,
                            border = BorderStroke(1.dp, CoralPop),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = aiVipState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CoralPop,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (aiVipState !is AiVipState.Loading && aiVipState !is AiVipState.Streaming) {
                TextButton(
                    onClick = onRetryOrGenerate,
                    modifier = Modifier.testTag("generate_ai_vip_button")
                ) {
                    Text(
                        text = when (aiVipState) {
                            is AiVipState.Success -> "إعادة التحليل ↻"
                            is AiVipState.Error -> "إعادة المحاولة ↻"
                            else -> "توليد التحليل الآن ✨"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = VioletPrimary
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "إغلاق",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkMuted
                )
            }
        }
    )
}

@Composable
private fun AiReportBlock(report: AiVipReport) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AiSectionTile(title = "🗣️ ديناميكية التواصل", body = report.communicationDynamic, bg = VioletSoft)
        AiSectionTile(title = "💎 نقطة القوة الخفية", body = report.hiddenStrength, bg = MintSoft)
        AiSectionTile(title = "🎯 تحدي الأسبوع لكما", body = report.weeklySharedChallenge, bg = GoldSoft)
        AiSectionTile(title = "💡 نصيحة التقارب", body = report.compatibilityAdvice, bg = PorcelainMuted)
    }
}

@Composable
private fun AiSectionTile(title: String, body: String, bg: Color) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = InkDark,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = InkDark
            )
        }
    }
}

@Composable
private fun BreakdownSectionCard(
    title: String,
    emptyMessage: String,
    points: List<MatchPoint>,
    isMatchSection: Boolean
) {
    val accent = if (isMatchSection) MintAccent else CoralPop
    val tintBg = if (isMatchSection) MintSoft.copy(alpha = 0.7f) else CoralSoft
    val borderTint = if (isMatchSection) MintAccent.copy(alpha = 0.35f) else PorcelainBorder

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = PorcelainCard,
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isMatchSection) Icons.Rounded.CheckCircle else Icons.Rounded.Whatshot,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = InkDark
                )
            }

            if (points.isEmpty()) {
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted
                )
            } else {
                points.forEach { point ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = tintBg,
                        border = BorderStroke(1.dp, borderTint),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = point.topicTag,
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                            if (isMatchSection) {
                                Text(
                                    text = point.playerAChoice,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = InkDark,
                                    fontWeight = FontWeight.Medium
                                )
                            } else {
                                Text(
                                    text = "الأول: ${point.playerAChoice}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkDark
                                )
                                Text(
                                    text = "الثاني: ${point.playerBChoice}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CoralPop,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
