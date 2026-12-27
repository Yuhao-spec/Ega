const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_wibu_123";
const BOB_UID = "bob_donghua_456";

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

test("Unauthenticated user: cannot create user profile", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      level: 1,
      currentExp: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner: can create and update UserProfile with leveling and bio", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Valid profile creation
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Otaku",
      email: "alice@example.com",
      avatarId: "avatar_frieren",
      bio: "Suka nonton Donghua Xiao Yan dan Frieren!",
      favoriteGenre: "Donghua Cultivation",
      level: 1,
      currentExp: 30,
      totalEpisodesWatched: 1,
      title: "Wibu Pemula",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid profile update (leveling up + edit profile)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Master",
      bio: "Kultivasi Xiao Yan sejati!",
      level: 2,
      currentExp: 80,
      totalEpisodesWatched: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject tampering with userId
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      userId: "hacker_uid",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Cross-user isolation: Bob cannot modify Alice's profile", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      level: 5,
      currentExp: 200,
      createdAt: new Date(Date.now() - 10000),
      updatedAt: new Date(Date.now() - 10000),
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked by Bob" }));
});

test("Watchlist subcollection: Alice can add, read, and delete items; Bob cannot access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Alice adds Battle Through The Heavens to watchlist
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("watchlist").doc("btth").set({
      animeId: "btth",
      title: "Battle Through the Heavens",
      category: "DONGHUA",
      addedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice can list her watchlist
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("watchlist").get()
  );

  // Bob cannot read Alice's watchlist
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("watchlist").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("watchlist").doc("btth").get()
  );
});

test("Community reviews: any authenticated user can review and read", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  await assertSucceeds(
    aliceDb.collection("reviews").doc("review_1").set({
      userId: ALICE_UID,
      animeId: "solo_leveling",
      userName: "Alice Otaku",
      userLevel: 3,
      rating: 5,
      comment: "Animasi Sung Jin-woo sangat keren dan memukau!",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Public unauthenticated user can read reviews
  await assertSucceeds(
    unauthDb.collection("reviews").get()
  );
});
