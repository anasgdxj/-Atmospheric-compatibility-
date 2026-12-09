package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PlayerStatsSnapshot
import com.example.model.VibeBadge
import com.example.ui.components.VibeSecondaryButton
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.CoralContrast
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVibrant
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.TextMutedOnDark
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmOffWhite
import com.example.ui.theme.WarmSandMuted

@Composable
fun BadgesDestination(
    stats: PlayerStatsSnapshot,
    onResetStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var showConfirmReset by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Points & Activity Summary Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ForestElevated,
            border = BorderStroke(1.dp, EmeraldVibrant.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = AmberHighlight
                    )
                    Text(
                        text = "ملفك وإنجازاتك",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextOnDark
                    )
                }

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
            }
        }

        // Badges Showcase Card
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "الشارات المتاحة",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary
                )

                VibeBadge.entries.forEach { badge ->
                    val unlocked = badge.id in stats.unlockedBadgeIds
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (unlocked) EmeraldSoft.copy(alpha = 0.65f) else WarmSandMuted,
                        border = BorderStroke(
                            1.dp,
                            if (unlocked) EmeraldVibrant else WarmBorder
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
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = badge.descriptionAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary
                                )
                            }
                            Icon(
                                imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                                contentDescription = if (unlocked) "مفتوحة" else "مقفلة",
                                tint = if (unlocked) EmeraldVibrant else InkSecondary,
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
            borderColor = CoralContrast.copy(alpha = 0.6f),
            contentColor = CoralContrast,
            modifier = Modifier.testTag("reset_stats_button")
        )
    }

    if (showConfirmReset) {
        AlertDialog(
            onDismissRequest = { showConfirmReset = false },
            containerColor = WarmOffWhite,
            titleContentColor = InkPrimary,
            textContentColor = InkSecondary,
            title = {
                Text(
                    text = "تصفير الإحصائيات؟",
                    style = MaterialTheme.typography.headlineMedium
                )
            },
            text = {
                Text(
                    text = "سيتم تصفير رصيد النقاط والشارات المفتوحة على هذا الجهاز.",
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
                        color = CoralContrast
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmReset = false }) {
                    Text(
                        text = "إلغاء",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkSecondary
                    )
                }
            }
        )
    }
}

@Composable
private fun ProfileStatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = EmeraldBright,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextMutedOnDark
        )
    }
}
