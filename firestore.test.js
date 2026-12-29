const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";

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

// 1. Unauthenticated denial across all collections
test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("tournaments").where("visibility", "==", "PUBLIC").get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Intruder",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("topupOrders").doc("ord1").set({
      userId: ALICE_UID,
      packageId: "pack_115",
      packageName: "115 Diamond",
      diamonds: 115,
      priceBdt: 85,
      playerUid: "123456789",
      paymentMethod: "BKASH",
      senderPhone: "01711111111",
      transactionId: "ABC12345",
      status: "PENDING",
      createdAt: past,
      updatedAt: past,
    })
  );
});

// 2. User profile CRUD & cross-user isolation
test("User profile allows owner create/update and denies cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice FF",
      inGameName: "ALICE_OP",
      playerUid: "1987654321",
      phone: "01700000000",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update preserves createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Pro",
      inGameName: "ALICE_KING",
      playerUid: "1987654321",
      phone: "01700000001",
      updatedAt: updated,
    })
  );

  // Cross-user read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: updated,
    })
  );

  // Ghost field & future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: updated,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Time Traveler",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

// 3. Tournament registrations (FREE & ৳20 PAID_20)
test("Registrations validate FREE vs PAID_20 fees, payment methods, and cancellation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 3000);

  // Valid FREE registration
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("registrations").doc("ff_free_01").set({
      userId: ALICE_UID,
      tournamentId: "ff_free_01",
      tournamentTitle: "Bermuda Free",
      matchType: "FREE",
      entryFee: 0,
      gameMode: "SOLO",
      mapName: "Bermuda",
      scheduleText: "Today 8:30 PM",
      playerUid: "1234567890",
      inGameName: "ALICE_OP",
      paymentMethod: "FREE",
      transactionId: "",
      status: "CONFIRMED",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Valid PAID_20 registration
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("registrations").doc("ff_paid20_01").set({
      userId: ALICE_UID,
      tournamentId: "ff_paid20_01",
      tournamentTitle: "20 BDT Squad",
      matchType: "PAID_20",
      entryFee: 20,
      gameMode: "SQUAD",
      mapName: "Bermuda",
      scheduleText: "Today 9:15 PM",
      playerUid: "1234567890",
      inGameName: "ALICE_OP",
      paymentMethod: "BKASH",
      transactionId: "TRX987654",
      status: "PENDING_PAYMENT",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Spoofed PAID_20 with entryFee 0 fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("registrations").doc("ff_paid20_bad").set({
      userId: ALICE_UID,
      tournamentId: "ff_paid20_bad",
      tournamentTitle: "Fake Paid",
      matchType: "PAID_20",
      entryFee: 0,
      gameMode: "SQUAD",
      mapName: "Bermuda",
      scheduleText: "Today 9:15 PM",
      playerUid: "1234567890",
      inGameName: "ALICE_OP",
      paymentMethod: "FREE",
      transactionId: "",
      status: "CONFIRMED",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Owner list succeeds; cross-user read denied
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("registrations").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("registrations").get()
  );

  // Cancel registration allowed once; cannot revert from CANCELLED
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("registrations").doc("ff_free_01").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("registrations").doc("ff_free_01").update({
      status: "CONFIRMED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

// 4. Diamond top-up orders (no self-approval)
test("Top-up orders enforce PENDING status and block client updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("topupOrders").doc("ord_001").set({
      userId: ALICE_UID,
      packageId: "pack_115",
      packageName: "115 Diamond",
      diamonds: 115,
      priceBdt: 85,
      playerUid: "1234567890",
      playerName: "ALICE_OP",
      paymentMethod: "NAGAD",
      senderPhone: "01812345678",
      transactionId: "NGD554433",
      status: "PENDING",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Self-approved COMPLETED order rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("topupOrders").doc("ord_002").set({
      userId: ALICE_UID,
      packageId: "pack_115",
      packageName: "115 Diamond",
      diamonds: 115,
      priceBdt: 85,
      playerUid: "1234567890",
      playerName: "ALICE_OP",
      paymentMethod: "NAGAD",
      senderPhone: "01812345678",
      transactionId: "NGD554433",
      status: "COMPLETED",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Updating order status blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("topupOrders").doc("ord_001").update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Deleting own PENDING order allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("topupOrders").doc("ord_001").delete()
  );
});

// 5. Weekly giveaway entries
test("Giveaway entry allows owner create and blocks update or cross-user read", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("giveawayEntries").doc("giveaway_weekly_current").set({
      userId: ALICE_UID,
      giveawayId: "giveaway_weekly_current",
      giveawayTitle: "Weekly Mega Giveaway",
      prizeLabel: "1150 Diamonds",
      playerUid: "1234567890",
      inGameName: "ALICE_OP",
      drawDateText: "Friday 9 PM",
      ticketCode: "FA-ABC123",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Cross-user read denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("giveawayEntries").doc("giveaway_weekly_current").get()
  );

  // Tampering ticket code blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("giveawayEntries").doc("giveaway_weekly_current").update({
      ticketCode: "FA-999999",
    })
  );
});

// 6. Community tournament rooms (query alignment + host ownership)
test("Community tournaments enforce visibility query filter and host ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("tournaments").doc("room_01").set({
      hostUserId: ALICE_UID,
      hostName: "Alice",
      title: "Custom Squad Room",
      matchType: "PAID_20",
      entryFee: 20,
      prizePool: 800,
      perKill: 15,
      gameMode: "SQUAD",
      mapName: "Bermuda",
      scheduleText: "Tonight 10 PM",
      maxSlots: 48,
      visibility: "PUBLIC",
      status: "OPEN",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Filtered query matching Kotlin repository succeeds
  await assertSucceeds(
    bobDb.collection("tournaments").where("visibility", "==", "PUBLIC").get()
  );

  // Unfiltered list query denied
  await assertFails(bobDb.collection("tournaments").get());

  // Non-host cannot delete or update
  await assertFails(bobDb.collection("tournaments").doc("room_01").delete());
  await assertFails(
    bobDb.collection("tournaments").doc("room_01").update({
      status: "CLOSED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Host can close and delete
  await assertSucceeds(
    aliceDb.collection("tournaments").doc("room_01").update({
      status: "CLOSED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(aliceDb.collection("tournaments").doc("room_01").delete());
});
