package com.example.firebase

import android.util.Log
import com.example.model.AiVipReport
import com.example.model.CompatibilityResult
import com.example.model.QuizPlayMode
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "VibeAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class VibeAiRepository {

    private val vipSchema = Schema.obj(
        properties = mapOf(
            "communicationDynamic" to Schema.string(
                description = "Arabic analysis (2-3 crisp sentences) describing how the two communicate and make decisions together."
            ),
            "hiddenStrength" to Schema.string(
                description = "Arabic highlight (1-2 sentences) explaining the hidden strength of their vibe."
            ),
            "weeklySharedChallenge" to Schema.string(
                description = "Fun concrete Arabic mini-activity or challenge they can do together this week."
            ),
            "compatibilityAdvice" to Schema.string(
                description = "Warm practical Arabic advice referencing their real differing points."
            )
        )
    )

    private val systemPrompt = content {
        text(
            "أنت محلل علاقات وشخصيات شبابي محترف تتحدث العربية العصرية السلسة (باللهجة البيضاء الواضحة). " +
                "مهمتك تقديم تقرير كيمياء وتوافق ممتع، صادق، ولطيف بين شخصين بناءً على إجاباتهما الحقيقية في اختبار تطابق الأجواء."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = vipSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generateVipAnalysis(
        result: CompatibilityResult,
        onStreamChunk: (Int) -> Unit = {}
    ): AiVipReport {
        val packLabel = result.customPackTitle?.takeIf { it.isNotBlank() } ?: result.pack.titleAr
        val modeDesc = if (result.playMode == QuizPlayMode.GUESS_CREATOR) {
            "وضع التحدي العكسي (الطرف الثاني يحاول تخمين إجابات الأول)"
        } else {
            "وضع مقارنة الأجواء والشخصية"
        }

        val matchesText = result.topMatches.joinToString("\n") {
            "- ${it.topicTag}: اتفقا على (${it.playerAChoice})"
        }.ifBlank { "- لا توجد نقاط تطابق بارزة" }

        val diffsText = result.topDifferences.joinToString("\n") {
            "- ${it.topicTag}: ${result.playerAName} اختار (${it.playerAChoice}) بينما ${result.playerBName} اختار (${it.playerBChoice})"
        }.ifBlank { "- تطابق كامل بدون اختلافات تذكر" }

        val prompt = buildString {
            appendLine("حلّل نتيجة اختبار تطابق الأجواء التالية:")
            appendLine("الطرف الأول: ${result.playerAName}")
            appendLine("الطرف الثاني: ${result.playerBName}")
            appendLine("الباقة: $packLabel")
            appendLine("الوضع: $modeDesc")
            appendLine("نسبة التطابق: ${result.percentage}% (${result.matchesCount} من ${result.totalQuestions})")
            appendLine("عنوان النتيجة: ${result.chemistryTitle}")
            appendLine("أبرز نقاط التطابق:")
            appendLine(matchesText)
            appendLine("أبرز نقاط الاختلاف:")
            appendLine(diffsText)
        }

        val rawJson = runWithFallback { model ->
            val buffer = StringBuilder()
            var receivedChars = 0
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    receivedChars += delta.length
                    onStreamChunk(receivedChars)
                }
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("لم يرجع نموذج الذكاء الاصطناعي أي تحليل.")
        }

        val json = JSONObject(rawJson)
        return AiVipReport(
            communicationDynamic = json.getString("communicationDynamic"),
            hiddenStrength = json.getString("hiddenStrength"),
            weeklySharedChallenge = json.getString("weeklySharedChallenge"),
            compatibilityAdvice = json.getString("compatibilityAdvice")
        )
    }
}
