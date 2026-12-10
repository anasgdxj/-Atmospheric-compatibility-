package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.model.ChallengePayload
import com.example.model.QuizPlayMode
import com.example.ui.components.VibePrimaryButton
import com.example.ui.components.VibeScreenScaffold
import com.example.ui.theme.CoralPop
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MintBright
import com.example.ui.theme.PorcelainBorder
import com.example.ui.theme.PorcelainCard
import com.example.ui.theme.PorcelainMuted
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextLight
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletSoft

@Composable
fun PartnerJoinScreen(
    challenge: ChallengePayload,
    partnerName: String,
    nameError: String?,
    isSimulationMode: Boolean,
    selectedPlayMode: QuizPlayMode,
    onSelectPlayMode: (QuizPlayMode) -> Unit,
    onPartnerNameChanged: (String) -> Unit,
    onStartPartnerQuiz: () -> Unit,
    onBack: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val packTitle = challenge.customPackTitle?.takeIf { it.isNotBlank() } ?: challenge.pack.titleAr
    val packEmoji = challenge.customPackEmoji?.takeIf { it.isNotBlank() } ?: challenge.pack.emoji
    val qCount = challenge.customQuestions.ifEmpty { null }?.size ?: challenge.answers.size

    BackHandler(onBack = onBack)

    VibeScreenScaffold {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("partner_join_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "رجوع",
                        tint = TextLight
                    )
                }

                if (isSimulationMode) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = GoldSoft,
                        border = BorderStroke(1.dp, SolarGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Science,
                                contentDescription = null,
                                tint = InkDark
                            )
                            Text(
                                text = "وضع المحاكاة (الطرف الثاني)",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(26.dp),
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
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = VioletSoft
                    ) {
                        Text(
                            text = "$packEmoji $packTitle",
                            style = MaterialTheme.typography.labelLarge,
                            color = VioletPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Text(
                        text = "${challenge.creatorName} يتحداك في تطابق الأجواء!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkDark
                    )

                    Text(
                        text = if (selectedPlayMode == QuizPlayMode.GUESS_CREATOR) {
                            "التحدي العكسي: حاول تتوقع كيف جاوب ${challenge.creatorName} على هذه الـ $qCount أسئلة واثبت إنك تعرفه صح!"
                        } else {
                            "أجب عن نفس الـ $qCount أسئلة بصراحة لنحسب نسبة الكيمياء بينك وبين ${challenge.creatorName} ونطلع بطاقة النتيجة."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkMuted
                    )

                    // Play Mode Toggle (Normal vs Reverse Guess-My-Vibe Mode)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "اختر طريقة اللعب:",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkDark,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PlayModeChoiceCard(
                                emoji = "🤝",
                                title = "توافق الأجواء",
                                subtitle = "جاوب بذوقك",
                                selected = selectedPlayMode == QuizPlayMode.NORMAL,
                                onClick = { onSelectPlayMode(QuizPlayMode.NORMAL) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_normal_card")
                            )
                            PlayModeChoiceCard(
                                emoji = "🔮",
                                title = "التحدي العكسي",
                                subtitle = "خمّن إجاباته (+40)",
                                selected = selectedPlayMode == QuizPlayMode.GUESS_CREATOR,
                                onClick = { onSelectPlayMode(QuizPlayMode.GUESS_CREATOR) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_guess_card")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "اسمك أو لقبك (الطرف الثاني)",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkDark,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = partnerName,
                            onValueChange = onPartnerNameChanged,
                            singleLine = true,
                            isError = nameError != null,
                            placeholder = {
                                Text(
                                    text = "اكتب اسمك هنا...",
                                    color = InkMuted.copy(alpha = 0.7f)
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = VioletPrimary
                                )
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                    onStartPartnerQuiz()
                                }
                            ),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VioletPrimary,
                                unfocusedBorderColor = PorcelainBorder,
                                errorBorderColor = CoralPop,
                                focusedTextColor = InkDark,
                                unfocusedTextColor = InkDark,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("partner_name_input")
                        )

                        if (nameError != null) {
                            Text(
                                text = nameError,
                                style = MaterialTheme.typography.labelMedium,
                                color = CoralPop
                            )
                        }
                    }

                    VibePrimaryButton(
                        text = if (selectedPlayMode == QuizPlayMode.GUESS_CREATOR) {
                            "ابدأ التخمين وتحدّ ${challenge.creatorName} 🔮"
                        } else {
                            "ابدأ الأسئلة وقارن النتيجة"
                        },
                        icon = Icons.Rounded.Bolt,
                        onClick = {
                            focusManager.clearFocus()
                            onStartPartnerQuiz()
                        },
                        modifier = Modifier.testTag("start_partner_quiz_button")
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "💡 تلميح: كل إجابات ${challenge.creatorName} مخفية الآن ولن تظهر إلا بعد ما تخلص الأسئلة!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MintBright,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun PlayModeChoiceCard(
    emoji: String,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) VioletSoft else PorcelainMuted,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) VioletPrimary else PorcelainBorder),
        onClick = onClick,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = emoji, style = MaterialTheme.typography.titleLarge)
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = InkDark,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) VioletPrimary else InkMuted
            )
        }
    }
}
