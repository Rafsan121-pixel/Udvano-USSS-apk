const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const DIRECTOR_UID = "dir_uid_1";
const ASST_DIR_UID = "asst_uid_2";
const OFFICIAL_UID = "off_uid_3";
const STUDENT_SHISHU_UID = "stu_shishu_4";
const STUDENT_KISHOR_UID = "stu_kishor_5";
const PENDING_UID = "pend_uid_6";
const ADMIN_EMAIL = "dangerrk121@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function tsPast(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

function makeOrgSettingsPayload({
  hasDirector = true,
  directorUid = DIRECTOR_UID,
  initialSetupComplete = true,
  createdAt = tsPast(10000),
  updatedAt = tsPast(5000),
} = {}) {
  const payload = {
    orgNameBn: "উদ্ভাবন সাহিত্য সাংস্কৃতিক সংসদ (USSS)",
    orgNameEn: "Udvabon Sahitya Sangskritik Sangsad (USSS)",
    locationBn: "জয়পুরহাট, বাংলাদেশ",
    locationEn: "Joypurhat, Bangladesh",
    foundedYear: "২০১৭",
    logoUrl: "",
    coverPhotoUrl: "",
    aboutBannerImageUrl: "",
    youtubeTitleBn: "উদ্ভাবন টিভি (YouTube)",
    youtubeTitleEn: "Udvabon TV (YouTube)",
    youtubeChannelUrl: "https://www.youtube.com/@udvabonjoy",
    facebookTitleBn: "অফিসিয়াল ফেসবুক পেজ",
    facebookTitleEn: "Official Facebook Page",
    facebookPageUrl: "https://www.facebook.com/udvabonjoy",
    customOfficialPosts: [],
    customLinks: [],
    aboutContent: {
      foundedYear: "২০১৭",
      generalDescriptionBn: "উদ্ভাবন পরিচিতি",
      generalDescriptionEn: "About USSS",
    },
    initialSetupComplete,
    hasDirector,
    appsScriptWebAppUrl: "",
    createdAt,
    updatedAt,
  };
  if (directorUid) {
    payload.directorUid = directorUid;
  }
  return payload;
}

function makeUserPayload({
  uid,
  fullName = "Test Member",
  mobile = "01711000000",
  gmail = "member@gmail.com",
  wing = "KISHOR",
  role = "STUDENT",
  requestedRole = role,
  status = "ACTIVE",
  isSecretariat = false,
  createdAt = tsPast(10000),
  updatedAt = tsPast(5000),
} = {}) {
  return {
    uid,
    fullName,
    mobile,
    gmail,
    wing,
    role,
    requestedRole,
    additionalRoles: [],
    additionalCustomPosts: [],
    requestedAdditionalRoles: [],
    requestedAdditionalCustomPosts: [],
    status,
    isSecretariat,
    joinedAtMillis: Date.now() - 10000,
    createdAt,
    updatedAt,
  };
}

function makeRosterPayload({
  uid,
  fullName = "Test Member",
  wing = "KISHOR",
  role = "STUDENT",
  status = "ACTIVE",
  isSecretariat = false,
  createdAt = tsPast(10000),
  updatedAt = tsPast(5000),
} = {}) {
  return {
    uid,
    fullName,
    wing,
    role,
    additionalRoles: [],
    additionalCustomPosts: [],
    status,
    isSecretariat,
    joinedAtMillis: Date.now() - 10000,
    createdAt,
    updatedAt,
  };
}

