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
const ADMIN_UID = "admin_789";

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
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("enquiries").get());
  await assertFails(db.collection("catalog_projects").get());
  await assertFails(db.collection("catalog_courses").get());
  await assertFails(db.collection("app_settings").doc("global").get());
});

test("User profile: owner CRUD works, cross-user read denied, self role escalation blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Shadow update with injected role field fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partial profile update works preserving createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      phone: "+91 8848320160",
      city: "Khammam",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user PII read denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
});

test("Enquiries: owner create/query/edit/delete works, cross-user and spoofed admin blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_1", { email: "smaajid49@gmail.com", email_verified: false }).firestore();
  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, { email: "smaajid49@gmail.com", email_verified: true }).firestore();
  const ts = new Date(Date.now() - 2000);

  // Valid Kotlin create payload (no @DocumentId `id`, no `adminNote`)
  await assertSucceeds(
    aliceDb.collection("enquiries").doc("enq_1").set({
      userId: ALICE_UID,
      customerName: "Alice",
      customerEmail: "alice@example.com",
      contactPhone: "9999999999",
      enquiryType: "SERVICE",
      itemTitle: "Video Editing",
      preferredMode: "ONLINE",
      message: "Need short-form video edits for my YouTube channel.",
      status: "NEW",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Client cannot self-set status to QUOTED on create
  await assertFails(
    aliceDb.collection("enquiries").doc("enq_bad").set({
      userId: ALICE_UID,
      customerName: "Alice",
      customerEmail: "alice@example.com",
      enquiryType: "SERVICE",
      itemTitle: "Web Design",
      preferredMode: "ONLINE",
      message: "Trying to skip workflow status.",
      status: "QUOTED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Filtered owner query matches Kotlin repository
  await assertSucceeds(aliceDb.collection("enquiries").where("userId", "==", ALICE_UID).get());
  // Unfiltered list query denied for non-admin
  await assertFails(aliceDb.collection("enquiries").get());
  await assertFails(bobDb.collection("enquiries").doc("enq_1").get());

  // Customer cannot alter status directly
  await assertFails(
    aliceDb.collection("enquiries").doc("enq_1").update({
      status: "CLOSED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Unverified admin email spoof attack must FAIL
  await assertFails(
    spoofAdminDb.collection("enquiries").doc("enq_1").update({
      status: "QUOTED",
      adminNote: "Spoofed",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Verified admin can list all and update status + close enquiry
  await assertSucceeds(realAdminDb.collection("enquiries").get());
  await assertSucceeds(
    realAdminDb.collection("enquiries").doc("enq_1").update({
      status: "CLOSED",
      adminNote: "Quote sent via WhatsApp.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state locking: customer cannot edit CLOSED enquiry
  await assertFails(
    aliceDb.collection("enquiries").doc("enq_1").update({
      message: "Attempting post-close edit.",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Bookmarks & AI messages: isolated per-user subcollections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("saved_items").doc(ALICE_UID).collection("bookmarks").doc("service_video_editing").set({
      itemKey: "service_video_editing",
      category: "SERVICE",
      title: "Video Editing",
      subtitle: "POST-PRODUCTION",
      createdAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("saved_items").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("saved_items").doc(ALICE_UID).collection("bookmarks").get());

  await assertSucceeds(
    aliceDb.collection("ai_conversations").doc(ALICE_UID).collection("messages").doc("m1").set({
      role: "USER",
      text: "What services do you offer?",
      createdAt: ts,
    })
  );
  await assertFails(bobDb.collection("ai_conversations").doc(ALICE_UID).collection("messages").get());
});

test("Catalog & settings: readable by signed-in users, writable only by verified admin", async () => {
  const userDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: "smaajid49@gmail.com", email_verified: true }).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(
    userDb.collection("catalog_projects").doc("p1").set({
      title: "Unauthorized",
      category: "AI_ROBOTICS",
      description: "Should be blocked",
      difficulty: "BEGINNER",
      showcaseSection: "PORTFOLIO",
      demoFlag: true,
      featuredFlag: false,
      updatedBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    adminDb.collection("catalog_projects").doc("p1").set({
      title: "Student Bot",
      category: "AI_ROBOTICS",
      description: "Verified admin published robotics project.",
      difficulty: "INTERMEDIATE",
      showcaseSection: "STUDENT_PROJECT",
      demoFlag: false,
      featuredFlag: true,
      updatedBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(userDb.collection("catalog_projects").get());
  await assertFails(
    userDb.collection("app_settings").doc("global").set({
      announcement: "Hacked",
      businessHours: "24/7",
      whatsappNote: "Fake",
      updatedBy: ALICE_UID,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    adminDb.collection("app_settings").doc("global").set({
      announcement: "Welcome to AK Media Tech",
      businessHours: "Mon-Sat",
      whatsappNote: "Reply via +91 8848320160",
      updatedBy: ADMIN_UID,
      updatedAt: ts,
    })
  );
});
