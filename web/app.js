import {PACKS,PACK_META} from "./questions.js";
import {decodeChallenge,calculateCompatibility} from "./challenge.js";

const root=document.getElementById("app");
const challenge=decodeChallenge(location.href,Object.keys(PACKS));
const query=new URLSearchParams(location.search);
const token=query.get("d")||"";
let playerName="",step=0,answers=Array(10).fill(null),result=null;
const pack=challenge?PACK_META[challenge.pack]:null;
const questions=challenge?PACKS[challenge.pack]:[];

function el(tag,cls="",text=""){const e=document.createElement(tag);if(cls)e.className=cls;if(text)e.textContent=text;return e;}
function btn(text,cls,action){const e=el("button",cls,text);e.type="button";e.addEventListener("click",action);return e;}
function shell(){root.replaceChildren();const h=el("header","header");const symbol=el("span","symbol","✦");const brand=el("div","brand");brand.append(el("b","","تطابق الأجواء"),el("small","","VibeMatch"));h.append(symbol,brand,el("span","pill","تحدي مباشر"));root.append(h);}
function panel(){return el("section","panel");}
function renderInvalid(){shell();const p=panel();p.append(el("div","hero-icon","🔗"),el("p","eyebrow","رابط الدعوة"),el("h1","","تعذّر فتح هذا التحدي"),el("p","muted","قد يكون الرابط ناقصاً أو تم نسخه بشكل غير كامل. اطلب من المرسل إعادة مشاركته."),btn("العودة", "primary",()=>location.href="/"));root.append(p);}
function renderIntro(){
 shell();
 const install=el("section","install-card");
 install.append(el("h2","","التجربة الأفضل داخل التطبيق"),el("p","","ثبّت تطابق الأجواء ثم ارجع إلى هذه الصفحة واضغط «فتح التحدي في التطبيق»؛ سيُفتح نفس التحدي دون أن تفقد رابط الدعوة."));
 const installActions=el("div","install-actions");
 const download=document.createElement("a");download.className="install-link download";download.href="/download";download.textContent="تنزيل التطبيق APK";download.setAttribute("aria-label","تنزيل تطبيق تطابق الأجواء");
 const open=document.createElement("a");open.className="install-link open";open.href=location.href;open.textContent="فتح التحدي في التطبيق";
 installActions.append(download,open);
 install.append(installActions,el("p","install-note","بعد اكتمال التثبيت، ارجع إلى هذه الصفحة واضغط زر فتح التحدي. إذا لم يفتح التطبيق، يمكنك إكمال التحدي من المتصفح."));
 const p=panel();p.append(el("div","hero-icon",pack.emoji),el("p","eyebrow","وصلك تحدٍ جديد"),el("h1","",challenge.creatorName+" يتحداك في "+pack.title),el("p","muted",pack.subtitle),el("div","info-line","١٠ أسئلة · ٤ اختيارات · النتيجة فوراً"));
 const form=el("form","form");const label=el("label","","الاسم الذي سيظهر في النتيجة");const input=el("input","name-input");input.type="text";input.maxLength=50;input.required=true;input.autocomplete="nickname";input.placeholder="اكتب اسمك أو لقبك";label.append(input);const start=el("button","primary","أكمل التحدي من المتصفح");start.type="submit";form.append(label,start);form.addEventListener("submit",ev=>{ev.preventDefault();playerName=input.value.trim();if(playerName)renderQuestion();});p.append(form,el("p","privacy","يمكنك المشاركة دون تثبيت التطبيق أو إنشاء حساب. تتم مقارنة الإجابات داخل متصفحك على جهازك."));root.append(install,p);
}
function renderQuestion(){
 shell();const p=panel();const heading=el("div","progress-head");heading.append(el("span","eyebrow","السؤال "+(step+1)+" من 10"),el("b","",(step+1)*10+"%"));const track=el("div","track");const fill=el("span","fill");fill.style.width=((step+1)*10)+"%";track.append(fill);p.append(heading,track,el("span","topic",questions[step].topic),el("h2","question",questions[step].prompt));
 const choices=el("div","choices");questions[step].options.forEach(option=>{const choice=btn("", "choice"+(answers[step]===option.id?" chosen":""),()=>{answers[step]=option.id;renderQuestion();});choice.append(el("span","emoji",option.emoji),el("span","choice-text",option.label));if(answers[step]===option.id)choice.append(el("b","tick","✓"));choices.append(choice);});p.append(choices);
 const nav=el("div","nav");nav.append(btn("السابق","quiet",()=>{if(step>0){step--;renderQuestion();}else renderIntro();}));nav.append(btn(step===9?"احسب التوافق":"التالي","primary",()=>{if(answers[step]===null){p.classList.add("warn");return;}if(step===9){result=calculateCompatibility(challenge,playerName,answers,questions);renderResult();}else{step++;renderQuestion();}}));p.append(nav);root.append(p);
}
function pointSection(title,items,empty,side){const s=el("section","result-section");s.append(el("h3","",title));if(!items.length){s.append(el("p","muted",empty));return s;}items.forEach(item=>{const row=el("article","point");row.append(el("small","topic",item.topicTag),el("p","",item.questionPrompt),el("p","answer",""+side+": "+item.playerBChoice),el("p","answer",challenge.creatorName+": "+item.playerAChoice));s.append(row);});return s;}
function renderResult(){
 shell();const p=panel();const hero=el("div","result-hero");hero.append(el("div","score",result.percentage+"%"),el("p","eyebrow","نتيجة التوافق"),el("h1","",result.chemistryTitle),el("p","muted",result.chemistrySubtitle));const counts=el("div","stats");counts.append(el("div","stat",""+result.matchesCount+"/10\nإجابات متطابقة"),el("div","stat",""+(10-result.matchesCount)+"/10\nاختلافات"));hero.append(counts);p.append(hero);
 const summary=el("div","summary");summary.append(el("b","","قراءة أجوائكم"),el("p","",result.vipTeaserSummary),el("p","tip",result.vipDeepTip));p.append(summary);
 p.append(pointSection("نقاط التشابه",result.topMatches,"كل إجاباتكم كانت متطابقة.","أنت"),pointSection("الاختلافات",result.topDifferences,"لم تظهر اختلافات في إجاباتكم.","أنت"));
 const actions=el("div","actions");actions.append(btn("مشاركة النتيجة","primary",async()=>{const text="أنا "+playerName+" تحديت "+challenge.creatorName+" في «"+pack.title+"» ونتيجة توافقنا "+result.percentage+"%!\n"+location.href;try{if(navigator.share)await navigator.share({title:"نتيجة تطابق الأجواء",text,url:location.href});else{await navigator.clipboard.writeText(text);alert("تم نسخ النتيجة والرابط.");}}catch(err){if(err.name!=="AbortError")alert("تعذرت المشاركة من هذا المتصفح.");}}));

 actions.append(btn("إعادة المحاولة","quiet",()=>{step=0;answers=Array(10).fill(null);result=null;renderIntro();}));p.append(actions,el("p","privacy","رابط الدعوة يحتوي على إجابات صاحب التحدي بصيغة Base64 للترميز فقط، وليست تشفيراً. لا تضعوا فيه معلومات سرية."));root.append(p);
}
if(challenge)renderIntro();else renderInvalid();
