package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Link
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.PlayerStatsSnapshot
import com.example.model.VibeAvatar
import com.example.model.VibeRankCalculator
import com.example.ui.components.SoundMuteIconButton
import com.example.ui.components.VibePrimaryButton
import com.example.ui.components.VibeSecondaryButton
import com.example.ui.theme.CoralPop
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintBright
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.VioletBright
import com.example.ui.theme.VioletPrimary
import com.example.util.rememberReducedMotion
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StartScreen(
    stats: PlayerStatsSnapshot,
    onEnterApp: () -> Unit,
    onOpenJoinDialog: () -> Unit,
    onToggleMute: () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    val infinite = rememberInfiniteTransition(label = "start_aura")

    val pulseScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (reducedMotion) 1f else 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_pulse"
    )
    val orbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (reducedMotion) 0f else 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )

    val rank = VibeRankCalculator.forPoints(stats.points)
    val avatar = VibeAvatar.fromId(stats.selectedAvatarId)
    val context = LocalContext.current
    val heroRequest = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.img_vibe_hero)
            .crossfade(false)
            .build()
    }
    val logoRequest = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.img_launcher_art)
            .crossfade(false)
            .build()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MidnightDeep, MidnightBase, Color(0xFF191538))
                )
            )
    ) {
        // Asynchronous off-main-thread atmospheric artwork backdrop
        AsyncImage(
            model = heroRequest,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.28f,
            modifier = Modifier.fillMaxSize()
        )

        // Cached animated glowing orbs (zero per-frame shader allocations)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val radius1 = size.minDimension * 0.45f
                    val radius2 = size.minDimension * 0.42f
                    val baseOrb1 = Offset(size.width * 0.8f, size.height * 0.22f)
                    val baseOrb2 = Offset(size.width * 0.18f, size.height * 0.72f)
                    val brush1 = Brush.radialGradient(
                        colors = listOf(VioletPrimary.copy(alpha = 0.30f), Color.Transparent),
                        center = baseOrb1,
                        radius = radius1
                    )
                    val brush2 = Brush.radialGradient(
                        colors = listOf(MintAccent.copy(alpha = 0.22f), Color.Transparent),
                        center = baseOrb2,
                        radius = radius2
                    )
                    onDrawBehind {
                        val rad = Math.toRadians(orbitAngle.toDouble())
                        val dx1 = (cos(rad) * 35f).toFloat()
                        val dy1 = (sin(rad) * 35f).toFloat()
                        val dx2 = -(sin(rad) * 30f).toFloat()
                        val dy2 = (cos(rad) * 30f).toFloat()
                        withTransform({ translate(dx1, dy1) }) {
                            drawCircle(brush = brush1, radius = radius1, center = baseOrb1)
                        }
                        withTransform({ translate(dx2, dy2) }) {
                            drawCircle(brush = brush2, radius = radius2, center = baseOrb2)
                        }
                    }
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Live Player Pill & Sound Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = MidnightSurface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, MidnightBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = avatar.emoji, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = "${rank.emoji} ${rank.titleAr}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextLight,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "• 🔥 ${stats.dailyStreak} يوم",
                                style = MaterialTheme.typography.labelMedium,
                                color = SolarGold
                            )
                        }
                    }

                    SoundMuteIconButton(
                        isMuted = stats.isMuted,
                        onToggleMute = onToggleMute
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Center Emblem + Animated Aura Ring + Brand Title
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier.size(164.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(164.dp)
                                .scale(pulseScale)
                                .drawWithCache {
                                    val sweep = Brush.sweepGradient(
                                        colors = listOf(VioletPrimary, MintBright, CoralPop, VioletPrimary)
                                    )
                                    val stroke = Stroke(width = 4.dp.toPx())
                                    onDrawBehind {
                                        drawCircle(brush = sweep, style = stroke)
                                    }
                                }
                        )

                        Surface(
                            shape = RoundedCornerShape(36.dp),
                            color = MidnightDeep,
                            border = BorderStroke(1.5.dp, MidnightBorder),
                            modifier = Modifier
                                .size(134.dp)
                                .scale(pulseScale)
                                .testTag("start_screen_logo")
                        ) {
                            AsyncImage(
                                model = logoRequest,
                                contentDescription = "شعار تطبيق تطابق الأجواء",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(36.dp))
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = VioletPrimary.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, VioletBright.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MintBright,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Vibe Match • نفس الموجة",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextLight,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = stringResource(id = R.string.app_name),
                        style = MaterialTheme.typography.displayLarge,
                        color = TextLight,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "اختبر الكيمياء بينك وبين أصدقائك أو شريكك، اجمع النقاط والشارات، وشارك بطاقتك في ثوانٍ!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextMutedLight,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MoodPreviewPill("⚡ أصدقاء", VioletPrimary)
                        MoodPreviewPill("💖 مرتبطون", CoralPop)
                        MoodPreviewPill("🔥 مواقف وترند", SolarGold)
                        MoodPreviewPill("✈️ سفر وطلعات", MintAccent)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Bottom Action Buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VibePrimaryButton(
                        text = "يلا نبدأ التحدي ✨",
                        icon = Icons.Rounded.Bolt,
                        onClick = onEnterApp,
                        modifier = Modifier.testTag("start_screen_enter_button")
                    )

                    VibeSecondaryButton(
                        text = stringResource(id = R.string.join_challenge_cta),
                        icon = Icons.Rounded.Link,
                        onClick = onOpenJoinDialog,
                        borderColor = MidnightBorder,
                        contentColor = TextLight,
                        modifier = Modifier.testTag("start_join_dialog_button")
                    )

                    Text(
                        text = "${stringResource(id = R.string.developer_credit)}  •  ${stringResource(id = R.string.copyright_notice)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMutedLight.copy(alpha = 0.75f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MoodPreviewPill(label: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = MidnightSurface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextLight,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
