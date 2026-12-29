const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_001";
const ADMIN_EMAIL = "devramlimited@gmail.com";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function sampleConfig(updatedBy = ADMIN_UID) {
  return {
    appName: "Shohoj Loan",
    tagline: "দ্রুত ও নিরাপদ ডিজিটাল লোন",
    noticeBanner: "24/7 bKash & Nagad supported",
    maintenanceEnabled: false,
    supportPhone: "+8801700000000",
    supportEmail: "devramlimited@gmail.com",
    minCreditScore: 600,
    processingFeePercent: 1.5,
    lateFeePercent: 2.0,
    bkashEnabled: true,
    bkashMerchantNumber: "01711000000",
    bkashMode: "sandbox",
    bkashCallbackBaseUrl: "",
    nagadEnabled: true,
    nagadMerchantNumber: "01811000000",
    nagadMode: "sandbox",
    nagadCallbackBaseUrl: "",
    updatedBy,
    updatedAt: pastDate(),
  };
}

function sampleProduct() {
  return {
    title: "Instant Personal Loan",
    description: "Quick personal loan via bKash or Nagad",
    minAmount: 5000,
    maxAmount: 50000,
    interestRateAnnual: 12.0,
    minTenureMonths: 3,
    maxTenureMonths: 12,
    processingFeePercent: 1.5,
    category: "personal",
    active: true,
    sortOrder: 1,
    createdAt: pastDate(10000),
    updatedAt: pastDate(),
  };
}

function sampleProfile(uid = ALICE_UID) {
  return {
    userId: uid,
    fullName: "Alice Rahman",
    email: "alice@example.com",
    phone: "01712345678",
    nidNumber: "1995123456789",
    occupation: "Software Engineer",
    monthlyIncome: 50000,
    address: "Dhaka, Bangladesh",
    preferredWallet: "bkash",
    walletNumber: "01712345678",
    kycStatus: "pending",
    creditLimit: 0,
    totalBorrowed: 0,
    totalRepaid: 0,
    createdAt: pastDate(10000),
    updatedAt: pastDate(),
  };
}

function sampleLoan(uid = ALICE_UID, productId = "prod_personal") {
  return {
    userId: uid,
    applicantName: "Alice Rahman",
    applicantPhone: "01712345678",
    productId,
    productTitle: "Instant Personal Loan",
    principalAmount: 10000,
    interestRateAnnual: 12.0,
    tenureMonths: 6,
    processingFee: 150,
    monthlyEmi: 1725,
    totalPayable: 10350,
    paidAmount: 0,
    remainingAmount: 10350,
    purpose: "Home renovation expenses",
    disbursementMethod: "bkash",
    disbursementNumber: "01712345678",
    status: "pending",
    createdAt: pastDate(10000),
    updatedAt: pastDate(),
  };
}

function samplePayment(uid = ALICE_UID, loanId = "loan_1") {
  return {
    userId: uid,
    userName: "Alice Rahman",
    loanId,
    gateway: "bkash",
    paymentType: "repayment",
    amount: 1725,
    senderNumber: "01712345678",
    gatewayPaymentId: "",
    trxId: "BL8A92KLPQ",
    gatewayMode: "manual_trx",
    status: "submitted",
    createdAt: pastDate(10000),
    updatedAt: pastDate(),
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("app_config").doc("global").get());
  await assertFails(unauth.collection("loan_products").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("loans").get());
  await assertFails(unauth.collection("payments").get());
});

