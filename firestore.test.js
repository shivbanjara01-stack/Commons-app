const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_shiv_01";
const ADMIN_EMAIL = "shivbanjara01@gmail.com";
const BOB_UID = "member_bob_02";
const ALICE_UID = "member_alice_03";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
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

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("broadcasts").where("audience", "==", "everyone").get());
  await assertFails(unauthDb.collection("members").where("visibility", "==", "community").get());
  await assertFails(unauthDb.collection("statuses").where("audience", "==", "everyone").get());
  await assertFails(unauthDb.collection("songs").where("audience", "==", "everyone").get());
  await assertFails(unauthDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    unauthDb.collection("broadcasts").doc("msg_1").set({
      authorId: ADMIN_UID,
      authorDisplayName: "Shiv",
      authorUsername: "shiv",
      authorAvatarPresetIndex: 0,
      authorAvatarAccentIndex: 0,
      content: "Unauthorized",
      topic: "General",
      audience: "everyone",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("PII Isolation: users/{uid} readable and writable only by owner", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();

  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      email: "bob@example.com",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").where("userId", "==", BOB_UID).get());
});

test("Member profile: blocks self-assigned admin role & ghost fields", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();

  await assertFails(
    bobDb.collection("members").doc(BOB_UID).set({
      userId: BOB_UID,
      username: "bob_user",
      displayName: "Bob",
      role: "admin",
      visibility: "community",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertFails(
    bobDb.collection("members").doc(BOB_UID).set({
      userId: BOB_UID,
      username: "bob_user",
      displayName: "Bob",
      role: "member",
      visibility: "community",
      isVerified: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    bobDb.collection("members").doc(BOB_UID).set({
      userId: BOB_UID,
      username: "bob_user",
      displayName: "Bob",
      bio: "Hello Royal",
      tagline: "Jaipur",
      interests: ["Music"],
      avatarPresetIndex: 2,
      avatarAccentIndex: 1,
      role: "member",
      visibility: "community",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertFails(
    bobDb.collection("members").doc(BOB_UID).update({
      role: "admin",
      updatedAt: pastDate(1000),
    })
  );
});

test("Email spoofing test: unverified admin email cannot post broadcasts or songs", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(
    spoofDb.collection("broadcasts").doc("msg_spoof").set({
      authorId: "spoof_uid",
      authorDisplayName: "Fake Admin",
      authorUsername: "fake_admin",
      authorAvatarPresetIndex: 0,
      authorAvatarAccentIndex: 0,
      content: "Spoofed broadcast",
      topic: "General",
      audience: "everyone",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertFails(
    spoofDb.collection("songs").doc("song_spoof").set({
      addedByUid: "spoof_uid",
      addedByName: "Fake Admin",
      title: "Fake Track",
      artist: "Spoof",
      category: "Royal Mix",
      audioUrl: "https://example.com/song.mp3",
      durationSec: 180,
      coverGradientIndex: 0,
      audience: "everyone",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Admin-only broadcasts: only verified admin can publish/edit/delete; all users read without friend requests", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  await assertFails(
    bobDb.collection("broadcasts").doc("bob_msg").set({
      authorId: BOB_UID,
      authorDisplayName: "Bob",
      authorUsername: "bob_user",
      authorAvatarPresetIndex: 0,
      authorAvatarAccentIndex: 0,
      content: "Trying to post as non-admin",
      topic: "General",
      audience: "everyone",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    adminDb.collection("broadcasts").doc("msg_1").set({
      authorId: ADMIN_UID,
      authorDisplayName: "Shiv Royal",
      authorUsername: "shivbanjara01",
      authorAvatarPresetIndex: 0,
      authorAvatarAccentIndex: 1,
      content: "Welcome everyone to Royal!",
      topic: "General",
      audience: "everyone",
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    })
  );

  await assertFails(
    adminDb.collection("broadcasts").doc("msg_future").set({
      authorId: ADMIN_UID,
      authorDisplayName: "Shiv Royal",
      authorUsername: "shivbanjara01",
      authorAvatarPresetIndex: 0,
      authorAvatarAccentIndex: 1,
      content: "Future post",
      topic: "General",
      audience: "everyone",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(
    bobDb.collection("broadcasts").where("audience", "==", "everyone").get()
  );

  await assertFails(bobDb.collection("broadcasts").get());

  await assertFails(
    bobDb.collection("broadcasts").doc("msg_1").update({
      content: "Tampered",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(bobDb.collection("broadcasts").doc("msg_1").delete());
  await assertSucceeds(adminDb.collection("broadcasts").doc("msg_1").delete());
});

test("Broadcast likes: users can like/unlike existing broadcasts with strict ID parity", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    adminDb.collection("broadcasts").doc("msg_1").set({
      authorId: ADMIN_UID,
      authorDisplayName: "Shiv Royal",
      authorUsername: "shivbanjara01",
      authorAvatarPresetIndex: 0,
      authorAvatarAccentIndex: 1,
      content: "Broadcast 1",
      topic: "Ideas",
      audience: "everyone",
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    })
  );

  await assertFails(
    bobDb.collection("broadcast_likes").doc(`missing_${BOB_UID}`).set({
      broadcastId: "missing",
      userId: BOB_UID,
      audience: "everyone",
      createdAt: pastDate(),
    })
  );

  await assertSucceeds(
    bobDb.collection("broadcast_likes").doc(`msg_1_${BOB_UID}`).set({
      broadcastId: "msg_1",
      userId: BOB_UID,
      audience: "everyone",
      createdAt: pastDate(),
    })
  );

  await assertFails(aliceDb.collection("broadcast_likes").doc(`msg_1_${BOB_UID}`).delete());
  await assertSucceeds(bobDb.collection("broadcast_likes").where("audience", "==", "everyone").get());
  await assertSucceeds(bobDb.collection("broadcast_likes").doc(`msg_1_${BOB_UID}`).delete());
});

test("Statuses & status likes: members post/view/like statuses, cannot spoof admin role, only owner/admin can delete", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  // Bob cannot spoof admin role on status
  await assertFails(
    bobDb.collection("statuses").doc("st_spoof").set({
      authorId: BOB_UID,
      authorDisplayName: "Bob",
      authorUsername: "bob_user",
      authorAvatarPresetIndex: 1,
      authorAvatarAccentIndex: 1,
      authorRole: "admin",
      caption: "Spoofing admin status",
      mediaType: "text",
      bgStyleIndex: 0,
      audience: "everyone",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Bob posts valid text status with moodEmoji & songTitle
  await assertSucceeds(
    bobDb.collection("statuses").doc("st_bob_1").set({
      authorId: BOB_UID,
      authorDisplayName: "Bob",
      authorUsername: "bob_user",
      authorAvatarPresetIndex: 1,
      authorAvatarAccentIndex: 1,
      authorRole: "member",
      caption: "Listening to Royal Mix tonight!",
      mediaType: "text",
      bgStyleIndex: 2,
      moodEmoji: "🎵",
      songTitle: "Royal Sunrise",
      audience: "everyone",
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    })
  );

  // Alice reads all statuses with aligned query & likes Bob's status
  await assertSucceeds(aliceDb.collection("statuses").where("audience", "==", "everyone").get());
  await assertFails(aliceDb.collection("statuses").get());
  await assertSucceeds(
    aliceDb.collection("status_likes").doc(`st_bob_1_${ALICE_UID}`).set({
      statusId: "st_bob_1",
      userId: ALICE_UID,
      audience: "everyone",
      createdAt: pastDate(),
    })
  );

  // Alice cannot delete Bob's status
  await assertFails(aliceDb.collection("statuses").doc("st_bob_1").delete());

  // Admin can post admin status and delete Bob's status if needed
  await assertSucceeds(
    adminDb.collection("statuses").doc("st_admin_1").set({
      authorId: ADMIN_UID,
      authorDisplayName: "Shiv Royal",
      authorUsername: "shivbanjara01",
      authorAvatarPresetIndex: 0,
      authorAvatarAccentIndex: 0,
      authorRole: "admin",
      caption: "New songs added in Royal!",
      mediaType: "text",
      bgStyleIndex: 0,
      audience: "everyone",
      createdAt: pastDate(3000),
      updatedAt: pastDate(3000),
    })
  );
  await assertSucceeds(adminDb.collection("statuses").doc("st_bob_1").delete());
});

test("Shared songs: only verified admin can add/delete songs; all members can read aligned query", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  // Regular member cannot publish shared song
  await assertFails(
    bobDb.collection("songs").doc("song_bob").set({
      addedByUid: BOB_UID,
      addedByName: "Bob",
      title: "My Track",
      artist: "Bob",
      category: "Lo-Fi",
      audioUrl: "https://example.com/track.mp3",
      durationSec: 120,
      coverGradientIndex: 1,
      audience: "everyone",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Admin rejects non-http URL
  await assertFails(
    adminDb.collection("songs").doc("song_bad_url").set({
      addedByUid: ADMIN_UID,
      addedByName: "Shiv Royal",
      title: "Bad URL",
      artist: "Shiv",
      category: "Royal Mix",
      audioUrl: "javascript:alert(1)",
      durationSec: 60,
      coverGradientIndex: 0,
      audience: "everyone",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Admin publishes valid shared song
  await assertSucceeds(
    adminDb.collection("songs").doc("song_1").set({
      addedByUid: ADMIN_UID,
      addedByName: "Shiv Royal",
      title: "Royal Anthem",
      artist: "Shiv Royal",
      category: "Royal Mix",
      audioUrl: "https://example.com/royal_anthem.mp3",
      durationSec: 185,
      coverGradientIndex: 2,
      audience: "everyone",
      createdAt: pastDate(4000),
      updatedAt: pastDate(4000),
    })
  );

  await assertSucceeds(bobDb.collection("songs").where("audience", "==", "everyone").get());
  await assertFails(bobDb.collection("songs").get());
  await assertFails(bobDb.collection("songs").doc("song_1").delete());
  await assertSucceeds(adminDb.collection("songs").doc("song_1").delete());
});

test("App update config: only verified admin can publish latest update link; all members can read", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  await assertFails(
    bobDb.collection("app_config").doc("latest").set({
      versionCode: 2,
      versionName: "2.0",
      releaseNotes: "Fake update",
      downloadUrl: "https://example.com/fake.apk",
      updatedByUid: BOB_UID,
      audience: "everyone",
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    adminDb.collection("app_config").doc("latest").set({
      versionCode: 2,
      versionName: "2.0",
      releaseNotes: "Telegram UI, Status & All Songs",
      downloadUrl: "https://github.com/example/royal/releases/latest",
      updatedByUid: ADMIN_UID,
      audience: "everyone",
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(bobDb.collection("app_config").where("audience", "==", "everyone").get());
  await assertFails(bobDb.collection("app_config").doc("latest").delete());
  await assertSucceeds(adminDb.collection("app_config").doc("latest").delete());
});
