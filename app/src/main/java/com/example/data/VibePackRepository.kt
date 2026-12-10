package com.example.data

import com.example.model.VibeOption
import com.example.model.VibePack
import com.example.model.VibeQuestion

object VibePackRepository {

    fun getQuestions(pack: VibePack): List<VibeQuestion> = when (pack) {
        VibePack.FRIENDS -> friendsQuestions
        VibePack.COUPLES -> couplesQuestions
        VibePack.TRENDING -> trendingQuestions
        VibePack.REAL_FRIENDSHIP -> realFriendshipQuestions
        VibePack.TRAVEL_HANGOUT -> travelHangoutQuestions
        VibePack.BOLD_TOUGH -> boldToughQuestions
        VibePack.WEEKLY_CHALLENGE -> weeklyChallengeQuestions
        VibePack.CUSTOM -> emptyList()
    }

    private val friendsQuestions = listOf(
        VibeQuestion(
            id = 1,
            promptAr = "الساعة 11 بالليل، وصلك مسج: \"تطلع الحين؟\".. ردة فعلك؟",
            topicTagAr = "عفوية الطلعات",
            options = listOf(
                VibeOption(0, "🚀", "ألبس قبل ما أكمل قراءة الرسالة!"),
                VibeOption(1, "☕", "وين بنروح؟ لو قهوة وسواليف تمام"),
                VibeOption(2, "🛋️", "بدأت وضع البطانية، خلّوها بكرة"),
                VibeOption(3, "👻", "أفتح الإشعار وأرد بعد ساعتين")
            )
        ),
        VibeQuestion(
            id = 2,
            promptAr = "في جروب الشلة على الواتساب، أنت أي شخصية؟",
            topicTagAr = "دورك في الجروب",
            options = listOf(
                VibeOption(0, "😂", "ملك الميمز والستيكرات والضحك"),
                VibeOption(1, "🎙️", "أرسل فويسات 4 دقائق كأنها بودكاست"),
                VibeOption(2, "👀", "أقرأ بصمت وأتفاعل بإيموجي فقط"),
                VibeOption(3, "📍", "المنسق الرسمي للطلعات والحجوزات")
            )
        ),
        VibeQuestion(
            id = 3,
            promptAr = "دخلتوا مطعم وأول مرة تجربونه.. كيف تطلبون؟",
            topicTagAr = "ستايل الأكل",
            options = listOf(
                VibeOption(0, "🍽️", "نطلب أصناف كثيرة ونتشارك كل شيء"),
                VibeOption(1, "🍔", "كل واحد يطلب طبقه وما أحد يلمس بطاطسي"),
                VibeOption(2, "⭐", "نسأل الويتر عن أشهر طبق ونمشي عليه"),
                VibeOption(3, "📱", "أفتح تقييمات التيك توك قبل لا أطلب")
            )
        ),
        VibeQuestion(
            id = 4,
            promptAr = "حجزتوا سفرية أو كشتة نهاية الأسبوع.. متى تجهز شنطتك؟",
            topicTagAr = "التخطيط للسفر",
            options = listOf(
                VibeOption(0, "📋", "قبلها بأسبوع مع قائمة مكتوبة"),
                VibeOption(1, "⏰", "قبل الموعد بساعة وأنسى الشاحن"),
                VibeOption(2, "🎒", "أرمي أي هودي وبنطلون وخلاص"),
                VibeOption(3, "🛍️", "أشتري نص الأغراض من المطار أو الطريق")
            )
        ),
        VibeQuestion(
            id = 5,
            promptAr = "في السيارة والمشوار طويل.. مين يمسك البلاي ليست؟",
            topicTagAr = "مود السيارة",
            options = listOf(
                VibeOption(0, "🎧", "أشغل ذوقي وأحول السيارة حفلة"),
                VibeOption(1, "🚗", "جو هادي وأغاني رايقة مع القهوة"),
                VibeOption(2, "🗣️", "نطفي الصوت ونفتح ملفات ومواضيع عميقة"),
                VibeOption(3, "📻", "أي شيء يختاره السائق أنا راضي")
            )
        ),
        VibeQuestion(
            id = 6,
            promptAr = "صاحبك مر بموقف محرج قدام الناس.. إيش تسوي؟",
            topicTagAr = "الفزعة والضحك",
            options = listOf(
                VibeOption(0, "🤣", "أضحك لين أدمّع وبعدين أساعده"),
                VibeOption(1, "🛡️", "أرقع له الموقف فوراً كأنه ما صار شيء"),
                VibeOption(2, "📸", "أوثق اللحظة للذكرى في الأرشيف السري"),
                VibeOption(3, "🤝", "أسحبه بهدوء ونغير المكان")
            )
        ),
        VibeQuestion(
            id = 7,
            promptAr = "كيف تفضلون تقضون ويكند مثالي مع بعض؟",
            topicTagAr = "طلعة الويكند",
            options = listOf(
                VibeOption(0, "🎮", "تحديات بلايستيشن أو ألعاب ورق للساعة 4 فجراً"),
                VibeOption(1, "🌊", "كافيه مطل أو جلسة بحر وهدوء"),
                VibeOption(2, "🏎️", "فعاليات حماسية ومغامرة جديدة"),
                VibeOption(3, "🍿", "فيلم وسناك وبيت بدون تكلف")
            )
        ),
        VibeQuestion(
            id = 8,
            promptAr = "لما تتأخر عن موعد الطلعة، عذرك المعتاد؟",
            topicTagAr = "الالتزام بالوقت",
            options = listOf(
                VibeOption(0, "⌚", "أصلاً أوصل قبل الكل بـ 10 دقائق"),
                VibeOption(1, "🛣️", "أنا بالطريق (وأنا توي ألبس)"),
                VibeOption(2, "🚦", "الزحمة طلعت لي فجأة والله"),
                VibeOption(3, "🪞", "كنت أختار اللبس المناسب للمود")
            )
        ),
        VibeQuestion(
            id = 9,
            promptAr = "صديقك صار له فترة مختفي عن الجوال.. كيف تتعامل معه؟",
            topicTagAr = "طاقة التواصل",
            options = listOf(
                VibeOption(0, "📞", "أدق عليه مباشرة أشيك هو بخير"),
                VibeOption(1, "💬", "أرسله ميم يضحكه بدون ضغط"),
                VibeOption(2, "🔋", "أعذره لأني أنا بعد أحياناً أحتاج شحن طاقة"),
                VibeOption(3, "🚪", "أمرّ عليه فجأة أو أجرّه لقهوة")
            )
        ),
        VibeQuestion(
            id = 10,
            promptAr = "أكثر صفة ترفع رصيد الشخص عندك كصديق مقرب؟",
            topicTagAr = "أساس الصداقة",
            options = listOf(
                VibeOption(0, "💎", "الصراحة والوضوح بدون لف ودوران"),
                VibeOption(1, "🎭", "خفة الدم والضحك من القلب"),
                VibeOption(2, "🧠", "يسمعني ويفهمني من نظرة"),
                VibeOption(3, "🔥", "جاهز للفزعة في أي وقت")
            )
        )
    )

