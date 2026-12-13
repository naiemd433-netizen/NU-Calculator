const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_nu_123";
const BOB_UID = "bob_nu_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validRecordPayload(uid, createdAt, updatedAt) {
  return {
    userId: uid,
    profileName: "B.A. Honours in English",
    facultyId: "arts",
    departmentId: "english",
    departmentNameEn: "English",
    departmentNameBn: "ইংরেজি",
    sessionLabel: "2021-22",
    calculationMode: "PAPER_WISE",
    years: [
      {
        yearNumber: 1,
        quickTotalCredits: 28.0,
        quickEarnedPoints: 93.0,
        courses: [
          {
            courseId: "c_211501",
            paperCode: "211501",
            titleEn: "History of the Emergence of Independent Bangladesh",
            titleBn: "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস",
            credit: 4.0,
            letterGrade: "A",
          },
        ],
      },
    ],
    createdAt,
    updatedAt,
  };
}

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

test("Unauthenticated user: cannot read or write academic records", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("records").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("records").doc("rec_1").set(
      validRecordPayload(ALICE_UID, past, past)
    )
  );
});

test("Authenticated owner: valid create, partial update, list, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const recordRef = aliceDb.collection("users").doc(ALICE_UID).collection("records").doc("rec_1");
  await assertSucceeds(recordRef.set(validRecordPayload(ALICE_UID, created, created)));

  // List query matching Kotlin repository: users/{uid}/records
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("records").get());

  // Partial update preserving createdAt and userId
  await assertSucceeds(
    recordRef.update({
      calculationMode: "YEAR_WISE",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(recordRef.delete());
});

test("Authenticated owner: rejects @DocumentId 'id' key, ghost fields, immutable mutation, invalid mode, future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Rejects 'id' field in create map
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("records").doc("rec_bad_id").set({
      id: "rec_bad_id",
      ...validRecordPayload(ALICE_UID, created, created),
    })
  );

  // Rejects future createdAt timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("records").doc("rec_future").set(
      validRecordPayload(ALICE_UID, new Date(Date.now() + 60000), created)
    )
  );

  // Create valid doc to test update guards
  const recordRef = aliceDb.collection("users").doc(ALICE_UID).collection("records").doc("rec_guard");
  await assertSucceeds(recordRef.set(validRecordPayload(ALICE_UID, created, created)));

  // Rejects modifying createdAt
  await assertFails(
    recordRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Rejects invalid calculationMode enum
  await assertFails(
    recordRef.update({
      calculationMode: "INVALID_MODE",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Rejects ghost field
  await assertFails(
    recordRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation: Alice cannot read, list, create, update, or delete Bob's records", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(BOB_UID).collection("records").doc("bob_rec").set(
      validRecordPayload(BOB_UID, created, created)
    );
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobRecords = aliceDb.collection("users").doc(BOB_UID).collection("records");

  await assertFails(bobRecords.get());
  await assertFails(bobRecords.doc("bob_rec").get());
  await assertFails(bobRecords.doc("bob_rec").update({ profileName: "Hacked", updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bobRecords.doc("bob_rec").delete());
  await assertFails(bobRecords.doc("alice_inject").set(validRecordPayload(ALICE_UID, created, created)));
});