async function seedStandardMembers({ initialSetupComplete = true } = {}) {
  const now = tsPast(20000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db
      .collection("org_settings")
      .doc("config")
      .set(
        makeOrgSettingsPayload({
          hasDirector: true,
          directorUid: DIRECTOR_UID,
          initialSetupComplete,
          createdAt: now,
          updatedAt: now,
        })
      );

    const members = [
      { uid: DIRECTOR_UID, fullName: "Director", wing: "KISHOR", role: "DIRECTOR", isSecretariat: true },
      { uid: ASST_DIR_UID, fullName: "Asst Director", wing: "KISHOR", role: "ASSISTANT_DIRECTOR", isSecretariat: true },
      { uid: OFFICIAL_UID, fullName: "Shishu Director", wing: "SHISHU", role: "SHISHU_DIRECTOR", isSecretariat: false },
      { uid: STUDENT_SHISHU_UID, fullName: "Shishu Student", wing: "SHISHU", role: "STUDENT", isSecretariat: false },
      { uid: STUDENT_KISHOR_UID, fullName: "Kishor Student", wing: "KISHOR", role: "STUDENT", isSecretariat: false },
    ];

    for (const m of members) {
      await db.collection("users").doc(m.uid).set(
        makeUserPayload({
          uid: m.uid,
          fullName: m.fullName,
          mobile: "01700000001",
          gmail: `${m.uid}@gmail.com`,
          wing: m.wing,
          role: m.role,
          requestedRole: m.role,
          status: "ACTIVE",
          isSecretariat: m.isSecretariat,
          createdAt: now,
          updatedAt: now,
        })
      );
      await db.collection("roster").doc(m.uid).set(
        makeRosterPayload({
          uid: m.uid,
          fullName: m.fullName,
          wing: m.wing,
          role: m.role,
          status: "ACTIVE",
          isSecretariat: m.isSecretariat,
          createdAt: now,
          updatedAt: now,
        })
      );
    }
  });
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
  await seedStandardMembers();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("org_settings").doc("config").get());
  await assertFails(unauthDb.collection("users").doc(DIRECTOR_UID).get());
  await assertFails(unauthDb.collection("roster").where("status", "==", "ACTIVE").get());
  await assertFails(unauthDb.collection("notices").where("audience", "==", "ALL").get());
  await assertFails(unauthDb.collection("chats").where("channel", "==", "KISHOR").get());
  await assertFails(
    unauthDb.collection("users").doc("unauth_1").set(makeUserPayload({ uid: "unauth_1" }))
  );
});

