package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.PlayerStatsSnapshot
import com.example.model.PointsRewardSummary
import com.example.model.VibeAvatar
import com.example.model.VibeBadge
import com.example.model.VibePack
import com.example.ui.theme.CoralPop
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MidnightBase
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
import com.example.ui.theme.VioletBright
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletSoft
import com.example.util.rememberReducedMotion

@Composable
fun VibeScreenScaffold(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MidnightDeep, MidnightBase, Color(0xFF1A163A))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                content = content
            )
        }
    }
}

@Composable
fun VibeTopBar(
    stats: PlayerStatsSnapshot,
    onOpenStats: () -> Unit,
    onToggleMute: () -> Unit,
    onLogoClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val avatar = VibeAvatar.fromId(stats.selectedAvatarId)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (onLogoClick != null) {
                Surface(
                    shape = CircleShape,
                    color = MidnightSurface,
                    border = BorderStroke(1.dp, MidnightBorder),
                    onClick = onLogoClick,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("top_avatar_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = avatar.emoji, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(99.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.55f)),
                onClick = onOpenStats,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("top_stats_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = SolarGold,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "${stats.points} نقطة",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextLight
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(width = 1.dp, height = 15.dp)
                            .background(MidnightBorder)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = MintBright,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "${stats.unlockedBadgeIds.size}/${VibeBadge.entries.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MintBright
                        )
                    }
                }
            }
        }

        SoundMuteIconButton(
            isMuted = stats.isMuted,
            onToggleMute = onToggleMute
        )
    }
}

@Composable
fun SoundMuteIconButton(
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onToggleMute,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(if (isMuted) CoralPop.copy(alpha = 0.25f) else MidnightSurface)
            .testTag("sound_mute_toggle")
    ) {
        Icon(
            imageVector = if (isMuted) {
                Icons.AutoMirrored.Rounded.VolumeOff
            } else {
                Icons.AutoMirrored.Rounded.VolumeUp
            },
            contentDescription = if (isMuted) "تشغيل المؤثرات الصوتية" else "كتم المؤثرات الصوتية",
            tint = if (isMuted) CoralPop else TextLight
        )
    }
}

