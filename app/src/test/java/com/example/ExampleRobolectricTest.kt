package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ChallengeCodec
import com.example.data.VibePackRepository
import com.example.model.ChallengePayload
import com.example.model.VibePack
import com.example.util.WeeklyChallengeTimer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read arabic app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("تطابق الأجواء", appName)
    }

    @Test
    fun `all 6 standard packs and weekly challenge pack have 10 questions with 4 options each`() {
        assertEquals(6, VibePack.standardPacks.size)
        VibePack.entries.forEach { pack ->
            val questions = VibePackRepository.getQuestions(pack)
            assertEquals(10, questions.size)
            questions.forEach { q ->
                assertEquals(4, q.options.size)
                assertTrue(q.promptAr.isNotBlank())
                assertTrue(q.topicTagAr.isNotBlank())
            }
        }
    }

    @Test
    fun `challenge url roundtrip and compatibility score calculation for new packs`() {
        val answersA = listOf(0, 1, 2, 3, 0, 1, 2, 3, 0, 1)
        val payload = ChallengePayload(
            creatorName = "سارة",
            pack = VibePack.WEEKLY_CHALLENGE,
            answers = answersA
        )
        val url = ChallengeCodec.buildShareUrl(payload)
        assertTrue(url.startsWith("https://vibematch-challenge.pages.dev/c?d="))
        val decoded = ChallengeCodec.decodeFromInput(url)
        assertNotNull(decoded)
        assertEquals("سارة", decoded?.creatorName)
        assertEquals(VibePack.WEEKLY_CHALLENGE, decoded?.pack)
        assertEquals(answersA, decoded?.answers)
        assertEquals(null, ChallengeCodec.decodeFromInput("vibematch://challenge?d=invalid-token"))

        val answersB = listOf(0, 1, 2, 3, 0, 1, 2, 3, 1, 2) // 8 matches = 80%
        val result = ChallengeCodec.calculateResult(decoded!!, "فهد", answersB)
        assertEquals(80, result.percentage)
        assertEquals(8, result.matchesCount)
        assertEquals(3, result.topMatches.size)
        assertEquals(2, result.topDifferences.size)
    }

    @Test
    fun `weekly countdown returns valid weekId and formatted string`() {
        val countdown = WeeklyChallengeTimer.currentCountdown()
        assertTrue(countdown.weekId.contains("-W"))
        assertTrue(countdown.formattedRemainingAr.isNotBlank())
    }
    @Test
    fun `challenge decoder rejects an unknown pack id`() {
        val payload = ChallengePayload(
            creatorName = "سارة",
            pack = VibePack.FRIENDS,
            answers = listOf(0, 1, 2, 3, 0, 1, 2, 3, 0, 1)
        )
        val invalidJson = """{"n":"سارة","p":"invalid_pack","a":[0,1,2,3,0,1,2,3,0,1]}"""
        val invalidToken = android.util.Base64.encodeToString(
            invalidJson.toByteArray(Charsets.UTF_8),
            android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING
        )
        assertEquals(null, ChallengeCodec.decodeFromInput("VM1-$invalidToken"))

        val invalidAnswersJson = """{"n":"سارة","p":"friends","a":[0,1,2,3,0,1,2,3,0,4]}"""
        val invalidAnswersToken = android.util.Base64.encodeToString(
            invalidAnswersJson.toByteArray(Charsets.UTF_8),
            android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING
        )
        assertEquals(null, ChallengeCodec.decodeFromInput("VM1-$invalidAnswersToken"))
    }
}
