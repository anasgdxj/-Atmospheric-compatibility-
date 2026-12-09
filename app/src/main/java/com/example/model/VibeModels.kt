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
        emoji = "💚"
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
    );

    companion object {
        val standardPacks: List<VibePack>
            get() = entries.filter { it.showInStandardSelector }

        fun fromId(id: String): VibePack = entries.find { it.id == id } ?: FRIENDS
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
        descriptionAr = "أتممت أول اختبار من 10 أسئلة"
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
        emoji = "💚",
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
    );

    companion object {
        fun fromId(id: String): VibeBadge? = entries.find { it.id == id }
    }
}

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
    val answers: List<Int>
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
    val vipTeaserSummary: String,
    val vipDeepTip: String
)
