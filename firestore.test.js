const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "nurse_alice_123";
const BOB_UID = "nurse_bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validAppointmentPayload(uid, createdAt) {
  return {
    userId: uid,
    accessCode: "PV-4821",
    patientName: "Ramesh Kulkarni",
    patientAge: 62,
    patientDob: "1964-08-19",
    patientPhone: "9845011223",
    language: "KANNADA",
    procedureId: "endoscopy",
    procedureName: "Upper GI Endoscopy",
    appointmentEpochMs: Date.now() + 86400000,
    department: "Gastroenterology",
    doctorName: "Dr. Meera Nair",
    medications: ["Insulin", "Metformin"],
    conditions: ["Diabetes"],
    allergies: "None",
    pregnantStatus: "NOT_APPLICABLE",
    mobilityNeeds: "None",
    portalOpened: false,
    completedItemIds: [],
    uploadedDocuments: [],
    rescheduleRequested: false,
    rescheduleReason: "",
    reschedulePreferredSlot: "",
    remindersSentCount: 0,
    lastReminderNote: "",
    createdAt,
    updatedAt: createdAt,
  };
}

function validRulePayload(uid, createdAt) {
  return {
    userId: uid,
    procedureCode: "endoscopy",
    procedureName: "Upper GI Endoscopy",
    department: "Gastroenterology",
    fastingNoFoodHours: 8,
    fastingWaterUntilHours: 2,
    fastingNote: "Stop solid food 8 hours prior.",
    requiredLabs: [
      { labName: "CBC", deadlineDaysBefore: 5, conditionFilter: "ALL", details: "Recent blood count" },
    ],
    medicationRules: [
      { triggerMedOrCondition: "Insulin", actionSummary: "Hold morning rapid-acting insulin", daysBefore: 0, highRisk: true },
    ],
    requiredDocuments: ["Government Photo ID", "Insurance Card"],
    logistics: ["Arrive 30 min early", "Bring an escort"],
    arriveEarlyMinutes: 30,
    escortRequired: true,
    createdAt,
    updatedAt: createdAt,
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

test("Unauthenticated users cannot read or write appointments, rules, or audit logs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("appointments").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("appointments").doc("appt_1").set(
      validAppointmentPayload(ALICE_UID, now)
    )
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("procedure_rules").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("audit_logs").get());
});

test("Owner can create, list, and partially update appointments, while invalid/ghost writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const apptRef = aliceDb.collection("users").doc(ALICE_UID).collection("appointments").doc("appt_1");

  await assertSucceeds(apptRef.set(validAppointmentPayload(ALICE_UID, created)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("appointments").get());

  // Patient progress partial update
  await assertSucceeds(
    apptRef.update({
      portalOpened: true,
      completedItemIds: ["fasting_food"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Staff reminder partial update
  await assertSucceeds(
    apptRef.update({
      remindersSentCount: 1,
      lastReminderNote: "Sent SMS reminder",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reschedule update
  await assertSucceeds(
    apptRef.update({
      rescheduleRequested: true,
      rescheduleReason: "Ate breakfast by mistake",
      reschedulePreferredSlot: "Next Tuesday morning",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject ghost field on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("appointments").doc("appt_ghost").set({
      ...validAppointmentPayload(ALICE_UID, created),
      id: "appt_ghost",
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("appointments").doc("appt_future").set(
      validAppointmentPayload(ALICE_UID, new Date(Date.now() + 60000))
    )
  );

  // Reject createdAt mutation on update
  await assertFails(
    apptRef.update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's clinic records", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).collection("appointments").doc("appt_1").set(
      validAppointmentPayload(ALICE_UID, created)
    );
    await ctx.firestore().collection("users").doc(ALICE_UID).collection("procedure_rules").doc("endoscopy").set(
      validRulePayload(ALICE_UID, created)
    );
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("appointments").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("appointments").doc("appt_1").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("appointments").doc("appt_1").update({
      portalOpened: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("procedure_rules").get());
});

test("Procedure rules support create/update and audit logs are strictly append-only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const ruleRef = aliceDb.collection("users").doc(ALICE_UID).collection("procedure_rules").doc("endoscopy");

  await assertSucceeds(ruleRef.set(validRulePayload(ALICE_UID, created)));
  await assertSucceeds(
    ruleRef.update({
      fastingNoFoodHours: 10,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  const logRef = aliceDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("log_1");
  await assertSucceeds(
    logRef.set({
      userId: ALICE_UID,
      actorName: "Dr. Admin",
      procedureCode: "endoscopy",
      procedureName: "Upper GI Endoscopy",
      changeSummary: "Updated fasting window from 8h to 10h.",
      createdAt: created,
    })
  );

  // Audit logs cannot be updated or deleted
  await assertFails(logRef.update({ changeSummary: "Tampered" }));
  await assertFails(logRef.delete());
});