    private val couplesQuestions = listOf(
        VibeQuestion(
            id = 1,
            promptAr = "إيش أكثر طريقة تحسسك فعلاً بالحب والاهتمام؟",
            topicTagAr = "لغة الحب",
            options = listOf(
                VibeOption(0, "💬", "كلمات حلوة ورسائل تطمن علي باليوم"),
                VibeOption(1, "🕰️", "وقت خاص لنا بدون جوالات وإزعاج"),
                VibeOption(2, "🎁", "هدية بسيطة أو قهوتي المفضلة فجأة"),
                VibeOption(3, "🫶", "أفعال وتفاصيل تشيل عني هم وتعب")
            )
        ),
        VibeQuestion(
            id = 2,
            promptAr = "لو صار سوء تفاهم بسيط بينكم.. كيف تفضلون تحلّونه؟",
            topicTagAr = "إدارة الخلاف",
            options = listOf(
                VibeOption(0, "🗣️", "نواجه الموضوع فوراً ونصفي النفوس قبل النوم"),
                VibeOption(1, "🌬️", "ناخذ ساعة هدوء بعدين نتكلم برواق"),
                VibeOption(2, "🍫", "نكتة لطيفة أو حضن يكسر التوتر"),
                VibeOption(3, "✍️", "أكتب مشاعري برسالة مرتبة")
            )
        ),
        VibeQuestion(
            id = 3,
            promptAr = "الموعد المثالي (Date Night) بالنسبة لك؟",
            topicTagAr = "الموعد المثالي",
            options = listOf(
                VibeOption(0, "🕯️", "عشاء هادي بإضاءة دافئة وسواليف طويلة"),
                VibeOption(1, "🚗", "لفة بالسيارة مع قهوة وموسيقى آخر الليل"),
                VibeOption(2, "🎨", "نشاط مشترك مثل طبخ أو فعالية ممتعة"),
                VibeOption(3, "🏡", "جلسة بيت مع فيلم ووجبة نطلبها سوا")
            )
        ),
        VibeQuestion(
            id = 4,
            promptAr = "في الرد على الرسائل خلال اليوم.. كيف إيقاعك؟",
            topicTagAr = "إيقاع التواصل",
            options = listOf(
                VibeOption(0, "⚡", "أرد خلال ثواني كل ما شفت اسمك"),
                VibeOption(1, "💼", "أركز بشغلي وبعدها أتفرغ لك بالكامل"),
                VibeOption(2, "📞", "أفضل مكالمة سريعة على الشات الطويل"),
                VibeOption(3, "🌙", "سواليفنا الحقيقية تبدأ آخر اليوم")
            )
        ),
        VibeQuestion(
            id = 5,
            promptAr = "بالنسبة للغيرة في العلاقة، موقفك الصريح؟",
            topicTagAr = "الغيرة والثقة",
            options = listOf(
                VibeOption(0, "💚", "أحب الغيرة اللطيفة اللي تبين الاهتمام"),
                VibeOption(1, "🕊️", "الثقة والمساحة الشخصية هي الأساس"),
                VibeOption(2, "🔥", "أغار بصمت بس يبان على ملامحي"),
                VibeOption(3, "🤝", "نصارح بعض بأي شيء يضايقنا بوضوح")
            )
        ),
        VibeQuestion(
            id = 6,
            promptAr = "متى تبلغ طاقتكم قمتها للحديث والضحك؟",
            topicTagAr = "ساعة النشاط",
            options = listOf(
                VibeOption(0, "☀️", "من الصبح مع أول كوب قهوة"),
                VibeOption(1, "🌆", "العصر وقت الغروب والمزاج الرايق"),
                VibeOption(2, "🌌", "بعد منتصف الليل تبدأ الاعترافات"),
                VibeOption(3, "🔄", "متى ما اجتمعنا يتعدل المود فوراً")
            )
        ),
        VibeQuestion(
            id = 7,
            promptAr = "كيف تتخيلون إجازة أحلامكم مع بعض؟",
            topicTagAr = "سفرة الأحلام",
            options = listOf(
                VibeOption(0, "🏝️", "منتجع بحري واستجمام بعيد عن الناس"),
                VibeOption(1, "🗼", "مدينة حيوية، تسوق، ومطاعم جديدة"),
                VibeOption(2, "🏔️", "كوخ جبلي وطبيعة وبرد ومطر"),
                VibeOption(3, "🗺️", "مغامرة عشوائية كل يوم في مكان")
            )
        ),
        VibeQuestion(
            id = 8,
            promptAr = "في المناسبات الخاصة (ذكرى أو عيد ميلاد).. إيش يهمك؟",
            topicTagAr = "الاحتفال بالمناسبات",
            options = listOf(
                VibeOption(0, "🎉", "مفاجأة مخططة وتفاصيل ما أنساها"),
                VibeOption(1, "💌", "رسالة صادقة من القلب أهم من أي شيء"),
                VibeOption(2, "📸", "طلعة حلوة وصورة توثق اليوم"),
                VibeOption(3, "🤍", "تذكّر التاريخ وكلمة لطيفة تكفي")
            )
        ),
        VibeQuestion(
            id = 9,
            promptAr = "لو الطرف الثاني متضايق من يوم صعب.. أول شي تسويه؟",
            topicTagAr = "الاحتواء والدعم",
            options = listOf(
                VibeOption(0, "👂", "أسمعه للآخر بدون ما أقاطع أو أعطي حلول"),
                VibeOption(1, "🧩", "أساعده نلاقي حل عملي يريحه"),
                VibeOption(2, "🍦", "أطلعه يغير جو وننسى التعب"),
                VibeOption(3, "🫂", "أطبطب عليه وأطمنه إني جنبه")
            )
        ),
        VibeQuestion(
            id = 10,
            promptAr = "أهم سر يخلي علاقتكم تدوم وتكبر؟",
            topicTagAr = "سر الاستمرار",
            options = listOf(
                VibeOption(0, "😂", "نكون أصحاب ونضحك سوا قبل كل شيء"),
                VibeOption(1, "🤝", "الاحترام والوضوح حتى وقت الزعل"),
                VibeOption(2, "🌱", "ندعم طموح بعض ونكبر سوا"),
                VibeOption(3, "✨", "نجدد الشغف بتفاصيل صغيرة مستمرة")
            )
        )
    )

