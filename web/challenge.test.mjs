import test from "node:test";
import assert from "node:assert/strict";
import {PACKS} from "./questions.js";
import {buildShareUrl,decodeChallenge,calculateCompatibility} from "./challenge.js";
const ids=Object.keys(PACKS), answers=[0,1,2,3,0,1,2,3,0,1];
test("all seven app packs contain ten questions and four options each",()=>{
 assert.equal(ids.length,7);
 for(const qs of Object.values(PACKS)){assert.equal(qs.length,10);for(const q of qs){assert.ok(q.prompt.trim());assert.ok(q.topic.trim());assert.equal(q.options.length,4);assert.deepEqual(q.options.map(x=>x.id),[0,1,2,3]);}}
});
test("HTTPS challenge link roundtrips Arabic payload",()=>{
 const payload={creatorName:"سارة",pack:"weekly_challenge",answers};
 const url=buildShareUrl(payload);
 assert.match(url,/^https:\/\/vibematch-challenge\\.anasgdxj\\.workers\\.dev\/c\\?d=VM1-/);
 assert.deepEqual(decodeChallenge(url,ids),payload);
});
test("malformed links, unknown packs and bad answer indexes are rejected",()=>{
 assert.equal(decodeChallenge("https://vibematch-challenge.anasgdxj.workers.dev/c?d=VM1-invalid",ids),null);
 const bad=buildShareUrl({creatorName:"سارة",pack:"friends",answers:[0,1,2,3,0,1,2,3,0,4]});
 assert.equal(decodeChallenge(bad,ids),null);
 const json=JSON.stringify({n:"سارة",p:"unknown",a:answers});
 const token="VM1-"+Buffer.from(json,"utf8").toString("base64url");
 assert.equal(decodeChallenge(token,ids),null);
});
test("browser score matches Android 80 percent fixture",()=>{
 const payload={creatorName:"سارة",pack:"weekly_challenge",answers};
 const other=[0,1,2,3,0,1,2,3,1,2];
 const score=calculateCompatibility(payload,"فهد",other,PACKS.weekly_challenge);
 assert.equal(score.percentage,80);assert.equal(score.matchesCount,8);assert.equal(score.topMatches.length,3);assert.equal(score.topDifferences.length,2);
});
test("incomplete and invalid answer arrays cannot be scored",()=>{
 const payload={creatorName:"سارة",pack:"friends",answers};
 assert.throws(()=>calculateCompatibility(payload,"فهد",[0,1],PACKS.friends));
 assert.throws(()=>calculateCompatibility(payload,"فهد",[0,1,2,3,0,1,2,3,0,5],PACKS.friends));
});
