package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.VibePack
import com.example.ui.components.VibePackCard
import com.example.ui.components.VibePrimaryButton
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.TextMutedOnDark
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.WarmOffWhite

@Composable
fun PacksDestination(
    selectedPack: VibePack,
    playerName: String,
    onSelectPack: (VibePack) -> Unit,
    onStartWithPack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ForestElevated,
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
                        color = TextOnDark
                    )
                    Text(
                        text = "اختر الباقة التي تناسب جلستكم الآن (10 أسئلة لكل باقة)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMutedOnDark
                    )
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = EmeraldBright.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "${VibePack.standardPacks.size} حزم",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldBright,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = WarmOffWhite,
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
                "اعتماد «${selectedPack.titleAr}» وإدخال اسمك"
            } else {
                "ابدأ «${selectedPack.titleAr}» الآن"
            },
            icon = Icons.Rounded.Bolt,
            onClick = onStartWithPack,
            modifier = Modifier.testTag("packs_tab_start_button")
        )
    }
}
