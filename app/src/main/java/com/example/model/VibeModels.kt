package com.example.model

enum class VibePack(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val badgeAr: String,
    val emoji: String,
    val showInStandardSelector: Boolean = true
) {
    FRIENDS(
        id = "friends",
        titleAr = "أجواء الأصدقاء",
        subtitleAr = "الطلعات، السواليف، واللعب.. هل نفسكم على نفس الموجة؟",
        badgeAr = "الأكثر لعباً",
        emoji = "⚡"
    ),
    COUPLES(
        id = "couples",
        titleAr = "المرتبطون والمخطوبون",
        subtitleAr = "التفاهم، الغيرة اللطيفة، وطريقة التعبير عن المشاعر",
        badgeAr = "للأزواج والمخطوبين",
        emoji = "💖"
    ),
    TRENDING(
        id = "trending",
        titleAr = "مواقف وترند",
        subtitleAr = "ردات فعلكم في المواقف اليومية العشوائية وترندات السوشيال",
        badgeAr = "خفيف وسريع",
        emoji = "🔥"
    ),
    REAL_FRIENDSHIP(
        id = "real_friendship",
        titleAr = "اختبار الصداقة الحقيقية",
        subtitleAr = "المواقف الصعبة، الثقة، وكيف تتصرفون وقت الحاجة الفعلية",
        badgeAr = "جديد",
        emoji = "🤝"
    ),
    TRAVEL_HANGOUT(
        id = "travel_hangout",
        titleAr = "أجواء السفر والطلعات",
        subtitleAr = "الميزانية، الاستيقاظ بدري، والمغامرات.. تنفعون رفقاء سفر؟",
        badgeAr = "جديد",
        emoji = "✈️"
    ),
    BOLD_TOUGH(
        id = "bold_tough",
        titleAr = "أسئلة جريئة ومواقف صعبة",
        subtitleAr = "اختيارات محيّرة، صراحة بلا مجاملة، ومواجهات غير متوقعة",
        badgeAr = "للأزواج والأصدقاء",
        emoji = "🎯"
    ),
    WEEKLY_CHALLENGE(
        id = "weekly_challenge",
        titleAr = "تحدي الأسبوع: شرارة الذكريات",
        subtitleAr = "أسئلة موسمية خاصة تمنحك شارة بطل الأسبوع و+120 نقطة إضافية",
        badgeAr = "تحدي الأسبوع",
        emoji = "🏆",
        showInStandardSelector = false
    ),
    CUSTOM(
        id = "custom",
        titleAr = "باقتي الخاصة",
        subtitleAr = "أسئلتك المخصصة التي أنشأتها لتحدي أصدقائك ومتابعيك",
        badgeAr = "مخصص",
        emoji = "✍️",
        showInStandardSelector = false
    );

    companion object {
        val standardPacks: List<VibePack>
            get() = entries.filter { it.showInStandardSelector }

        fun fromId(id: String): VibePack = entries.find { it.id == id } ?: FRIENDS
    }
}

enum class QuizPlayMode(val id: String, val titleAr: String) {
    NORMAL("normal", "توافق الأجواء المعتاد"),
    GUESS_CREATOR("guess", "تخمين إجابات الصديق (تحدي عكسي)")
}

enum class CardThemeStyle(val id: String, val titleAr: String) {
    MIDNIGHT_VIOLET("midnight", "النيلي المضيء"),
    NEON_BERRY("berry", "النيون الوردي"),
    LIGHT_PORCELAIN("light", "الكلاسيكي الفاتح")
}

enum class CardReactionSticker(val id: String, val labelAr: String) {
    NONE("none", "بدون ملصق"),
    FIRE("fire", "🔥 نار يا حبيبي"),
    SOULMATES("soulmates", "👯 توأم أرواح"),
    SHOCKED("shocked", "🤯 صدمة التوافق"),
    WAVE("wave", "💜 نفس الموجة")
}

enum class VibeAvatar(
    val id: String,
    val emoji: String,
    val labelAr: String
) {
    SPARK("spark", "⚡", "طاقة"),
    FOX("fox", "🦊", "ذكي"),
    BUTTERFLY("butterfly", "🦋", "عفوي"),
    FIRE("fire", "🔥", "حماسي"),
    MOON("moon", "🌙", "رايق"),
    HEADPHONES("headphones", "🎧", "موسيقي"),
    STRAWBERRY("strawberry", "🍓", "لطيف"),
    LION("lion", "🦁", "قيادي");

    companion object {
        fun fromId(id: String): VibeAvatar = entries.find { it.id == id } ?: SPARK
    }
}