    private val trendingQuestions = listOf(
        VibeQuestion(
            id = 1,
            promptAr = "فجأة نزلت بحسابك 10,000 ريال/جنيه إضافية الحين.. أول قرار؟",
            topicTagAr = "صرف المفاجآت",
            options = listOf(
                VibeOption(0, "✈️", "أحجز تذكرة سفر ويكند فوراً"),
                VibeOption(1, "🛍️", "أفرغ سلة التسوق اللي مأجلها من شهور"),
                VibeOption(2, "🏦", "أحولها للادخار ولا كأني شفتها"),
                VibeOption(3, "🍕", "أعزم أقرب الناس على عشوة فاخرة")
            )
        ),
        VibeQuestion(
            id = 2,
            promptAr = "تصفحك للتيك توك والريلز قبل النوم.. كيف ينتهي؟",
            topicTagAr = "إدمان الشاشة",
            options = listOf(
                VibeOption(0, "🦉", "أقول آخر مقطع وألاقي الساعة 3 الفجر"),
                VibeOption(1, "📤", "أرسل 15 ريلز لصديقي وأنا ساكت"),
                VibeOption(2, "😴", "أغفى والجوال يطيح على وجهي"),
                VibeOption(3, "📵", "أحط الجوال بعيد وأنام بدري")
            )
        ),
        VibeQuestion(
            id = 3,
            promptAr = "الساعة 2 بالليل وبطنك قرر يجوع.. إيش طلبك؟",
            topicTagAr = "جوع آخر الليل",
            options = listOf(
                VibeOption(0, "🍔", "برجر دبل وبطاطس مقرمشة"),
                VibeOption(1, "🍜", "إندومي بخلطتي السرية بالبيت"),
                VibeOption(2, "🥐", "أفتح الثلاجة وأسكرها 4 مرات وأنام"),
                VibeOption(3, "🌮", "شاورما سبايسي مع ثوم زيادة")
            )
        ),
        VibeQuestion(
            id = 4,
            promptAr = "شخص قالك: \"بشوف جدولي وأرد لك\".. إيش تفهم منها؟",
            topicTagAr = "شفرة الأعذار",
            options = listOf(
                VibeOption(0, "🚫", "يعني ما يبي يطلع بس يستحي يقول لا"),
                VibeOption(1, "📅", "ممكن فعلاً مشغول، أعطيه فرصة"),
                VibeOption(2, "😂", "أنا أستخدم نفس الجملة يومياً!"),
                VibeOption(3, "🎯", "أرد عليه: عطني الزبدة من الحين")
            )
        ),
        VibeQuestion(
            id = 5,
            promptAr = "طلبت وجبتك المفضلة.. وصديقك قال: \"بس بذوق لقمة\"؟",
            topicTagAr = "قانون الصحن",
            options = listOf(
                VibeOption(0, "❤️", "الصحن كله حلالك بالعافية"),
                VibeOption(1, "🍟", "خذ من البطاطس، الطبق الرئيسي خط أحمر"),
                VibeOption(2, "😤", "ليش ما طلبت لنفسك يوم سألتك؟"),
                VibeOption(3, "⚖️", "أوافق بشرط آخذ لقمة من صحنك بالمقابل")
            )
        ),
        VibeQuestion(
            id = 6,
            promptAr = "انقطع الواي فاي في البيت فجأة لمدة 6 ساعات.. وضعك؟",
            topicTagAr = "أزمة الانقطاع",
            options = listOf(
                VibeOption(0, "📶", "أفتح باقة البيانات فوراً كأن شيء لم يكن"),
                VibeOption(1, "🚶", "أكتشف إن في أهل بالصالة وأسولف معهم"),
                VibeOption(2, "📚", "أخيراً أرتب غرفتي أو أقرأ كتاب"),
                VibeOption(3, "😵", "أطالع الراوتر كل دقيقتين كأنه بيصلح")
            )
        ),
        VibeQuestion(
            id = 7,
            promptAr = "دخلت مصعد مع شخص تعرفه معرفة سطحية جداً.. إيش تسوي؟",
            topicTagAr = "مواقف المصعد",
            options = listOf(
                VibeOption(0, "📱", "أسوي نفسي أقرأ رسالة مهمة جداً في الجوال"),
                VibeOption(1, "🌤️", "أبتسم وأفتح سالفة الجو والزحمة"),
                VibeOption(2, "🔢", "أراقب أرقام الطوابق بتركيز شديد"),
                VibeOption(3, "👋", "سلام سريع وخفيف وبس")
            )
        ),
        VibeQuestion(
            id = 8,
            promptAr = "طاقتك الصباحية قبل أول كوب قهوة أو شاي؟",
            topicTagAr = "مزاج الصباح",
            options = listOf(
                VibeOption(0, "🧟", "لا تكلمني قبل الرشفة الثالثة"),
                VibeOption(1, "🌞", "مبسوط ونشيط من أول دقيقة"),
                VibeOption(2, "🔋", "أشتغل على وضع توفير الطاقة للظهر"),
                VibeOption(3, "🍵", "أهم شي فطور رايق ومشي خفيف")
            )
        ),
        VibeQuestion(
            id = 9,
            promptAr = "طلع ترند جديد الكل يسويه.. موقفك؟",
            topicTagAr = "موجة الترند",
            options = listOf(
                VibeOption(0, "🎬", "أصوره وأجربه أول واحد مع ربعي"),
                VibeOption(1, "🍿", "أستمتع أتفرج عليه بس مستحيل أصور"),
                VibeOption(2, "🙄", "أنتظر يمر أسبوعين بعدين أفهم السالفة"),
                VibeOption(3, "😎", "أسوي نسخة ساخرة تضحك أكثر")
            )
        ),
        VibeQuestion(
            id = 10,
            promptAr = "لو حياتك الحين صارت فيلم.. إيش يكون تصنيفه؟",
            topicTagAr = "تصنيف حياتك",
            options = listOf(
                VibeOption(0, "😂", "كوميديا مواقف وعشوائية يومية"),
                VibeOption(1, "🚀", "دراما طموح ومغامرات للوصول للهدف"),
                VibeOption(2, "☕", "فيلم هادي دافي بطعم القهوة والموسيقى"),
                VibeOption(3, "🎢", "أكشن وتقلبات مزاج في نفس اليوم")
            )
        )
    )

