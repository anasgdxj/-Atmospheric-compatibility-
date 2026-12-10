const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      avatarId: "spark",
      points: 50,
      unlockedBadgeIds: ["ice_breaker"],
      quizzesCompleted: 1,
      comparisonsCompleted: 0,
      dailyStreak: 1,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(unauthDb.collection("group_challenges").get());
});

test("Owner can create, update, and read their own UserStats and CustomPack, while cross-user access fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "سارة",
      avatarId: "spark",
      points: 150,
      unlockedBadgeIds: ["ice_breaker"],
      quizzesCompleted: 2,
      comparisonsCompleted: 1,
      dailyStreak: 2,
      spontaneityScore: 4,
      socialScore: 3,
      boldnessScore: 2,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      points: 225,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification or Bob reading Alice's profile
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Custom Pack subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_packs").doc("pack_1").set({
      userId: ALICE_UID,
      title: "سواليف نص الليل",
      emoji: "🌙",
      questions: [
        { prompt: "قهوة ولا شاي؟", topicTag: "المزاج", options: ["قهوة", "شاي", "ماتشا", "ماء"] }
      ],
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_packs").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("custom_packs").get()
  );
});

test("GroupChallenge allows host creation, scoped member query, and atomic participant batch join", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const roomRef = aliceDb.collection("group_challenges").doc("SQUAD1");
  await assertSucceeds(
    roomRef.set({
      hostUid: ALICE_UID,
      hostName: "سارة",
      hostAvatarId: "spark",
      packId: "friends",
      packTitle: "أجواء الأصدقاء",
      title: "تحدي شلة الويكند",
      answers: [0, 1, 2, 3, 0, 1, 2, 3, 0, 1],
      participantCount: 0,
      memberUids: [ALICE_UID],
      scoreboard: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Scoped query succeeds; unfiltered list fails
  await assertSucceeds(
    aliceDb.collection("group_challenges").where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("group_challenges").get());

  // Bob can get specific room by ID and join atomically with submission doc
  const bobRoomRef = bobDb.collection("group_challenges").doc("SQUAD1");
  await assertSucceeds(bobRoomRef.get());

  const batch = bobDb.batch();
  const nowTs = new Date(Date.now() - 1000);
  batch.set(bobRoomRef.collection("submissions").doc(BOB_UID), {
    userId: BOB_UID,
    hostUid: ALICE_UID,
    participantName: "فهد",
    avatarId: "fox",
    answers: [0, 1, 2, 3, 0, 1, 2, 3, 1, 2],
    matchPercentage: 80,
    matchesCount: 8,
    chemistryTitle: "كيمياء عالية وموجة واحدة",
    createdAt: nowTs,
    updatedAt: nowTs,
  });
  batch.update(bobRoomRef, {
    memberUids: [ALICE_UID, BOB_UID],
    participantCount: 1,
    scoreboard: [
      {
        uid: BOB_UID,
        name: "فهد",
        avatarId: "fox",
        percentage: 80,
        matchesCount: 8,
        chemistryTitle: "كيمياء عالية وموجة واحدة",
      }
    ],
    updatedAt: nowTs,
  });
  await assertSucceeds(batch.commit());

  // Updating participantCount without submission fails
  await assertFails(
    bobRoomRef.update({
      participantCount: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
