const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated users cannot read or write any user collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      displayName: "Hacker",
      targetExam: "UPSC CSE",
      dailyHours: 4,
      examDateLabel: "May 2027",
      streakDays: 0,
      totalXp: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("attempts").get()
  );
});

test("User profile create, partial update, immutable createdAt, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      displayName: "Aarav Sharma",
      targetExam: "UPSC CSE",
      dailyHours: 6,
      examDateLabel: "UPSC Prelims 2027",
      streakDays: 1,
      totalXp: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      targetExam: "SSC CGL",
      dailyHours: 5,
      totalXp: 50,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalXp: 100,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      totalXp: 9999,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Listing users collection is forbidden
  await assertFails(aliceDb.collection("users").get());
});

test("Quiz attempts create, list alignment, immutability, and bounds checks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("att_1").set({
      questionId: "pyq_1996_pol_01",
      exam: "UPSC CSE",
      subject: "Polity & Constitution",
      topic: "Fundamental Rights",
      year: 1996,
      selectedIndex: 1,
      correctIndex: 1,
      correct: true,
      timeSpentSec: 34,
      source: "PYQ",
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").get()
  );

  // Reject update on immutable attempt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("att_1").update({
      correct: false,
    })
  );

  // Reject invalid @DocumentId `id` field inside payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("att_2").set({
      id: "att_2",
      questionId: "pyq_1996_pol_01",
      exam: "UPSC CSE",
      subject: "Polity & Constitution",
      topic: "Fundamental Rights",
      year: 1996,
      selectedIndex: 0,
      correctIndex: 1,
      correct: false,
      timeSpentSec: 12,
      source: "PYQ",
      createdAt: now,
    })
  );

  // Reject cross-user list
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("attempts").get()
  );
});

test("Saved questions create with optional source fields, partial update, and delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_questions").doc("sq_1").set({
      questionText: "Which Article empowers the Supreme Court to issue writs?",
      options: ["Article 19", "Article 32", "Article 226", "Article 368"],
      correctIndex: 1,
      explanation: "Article 32 guarantees the right to constitutional remedies.",
      exam: "SSC CGL",
      subject: "Polity & Constitution",
      topic: "Writs",
      year: 2024,
      origin: "PYQ",
      mastered: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_questions").doc("sq_2").set({
      questionText: "Consider statements about RBI Monetary Policy Committee.",
      options: ["Only 1", "Only 2", "Both 1 and 2", "Neither"],
      correctIndex: 2,
      explanation: "MPC has 6 members chaired by the RBI Governor.",
      exam: "UPSC CSE",
      subject: "Indian Economy",
      topic: "Monetary Policy",
      year: 2026,
      sourceTitle: "RBI holds repo rate steady",
      sourceUrl: "https://example.com/news",
      origin: "AI_NEWS",
      mastered: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_questions").doc("sq_1").update({
      mastered: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_questions").doc("sq_1").update({
      mastered: false,
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_questions").doc("sq_1").delete()
  );
});

test("Study plan tasks create, toggle completed, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_plans").doc("plan_1").set({
      dayLabel: "Day 1",
      title: "Revise Constitutional Amendments 42nd and 44th",
      subject: "Polity & Constitution",
      exam: "UPSC CSE",
      focusType: "WEAK_AREA",
      durationMin: 45,
      priority: "HIGH",
      reason: "Accuracy in Polity dropped below 60% in recent attempts.",
      completed: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_plans").doc("plan_1").update({
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("study_plans").doc("plan_1").update({
      completed: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Course progress and personal study notes rules enforcement", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("course_progress").doc("course_polity_101").set({
      title: "Indian Polity Mastery",
      enrolled: true,
      completedLessonIds: ["pol_l1", "pol_l2"],
      lastLessonId: "pol_l2",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("course_progress").doc("course_polity_101").update({
      completedLessonIds: ["pol_l1", "pol_l2", "pol_l3"],
      lastLessonId: "pol_l3",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("course_progress").doc("course_polity_101").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      title: "Fundamental Rights Writs",
      content: "Article 32 (SC) and Article 226 (HC) cover five writs.",
      subject: "Polity & Constitution",
      exam: "UPSC CSE",
      pinned: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      pinned: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notes").get()
  );
});

