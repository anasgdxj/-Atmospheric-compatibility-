package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import com.example.ui.components.VibePrimaryButton
import com.example.ui.components.VibeScreenScaffold
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CoralContrast
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVibrant
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmOffWhite

@Composable
fun PartnerJoinScreen(
    challenge: ChallengePayload,
    partnerName: String,
    nameError: String?,
    isSimulationMode: Boolean,
    onPartnerNameChanged: (String) -> Unit,
    onStartPartnerQuiz: () -> Unit,
    onBack: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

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
                        tint = TextOnDark
                    )
                }

                if (isSimulationMode) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = AmberSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Science,
                                contentDescription = null,
                                tint = InkPrimary
                            )
                            Text(
                                text = "وضع المحاكاة (الطرف الثاني)",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(26.dp),
                color = WarmOffWhite,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = EmeraldSoft
                    ) {
                        Text(
                            text = "${challenge.pack.emoji} ${challenge.pack.titleAr}",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldVibrant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Text(
                        text = "${challenge.creatorName} يتحداك في تطابق الأجواء!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkPrimary
                    )

                    Text(
                        text = "أجب عن نفس الـ 10 أسئلة بصراحة لنحسب نسبة الكيمياء بينك وبين ${challenge.creatorName} ونطلع بطاقة النتيجة.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkSecondary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "اسمك أو لقبك (الطرف الثاني)",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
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
                                    color = InkSecondary.copy(alpha = 0.7f)
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = EmeraldVibrant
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
                                focusedBorderColor = EmeraldVibrant,
                                unfocusedBorderColor = WarmBorder,
                                errorBorderColor = CoralContrast,
                                focusedTextColor = InkPrimary,
                                unfocusedTextColor = InkPrimary,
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
                                color = CoralContrast
                            )
                        }
                    }

                    VibePrimaryButton(
                        text = "ابدأ الأسئلة وقارن النتيجة",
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
                color = ForestElevated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "تلميح: كل إجابات ${challenge.creatorName} مخفية الآن ولن تظهر إلا بعد ما تخلص الأسئلة العشرة!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextOnDark,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}
