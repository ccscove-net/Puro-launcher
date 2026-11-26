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

function validProfilePayload(uid, timestampDate) {
  return {
    userId: uid,
    layoutMode: "list",
    icon3DStyle: "keycap",
    showBatteryPercent: true,
    use24HourClock: true,
    showGridLabels: true,
    hiddenPackages: ["com.example.distraction"],
    favorites: [
      {
        id: "fn_phone",
        kind: "FUNCTION",
        label: "Teléfono",
        subtitle: "Llamadas y teclado",
        functionId: "fn_phone",
        packageName: "",
      },
    ],
    gestures: {
      swipe_up: {
        action: "open_drawer",
        targetPackageName: "",
        targetAppLabel: "",
      },
    },
    createdAt: timestampDate,
    updatedAt: timestampDate,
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

test("Unauthenticated user: cannot read or write launcher profiles", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("launcher_profiles").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("launcher_profiles")
      .doc("default")
      .set(validProfilePayload(ALICE_UID, ts))
  );
});

test("Authenticated owner: valid create, read, list, partial update, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const docRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("launcher_profiles")
    .doc("default");

  await assertSucceeds(docRef.set(validProfilePayload(ALICE_UID, created)));
  await assertSucceeds(docRef.get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("launcher_profiles").get()
  );

  // Partial update preserving immutable createdAt & userId
  await assertSucceeds(
    docRef.update({
      layoutMode: "grid",
      icon3DStyle: "emboss",
      hiddenPackages: ["com.example.distraction", "com.social.app"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(docRef.delete());
});

test("Authenticated owner: rejects shadow fields, @DocumentId id injection, immutable mutation, invalid enum, and future timestamp", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const baseRef = aliceDb.collection("users").doc(ALICE_UID).collection("launcher_profiles");

  // Shadow/ghost field on create
  await assertFails(
    baseRef.doc("ghost_test").set({
      ...validProfilePayload(ALICE_UID, created),
      isAdmin: true,
    })
  );

  // @DocumentId `id` key forbidden on write
  await assertFails(
    baseRef.doc("id_test").set({
      id: "id_test",
      ...validProfilePayload(ALICE_UID, created),
    })
  );

  // Invalid layoutMode enum
  await assertFails(
    baseRef.doc("bad_enum").set({
      ...validProfilePayload(ALICE_UID, created),
      layoutMode: "carousel",
    })
  );

  // Future timestamp (> request.time)
  await assertFails(
    baseRef.doc("future_ts").set(validProfilePayload(ALICE_UID, new Date(Date.now() + 60000)))
  );

  // Create valid doc then attempt immutable createdAt & userId tamper on update
  await assertSucceeds(baseRef.doc("default").set(validProfilePayload(ALICE_UID, created)));
  await assertFails(
    baseRef.doc("default").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    baseRef.doc("default").update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation: Alice cannot read, list, create, update, or delete Bob's launcher profile", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("launcher_profiles")
      .doc("default")
      .set(validProfilePayload(BOB_UID, new Date(Date.now() - 10000)));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobProfileRef = aliceDb
    .collection("users")
    .doc(BOB_UID)
    .collection("launcher_profiles")
    .doc("default");

  await assertFails(bobProfileRef.get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("launcher_profiles").get()
  );
  await assertFails(
    bobProfileRef.update({ layoutMode: "grid", updatedAt: new Date(Date.now() - 1000) })
  );
  await assertFails(bobProfileRef.delete());
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("launcher_profiles")
      .doc("spoof")
      .set(validProfilePayload(ALICE_UID, new Date(Date.now() - 1000)))
  );
});
