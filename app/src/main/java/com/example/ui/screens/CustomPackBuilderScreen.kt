package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Save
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.VibeOption
import com.example.model.VibeQuestion
import com.example.ui.components.VibePrimaryButton
import com.example.ui.components.VibeScreenScaffold
import com.example.ui.components.VibeSecondaryButton
import com.example.ui.theme.CoralPop
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MidnightBorder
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

private data class DraftQuestion(
    val prompt: String = "",
    val topicTag: String = "",
    val options: List<String> = listOf("", "", "", "")
)

@Composable
fun CustomPackBuilderScreen(
    hasCreatorName: Boolean,
    onSavePack: (title: String, emoji: String, questions: List<VibeQuestion>, startNow: Boolean) -> Unit,
    onBack: () -> Unit
) {
    val packEmojis = remember { listOf("✍️", "🔥", "💜", "😂", "⚡", "👑", "🎯", "☕") }
    val optionEmojis = remember { listOf("✨", "🔥", "💜", "🎯") }

    var title by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("✍️") }
    var activeQuestionIndex by remember { mutableIntStateOf(0) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val drafts = remember {
        mutableStateListOf(
            DraftQuestion(),
            DraftQuestion(),
            DraftQuestion(),
            DraftQuestion(),
            DraftQuestion()
        )
    }

    fun applyQuickTemplate() {
        if (title.isBlank()) title = "تحدي أسرارنا الخاصة"
        val samples = listOf(
            DraftQuestion("وش أكثر شيء يضحكني بدون سبب؟", "الضحك", listOf("مواقف محرجة 😂", "ميمز عشوائية 📱", "زلات اللسان 😜", "سواليف نص الليل 🌙")),
            DraftQuestion("لو ربحنا تذكرتين سفر فجأة وين نروح؟", "السفر", listOf("لندن أو باريس ✈️", "رحلة بر وتخييم ⛺", "دبي والرياض ⚡", "جزيرة هادئة 🏝️")),
            DraftQuestion("أول شيء أطلبه إذا رحنا كافيه؟", "القهوة", listOf("آيس سبانش لاتيه 🧊", "ماتشا باردة 🍵", "قهوة سوداء V60 ☕", "موهيتو منعش 🍋")),
            DraftQuestion("لو تأخرت عن موعدنا ساعة، وش يكون السبب؟", "المواعيد", listOf("نمت زيادة 😴", "زحمة الطريق 🚗", "تجهيز اللبس 👕", "نسيت الوقت بالسناب 📲")),
            DraftQuestion("أكثر صفة تصفني في الشلة؟", "الشخصية", listOf("راعي الفزعات 🤝", "صانع النكت 😂", "الهادئ الرايق 🎧", "المخطط للطلعات 🧭"))
        )
        samples.forEachIndexed { idx, q -> drafts[idx] = q }
        validationError = null
    }

    fun validateAndSave(startNow: Boolean) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) {
            validationError = "أدخل عنواناً لباقتك الخاصة أولاً."
            return
        }
        val firstIncomplete = drafts.indexOfFirst { d ->
            d.prompt.trim().isEmpty() || d.options.any { it.trim().isEmpty() }
        }
        if (firstIncomplete != -1) {
            activeQuestionIndex = firstIncomplete
            validationError = "أكمل السؤال رقم ${firstIncomplete + 1} وجميع اختياراته الـ 4."
            return
        }
        val finalQuestions = drafts.mapIndexed { idx, d ->
            VibeQuestion(
                id = idx + 1,
                promptAr = d.prompt.trim(),
                topicTagAr = d.topicTag.trim().ifBlank { "موقف ${idx + 1}" },
                options = d.options.mapIndexed { oIdx, label ->
                    VibeOption(id = oIdx, emoji = optionEmojis[oIdx], labelAr = label.trim())
                }
            )
        }
        onSavePack(cleanTitle, selectedEmoji, finalQuestions, startNow)
    }

    BackHandler(onBack = onBack)

    VibeScreenScaffold {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 10.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(MidnightSurface)
                            .testTag("custom_pack_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "رجوع",
                            tint = TextLight
                        )
                    }
                    Column {
                        Text(
                            text = "صانع الباقات الخاصة",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextLight
                        )
                        Text(
                            text = "اكتب 5 أسئلة وشاركها كرابط أو QR",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMutedLight
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = VioletPrimary.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, MintBright.copy(alpha = 0.6f)),
                    onClick = { applyQuickTemplate() },
                    modifier = Modifier.testTag("custom_pack_quick_fill_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            tint = MintBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "تعبئة ذكية",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextLight,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Pack Title & Emoji Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PorcelainCard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            validationError = null
                        },
                        singleLine = true,
                        label = { Text("عنوان الباقة") },
                        placeholder = { Text("مثال: أسئلة شلتنا السرية") },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VioletPrimary,
                            unfocusedBorderColor = PorcelainBorder,
                            focusedTextColor = InkDark,
                            unfocusedTextColor = InkDark,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_pack_title_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        packEmojis.forEach { em ->
                            val selected = em == selectedEmoji
                            Surface(
                                shape = CircleShape,
                                color = if (selected) VioletPrimary else PorcelainMuted,
                                border = if (selected) BorderStroke(2.dp, MintBright) else null,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable { selectedEmoji = em }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = em, style = MaterialTheme.typography.titleLarge)
                                }
                            }
                        }
                    }
                }
            }

            // Step selector strip Q1..Q5
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                drafts.forEachIndexed { idx, draft ->
                    val complete = draft.prompt.isNotBlank() && draft.options.all { it.isNotBlank() }
                    val active = idx == activeQuestionIndex
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            active -> VioletPrimary
                            complete -> MintAccent.copy(alpha = 0.25f)
                            else -> MidnightSurface
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                active -> MintBright
                                complete -> MintAccent
                                else -> MidnightBorder
                            }
                        ),
                        onClick = { activeQuestionIndex = idx },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_q_tab_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "س${idx + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextLight,
                                fontWeight = FontWeight.Bold
                            )
                            if (complete) {
                                Spacer(modifier = Modifier.width(3.dp))
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MintBright,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Active Question Editor Card
            val activeDraft = drafts[activeQuestionIndex]
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PorcelainCard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "تحرير السؤال ${activeQuestionIndex + 1} من 5",
                        style = MaterialTheme.typography.titleMedium,
                        color = VioletPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = activeDraft.prompt,
                        onValueChange = { text ->
                            drafts[activeQuestionIndex] = activeDraft.copy(prompt = text)
                            validationError = null
                        },
                        label = { Text("نص السؤال") },
                        placeholder = { Text("اكتب السؤال هنا...") },
                        maxLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VioletPrimary,
                            unfocusedBorderColor = PorcelainBorder,
                            focusedTextColor = InkDark,
                            unfocusedTextColor = InkDark,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_q_prompt_input")
                    )

                    OutlinedTextField(
                        value = activeDraft.topicTag,
                        onValueChange = { text ->
                            drafts[activeQuestionIndex] = activeDraft.copy(topicTag = text)
                        },
                        singleLine = true,
                        label = { Text("الوسم (اختياري)") },
                        placeholder = { Text("مثال: الصداقة، السفر...") },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VioletPrimary,
                            unfocusedBorderColor = PorcelainBorder,
                            focusedTextColor = InkDark,
                            unfocusedTextColor = InkDark,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    activeDraft.options.forEachIndexed { oIdx, optText ->
                        OutlinedTextField(
                            value = optText,
                            onValueChange = { text ->
                                val nextOpts = activeDraft.options.toMutableList()
                                nextOpts[oIdx] = text
                                drafts[activeQuestionIndex] = activeDraft.copy(options = nextOpts)
                                validationError = null
                            },
                            singleLine = true,
                            label = { Text("${optionEmojis[oIdx]} الخيار ${oIdx + 1}") },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VioletPrimary,
                                unfocusedBorderColor = PorcelainBorder,
                                focusedTextColor = InkDark,
                                unfocusedTextColor = InkDark,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_q_option_$oIdx")
                        )
                    }
                }
            }

            if (validationError != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CoralPop.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, CoralPop),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextLight,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            VibePrimaryButton(
                text = if (hasCreatorName) "حفظ الباقة وبدء التحدي 🚀" else "حفظ الباقة والعودة",
                icon = Icons.Rounded.Save,
                onClick = { validateAndSave(startNow = hasCreatorName) },
                modifier = Modifier.testTag("save_custom_pack_button")
            )

            if (hasCreatorName) {
                Spacer(modifier = Modifier.height(2.dp))
                VibeSecondaryButton(
                    text = "حفظ في مكتبتي فقط",
                    onClick = { validateAndSave(startNow = false) }
                )
            }
        }
    }
}