    private val realFriendshipQuestions = listOf(
        VibeQuestion(
            id = 1,
            promptAr = "الساعة 3 الفجر تعطلت سيارتك في طريق فاضي.. أول اسم تتصل عليه؟",
            topicTagAr = "فزعة الفجر",
            options = listOf(
                VibeOption(0, "🚨", "صديقي المقرب قبل أي أحد حتى قبل أهلي"),
                VibeOption(1, "👨‍👩‍👦", "الأهل أولاً عشان ما أسبب إحراج لأحد"),
                VibeOption(2, "🛠️", "أطلب سطحة وأحلها بنفسي بدون إزعاج"),
                VibeOption(3, "📍", "أرسل اللوكيشن في الجروب واللي صاحي يفزع")
            )
        ),
        VibeQuestion(
            id = 2,
            promptAr = "صديقك استشارَك في قرار كبير وأنت متأكد إنه غلطان.. موقفك؟",
            topicTagAr = "الصراحة المرة",
            options = listOf(
                VibeOption(0, "🪞", "أصارحه بالحقيقة كاملة حتى لو زعل شوي"),
                VibeOption(1, "🌱", "أعطيه رأيي بلطف وأخليه يقرر بنفسه"),
                VibeOption(2, "❓", "أسأله أسئلة تخليه يكتشف الغلط لحاله"),
                VibeOption(3, "🤝", "أدعمه وأكون جنبه مهما كانت النتيجة")
            )
        ),
        VibeQuestion(
            id = 3,
            promptAr = "سمعت أحد يتكلم بالسوء عن صديقك في غيابه.. ردة فعلك؟",
            topicTagAr = "حفظ الغيبة",
            options = listOf(
                VibeOption(0, "🛡️", "أوقف الكلام فوراً وأدافع عنه قدام الكل"),
                VibeOption(1, "🧊", "أغير الموضوع بذكاء وأسحب نفسي من المجلس"),
                VibeOption(2, "🗣️", "أرد بهدوء: ما أسمح بالكلام عنه بغيابه"),
                VibeOption(3, "🤫", "أواجه الشخص لحاله بعدين وأضع له حد")
            )
        ),
        VibeQuestion(
            id = 4,
            promptAr = "صار بينكم سوء فهم قوي.. مين يبادر بالصلح عادةً؟",
            topicTagAr = "مبادرة الصلح",
            options = listOf(
                VibeOption(0, "🕊️", "أنا أبادر بالرسالة عشان ما يكبر البعد"),
                VibeOption(1, "⏳", "ننتظر تهدأ النفوس وبعدين نرجع كأن ما صار شيء"),
                VibeOption(2, "⚖️", "اللي غلط هو اللي المفروض يعتذر أول"),
                VibeOption(3, "☕", "نرسل لبعض ميم أو دعوة قهوة وننسى السالفة")
            )
        ),
        VibeQuestion(
            id = 5,
            promptAr = "حصل لك نجاح كبير أو ترقية.. من تتوقع يفرح لك من قلبه؟",
            topicTagAr = "الفرح للنجاح",
            options = listOf(
                VibeOption(0, "🎊", "صديقي اللي يحتفل بإنجازي أكثر مني"),
                VibeOption(1, "🍰", "الشخص اللي يجيب لي حلويات قبل ما أطلب"),
                VibeOption(2, "💬", "اللي يدق علي ويسأل عن كل التفاصيل بحماس"),
                VibeOption(3, "🤍", "قلة قليلة أعرفهم بالاسم ومستحيل يتغيرون")
            )
        ),
        VibeQuestion(
            id = 6,
            promptAr = "صديقك بيمر بضائقة مالية ومستحي يطلب.. كيف تتصرف؟",
            topicTagAr = "الكرم والستر",
            options = listOf(
                VibeOption(0, "💳", "أحول له أو أدفع عنه بدون ما أحسسه بأي منّة"),
                VibeOption(1, "🍔", "أعزمه دايماً على طلعات وأقول \"هالمرة علي\""),
                VibeOption(2, "💼", "أساعده يلاقي مصدر دخل أو شغلة إضافية"),
                VibeOption(3, "🤝", "أسأله بشكل مباشر وبأخوة إذا يحتاج مساعدة")
            )
        ),
        VibeQuestion(
            id = 7,
            promptAr = "لو صديقك نسى عيد ميلادك أو مناسبة مهمة لك.. تزعل؟",
            topicTagAr = "التماس الأعذار",
            options = listOf(
                VibeOption(0, "😌", "عادي جداً، الدنيا مشاغل وأنا أنسى أحياناً"),
                VibeOption(1, "😜", "أذكره بنفسي بمزحة وأطالبه بهدية مضاعفة"),
                VibeOption(2, "💔", "بصراحة يضيق صدري شوي بس ما أقول"),
                VibeOption(3, "📅", "المواقف اليومية أهم عندي من التواريخ")
            )
        ),
        VibeQuestion(
            id = 8,
            promptAr = "سرك الكبير في حياة أخرى.. لأي درجة تثق فيه عند صديقك؟",
            topicTagAr = "حفظ الأسرار",
            options = listOf(
                VibeOption(0, "🔐", "100% — لو نتزاعل عمره ما يطلع سري"),
                VibeOption(1, "🤐", "أشاركه أغلب أسراري مع خطوط حمراء بسيطة"),
                VibeOption(2, "📓", "بعض الأشياء أحتفظ فيها لنفسي دايماً"),
                VibeOption(3, "🌊", "أسرارنا مشتركة أصلاً وما بيننا حواجز")
            )
        ),
        VibeQuestion(
            id = 9,
            promptAr = "مرت شهور بدون ما تشوفون بعض بسبب الشغل.. لما تتقابلون؟",
            topicTagAr = "اختبار الغياب",
            options = listOf(
                VibeOption(0, "⚡", "نكمل السالفة من نفس النقطة كأننا تقابلنا أمس"),
                VibeOption(1, "🫂", "نحتاج ساعة نلخص فيها أخبار الشهور الماضية"),
                VibeOption(2, "☕", "الجو يرجع دافي بعد أول 10 دقائق"),
                VibeOption(3, "📱", "أصلاً ما ننقطع يومياً نرسل لبعض مقاطع")
            )
        ),
        VibeQuestion(
            id = 10,
            promptAr = "الخط الأحمر اللي مستحيل تتجاوزه في أي صداقة؟",
            topicTagAr = "الخطوط الحمراء",
            options = listOf(
                VibeOption(0, "🎭", "النفاق والوجهين قدامي ومن وراي"),
                VibeOption(1, "💣", "إفشاء الأسرار وقت الزعل أو الخلاف"),
                VibeOption(2, "😒", "التقليل من قيمتي أو السخرية الجارحة قدام الناس"),
                VibeOption(3, "🏃", "التخلي عني وقت الأزمات والاحتياج")
            )
        )
    )

