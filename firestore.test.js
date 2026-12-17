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

test("Unauthenticated user cannot read or write progress or readings", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("readings").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      currentRankIndex: 0,
      xp: 0,
      completedModuleIds: [],
      passedQuizRanks: [],
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create and update UserProgress, while spoofing, ghost keys, or invalid rank fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Amadou",
      currentRankIndex: 0,
      xp: 50,
      completedModuleIds: ["maternelle_1"],
      passedQuizRanks: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      currentRankIndex: 1,
      xp: 150,
      completedModuleIds: ["maternelle_1", "maternelle_2"],
      passedQuizRanks: [0],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject rank out of range
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      currentRankIndex: 99,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject cross-user write
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
});

test("Owner can create, list, update title/notes/question, and delete SavedReading; rejects @DocumentId id field, invalid notes/houses, and cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const sixteenHouses = [
    "1121", "1222", "2111", "2212",
    "1122", "1212", "2112", "1211",
    "2211", "1221", "2121", "2221",
    "1111", "2122", "2222", "1112",
  ];

  const validReading = {
    userId: ALICE_UID,
    title: "Commerce Décembre",
    question: "Mon projet commercial va-t-il prospérer ?",
    questionHouse: 2,
    taskinName: "WEST_AFRICAN_BAMANANKAN",
    castingMethod: "SAND_TAP",
    mothersBinary: ["1121", "1222", "2111", "2212"],
    allHousesBinary: sixteenHouses,
    judgeName: "Moussa",
    sentenceName: "Adama",
    harmonyScore: 84,
    summaryVerdict: "Favorable dans la Maison des Biens.",
    interpretationNotes: "M2 en accord avec M10 ; offrir du lait frais.",
    createdAt: created,
    updatedAt: created,
  };

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("read_1").set(validReading)
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").get()
  );

  // Partial update of title, question, and interpretationNotes
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("read_1").update({
      title: "Commerce Décembre (Suivi)",
      question: "Question précisée",
      questionHouse: 10,
      interpretationNotes: "Résultat positif confirmé après 7 jours.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject oversized interpretationNotes (> 4000 chars)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("read_1").update({
      interpretationNotes: "a".repeat(4001),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid allHousesBinary length (must be 16 when supplied)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("read_bad_houses").set({
      ...validReading,
      allHousesBinary: ["1121", "1222"],
    })
  );

  // Reject @DocumentId `id` field inside payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("read_2").set({
      id: "read_2",
      ...validReading,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("read_3").set({
      ...validReading,
      createdAt: new Date(Date.now() + 120000),
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // Reject cross-user read or delete
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("readings").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("readings").doc("read_1").delete());

  // Owner delete succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("read_1").delete()
  );
});

test("Owner can create, list, update, and delete PersonalNote; rejects cross-user, ghost keys, and invalid payloads", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const validNote = {
    userId: ALICE_UID,
    title: "Méditation de l'aube",
    content: "Youssouf en M15 confirme la paix du foyer.",
    category: "SPIRITUEL",
    linkedFigureBinary: "1121",
    linkedReadingTitle: "Consultation Matin",
    pinned: true,
    createdAt: created,
    updatedAt: created,
  };

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set(validNote)
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set(validNote)
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      title: "Méditation confirmée",
      content: "Saraka accompli avec du lait frais.",
      category: "SARAKA",
      pinned: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid category
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      category: "UNKNOWN_CAT",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject @DocumentId id field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_2").set({
      id: "note_2",
      ...validNote,
    })
  );

  // Reject cross-user read or write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").delete());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").delete()
  );
});
