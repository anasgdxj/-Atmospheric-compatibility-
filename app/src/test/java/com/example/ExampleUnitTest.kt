package com.example

import com.example.data.ChallengeCodec
import com.example.data.VibePackRepository
import com.example.model.CardReactionSticker
import com.example.model.CardThemeStyle
import com.example.model.ChallengePayload
import com.example.model.PersonalityTraits
import com.example.model.QuizPlayMode
import com.example.model.VibeAvatar
import com.example.model.VibeBadge
import com.example.model.VibeOption
import com.example.model.VibePack
import com.example.model.VibeQuestion
import com.example.model.VibeRankCalculator
import com.example.util.WeeklyChallengeTimer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `all standard and weekly packs contain 10 valid questions with 4 options each`() {
        assertEquals(6, VibePack.standardPacks.size)
        VibePack.entries.filter { it != VibePack.CUSTOM }.forEach { pack ->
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
    fun `calculateResult populates allPoints along with top matches and differences`() {
        val payload = ChallengePayload(
            creatorName = "سارة",
            pack = VibePack.FRIENDS,
            answers = listOf(0, 1, 2, 3, 0, 1, 2, 3, 0, 1)
        )
        val answersB = listOf(0, 1, 2, 3, 0, 1, 2, 3, 1, 2)
        val result = ChallengeCodec.calculateResult(payload, "فهد", answersB)

        assertEquals(80, result.percentage)
        assertEquals(8, result.matchesCount)
        assertEquals(10, result.totalQuestions)
        assertEquals(10, result.allPoints.size)
        assertEquals(8, result.allPoints.count { it.isMatch })
        assertEquals(2, result.allPoints.count { !it.isMatch })
        assertEquals(3, result.topMatches.size)
        assertEquals(2, result.topDifferences.size)
    }

    @Test
    fun `guess creator mode and custom pack calculation produce accurate scores`() {
        val customQuestions = (1..5).map { idx ->
            VibeQuestion(
                id = idx,
                promptAr = "سؤال مخصص $idx",
                topicTagAr = "موضوع $idx",
                options = (0..3).map { optIdx ->
                    VibeOption(optIdx, "✨", "خيار $optIdx")
                }
            )
        }
        val payload = ChallengePayload(
            creatorName = "أنس",
            pack = VibePack.CUSTOM,
            answers = listOf(0, 1, 2, 3, 1),
            customPackTitle = "تحدي الشلة",
            customQuestions = customQuestions
        )
        val result = ChallengeCodec.calculateResult(
            payload = payload,
            playerBName = "نواف",
            playerBAnswers = listOf(0, 1, 2, 3, 0),
            playMode = QuizPlayMode.GUESS_CREATOR
        )
        assertEquals(80, result.percentage)
        assertEquals(4, result.matchesCount)
        assertEquals(5, result.totalQuestions)
        assertEquals(QuizPlayMode.GUESS_CREATOR, result.playMode)
        assertTrue(result.chemistryTitle.contains("قارئ أفكار"))
    }

    @Test
    fun `personality traits calculate bounded percentages`() {
        val emptyTraits = PersonalityTraits()
        assertEquals(50, emptyTraits.spontaneityPercent)
        assertEquals(50, emptyTraits.socialPercent)
        assertEquals(50, emptyTraits.boldnessPercent)

        val populated = PersonalityTraits(
            spontaneityScore = 9,
            socialScore = 6,
            boldnessScore = 3,
            totalAnswers = 4
        )
        assertEquals(75, populated.spontaneityPercent)
        assertEquals(50, populated.socialPercent)
        assertEquals(25, populated.boldnessPercent)
    }

    @Test
    fun `rank calculator progresses cleanly across point thresholds`() {
        val starter = VibeRankCalculator.forPoints(0)
        assertEquals("مبتدئ الأجواء", starter.titleAr)
        assertEquals(120, starter.nextThreshold)

        val legend = VibeRankCalculator.forPoints(700)
        assertEquals("أسطورة التوافق", legend.titleAr)
        assertEquals(1000, legend.nextThreshold)
    }

    @Test
    fun `badges themes stickers avatars and weekly countdown produce valid metadata`() {
        assertEquals(7, VibeBadge.entries.size)
        assertEquals(3, CardThemeStyle.entries.size)
        assertEquals(5, CardReactionSticker.entries.size)
        assertEquals(VibeAvatar.SPARK, VibeAvatar.fromId("unknown_id"))
        val countdown = WeeklyChallengeTimer.currentCountdown()
        assertTrue(countdown.weekId.contains("-W"))
        assertTrue(countdown.formattedRemainingAr.isNotBlank())
    }
}
