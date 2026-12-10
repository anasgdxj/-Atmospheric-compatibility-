package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlayerStatsSnapshot
import com.example.model.ChallengePayload
import com.example.model.PointsRewardSummary
import com.example.ui.components.QrCodeCard
import com.example.ui.components.RewardEarnedBanner
import com.example.ui.components.SoundMuteIconButton
import com.example.ui.components.VibeCelebrationOverlay
import com.example.ui.components.VibePrimaryButton
import com.example.ui.components.VibeScreenScaffold
import com.example.ui.components.VibeSecondaryButton
import com.example.ui.theme.CoralPop
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintBright
import com.example.ui.theme.PorcelainBorder
import com.example.ui.theme.PorcelainCard
import com.example.ui.theme.PorcelainMuted
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletSoft

@Composable
fun ShareReadyScreen(
    payload: ChallengePayload,
    shareUrl: String,
    shareCode: String,
    rewardSummary: PointsRewardSummary,
    stats: PlayerStatsSnapshot,
    isSquadLoading: Boolean,
    onToggleMute: () -> Unit,
    onCopyLink: (String) -> Unit,
    onShareChallenge: (String) -> Unit,
    onConvertToSquad: (String) -> Unit,
    onSimulatePartnerB: () -> Unit,
    onResetHome: () -> Unit
) {
    var copiedLink by remember { mutableStateOf(false) }
    var showQrCode by remember { mutableStateOf(true) }
    var roomTitleInput by remember { mutableStateOf("شلة ${payload.creatorName}") }
    val scrollState = rememberScrollState()

    val packDisplayTitle = payload.customPackTitle?.takeIf { it.isNotBlank() }?.let { "✍️ $it" }
        ?: "${payload.pack.emoji} ${payload.pack.titleAr}"
    val qCount = payload.answers.size

    BackHandler(onBack = onResetHome)

    Box(modifier = Modifier.fillMaxSize()) {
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
                            .background(MidnightSurface)
                            .testTag("share_back_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "العودة للرئيسية",
                            tint = TextLight
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = MidnightSurface,
                        border = BorderStroke(1.dp, MidnightBorder)
                    ) {
                        Text(
                            text = packDisplayTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextLight,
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
                    color = PorcelainCard,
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
                                    .background(VioletSoft),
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
                                    color = InkDark
                                )
                                Text(
                                    text = "أتممت $qCount/$qCount أسئلة بنجاح يا ${payload.creatorName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted
                                )
                            }
                        }

                        Text(
                            text = "أرسل هذا الرابط أو امسح رمز QR مع صديقك حتى يجاوب على نفس الأسئلة وتظهر نسبة التوافق بينكم فوراً:",
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkMuted
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = PorcelainMuted,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "رابط التحدي الخاص بك:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkMuted,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = shareUrl,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkDark,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "الكود المختصر: ${shareCode.take(24)}...",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = VioletPrimary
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
                                containerColor = if (copiedLink) MintAccent else VioletPrimary,
                                contentColor = if (copiedLink) MidnightDeep else TextLight,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("copy_link_button")
                            )

                            VibePrimaryButton(
                                text = "مشاركة",
                                icon = Icons.Rounded.Share,
                                onClick = { onShareChallenge(shareUrl) },
                                containerColor = CoralPop,
                                modifier = Modifier
                                    .weight(0.85f)
                                    .testTag("share_link_button")
                            )
                        }

                        VibeSecondaryButton(
                            text = if (showQrCode) "إخفاء باركود QR" else "عرض باركود QR للمشاركة السريعة",
                            icon = Icons.Rounded.QrCode2,
                            onClick = { showQrCode = !showQrCode },
                            borderColor = PorcelainBorder,
                            contentColor = VioletPrimary,
                            modifier = Modifier.testTag("toggle_share_qr_button")
                        )

                        AnimatedVisibility(visible = showQrCode) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                QrCodeCard(
                                    content = shareUrl,
                                    caption = "خلّ صديقك يمسح الكود بكاميرا الجوال للفتح المباشر 📱"
                                )
                            }
                        }
                    }
                }

                // Convert to Squad Room Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MidnightSurface,
                    border = BorderStroke(1.dp, MintBright.copy(alpha = 0.55f)),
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
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = null,
                                tint = MintBright
                            )
                            Text(
                                text = "حوّلها إلى تحدي شلة جماعي 👥",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextLight,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "اجمع حتى 12 صديقاً في غرفة واحدة مع لوحة ترتيب مباشرة من الأعلى توافقاً!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMutedLight
                        )
                        OutlinedTextField(
                            value = roomTitleInput,
                            onValueChange = { roomTitleInput = it },
                            singleLine = true,
                            label = { Text("اسم غرفة الشلة", color = TextMutedLight) },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MintBright,
                                unfocusedBorderColor = MidnightBorder,
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedContainerColor = MidnightDeep,
                                unfocusedContainerColor = MidnightDeep
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        VibePrimaryButton(
                            text = if (isSquadLoading) "جاري إنشاء الغرفة..." else "فتح غرفة شلة حية 🚀",
                            icon = Icons.Rounded.Groups,
                            enabled = !isSquadLoading,
                            onClick = { onConvertToSquad(roomTitleInput) },
                            containerColor = MintAccent,
                            contentColor = MidnightDeep,
                            modifier = Modifier.testTag("convert_to_squad_button")
                        )
                    }
                }

                // Instant Simulation Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MidnightSurface,
                    border = BorderStroke(1.dp, MidnightBorder),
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
                                tint = MintBright
                            )
                            Text(
                                text = "تجربة فورية على نفس الجهاز",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextLight,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "أو ناول الجوال لصديقك الآن وجرّبوا المقارنة مباشرة بدون انتظار!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMutedLight
                        )

                        VibePrimaryButton(
                            text = stringResource(id = R.string.simulate_partner),
                            icon = Icons.Rounded.Science,
                            onClick = onSimulatePartnerB,
                            containerColor = PorcelainCard,
                            contentColor = InkDark,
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

        VibeCelebrationOverlay(triggerKey = payload)
    }
}
