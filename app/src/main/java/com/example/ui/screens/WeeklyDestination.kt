package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PlayerStatsSnapshot
import com.example.model.VibePack
import com.example.ui.components.VibePrimaryButton
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintBright
import com.example.ui.theme.PorcelainCard
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.VioletSoft
import com.example.util.WeeklyCountdown

@Composable
fun WeeklyDestination(
    stats: PlayerStatsSnapshot,
    weeklyCountdown: WeeklyCountdown,
    onStartWeeklyChallenge: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val weeklyCompleted = stats.completedWeeklyId == weeklyCountdown.weekId

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MidnightSurface,
            border = BorderStroke(1.5.dp, SolarGold.copy(alpha = 0.85f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("weekly_challenge_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(MidnightSurface, MidnightDeep)
                        )
                    )
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = SolarGold
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MidnightDeep,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "تحدي الأسبوع",
                                style = MaterialTheme.typography.labelLarge,
                                color = MidnightDeep,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = MidnightBase
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MintBright,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "متبقي ${weeklyCountdown.formattedRemainingAr}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextLight
                            )
                        }
                    }
                }

                Text(
                    text = VibePack.WEEKLY_CHALLENGE.titleAr,
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextLight
                )

                Text(
                    text = VibePack.WEEKLY_CHALLENGE.subtitleAr,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextMutedLight
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GoldSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (weeklyCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (weeklyCompleted) MintAccent else SolarGold
                        )
                        Text(
                            text = if (weeklyCompleted) {
                                "أنجزت تحدي هذا الأسبوع بنجاح ✓ — يمكنك إعادة التحدي ومشاركة رابط جديد مع أصدقائك"
                            } else {
                                "المكافأة: شارة «بطل الأسبوع» 🏆 + 120 نقطة إضافية عند الإكمال"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                VibePrimaryButton(
                    text = "ابدأ تحدي الأسبوع",
                    icon = Icons.Rounded.EmojiEvents,
                    onClick = onStartWeeklyChallenge,
                    containerColor = SolarGold,
                    contentColor = MidnightDeep,
                    modifier = Modifier.testTag("start_weekly_challenge_button")
                )
            }
        }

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
                Text(
                    text = "محاور تحدي هذا الأسبوع",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkDark
                )
                WeeklyTopicRow(emoji = "☕", title = "طقوس الشتاء والقهوة وأيام الإجازة")
                WeeklyTopicRow(emoji = "📸", title = "أسرار ألبوم الصور والذكريات العفوية")
                WeeklyTopicRow(emoji = "🔋", title = "طاقتك الحالية والأهداف الأسبوعية")
            }
        }
    }
}

@Composable
private fun WeeklyTopicRow(emoji: String, title: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = VioletSoft,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = emoji, style = MaterialTheme.typography.titleLarge)
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = InkDark,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