    private val travelHangoutQuestions = listOf(
        VibeQuestion(
            id = 1,
            promptAr = "في السفر.. كيف وضعك مع المنبه الصباحي؟",
            topicTagAr = "توقيت الاستيقاظ",
            options = listOf(
                VibeOption(0, "🐓", "الساعة 7 صاحي وجاهز نستغل كل دقيقة!"),
                VibeOption(1, "🥐", "نصحى 10 على رواق وفطور مريح"),
                VibeOption(2, "🛌", "الإجازة للنوم، نبدأ يومنا الظهر"),
                VibeOption(3, "☕", "يومي يبدأ بعد قهوتين، لا تستعجلوني")
            )
        ),
        VibeQuestion(
            id = 2,
            promptAr = "جدول السفر والسياحة.. أيهما يشبهك أكثر؟",
            topicTagAr = "تخطيط الرحلة",
            options = listOf(
                VibeOption(0, "📊", "ملف Excel بالساعات والمطاعم والتذاكر"),
                VibeOption(1, "🧭", "أهم 3 معالم والباقي نكتشفه على البركة"),
                VibeOption(2, "🎲", "نمشي ورا المزاج بدون أي جدول مسبق"),
                VibeOption(3, "📸", "أرتب الجدول حسب أجمل أماكن التصوير والقهوة")
            )
        ),
        VibeQuestion(
            id = 3,
            promptAr = "أسلوب الصرف والميزانية في الطلعات والسفر؟",
            topicTagAr = "إدارة الميزانية",
            options = listOf(
                VibeOption(0, "💎", "نسافر عشان ننبسط، لا تحسبها واجد"),
                VibeOption(1, "⚖️", "توازن ذكي: نوفر بالسكن ونصرف بالتجارب"),
                VibeOption(2, "🧮", "تطبيق تقسيم المصاريف يحسب كل هللة"),
                VibeOption(3, "🛍️", "أحط ميزانية محددة بس دايماً تنكسر بالتسوق")
            )
        ),
        VibeQuestion(
            id = 4,
            promptAr = "دخلتوا مدينة جديدة.. كيف تختارون المطعم؟",
            topicTagAr = "مغامرة الأكل",
            options = listOf(
                VibeOption(0, "🍲", "نجرب الأكل الشعبي والمحلي 100%"),
                VibeOption(1, "⭐", "لازم تقييمه في خرائط جوجل فوق 4.6"),
                VibeOption(2, "🍔", "شي مضمون ومعروف عشان ما نغامر ببطننا"),
                VibeOption(3, "🚶", "نمشي بالشارع وأي مكان ريحته حلوة ندخله")
            )
        ),
        VibeQuestion(
            id = 5,
            promptAr = "طول المشي في السفر (15,000 خطوة باليوم).. موقفك؟",
            topicTagAr = "لياقة السفر",
            options = listOf(
                VibeOption(0, "👟", "المشي هو أحلى متعة لاكتشاف الشوارع!"),
                VibeOption(1, "🚕", "نتمشى ساعة وبعدها أوبر أو مترو"),
                VibeOption(2, "🛴", "سكوتر كهربائي يجمع السرعة والمتعة"),
                VibeOption(3, "🪑", "كل ساعتين لازم استراحة كافيه غصب")
            )
        ),
        VibeQuestion(
            id = 6,
            promptAr = "وصلتوا الفندق بعد رحلة طيران متعبة.. أول شي تسويه؟",
            topicTagAr = "طقوس الوصول",
            options = listOf(
                VibeOption(0, "🧳", "أرتب الشنطة بالدولاب قبل لا أرتاح"),
                VibeOption(1, "🏙️", "أغسل وجهي وأنزل أستكشف الشارع فوراً"),
                VibeOption(2, "😴", "نومة سريعة ساعتين عشان نجدد الطاقة"),
                VibeOption(3, "📶", "أشيك على الواي فاي وأرسل للأهل إني وصلت")
            )
        ),
        VibeQuestion(
            id = 7,
            promptAr = "تأخرت الرحلة أو أمطرت وخربت الخطة الخارجية.. ردة فعلك؟",
            topicTagAr = "المرونة وقت الأزمات",
            options = listOf(
                VibeOption(0, "☔", "أحلى فرصة نركض تحت المطر ونغير الخطة!"),
                VibeOption(1, "🃏", "نفتح كوتشينة أو ألعاب في اللوبي ونضحك"),
                VibeOption(2, "😤", "أتنرفز شوي لأني مخطط صح بس أتأقلم"),
                VibeOption(3, "🛍️", "نقلبها جولة مولات وكافيهات دافية")
            )
        ),
        VibeQuestion(
            id = 8,
            promptAr = "التصوير في السفر والطلعات.. مين يمسك الكاميرا؟",
            topicTagAr = "توثيق الذكريات",
            options = listOf(
                VibeOption(0, "📸", "أصور كل زاوية وأرجع بـ 2000 صورة"),
                VibeOption(1, "🎥", "فيديوهات قصيرة للريلز والمونتاج بعدين"),
                VibeOption(2, "🌅", "صورتين ثلاث للذكرى وأعيش اللحظة"),
                VibeOption(3, "🙈", "أنسى أصور وأعتمد على صور اللي معي")
            )
        ),
        VibeQuestion(
            id = 9,
            promptAr = "اختيار السكن في السفرة.. إيش أولويتك الأولى؟",
            topicTagAr = "ذوق السكن",
            options = listOf(
                VibeOption(0, "📍", "الموقع وسط المدينة قريب من كل شيء"),
                VibeOption(1, "🏔️", "إطلالة خرافية وبلكونة للقهوة"),
                VibeOption(2, "🏡", "شقة واسعة ومريحة تجمعنا كلنا معاً"),
                VibeOption(3, "🛏️", "نظيف وهادي وسعره اقتصادي لأننا بنطلع طول اليوم")
            )
        ),
        VibeQuestion(
            id = 10,
            promptAr = "تذكار السفر والهدايا قبل الرجعة..",
            topicTagAr = "هدايا الرجعة",
            options = listOf(
                VibeOption(0, "🎁", "أشتري هدايا مخصصة لأهلي وأقرب أصحابي"),
                VibeOption(1, "🧲", "مغناطيس ثلاجة وتذكار بسيط لكل مدينة"),
                VibeOption(2, "🍫", "شوكولاتة وقهوة محلية تكفي الكل"),
                VibeOption(3, "✈️", "الشنطة مليانة أغراضي، أهم شي ما أدفع وزن زائد")
            )
        )
    )

