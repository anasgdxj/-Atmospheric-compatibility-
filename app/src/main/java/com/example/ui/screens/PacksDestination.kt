package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CustomPackData
import com.example.model.VibePack
import com.example.ui.components.VibePackCard
import com.example.ui.components.VibePrimaryButton
import com.example.ui.components.VibeSecondaryButton
import com.example.ui.theme.CoralPop
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MintBright
import com.example.ui.theme.PorcelainBorder
import com.example.ui.theme.PorcelainCard
import com.example.ui.theme.PorcelainMuted
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.VioletBright
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletSoft

@Composable
fun PacksDestination(
    selectedPack: VibePack,
    selectedCustomPack: CustomPackData?,
    customPacks: List<CustomPackData>,
    timedModeEnabled: Boolean,
    playerName: String,
    onSelectPack: (VibePack) -> Unit,
    onSelectCustomPack: (CustomPackData) -> Unit,
    onDeleteCustomPack: (String) -> Unit,
    onOpenCustomPackBuilder: () -> Unit,
    onToggleTimedMode: () -> Unit,
    onPickRandomPack: () -> Unit,
    onStartWithPack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val activeTitle = if (selectedPack == VibePack.CUSTOM && selectedCustomPack != null) {
        selectedCustomPack.title
    } else {
        selectedPack.titleAr
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MidnightSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "مكتبة حزم الأسئلة",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextLight
                    )
                    Text(
                        text = "اختر الباقة أو أنشئ باقتك الخاصة!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMutedLight
                    )
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MintBright.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "${VibePack.standardPacks.size + customPacks.size} حزم",
                        style = MaterialTheme.typography.labelLarge,
                        color = MintBright,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Custom Pack Builder CTA Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = VioletPrimary.copy(alpha = 0.24f),
            border = BorderStroke(1.5.dp, VioletBright),
            onClick = onOpenCustomPackBuilder,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("packs_create_custom_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "✍️ أنشئ باقتك الخاصة",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextLight,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "اكتب 5 أسئلة من خيالك وتحدّ أصدقاءك بها",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedLight
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.AddCircle,
                    contentDescription = "إنشاء باقة",
                    tint = MintBright
                )
            }
        }

        // Saved Custom Packs List
        if (customPacks.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PorcelainCard,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "باقاتك المخصصة (${customPacks.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark,
                        fontWeight = FontWeight.Bold
                    )
                    customPacks.forEach { cp ->
                        val isSelected = selectedPack == VibePack.CUSTOM && selectedCustomPack?.id == cp.id
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) VioletSoft else PorcelainMuted,
                            border = BorderStroke(
                                if (isSelected) 2.dp else 1.dp,
                                if (isSelected) VioletPrimary else PorcelainBorder
                            ),
                            onClick = { onSelectCustomPack(cp) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(text = cp.emoji, style = MaterialTheme.typography.headlineMedium)
                                    Column {
                                        Text(
                                            text = cp.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = InkDark,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${cp.questions.size} أسئلة مخصصة",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = InkMuted
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "مختار",
                                            tint = VioletPrimary
                                        )
                                    }
                                    IconButton(onClick = { onDeleteCustomPack(cp.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "حذف الباقة",
                                            tint = CoralPop
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VibeSecondaryButton(
                text = "باقة عشوائية 🎲",
                icon = Icons.Rounded.Casino,
                onClick = onPickRandomPack,
                borderColor = CoralPop.copy(alpha = 0.7f),
                contentColor = CoralPop,
                modifier = Modifier
                    .weight(1f)
                    .testTag("packs_random_button")
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, if (timedModeEnabled) CoralPop else MidnightBorder),
                onClick = onToggleTimedMode,
                modifier = Modifier.testTag("packs_timed_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = if (timedModeEnabled) CoralPop else MintBright
                    )
                    Text(
                        text = "5ث",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextLight
                    )
                    Switch(
                        checked = timedModeEnabled,
                        onCheckedChange = { onToggleTimedMode() },
                        colors = SwitchDefaults.colors(checkedTrackColor = CoralPop)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PorcelainCard,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VibePack.standardPacks.forEach { pack ->
                    VibePackCard(
                        pack = pack,
                        selected = pack == selectedPack,
                        onClick = { onSelectPack(pack) }
                    )
                }
            }
        }

        VibePrimaryButton(
            text = if (playerName.isBlank()) {
                "اعتماد «$activeTitle» وإدخال اسمك"
            } else {
                "ابدأ «$activeTitle» الآن"
            },
            icon = Icons.Rounded.Bolt,
            onClick = onStartWithPack,
            modifier = Modifier.testTag("packs_tab_start_button")
        )
    }
}