@Composable
fun VibePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = VioletPrimary,
    contentColor: Color = TextLight
) {
    val reducedMotion = rememberReducedMotion()
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) 0.96f else 1f,
        animationSpec = if (reducedMotion) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "btn_scale"
    )

    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.45f),
            disabledContentColor = contentColor.copy(alpha = 0.7f)
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 15.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .scale(scale)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun VibeSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    borderColor: Color = MidnightBorder,
    contentColor: Color = TextLight
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun VibePackCard(
    pack: VibePack,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val borderColor by animateColorAsState(
        targetValue = if (selected) VioletPrimary else PorcelainBorder,
        animationSpec = if (reducedMotion) snap() else spring(),
        label = "pack_border"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) VioletSoft else PorcelainCard,
        animationSpec = if (reducedMotion) snap() else spring(),
        label = "pack_bg"
    )
    val scale by animateFloatAsState(
        targetValue = when {
            reducedMotion -> 1f
            pressed -> 0.98f
            selected -> 1.01f
            else -> 1f
        },
        animationSpec = if (reducedMotion) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "pack_scale"
    )

    val badgeBg = when (pack.badgeAr) {
        "جديد" -> CoralPop
        "للأزواج والمخطوبين" -> VioletPrimary
        else -> if (selected) VioletPrimary else PorcelainMuted
    }
    val badgeText = when (pack.badgeAr) {
        "جديد", "للأزواج والمخطوبين" -> TextLight
        else -> if (selected) TextLight else InkMuted
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .testTag("pack_card_${pack.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) VioletPrimary else PorcelainMuted),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = pack.emoji,
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = pack.titleAr,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = badgeBg
                    ) {
                        Text(
                            text = pack.badgeAr,
                            style = MaterialTheme.typography.labelMedium,
                            color = badgeText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = pack.subtitleAr,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "مختار",
                    tint = VioletPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun VibeProgressHeader(
    currentStep: Int,
    totalSteps: Int,
    packTitle: String,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val progress by animateFloatAsState(
        targetValue = (currentStep.toFloat() / totalSteps.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = if (reducedMotion) snap() else spring(stiffness = Spring.StiffnessLow),
        label = "quiz_progress"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .background(MidnightSurface)
                    .testTag("header_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "رجوع",
                    tint = TextLight
                )
            }

            Surface(
                shape = RoundedCornerShape(99.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, MidnightBorder)
            ) {
                Text(
                    text = packTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextLight,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = VioletPrimary.copy(alpha = 0.25f)
                ) {
                    Text(
                        text = "$currentStep / $totalSteps",
                        style = MaterialTheme.typography.labelLarge,
                        color = MintBright,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                SoundMuteIconButton(
                    isMuted = isMuted,
                    onToggleMute = onToggleMute
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = MintBright,
            trackColor = MidnightSurface,
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
fun RewardEarnedBanner(
    reward: PointsRewardSummary,
    totalPoints: Int,
    modifier: Modifier = Modifier
) {
    if (reward.addedPoints <= 0) return

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = GoldSoft,
        border = BorderStroke(1.5.dp, SolarGold),
        modifier = modifier
            .fillMaxWidth()
            .testTag("reward_earned_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = SolarGold
                    )
                    Text(
                        text = "حصلت على +${reward.addedPoints} نقطة!",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MidnightBase
                ) {
                    Text(
                        text = "رصيدك: $totalPoints",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextLight,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            reward.breakdownLines.forEach { line ->
                Text(
                    text = "• $line",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkDark
                )
            }

            if (reward.newlyUnlockedBadges.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "شارات جديدة مفتوحة:",
                    style = MaterialTheme.typography.labelLarge,
                    color = VioletPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    reward.newlyUnlockedBadges.forEach { badge ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PorcelainCard,
                            border = BorderStroke(1.dp, VioletPrimary)
                        ) {
                            Text(
                                text = "${badge.emoji} ${badge.titleAr}",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkDark,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JoinChallengeDialog(
    joinInput: String,
    joinError: String?,
    onJoinInputChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PorcelainCard,
        titleContentColor = InkDark,
        textContentColor = InkMuted,
        title = {
            Text(
                text = "افتح رابط أو كود التحدي",
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "الصق رابط التحدي أو الكود الذي وصلك من صديقك أو شريكك لتبدأ المقارنة فوراً.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = joinInput,
                    onValueChange = onJoinInputChanged,
                    isError = joinError != null,
                    placeholder = {
                        Text("https://vibematch-challenge... أو VM1-...")
                    },
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VioletPrimary,
                        unfocusedBorderColor = PorcelainBorder,
                        errorBorderColor = CoralPop,
                        focusedTextColor = InkDark,
                        unfocusedTextColor = InkDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("join_code_input")
                )
                if (joinError != null) {
                    Text(
                        text = joinError,
                        style = MaterialTheme.typography.labelMedium,
                        color = CoralPop,
                        textAlign = TextAlign.Start
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onSubmit,
                modifier = Modifier.testTag("submit_join_code_button")
            ) {
                Text(
                    text = "فتح التحدي",
                    style = MaterialTheme.typography.labelLarge,
                    color = VioletPrimary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "إلغاء",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkMuted
                )
            }
        }
    )
}

@Composable
fun StatsAndBadgesDialog(
    stats: PlayerStatsSnapshot,
    onDismiss: () -> Unit,
    onResetStats: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PorcelainCard,
        titleContentColor = InkDark,
        textContentColor = InkMuted,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = SolarGold
                )
                Text(
                    text = "نقاطك وشاراتك",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MidnightBase,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatMetricItem(label = "النقاط", value = "${stats.points}")
                        StatMetricItem(label = "السلسلة", value = "${stats.dailyStreak} يوم")
                        StatMetricItem(label = "المقارنات", value = "${stats.comparisonsCompleted}")
                    }
                }

                Text(
                    text = "الشارات (${stats.unlockedBadgeIds.size}/${VibeBadge.entries.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkDark,
                    fontWeight = FontWeight.Bold
                )

                VibeBadge.entries.forEach { badge ->
                    val unlocked = badge.id in stats.unlockedBadgeIds
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (unlocked) MintSoft else PorcelainMuted,
                        border = BorderStroke(
                            1.dp,
                            if (unlocked) MintAccent else PorcelainBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (unlocked) 1f else 0.72f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = badge.emoji,
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = badge.titleAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkDark,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = badge.descriptionAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted
                                )
                            }
                            Icon(
                                imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                                contentDescription = if (unlocked) "مفتوحة" else "مقفلة",
                                tint = if (unlocked) MintAccent else InkMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "إغلاق",
                    style = MaterialTheme.typography.labelLarge,
                    color = VioletPrimary
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onResetStats,
                modifier = Modifier.testTag("reset_stats_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    tint = CoralPop,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "تصفير الإحصائيات",
                    style = MaterialTheme.typography.labelLarge,
                    color = CoralPop
                )
            }
        }
    )
}

@Composable
private fun StatMetricItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = MintBright,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextMutedLight
        )
    }
}
