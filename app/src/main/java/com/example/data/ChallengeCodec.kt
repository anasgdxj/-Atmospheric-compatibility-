package com.example.data

import android.net.Uri
import android.util.Base64
import com.example.model.ChallengePayload
import com.example.model.CompatibilityResult
import com.example.model.MatchPoint
import com.example.model.VibePack
import org.json.JSONArray
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import kotlin.math.roundToInt

object ChallengeCodec {

    private const val CODE_PREFIX = "VM1-"
    private const val SHARE_BASE_URL = "https://vibematch-challenge.anasgdxj.workers.dev/c?d="

    fun encodeToken(payload: ChallengePayload): String {
        val json = JSONObject().apply {
            put("n", payload.creatorName.trim())
            put("p", payload.pack.id)
            put("a", JSONArray(payload.answers))
        }
        val bytes = json.toString().toByteArray(StandardCharsets.UTF_8)
        val encoded = Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        return "$CODE_PREFIX$encoded"
    }

    fun buildShareUrl(payload: ChallengePayload): String {
        val token = encodeToken(payload)
        return "$SHARE_BASE_URL${Uri.encode(token)}"
    }

    fun decodeFromInput(rawInput: String): ChallengePayload? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null

        val extractedToken = when {
            trimmed.contains("d=") -> {
                val uri = runCatching { Uri.parse(trimmed) }.getOrNull()
                uri?.getQueryParameter("d")
                    ?: trimmed.substringAfter("d=").substringBefore("&")
            }
            trimmed.contains("#") -> trimmed.substringAfter("#")
            else -> trimmed
        }.let { Uri.decode(it).trim() }

        val cleanBase64 = extractedToken.removePrefix(CODE_PREFIX)
        return runCatching {
            val decodedBytes = Base64.decode(cleanBase64, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val json = JSONObject(String(decodedBytes, StandardCharsets.UTF_8))
            val name = json.optString("n").trim()
            val packId = json.optString("p")
            val answersJson = json.optJSONArray("a") ?: return null
            val answers = buildList {
                for (i in 0 until answersJson.length()) {
                    add(answersJson.getInt(i))
                }
            }
            val pack = VibePack.entries.firstOrNull { it.id == packId } ?: return null
            val expectedCount = VibePackRepository.getQuestions(pack).size
            if (name.isEmpty() || name.length > 50 || answers.size != expectedCount) return null
            if (answers.any { it !in 0..3 }) return null
            ChallengePayload(creatorName = name, pack = pack, answers = answers)
        }.getOrNull()
    }

    fun calculateResult(
        payload: ChallengePayload,
        playerBName: String,
        playerBAnswers: List<Int>
    ): CompatibilityResult {
        val questions = VibePackRepository.getQuestions(payload.pack)
        val allPoints = questions.mapIndexed { index, q ->
            val aIdx = payload.answers.getOrElse(index) { 0 }.coerceIn(0, q.options.lastIndex)
            val bIdx = playerBAnswers.getOrElse(index) { 0 }.coerceIn(0, q.options.lastIndex)
            val optA = q.options[aIdx]
            val optB = q.options[bIdx]
            MatchPoint(
                questionPrompt = q.promptAr,
                topicTag = q.topicTagAr,
                playerAChoice = "${optA.emoji} ${optA.labelAr}",
                playerBChoice = "${optB.emoji} ${optB.labelAr}",
                isMatch = aIdx == bIdx
            )
        }

        val matches = allPoints.filter { it.isMatch }
        val diffs = allPoints.filter { !it.isMatch }
        val rawPercent = ((matches.size.toDouble() / questions.size.coerceAtLeast(1)) * 100.0).roundToInt()

        val (title, subtitle) = when {
            rawPercent >= 85 -> "توأم أرواح بالأجواء" to "تناغم خيالي! أفكاركم ومودكم متقارب لدرجة تخوّف من كثر التشابه."
            rawPercent >= 65 -> "كيمياء عالية وموجة واحدة" to "تفهمون بعض بسهولة، والاختلافات البسيطة بينكم تزيد الجو حلاوة."
            rawPercent >= 45 -> "نصف متطابق ونصف مفاجآت" to "تتفقون في الأساسيات، وكل واحد عنده لمسة مختلفة تكسر الروتين."
            rawPercent >= 25 -> "أضداد تثير الفضول" to "اختلافكم واضح، لكن هذا بالضبط اللي يخلي سواليفكم ما تخلص!"
            else -> "عوالم مختلفة تماماً" to "كل واحد فيكم عايش في مجرة، لكن المفارقة إنكم تستمتعون باكتشاف بعض!"
        }

        val vipSummary = when (payload.pack) {
            VibePack.FRIENDS ->
                "تحليل ديناميكية الصداقة بين ${payload.creatorName} و$playerBName يكشف توازناً في طاقة الطلعات واتخاذ القرار العفوي."
            VibePack.COUPLES ->
                "خريطة المشاعر بين ${payload.creatorName} و$playerBName توضح كيف يتكامل أسلوب التعبير والاحتواء في الأوقات الهادئة والصعبة."
            VibePack.TRENDING ->
                "بصمة المزاج اليومي بين ${payload.creatorName} و$playerBName تبرز نقاط التقاء الكوميديا وردود الفعل السريعة."
            VibePack.REAL_FRIENDSHIP ->
                "مؤشر الثقة والوفاء بين ${payload.creatorName} و$playerBName يوضح طريقة تعاملكما في المواقف الحساسة وحفظ الأسرار."
            VibePack.TRAVEL_HANGOUT ->
                "توافق السفر بين ${payload.creatorName} و$playerBName يكشف انسجامكما في الميزانية، التخطيط، وروح المغامرة."
            VibePack.BOLD_TOUGH ->
                "تحليل الصراحة والقرارات المصيرية بين ${payload.creatorName} و$playerBName يعكس عمق التقارب في القيم والحدود."
            VibePack.WEEKLY_CHALLENGE ->
                "بصمة تحدي الأسبوع بين ${payload.creatorName} و$playerBName تجمع لحظاتكما الموسمية وتوضح تناغم طاقتكما الحالية."
        }

        val vipTip = if (diffs.isNotEmpty()) {
            "نصيحة التقارب: انتبها لنقطة «${diffs.first().topicTag}» — التفاهم فيها يرفع التوافق بنسبة أكبر في مواقفكم الجاية."
        } else {
            "نصيحة التقارب: جربوا تحدي باقة جديدة معاً لاكتشاف جوانب ما سبق فتحتوها في سواليفكم!"
        }

        return CompatibilityResult(
            playerAName = payload.creatorName,
            playerBName = playerBName.trim(),
            pack = payload.pack,
            percentage = rawPercent,
            chemistryTitle = title,
            chemistrySubtitle = subtitle,
            matchesCount = matches.size,
            totalQuestions = questions.size,
            topMatches = matches.take(3),
            topDifferences = diffs.take(3),
            vipTeaserSummary = vipSummary,
            vipDeepTip = vipTip
        )
    }
}