test("First Director atomic onboarding batch succeeds, second Director claim is rejected", async () => {
  const firstDirDb = testEnv.authenticatedContext(DIRECTOR_UID).firestore();
  const ts = tsPast(3000);
  const batch = firstDirDb.batch();
  batch.set(
    firstDirDb.collection("org_settings").doc("config"),
    makeOrgSettingsPayload({
      hasDirector: true,
      directorUid: DIRECTOR_UID,
      initialSetupComplete: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  batch.set(
    firstDirDb.collection("users").doc(DIRECTOR_UID),
    makeUserPayload({
      uid: DIRECTOR_UID,
      fullName: "First Director",
      role: "DIRECTOR",
      status: "ACTIVE",
      isSecretariat: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  batch.set(
    firstDirDb.collection("roster").doc(DIRECTOR_UID),
    makeRosterPayload({
      uid: DIRECTOR_UID,
      fullName: "First Director",
      role: "DIRECTOR",
      status: "ACTIVE",
      isSecretariat: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(batch.commit());

  // Second user trying to hijack DIRECTOR fails
  const secondDb = testEnv.authenticatedContext("attacker_uid").firestore();
  const badBatch = secondDb.batch();
  badBatch.set(
    secondDb.collection("users").doc("attacker_uid"),
    makeUserPayload({
      uid: "attacker_uid",
      role: "DIRECTOR",
      status: "ACTIVE",
      isSecretariat: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  badBatch.set(
    secondDb.collection("roster").doc("attacker_uid"),
    makeRosterPayload({
      uid: "attacker_uid",
      role: "DIRECTOR",
      status: "ACTIVE",
      isSecretariat: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(badBatch.commit());
});

test("Initial setup activates official directly; post-setup requires PENDING_APPROVAL and blocks self-elevation", async () => {
  await seedStandardMembers({ initialSetupComplete: false });
  const ts = tsPast(2000);

  // During initialSetupComplete = false, new official activates directly
  const initOffDb = testEnv.authenticatedContext("init_off_uid").firestore();
  const initBatch = initOffDb.batch();
  initBatch.set(
    initOffDb.collection("users").doc("init_off_uid"),
    makeUserPayload({
      uid: "init_off_uid",
      role: "BM_SECRETARY",
      requestedRole: "BM_SECRETARY",
      status: "ACTIVE",
      isSecretariat: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  initBatch.set(
    initOffDb.collection("roster").doc("init_off_uid"),
    makeRosterPayload({
      uid: "init_off_uid",
      role: "BM_SECRETARY",
      status: "ACTIVE",
      isSecretariat: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(initBatch.commit());

  // Director completes initial setup
  const dirDb = testEnv.authenticatedContext(DIRECTOR_UID).firestore();
  await assertSucceeds(
    dirDb.collection("org_settings").doc("config").update({
      initialSetupComplete: true,
      updatedAt: tsPast(1000),
    })
  );

  // Post-setup user attempting self-activated official role is DENIED
  const attDb = testEnv.authenticatedContext(PENDING_UID).firestore();
  const badOfficialBatch = attDb.batch();
  badOfficialBatch.set(
    attDb.collection("users").doc(PENDING_UID),
    makeUserPayload({
      uid: PENDING_UID,
      role: "ASSISTANT_DIRECTOR",
      requestedRole: "ASSISTANT_DIRECTOR",
      status: "ACTIVE",
      isSecretariat: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  badOfficialBatch.set(
    attDb.collection("roster").doc(PENDING_UID),
    makeRosterPayload({
      uid: PENDING_UID,
      role: "ASSISTANT_DIRECTOR",
      status: "ACTIVE",
      isSecretariat: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(badOfficialBatch.commit());

  // Post-setup user submitting STUDENT + PENDING_APPROVAL succeeds, and Director approves
  const validPendingBatch = attDb.batch();
  validPendingBatch.set(
    attDb.collection("users").doc(PENDING_UID),
    makeUserPayload({
      uid: PENDING_UID,
      role: "STUDENT",
      requestedRole: "KISHOR_DIRECTOR",
      status: "PENDING_APPROVAL",
      isSecretariat: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  validPendingBatch.set(
    attDb.collection("roster").doc(PENDING_UID),
    makeRosterPayload({
      uid: PENDING_UID,
      role: "STUDENT",
      status: "PENDING_APPROVAL",
      isSecretariat: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(validPendingBatch.commit());

  // Director approves official request
  const approveBatch = dirDb.batch();
  approveBatch.update(dirDb.collection("users").doc(PENDING_UID), {
    role: "KISHOR_DIRECTOR",
    status: "ACTIVE",
    updatedAt: tsPast(500),
  });
  approveBatch.update(dirDb.collection("roster").doc(PENDING_UID), {
    role: "KISHOR_DIRECTOR",
    status: "ACTIVE",
    updatedAt: tsPast(500),
  });
  await assertSucceeds(approveBatch.commit());
});

test("Strict PII isolation on /users and non-PII /roster query enforcement", async () => {
  await seedStandardMembers();
  const kishorStuDb = testEnv.authenticatedContext(STUDENT_KISHOR_UID).firestore();
  const officialDb = testEnv.authenticatedContext(OFFICIAL_UID).firestore();

  // Student CANNOT read Director's or another student's /users PII doc, nor list /users unfiltered
  await assertFails(kishorStuDb.collection("users").doc(DIRECTOR_UID).get());
  await assertFails(kishorStuDb.collection("users").doc(STUDENT_SHISHU_UID).get());
  await assertFails(kishorStuDb.collection("users").get());

  // Student CAN read own /users doc and filtered /roster
  await assertSucceeds(kishorStuDb.collection("users").doc(STUDENT_KISHOR_UID).get());
  await assertSucceeds(
    kishorStuDb.collection("roster").where("status", "==", "ACTIVE").get()
  );
  // Unfiltered /roster fails Query Trust Test
  await assertFails(kishorStuDb.collection("roster").get());

  // Official CAN read /users list & docs
  await assertSucceeds(officialDb.collection("users").get());
});

test("Shadow Update, ID Poisoning, Future Timestamp & Email Spoofing tests", async () => {
  await seedStandardMembers();
  const stuDb = testEnv.authenticatedContext(STUDENT_KISHOR_UID).firestore();

  // Valid owner self-update of personal fields succeeds cleanly
  await assertSucceeds(
    stuDb.collection("users").doc(STUDENT_KISHOR_UID).update({
      fullName: "Updated Student Name",
      mobile: "01799998888",
      updatedAt: tsPast(1000),
    })
  );

  // Shadow update on own profile (ghost field `isAdmin` or `role` escalation) fails
  await assertFails(
    stuDb.collection("users").doc(STUDENT_KISHOR_UID).update({
      role: "DIRECTOR",
      updatedAt: tsPast(1000),
    })
  );
  await assertFails(
    stuDb.collection("users").doc(STUDENT_KISHOR_UID).update({
      ghostField: true,
      updatedAt: tsPast(1000),
    })
  );

  // Future timestamp on application fails
  await assertFails(
    stuDb.collection("applications").doc("app_bad_ts").set({
      applicantId: STUDENT_KISHOR_UID,
      applicantName: "Kishor Student",
      applicantRole: "STUDENT",
      applicantWing: "KISHOR",
      subject: "Future",
      body: "Test",
      status: "PENDING",
      dateLabel: "08 Dec 2026",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Email spoofing test: matching admin email with email_verified = false MUST fail
  const spoofAdminDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  await assertFails(spoofAdminDb.collection("users").doc(DIRECTOR_UID).get());

  // Verified admin email with email_verified = true succeeds
  const realAdminDb = testEnv
    .authenticatedContext("real_admin_uid", { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  await assertSucceeds(realAdminDb.collection("users").doc(DIRECTOR_UID).get());
});

test("Notices: OFFICIALS_ONLY hidden from students and only Director can post OFFICIALS_ONLY", async () => {
  await seedStandardMembers();
  const dirDb = testEnv.authenticatedContext(DIRECTOR_UID).firestore();
  const offDb = testEnv.authenticatedContext(OFFICIAL_UID).firestore();
  const stuDb = testEnv.authenticatedContext(STUDENT_KISHOR_UID).firestore();
  const ts = tsPast(2000);

  // Director posts OFFICIALS_ONLY notice
  await assertSucceeds(
    dirDb.collection("notices").doc("not_off_1").set({
      titleBn: "দায়িত্বশীল নোটিশ",
      titleEn: "Officials Directive",
      bodyBn: "বিস্তারিত",
      bodyEn: "Details",
      authorId: DIRECTOR_UID,
      authorName: "Director",
      authorRole: "DIRECTOR",
      authorCustomTitle: "",
      audience: "OFFICIALS_ONLY",
      dateLabel: "08 Dec 2026",
      isAutoGenerated: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Non-director official cannot post OFFICIALS_ONLY notice
  await assertFails(
    offDb.collection("notices").doc("not_off_2").set({
      titleBn: "দায়িত্বশীল নোটিশ",
      titleEn: "Attempt",
      bodyBn: "বিস্তারিত",
      bodyEn: "Details",
      authorId: OFFICIAL_UID,
      authorName: "Shishu Director",
      authorRole: "SHISHU_DIRECTOR",
      audience: "OFFICIALS_ONLY",
      dateLabel: "08 Dec 2026",
      isAutoGenerated: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Official CAN read OFFICIALS_ONLY notice; Student CANNOT
  await assertSucceeds(offDb.collection("notices").doc("not_off_1").get());
  await assertFails(stuDb.collection("notices").doc("not_off_1").get());
  await assertFails(stuDb.collection("notices").where("audience", "==", "OFFICIALS_ONLY").get());
  await assertSucceeds(stuDb.collection("notices").where("audience", "==", "ALL").get());
});

test("ChatBox: wing & SECRETARIAT private chat access enforced at rules layer", async () => {
  await seedStandardMembers();
  const asstDb = testEnv.authenticatedContext(ASST_DIR_UID).firestore();
  const officialDb = testEnv.authenticatedContext(OFFICIAL_UID).firestore();
  const kishorStuDb = testEnv.authenticatedContext(STUDENT_KISHOR_UID).firestore();
  const shishuStuDb = testEnv.authenticatedContext(STUDENT_SHISHU_UID).firestore();
  const ts = tsPast(2000);

  // Asst Director sends SECRETARIAT message (allowed because isSecretariat = true)
  await assertSucceeds(
    asstDb.collection("chats").doc("msg_sec_1").set({
      wing: "KISHOR",
      channel: "SECRETARIAT",
      senderId: ASST_DIR_UID,
      senderName: "Asst Director",
      senderRole: "ASSISTANT_DIRECTOR",
      text: "Secretariat meeting at 7 PM",
      reactionUsers: {},
      timeLabel: "10:00 AM",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Non-secretariat Official & Kishor Student CANNOT read or write SECRETARIAT chat
  await assertFails(officialDb.collection("chats").where("channel", "==", "SECRETARIAT").get());
  await assertFails(kishorStuDb.collection("chats").doc("msg_sec_1").get());
  await assertFails(
    officialDb.collection("chats").doc("msg_sec_bad").set({
      wing: "SHISHU",
      channel: "SECRETARIAT",
      senderId: OFFICIAL_UID,
      senderName: "Shishu Director",
      senderRole: "SHISHU_DIRECTOR",
      text: "Blocked",
      reactionUsers: {},
      timeLabel: "10:01 AM",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Asst Director promotes OFFICIAL_UID to Secretariat in batch (/users + /roster)
  const promoteBatch = asstDb.batch();
  promoteBatch.update(asstDb.collection("users").doc(OFFICIAL_UID), {
    isSecretariat: true,
    updatedAt: tsPast(1000),
  });
  promoteBatch.update(asstDb.collection("roster").doc(OFFICIAL_UID), {
    isSecretariat: true,
    updatedAt: tsPast(1000),
  });
  await assertSucceeds(promoteBatch.commit());

  // Now OFFICIAL_UID CAN read SECRETARIAT channel
  await assertSucceeds(officialDb.collection("chats").where("channel", "==", "SECRETARIAT").get());

  // Wing isolation: Shishu student cannot query KISHOR chat, Kishor student can query KISHOR chat
  await assertFails(shishuStuDb.collection("chats").where("channel", "==", "KISHOR").get());
  await assertSucceeds(kishorStuDb.collection("chats").where("channel", "==", "KISHOR").get());
});

test("Applications & Complaints scoped to owner or officials", async () => {
  await seedStandardMembers();
  const stuKishorDb = testEnv.authenticatedContext(STUDENT_KISHOR_UID).firestore();
  const stuShishuDb = testEnv.authenticatedContext(STUDENT_SHISHU_UID).firestore();
  const officialDb = testEnv.authenticatedContext(OFFICIAL_UID).firestore();
  const ts = tsPast(2000);

  await assertSucceeds(
    stuKishorDb.collection("applications").doc("app_1").set({
      applicantId: STUDENT_KISHOR_UID,
      applicantName: "Kishor Student",
      applicantRole: "STUDENT",
      applicantWing: "KISHOR",
      subject: "Drama request",
      body: "Requesting permission to join.",
      status: "PENDING",
      dateLabel: "08 Dec 2026",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Other student cannot read or list Kishor Student's application
  await assertFails(stuShishuDb.collection("applications").doc("app_1").get());
  await assertFails(stuShishuDb.collection("applications").get());
  await assertSucceeds(
    stuKishorDb.collection("applications").where("applicantId", "==", STUDENT_KISHOR_UID).get()
  );

  // Official can approve
  await assertSucceeds(
    officialDb.collection("applications").doc("app_1").update({
      status: "APPROVED",
      updatedAt: tsPast(1000),
    })
  );

  // Once APPROVED (terminal), cannot revert status back to PENDING
  await assertFails(
    officialDb.collection("applications").doc("app_1").update({
      status: "PENDING",
      updatedAt: tsPast(500),
    })
  );
});

test("Media and Lyrics list/create rules allow active members to read and Director/Asst Director to publish", async () => {
  await seedStandardMembers();
  const asstDb = testEnv.authenticatedContext(ASST_DIR_UID).firestore();
  const stuDb = testEnv.authenticatedContext(STUDENT_KISHOR_UID).firestore();
  const offDb = testEnv.authenticatedContext(OFFICIAL_UID).firestore();
  const ts = tsPast(2000);

  await assertSucceeds(
    asstDb.collection("lyrics").doc("lyr_live_1").set({
      titleBn: "হামদ",
      titleEn: "Hamd",
      subCategory: "HAMD",
      lyricist: "Asst Director",
      singer: "USSS",
      lyricsText: "Full lyric body",
      youtubeUrl: "https://www.youtube.com/@udvabonjoy",
      addedById: ASST_DIR_UID,
      addedByName: "Asst Director",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    asstDb.collection("media").doc("med_live_1").set({
      titleBn: "নাত",
      titleEn: "Naat",
      category: "SONG",
      subCategory: "NAAT",
      youtubeUrl: "https://www.youtube.com/@udvabonjoy",
      lyricId: "lyr_live_1",
      artistName: "USSS",
      addedById: ASST_DIR_UID,
      addedByName: "Asst Director",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Shishu Director (not Director/AsstDirector) cannot add media
  await assertFails(
    offDb.collection("media").doc("med_bad_1").set({
      titleBn: "অবৈধ",
      titleEn: "Blocked",
      category: "SONG",
      subCategory: "NAAT",
      youtubeUrl: "https://www.youtube.com/@udvabonjoy",
      artistName: "Other",
      addedById: OFFICIAL_UID,
      addedByName: "Shishu Director",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student CAN query media and lyrics collections cleanly
  await assertSucceeds(stuDb.collection("media").orderBy("createdAt", "desc").get());
  await assertSucceeds(stuDb.collection("lyrics").orderBy("createdAt", "desc").get());
});