    private val boldToughQuestions = listOf(
        VibeQuestion(
            id = 1,
            promptAr = "لو جاك عرض عمل خرافي براتب مضاعف بس في دولة بعيدة تماماً عن أهلك وربعك؟",
            topicTagAr = "الطموح vs الاستقرار",
            options = listOf(
                VibeOption(0, "🚀", "أسافر فوراً، الفرص الكبيرة ما تتكرر"),
                VibeOption(1, "⏳", "أروح سنتين أجمع خبرة ومال وأرجع"),
                VibeOption(2, "🏡", "قربي من أهلي وأحبابي ما يتعوض بفلوس"),
                VibeOption(3, "🤝", "لو الشريك أو الصديق معي، ما عندي مانع")
            )
        ),
        VibeQuestion(
            id = 2,
            promptAr = "اكتشفت بالصدفة إن صديقك القريب يمر بمشكلة ويخفيها عنك عشان ما يقلقك؟",
            topicTagAr = "المواجهة بالاهتمام",
            options = listOf(
                VibeOption(0, "🫂", "أواجهه بحب وأقوله: إحنا لبعض بالمرة قبل الحلوة"),
                VibeOption(1, "☕", "أدعوه لجلسة هادية وأفتح له المجال يتكلم براحته"),
                VibeOption(2, "🕰️", "أحترم خصوصيته بس أزيد تواجدي حوله"),
                VibeOption(3, "💬", "أرسل له: أدري في شيء شاغلك، وأنا موجود متى ما احتجت")
            )
        ),
        VibeQuestion(
            id = 3,
            promptAr = "تقدر تفتح كتاب أفكار الشخص اللي قدامك وتقرأ رأيه الحقيقي فيك.. بتقرأ؟",
            topicTagAr = "جرأة الحقيقة",
            options = listOf(
                VibeOption(0, "📖", "أكيد! أحب الوضوح مهما كان صادم"),
                VibeOption(1, "🫣", "بقرأ بس صفحة الإيجابيات وأسكر الكتاب"),
                VibeOption(2, "🚫", "مستحيل، الخصوصية وجمال الظن أحلى"),
                VibeOption(3, "🤔", "بقرأ لو هو بعد يقرأ أفكاري بالمقابل")
            )
        ),
        VibeQuestion(
            id = 4,
            promptAr = "تختار تعرف تاريخ مستقبلك خلال 10 سنوات، ولا تعيشه بمفاجآته؟",
            topicTagAr = "فضول المستقبل",
            options = listOf(
                VibeOption(0, "🔮", "أبي لمحة سريعة أطمن إني بالطريق الصح"),
                VibeOption(1, "🎁", "أعيشه بمفاجآته، الحرق يخرب متعة الحياة"),
                VibeOption(2, "🎯", "أشوف النتيجة النهائية عشان أعدل أخطائي"),
                VibeOption(3, "⏳", "أفضل أصلح الماضي لو خيروني بدل المستقبل")
            )
        ),
        VibeQuestion(
            id = 5,
            promptAr = "شخص اعتذر لك بعد غلطة كبيرة جداً كسرت ثقتك.. قرارك؟",
            topicTagAr = "الفرصة الثانية",
            options = listOf(
                VibeOption(0, "🤍", "أسامح وأفتح صفحة جديدة إذا شفت ندم حقيقي"),
                VibeOption(1, "🚧", "أسامحه بقلبي بس علاقتنا مستحيل ترجع زي أول"),
                VibeOption(2, "⏰", "أحتاج وقت طويل وأفعال تثبت التغيير"),
                VibeOption(3, "🚪", "بعض الكسور لو تترمم يبقى أثرها، أفضل البعد")
            )
        ),
        VibeQuestion(
            id = 6,
            promptAr = "في نقاش حاد وأنت متأكد إنك على حق 100%.. كيف تتصرف؟",
            topicTagAr = "إدارة الجدل",
            options = listOf(
                VibeOption(0, "🎤", "أثبت وجهة نظري بالأدلة لين يقتنع"),
                VibeOption(1, "🌊", "أنسحب من النقاش، راحة بالي أهم من الانتصار"),
                VibeOption(2, "🤝", "نلتقي في منتصف الطريق ونحترم اختلافنا"),
                VibeOption(3, "😅", "أقلبها مزحة إذا حسيت الجو توتر زيادة")
            )
        ),
        VibeQuestion(
            id = 7,
            promptAr = "إيش أكثر شيء يخليك تفقد شغفك في أي علاقة أو صداقة؟",
            topicTagAr = "قاتل الشغف",
            options = listOf(
                VibeOption(0, "🧊", "البرود وقلة المبادرة من طرف واحد دايماً"),
                VibeOption(1, "🤥", "الكذب حتى في التفاصيل الصغيرة التافهة"),
                VibeOption(2, "📱", "الانشغال بالجوال وقت ما نكون جالسين سوا"),
                VibeOption(3, "😒", "كثرة الانتقاد والشكوى بدون تقدير")
            )
        ),
        VibeQuestion(
            id = 8,
            promptAr = "لو أتيحت لك فرصة تعيش يوم كامل بدون جوال ولا إنترنت ولا ساعة..",
            topicTagAr = "تحرر رقمي",
            options = listOf(
                VibeOption(0, "🌲", "أحلى يوم راحة نفسية في حياتي!"),
                VibeOption(1, "😬", "أتوتر أول ساعتين بعدين أستمتع"),
                VibeOption(2, "📚", "أخلص أشياء كنت مأجلها من سنة"),
                VibeOption(3, "😵", "مستحيل أتحمل، أحس إني مقطوع عن العالم")
            )
        ),
        VibeQuestion(
            id = 9,
            promptAr = "برأيك، إيش الأصعب على الشخص في العلاقات اليوم؟",
            topicTagAr = "واقع العلاقات",
            options = listOf(
                VibeOption(0, "💎", "تلاقي شخص صادق وواضح من البداية"),
                VibeOption(1, "🕰️", "الاستمرارية بعد ما تروح حلاوة البدايات"),
                VibeOption(2, "🗣️", "إنك تعبر عن مشاعرك بدون خوف من الفهم الغلط"),
                VibeOption(3, "⚖️", "الموازنة بين حياتك الخاصة ووقتك مع الناس")
            )
        ),
        VibeQuestion(
            id = 10,
            promptAr = "كلمة صريحة تقولها لنفسك قبل 5 سنوات لو قابلتها الحين؟",
            topicTagAr = "رسالة للماضي",
            options = listOf(
                VibeOption(0, "🌱", "لا تستعجل، كل شيء بيجي في وقته الأجمل"),
                VibeOption(1, "🛡️", "لا تعطي أكبر من حجم الناس اللي ما يقدرون"),
                VibeOption(2, "🔥", "خُذ المخاطرة اللي خفت منها، بتنجح!"),
                VibeOption(3, "💚", "ارفق بنفسك وعيش اللحظة أكثر")
            )
        )
    )

