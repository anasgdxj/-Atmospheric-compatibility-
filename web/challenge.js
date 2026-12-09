export const SHARE_BASE_URL = "https://vibematch-challenge.anasgdxj.workers.dev/c";

export function encodePayload(payload) {
  const bytes = new TextEncoder().encode(JSON.stringify({n:String(payload.creatorName).trim(),p:payload.pack,a:payload.answers}));
  let binary = "";
  bytes.forEach(byte => binary += String.fromCharCode(byte));
  return "VM1-" + btoa(binary).replace(/\+/g,"-").replace(/\//g,"_").replace(/=+$/g,"");
}

export function buildShareUrl(payload, baseUrl = SHARE_BASE_URL) {
  return baseUrl + "?d=" + encodeURIComponent(encodePayload(payload));
}

export function decodeChallenge(rawInput, validPackIds) {
  try {
    const raw = String(rawInput || "").trim();
    if (!raw) return null;
    let token = raw;
    if (raw.includes("d=")) {
      const parsed = new URL(raw, SHARE_BASE_URL);
      token = parsed.searchParams.get("d") || "";
    }
    token = decodeURIComponent(token).trim();
    if (token.startsWith("VM1-")) token = token.slice(4);
    if (!token || !/^[A-Za-z0-9_-]+$/.test(token)) return null;
    const normalized = token.replace(/-/g,"+").replace(/_/g,"/");
    const padded = normalized + "=".repeat((4-normalized.length%4)%4);
    const binary = atob(padded);
    const bytes = Uint8Array.from(binary, ch => ch.charCodeAt(0));
    const data = JSON.parse(new TextDecoder().decode(bytes));
    if (!data || typeof data.n !== "string" || !data.n.trim() || data.n.trim().length > 50) return null;
    if (typeof data.p !== "string" || !validPackIds.includes(data.p)) return null;
    if (!Array.isArray(data.a) || data.a.length !== 10 || !data.a.every(v => Number.isInteger(v) && v >= 0 && v <= 3)) return null;
    return {creatorName:data.n.trim(),pack:data.p,answers:data.a};
  } catch {
    return null;
  }
}

export function calculateCompatibility(payload, playerName, partnerAnswers, questions) {
  if (!Array.isArray(questions) || questions.length !== 10) throw new Error("Invalid challenge");
  if (!Array.isArray(partnerAnswers) || partnerAnswers.length !== 10 ||
      !partnerAnswers.every(v => Number.isInteger(v) && v >= 0 && v <= 3)) throw new Error("All ten answers required");
  const points = questions.map((q,i) => {
    const a=payload.answers[i], b=partnerAnswers[i], optA=q.options[a], optB=q.options[b];
    return {questionPrompt:q.prompt,topicTag:q.topic,playerAChoice:optA.emoji+" "+optA.label,playerBChoice:optB.emoji+" "+optB.label,isMatch:a===b};
  });
  const matches=points.filter(x=>x.isMatch), diffs=points.filter(x=>!x.isMatch);
  const percentage=Math.round(matches.length/Math.max(questions.length,1)*100);
  const bands=[
    [85,"توأم أرواح بالأجواء","تناغم خيالي! أفكاركم ومودكم متقارب لدرجة تخوّف من كثر التشابه."],
    [65,"كيمياء عالية وموجة واحدة","تفهمون بعض بسهولة، والاختلافات البسيطة بينكم تزيد الجو حلاوة."],
    [45,"نصف متطابق ونصف مفاجآت","تتفقون في الأساسيات، وكل واحد عنده لمسة مختلفة تكسر الروتين."],
    [25,"أضداد تثير الفضول","اختلافكم واضح، لكن هذا بالضبط اللي يخلي سواليفكم ما تخلص!"],
    [0,"عوالم مختلفة تماماً","كل واحد فيكم عايش في مجرة، لكن المفارقة إنكم تستمتعون باكتشاف بعض!"]
  ];
  const [,chemistryTitle,chemistrySubtitle]=bands.find(([minimum])=>percentage>=minimum);
  const summaries={
    friends:"تحليل ديناميكية الصداقة بين "+payload.creatorName+" و"+playerName+" يكشف توازناً في طاقة الطلعات واتخاذ القرار العفوي.",
    couples:"خريطة المشاعر بين "+payload.creatorName+" و"+playerName+" توضح كيف يتكامل أسلوب التعبير والاحتواء في الأوقات الهادئة والصعبة.",
    trending:"بصمة المزاج اليومي بين "+payload.creatorName+" و"+playerName+" تبرز نقاط التقاء الكوميديا وردود الفعل السريعة.",
    real_friendship:"مؤشر الثقة والوفاء بين "+payload.creatorName+" و"+playerName+" يوضح طريقة تعاملكما في المواقف الحساسة وحفظ الأسرار.",
    travel_hangout:"توافق السفر بين "+payload.creatorName+" و"+playerName+" يكشف انسجامكما في الميزانية، التخطيط، وروح المغامرة.",
    bold_tough:"تحليل الصراحة والقرارات المصيرية بين "+payload.creatorName+" و"+playerName+" يعكس عمق التقارب في القيم والحدود.",
    weekly_challenge:"بصمة تحدي الأسبوع بين "+payload.creatorName+" و"+playerName+" تجمع لحظاتكما الموسمية وتوضح تناغم طاقتكما الحالية."
  };
  const tip=diffs.length
    ?"نصيحة التقارب: انتبها لنقطة «"+diffs[0].topicTag+"» — التفاهم فيها يرفع التوافق بنسبة أكبر في مواقفكم الجاية."
    :"نصيحة التقارب: جربوا تحدي باقة جديدة معاً لاكتشاف جوانب ما سبق فتحتوها في سواليفكم!";
  return {playerAName:payload.creatorName,playerBName:String(playerName).trim(),percentage,matchesCount:matches.length,totalQuestions:10,chemistryTitle,chemistrySubtitle,topMatches:matches.slice(0,3),topDifferences:diffs.slice(0,3),vipTeaserSummary:summaries[payload.pack],vipDeepTip:tip};
}
