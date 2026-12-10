package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PlayerStatsSnapshot
import com.example.model.VibeAvatar
import com.example.model.VibeBadge
import com.example.model.VibeRankCalculator
import com.example.ui.components.VibePrimaryButton
import com.example.ui.components.VibeSecondaryButton
import com.example.ui.theme.CoralPop
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MidnightBase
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
import com.google.firebase.auth.FirebaseUser

@Composable
fun BadgesDestination(
    stats: PlayerStatsSnapshot,
    currentUser: FirebaseUser?,
    isSigningIn: Boolean,
    authError: String?,
    cloudSyncMessage: String?,
    onGoogleSignIn: () -> Unit,
    onGoogleSignOut: () -> Unit,
    onSyncCloudNow: () -> Unit,
    onSelectAvatar: (VibeAvatar) -> Unit,
    onResetStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var showConfirmReset by remember { mutableStateOf(false) }
    val rank = VibeRankCalculator.forPoints(stats.points)
    val selectedAvatar = VibeAvatar.fromId(stats.selectedAvatarId)
    val rankProgress = (stats.points.toFloat() / rank.nextThreshold.coerceAtLeast(1)).coerceIn(0f, 1f)
    val traits = stats.personalityTraits

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Rank, Streak & Activity Summary Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MidnightSurface,
            border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = VioletPrimary,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = selectedAvatar.emoji, style = MaterialTheme.typography.headlineMedium)
                            }
                        }
                        Column {
                            Text(
                                text = "${rank.emoji} ${rank.titleAr}",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextLight
                            )
                            Text(
                                text = "سلسلة النشاط: 🔥 ${stats.dailyStreak} يوم",
                                style = MaterialTheme.typography.labelMedium,
                                color = SolarGold
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = MidnightBase
                    ) {
                        Text(
                            text = "${stats.points}/${rank.nextThreshold}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MintBright,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { rankProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(99.dp)),
                    color = MintBright,
                    trackColor = MidnightBase,
                    strokeCap = StrokeCap.Round
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ProfileStatColumn(value = "${stats.points}", label = "النقاط")
                    ProfileStatColumn(value = "${stats.quizzesCompleted}", label = "الاختبارات")
                    ProfileStatColumn(value = "${stats.comparisonsCompleted}", label = "المقارنات")
                    ProfileStatColumn(
                        value = "${stats.unlockedBadgeIds.size}/${VibeBadge.entries.size}",
                        label = "الشارات"
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VibeAvatar.entries.forEach { avatar ->
                        val active = avatar.id == stats.selectedAvatarId
                        Surface(
                            shape = CircleShape,
                            color = if (active) VioletBright else MidnightBase,
                            border = if (active) BorderStroke(1.5.dp, MintBright) else null,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { onSelectAvatar(avatar) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = avatar.emoji, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }

        // Google Account & Cloud Sync Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PorcelainCard,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (currentUser != null) Icons.Rounded.CloudDone else Icons.Rounded.CloudSync,
                        contentDescription = null,
                        tint = if (currentUser != null) MintAccent else VioletPrimary
                    )
                    Text(
                        text = if (currentUser != null) "المزامنة السحابية مفعلة ☁️" else "احفظ تقدمك عبر Google ☁️",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (currentUser != null) {
                    Text(
                        text = "مسجل باسم: ${currentUser.displayName ?: currentUser.email ?: "مستخدم Google"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted
                    )
                    if (cloudSyncMessage != null) {
                        Text(
                            text = cloudSyncMessage,
                            style = MaterialTheme.typography.labelMedium,
                            color = MintAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VibeSecondaryButton(
                            text = "مزامنة الآن",
                            icon = Icons.Rounded.CloudSync,
                            onClick = onSyncCloudNow,
                            borderColor = VioletPrimary,
                            contentColor = VioletPrimary,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cloud_sync_now_button")
                        )
                        VibeSecondaryButton(
                            text = "خروج",
                            icon = Icons.AutoMirrored.Rounded.Logout,
                            onClick = onGoogleSignOut,
                            borderColor = CoralPop.copy(alpha = 0.6f),
                            contentColor = CoralPop,
                            modifier = Modifier
                                .weight(0.8f)
                                .testTag("google_sign_out_button")
                        )
                    }
                } else {
                    Text(
                        text = "سجّل بحساب Google لمزامنة نقاطك وشاراتك وباقاتك الخاصة والانضمام لغرف الشلة.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted
                    )
                    if (authError != null) {
                        Text(
                            text = authError,
                            style = MaterialTheme.typography.labelMedium,
                            color = CoralPop
                        )
                    }
                    VibePrimaryButton(
                        text = if (isSigningIn) "جاري تسجيل الدخول..." else "تسجيل الدخول عبر Google",
                        icon = Icons.AutoMirrored.Rounded.Login,
                        enabled = !isSigningIn,
                        onClick = onGoogleSignIn,
                        modifier = Modifier.testTag("badges_google_signin_button")
                    )
                }
            }
        }

        // Personality & Taste Analytics Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PorcelainCard,
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("personality_analytics_card")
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
                        imageVector = Icons.Rounded.Insights,
                        contentDescription = null,
                        tint = VioletPrimary
                    )
                    Text(
                        text = "تحليل بصمة شخصيتك 📊",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkDark
                    )
                }

                TraitProgressRow(
                    label = "العفوية والمرونة",
                    percent = traits.spontaneityPercent,
                    barColor = MintAccent
                )
                TraitProgressRow(
                    label = "الطاقة الاجتماعية",
                    percent = traits.socialPercent,
                    barColor = VioletPrimary
                )
                TraitProgressRow(
                    label = "الجرأة وحسم القرار",
                    percent = traits.boldnessPercent,
                    barColor = CoralPop
                )
            }
        }

        // Recent Compatibility History Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PorcelainCard,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = VioletPrimary
                    )
                    Text(
                        text = "سجل المقارنات الأخيرة",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkDark
                    )
                }

                if (stats.matchHistory.isEmpty()) {
                    Text(
                        text = "لم تكمل أي مقارنة بعد — ابدأ تحدياً وشاركه مع صديقك ليظهر هنا!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted
                    )
                } else {
                    stats.matchHistory.take(5).forEach { entry ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = VioletSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${entry.playerAName} × ${entry.playerBName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = InkDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${entry.pack.emoji} ${entry.pack.titleAr} • ${entry.chemistryTitle}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = InkMuted
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (entry.percentage >= 70) MintAccent else VioletPrimary
                                ) {
                                    Text(
                                        text = "${entry.percentage}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextLight,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Badges Showcase Card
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
                        text = "الشارات المتاحة",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkDark
                    )
                }

                VibeBadge.entries.forEach { badge ->
                    val unlocked = badge.id in stats.unlockedBadgeIds
                    Surface(
                        shape = RoundedCornerShape(16.dp),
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
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        VibeSecondaryButton(
            text = "تصفير النقاط والشارات",
            icon = Icons.Rounded.RestartAlt,
            onClick = { showConfirmReset = true },
            borderColor = CoralPop.copy(alpha = 0.6f),
            contentColor = CoralPop,
            modifier = Modifier.testTag("reset_stats_button")
        )
    }

    if (showConfirmReset) {
        AlertDialog(
            onDismissRequest = { showConfirmReset = false },
            containerColor = PorcelainCard,
            titleContentColor = InkDark,
            textContentColor = InkMuted,
            title = {
                Text(
                    text = "تصفير الإحصائيات؟",
                    style = MaterialTheme.typography.headlineMedium
                )
            },
            text = {
                Text(
                    text = "سيتم تصفير رصيد النقاط والشارات والسجل على هذا الجهاز.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmReset = false
                        onResetStats()
                    },
                    modifier = Modifier.testTag("confirm_reset_stats_button")
                ) {
                    Text(
                        text = "نعم، صفّر",
                        style = MaterialTheme.typography.labelLarge,
                        color = CoralPop
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmReset = false }) {
                    Text(
                        text = "إلغاء",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkMuted
                    )
                }
            }
        )
    }
}

@Composable
private fun TraitProgressRow(
    label: String,
    percent: Int,
    barColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = InkDark,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.labelLarge,
                color = barColor,
                fontWeight = FontWeight.Bold
            )
        }
        LinearProgressIndicator(
            progress = { (percent / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = barColor,
            trackColor = PorcelainMuted,
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
private fun ProfileStatColumn(value: String, label: String) {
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