test("Admin can write app_config and loan_products; spoofed unverified admin is denied", async () => {
  const adminDb = adminContext().firestore();
  const spoofDb = testEnv.authenticatedContext("spoof_1", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(adminDb.collection("app_config").doc("global").set(sampleConfig()));
  await assertFails(spoofDb.collection("app_config").doc("global").set(sampleConfig("spoof_1")));
  await assertFails(aliceDb.collection("app_config").doc("global").set(sampleConfig(ALICE_UID)));

  await assertSucceeds(aliceDb.collection("app_config").doc("global").get());
  await assertSucceeds(adminDb.collection("loan_products").doc("prod_1").set(sampleProduct()));
  await assertFails(aliceDb.collection("loan_products").doc("prod_2").set(sampleProduct()));
  await assertSucceeds(aliceDb.collection("loan_products").get());
});

test("User profile isolation and RBAC protection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminContext().firestore();

  // Owner creates valid profile
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(sampleProfile()));

  // Owner cannot self-set creditLimit or verified status
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({ ...sampleProfile(BOB_UID), creditLimit: 99999 })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      kycStatus: "verified",
      updatedAt: pastDate(),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      creditLimit: 50000,
      updatedAt: pastDate(),
    })
  );

  // Bob cannot read Alice's PII or list all users
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // Admin can verify KYC and raise credit limit
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      kycStatus: "verified",
      creditLimit: 50000,
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(adminDb.collection("users").get());

  // Extra @DocumentId `id` field rejected
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({ ...sampleProfile(BOB_UID), id: BOB_UID })
  );
});

test("Loan application lifecycle, query alignment, and cross-user isolation", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await adminDb.collection("loan_products").doc("prod_personal").set(sampleProduct());

  // Alice creates valid pending loan
  await assertSucceeds(aliceDb.collection("loans").doc("loan_1").set(sampleLoan()));

  // Reject pre-approved or tampered loan creation
  await assertFails(
    aliceDb.collection("loans").doc("loan_bad").set({ ...sampleLoan(), status: "approved" })
  );
  // Reject future timestamp
  await assertFails(
    aliceDb.collection("loans").doc("loan_future").set({
      ...sampleLoan(),
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Aligned filtered query succeeds; unfiltered query fails for borrower
  await assertSucceeds(aliceDb.collection("loans").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("loans").get());

  // Bob cannot read or mutate Alice's loan
  await assertFails(bobDb.collection("loans").doc("loan_1").get());
  await assertFails(bobDb.collection("loans").doc("loan_1").update({ status: "cancelled", updatedAt: pastDate() }));

  // Owner cannot self-approve
  await assertFails(
    aliceDb.collection("loans").doc("loan_1").update({ status: "approved", updatedAt: pastDate() })
  );

  // Admin approves & disburses
  await assertSucceeds(
    adminDb.collection("loans").doc("loan_1").update({
      status: "disbursed",
      trxRef: "BKASH_OUT_9988",
      adminNote: "Disbursed via bKash",
      updatedAt: pastDate(),
    })
  );

  // Owner cannot cancel a disbursed loan
  await assertFails(
    aliceDb.collection("loans").doc("loan_1").update({ status: "cancelled", updatedAt: pastDate() })
  );
  await assertSucceeds(adminDb.collection("loans").get());
});

test("bKash and Nagad payment security and admin verification", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await adminDb.collection("loan_products").doc("prod_personal").set(sampleProduct());
  await aliceDb.collection("loans").doc("loan_1").set(sampleLoan());

  // Alice submits real payment request
  await assertSucceeds(aliceDb.collection("payments").doc("pay_1").set(samplePayment()));

  // User cannot self-verify payment
  await assertFails(
    aliceDb.collection("payments").doc("pay_bad").set({ ...samplePayment(), status: "verified" })
  );
  await assertFails(
    aliceDb.collection("payments").doc("pay_1").update({ status: "verified", updatedAt: pastDate() })
  );

  // Bob cannot pay against Alice's loan
  await assertFails(
    bobDb.collection("payments").doc("pay_bob").set(samplePayment(BOB_UID, "loan_1"))
  );

  // Query alignment
  await assertSucceeds(aliceDb.collection("payments").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("payments").get());

  // Admin verifies payment
  await assertSucceeds(
    adminDb.collection("payments").doc("pay_1").update({
      status: "verified",
      adminNote: "Confirmed on bKash statement",
      updatedAt: pastDate(),
    })
  );
});
