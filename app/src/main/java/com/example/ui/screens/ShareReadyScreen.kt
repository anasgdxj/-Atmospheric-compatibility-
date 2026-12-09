package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlayerStatsSnapshot
import com.example.model.ChallengePayload
import com.example.model.PointsRewardSummary
import com.example.ui.components.RewardEarnedBanner
import com.example.ui.components.SoundMuteIconButton
import com.example.ui.components.VibePrimaryButton
import com.example.ui.components.VibeScreenScaffold
import com.example.ui.components.VibeSecondaryButton
import com.example.ui.theme.CoralContrast
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVibrant
import com.example.ui.theme.ForestDark
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.WarmOffWhite
import com.example.ui.theme.WarmSandMuted

@Composable
fun ShareReadyScreen(
    payload: ChallengePayload,
    shareUrl: String,
    shareCode: String,
    rewardSummary: PointsRewardSummary,
    stats: PlayerStatsSnapshot,
    onToggleMute: () -> Unit,
    onCopyLink: (String) -> Unit,
    onShareChallenge: (String) -> Unit,
    onSimulatePartnerB: () -> Unit,
    onResetHome: () -> Unit
) {
    var copiedLink by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    BackHandler(onBack = onResetHome)

    VibeScreenScaffold {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onResetHome,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(ForestElevated)
                        .testTag("share_back_home_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "العودة للرئيسية",
                        tint = TextOnDark
                    )
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = ForestElevated
                ) {
                    Text(
                        text = "${payload.pack.emoji} ${payload.pack.titleAr}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextOnDark,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                SoundMuteIconButton(
                    isMuted = stats.isMuted,
                    onToggleMute = onToggleMute
                )
            }

            RewardEarnedBanner(
                reward = rewardSummary,
                totalPoints = stats.points
            )

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = WarmOffWhite,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(EmeraldSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🎯",
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }

                        Column {
                            Text(
                                text = stringResource(id = R.string.share_ready_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = InkPrimary
                            )
                            Text(
                                text = "أتممت 10/10 أسئلة بنجاح يا ${payload.creatorName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary
                            )
                        }
                    }

                    Text(
                        text = "أرسل هذا الرابط لصديقك أو شريكك حتى يجاوب على نفس الأسئلة وتظهر نسبة التوافق بينكم فوراً:",
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkSecondary
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = WarmSandMuted,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "رابط التحدي الخاص بك:",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = shareUrl,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ForestDark,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "الكود المختصر: ${shareCode.take(24)}...",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldVibrant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VibePrimaryButton(
                            text = if (copiedLink) "تم نسخ الرابط!" else stringResource(id = R.string.copy_link),
                            icon = if (copiedLink) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            onClick = {
                                copiedLink = true
                                onCopyLink(shareUrl)
                            },
                            containerColor = if (copiedLink) ForestDark else EmeraldVibrant,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_link_button")
                        )

                        VibePrimaryButton(
                            text = "مشاركة",
                            icon = Icons.Rounded.Share,
                            onClick = { onShareChallenge(shareUrl) },
                            containerColor = CoralContrast,
                            modifier = Modifier
                                .weight(0.85f)
                                .testTag("share_link_button")
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ForestElevated,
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
                            imageVector = Icons.Rounded.Science,
                            contentDescription = null,
                            tint = EmeraldBright
                        )
                        Text(
                            text = "تجربة فورية على نفس الجهاز",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextOnDark,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "أو ناول الجوال لصديقك الآن وجرّبوا المقارنة مباشرة بدون انتظار!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextOnDark.copy(alpha = 0.85f)
                    )

                    VibePrimaryButton(
                        text = stringResource(id = R.string.simulate_partner),
                        icon = Icons.Rounded.Science,
                        onClick = onSimulatePartnerB,
                        containerColor = WarmOffWhite,
                        contentColor = ForestDark,
                        modifier = Modifier.testTag("simulate_partner_button")
                    )
                }
            }

            VibeSecondaryButton(
                text = "إنشاء تحدٍ جديد من البداية",
                icon = Icons.Rounded.Home,
                onClick = onResetHome,
                modifier = Modifier.testTag("share_new_challenge_button")
            )
        }
    }
}
