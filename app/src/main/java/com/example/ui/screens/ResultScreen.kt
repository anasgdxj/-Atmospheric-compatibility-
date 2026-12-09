package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.AlertDialog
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
import com.example.model.CompatibilityResult
import com.example.model.MatchPoint
import com.example.model.PointsRewardSummary
import com.example.model.VibeBadge
import com.example.ui.components.RewardEarnedBanner
import com.example.ui.components.StatsAndBadgesDialog
import com.example.ui.components.VibePrimaryButton
import com.example.ui.components.VibeScreenScaffold
import com.example.ui.components.VibeSecondaryButton
import com.example.ui.components.VibeTopBar
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CoralContrast
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVibrant
import com.example.ui.theme.ForestDark
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.TextMutedOnDark
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.WarmOffWhite
import com.example.util.rememberReducedMotion

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultScreen(
    result: CompatibilityResult,
    rewardSummary: PointsRewardSummary,
    stats: PlayerStatsSnapshot,
    showVipModal: Boolean,
    vipPreviewUnlocked: Boolean,
    showStatsModal: Boolean,
    isExportingPng: Boolean,
    onToggleMute: () -> Unit,
    onOpenStatsModal: () -> Unit,
    onDismissStatsModal: () -> Unit,
    onResetStats: () -> Unit,
    onOpenVipModal: () -> Unit,
    onDismissVipModal: () -> Unit,
    onToggleVipPreview: () -> Unit,
    onDownloadPng: () -> Unit,
    onSharePng: () -> Unit,
    onPlayAgain: () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    var startAnim by remember { mutableStateOf(false) }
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

    val scrollState = rememberScrollState()

    BackHandler(onBack = onPlayAgain)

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
                color = ForestElevated,
                border = BorderStroke(
                    width = if (isHighHarmony) 2.dp else 1.dp,
                    color = if (isHighHarmony) AmberHighlight else EmeraldVibrant.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(ForestElevated, ForestDeep)
                            )
                        )
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = EmeraldVibrant.copy(alpha = 0.25f)
                    ) {
                        Text(
                            text = "${result.playerAName}  ×  ${result.playerBName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextOnDark,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }

                    Text(
                        text = "${result.pack.emoji} ${result.pack.titleAr}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMutedOnDark
                    )

                    if (isHighHarmony) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = AmberHighlight,
                            modifier = Modifier
                                .scale(highHarmonyScale)
                                .testTag("high_harmony_highlight")
                        ) {
                            Text(
                                text = "✨ انسجام عالي! (+75 نقطة مكافأة)",
                                style = MaterialTheme.typography.labelMedium,
                                color = ForestDark,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Circular Percentage Gauge
                    Box(
                        modifier = Modifier
                            .size(164.dp)
                            .scale(if (isHighHarmony) highHarmonyScale else 1f),
                        contentAlignment = Alignment.Center
                    ) {
                        val gaugeColor = when {
                            result.percentage >= 80 -> AmberHighlight
                            result.percentage >= 65 -> EmeraldBright
                            result.percentage >= 40 -> EmeraldVibrant
                            else -> CoralContrast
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
                                color = TextOnDark
                            )
                            Text(
                                text = "${result.matchesCount} من ${result.totalQuestions} تطابق",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMutedOnDark
                            )
                        }
                    }

                    Text(
                        text = result.chemistryTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = if (isHighHarmony) AmberHighlight else EmeraldBright,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = result.chemistrySubtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextOnDark.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Newly Earned Points & Badges Banner
            RewardEarnedBanner(
                reward = rewardSummary,
                totalPoints = stats.points
            )

            // Earned Badges Summary Strip
            if (stats.unlockedBadgeIds.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ForestElevated,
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
                                tint = AmberHighlight,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "شاراتك المكتسبة (${stats.unlockedBadgeIds.size}/${VibeBadge.entries.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextOnDark,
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
                                    color = ForestDark
                                ) {
                                    Text(
                                        text = "${badge.emoji} ${badge.titleAr}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextOnDark,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Top 3 Matches
            BreakdownSectionCard(
                title = stringResource(id = R.string.top_matches_title),
                emptyMessage = "ما طلع تطابق مباشر هالمرة.. اختلافكم هو قصتكم!",
                points = result.topMatches,
                isMatchSection = true
            )

            // Top 3 Differences
            BreakdownSectionCard(
                title = stringResource(id = R.string.top_differences_title),
                emptyMessage = "ما فيه أي اختلافات! نسخة كربونية بالأجواء 100%!",
                points = result.topDifferences,
                isMatchSection = false
            )

            // VIP Teaser Locked Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = WarmOffWhite,
                border = BorderStroke(1.5.dp, AmberHighlight),
                onClick = onOpenVipModal,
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
                                    .background(AmberSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (vipPreviewUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = ForestDark,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = stringResource(id = R.string.vip_teaser_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = AmberHighlight
                        ) {
                            Text(
                                text = if (vipPreviewUnlocked) "معاينة" else "VIP",
                                style = MaterialTheme.typography.labelMedium,
                                color = ForestDark,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = if (vipPreviewUnlocked) {
                            "${result.vipTeaserSummary}\n\n${result.vipDeepTip}"
                        } else {
                            "اكتشفوا التحليل النفسي العميق لشخصيتيكما معاً، ونصيحة مخصصة ترفع نسبة التفاهم بين ${result.playerAName} و${result.playerBName}."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )

                    Text(
                        text = if (vipPreviewUnlocked) "اضغط لعرض نافذة تفاصيل VIP" else "اضغط لمعاينة نموذج التحليل العميق ←",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldVibrant
                    )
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

    if (showStatsModal) {
        StatsAndBadgesDialog(
            stats = stats,
            onDismiss = onDismissStatsModal,
            onResetStats = onResetStats
        )
    }

    if (showVipModal) {
        AlertDialog(
            onDismissRequest = onDismissVipModal,
            containerColor = WarmOffWhite,
            titleContentColor = InkPrimary,
            textContentColor = InkSecondary,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = AmberHighlight,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = stringResource(id = R.string.vip_teaser_title),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmeraldSoft.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "ماذا يتضمن تقرير VIP؟",
                                style = MaterialTheme.typography.titleMedium,
                                color = ForestDark,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "• قراءة عميقة لديناميكية التواصل والقرار بينكما.\n• نقطة القوة الخفية في علاقتكما.\n• نصيحة عملية مخصصة لتجاوز نقاط الاختلاف.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary
                            )
                        }
                    }

                    if (vipPreviewUnlocked) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = AmberSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "نموذج التحليل المتقدم:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ForestDark
                                )
                                Text(
                                    text = result.vipTeaserSummary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary
                                )
                                Text(
                                    text = result.vipDeepTip,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldVibrant
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "هذه الميزة مخصصة للنسخة المتقدمة (VIP). يمكنك معاينة نموذج تجريبي مجاني لترى كيف يظهر التحليل داخل البطاقة.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = onToggleVipPreview,
                    modifier = Modifier.testTag("toggle_vip_preview_button")
                ) {
                    Text(
                        text = if (vipPreviewUnlocked) "إخفاء المعاينة" else "معاينة نموذج VIP مجاناً",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldVibrant
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissVipModal) {
                    Text(
                        text = "إغلاق",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkSecondary
                    )
                }
            }
        )
    }
}

@Composable
private fun BreakdownSectionCard(
    title: String,
    emptyMessage: String,
    points: List<MatchPoint>,
    isMatchSection: Boolean
) {
    val accent = if (isMatchSection) EmeraldVibrant else CoralContrast
    val tintBg = if (isMatchSection) EmeraldSoft.copy(alpha = 0.55f) else CoralSoft

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = WarmOffWhite,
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
                    color = InkPrimary
                )
            }

            if (points.isEmpty()) {
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            } else {
                points.forEach { point ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = tintBg,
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
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            } else {
                                Text(
                                    text = "الأول: ${point.playerAChoice}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "الثاني: ${point.playerBChoice}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CoralContrast,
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