    private val weeklyChallengeQuestions = listOf(
        VibeQuestion(
            id = 1,
            promptAr = "في أمسيات الشتاء أو الجو البارد.. إيش مشروبك ومودك المفضل؟",
            topicTagAr = "أجواء الشتاء",
            options = listOf(
                VibeOption(0, "☕", "قهوة مختصة دافية وكتاب أو بودكاست"),
                VibeOption(1, "🍵", "شاي بالنعناع مع لمة وسواليف ما تنتهي"),
                VibeOption(2, "🍫", "هوت شوكلت وفيلم تحت البطانية"),
                VibeOption(3, "🔥", "جلسة نار ومشوي بالبر أو السطح")
            )
        ),
        VibeQuestion(
            id = 2,
            promptAr = "لو اختاروا لك أغنية أو صوت يعبر عن هالأسبوع من حياتك..",
            topicTagAr = "نغمة الأسبوع",
            options = listOf(
                VibeOption(0, "🎸", "إيقاع حماسي يرفع الطاقة من الصبح"),
                VibeOption(1, "🎹", "موسيقى هادية ورايقة تركز فيها"),
                VibeOption(2, "🥁", "مهرجان سرعة وضغط بس ممتع"),
                VibeOption(3, "🎧", "نوستالجيا وأغاني ذكريات قديمة")
            )
        ),
        VibeQuestion(
            id = 3,
            promptAr = "أحلى طريقة تكافئ فيها نفسك نهاية الأسبوع بعد تعب؟",
            topicTagAr = "مكافأة الإنجاز",
            options = listOf(
                VibeOption(0, "🍣", "وجبة فاخرة من مطعمي المفضل"),
                VibeOption(1, "🛍️", "أشتري قطعة كانت بخاطري من زمان"),
                VibeOption(2, "🛌", "نوم عميق بدون منبه ليوم كامل"),
                VibeOption(3, "🚗", "مشوار طويل مع أقرب شخص على قلبي")
            )
        ),
        VibeQuestion(
            id = 4,
            promptAr = "تفتح ألبوم الصور في جوالك.. أكثر صور موجودة عندك؟",
            topicTagAr = "ألبوم الجوال",
            options = listOf(
                VibeOption(0, "☕", "صور قهوة وأكل وسماء وغروب"),
                VibeOption(1, "😂", "لقطات شاشة (Screenshots) لميمز ومحادثات"),
                VibeOption(2, "🤳", "صور طلعات مع الأهل والأصدقاء"),
                VibeOption(3, "📝", "ملاحظات وقوائم وأشياء أحتاج أتذكرها")
            )
        ),
        VibeQuestion(
            id = 5,
            promptAr = "لو أهدوك يوم إضافي في الأسبوع (الثامن) وما فيه أي التزامات..",
            topicTagAr = "اليوم الإضافي",
            options = listOf(
                VibeOption(0, "✈️", "رحلة سريعة لمدينة قريبة"),
                VibeOption(1, "🎨", "أمارس هواية أهملتها من سنين"),
                VibeOption(2, "🫂", "أجمع كل اللي أحبهم على غداء طويل"),
                VibeOption(3, "🧘", "هدوء تام واستجمام بعيد عن الزحمة")
            )
        ),
        VibeQuestion(
            id = 6,
            promptAr = "أكثر شعور يطمنك لما تقعد مع شخص مقرب لك؟",
            topicTagAr = "الأمان النفسي",
            options = listOf(
                VibeOption(0, "🤫", "إن الصمت بيننا مريح ومو محرج أبداً"),
                VibeOption(1, "😂", "نضحك على أتفه الأشياء بدون تصنّع"),
                VibeOption(2, "🧠", "يفهم مقصدي حتى لو ما رتبت كلامي"),
                VibeOption(3, "🛡️", "إحساس إني أقدر أكون على طبيعتي 100%")
            )
        ),
        VibeQuestion(
            id = 7,
            promptAr = "أول ما تفتح عينك يوم الجمعة أو السبت.. إيش المود؟",
            topicTagAr = "مود الإجازة",
            options = listOf(
                VibeOption(0, "🌞", "نشيط: فطور عائلي وقهوة وطلعة بدري"),
                VibeOption(1, "🛏️", "كسل لذيذ: أقوم على الظهر بهدوء"),
                VibeOption(2, "🎮", "ألعاب ومسلسلات لين يجي الليل"),
                VibeOption(3, "🧹", "أرتب أموري وأشحن طاقتي للأسبوع الجاي")
            )
        ),
        VibeQuestion(
            id = 8,
            promptAr = "هدية غير مادية تفرحك من كل قلبك هذا الأسبوع؟",
            topicTagAr = "الهدية المعنوية",
            options = listOf(
                VibeOption(0, "💌", "رسالة تقدير عفوية تذكر موقف حلو بيننا"),
                VibeOption(1, "📞", "مكالمة صوتية طويلة من شخص مشتاق له"),
                VibeOption(2, "🚗", "أحد يمر علي فجأة يقول: جايب لك قهوة"),
                VibeOption(3, "🤲", "دعوة صادقة بظهر الغيب")
            )
        ),
        VibeQuestion(
            id = 9,
            promptAr = "عادتك اللي تحاول تلتزم فيها هالفترة؟",
            topicTagAr = "هدف الأسبوع",
            options = listOf(
                VibeOption(0, "🏃", "الرياضة والمشي اليومي"),
                VibeOption(1, "🌙", "تعديل النوم وتقليل السهر"),
                VibeOption(2, "📚", "القراءة أو تعلم مهارة جديدة"),
                VibeOption(3, "💰", "التنظيم المالي وتقليل الطلبات العشوائية")
            )
        ),
        VibeQuestion(
            id = 10,
            promptAr = "ختام تحدي الأسبوع: إيش تقييمك لطاقتك الحالية؟",
            topicTagAr = "شحن الطاقة",
            options = listOf(
                VibeOption(0, "🔋", "مفلل 100% وجاهز لأي مغامرة!"),
                VibeOption(1, "⚡", "عالية بس أحتاج طلعة حلوة تزيدها"),
                VibeOption(2, "🌤️", "رايقة ومتوازنة الحمد لله"),
                VibeOption(3, "🛌", "تحتاج شحن سريع وقهوة مضاعفة")
            )
        )
    )
}