enum class VibeBadge(
    val id: String,
    val titleAr: String,
    val emoji: String,
    val descriptionAr: String
) {
    ICE_BREAKER(
        id = "ice_breaker",
        titleAr = "كاسر الجليد",
        emoji = "🧊",
        descriptionAr = "أتممت أول اختبار أجواء بنجاح"
    ),
    FIRST_COMPARISON(
        id = "first_comparison",
        titleAr = "جامع الأجواء",
        emoji = "🤝",
        descriptionAr = "أكملت أول مقارنة مع طرف آخر"
    ),
    HIGH_HARMONY(
        id = "high_harmony",
        titleAr = "توأم الأجواء",
        emoji = "💫",
        descriptionAr = "حققت نسبة انسجام 80% أو أعلى"
    ),
    WEEKLY_CHAMPION(
        id = "weekly_champion",
        titleAr = "بطل الأسبوع",
        emoji = "🏆",
        descriptionAr = "أتممت تحدي الأسبوع المحدود"
    ),
    PACK_EXPLORER(
        id = "pack_explorer",
        titleAr = "مكتشف الحزم",
        emoji = "🧭",
        descriptionAr = "أتممت 3 تحديات أو أكثر"
    ),
    MIND_READER(
        id = "mind_reader",
        titleAr = "قارئ الأفكار",
        emoji = "🔮",
        descriptionAr = "حققت 70%+ في التحدي العكسي"
    ),
    SPEED_DEMON(
        id = "speed_demon",
        titleAr = "سريع البديهة",
        emoji = "⚡",
        descriptionAr = "أتممت تحدي الـ 5 ثواني السريع"
    );

    companion object {
        fun fromId(id: String): VibeBadge? = entries.find { it.id == id }
    }
}

data class VibeRank(
    val titleAr: String,
    val emoji: String,
    val nextThreshold: Int
)

object VibeRankCalculator {
    fun forPoints(points: Int): VibeRank = when {
        points >= 600 -> VibeRank("أسطورة التوافق", "👑", 1000)
        points >= 300 -> VibeRank("نجم الشلة", "🌟", 600)
        points >= 120 -> VibeRank("صائد الكيمياء", "🔮", 300)
        else -> VibeRank("مبتدئ الأجواء", "✨", 120)
    }
}

data class PersonalityTraits(
    val spontaneityScore: Int = 0,
    val socialScore: Int = 0,
    val boldnessScore: Int = 0,
    val totalAnswers: Int = 0
) {
    val spontaneityPercent: Int
        get() = if (totalAnswers <= 0) 50 else ((spontaneityScore.toFloat() / (totalAnswers * 3f)) * 100f).toInt().coerceIn(10, 98)
    val socialPercent: Int
        get() = if (totalAnswers <= 0) 50 else ((socialScore.toFloat() / (totalAnswers * 3f)) * 100f).toInt().coerceIn(10, 98)
    val boldnessPercent: Int
        get() = if (totalAnswers <= 0) 50 else ((boldnessScore.toFloat() / (totalAnswers * 3f)) * 100f).toInt().coerceIn(10, 98)
}

data class CustomPackData(
    val id: String,
    val title: String,
    val emoji: String,
    val questions: List<VibeQuestion>
)

data class SquadScoreEntry(
    val uid: String = "",
    val name: String = "",
    val avatarId: String = VibeAvatar.SPARK.id,
    val percentage: Int = 0,
    val matchesCount: Int = 0,
    val chemistryTitle: String = ""
)

data class SquadRoom(
    val id: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val hostAvatarId: String = VibeAvatar.SPARK.id,
    val packId: String = VibePack.FRIENDS.id,
    val packTitle: String = "",
    val title: String = "",
    val answers: List<Int> = emptyList(),
    val customPackTitle: String? = null,
    val customQuestions: List<VibeQuestion> = emptyList(),
    val participantCount: Int = 0,
    val memberUids: List<String> = emptyList(),
    val scoreboard: List<SquadScoreEntry> = emptyList()
)

data class AiVipReport(
    val communicationDynamic: String,
    val hiddenStrength: String,
    val weeklySharedChallenge: String,
    val compatibilityAdvice: String
)

data class MatchHistoryEntry(
    val id: String,
    val playerAName: String,
    val playerBName: String,
    val pack: VibePack,
    val percentage: Int,
    val chemistryTitle: String,
    val timestampMs: Long
)

data class PointsRewardSummary(
    val addedPoints: Int = 0,
    val breakdownLines: List<String> = emptyList(),
    val newlyUnlockedBadges: List<VibeBadge> = emptyList()
)

data class VibeOption(
    val id: Int,
    val emoji: String,
    val labelAr: String
)

data class VibeQuestion(
    val id: Int,
    val promptAr: String,
    val topicTagAr: String,
    val options: List<VibeOption>
)

data class ChallengePayload(
    val creatorName: String,
    val pack: VibePack,
    val answers: List<Int>,
    val customPackTitle: String? = null,
    val customPackEmoji: String? = null,
    val customQuestions: List<VibeQuestion> = emptyList(),
    val squadRoomId: String? = null
)

data class MatchPoint(
    val questionPrompt: String,
    val topicTag: String,
    val playerAChoice: String,
    val playerBChoice: String,
    val isMatch: Boolean
)

data class CompatibilityResult(
    val playerAName: String,
    val playerBName: String,
    val pack: VibePack,
    val percentage: Int,
    val chemistryTitle: String,
    val chemistrySubtitle: String,
    val matchesCount: Int,
    val totalQuestions: Int,
    val topMatches: List<MatchPoint>,
    val topDifferences: List<MatchPoint>,
    val allPoints: List<MatchPoint> = emptyList(),
    val vipTeaserSummary: String,
    val vipDeepTip: String,
    val customPackTitle: String? = null,
    val playMode: QuizPlayMode = QuizPlayMode.NORMAL
)
