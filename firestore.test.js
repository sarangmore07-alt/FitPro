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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid = ALICE_UID, overrides = {}) {
  const now = new Date(Date.now() - 10000);
  return {
    userId: uid,
    athleteId: "IR-48A9-K2F1",
    displayName: "Alex Rivera",
    email: "alex@example.com",
    xp: 120,
    rankTier: "BRONZE",
    currentStreak: 3,
    longestStreak: 5,
    totalWorkouts: 4,
    totalWaterMl: 8500,
    lastWorkoutDate: "2026-12-30",
    dailyWaterGoalMl: 3000,
    dailyProteinGoalG: 140,
    fitnessGoal: "MUSCLE_GAIN",
    dietPreference: "OMNIVORE",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validWorkout(uid = ALICE_UID, overrides = {}) {
  const now = new Date(Date.now() - 10000);
  return {
    userId: uid,
    date: "2026-12-30",
    title: "Push Day Power",
    focusArea: "CHEST_TRICEPS",
    durationMinutes: 55,
    caloriesBurned: 420,
    waterBreaksCount: 4,
    waterDuringWorkoutMl: 1000,
    effortLevel: "HARD",
    exercises: [
      { name: "Bench Press", sets: 4, reps: 8, weightKg: 80.0 },
      { name: "Overhead Press", sets: 3, reps: 10, weightKg: 45.0 },
    ],
    notes: "Felt strong on the final set.",
    xpAwarded: 75,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validWaterLog(uid = ALICE_UID, overrides = {}) {
  const now = new Date(Date.now() - 10000);
  return {
    userId: uid,
    date: "2026-12-30",
    amountMl: 350,
    note: "Mid-set break",
    duringWorkout: true,
    loggedAtMillis: Date.now() - 10000,
    createdAt: now,
    ...overrides,
  };
}

function validDish(uid = ALICE_UID, overrides = {}) {
  const now = new Date(Date.now() - 10000);
  return {
    userId: uid,
    name: "Crispy Paneer & Quinoa Power Bowl",
    mealType: "LUNCH",
    proteinGrams: 42,
    calories: 560,
    carbsGrams: 48,
    fatGrams: 18,
    prepMinutes: 20,
    tag: "New Try",
    description: "High-protein recovery bowl with complete amino acids.",
    ingredients: ["150g paneer", "1 cup cooked quinoa", "100g edamame"],
    steps: ["Sear paneer cubes until golden", "Assemble over warm quinoa"],
    dateConsumed: "2026-12-30",
    tried: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(validProfile()));
  await assertFails(db.collection("users").doc(ALICE_UID).collection("workouts").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("waterLogs").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("savedDishes").get());
});

test("Owner can create and partially update UserProfile; immutable fields protected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(validProfile()));
  await assertSucceeds(profileRef.get());
  await assertFails(aliceDb.collection("users").get()); // list forbidden

  await assertSucceeds(
    profileRef.update({
      xp: 200,
      rankTier: "BRONZE",
      totalWorkouts: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable athleteId mutation denied
  await assertFails(
    profileRef.update({
      athleteId: "IR-FAKE-9999",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable createdAt mutation denied
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field injection denied
  await assertFails(
    profileRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid optional avatarGender updates succeed
  await assertSucceeds(
    profileRef.update({
      avatarGender: "FEMALE",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(
    profileRef.update({
      avatarGender: "MALE",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Invalid avatarGender rejected
  await assertFails(
    profileRef.update({
      avatarGender: "OTHER",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Creating profile with avatarGender succeeds
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set(validProfile(BOB_UID, { avatarGender: "FEMALE" }))
  );
  await assertFails(
    bobDb.collection("users").doc("bob_bad").set(validProfile("bob_bad", { avatarGender: "INVALID" }))
  );
});

test("Cross-user access is completely blocked", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfile(BOB_UID));
    await db.collection("users").doc(BOB_UID).collection("workouts").doc("w1").set(validWorkout(BOB_UID));
    await db.collection("users").doc(BOB_UID).collection("waterLogs").doc("h1").set(validWaterLog(BOB_UID));
    await db.collection("users").doc(BOB_UID).collection("savedDishes").doc("d1").set(validDish(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("workouts").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("waterLogs").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("savedDishes").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("workouts").doc("w1").delete()
  );
});

test("Owner can CRUD workouts and list queries succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("workouts");

  // Empty collection list succeeds (no resource.data reference in rule)
  await assertSucceeds(col.get());

  // Valid create (no @DocumentId `id` field)
  await assertSucceeds(col.doc("w_1").set(validWorkout()));
  await assertSucceeds(col.orderBy("date", "desc").get());

  // Reject extra `id` key
  await assertFails(col.doc("w_bad").set(validWorkout(ALICE_UID, { id: "w_bad" })));

  // Reject invalid future timestamp
  await assertFails(
    col.doc("w_future").set(validWorkout(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );

  // Reject bad focusArea enum
  await assertFails(col.doc("w_enum").set(validWorkout(ALICE_UID, { focusArea: "UNKNOWN" })));

  // Partial update allowed
  await assertSucceeds(
    col.doc("w_1").update({
      notes: "Updated post-session notes",
      durationMinutes: 60,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Delete allowed
  await assertSucceeds(col.doc("w_1").delete());
});

test("Owner can create, list, and delete waterLogs (updates blocked)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("waterLogs");

  await assertSucceeds(col.get());
  await assertSucceeds(col.doc("h_1").set(validWaterLog()));
  await assertSucceeds(col.where("date", "==", "2026-12-30").get());

  // Out-of-bounds amount rejected
  await assertFails(col.doc("h_bad").set(validWaterLog(ALICE_UID, { amountMl: 5000 })));

  // Update disallowed
  await assertFails(col.doc("h_1").update({ amountMl: 500 }));

  // Delete allowed
  await assertSucceeds(col.doc("h_1").delete());
});

test("Owner can CRUD savedDishes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("savedDishes");

  await assertSucceeds(col.get());
  await assertSucceeds(col.doc("d_1").set(validDish()));
  await assertSucceeds(
    col.doc("d_1").update({
      tried: true,
      dateConsumed: "2026-12-30",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(col.doc("d_bad").set(validDish(ALICE_UID, { proteinGrams: 0 })));
  await assertSucceeds(col.doc("d_1").delete());
});
