# Shohoj Loan — Complete Source Code

Copy any file below directly into your Android Studio project.


## .env.example

```properties
# bKash Tokenized Checkout API Credentials (Optional - leave placeholder to use Direct Merchant TrxID mode)
# Configure real values securely in the AI Studio Secrets panel (for production, prefer a backend proxy URL below).
BKASH_APP_KEY=YOUR_BKASH_APP_KEY
BKASH_APP_SECRET=YOUR_BKASH_APP_SECRET
BKASH_USERNAME=YOUR_BKASH_USERNAME
BKASH_PASSWORD=YOUR_BKASH_PASSWORD
BKASH_BASE_URL=https://tokenized.sandbox.bka.sh/v1.2.0-beta/

# Nagad Payment Gateway Configuration
NAGAD_MERCHANT_ID=YOUR_NAGAD_MERCHANT_ID
NAGAD_MERCHANT_NUMBER=YOUR_NAGAD_MERCHANT_NUMBER
NAGAD_BASE_URL=https://sandbox.mynagad.com:10080/remote-payment-gateway-1.0/api/dfs/

# Recommended for production: HTTPS backend proxy URL so merchant secrets never reside in the APK
PAYMENT_BACKEND_PROXY_URL=YOUR_BACKEND_PROXY_URL

```

## firebase.json

```json
{
  "firestore": [
    {
      "database": "ai-studio-android-shohojlo-aa985923-4d04-4075-8e82-4f0b14d37721",
      "rules": "firestore.rules"
    }
  ],
  "emulators": {
    "firestore": {
      "host": "127.0.0.1",
      "port": 8085
    },
    "ui": {
      "enabled": false
    }
  }
}

```

## firebase-blueprint.json

```json
{
  "entities": {
    "AppConfig": {
      "title": "AppConfig",
      "description": "Global application, fee, and payment gateway configuration managed exclusively by admins.",
      "type": "object",
      "properties": {
        "appName": { "type": "string", "description": "Displayed brand title" },
        "tagline": { "type": "string", "description": "Hero subtitle" },
        "noticeBanner": { "type": "string", "description": "Live announcement banner on Home screen" },
        "maintenanceEnabled": { "type": "boolean", "description": "When true, pauses new loan applications" },
        "supportPhone": { "type": "string", "description": "Support hotline number" },
        "supportEmail": { "type": "string", "description": "Support email address" },
        "minCreditScore": { "type": "integer", "description": "Minimum recommended score" },
        "processingFeePercent": { "type": "number", "description": "Default processing fee percentage" },
        "lateFeePercent": { "type": "number", "description": "Late repayment penalty percentage" },
        "bkashEnabled": { "type": "boolean", "description": "Toggle bKash payment gateway" },
        "bkashMerchantNumber": { "type": "string", "description": "Public bKash merchant number" },
        "bkashMode": { "type": "string", "enum": ["sandbox", "live"], "description": "bKash gateway environment" },
        "bkashCallbackBaseUrl": { "type": "string", "description": "Optional HTTPS backend proxy base URL for bKash" },
        "nagadEnabled": { "type": "boolean", "description": "Toggle Nagad payment gateway" },
        "nagadMerchantNumber": { "type": "string", "description": "Public Nagad merchant number" },
        "nagadMode": { "type": "string", "enum": ["sandbox", "live"], "description": "Nagad gateway environment" },
        "nagadCallbackBaseUrl": { "type": "string", "description": "Optional HTTPS backend proxy base URL for Nagad" },
        "updatedBy": { "type": "string", "description": "UID of admin who last updated config" },
        "updatedAt": { "type": "string", "format": "date-time", "description": "Clients must submit FieldValue.serverTimestamp()" }
      },
      "required": [
        "appName", "tagline", "noticeBanner", "maintenanceEnabled",
        "supportPhone", "supportEmail", "minCreditScore",
        "processingFeePercent", "lateFeePercent",
        "bkashEnabled", "bkashMerchantNumber", "bkashMode",
        "nagadEnabled", "nagadMerchantNumber", "nagadMode",
        "updatedBy", "updatedAt"
      ]
    },
    "LoanProduct": {
      "title": "LoanProduct",
      "description": "Loan package definitions dynamically managed by admins.",
      "type": "object",
      "properties": {
        "title": { "type": "string" },
        "description": { "type": "string" },
        "minAmount": { "type": "integer" },
        "maxAmount": { "type": "integer" },
        "interestRateAnnual": { "type": "number" },
        "minTenureMonths": { "type": "integer" },
        "maxTenureMonths": { "type": "integer" },
        "processingFeePercent": { "type": "number" },
        "category": { "type": "string", "enum": ["personal", "business", "education", "emergency"] },
        "active": { "type": "boolean" },
        "sortOrder": { "type": "integer" },
        "createdAt": { "type": "string", "format": "date-time", "description": "Clients must submit FieldValue.serverTimestamp()" },
        "updatedAt": { "type": "string", "format": "date-time", "description": "Clients must submit FieldValue.serverTimestamp()" }
      },
      "required": [
        "title", "description", "minAmount", "maxAmount",
        "interestRateAnnual", "minTenureMonths", "maxTenureMonths",
        "processingFeePercent", "category", "active", "sortOrder",
        "createdAt", "updatedAt"
      ]
    },
    "UserProfile": {
      "title": "UserProfile",
      "description": "Private borrower profile and KYC data isolated to the owner and admins.",
      "type": "object",
      "properties": {
        "userId": { "type": "string" },
        "fullName": { "type": "string" },
        "email": { "type": "string" },
        "phone": { "type": "string" },
        "nidNumber": { "type": "string" },
        "occupation": { "type": "string" },
        "monthlyIncome": { "type": "integer" },
        "address": { "type": "string" },
        "preferredWallet": { "type": "string", "enum": ["bkash", "nagad"] },
        "walletNumber": { "type": "string" },
        "kycStatus": { "type": "string", "enum": ["unverified", "pending", "verified", "rejected"] },
        "creditLimit": { "type": "integer" },
        "totalBorrowed": { "type": "integer" },
        "totalRepaid": { "type": "integer" },
        "createdAt": { "type": "string", "format": "date-time", "description": "Clients must submit FieldValue.serverTimestamp()" },
        "updatedAt": { "type": "string", "format": "date-time", "description": "Clients must submit FieldValue.serverTimestamp()" }
      },
      "required": [
        "userId", "fullName", "email", "phone", "nidNumber",
        "occupation", "monthlyIncome", "address", "preferredWallet",
        "walletNumber", "kycStatus", "creditLimit", "totalBorrowed",
        "totalRepaid", "createdAt", "updatedAt"
      ]
    },
    "LoanApplication": {
      "title": "LoanApplication",
      "description": "User loan applications and active repayment balance records.",
      "type": "object",
      "properties": {
        "userId": { "type": "string" },
        "applicantName": { "type": "string" },
        "applicantPhone": { "type": "string" },
        "productId": { "type": "string" },
        "productTitle": { "type": "string" },
        "principalAmount": { "type": "integer" },
        "interestRateAnnual": { "type": "number" },
        "tenureMonths": { "type": "integer" },
        "processingFee": { "type": "integer" },
        "monthlyEmi": { "type": "integer" },
        "totalPayable": { "type": "integer" },
        "paidAmount": { "type": "integer" },
        "remainingAmount": { "type": "integer" },
        "purpose": { "type": "string" },
        "disbursementMethod": { "type": "string", "enum": ["bkash", "nagad"] },
        "disbursementNumber": { "type": "string" },
        "status": { "type": "string", "enum": ["pending", "approved", "disbursed", "repaid", "rejected", "cancelled"] },
        "adminNote": { "type": "string" },
        "trxRef": { "type": "string" },
        "createdAt": { "type": "string", "format": "date-time", "description": "Clients must submit FieldValue.serverTimestamp()" },
        "updatedAt": { "type": "string", "format": "date-time", "description": "Clients must submit FieldValue.serverTimestamp()" }
      },
      "required": [
        "userId", "applicantName", "applicantPhone", "productId", "productTitle",
        "principalAmount", "interestRateAnnual", "tenureMonths", "processingFee",
        "monthlyEmi", "totalPayable", "paidAmount", "remainingAmount", "purpose",
        "disbursementMethod", "disbursementNumber", "status", "createdAt", "updatedAt"
      ]
    },
    "PaymentTransaction": {
      "title": "PaymentTransaction",
      "description": "Real bKash and Nagad payment gateway transactions and repayment submissions.",
      "type": "object",
      "properties": {
        "userId": { "type": "string" },
        "userName": { "type": "string" },
        "loanId": { "type": "string" },
        "gateway": { "type": "string", "enum": ["bkash", "nagad"] },
        "paymentType": { "type": "string", "enum": ["repayment", "processing_fee", "disbursement"] },
        "amount": { "type": "integer" },
        "senderNumber": { "type": "string" },
        "gatewayPaymentId": { "type": "string" },
        "trxId": { "type": "string" },
        "gatewayMode": { "type": "string", "enum": ["api_gateway", "sandbox_api", "manual_trx"] },
        "status": { "type": "string", "enum": ["initiated", "submitted", "verified", "failed", "rejected"] },
        "adminNote": { "type": "string" },
        "createdAt": { "type": "string", "format": "date-time", "description": "Clients must submit FieldValue.serverTimestamp()" },
        "updatedAt": { "type": "string", "format": "date-time", "description": "Clients must submit FieldValue.serverTimestamp()" }
      },
      "required": [
        "userId", "userName", "loanId", "gateway", "paymentType", "amount",
        "senderNumber", "gatewayPaymentId", "trxId", "gatewayMode", "status",
        "createdAt", "updatedAt"
      ]
    },
    "AdminRecord": {
      "title": "AdminRecord",
      "description": "Authorized admin UID registry.",
      "type": "object",
      "properties": {
        "uid": { "type": "string" },
        "email": { "type": "string" },
        "grantedBy": { "type": "string" },
        "createdAt": { "type": "string", "format": "date-time", "description": "Clients must submit FieldValue.serverTimestamp()" }
      },
      "required": ["uid", "email", "grantedBy", "createdAt"]
    }
  },
  "firestore": {
    "/app_config/{configId}": {
      "schema": { "$ref": "AppConfig" },
      "description": "Global platform configuration controlled by admins."
    },
    "/loan_products/{productId}": {
      "schema": { "$ref": "LoanProduct" },
      "description": "Available digital loan products managed by admins."
    },
    "/users/{userId}": {
      "schema": { "$ref": "UserProfile" },
      "description": "Borrower profile and KYC information isolated per user."
    },
    "/loans/{loanId}": {
      "schema": { "$ref": "LoanApplication" },
      "description": "Loan applications and active loan balances."
    },
    "/payments/{paymentId}": {
      "schema": { "$ref": "PaymentTransaction" },
      "description": "bKash and Nagad gateway transactions and repayment records."
    },
    "/admins/{uid}": {
      "schema": { "$ref": "AdminRecord" },
      "description": "Registry of delegated admin users."
    }
  }
}

```

## firestore.rules

```javascript
rules_version = '2';

service cloud.firestore {
  match /databases/{database}/documents {

    // Global default-deny safety net
    match /{document=**} {
      allow read, write: if false;
    }

    // ------------------------------------------------------------------
    // Global Helpers
    // ------------------------------------------------------------------
    function isSignedIn() {
      return request.auth != null;
    }

    function incoming() {
      return request.resource.data;
    }

    function existing() {
      return resource.data;
    }

    function isValidId(id) {
      return id is string && id.size() >= 1 && id.size() <= 128 && id.matches('^[a-zA-Z0-9_\\-]+$');
    }

    function isOwner(userId) {
      return isSignedIn() && request.auth.uid == userId;
    }

    function isBootstrapAdmin() {
      return isSignedIn() &&
             'email_verified' in request.auth.token &&
             request.auth.token.email_verified == true &&
             'email' in request.auth.token &&
             request.auth.token.email == 'devramlimited@gmail.com';
    }

    function isAdmin() {
      return isBootstrapAdmin() ||
             (isSignedIn() && exists(/databases/$(database)/documents/admins/$(request.auth.uid)));
    }

    function isValidTimestamp(ts) {
      return ts is timestamp && ts <= request.time;
    }

    function isValidGateway(g) {
      return g in ['bkash', 'nagad'];
    }

    function isValidUrlOrEmpty(u) {
      return u is string && u.size() <= 300 && (u.size() == 0 || u.matches('^https://.*'));
    }

    // ------------------------------------------------------------------
    // Validation Blueprints
    // ------------------------------------------------------------------
    function isValidAppConfig(data) {
      return data.appName is string && data.appName.size() >= 2 && data.appName.size() <= 40 &&
             data.tagline is string && data.tagline.size() <= 120 &&
             data.noticeBanner is string && data.noticeBanner.size() <= 240 &&
             data.maintenanceEnabled is bool &&
             data.supportPhone is string && data.supportPhone.size() <= 25 &&
             data.supportEmail is string && data.supportEmail.size() <= 100 &&
             data.minCreditScore is int && data.minCreditScore >= 0 && data.minCreditScore <= 1000 &&
             data.processingFeePercent is number && data.processingFeePercent >= 0 && data.processingFeePercent <= 25 &&
             data.lateFeePercent is number && data.lateFeePercent >= 0 && data.lateFeePercent <= 25 &&
             data.bkashEnabled is bool &&
             data.bkashMerchantNumber is string && data.bkashMerchantNumber.size() <= 25 &&
             data.bkashMode in ['sandbox', 'live'] &&
             (!('bkashCallbackBaseUrl' in data) || isValidUrlOrEmpty(data.bkashCallbackBaseUrl)) &&
             data.nagadEnabled is bool &&
             data.nagadMerchantNumber is string && data.nagadMerchantNumber.size() <= 25 &&
             data.nagadMode in ['sandbox', 'live'] &&
             (!('nagadCallbackBaseUrl' in data) || isValidUrlOrEmpty(data.nagadCallbackBaseUrl)) &&
             data.updatedBy is string && data.updatedBy.size() <= 128 &&
             isValidTimestamp(data.updatedAt);
    }

    function isValidLoanProduct(data) {
      return data.title is string && data.title.size() >= 2 && data.title.size() <= 80 &&
             data.description is string && data.description.size() <= 400 &&
             data.minAmount is int && data.minAmount >= 500 && data.minAmount <= 10000000 &&
             data.maxAmount is int && data.maxAmount >= data.minAmount && data.maxAmount <= 10000000 &&
             data.interestRateAnnual is number && data.interestRateAnnual >= 0 && data.interestRateAnnual <= 100 &&
             data.minTenureMonths is int && data.minTenureMonths >= 1 && data.minTenureMonths <= 120 &&
             data.maxTenureMonths is int && data.maxTenureMonths >= data.minTenureMonths && data.maxTenureMonths <= 120 &&
             data.processingFeePercent is number && data.processingFeePercent >= 0 && data.processingFeePercent <= 25 &&
             data.category in ['personal', 'business', 'education', 'emergency'] &&
             data.active is bool &&
             data.sortOrder is int && data.sortOrder >= 0 && data.sortOrder <= 1000 &&
             isValidTimestamp(data.createdAt) &&
             isValidTimestamp(data.updatedAt);
    }

    function isValidUserProfile(data) {
      return data.userId is string && data.userId.size() >= 1 && data.userId.size() <= 128 &&
             data.fullName is string && data.fullName.size() <= 100 &&
             data.email is string && data.email.size() <= 120 &&
             data.phone is string && data.phone.size() <= 25 &&
             data.nidNumber is string && data.nidNumber.size() <= 30 &&
             data.occupation is string && data.occupation.size() <= 80 &&
             data.monthlyIncome is int && data.monthlyIncome >= 0 && data.monthlyIncome <= 100000000 &&
             data.address is string && data.address.size() <= 240 &&
             isValidGateway(data.preferredWallet) &&
             data.walletNumber is string && data.walletNumber.size() <= 25 &&
             data.kycStatus in ['unverified', 'pending', 'verified', 'rejected'] &&
             data.creditLimit is int && data.creditLimit >= 0 && data.creditLimit <= 50000000 &&
             data.totalBorrowed is int && data.totalBorrowed >= 0 &&
             data.totalRepaid is int && data.totalRepaid >= 0 &&
             isValidTimestamp(data.createdAt) &&
             isValidTimestamp(data.updatedAt);
    }

    function isValidLoanApplication(data) {
      return data.userId is string && data.userId.size() >= 1 && data.userId.size() <= 128 &&
             data.applicantName is string && data.applicantName.size() >= 1 && data.applicantName.size() <= 100 &&
             data.applicantPhone is string && data.applicantPhone.size() >= 6 && data.applicantPhone.size() <= 25 &&
             data.productId is string && data.productId.size() >= 1 && data.productId.size() <= 128 &&
             data.productTitle is string && data.productTitle.size() >= 1 && data.productTitle.size() <= 80 &&
             data.principalAmount is int && data.principalAmount >= 500 && data.principalAmount <= 10000000 &&
             data.interestRateAnnual is number && data.interestRateAnnual >= 0 && data.interestRateAnnual <= 100 &&
             data.tenureMonths is int && data.tenureMonths >= 1 && data.tenureMonths <= 120 &&
             data.processingFee is int && data.processingFee >= 0 &&
             data.monthlyEmi is int && data.monthlyEmi >= 1 &&
             data.totalPayable is int && data.totalPayable >= data.principalAmount &&
             data.paidAmount is int && data.paidAmount >= 0 &&
             data.remainingAmount is int && data.remainingAmount >= 0 &&
             data.purpose is string && data.purpose.size() >= 2 && data.purpose.size() <= 300 &&
             isValidGateway(data.disbursementMethod) &&
             data.disbursementNumber is string && data.disbursementNumber.size() >= 6 && data.disbursementNumber.size() <= 25 &&
             data.status in ['pending', 'approved', 'disbursed', 'repaid', 'rejected', 'cancelled'] &&
             (!('adminNote' in data) || (data.adminNote is string && data.adminNote.size() <= 300)) &&
             (!('trxRef' in data) || (data.trxRef is string && data.trxRef.size() <= 100)) &&
             isValidTimestamp(data.createdAt) &&
             isValidTimestamp(data.updatedAt);
    }

    function isValidPaymentTransaction(data) {
      return data.userId is string && data.userId.size() >= 1 && data.userId.size() <= 128 &&
             data.userName is string && data.userName.size() >= 1 && data.userName.size() <= 100 &&
             data.loanId is string && data.loanId.size() >= 1 && data.loanId.size() <= 128 &&
             isValidGateway(data.gateway) &&
             data.paymentType in ['repayment', 'processing_fee', 'disbursement'] &&
             data.amount is int && data.amount >= 1 && data.amount <= 10000000 &&
             data.senderNumber is string && data.senderNumber.size() <= 25 &&
             data.gatewayPaymentId is string && data.gatewayPaymentId.size() <= 120 &&
             data.trxId is string && data.trxId.size() <= 100 &&
             data.gatewayMode in ['api_gateway', 'sandbox_api', 'manual_trx'] &&
             data.status in ['initiated', 'submitted', 'verified', 'failed', 'rejected'] &&
             (!('adminNote' in data) || (data.adminNote is string && data.adminNote.size() <= 300)) &&
             isValidTimestamp(data.createdAt) &&
             isValidTimestamp(data.updatedAt);
    }

    function isValidAdminRecord(data) {
      return data.uid is string && data.uid.size() >= 1 && data.uid.size() <= 128 &&
             data.email is string && data.email.size() >= 3 && data.email.size() <= 120 &&
             data.grantedBy is string && data.grantedBy.size() >= 1 && data.grantedBy.size() <= 128 &&
             isValidTimestamp(data.createdAt);
    }

    // ------------------------------------------------------------------
    // /app_config/{configId}
    // ------------------------------------------------------------------
    match /app_config/{configId} {
      allow get: if isSignedIn() && configId == 'global';
      allow list: if isSignedIn();

      allow create, update: if isAdmin() &&
                               configId == 'global' &&
                               incoming().keys().hasAll([
                                 'appName', 'tagline', 'noticeBanner', 'maintenanceEnabled',
                                 'supportPhone', 'supportEmail', 'minCreditScore',
                                 'processingFeePercent', 'lateFeePercent',
                                 'bkashEnabled', 'bkashMerchantNumber', 'bkashMode',
                                 'nagadEnabled', 'nagadMerchantNumber', 'nagadMode',
                                 'updatedBy', 'updatedAt'
                               ]) &&
                               incoming().keys().hasOnly([
                                 'appName', 'tagline', 'noticeBanner', 'maintenanceEnabled',
                                 'supportPhone', 'supportEmail', 'minCreditScore',
                                 'processingFeePercent', 'lateFeePercent',
                                 'bkashEnabled', 'bkashMerchantNumber', 'bkashMode', 'bkashCallbackBaseUrl',
                                 'nagadEnabled', 'nagadMerchantNumber', 'nagadMode', 'nagadCallbackBaseUrl',
                                 'updatedBy', 'updatedAt'
                               ]) &&
                               incoming().updatedBy == request.auth.uid &&
                               isValidAppConfig(incoming());

      allow delete: if false;
    }

    // ------------------------------------------------------------------
    // /loan_products/{productId}
    // ------------------------------------------------------------------
    match /loan_products/{productId} {
      allow get: if isSignedIn() && isValidId(productId);
      allow list: if isSignedIn();

      allow create: if isAdmin() &&
                       isValidId(productId) &&
                       incoming().keys().hasAll([
                         'title', 'description', 'minAmount', 'maxAmount',
                         'interestRateAnnual', 'minTenureMonths', 'maxTenureMonths',
                         'processingFeePercent', 'category', 'active', 'sortOrder',
                         'createdAt', 'updatedAt'
                       ]) &&
                       incoming().keys().hasOnly([
                         'title', 'description', 'minAmount', 'maxAmount',
                         'interestRateAnnual', 'minTenureMonths', 'maxTenureMonths',
                         'processingFeePercent', 'category', 'active', 'sortOrder',
                         'createdAt', 'updatedAt'
                       ]) &&
                       isValidLoanProduct(incoming());

      allow update: if isAdmin() &&
                       isValidId(productId) &&
                       isValidLoanProduct(incoming()) &&
                       incoming().createdAt == existing().createdAt &&
                       incoming().diff(existing()).affectedKeys().hasOnly([
                         'title', 'description', 'minAmount', 'maxAmount',
                         'interestRateAnnual', 'minTenureMonths', 'maxTenureMonths',
                         'processingFeePercent', 'category', 'active', 'sortOrder', 'updatedAt'
                       ]);

      allow delete: if isAdmin() && isValidId(productId);
    }

    // ------------------------------------------------------------------
    // /users/{userId}
    // ------------------------------------------------------------------
    match /users/{userId} {
      allow get: if isValidId(userId) && (isOwner(userId) || isAdmin());
      allow list: if isAdmin();

      allow create: if isOwner(userId) &&
                       isValidId(userId) &&
                       incoming().userId == request.auth.uid &&
                       incoming().kycStatus in ['unverified', 'pending'] &&
                       incoming().creditLimit == 0 &&
                       incoming().totalBorrowed == 0 &&
                       incoming().totalRepaid == 0 &&
                       incoming().keys().hasAll([
                         'userId', 'fullName', 'email', 'phone', 'nidNumber',
                         'occupation', 'monthlyIncome', 'address', 'preferredWallet',
                         'walletNumber', 'kycStatus', 'creditLimit', 'totalBorrowed',
                         'totalRepaid', 'createdAt', 'updatedAt'
                       ]) &&
                       incoming().keys().hasOnly([
                         'userId', 'fullName', 'email', 'phone', 'nidNumber',
                         'occupation', 'monthlyIncome', 'address', 'preferredWallet',
                         'walletNumber', 'kycStatus', 'creditLimit', 'totalBorrowed',
                         'totalRepaid', 'createdAt', 'updatedAt'
                       ]) &&
                       isValidUserProfile(incoming());

      allow update: if isSignedIn() && isValidId(userId) && isValidUserProfile(incoming()) && (
        // Action: Admin updates KYC, credit limit, or stats
        (isAdmin() &&
         incoming().userId == existing().userId &&
         incoming().createdAt == existing().createdAt &&
         incoming().diff(existing()).affectedKeys().hasOnly([
           'fullName', 'phone', 'nidNumber', 'occupation', 'monthlyIncome',
           'address', 'preferredWallet', 'walletNumber', 'kycStatus',
           'creditLimit', 'totalBorrowed', 'totalRepaid', 'updatedAt'
         ])) ||
        // Action: Owner updates own profile/KYC submission (cannot self-verify or alter credit limit/stats)
        (isOwner(userId) &&
         incoming().userId == existing().userId &&
         incoming().createdAt == existing().createdAt &&
         incoming().creditLimit == existing().creditLimit &&
         incoming().totalBorrowed == existing().totalBorrowed &&
         incoming().totalRepaid == existing().totalRepaid &&
         incoming().kycStatus in ['unverified', 'pending'] &&
         existing().kycStatus != 'verified' &&
         incoming().diff(existing()).affectedKeys().hasOnly([
           'fullName', 'phone', 'nidNumber', 'occupation', 'monthlyIncome',
           'address', 'preferredWallet', 'walletNumber', 'kycStatus', 'updatedAt'
         ])) ||
        // Action: Verified owner can update contact/wallet without altering kycStatus
        (isOwner(userId) &&
         incoming().userId == existing().userId &&
         incoming().createdAt == existing().createdAt &&
         incoming().kycStatus == existing().kycStatus &&
         incoming().creditLimit == existing().creditLimit &&
         incoming().totalBorrowed == existing().totalBorrowed &&
         incoming().totalRepaid == existing().totalRepaid &&
         incoming().diff(existing()).affectedKeys().hasOnly([
           'phone', 'occupation', 'monthlyIncome', 'address',
           'preferredWallet', 'walletNumber', 'updatedAt'
         ]))
      );

      allow delete: if false;
    }

    // ------------------------------------------------------------------
    // /loans/{loanId}
    // ------------------------------------------------------------------
    match /loans/{loanId} {
      allow get: if isValidId(loanId) && (isAdmin() || (isSignedIn() && existing().userId == request.auth.uid));
      allow list: if isAdmin() || (isSignedIn() && existing().userId == request.auth.uid);

      allow create: if isSignedIn() &&
                       isValidId(loanId) &&
                       incoming().userId == request.auth.uid &&
                       incoming().status == 'pending' &&
                       incoming().paidAmount == 0 &&
                       incoming().remainingAmount == incoming().totalPayable &&
                       incoming().keys().hasAll([
                         'userId', 'applicantName', 'applicantPhone', 'productId', 'productTitle',
                         'principalAmount', 'interestRateAnnual', 'tenureMonths', 'processingFee',
                         'monthlyEmi', 'totalPayable', 'paidAmount', 'remainingAmount', 'purpose',
                         'disbursementMethod', 'disbursementNumber', 'status', 'createdAt', 'updatedAt'
                       ]) &&
                       incoming().keys().hasOnly([
                         'userId', 'applicantName', 'applicantPhone', 'productId', 'productTitle',
                         'principalAmount', 'interestRateAnnual', 'tenureMonths', 'processingFee',
                         'monthlyEmi', 'totalPayable', 'paidAmount', 'remainingAmount', 'purpose',
                         'disbursementMethod', 'disbursementNumber', 'status', 'createdAt', 'updatedAt'
                       ]) &&
                       isValidLoanApplication(incoming()) &&
                       exists(/databases/$(database)/documents/loan_products/$(incoming().productId));

      allow update: if isSignedIn() && isValidId(loanId) && isValidLoanApplication(incoming()) && (
        // Action: Admin manages loan lifecycle, disbursement, or repayment reconciliation
        (isAdmin() &&
         incoming().userId == existing().userId &&
         incoming().createdAt == existing().createdAt &&
         incoming().diff(existing()).affectedKeys().hasOnly([
           'status', 'paidAmount', 'remainingAmount', 'adminNote', 'trxRef', 'updatedAt'
         ])) ||
        // Action: Owner cancels own pending loan only (terminal states locked)
        (existing().userId == request.auth.uid &&
         existing().status == 'pending' &&
         incoming().status == 'cancelled' &&
         incoming().userId == existing().userId &&
         incoming().createdAt == existing().createdAt &&
         incoming().paidAmount == existing().paidAmount &&
         incoming().remainingAmount == existing().remainingAmount &&
         incoming().diff(existing()).affectedKeys().hasOnly(['status', 'updatedAt']))
      );

      allow delete: if false;
    }

    // ------------------------------------------------------------------
    // /payments/{paymentId}
    // ------------------------------------------------------------------
    match /payments/{paymentId} {
      allow get: if isValidId(paymentId) && (isAdmin() || (isSignedIn() && existing().userId == request.auth.uid));
      allow list: if isAdmin() || (isSignedIn() && existing().userId == request.auth.uid);

      allow create: if isSignedIn() &&
                       isValidId(paymentId) &&
                       incoming().userId == request.auth.uid &&
                       incoming().paymentType in ['repayment', 'processing_fee'] &&
                       incoming().status in ['initiated', 'submitted'] &&
                       incoming().keys().hasAll([
                         'userId', 'userName', 'loanId', 'gateway', 'paymentType', 'amount',
                         'senderNumber', 'gatewayPaymentId', 'trxId', 'gatewayMode', 'status',
                         'createdAt', 'updatedAt'
                       ]) &&
                       incoming().keys().hasOnly([
                         'userId', 'userName', 'loanId', 'gateway', 'paymentType', 'amount',
                         'senderNumber', 'gatewayPaymentId', 'trxId', 'gatewayMode', 'status',
                         'createdAt', 'updatedAt'
                       ]) &&
                       isValidPaymentTransaction(incoming()) &&
                       exists(/databases/$(database)/documents/loans/$(incoming().loanId)) &&
                       get(/databases/$(database)/documents/loans/$(incoming().loanId)).data.userId == request.auth.uid;

      allow update: if isSignedIn() && isValidId(paymentId) && isValidPaymentTransaction(incoming()) && (
        // Action: Admin verifies or rejects submitted payments
        (isAdmin() &&
         incoming().userId == existing().userId &&
         incoming().createdAt == existing().createdAt &&
         incoming().diff(existing()).affectedKeys().hasOnly(['status', 'adminNote', 'trxId', 'gatewayPaymentId', 'updatedAt'])) ||
        // Action: Owner attaches gateway TrxID / paymentID to initiated payment and submits
        (existing().userId == request.auth.uid &&
         existing().status == 'initiated' &&
         incoming().status in ['submitted', 'failed'] &&
         incoming().userId == existing().userId &&
         incoming().createdAt == existing().createdAt &&
         incoming().amount == existing().amount &&
         incoming().loanId == existing().loanId &&
         incoming().diff(existing()).affectedKeys().hasOnly([
           'senderNumber', 'gatewayPaymentId', 'trxId', 'status', 'updatedAt'
         ]))
      );

      allow delete: if false;
    }

    // ------------------------------------------------------------------
    // /admins/{uid}
    // ------------------------------------------------------------------
    match /admins/{uid} {
      allow get: if isValidId(uid) && (isOwner(uid) || isAdmin());
      allow list: if isAdmin();

      allow create: if isBootstrapAdmin() &&
                       isValidId(uid) &&
                       incoming().uid == uid &&
                       incoming().grantedBy == request.auth.uid &&
                       incoming().keys().hasAll(['uid', 'email', 'grantedBy', 'createdAt']) &&
                       incoming().keys().hasOnly(['uid', 'email', 'grantedBy', 'createdAt']) &&
                       isValidAdminRecord(incoming());

      allow update, delete: if isBootstrapAdmin() && isValidId(uid);
    }
  }
}

```

## firestore.test.js

```javascript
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

```

## settings.gradle.kts

```kotlin
pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "ShohojLoan"

include(":app")

```

## app/build.gradle.kts

```kotlin
import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

android {
  namespace = "com.example"
  compileSdk { version = release(37) { minorApiLevel = 0 } }

  defaultConfig {
    applicationId = "com.aistudio.shohojloan.bdkmrz"
    minSdk = 24
    targetSdk = 37
    versionCode = 1
    versionName = "1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  // implementation(libs.androidx.room.ktx)
  // implementation(libs.androidx.room.runtime)
  implementation(libs.coil.compose)
  implementation(libs.converter.moshi)
  // implementation(libs.firebase.ai)
  implementation(libs.firebase.firestore)
  implementation(libs.firebase.auth)
  implementation(libs.androidx.credentials)
  implementation(libs.androidx.credentials.play.services)
  implementation(libs.googleid)
  // implementation(libs.firebase.appcheck.recaptcha)
  // implementation(libs.firebase.appcheck.debug)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.logging.interceptor)
  implementation(libs.moshi.kotlin)
  implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  implementation(libs.retrofit)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  // "ksp"(libs.androidx.room.compiler)
  "ksp"(libs.moshi.kotlin.codegen)
}

```

## app/src/main/AndroidManifest.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <application
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.MyApplication">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:label="@string/app_name"
            android:windowSoftInputMode="adjustResize"
            android:theme="@style/Theme.MyApplication">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />

                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>

```

## app/src/main/res/values/strings.xml

```xml
<resources>
    <string name="app_name">Shohoj Loan</string>
</resources>

```

## app/src/main/res/drawable/ic_launcher_foreground.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:width="66dp"
        android:height="66dp"
        android:drawable="@drawable/ic_shohoj_loan_icon"
        android:gravity="center" />
</layer-list>

```

## app/src/main/res/drawable/ic_launcher_background.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="#03674B" />
</shape>

```

## app/src/main/java/com/example/ui/theme/Color.kt

```kotlin
package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Shohoj Loan — Emerald Fintech Palette
val EmeraldPrimary = Color(0xFF006B54)
val EmeraldOnPrimary = Color(0xFFFFFFFF)
val EmeraldPrimaryContainer = Color(0xFFB7F0DB)
val EmeraldOnPrimaryContainer = Color(0xFF002117)

val EmeraldBright = Color(0xFF00A87E)
val MintSurfaceTint = Color(0xFFE6F4F0)

val AmberSecondary = Color(0xFFC26A00)
val AmberOnSecondary = Color(0xFFFFFFFF)
val AmberSecondaryContainer = Color(0xFFFFE0B2)
val AmberOnSecondaryContainer = Color(0xFF3E1F00)

val TealTertiary = Color(0xFF0E6478)
val TealOnTertiary = Color(0xFFFFFFFF)
val TealTertiaryContainer = Color(0xFFC7EBF4)
val TealOnTertiaryContainer = Color(0xFF001F27)

// Light Neutrals
val LightBackground = Color(0xFFF5F9F7)
val LightOnBackground = Color(0xFF10201C)
val LightSurface = Color(0xFFFFFFFF)
val LightOnSurface = Color(0xFF10201C)
val LightSurfaceVariant = Color(0xFFE3ECE8)
val LightOnSurfaceVariant = Color(0xFF475C56)
val LightOutline = Color(0xFFBECDC7)
val LightOutlineVariant = Color(0xFFE0E8E5)

// Dark Neutrals
val DarkPrimary = Color(0xFF53DCB0)
val DarkOnPrimary = Color(0xFF00382B)
val DarkPrimaryContainer = Color(0xFF00513F)
val DarkOnPrimaryContainer = Color(0xFFB7F0DB)

val DarkSecondary = Color(0xFFFFB74D)
val DarkOnSecondary = Color(0xFF462600)
val DarkSecondaryContainer = Color(0xFF653800)
val DarkOnSecondaryContainer = Color(0xFFFFE0B2)

val DarkBackground = Color(0xFF0B1512)
val DarkOnBackground = Color(0xFFE2ECE8)
val DarkSurface = Color(0xFF12211C)
val DarkOnSurface = Color(0xFFE2ECE8)
val DarkSurfaceVariant = Color(0xFF1C3029)
val DarkOnSurfaceVariant = Color(0xFFAAC0B8)
val DarkOutline = Color(0xFF3A524A)
val DarkOutlineVariant = Color(0xFF233831)

// Semantic Fintech & Payment Gateway Brand Colors
val BkashPink = Color(0xFFE2136E)
val BkashSoftBg = Color(0xFFFCE8F1)
val NagadOrange = Color(0xFFED6A1A)
val NagadSoftBg = Color(0xFFFFEFE6)

val StatusSuccess = Color(0xFF0F7A4D)
val StatusSuccessBg = Color(0xFFE4F7EE)
val StatusWarning = Color(0xFFB45309)
val StatusWarningBg = Color(0xFFFEF3C7)
val StatusError = Color(0xFFB91C1C)
val StatusErrorBg = Color(0xFFFEE2E2)
val StatusInfo = Color(0xFF1D4ED8)
val StatusInfoBg = Color(0xFFDBEAFE)

```

## app/src/main/java/com/example/ui/theme/Type.kt

```kotlin
package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val PlusJakartaSansFont = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val HindSiliguriFont = FontFamily(
    Font(R.font.hind_siliguri, FontWeight.Normal),
    Font(R.font.hind_siliguri, FontWeight.Medium),
    Font(R.font.hind_siliguri, FontWeight.SemiBold),
    Font(R.font.hind_siliguri, FontWeight.Bold)
)

val ShohojTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = PlusJakartaSansFont,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = PlusJakartaSansFont,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.25).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PlusJakartaSansFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = HindSiliguriFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaSansFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = HindSiliguriFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = HindSiliguriFont,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = HindSiliguriFont,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = HindSiliguriFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = HindSiliguriFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSansFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaSansFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.25.sp
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSansFont,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.25.sp
    )
)

```

## app/src/main/java/com/example/ui/theme/Theme.kt

```kotlin
package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = EmeraldOnPrimaryContainer,
    secondary = AmberSecondary,
    onSecondary = AmberOnSecondary,
    secondaryContainer = AmberSecondaryContainer,
    onSecondaryContainer = AmberOnSecondaryContainer,
    tertiary = TealTertiary,
    onTertiary = TealOnTertiary,
    tertiaryContainer = TealTertiaryContainer,
    onTertiaryContainer = TealOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = StatusError,
    errorContainer = StatusErrorBg
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = TealTertiaryContainer,
    onTertiary = TealOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = StatusErrorBg,
    errorContainer = StatusError
)

private val ShohojShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ShohojLoanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = ShohojTypography,
        shapes = ShohojShapes,
        content = content
    )
}

```

## app/src/main/java/com/example/data/model/LoanModels.kt

```kotlin
package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.math.pow
import kotlin.math.roundToLong

const val ADMIN_BOOTSTRAP_EMAIL = "devramlimited@gmail.com"

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class AppConfig(
    @DocumentId val id: String = "global",
    val appName: String = "Shohoj Loan",
    val tagline: String = "দ্রুত ও নিরাপদ ডিজিটাল লোন",
    val noticeBanner: String = "",
    val maintenanceEnabled: Boolean = false,
    val supportPhone: String = "",
    val supportEmail: String = ADMIN_BOOTSTRAP_EMAIL,
    val minCreditScore: Long = 600L,
    val processingFeePercent: Double = 1.5,
    val lateFeePercent: Double = 2.0,
    val bkashEnabled: Boolean = true,
    val bkashMerchantNumber: String = "",
    val bkashMode: String = "sandbox",
    val bkashCallbackBaseUrl: String = "",
    val nagadEnabled: Boolean = true,
    val nagadMerchantNumber: String = "",
    val nagadMode: String = "sandbox",
    val nagadCallbackBaseUrl: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LoanProduct(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val minAmount: Long = 5000L,
    val maxAmount: Long = 50000L,
    val interestRateAnnual: Double = 12.0,
    val minTenureMonths: Long = 3L,
    val maxTenureMonths: Long = 12L,
    val processingFeePercent: Double = 1.5,
    val category: String = "personal",
    val active: Boolean = true,
    val sortOrder: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val nidNumber: String = "",
    val occupation: String = "",
    val monthlyIncome: Long = 0L,
    val address: String = "",
    val preferredWallet: String = "bkash",
    val walletNumber: String = "",
    val kycStatus: String = "unverified",
    val creditLimit: Long = 0L,
    val totalBorrowed: Long = 0L,
    val totalRepaid: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LoanApplication(
    @DocumentId val id: String = "",
    val userId: String = "",
    val applicantName: String = "",
    val applicantPhone: String = "",
    val productId: String = "",
    val productTitle: String = "",
    val principalAmount: Long = 0L,
    val interestRateAnnual: Double = 0.0,
    val tenureMonths: Long = 3L,
    val processingFee: Long = 0L,
    val monthlyEmi: Long = 0L,
    val totalPayable: Long = 0L,
    val paidAmount: Long = 0L,
    val remainingAmount: Long = 0L,
    val purpose: String = "",
    val disbursementMethod: String = "bkash",
    val disbursementNumber: String = "",
    val status: String = "pending",
    val adminNote: String? = null,
    val trxRef: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val loanId: String = "",
    val gateway: String = "bkash",
    val paymentType: String = "repayment",
    val amount: Long = 0L,
    val senderNumber: String = "",
    val gatewayPaymentId: String = "",
    val trxId: String = "",
    val gatewayMode: String = "manual_trx",
    val status: String = "submitted",
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class EmiCalculation(
    val principal: Long,
    val processingFee: Long,
    val totalInterest: Long,
    val monthlyEmi: Long,
    val totalPayable: Long,
    val netDisbursal: Long
)

object EmiCalculator {
    fun calculate(
        principal: Long,
        annualInterestRatePercent: Double,
        tenureMonths: Int,
        processingFeePercent: Double
    ): EmiCalculation {
        val safePrincipal = principal.coerceAtLeast(0L)
        val safeMonths = tenureMonths.coerceAtLeast(1)
        val fee = (safePrincipal * (processingFeePercent.coerceAtLeast(0.0) / 100.0)).roundToLong()

        val monthlyRate = (annualInterestRatePercent.coerceAtLeast(0.0) / 12.0) / 100.0
        val emiDouble = if (monthlyRate == 0.0) {
            safePrincipal.toDouble() / safeMonths
        } else {
            val factor = (1.0 + monthlyRate).pow(safeMonths.toDouble())
            safePrincipal * monthlyRate * factor / (factor - 1.0)
        }
        val monthlyEmi = emiDouble.roundToLong().coerceAtLeast(1L)
        val totalPayable = (monthlyEmi * safeMonths).coerceAtLeast(safePrincipal)
        val totalInterest = (totalPayable - safePrincipal).coerceAtLeast(0L)
        val netDisbursal = (safePrincipal - fee).coerceAtLeast(0L)

        return EmiCalculation(
            principal = safePrincipal,
            processingFee = fee,
            totalInterest = totalInterest,
            monthlyEmi = monthlyEmi,
            totalPayable = totalPayable,
            netDisbursal = netDisbursal
        )
    }
}

object LoanCategories {
    const val PERSONAL = "personal"
    const val BUSINESS = "business"
    const val EDUCATION = "education"
    const val EMERGENCY = "emergency"

    val all = listOf(PERSONAL, BUSINESS, EDUCATION, EMERGENCY)

    fun label(category: String): String = when (category) {
        PERSONAL -> "Personal (ব্যক্তিগত)"
        BUSINESS -> "Business (ব্যবসা)"
        EDUCATION -> "Education (শিক্ষা)"
        EMERGENCY -> "Emergency (জরুরি)"
        else -> "Personal"
    }
}

```

## app/src/main/java/com/example/data/remote/FirestoreErrorHandler.kt

```kotlin
package com.example.data.remote

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = try {
        FirebaseAuth.getInstance()
    } catch (_: Exception) {
        null
    }
    val currentUser = auth?.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

```

## app/src/main/java/com/example/data/remote/PaymentGatewayService.kt

```kotlin
package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

// ------------------------------------------------------------------
// bKash Tokenized Checkout API Models & Retrofit Service
// ------------------------------------------------------------------
@JsonClass(generateAdapter = true)
data class BkashTokenRequest(
    val app_key: String,
    val app_secret: String
)

@JsonClass(generateAdapter = true)
data class BkashTokenResponse(
    val id_token: String? = null,
    val token_type: String? = null,
    val expires_in: Long? = null,
    val statusCode: String? = null,
    val statusMessage: String? = null
)

@JsonClass(generateAdapter = true)
data class BkashCreatePaymentRequest(
    val mode: String = "0011",
    val payerReference: String,
    val callbackURL: String,
    val amount: String,
    val currency: String = "BDT",
    val intent: String = "sale",
    val merchantInvoiceNumber: String
)

@JsonClass(generateAdapter = true)
data class BkashCreatePaymentResponse(
    val paymentID: String? = null,
    val bkashURL: String? = null,
    val transactionStatus: String? = null,
    val statusCode: String? = null,
    val statusMessage: String? = null
)

@JsonClass(generateAdapter = true)
data class BkashExecuteRequest(val paymentID: String)

@JsonClass(generateAdapter = true)
data class BkashExecuteResponse(
    val paymentID: String? = null,
    val trxID: String? = null,
    val transactionStatus: String? = null,
    val amount: String? = null,
    val statusCode: String? = null,
    val statusMessage: String? = null
)

interface BkashApiService {
    @POST("tokenized/checkout/token/grant")
    suspend fun grantToken(
        @Header("username") username: String,
        @Header("password") password: String,
        @Body body: BkashTokenRequest
    ): Response<BkashTokenResponse>

    @POST("tokenized/checkout/create")
    suspend fun createPayment(
        @Header("Authorization") idToken: String,
        @Header("X-App-Key") appKey: String,
        @Body body: BkashCreatePaymentRequest
    ): Response<BkashCreatePaymentResponse>

    @POST("tokenized/checkout/execute")
    suspend fun executePayment(
        @Header("Authorization") idToken: String,
        @Header("X-App-Key") appKey: String,
        @Body body: BkashExecuteRequest
    ): Response<BkashExecuteResponse>

    @POST("tokenized/checkout/payment/status")
    suspend fun queryPaymentStatus(
        @Header("Authorization") idToken: String,
        @Header("X-App-Key") appKey: String,
        @Body body: BkashExecuteRequest
    ): Response<BkashExecuteResponse>
}

// ------------------------------------------------------------------
// Nagad Payment Gateway API Models & Retrofit Service
// ------------------------------------------------------------------
@JsonClass(generateAdapter = true)
data class NagadInitRequest(
    val accountNumber: String,
    val dateTime: String,
    val sensitiveData: String,
    val signature: String
)

@JsonClass(generateAdapter = true)
data class NagadInitResponse(
    val sensitiveData: String? = null,
    val signature: String? = null,
    val paymentReferenceId: String? = null,
    val reason: String? = null,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class NagadVerifyResponse(
    val merchantId: String? = null,
    val orderId: String? = null,
    val paymentRefId: String? = null,
    val amount: String? = null,
    val status: String? = null,
    val issuerPaymentRefNo: String? = null,
    val message: String? = null
)

interface NagadApiService {
    @POST("check-out/initialize/{merchantId}/{orderId}")
    suspend fun initializePayment(
        @Path("merchantId") merchantId: String,
        @Path("orderId") orderId: String,
        @Body request: NagadInitRequest
    ): Response<NagadInitResponse>

    @GET("verify/payment/{paymentRefId}")
    suspend fun verifyPayment(
        @Path("paymentRefId") paymentRefId: String
    ): Response<NagadVerifyResponse>
}

// ------------------------------------------------------------------
// Secure Backend Proxy Service (recommended for production secrets)
// ------------------------------------------------------------------
@JsonClass(generateAdapter = true)
data class ProxyInitiateRequest(
    val gateway: String,
    val loanId: String,
    val amount: Long,
    val payerPhone: String,
    val invoiceNumber: String,
    val mode: String
)

@JsonClass(generateAdapter = true)
data class ProxyInitiateResponse(
    val success: Boolean = false,
    val paymentId: String? = null,
    val checkoutUrl: String? = null,
    val trxId: String? = null,
    val message: String? = null
)

interface PaymentProxyApiService {
    @POST("payments/initiate")
    suspend fun initiatePayment(
        @Header("Authorization") bearerIdToken: String,
        @Body body: ProxyInitiateRequest
    ): Response<ProxyInitiateResponse>

    @GET("payments/verify/{gateway}/{paymentId}")
    suspend fun verifyPayment(
        @Header("Authorization") bearerIdToken: String,
        @Path("gateway") gateway: String,
        @Path("paymentId") paymentId: String
    ): Response<ProxyInitiateResponse>
}

sealed interface GatewayInitResult {
    data class RedirectRequired(
        val gatewayPaymentId: String,
        val checkoutUrl: String,
        val mode: String
    ) : GatewayInitResult

    data class NotConfigured(
        val reason: String
    ) : GatewayInitResult

    data class Failed(
        val message: String
    ) : GatewayInitResult
}

/**
 * Real Retrofit-backed bKash & Nagad gateway orchestrator.
 * - Prefers Admin-configured or Secrets HTTPS backend proxy URL so merchant secrets stay server-side.
 * - Supports direct bKash Tokenized Checkout API when credentials are provided via AI Studio Secrets.
 * - Never fabricates fake success responses; falls back cleanly to NotConfigured so UI directs the user
 *   to Direct Merchant TrxID submission.
 */
class PaymentGatewayService {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                // Keep BASIC so auth headers / secrets / tokens are never logged
                level = HttpLoggingInterceptor.Level.BASIC
            }
        )
        .build()

    private fun isConfiguredSecret(value: String): Boolean =
        value.isNotBlank() && !value.startsWith("YOUR_")

    private fun normalizeHttpsBaseUrl(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || !trimmed.startsWith("https://")) return null
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }

    fun isBkashApiConfigured(proxyBaseUrl: String): Boolean {
        if (normalizeHttpsBaseUrl(proxyBaseUrl) != null) return true
        if (normalizeHttpsBaseUrl(BuildConfig.PAYMENT_BACKEND_PROXY_URL) != null) return true
        return isConfiguredSecret(BuildConfig.BKASH_APP_KEY) &&
            isConfiguredSecret(BuildConfig.BKASH_APP_SECRET) &&
            isConfiguredSecret(BuildConfig.BKASH_USERNAME) &&
            isConfiguredSecret(BuildConfig.BKASH_PASSWORD)
    }

    fun isNagadApiConfigured(proxyBaseUrl: String): Boolean {
        if (normalizeHttpsBaseUrl(proxyBaseUrl) != null) return true
        if (normalizeHttpsBaseUrl(BuildConfig.PAYMENT_BACKEND_PROXY_URL) != null) return true
        return isConfiguredSecret(BuildConfig.NAGAD_MERCHANT_ID) &&
            isConfiguredSecret(BuildConfig.NAGAD_BASE_URL)
    }

    suspend fun initiateBkashPayment(
        loanId: String,
        amount: Long,
        payerPhone: String,
        invoiceNumber: String,
        firebaseIdToken: String?,
        adminProxyBaseUrl: String,
        mode: String
    ): GatewayInitResult = withContext(Dispatchers.IO) {
        val effectiveProxy = normalizeHttpsBaseUrl(adminProxyBaseUrl)
            ?: normalizeHttpsBaseUrl(BuildConfig.PAYMENT_BACKEND_PROXY_URL)

        if (effectiveProxy != null) {
            return@withContext callBackendProxy(
                baseUrl = effectiveProxy,
                gateway = "bkash",
                loanId = loanId,
                amount = amount,
                payerPhone = payerPhone,
                invoiceNumber = invoiceNumber,
                mode = mode,
                firebaseIdToken = firebaseIdToken
            )
        }

        val appKey = BuildConfig.BKASH_APP_KEY
        val appSecret = BuildConfig.BKASH_APP_SECRET
        val username = BuildConfig.BKASH_USERNAME
        val password = BuildConfig.BKASH_PASSWORD
        val baseUrl = normalizeHttpsBaseUrl(BuildConfig.BKASH_BASE_URL)
            ?: "https://tokenized.sandbox.bka.sh/v1.2.0-beta/"

        if (!isConfiguredSecret(appKey) || !isConfiguredSecret(appSecret) ||
            !isConfiguredSecret(username) || !isConfiguredSecret(password)
        ) {
            return@withContext GatewayInitResult.NotConfigured(
                "bKash API credentials are not configured yet. Pay to the merchant number below and submit your real TrxID."
            )
        }

        try {
            val api = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(BkashApiService::class.java)

            val tokenResponse = api.grantToken(
                username = username,
                password = password,
                body = BkashTokenRequest(app_key = appKey, app_secret = appSecret)
            )
            val idToken = tokenResponse.body()?.id_token
            if (!tokenResponse.isSuccessful || idToken.isNullOrBlank()) {
                val msg = tokenResponse.body()?.statusMessage ?: "bKash token grant failed (HTTP ${tokenResponse.code()})"
                return@withContext GatewayInitResult.Failed(msg)
            }

            val createResponse = api.createPayment(
                idToken = idToken,
                appKey = appKey,
                body = BkashCreatePaymentRequest(
                    payerReference = payerPhone,
                    callbackURL = "${baseUrl}callback",
                    amount = amount.toString(),
                    merchantInvoiceNumber = invoiceNumber
                )
            )
            val body = createResponse.body()
            val checkoutUrl = body?.bkashURL
            val paymentId = body?.paymentID
            if (!createResponse.isSuccessful || paymentId.isNullOrBlank() || checkoutUrl.isNullOrBlank() || !checkoutUrl.startsWith("https://")) {
                val msg = body?.statusMessage ?: "bKash payment creation failed (HTTP ${createResponse.code()})"
                return@withContext GatewayInitResult.Failed(msg)
            }

            val apiMode = if (mode == "live" && baseUrl.contains("pay.bka.sh")) "api_gateway" else "sandbox_api"
            GatewayInitResult.RedirectRequired(
                gatewayPaymentId = paymentId,
                checkoutUrl = checkoutUrl,
                mode = apiMode
            )
        } catch (e: Exception) {
            GatewayInitResult.Failed(e.localizedMessage ?: "Network error contacting bKash gateway")
        }
    }

    suspend fun initiateNagadPayment(
        loanId: String,
        amount: Long,
        payerPhone: String,
        invoiceNumber: String,
        firebaseIdToken: String?,
        adminProxyBaseUrl: String,
        mode: String
    ): GatewayInitResult = withContext(Dispatchers.IO) {
        val effectiveProxy = normalizeHttpsBaseUrl(adminProxyBaseUrl)
            ?: normalizeHttpsBaseUrl(BuildConfig.PAYMENT_BACKEND_PROXY_URL)

        if (effectiveProxy != null) {
            return@withContext callBackendProxy(
                baseUrl = effectiveProxy,
                gateway = "nagad",
                loanId = loanId,
                amount = amount,
                payerPhone = payerPhone,
                invoiceNumber = invoiceNumber,
                mode = mode,
                firebaseIdToken = firebaseIdToken
            )
        }

        // Nagad DFS checkout signing requires the merchant RSA private key, which MUST remain on a backend server.
        GatewayInitResult.NotConfigured(
            "Nagad DFS checkout requires your HTTPS backend proxy URL (configured in Admin Panel → Settings) to sign requests with your merchant private key. You can still pay to the Nagad merchant number and submit your real TrxID."
        )
    }

    suspend fun verifyNagadDirect(paymentRefId: String): Result<NagadVerifyResponse> = withContext(Dispatchers.IO) {
        val baseUrl = normalizeHttpsBaseUrl(BuildConfig.NAGAD_BASE_URL)
            ?: return@withContext Result.failure(IllegalStateException("Nagad HTTPS base URL not configured"))
        return@withContext try {
            val api = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(NagadApiService::class.java)
            val response = api.verifyPayment(paymentRefId)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(IllegalStateException(body?.message ?: "Nagad verify failed (HTTP ${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun callBackendProxy(
        baseUrl: String,
        gateway: String,
        loanId: String,
        amount: Long,
        payerPhone: String,
        invoiceNumber: String,
        mode: String,
        firebaseIdToken: String?
    ): GatewayInitResult {
        if (firebaseIdToken.isNullOrBlank()) {
            return GatewayInitResult.Failed("Authentication token missing. Please sign in again.")
        }
        return try {
            val api = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(PaymentProxyApiService::class.java)

            val response = api.initiatePayment(
                bearerIdToken = "Bearer $firebaseIdToken",
                body = ProxyInitiateRequest(
                    gateway = gateway,
                    loanId = loanId,
                    amount = amount,
                    payerPhone = payerPhone,
                    invoiceNumber = invoiceNumber,
                    mode = mode
                )
            )
            val body = response.body()
            val checkoutUrl = body?.checkoutUrl
            val paymentId = body?.paymentId
            if (response.isSuccessful && body?.success == true && !paymentId.isNullOrBlank() &&
                !checkoutUrl.isNullOrBlank() && checkoutUrl.startsWith("https://")
            ) {
                GatewayInitResult.RedirectRequired(
                    gatewayPaymentId = paymentId,
                    checkoutUrl = checkoutUrl,
                    mode = if (mode == "live") "api_gateway" else "sandbox_api"
                )
            } else {
                GatewayInitResult.Failed(body?.message ?: "Gateway proxy error (HTTP ${response.code()})")
            }
        } catch (e: Exception) {
            GatewayInitResult.Failed(e.localizedMessage ?: "Failed to connect to payment gateway proxy")
        }
    }
}

```

## app/src/main/java/com/example/data/auth/GoogleAuthHelper.kt

```kotlin
package com.example.data.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val credential = credentialManager.getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context.")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val credential = credentialManager.getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type returned.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed. Please try again.")
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onComplete()
            }
        }
    }
}

```

## app/src/main/java/com/example/data/repository/LoanRepository.kt

```kotlin
package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.ADMIN_BOOTSTRAP_EMAIL
import com.example.data.model.AppConfig
import com.example.data.model.LoanApplication
import com.example.data.model.LoanProduct
import com.example.data.model.PaymentTransaction
import com.example.data.model.UserProfile
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LoanRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, expectedUid: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // ------------------------------------------------------------------
    // Admin Check
    // ------------------------------------------------------------------
    suspend fun checkIsAdmin(uid: String, email: String?, emailVerified: Boolean): Boolean {
        if (uid.isBlank()) return false
        if (emailVerified && email.equals(ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true)) {
            return true
        }
        return try {
            val snap = db.collection("admins").document(uid).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/$uid")
            false
        }
    }

    // ------------------------------------------------------------------
    // Real-time Observers
    // ------------------------------------------------------------------
    fun observeAppConfig(uid: String): Flow<AppConfig> =
        db.collection("app_config").document("global")
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(AppConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: AppConfig()
            }
            .logFirestoreErrors(OperationType.GET, "app_config/global", uid)

    fun observeLoanProducts(uid: String): Flow<List<LoanProduct>> =
        db.collection("loan_products")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(LoanProduct::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .logFirestoreErrors(OperationType.LIST, "loan_products", uid)

    fun observeUserProfile(uid: String): Flow<UserProfile?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.GET, "users/$uid", uid)

    fun observeMyLoans(uid: String): Flow<List<LoanApplication>> =
        db.collection("loans")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(LoanApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "loans", uid)

    fun observeMyPayments(uid: String): Flow<List<PaymentTransaction>> =
        db.collection("payments")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(PaymentTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "payments", uid)

    // Admin-only observers
    fun observeAllLoans(adminUid: String): Flow<List<LoanApplication>> =
        db.collection("loans")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(LoanApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "loans", adminUid)

    fun observeAllPayments(adminUid: String): Flow<List<PaymentTransaction>> =
        db.collection("payments")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(PaymentTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "payments", adminUid)

    fun observeAllUsers(adminUid: String): Flow<List<UserProfile>> =
        db.collection("users")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "users", adminUid)

    // ------------------------------------------------------------------
    // User Profile & KYC Mutations
    // ------------------------------------------------------------------
    suspend fun ensureUserProfile(
        fullName: String,
        email: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "fullName" to fullName.take(100),
                    "email" to email.take(120),
                    "phone" to "",
                    "nidNumber" to "",
                    "occupation" to "",
                    "monthlyIncome" to 0L,
                    "address" to "",
                    "preferredWallet" to "bkash",
                    "walletNumber" to "",
                    "kycStatus" to "unverified",
                    "creditLimit" to 0L,
                    "totalBorrowed" to 0L,
                    "totalRepaid" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveUserProfile(
        existing: UserProfile,
        fullName: String,
        phone: String,
        nidNumber: String,
        occupation: String,
        monthlyIncome: Long,
        address: String,
        preferredWallet: String,
        walletNumber: String,
        submitForKyc: Boolean
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val isVerified = existing.kycStatus == "verified"
            val updates = if (isVerified) {
                mapOf(
                    "phone" to phone.trim().take(25),
                    "occupation" to occupation.trim().take(80),
                    "monthlyIncome" to monthlyIncome.coerceIn(0L, 100_000_000L),
                    "address" to address.trim().take(240),
                    "preferredWallet" to if (preferredWallet == "nagad") "nagad" else "bkash",
                    "walletNumber" to walletNumber.trim().take(25),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                val nextKyc = if (submitForKyc) "pending" else existing.kycStatus.ifBlank { "unverified" }
                mapOf(
                    "fullName" to fullName.trim().take(100),
                    "phone" to phone.trim().take(25),
                    "nidNumber" to nidNumber.trim().take(30),
                    "occupation" to occupation.trim().take(80),
                    "monthlyIncome" to monthlyIncome.coerceIn(0L, 100_000_000L),
                    "address" to address.trim().take(240),
                    "preferredWallet" to if (preferredWallet == "nagad") "nagad" else "bkash",
                    "walletNumber" to walletNumber.trim().take(25),
                    "kycStatus" to nextKyc,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ------------------------------------------------------------------
    // Borrower Loan & Payment Mutations
    // ------------------------------------------------------------------
    suspend fun submitLoanApplication(loan: LoanApplication): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("loans").document()
        return try {
            require(loan.principalAmount in 500L..10_000_000L) { "Invalid principal amount" }
            require(loan.purpose.trim().length in 2..300) { "Please enter a brief loan purpose" }
            require(loan.disbursementNumber.trim().length in 6..25) { "Please enter a valid bKash/Nagad number" }
            require(loan.applicantPhone.trim().length in 6..25) { "Please enter a valid contact phone number" }

            val payload = mapOf(
                "userId" to uid,
                "applicantName" to loan.applicantName.trim().ifBlank { "Borrower" }.take(100),
                "applicantPhone" to loan.applicantPhone.trim().take(25),
                "productId" to loan.productId,
                "productTitle" to loan.productTitle.take(80),
                "principalAmount" to loan.principalAmount,
                "interestRateAnnual" to loan.interestRateAnnual,
                "tenureMonths" to loan.tenureMonths.coerceIn(1L, 120L),
                "processingFee" to loan.processingFee.coerceAtLeast(0L),
                "monthlyEmi" to loan.monthlyEmi.coerceAtLeast(1L),
                "totalPayable" to loan.totalPayable.coerceAtLeast(loan.principalAmount),
                "paidAmount" to 0L,
                "remainingAmount" to loan.totalPayable.coerceAtLeast(loan.principalAmount),
                "purpose" to loan.purpose.trim().take(300),
                "disbursementMethod" to if (loan.disbursementMethod == "nagad") "nagad" else "bkash",
                "disbursementNumber" to loan.disbursementNumber.trim().take(25),
                "status" to "pending",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun cancelLoan(loanId: String): Result<Unit> {
        val path = "loans/$loanId"
        return try {
            requireUserId()
            db.collection("loans").document(loanId).update(
                mapOf(
                    "status" to "cancelled",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createPaymentRecord(
        userName: String,
        loanId: String,
        gateway: String,
        paymentType: String,
        amount: Long,
        senderNumber: String,
        gatewayPaymentId: String,
        trxId: String,
        gatewayMode: String,
        status: String
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("payments").document()
        return try {
            require(amount in 1L..10_000_000L) { "Amount must be greater than zero" }
            val safeGateway = if (gateway == "nagad") "nagad" else "bkash"
            val safeType = if (paymentType == "processing_fee") "processing_fee" else "repayment"
            val safeMode = when (gatewayMode) {
                "api_gateway", "sandbox_api" -> gatewayMode
                else -> "manual_trx"
            }
            val safeStatus = if (status == "initiated") "initiated" else "submitted"
            val payload = mapOf(
                "userId" to uid,
                "userName" to userName.trim().ifBlank { "Borrower" }.take(100),
                "loanId" to loanId,
                "gateway" to safeGateway,
                "paymentType" to safeType,
                "amount" to amount,
                "senderNumber" to senderNumber.trim().take(25),
                "gatewayPaymentId" to gatewayPaymentId.trim().take(120),
                "trxId" to trxId.trim().take(100),
                "gatewayMode" to safeMode,
                "status" to safeStatus,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // ------------------------------------------------------------------
    // Admin Mutations (Full Live Control)
    // ------------------------------------------------------------------
    suspend fun saveAppConfig(config: AppConfig): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val path = "app_config/global"
        return try {
            val payload = mapOf(
                "appName" to config.appName.trim().ifBlank { "Shohoj Loan" }.take(40),
                "tagline" to config.tagline.trim().take(120),
                "noticeBanner" to config.noticeBanner.trim().take(240),
                "maintenanceEnabled" to config.maintenanceEnabled,
                "supportPhone" to config.supportPhone.trim().take(25),
                "supportEmail" to config.supportEmail.trim().take(100),
                "minCreditScore" to config.minCreditScore.coerceIn(0L, 1000L),
                "processingFeePercent" to config.processingFeePercent.coerceIn(0.0, 25.0),
                "lateFeePercent" to config.lateFeePercent.coerceIn(0.0, 25.0),
                "bkashEnabled" to config.bkashEnabled,
                "bkashMerchantNumber" to config.bkashMerchantNumber.trim().take(25),
                "bkashMode" to if (config.bkashMode == "live") "live" else "sandbox",
                "bkashCallbackBaseUrl" to config.bkashCallbackBaseUrl.trim().take(300),
                "nagadEnabled" to config.nagadEnabled,
                "nagadMerchantNumber" to config.nagadMerchantNumber.trim().take(25),
                "nagadMode" to if (config.nagadMode == "live") "live" else "sandbox",
                "nagadCallbackBaseUrl" to config.nagadCallbackBaseUrl.trim().take(300),
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_config").document("global").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveLoanProduct(product: LoanProduct): Result<Unit> {
        val isNew = product.id.isBlank()
        val docRef = if (isNew) db.collection("loan_products").document()
        else db.collection("loan_products").document(product.id)
        return try {
            requireUserId()
            val minAmt = product.minAmount.coerceIn(500L, 10_000_000L)
            val maxAmt = product.maxAmount.coerceIn(minAmt, 10_000_000L)
            val minT = product.minTenureMonths.coerceIn(1L, 120L)
            val maxT = product.maxTenureMonths.coerceIn(minT, 120L)
            val safeCategory = if (product.category in listOf("personal", "business", "education", "emergency")) {
                product.category
            } else "personal"

            if (isNew) {
                val payload = mapOf(
                    "title" to product.title.trim().take(80),
                    "description" to product.description.trim().take(400),
                    "minAmount" to minAmt,
                    "maxAmount" to maxAmt,
                    "interestRateAnnual" to product.interestRateAnnual.coerceIn(0.0, 100.0),
                    "minTenureMonths" to minT,
                    "maxTenureMonths" to maxT,
                    "processingFeePercent" to product.processingFeePercent.coerceIn(0.0, 25.0),
                    "category" to safeCategory,
                    "active" to product.active,
                    "sortOrder" to product.sortOrder.coerceIn(0L, 1000L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "title" to product.title.trim().take(80),
                    "description" to product.description.trim().take(400),
                    "minAmount" to minAmt,
                    "maxAmount" to maxAmt,
                    "interestRateAnnual" to product.interestRateAnnual.coerceIn(0.0, 100.0),
                    "minTenureMonths" to minT,
                    "maxTenureMonths" to maxT,
                    "processingFeePercent" to product.processingFeePercent.coerceIn(0.0, 25.0),
                    "category" to safeCategory,
                    "active" to product.active,
                    "sortOrder" to product.sortOrder.coerceIn(0L, 1000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteLoanProduct(productId: String): Result<Unit> {
        val path = "loan_products/$productId"
        return try {
            requireUserId()
            db.collection("loan_products").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateLoanStatus(
        loan: LoanApplication,
        newStatus: String,
        adminNote: String,
        trxRef: String
    ): Result<Unit> {
        val path = "loans/${loan.id}"
        return try {
            requireUserId()
            val batch = db.batch()
            val loanRef = db.collection("loans").document(loan.id)
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus,
                "adminNote" to adminNote.trim().take(300),
                "trxRef" to trxRef.trim().take(100),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.update(loanRef, updates)

            // When disbursing, update borrower's totalBorrowed safely if transitioning from non-disbursed
            if (newStatus == "disbursed" && loan.status != "disbursed" && loan.status != "repaid") {
                val userRef = db.collection("users").document(loan.userId)
                batch.update(
                    userRef,
                    mapOf(
                        "totalBorrowed" to FieldValue.increment(loan.principalAmount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminVerifyPayment(
        payment: PaymentTransaction,
        approve: Boolean,
        adminNote: String
    ): Result<Unit> {
        val path = "payments/${payment.id}"
        return try {
            requireUserId()
            val batch = db.batch()
            val paymentRef = db.collection("payments").document(payment.id)
            val nextStatus = if (approve) "verified" else "rejected"
            batch.update(
                paymentRef,
                mapOf(
                    "status" to nextStatus,
                    "adminNote" to adminNote.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (approve && payment.status != "verified" && payment.paymentType == "repayment") {
                val loanRef = db.collection("loans").document(payment.loanId)
                val loanSnap = loanRef.get().await()
                if (loanSnap.exists()) {
                    val paidSoFar = loanSnap.getLong("paidAmount") ?: 0L
                    val totalPayable = loanSnap.getLong("totalPayable") ?: 0L
                    val newPaid = paidSoFar + payment.amount
                    val newRemaining = (totalPayable - newPaid).coerceAtLeast(0L)
                    val newLoanStatus = if (newRemaining == 0L) "repaid" else (loanSnap.getString("status") ?: "disbursed")
                    batch.update(
                        loanRef,
                        mapOf(
                            "paidAmount" to newPaid,
                            "remainingAmount" to newRemaining,
                            "status" to newLoanStatus,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    val userRef = db.collection("users").document(payment.userId)
                    batch.update(
                        userRef,
                        mapOf(
                            "totalRepaid" to FieldValue.increment(payment.amount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateUserKycAndLimit(
        userId: String,
        kycStatus: String,
        creditLimit: Long
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireUserId()
            val safeStatus = if (kycStatus in listOf("unverified", "pending", "verified", "rejected")) kycStatus else "pending"
            db.collection("users").document(userId).update(
                mapOf(
                    "kycStatus" to safeStatus,
                    "creditLimit" to creditLimit.coerceIn(0L, 50_000_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSeedInitialCatalog(): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        return try {
            val batch = db.batch()
            val configRef = db.collection("app_config").document("global")
            batch.set(
                configRef,
                mapOf(
                    "appName" to "Shohoj Loan",
                    "tagline" to "দ্রুত ও নিরাপদ ডিজিটাল লোন",
                    "noticeBanner" to "bKash ও Nagad এর মাধ্যমে সহজ কিস্তি পরিশোধ করুন। ২৪/৭ সাপোর্ট চালু আছে।",
                    "maintenanceEnabled" to false,
                    "supportPhone" to "+8801700000000",
                    "supportEmail" to ADMIN_BOOTSTRAP_EMAIL,
                    "minCreditScore" to 600L,
                    "processingFeePercent" to 1.5,
                    "lateFeePercent" to 2.0,
                    "bkashEnabled" to true,
                    "bkashMerchantNumber" to "01700000000",
                    "bkashMode" to "sandbox",
                    "bkashCallbackBaseUrl" to "",
                    "nagadEnabled" to true,
                    "nagadMerchantNumber" to "01800000000",
                    "nagadMode" to "sandbox",
                    "nagadCallbackBaseUrl" to "",
                    "updatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val defaults = listOf(
                Triple(
                    "prod_instant",
                    mapOf(
                        "title" to "Instant Personal Loan",
                        "description" to "দৈনন্দিন প্রয়োজনে দ্রুত ব্যক্তিগত লোন — সরাসরি bKash বা Nagad এ।",
                        "minAmount" to 5000L,
                        "maxAmount" to 50000L,
                        "interestRateAnnual" to 12.0,
                        "minTenureMonths" to 3L,
                        "maxTenureMonths" to 12L,
                        "processingFeePercent" to 1.5,
                        "category" to "personal",
                        "active" to true,
                        "sortOrder" to 1L
                    ),
                    Unit
                ),
                Triple(
                    "prod_business",
                    mapOf(
                        "title" to "SME Business Growth",
                        "description" to "ক্ষুদ্র ও মাঝারি ব্যবসার প্রসারের জন্য সহজ শর্তে ব্যবসা লোন।",
                        "minAmount" to 20000L,
                        "maxAmount" to 250000L,
                        "interestRateAnnual" to 10.5,
                        "minTenureMonths" to 6L,
                        "maxTenureMonths" to 24L,
                        "processingFeePercent" to 1.0,
                        "category" to "business",
                        "active" to true,
                        "sortOrder" to 2L
                    ),
                    Unit
                ),
                Triple(
                    "prod_emergency",
                    mapOf(
                        "title" to "Emergency Quick Cash",
                        "description" to "চিকিৎসা বা জরুরি পরিস্থিতিতে অগ্রাধিকার ভিত্তিতে তাত্ক্ষণিক সহায়তা।",
                        "minAmount" to 3000L,
                        "maxAmount" to 30000L,
                        "interestRateAnnual" to 13.5,
                        "minTenureMonths" to 2L,
                        "maxTenureMonths" to 9L,
                        "processingFeePercent" to 1.5,
                        "category" to "emergency",
                        "active" to true,
                        "sortOrder" to 3L
                    ),
                    Unit
                )
            )
            defaults.forEach { (id, fields, _) ->
                val ref = db.collection("loan_products").document(id)
                batch.set(
                    ref,
                    fields + mapOf(
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed")
            Result.failure(e)
        }
    }
}

```

## app/src/main/java/com/example/ui/viewmodel/MainViewModel.kt

```kotlin
package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppConfig
import com.example.data.model.LoanApplication
import com.example.data.model.LoanProduct
import com.example.data.model.PaymentTransaction
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.remote.GatewayInitResult
import com.example.data.remote.PaymentGatewayService
import com.example.data.repository.LoanRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

sealed interface UIEvent {
    data class Message(val text: String, val isError: Boolean = false) : UIEvent
    data class OpenCheckoutUrl(val url: String, val gateway: String) : UIEvent
}

class MainViewModel(
    private val repository: LoanRepository,
    private val gatewayService: PaymentGatewayService,
    private val currentUserId: String,
    private val userDisplayName: String,
    private val userEmail: String,
    private val isEmailVerified: Boolean
) : ViewModel() {

    private val _events = MutableSharedFlow<UIEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UIEvent> = _events.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _selectedProductForApply = MutableStateFlow<LoanProduct?>(null)
    val selectedProductForApply: StateFlow<LoanProduct?> = _selectedProductForApply.asStateFlow()

    private val _selectedLoanForPayment = MutableStateFlow<LoanApplication?>(null)
    val selectedLoanForPayment: StateFlow<LoanApplication?> = _selectedLoanForPayment.asStateFlow()

    private val _adminPanelOpen = MutableStateFlow(false)
    val adminPanelOpen: StateFlow<Boolean> = _adminPanelOpen.asStateFlow()

    private fun <T> Flow<T>.asUiState(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val appConfig: StateFlow<UiState<AppConfig>> =
        repository.observeAppConfig(currentUserId).asUiState("app config")

    val loanProducts: StateFlow<UiState<List<LoanProduct>>> =
        repository.observeLoanProducts(currentUserId).asUiState("loan products")

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).asUiState("profile")

    val myLoans: StateFlow<UiState<List<LoanApplication>>> =
        repository.observeMyLoans(currentUserId).asUiState("loans")

    val myPayments: StateFlow<UiState<List<PaymentTransaction>>> =
        repository.observeMyPayments(currentUserId).asUiState("payments")

    @Suppress("OPT_IN_USAGE")
    val adminAllLoans: StateFlow<UiState<List<LoanApplication>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllLoans(currentUserId) else flowOf(emptyList())
        }.asUiState("all loans")

    @Suppress("OPT_IN_USAGE")
    val adminAllPayments: StateFlow<UiState<List<PaymentTransaction>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllPayments(currentUserId) else flowOf(emptyList())
        }.asUiState("all payments")

    @Suppress("OPT_IN_USAGE")
    val adminAllUsers: StateFlow<UiState<List<UserProfile>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllUsers(currentUserId) else flowOf(emptyList())
        }.asUiState("all users")

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(
                fullName = userDisplayName.ifBlank { userEmail.substringBefore("@") },
                email = userEmail
            )
            _isAdmin.value = repository.checkIsAdmin(currentUserId, userEmail, isEmailVerified)
        }
    }

    fun selectProductForApply(product: LoanProduct?) {
        _selectedProductForApply.value = product
    }

    fun selectLoanForPayment(loan: LoanApplication?) {
        _selectedLoanForPayment.value = loan
    }

    fun setAdminPanelOpen(open: Boolean) {
        if (open && !_isAdmin.value) return
        _adminPanelOpen.value = open
    }

    fun isBkashApiConfigured(config: AppConfig): Boolean =
        gatewayService.isBkashApiConfigured(config.bkashCallbackBaseUrl)

    fun isNagadApiConfigured(config: AppConfig): Boolean =
        gatewayService.isNagadApiConfigured(config.nagadCallbackBaseUrl)

    // ------------------------------------------------------------------
    // Borrower Actions
    // ------------------------------------------------------------------
    fun saveProfile(
        existing: UserProfile,
        fullName: String,
        phone: String,
        nidNumber: String,
        occupation: String,
        monthlyIncome: Long,
        address: String,
        preferredWallet: String,
        walletNumber: String,
        submitForKyc: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveUserProfile(
                existing = existing,
                fullName = fullName,
                phone = phone,
                nidNumber = nidNumber,
                occupation = occupation,
                monthlyIncome = monthlyIncome,
                address = address,
                preferredWallet = preferredWallet,
                walletNumber = walletNumber,
                submitForKyc = submitForKyc
            )
            _isBusy.value = false
            if (result.isSuccess) {
                val msg = if (submitForKyc) "KYC verification submitted for admin review."
                else "Profile updated successfully."
                _events.emit(UIEvent.Message(msg))
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to update profile", true))
            }
        }
    }

    fun applyForLoan(loan: LoanApplication, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitLoanApplication(loan)
            _isBusy.value = false
            if (result.isSuccess) {
                _selectedProductForApply.value = null
                _events.emit(UIEvent.Message("Loan application submitted! Pending admin review."))
                onSuccess()
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to submit loan", true))
            }
        }
    }

    fun cancelLoan(loanId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.cancelLoan(loanId)
            _isBusy.value = false
            if (result.isSuccess) {
                _events.emit(UIEvent.Message("Loan application cancelled."))
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Could not cancel loan", true))
            }
        }
    }

    fun initiateGatewayCheckout(
        loan: LoanApplication,
        gateway: String,
        amount: Long,
        payerPhone: String,
        config: AppConfig
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val idToken = try {
                Firebase.auth.currentUser?.getIdToken(false)?.await()?.token
            } catch (_: Exception) {
                null
            }
            val invoice = "SL-${UUID.randomUUID().toString().take(8).uppercase()}"
            val result = if (gateway == "nagad") {
                gatewayService.initiateNagadPayment(
                    loanId = loan.id,
                    amount = amount,
                    payerPhone = payerPhone,
                    invoiceNumber = invoice,
                    firebaseIdToken = idToken,
                    adminProxyBaseUrl = config.nagadCallbackBaseUrl,
                    mode = config.nagadMode
                )
            } else {
                gatewayService.initiateBkashPayment(
                    loanId = loan.id,
                    amount = amount,
                    payerPhone = payerPhone,
                    invoiceNumber = invoice,
                    firebaseIdToken = idToken,
                    adminProxyBaseUrl = config.bkashCallbackBaseUrl,
                    mode = config.bkashMode
                )
            }

            when (result) {
                is GatewayInitResult.RedirectRequired -> {
                    val saveResult = repository.createPaymentRecord(
                        userName = loan.applicantName,
                        loanId = loan.id,
                        gateway = gateway,
                        paymentType = "repayment",
                        amount = amount,
                        senderNumber = payerPhone,
                        gatewayPaymentId = result.gatewayPaymentId,
                        trxId = "",
                        gatewayMode = result.mode,
                        status = "initiated"
                    )
                    _isBusy.value = false
                    if (saveResult.isSuccess) {
                        _events.emit(UIEvent.OpenCheckoutUrl(result.checkoutUrl, gateway))
                    } else {
                        _events.emit(UIEvent.Message(saveResult.exceptionOrNull()?.localizedMessage ?: "Could not log gateway payment", true))
                    }
                }
                is GatewayInitResult.NotConfigured -> {
                    _isBusy.value = false
                    _events.emit(UIEvent.Message(result.reason, isError = false))
                }
                is GatewayInitResult.Failed -> {
                    _isBusy.value = false
                    _events.emit(UIEvent.Message(result.message, isError = true))
                }
            }
        }
    }

    fun submitManualTrxPayment(
        loan: LoanApplication,
        gateway: String,
        amount: Long,
        senderNumber: String,
        trxId: String,
        paymentType: String = "repayment",
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createPaymentRecord(
                userName = loan.applicantName,
                loanId = loan.id,
                gateway = gateway,
                paymentType = paymentType,
                amount = amount,
                senderNumber = senderNumber,
                gatewayPaymentId = "",
                trxId = trxId.uppercase(),
                gatewayMode = "manual_trx",
                status = "submitted"
            )
            _isBusy.value = false
            if (result.isSuccess) {
                _selectedLoanForPayment.value = null
                _events.emit(UIEvent.Message("${if (gateway == "nagad") "Nagad" else "bKash"} payment submitted for verification!"))
                onSuccess()
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Payment submission failed", true))
            }
        }
    }

    // ------------------------------------------------------------------
    // Admin Actions
    // ------------------------------------------------------------------
    fun saveAppConfig(config: AppConfig) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveAppConfig(config)
            _isBusy.value = false
            if (result.isSuccess) {
                _events.emit(UIEvent.Message("App & payment gateway settings saved live."))
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to save settings", true))
            }
        }
    }

    fun saveLoanProduct(product: LoanProduct, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveLoanProduct(product)
            _isBusy.value = false
            if (result.isSuccess) {
                _events.emit(UIEvent.Message("Loan product saved live."))
                onSuccess()
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to save product", true))
            }
        }
    }

    fun deleteLoanProduct(productId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.deleteLoanProduct(productId)
            _isBusy.value = false
            if (result.isSuccess) {
                _events.emit(UIEvent.Message("Loan product deleted."))
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to delete product", true))
            }
        }
    }

    fun updateLoanStatus(loan: LoanApplication, status: String, adminNote: String, trxRef: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.adminUpdateLoanStatus(loan, status, adminNote, trxRef)
            _isBusy.value = false
            if (result.isSuccess) {
                _events.emit(UIEvent.Message("Loan marked as ${status.uppercase()}."))
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to update loan", true))
            }
        }
    }

    fun verifyPayment(payment: PaymentTransaction, approve: Boolean, adminNote: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.adminVerifyPayment(payment, approve, adminNote)
            _isBusy.value = false
            if (result.isSuccess) {
                val msg = if (approve) "Payment verified & loan balance updated."
                else "Payment rejected."
                _events.emit(UIEvent.Message(msg))
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to verify payment", true))
            }
        }
    }

    fun updateUserKycAndLimit(userId: String, kycStatus: String, creditLimit: Long) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.adminUpdateUserKycAndLimit(userId, kycStatus, creditLimit)
            _isBusy.value = false
            if (result.isSuccess) {
                _events.emit(UIEvent.Message("User KYC & credit limit updated."))
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to update user", true))
            }
        }
    }

    fun seedInitialCatalog() {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.adminSeedInitialCatalog()
            _isBusy.value = false
            if (result.isSuccess) {
                _events.emit(UIEvent.Message("Default live config & loan products initialized!"))
            } else {
                _events.emit(UIEvent.Message(result.exceptionOrNull()?.localizedMessage ?: "Failed to initialize defaults", true))
            }
        }
    }

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }
}

```

## app/src/main/java/com/example/ui/components/SharedComponents.kt

```kotlin
package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BkashSoftBg
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.NagadSoftBg
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorBg
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusInfoBg
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBg
import com.google.firebase.Timestamp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

fun formatBdt(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    return "৳${formatter.format(amount)}"
}

fun formatTimestamp(ts: Timestamp?): String {
    if (ts == null) return "Just now"
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
    return sdf.format(ts.toDate())
}

@Composable
fun BundledImage(
    drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val normalized = status.lowercase()
    val (bg, fg, label) = when (normalized) {
        "verified", "approved", "repaid" -> Triple(StatusSuccessBg, StatusSuccess, status.replaceFirstChar { it.uppercase() })
        "disbursed" -> Triple(StatusInfoBg, StatusInfo, "Disbursed")
        "pending", "submitted", "initiated" -> Triple(StatusWarningBg, StatusWarning, status.replaceFirstChar { it.uppercase() })
        "rejected", "cancelled", "failed" -> Triple(StatusErrorBg, StatusError, status.replaceFirstChar { it.uppercase() })
        else -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, status.replaceFirstChar { it.uppercase() })
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun GatewayBadge(gateway: String, modifier: Modifier = Modifier) {
    val isNagad = gateway.lowercase() == "nagad"
    val bg = if (isNagad) NagadSoftBg else BkashSoftBg
    val fg = if (isNagad) NagadOrange else BkashPink
    val label = if (isNagad) "Nagad" else "bKash"
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.border(1.dp, fg.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AccountBalanceWallet,
                contentDescription = "$label gateway",
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun LoadingPane(message: String = "Loading live data...", modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(36.dp),
            strokeWidth = 3.dp
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ErrorPane(message: String, modifier: Modifier = Modifier) {
    Surface(
        color = StatusErrorBg,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = "Error",
                tint = StatusError,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = StatusError
            )
        }
    }
}

@Composable
fun EmptyIllustrationCard(
    drawableRes: Int,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BundledImage(
            drawableRes = drawableRes,
            contentDescription = title,
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun MetricPill(
    label: String,
    value: String,
    tint: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Surface(
        color = tint.copy(alpha = 0.09f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = tint,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

```

## app/src/main/java/com/example/ui/screens/AuthScreen.kt

```kotlin
package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.auth.attemptAutoSignIn
import com.example.data.auth.onGoogleSignInClicked
import com.example.ui.components.BundledImage
import com.example.ui.components.ErrorPane
import com.example.ui.theme.BkashPink
import com.example.ui.theme.NagadOrange

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {}
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SECURE DIGITAL LENDING",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            BundledImage(
                drawableRes = R.drawable.img_auth_banner,
                contentDescription = "Shohoj Loan security illustration",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(24.dp))
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Shohoj Loan",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "সহজ ও নিরাপদ ডিজিটাল লোন প্ল্যাটফর্ম\nbKash এবং Nagad পেমেন্ট গেটওয়ে সহ",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                TrustFeatureRow(
                    icon = Icons.Rounded.Bolt,
                    title = "Instant Application & Live EMI",
                    subtitle = "রিয়েল-টাইম কিস্তি হিসাব এবং দ্রুত অনুমোদন ট্র্যাকিং"
                )
                TrustFeatureRow(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "bKash & Nagad Payment Gateway",
                    subtitle = "বিকাশ ও নগদে সরাসরি লেনদেন ও TrxID যাচাই"
                )
                TrustFeatureRow(
                    icon = Icons.Rounded.AdminPanelSettings,
                    title = "Verified Cloud Security",
                    subtitle = "প্রতিটি ডেটা Google Sign-In ও Cloud Rules দ্বারা সুরক্ষিত"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = BkashPink.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "bKash Ready",
                        style = MaterialTheme.typography.labelMedium,
                        color = BkashPink,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Surface(
                    color = NagadOrange.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "Nagad Ready",
                        style = MaterialTheme.typography.labelMedium,
                        color = NagadOrange,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                ErrorPane(message = errorMessage!!)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        onAuthCancelled = {
                            isLoading = false
                        }
                    )
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Signing in...", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Sign in with Google", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun TrustFeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

```

## app/src/main/java/com/example/ui/screens/HomeScreen.kt

```kotlin
package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppConfig
import com.example.data.model.LoanApplication
import com.example.data.model.LoanCategories
import com.example.data.model.LoanProduct
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.BundledImage
import com.example.ui.components.EmptyIllustrationCard
import com.example.ui.components.ErrorPane
import com.example.ui.components.LoadingPane
import com.example.ui.components.MetricPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatBdt
import com.example.ui.theme.BkashPink
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBg

@Composable
fun HomeScreen(
    appConfigState: UiState<AppConfig>,
    productsState: UiState<List<LoanProduct>>,
    profileState: UiState<UserProfile?>,
    loansState: UiState<List<LoanApplication>>,
    isAdmin: Boolean,
    onApplyProduct: (LoanProduct) -> Unit,
    onGoToLoans: () -> Unit,
    onPayLoan: (LoanApplication) -> Unit,
    onGoToProfile: () -> Unit,
    onOpenAdminPanel: () -> Unit
) {
    val config = (appConfigState as? UiState.Success)?.data ?: AppConfig()
    val profile = (profileState as? UiState.Success)?.data
    val loans = (loansState as? UiState.Success)?.data.orEmpty()
    val activeLoan = loans.firstOrNull { it.status == "disbursed" && it.remainingAmount > 0L }

    val totalBorrowed = loans.filter { it.status == "disbursed" || it.status == "repaid" }.sumOf { it.principalAmount }
    val totalOutstanding = loans.filter { it.status == "disbursed" }.sumOf { it.remainingAmount }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Greeting & Admin shortcut
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = config.appName.ifBlank { "Shohoj Loan" },
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = config.tagline.ifBlank { "দ্রুত ও নিরাপদ ডিজিটাল লোন" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isAdmin) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .clickable(onClick = onOpenAdminPanel)
                            .testTag("home_admin_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = "Admin Panel",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Admin",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }

        // Maintenance Banner
        if (config.maintenanceEnabled) {
            item {
                Surface(
                    color = StatusWarningBg,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "Maintenance",
                            tint = StatusWarning,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "New loan applications are temporarily paused for maintenance.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusWarning,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Hero Banner with bundled artwork
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                BundledImage(
                    drawableRes = R.drawable.img_loan_hero,
                    contentDescription = "Digital loan credit banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xD800382B),
                                    Color(0x8800513F),
                                    Color(0x1100513F)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = "APPROVED CREDIT LIMIT",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatBdt(profile?.creditLimit ?: 0L),
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White
                            )
                        }
                        StatusBadge(status = profile?.kycStatus ?: "unverified")
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onGoToLoans,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF00513F)
                            ),
                            modifier = Modifier.testTag("hero_apply_button")
                        ) {
                            Text("Apply Now", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        if ((profile?.kycStatus ?: "unverified") != "verified") {
                            OutlinedButton(
                                onClick = onGoToProfile,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Text("Complete KYC")
                            }
                        }
                    }
                }
            }
        }

        // Live Announcement Banner
        if (config.noticeBanner.isNotBlank()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Campaign,
                            contentDescription = "Announcement",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = config.noticeBanner,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Borrower Quick Stats
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPill(
                    label = "Total Borrowed",
                    value = formatBdt(totalBorrowed),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "Outstanding",
                    value = formatBdt(totalOutstanding),
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "Loans",
                    value = "${loans.size}",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(0.75f)
                )
            }
        }

        // Active Disbursed Loan Card
        if (activeLoan != null) {
            item {
                val progress = if (activeLoan.totalPayable > 0L) {
                    (activeLoan.paidAmount.toFloat() / activeLoan.totalPayable.toFloat()).coerceIn(0f, 1f)
                } else 0f

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Active Loan Balance",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            StatusBadge(status = activeLoan.status)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = activeLoan.productTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Remaining", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatBdt(activeLoan.remainingAmount), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Monthly EMI", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatBdt(activeLoan.monthlyEmi), style = MaterialTheme.typography.titleLarge)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Paid ${formatBdt(activeLoan.paidAmount)} of ${formatBdt(activeLoan.totalPayable)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onPayLoan(activeLoan) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_repay_button")
                        ) {
                            Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pay EMI via bKash / Nagad")
                        }
                    }
                }
            }
        }

        // Enabled Gateways Indicator
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = if (config.bkashEnabled) BkashPink.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (config.bkashEnabled) BkashPink else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("bKash", style = MaterialTheme.typography.labelLarge, color = if (config.bkashEnabled) BkashPink else MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(if (config.bkashEnabled) config.bkashMode.uppercase() else "DISABLED", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Surface(
                    color = if (config.nagadEnabled) NagadOrange.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (config.nagadEnabled) NagadOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Nagad", style = MaterialTheme.typography.labelLarge, color = if (config.nagadEnabled) NagadOrange else MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(if (config.nagadEnabled) config.nagadMode.uppercase() else "DISABLED", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Loan Products Catalog
        item {
            SectionHeader(
                title = "Loan Packages (লোন প্যাকেজ)",
                subtitle = "Live rates controlled by Admin Panel"
            )
        }

        when (productsState) {
            is UiState.Loading -> item { LoadingPane("Loading loan packages...") }
            is UiState.Error -> item { ErrorPane(productsState.message) }
            is UiState.Success -> {
                val activeProducts = productsState.data.filter { it.active }
                if (activeProducts.isEmpty()) {
                    item {
                        EmptyIllustrationCard(
                            drawableRes = R.drawable.img_empty_loans,
                            title = "No loan packages published yet",
                            subtitle = if (isAdmin) "Open Admin Panel → Products (or Overview → Initialize Defaults) to publish live loan packages."
                            else "Check back soon — loan packages will appear here once published."
                        )
                    }
                } else {
                    items(activeProducts, key = { it.id }) { product ->
                        LoanProductCard(
                            product = product,
                            enabled = !config.maintenanceEnabled,
                            onApply = { onApplyProduct(product) }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun LoanProductCard(
    product: LoanProduct,
    enabled: Boolean,
    onApply: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = product.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = LoanCategories.label(product.category),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${product.interestRateAnnual}% / yr",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (product.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Amount Range", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "${formatBdt(product.minAmount)} – ${formatBdt(product.maxAmount)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${product.minTenureMonths}-${product.maxTenureMonths} mo", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(Icons.Rounded.Percent, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Fee ${product.processingFeePercent}%", style = MaterialTheme.typography.labelMedium)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onApply,
                enabled = enabled,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apply_product_${product.id}")
            ) {
                Text("Calculate EMI & Apply")
            }
        }
    }
}

```

## app/src/main/java/com/example/ui/screens/LoansScreen.kt

```kotlin
package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppConfig
import com.example.data.model.EmiCalculator
import com.example.data.model.LoanApplication
import com.example.data.model.LoanProduct
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyIllustrationCard
import com.example.ui.components.ErrorPane
import com.example.ui.components.GatewayBadge
import com.example.ui.components.LoadingPane
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatBdt
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BkashPink
import com.example.ui.theme.NagadOrange
import kotlin.math.roundToLong

@Composable
fun LoansScreen(
    appConfigState: UiState<AppConfig>,
    productsState: UiState<List<LoanProduct>>,
    profileState: UiState<UserProfile?>,
    loansState: UiState<List<LoanApplication>>,
    preselectedProduct: LoanProduct?,
    isBusy: Boolean,
    onClearPreselected: () -> Unit,
    onSubmitLoan: (LoanApplication, onSuccess: () -> Unit) -> Unit,
    onCancelLoan: (String) -> Unit,
    onPayLoan: (LoanApplication) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(preselectedProduct) {
        if (preselectedProduct != null) {
            selectedTab = 0
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Apply Loan") },
                modifier = Modifier.testTag("loans_tab_apply")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("My Loans") },
                modifier = Modifier.testTag("loans_tab_history")
            )
        }

        if (selectedTab == 0) {
            ApplyLoanTab(
                appConfigState = appConfigState,
                productsState = productsState,
                profile = (profileState as? UiState.Success)?.data,
                preselectedProduct = preselectedProduct,
                isBusy = isBusy,
                onClearPreselected = onClearPreselected,
                onSubmitLoan = { loan ->
                    onSubmitLoan(loan) { selectedTab = 1 }
                }
            )
        } else {
            MyLoansTab(
                loansState = loansState,
                isBusy = isBusy,
                onCancelLoan = onCancelLoan,
                onPayLoan = onPayLoan
            )
        }
    }
}

@Composable
private fun ApplyLoanTab(
    appConfigState: UiState<AppConfig>,
    productsState: UiState<List<LoanProduct>>,
    profile: UserProfile?,
    preselectedProduct: LoanProduct?,
    isBusy: Boolean,
    onClearPreselected: () -> Unit,
    onSubmitLoan: (LoanApplication) -> Unit
) {
    val config = (appConfigState as? UiState.Success)?.data ?: AppConfig()

    when (productsState) {
        is UiState.Loading -> LoadingPane("Loading loan packages...")
        is UiState.Error -> ErrorPane(productsState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val activeProducts = productsState.data.filter { it.active }
            if (activeProducts.isEmpty()) {
                EmptyIllustrationCard(
                    drawableRes = R.drawable.img_empty_loans,
                    title = "No loan packages available",
                    subtitle = "Admin needs to publish at least one loan package before applications can be submitted."
                )
                return
            }

            var selectedProduct by remember(activeProducts, preselectedProduct) {
                mutableStateOf(
                    activeProducts.firstOrNull { it.id == preselectedProduct?.id } ?: activeProducts.first()
                )
            }

            var amountSlider by remember(selectedProduct.id) {
                mutableFloatStateOf(
                    ((selectedProduct.minAmount + selectedProduct.maxAmount) / 2f)
                        .coerceIn(selectedProduct.minAmount.toFloat(), selectedProduct.maxAmount.toFloat())
                )
            }
            var tenureSlider by remember(selectedProduct.id) {
                mutableFloatStateOf(selectedProduct.minTenureMonths.toFloat())
            }

            var applicantName by remember(profile?.fullName) { mutableStateOf(profile?.fullName.orEmpty()) }
            var applicantPhone by remember(profile?.phone) { mutableStateOf(profile?.phone.orEmpty()) }
            var purpose by remember { mutableStateOf("") }
            var walletMethod by remember(profile?.preferredWallet) {
                mutableStateOf(profile?.preferredWallet ?: if (config.bkashEnabled) "bkash" else "nagad")
            }
            var walletNumber by remember(profile?.walletNumber, profile?.phone) {
                mutableStateOf(profile?.walletNumber?.ifBlank { profile.phone }.orEmpty())
            }
            var formError by remember { mutableStateOf<String?>(null) }

            val principal = ((amountSlider / 500f).roundToLong() * 500L)
                .coerceIn(selectedProduct.minAmount, selectedProduct.maxAmount)
            val tenure = tenureSlider.roundToLong()
                .coerceIn(selectedProduct.minTenureMonths, selectedProduct.maxTenureMonths)
                .toInt()
            val emi = remember(principal, tenure, selectedProduct) {
                EmiCalculator.calculate(
                    principal = principal,
                    annualInterestRatePercent = selectedProduct.interestRateAnnual,
                    tenureMonths = tenure,
                    processingFeePercent = selectedProduct.processingFeePercent
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = "Select Loan Package",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(activeProducts, key = { it.id }) { product ->
                            FilterChip(
                                selected = selectedProduct.id == product.id,
                                onClick = {
                                    selectedProduct = product
                                    onClearPreselected()
                                },
                                label = { Text(product.title) }
                            )
                        }
                    }
                }

                // Live EMI Calculator Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Calculate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Live EMI Calculator",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Loan Amount", style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    formatBdt(principal),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = amountSlider,
                                onValueChange = { amountSlider = it },
                                valueRange = selectedProduct.minAmount.toFloat()..selectedProduct.maxAmount.toFloat(),
                                enabled = selectedProduct.maxAmount > selectedProduct.minAmount
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Tenure (মেয়াদ)", style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "$tenure Months",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = tenureSlider,
                                onValueChange = { tenureSlider = it },
                                valueRange = selectedProduct.minTenureMonths.toFloat()..selectedProduct.maxTenureMonths.toFloat(),
                                enabled = selectedProduct.maxTenureMonths > selectedProduct.minTenureMonths
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Monthly EMI", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatBdt(emi.monthlyEmi), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Total Payable", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatBdt(emi.totalPayable), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Interest (${selectedProduct.interestRateAnnual}%/yr)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatBdt(emi.totalInterest), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Processing Fee (${selectedProduct.processingFeePercent}%)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatBdt(emi.processingFee), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Estimated Disbursal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatBdt(emi.netDisbursal), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                // Applicant & Disbursement Form
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Applicant & Payout Details",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            OutlinedTextField(
                                value = applicantName,
                                onValueChange = { applicantName = it },
                                label = { Text("Full Name (পূর্ণ নাম)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("loan_name_input")
                            )
                            OutlinedTextField(
                                value = applicantPhone,
                                onValueChange = { applicantPhone = it },
                                label = { Text("Contact Phone (মোবাইল নম্বর)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("loan_phone_input")
                            )
                            OutlinedTextField(
                                value = purpose,
                                onValueChange = { purpose = it },
                                label = { Text("Loan Purpose (লোনের উদ্দেশ্য)") },
                                minLines = 2,
                                maxLines = 3,
                                modifier = Modifier.fillMaxWidth().testTag("loan_purpose_input")
                            )

                            Text(
                                text = "Disbursement Method (টাকা গ্রহণের মাধ্যম)",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GatewaySelectCard(
                                    label = "bKash",
                                    selected = walletMethod == "bkash",
                                    accent = BkashPink,
                                    enabled = config.bkashEnabled,
                                    onClick = { walletMethod = "bkash" },
                                    modifier = Modifier.weight(1f)
                                )
                                GatewaySelectCard(
                                    label = "Nagad",
                                    selected = walletMethod == "nagad",
                                    accent = NagadOrange,
                                    enabled = config.nagadEnabled,
                                    onClick = { walletMethod = "nagad" },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            OutlinedTextField(
                                value = walletNumber,
                                onValueChange = { walletNumber = it },
                                label = { Text("${if (walletMethod == "nagad") "Nagad" else "bKash"} Account Number") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("loan_wallet_input")
                            )

                            if (formError != null) {
                                ErrorPane(formError!!)
                            }

                            Button(
                                onClick = {
                                    when {
                                        config.maintenanceEnabled -> formError = "Applications are paused during maintenance."
                                        applicantName.trim().length < 2 -> formError = "Please enter your full name."
                                        applicantPhone.trim().length < 6 -> formError = "Please enter a valid contact phone number."
                                        purpose.trim().length < 2 -> formError = "Please describe the loan purpose."
                                        walletNumber.trim().length < 6 -> formError = "Please enter your bKash/Nagad wallet number."
                                        else -> {
                                            formError = null
                                            onSubmitLoan(
                                                LoanApplication(
                                                    applicantName = applicantName.trim(),
                                                    applicantPhone = applicantPhone.trim(),
                                                    productId = selectedProduct.id,
                                                    productTitle = selectedProduct.title,
                                                    principalAmount = principal,
                                                    interestRateAnnual = selectedProduct.interestRateAnnual,
                                                    tenureMonths = tenure.toLong(),
                                                    processingFee = emi.processingFee,
                                                    monthlyEmi = emi.monthlyEmi,
                                                    totalPayable = emi.totalPayable,
                                                    paidAmount = 0L,
                                                    remainingAmount = emi.totalPayable,
                                                    purpose = purpose.trim(),
                                                    disbursementMethod = walletMethod,
                                                    disbursementNumber = walletNumber.trim()
                                                )
                                            )
                                        }
                                    }
                                },
                                enabled = !isBusy && !config.maintenanceEnabled,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("submit_loan_button")
                            ) {
                                Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isBusy) "Submitting..." else "Submit Loan Application")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MyLoansTab(
    loansState: UiState<List<LoanApplication>>,
    isBusy: Boolean,
    onCancelLoan: (String) -> Unit,
    onPayLoan: (LoanApplication) -> Unit
) {
    when (loansState) {
        is UiState.Loading -> LoadingPane("Loading your applications...")
        is UiState.Error -> ErrorPane(loansState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val loans = loansState.data
            if (loans.isEmpty()) {
                EmptyIllustrationCard(
                    drawableRes = R.drawable.img_empty_loans,
                    title = "No loan applications yet",
                    subtitle = "Choose a package in Apply Loan to calculate your EMI and submit your first application."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(loans, key = { it.id }) { loan ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = loan.productTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatusBadge(status = loan.status)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    GatewayBadge(gateway = loan.disbursementMethod)
                                    Text(
                                        text = loan.disbursementNumber,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Principal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(formatBdt(loan.principalAmount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    }
                                    Column {
                                        Text("EMI (${loan.tenureMonths}m)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(formatBdt(loan.monthlyEmi), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Remaining", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(formatBdt(loan.remainingAmount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Purpose: ${loan.purpose}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Applied: ${formatTimestamp(loan.createdAt)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!loan.trxRef.isNullOrBlank()) {
                                    Text(
                                        text = "Disbursal Ref: ${loan.trxRef}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (!loan.adminNote.isNullOrBlank()) {
                                    Text(
                                        text = "Admin Note: ${loan.adminNote}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (loan.status == "pending") {
                                        OutlinedButton(
                                            onClick = { onCancelLoan(loan.id) },
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(Icons.Rounded.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Cancel")
                                        }
                                    }
                                    if (loan.status == "disbursed" && loan.remainingAmount > 0L) {
                                        Button(
                                            onClick = { onPayLoan(loan) },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Pay Installment")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GatewaySelectCard(
    label: String,
    selected: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            if (!enabled) {
                Spacer(modifier = Modifier.width(4.dp))
                Text("(Off)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

```

## app/src/main/java/com/example/ui/screens/PaymentsScreen.kt

```kotlin
package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppConfig
import com.example.data.model.LoanApplication
import com.example.data.model.PaymentTransaction
import com.example.data.model.UiState
import com.example.ui.components.EmptyIllustrationCard
import com.example.ui.components.ErrorPane
import com.example.ui.components.GatewayBadge
import com.example.ui.components.LoadingPane
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatBdt
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BkashPink
import com.example.ui.theme.NagadOrange

@Composable
fun PaymentsScreen(
    appConfigState: UiState<AppConfig>,
    loansState: UiState<List<LoanApplication>>,
    paymentsState: UiState<List<PaymentTransaction>>,
    preselectedLoan: LoanApplication?,
    isBusy: Boolean,
    isBkashApiConfigured: Boolean,
    isNagadApiConfigured: Boolean,
    onInitiateGateway: (loan: LoanApplication, gateway: String, amount: Long, payerPhone: String, config: AppConfig) -> Unit,
    onSubmitManualTrx: (loan: LoanApplication, gateway: String, amount: Long, senderNumber: String, trxId: String, onSuccess: () -> Unit) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(preselectedLoan) {
        if (preselectedLoan != null) selectedTab = 0
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Pay EMI") },
                modifier = Modifier.testTag("payments_tab_pay")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("History") },
                modifier = Modifier.testTag("payments_tab_history")
            )
        }

        if (selectedTab == 0) {
            MakePaymentTab(
                config = (appConfigState as? UiState.Success)?.data ?: AppConfig(),
                loansState = loansState,
                preselectedLoan = preselectedLoan,
                isBusy = isBusy,
                isBkashApiConfigured = isBkashApiConfigured,
                isNagadApiConfigured = isNagadApiConfigured,
                onInitiateGateway = onInitiateGateway,
                onSubmitManualTrx = { loan, gw, amt, sender, trx ->
                    onSubmitManualTrx(loan, gw, amt, sender, trx) { selectedTab = 1 }
                },
                onShowMessage = onShowMessage
            )
        } else {
            PaymentHistoryTab(paymentsState = paymentsState)
        }
    }
}

@Composable
private fun MakePaymentTab(
    config: AppConfig,
    loansState: UiState<List<LoanApplication>>,
    preselectedLoan: LoanApplication?,
    isBusy: Boolean,
    isBkashApiConfigured: Boolean,
    isNagadApiConfigured: Boolean,
    onInitiateGateway: (LoanApplication, String, Long, String, AppConfig) -> Unit,
    onSubmitManualTrx: (LoanApplication, String, Long, String, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    when (loansState) {
        is UiState.Loading -> LoadingPane("Loading payable loans...")
        is UiState.Error -> ErrorPane(loansState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val payableLoans = loansState.data.filter {
                (it.status == "disbursed" || it.status == "approved") && it.remainingAmount > 0L
            }
            if (payableLoans.isEmpty()) {
                EmptyIllustrationCard(
                    drawableRes = R.drawable.img_empty_loans,
                    title = "No pending repayments",
                    subtitle = "Once a loan is approved or disbursed, you can repay installments securely via bKash or Nagad here."
                )
                return
            }

            var selectedLoan by remember(payableLoans, preselectedLoan) {
                mutableStateOf(
                    payableLoans.firstOrNull { it.id == preselectedLoan?.id } ?: payableLoans.first()
                )
            }
            var selectedGateway by remember(config.bkashEnabled, config.nagadEnabled) {
                mutableStateOf(if (config.bkashEnabled) "bkash" else "nagad")
            }
            var amountText by remember(selectedLoan.id) {
                mutableStateOf(selectedLoan.monthlyEmi.coerceAtMost(selectedLoan.remainingAmount).toString())
            }
            var senderPhone by remember(selectedLoan.id) {
                mutableStateOf(selectedLoan.disbursementNumber)
            }
            var trxId by remember { mutableStateOf("") }
            var formError by remember { mutableStateOf<String?>(null) }

            val isNagad = selectedGateway == "nagad"
            val accent = if (isNagad) NagadOrange else BkashPink
            val gatewayEnabled = if (isNagad) config.nagadEnabled else config.bkashEnabled
            val merchantNumber = if (isNagad) config.nagadMerchantNumber else config.bkashMerchantNumber
            val apiConfigured = if (isNagad) isNagadApiConfigured else isBkashApiConfigured
            val gatewayMode = if (isNagad) config.nagadMode else config.bkashMode

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = "Select Loan to Repay",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(payableLoans, key = { it.id }) { loan ->
                            FilterChip(
                                selected = selectedLoan.id == loan.id,
                                onClick = { selectedLoan = loan },
                                label = { Text("${loan.productTitle} • ${formatBdt(loan.remainingAmount)}") }
                            )
                        }
                    }
                }

                // Gateway Selector Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Payment Gateway",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = accent.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = if (apiConfigured) "API • ${gatewayMode.uppercase()}" else "DIRECT MERCHANT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GatewaySelectCard(
                                    label = "bKash",
                                    selected = selectedGateway == "bkash",
                                    accent = BkashPink,
                                    enabled = config.bkashEnabled,
                                    onClick = { selectedGateway = "bkash" },
                                    modifier = Modifier.weight(1f)
                                )
                                GatewaySelectCard(
                                    label = "Nagad",
                                    selected = selectedGateway == "nagad",
                                    accent = NagadOrange,
                                    enabled = config.nagadEnabled,
                                    onClick = { selectedGateway = "nagad" },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (!gatewayEnabled) {
                                ErrorPane("${if (isNagad) "Nagad" else "bKash"} is currently disabled by Admin.")
                            } else {
                                // Live Merchant Number Display
                                Surface(
                                    color = accent.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${if (isNagad) "Nagad" else "bKash"} Merchant / Agent Number",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = merchantNumber.ifBlank { "Set in Admin Panel → Settings" },
                                                style = MaterialTheme.typography.titleMedium,
                                                color = accent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (merchantNumber.isNotBlank()) {
                                            IconButton(
                                                onClick = {
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    clipboard.setPrimaryClip(ClipData.newPlainText("Merchant Number", merchantNumber))
                                                    onShowMessage("Copied $merchantNumber")
                                                },
                                                modifier = Modifier.testTag("copy_merchant_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ContentCopy,
                                                    contentDescription = "Copy merchant number",
                                                    tint = accent
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Remaining Balance", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatBdt(selectedLoan.remainingAmount), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }

                                OutlinedTextField(
                                    value = amountText,
                                    onValueChange = { amountText = it.filter(Char::isDigit) },
                                    label = { Text("Payment Amount (৳ BDT)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("payment_amount_input")
                                )

                                OutlinedTextField(
                                    value = senderPhone,
                                    onValueChange = { senderPhone = it },
                                    label = { Text("Your ${if (isNagad) "Nagad" else "bKash"} Number") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("payment_sender_input")
                                )

                                // Option 1: Real Gateway API Checkout (when configured)
                                OutlinedButton(
                                    onClick = {
                                        val amount = amountText.toLongOrNull() ?: 0L
                                        when {
                                            amount <= 0L -> formError = "Enter a valid amount."
                                            senderPhone.trim().length < 6 -> formError = "Enter your mobile wallet number."
                                            else -> {
                                                formError = null
                                                onInitiateGateway(selectedLoan, selectedGateway, amount, senderPhone.trim(), config)
                                            }
                                        }
                                    },
                                    enabled = !isBusy,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("gateway_api_checkout_button")
                                ) {
                                    Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        if (apiConfigured) "Pay Online via ${if (isNagad) "Nagad" else "bKash"} API"
                                        else "Check ${if (isNagad) "Nagad" else "bKash"} API Gateway"
                                    )
                                }

                                HorizontalDivider()

                                Text(
                                    text = "Direct Merchant Payment Verification (TrxID)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "বিকাশ/নগদে উপরের মার্চেন্ট নম্বরে টাকা পাঠিয়ে নিচে আপনার Transaction ID (TrxID) লিখুন।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                OutlinedTextField(
                                    value = trxId,
                                    onValueChange = { trxId = it },
                                    label = { Text("${if (isNagad) "Nagad" else "bKash"} TrxID") },
                                    placeholder = { Text("e.g. BL8A92KLPQ") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("payment_trxid_input")
                                )

                                if (formError != null) {
                                    ErrorPane(formError!!)
                                }

                                Button(
                                    onClick = {
                                        val amount = amountText.toLongOrNull() ?: 0L
                                        when {
                                            amount <= 0L -> formError = "Enter a valid payment amount."
                                            amount > selectedLoan.remainingAmount -> formError = "Amount cannot exceed remaining balance (${formatBdt(selectedLoan.remainingAmount)})."
                                            senderPhone.trim().length < 6 -> formError = "Enter the sender wallet number."
                                            trxId.trim().length < 4 -> formError = "Enter a valid ${if (isNagad) "Nagad" else "bKash"} TrxID."
                                            else -> {
                                                formError = null
                                                onSubmitManualTrx(
                                                    selectedLoan,
                                                    selectedGateway,
                                                    amount,
                                                    senderPhone.trim(),
                                                    trxId.trim()
                                                )
                                            }
                                        }
                                    },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("submit_trx_payment_button")
                                ) {
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (isBusy) "Submitting..." else "Submit ${if (isNagad) "Nagad" else "bKash"} Payment")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentHistoryTab(paymentsState: UiState<List<PaymentTransaction>>) {
    when (paymentsState) {
        is UiState.Loading -> LoadingPane("Loading payment history...")
        is UiState.Error -> ErrorPane(paymentsState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val payments = paymentsState.data
            if (payments.isEmpty()) {
                EmptyIllustrationCard(
                    drawableRes = R.drawable.img_empty_loans,
                    title = "No payment transactions yet",
                    subtitle = "Your bKash and Nagad repayments and gateway receipts will appear here."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(payments, key = { it.id }) { tx ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GatewayBadge(gateway = tx.gateway)
                                    StatusBadge(status = tx.status)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = formatBdt(tx.amount),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = tx.gatewayMode.replace("_", " ").uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                if (tx.trxId.isNotBlank()) {
                                    Text("TrxID: ${tx.trxId}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                }
                                if (tx.gatewayPaymentId.isNotBlank()) {
                                    Text("Payment ID: ${tx.gatewayPaymentId}", style = MaterialTheme.typography.bodySmall)
                                }
                                Text("From: ${tx.senderNumber}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatTimestamp(tx.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (!tx.adminNote.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Note: ${tx.adminNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

```

## app/src/main/java/com/example/ui/screens/ProfileScreen.kt

```kotlin
package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppConfig
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.ErrorPane
import com.example.ui.components.LoadingPane
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatBdt
import com.example.ui.theme.BkashPink
import com.example.ui.theme.NagadOrange

@Composable
fun ProfileScreen(
    appConfigState: UiState<AppConfig>,
    profileState: UiState<UserProfile?>,
    userEmail: String,
    isAdmin: Boolean,
    isBusy: Boolean,
    onSaveProfile: (
        existing: UserProfile,
        fullName: String,
        phone: String,
        nidNumber: String,
        occupation: String,
        monthlyIncome: Long,
        address: String,
        preferredWallet: String,
        walletNumber: String,
        submitForKyc: Boolean
    ) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit
) {
    val config = (appConfigState as? UiState.Success)?.data ?: AppConfig()

    when (profileState) {
        is UiState.Loading -> LoadingPane("Loading profile...")
        is UiState.Error -> ErrorPane(profileState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val profile = profileState.data ?: UserProfile(email = userEmail)
            var fullName by remember(profile.updatedAt, profile.fullName) { mutableStateOf(profile.fullName) }
            var phone by remember(profile.updatedAt, profile.phone) { mutableStateOf(profile.phone) }
            var nid by remember(profile.updatedAt, profile.nidNumber) { mutableStateOf(profile.nidNumber) }
            var occupation by remember(profile.updatedAt, profile.occupation) { mutableStateOf(profile.occupation) }
            var income by remember(profile.updatedAt, profile.monthlyIncome) {
                mutableStateOf(if (profile.monthlyIncome > 0L) profile.monthlyIncome.toString() else "")
            }
            var address by remember(profile.updatedAt, profile.address) { mutableStateOf(profile.address) }
            var preferredWallet by remember(profile.updatedAt, profile.preferredWallet) {
                mutableStateOf(profile.preferredWallet.ifBlank { "bkash" })
            }
            var walletNumber by remember(profile.updatedAt, profile.walletNumber) { mutableStateOf(profile.walletNumber) }
            val isVerified = profile.kycStatus == "verified"

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Account Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "User avatar",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.fullName.ifBlank { userEmail.substringBefore("@") },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = userEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusBadge(status = profile.kycStatus)
                                    Text(
                                        text = "Limit: ${formatBdt(profile.creditLimit)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Admin Panel Launcher (Visible ONLY to verified admins)
                if (isAdmin) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Admin Control Panel",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Manage loans, bKash/Nagad, products & app settings",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = onOpenAdminPanel,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.onPrimary,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("open_admin_panel_button")
                                ) {
                                    Text("Open")
                                }
                            }
                        }
                    }
                }

                // KYC & Wallet Form
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "KYC & Wallet Verification",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (isVerified) {
                                Text(
                                    text = "Your identity is verified. Name & NID are locked; you may update contact/wallet details.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Full Name (as on NID)") },
                                enabled = !isVerified,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Mobile Number") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = nid,
                                onValueChange = { nid = it },
                                label = { Text("NID Number (জাতীয় পরিচয়পত্র)") },
                                enabled = !isVerified,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = occupation,
                                onValueChange = { occupation = it },
                                label = { Text("Occupation (পেশা)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = income,
                                onValueChange = { income = it.filter(Char::isDigit) },
                                label = { Text("Monthly Income (৳)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = address,
                                onValueChange = { address = it },
                                label = { Text("Present Address") },
                                maxLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("Preferred Payout Wallet", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                GatewaySelectCard(
                                    label = "bKash",
                                    selected = preferredWallet == "bkash",
                                    accent = BkashPink,
                                    enabled = true,
                                    onClick = { preferredWallet = "bkash" },
                                    modifier = Modifier.weight(1f)
                                )
                                GatewaySelectCard(
                                    label = "Nagad",
                                    selected = preferredWallet == "nagad",
                                    accent = NagadOrange,
                                    enabled = true,
                                    onClick = { preferredWallet = "nagad" },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = walletNumber,
                                onValueChange = { walletNumber = it },
                                label = { Text("Preferred Wallet Number") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = {
                                        onSaveProfile(
                                            profile, fullName, phone, nid, occupation,
                                            income.toLongOrNull() ?: 0L, address, preferredWallet, walletNumber, false
                                        )
                                    },
                                    enabled = !isBusy,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).testTag("save_profile_button")
                                ) {
                                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Save")
                                }
                                if (!isVerified) {
                                    Button(
                                        onClick = {
                                            onSaveProfile(
                                                profile, fullName, phone, nid, occupation,
                                                income.toLongOrNull() ?: 0L, address, preferredWallet, walletNumber, true
                                            )
                                        },
                                        enabled = !isBusy,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).testTag("submit_kyc_button")
                                    ) {
                                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Submit KYC")
                                    }
                                }
                            }
                        }
                    }
                }

                // Live Support Info (controlled by Admin)
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Customer Support", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (config.supportPhone.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(config.supportPhone, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            if (config.supportEmail.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(config.supportEmail, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }

                // Sign Out
                item {
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

```

## app/src/main/java/com/example/ui/screens/AdminPanelScreen.kt

```kotlin
package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppConfig
import com.example.data.model.LoanApplication
import com.example.data.model.LoanProduct
import com.example.data.model.PaymentTransaction
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.ErrorPane
import com.example.ui.components.GatewayBadge
import com.example.ui.components.LoadingPane
import com.example.ui.components.MetricPill
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatBdt
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    appConfigState: UiState<AppConfig>,
    productsState: UiState<List<LoanProduct>>,
    allLoansState: UiState<List<LoanApplication>>,
    allPaymentsState: UiState<List<PaymentTransaction>>,
    allUsersState: UiState<List<UserProfile>>,
    isBusy: Boolean,
    isBkashApiConfigured: Boolean,
    isNagadApiConfigured: Boolean,
    onClose: () -> Unit,
    onSeedDefaults: () -> Unit,
    onUpdateLoanStatus: (LoanApplication, String, String, String) -> Unit,
    onVerifyPayment: (PaymentTransaction, Boolean, String) -> Unit,
    onSaveProduct: (LoanProduct, onSuccess: () -> Unit) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpdateUser: (String, String, Long) -> Unit,
    onSaveConfig: (AppConfig) -> Unit
) {
    BackHandler(onBack = onClose)

    val tabs = listOf("Overview", "Loans", "Payments", "Products", "Users", "Settings")
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Control Panel", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onClose, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) },
                        modifier = Modifier.testTag("admin_tab_${title.lowercase()}")
                    )
                }
            }

            when (selectedTab) {
                0 -> AdminOverviewTab(
                    loans = (allLoansState as? UiState.Success)?.data.orEmpty(),
                    payments = (allPaymentsState as? UiState.Success)?.data.orEmpty(),
                    users = (allUsersState as? UiState.Success)?.data.orEmpty(),
                    products = (productsState as? UiState.Success)?.data.orEmpty(),
                    isBusy = isBusy,
                    onSeedDefaults = onSeedDefaults
                )
                1 -> AdminLoansTab(
                    loansState = allLoansState,
                    isBusy = isBusy,
                    onUpdateLoanStatus = onUpdateLoanStatus
                )
                2 -> AdminPaymentsTab(
                    paymentsState = allPaymentsState,
                    isBusy = isBusy,
                    onVerifyPayment = onVerifyPayment
                )
                3 -> AdminProductsTab(
                    productsState = productsState,
                    isBusy = isBusy,
                    onSaveProduct = onSaveProduct,
                    onDeleteProduct = onDeleteProduct
                )
                4 -> AdminUsersTab(
                    usersState = allUsersState,
                    isBusy = isBusy,
                    onUpdateUser = onUpdateUser
                )
                5 -> AdminSettingsTab(
                    appConfigState = appConfigState,
                    isBusy = isBusy,
                    isBkashApiConfigured = isBkashApiConfigured,
                    isNagadApiConfigured = isNagadApiConfigured,
                    onSaveConfig = onSaveConfig
                )
            }
        }
    }
}

@Composable
private fun AdminOverviewTab(
    loans: List<LoanApplication>,
    payments: List<PaymentTransaction>,
    users: List<UserProfile>,
    products: List<LoanProduct>,
    isBusy: Boolean,
    onSeedDefaults: () -> Unit
) {
    val totalDisbursed = loans.filter { it.status == "disbursed" || it.status == "repaid" }.sumOf { it.principalAmount }
    val totalPayable = loans.filter { it.status == "disbursed" || it.status == "repaid" }.sumOf { it.totalPayable }
    val totalRepaid = loans.sumOf { it.paidAmount }
    val pendingLoans = loans.count { it.status == "pending" }
    val pendingPayments = payments.count { it.status == "submitted" }
    val recoveryRate = if (totalPayable > 0L) (totalRepaid.toFloat() / totalPayable.toFloat()).coerceIn(0f, 1f) else 0f

    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (products.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("First-Time Setup", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Your database has no loan packages yet. Tap below to publish default App Config and 3 starter loan products live to Firestore.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(
                            onClick = onSeedDefaults,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("admin_seed_defaults_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Initialize Default Config & Products")
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricPill("Borrowers", "${users.size}", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                MetricPill("Pending Loans", "$pendingLoans", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                MetricPill("Pending Pay", "$pendingPayments", StatusError, Modifier.weight(1f))
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricPill("Total Disbursed", formatBdt(totalDisbursed), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                MetricPill("Total Repaid", formatBdt(totalRepaid), StatusSuccess, Modifier.weight(1f))
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Canvas(modifier = Modifier.size(84.dp)) {
                        val stroke = 10.dp.toPx()
                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(stroke / 2, stroke / 2),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = primaryColor,
                            startAngle = -90f,
                            sweepAngle = 360f * recoveryRate,
                            useCenter = false,
                            topLeft = Offset(stroke / 2, stroke / 2),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Spacer(modifier = Modifier.width(18.dp))
                    Column {
                        Text("Repayment Collection Rate", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${(recoveryRate * 100).toInt()}%",
                            style = MaterialTheme.typography.displaySmall,
                            color = primaryColor
                        )
                        Text(
                            text = "${products.count { it.active }} active loan packages live",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminLoansTab(
    loansState: UiState<List<LoanApplication>>,
    isBusy: Boolean,
    onUpdateLoanStatus: (LoanApplication, String, String, String) -> Unit
) {
    var filter by remember { mutableStateOf("all") }
    var activeLoanDialog by remember { mutableStateOf<Pair<LoanApplication, String>?>(null) }

    when (loansState) {
        is UiState.Loading -> LoadingPane("Loading all loans...")
        is UiState.Error -> ErrorPane(loansState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val statuses = listOf("all", "pending", "approved", "disbursed", "repaid", "rejected")
            val filtered = loansState.data.filter { filter == "all" || it.status == filter }

            Column(modifier = Modifier.fillMaxSize()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(statuses) { s ->
                        FilterChip(
                            selected = filter == s,
                            onClick = { filter = s },
                            label = { Text(s.replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            Text(
                                "No loans matching '$filter'.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { loan ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(loan.applicantName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        StatusBadge(loan.status)
                                    }
                                    Text("${loan.productTitle} • ${formatBdt(loan.principalAmount)} (${loan.tenureMonths}m)", style = MaterialTheme.typography.bodyMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        GatewayBadge(loan.disbursementMethod)
                                        Text(loan.disbursementNumber, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text("Remaining: ${formatBdt(loan.remainingAmount)} • Paid: ${formatBdt(loan.paidAmount)}", style = MaterialTheme.typography.bodySmall)
                                    Text("Purpose: ${loan.purpose}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        if (loan.status == "pending") {
                                            Button(
                                                onClick = { activeLoanDialog = loan to "approved" },
                                                enabled = !isBusy,
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Approve") }
                                            OutlinedButton(
                                                onClick = { activeLoanDialog = loan to "rejected" },
                                                enabled = !isBusy,
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Reject") }
                                        } else if (loan.status == "approved") {
                                            Button(
                                                onClick = { activeLoanDialog = loan to "disbursed" },
                                                enabled = !isBusy,
                                                modifier = Modifier.fillMaxWidth()
                                            ) { Text("Mark Disbursed (Enter TrxRef)") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activeLoanDialog?.let { (loan, targetStatus) ->
        var note by remember { mutableStateOf(loan.adminNote.orEmpty()) }
        var trxRef by remember { mutableStateOf(loan.trxRef.orEmpty()) }
        AlertDialog(
            onDismissRequest = { activeLoanDialog = null },
            title = { Text("Set Loan → ${targetStatus.uppercase()}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${loan.applicantName} • ${formatBdt(loan.principalAmount)}")
                    if (targetStatus == "disbursed") {
                        OutlinedTextField(
                            value = trxRef,
                            onValueChange = { trxRef = it },
                            label = { Text("bKash / Nagad Payout TrxRef") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Admin Note (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateLoanStatus(loan, targetStatus, note, trxRef)
                    activeLoanDialog = null
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { activeLoanDialog = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AdminPaymentsTab(
    paymentsState: UiState<List<PaymentTransaction>>,
    isBusy: Boolean,
    onVerifyPayment: (PaymentTransaction, Boolean, String) -> Unit
) {
    var verifyDialog by remember { mutableStateOf<Pair<PaymentTransaction, Boolean>?>(null) }

    when (paymentsState) {
        is UiState.Loading -> LoadingPane("Loading all payments...")
        is UiState.Error -> ErrorPane(paymentsState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val payments = paymentsState.data
            if (payments.isEmpty()) {
                Text(
                    "No bKash / Nagad payments received yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(24.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(payments, key = { it.id }) { tx ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GatewayBadge(tx.gateway)
                                    StatusBadge(tx.status)
                                }
                                Text("${tx.userName} • ${formatBdt(tx.amount)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Sender: ${tx.senderNumber}", style = MaterialTheme.typography.bodySmall)
                                if (tx.trxId.isNotBlank()) {
                                    Text("TrxID: ${tx.trxId}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }
                                Text(formatTimestamp(tx.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (tx.status == "submitted" || tx.status == "initiated") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { verifyDialog = tx to true },
                                            enabled = !isBusy,
                                            colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Verify & Credit")
                                        }
                                        OutlinedButton(
                                            onClick = { verifyDialog = tx to false },
                                            enabled = !isBusy,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Reject")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    verifyDialog?.let { (tx, approve) ->
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { verifyDialog = null },
            title = { Text(if (approve) "Verify & Credit Loan?" else "Reject Payment?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${tx.gateway.uppercase()} • ${formatBdt(tx.amount)} • TrxID: ${tx.trxId.ifBlank { "N/A" }}")
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Verification Note") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onVerifyPayment(tx, approve, note)
                    verifyDialog = null
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { verifyDialog = null }) { Text("Cancel") }
            }
        )
    }
}

```

## app/src/main/java/com/example/ui/screens/AdminManagementTabs.kt

```kotlin
package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppConfig
import com.example.data.model.LoanCategories
import com.example.data.model.LoanProduct
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.ErrorPane
import com.example.ui.components.LoadingPane
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatBdt
import com.example.ui.theme.BkashPink
import com.example.ui.theme.NagadOrange

@Composable
fun AdminProductsTab(
    productsState: UiState<List<LoanProduct>>,
    isBusy: Boolean,
    onSaveProduct: (LoanProduct, onSuccess: () -> Unit) -> Unit,
    onDeleteProduct: (String) -> Unit
) {
    var editingProduct by remember { mutableStateOf<LoanProduct?>(null) }

    when (productsState) {
        is UiState.Loading -> LoadingPane("Loading products...")
        is UiState.Error -> ErrorPane(productsState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val products = productsState.data
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Button(
                        onClick = { editingProduct = LoanProduct() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_add_product_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Create New Loan Package")
                    }
                }
                items(products, key = { it.id }) { product ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(product.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${formatBdt(product.minAmount)}–${formatBdt(product.maxAmount)} • ${product.interestRateAnnual}%/yr • ${product.minTenureMonths}-${product.maxTenureMonths}m",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusBadge(if (product.active) "verified" else "rejected")
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(onClick = { editingProduct = product }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit product")
                                }
                                IconButton(onClick = { onDeleteProduct(product.id) }, enabled = !isBusy) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete product", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingProduct?.let { product ->
        var title by remember { mutableStateOf(product.title) }
        var desc by remember { mutableStateOf(product.description) }
        var minAmt by remember { mutableStateOf(product.minAmount.toString()) }
        var maxAmt by remember { mutableStateOf(product.maxAmount.toString()) }
        var rate by remember { mutableStateOf(product.interestRateAnnual.toString()) }
        var fee by remember { mutableStateOf(product.processingFeePercent.toString()) }
        var minT by remember { mutableStateOf(product.minTenureMonths.toString()) }
        var maxT by remember { mutableStateOf(product.maxTenureMonths.toString()) }
        var category by remember { mutableStateOf(product.category) }
        var active by remember { mutableStateOf(product.active) }
        var sortOrder by remember { mutableStateOf(product.sortOrder.toString()) }

        AlertDialog(
            onDismissRequest = { editingProduct = null },
            title = { Text(if (product.id.isBlank()) "New Loan Package" else "Edit Loan Package") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, maxLines = 2)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minAmt,
                            onValueChange = { minAmt = it.filter(Char::isDigit) },
                            label = { Text("Min ৳") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = maxAmt,
                            onValueChange = { maxAmt = it.filter(Char::isDigit) },
                            label = { Text("Max ৳") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = rate,
                            onValueChange = { rate = it },
                            label = { Text("APR %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = fee,
                            onValueChange = { fee = it },
                            label = { Text("Fee %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minT,
                            onValueChange = { minT = it.filter(Char::isDigit) },
                            label = { Text("Min Mo") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = maxT,
                            onValueChange = { maxT = it.filter(Char::isDigit) },
                            label = { Text("Max Mo") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = sortOrder,
                        onValueChange = { sortOrder = it.filter(Char::isDigit) },
                        label = { Text("Sort Order") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LoanCategories.all.take(2).forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LoanCategories.all.drop(2).forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Active & Visible to Borrowers")
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val saved = product.copy(
                        title = title.trim().ifBlank { "Loan Package" },
                        description = desc.trim(),
                        minAmount = minAmt.toLongOrNull() ?: 5000L,
                        maxAmount = maxAmt.toLongOrNull() ?: 50000L,
                        interestRateAnnual = rate.toDoubleOrNull() ?: 12.0,
                        processingFeePercent = fee.toDoubleOrNull() ?: 1.5,
                        minTenureMonths = minT.toLongOrNull() ?: 3L,
                        maxTenureMonths = maxT.toLongOrNull() ?: 12L,
                        category = category,
                        active = active,
                        sortOrder = sortOrder.toLongOrNull() ?: 1L
                    )
                    onSaveProduct(saved) { editingProduct = null }
                }) { Text("Save Live") }
            },
            dismissButton = { TextButton(onClick = { editingProduct = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminUsersTab(
    usersState: UiState<List<UserProfile>>,
    isBusy: Boolean,
    onUpdateUser: (String, String, Long) -> Unit
) {
    var editingUser by remember { mutableStateOf<UserProfile?>(null) }

    when (usersState) {
        is UiState.Loading -> LoadingPane("Loading borrowers...")
        is UiState.Error -> ErrorPane(usersState.message, modifier = Modifier.padding(16.dp))
        is UiState.Success -> {
            val users = usersState.data
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(users, key = { it.userId.ifBlank { it.id } }) { user ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(user.fullName.ifBlank { user.email }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                StatusBadge(user.kycStatus)
                            }
                            Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("NID: ${user.nidNumber.ifBlank { "—" }} • Phone: ${user.phone.ifBlank { "—" }}", style = MaterialTheme.typography.bodySmall)
                            Text("Limit: ${formatBdt(user.creditLimit)} • Borrowed: ${formatBdt(user.totalBorrowed)} • Repaid: ${formatBdt(user.totalRepaid)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Button(
                                onClick = { editingUser = user },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Manage KYC & Credit Limit") }
                        }
                    }
                }
            }
        }
    }

    editingUser?.let { user ->
        var kyc by remember { mutableStateOf(user.kycStatus) }
        var limit by remember { mutableStateOf(user.creditLimit.toString()) }
        AlertDialog(
            onDismissRequest = { editingUser = null },
            title = { Text("Manage ${user.fullName.ifBlank { "Borrower" }}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("pending", "verified", "rejected").forEach { st ->
                            FilterChip(selected = kyc == st, onClick = { kyc = st }, label = { Text(st) })
                        }
                    }
                    OutlinedTextField(
                        value = limit,
                        onValueChange = { limit = it.filter(Char::isDigit) },
                        label = { Text("Approved Credit Limit (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateUser(user.userId.ifBlank { user.id }, kyc, limit.toLongOrNull() ?: 0L)
                    editingUser = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingUser = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminSettingsTab(
    appConfigState: UiState<AppConfig>,
    isBusy: Boolean,
    isBkashApiConfigured: Boolean,
    isNagadApiConfigured: Boolean,
    onSaveConfig: (AppConfig) -> Unit
) {
    val config = (appConfigState as? UiState.Success)?.data ?: AppConfig()
    var appName by remember(config.updatedAt, config.appName) { mutableStateOf(config.appName) }
    var tagline by remember(config.updatedAt, config.tagline) { mutableStateOf(config.tagline) }
    var notice by remember(config.updatedAt, config.noticeBanner) { mutableStateOf(config.noticeBanner) }
    var maintenance by remember(config.updatedAt, config.maintenanceEnabled) { mutableStateOf(config.maintenanceEnabled) }
    var supportPhone by remember(config.updatedAt, config.supportPhone) { mutableStateOf(config.supportPhone) }
    var supportEmail by remember(config.updatedAt, config.supportEmail) { mutableStateOf(config.supportEmail) }
    var processingFee by remember(config.updatedAt, config.processingFeePercent) { mutableStateOf(config.processingFeePercent.toString()) }
    var lateFee by remember(config.updatedAt, config.lateFeePercent) { mutableStateOf(config.lateFeePercent.toString()) }

    var bkashEnabled by remember(config.updatedAt, config.bkashEnabled) { mutableStateOf(config.bkashEnabled) }
    var bkashNumber by remember(config.updatedAt, config.bkashMerchantNumber) { mutableStateOf(config.bkashMerchantNumber) }
    var bkashMode by remember(config.updatedAt, config.bkashMode) { mutableStateOf(config.bkashMode) }
    var bkashProxyUrl by remember(config.updatedAt, config.bkashCallbackBaseUrl) { mutableStateOf(config.bkashCallbackBaseUrl) }

    var nagadEnabled by remember(config.updatedAt, config.nagadEnabled) { mutableStateOf(config.nagadEnabled) }
    var nagadNumber by remember(config.updatedAt, config.nagadMerchantNumber) { mutableStateOf(config.nagadMerchantNumber) }
    var nagadMode by remember(config.updatedAt, config.nagadMode) { mutableStateOf(config.nagadMode) }
    var nagadProxyUrl by remember(config.updatedAt, config.nagadCallbackBaseUrl) { mutableStateOf(config.nagadCallbackBaseUrl) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("App Branding & Global Rules", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = appName, onValueChange = { appName = it }, label = { Text("App Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Tagline") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notice, onValueChange = { notice = it }, label = { Text("Home Notice Banner") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = supportPhone, onValueChange = { supportPhone = it }, label = { Text("Support Phone") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = supportEmail, onValueChange = { supportEmail = it }, label = { Text("Support Email") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = processingFee,
                            onValueChange = { processingFee = it },
                            label = { Text("Default Fee %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = lateFee,
                            onValueChange = { lateFee = it },
                            label = { Text("Late Fee %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Maintenance Mode (Pause new loans)")
                        Switch(checked = maintenance, onCheckedChange = { maintenance = it })
                    }
                }
            }
        }

        // bKash Gateway Controls
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("bKash Gateway Settings", style = MaterialTheme.typography.titleMedium, color = BkashPink, fontWeight = FontWeight.Bold)
                            Text(
                                if (isBkashApiConfigured) "API Credentials Ready" else "Direct Merchant TrxID Mode",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = bkashEnabled, onCheckedChange = { bkashEnabled = it })
                    }
                    OutlinedTextField(
                        value = bkashNumber,
                        onValueChange = { bkashNumber = it },
                        label = { Text("bKash Merchant / Agent Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = bkashMode == "sandbox", onClick = { bkashMode = "sandbox" }, label = { Text("Sandbox") })
                        FilterChip(selected = bkashMode == "live", onClick = { bkashMode = "live" }, label = { Text("Live") })
                    }
                    OutlinedTextField(
                        value = bkashProxyUrl,
                        onValueChange = { bkashProxyUrl = it },
                        label = { Text("Optional HTTPS Backend Proxy URL") },
                        placeholder = { Text("https://your-server.example/api/") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Nagad Gateway Controls
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Nagad Gateway Settings", style = MaterialTheme.typography.titleMedium, color = NagadOrange, fontWeight = FontWeight.Bold)
                            Text(
                                if (isNagadApiConfigured) "Proxy/API Ready" else "Direct Merchant TrxID Mode",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = nagadEnabled, onCheckedChange = { nagadEnabled = it })
                    }
                    OutlinedTextField(
                        value = nagadNumber,
                        onValueChange = { nagadNumber = it },
                        label = { Text("Nagad Merchant / Agent Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = nagadMode == "sandbox", onClick = { nagadMode = "sandbox" }, label = { Text("Sandbox") })
                        FilterChip(selected = nagadMode == "live", onClick = { nagadMode = "live" }, label = { Text("Live") })
                    }
                    OutlinedTextField(
                        value = nagadProxyUrl,
                        onValueChange = { nagadProxyUrl = it },
                        label = { Text("Optional HTTPS Backend Proxy URL") },
                        placeholder = { Text("https://your-server.example/api/") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    onSaveConfig(
                        config.copy(
                            appName = appName,
                            tagline = tagline,
                            noticeBanner = notice,
                            maintenanceEnabled = maintenance,
                            supportPhone = supportPhone,
                            supportEmail = supportEmail,
                            processingFeePercent = processingFee.toDoubleOrNull() ?: 1.5,
                            lateFeePercent = lateFee.toDoubleOrNull() ?: 2.0,
                            bkashEnabled = bkashEnabled,
                            bkashMerchantNumber = bkashNumber,
                            bkashMode = bkashMode,
                            bkashCallbackBaseUrl = bkashProxyUrl,
                            nagadEnabled = nagadEnabled,
                            nagadMerchantNumber = nagadNumber,
                            nagadMode = nagadMode,
                            nagadCallbackBaseUrl = nagadProxyUrl
                        )
                    )
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("admin_save_settings_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isBusy) "Saving..." else "Save All Settings Live")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

```

## app/src/main/java/com/example/MainActivity.kt

```kotlin
package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RequestQuote
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.auth.signOutUser
import com.example.data.remote.PaymentGatewayService
import com.example.data.repository.LoanRepository
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoansScreen
import com.example.ui.screens.PaymentsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.ShohojLoanTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.UIEvent
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private data class NavDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val mainDestinations = listOf(
    NavDestination("Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination("Loans", Icons.Rounded.RequestQuote, Icons.Outlined.RequestQuote, "nav_loans"),
    NavDestination("Pay", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_pay"),
    NavDestination("Profile", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShohojLoanTheme {
                AppContent()
            }
        }
    }
}

@Composable
private fun AppContent() {
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedAppShell(user = user)
        }
    }
}

@Composable
private fun AuthenticatedAppShell(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: MainViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    repository = LoanRepository(db),
                    gatewayService = PaymentGatewayService(),
                    currentUserId = user.uid,
                    userDisplayName = user.displayName.orEmpty(),
                    userEmail = user.email.orEmpty(),
                    isEmailVerified = user.isEmailVerified
                )
            }
        }
    )

    val appConfigState by viewModel.appConfig.collectAsStateWithLifecycle()
    val productsState by viewModel.loanProducts.collectAsStateWithLifecycle()
    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val myLoansState by viewModel.myLoans.collectAsStateWithLifecycle()
    val myPaymentsState by viewModel.myPayments.collectAsStateWithLifecycle()
    val adminLoansState by viewModel.adminAllLoans.collectAsStateWithLifecycle()
    val adminPaymentsState by viewModel.adminAllPayments.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminAllUsers.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val adminPanelOpen by viewModel.adminPanelOpen.collectAsStateWithLifecycle()
    val preselectedProduct by viewModel.selectedProductForApply.collectAsStateWithLifecycle()
    val preselectedLoan by viewModel.selectedLoanForPayment.collectAsStateWithLifecycle()

    var currentTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UIEvent.Message -> {
                    snackbarHostState.showSnackbar(event.text)
                }
                is UIEvent.OpenCheckoutUrl -> {
                    if (event.url.startsWith("https://")) {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(event.url))
                            context.startActivity(intent)
                            snackbarHostState.showSnackbar("Opened ${event.gateway.uppercase()} checkout.")
                        } catch (_: Exception) {
                            snackbarHostState.showSnackbar("Could not open browser for checkout.")
                        }
                    } else {
                        snackbarHostState.showSnackbar("Blocked non-HTTPS checkout URL.")
                    }
                }
            }
        }
    }

    val currentConfig = (appConfigState as? com.example.data.model.UiState.Success)?.data
        ?: com.example.data.model.AppConfig()
    val bkashApiConfigured = viewModel.isBkashApiConfigured(currentConfig)
    val nagadApiConfigured = viewModel.isNagadApiConfigured(currentConfig)

    if (adminPanelOpen && isAdmin) {
        AdminPanelScreen(
            appConfigState = appConfigState,
            productsState = productsState,
            allLoansState = adminLoansState,
            allPaymentsState = adminPaymentsState,
            allUsersState = adminUsersState,
            isBusy = isBusy,
            isBkashApiConfigured = bkashApiConfigured,
            isNagadApiConfigured = nagadApiConfigured,
            onClose = { viewModel.setAdminPanelOpen(false) },
            onSeedDefaults = { viewModel.seedInitialCatalog() },
            onUpdateLoanStatus = { loan, status, note, ref ->
                viewModel.updateLoanStatus(loan, status, note, ref)
            },
            onVerifyPayment = { tx, approve, note ->
                viewModel.verifyPayment(tx, approve, note)
            },
            onSaveProduct = { prod, onDone ->
                viewModel.saveLoanProduct(prod, onDone)
            },
            onDeleteProduct = { id ->
                viewModel.deleteLoanProduct(id)
            },
            onUpdateUser = { uid, kyc, limit ->
                viewModel.updateUserKycAndLimit(uid, kyc, limit)
            },
            onSaveConfig = { cfg ->
                viewModel.saveAppConfig(cfg)
            }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        mainDestinations.forEachIndexed { index, dest ->
                            NavigationBarItem(
                                selected = currentTab == index,
                                onClick = { currentTab = index },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == index) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        mainDestinations.forEachIndexed { index, dest ->
                            NavigationRailItem(
                                selected = currentTab == index,
                                onClick = { currentTab = index },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == index) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentTab) {
                        0 -> HomeScreen(
                            appConfigState = appConfigState,
                            productsState = productsState,
                            profileState = profileState,
                            loansState = myLoansState,
                            isAdmin = isAdmin,
                            onApplyProduct = { product ->
                                viewModel.selectProductForApply(product)
                                currentTab = 1
                            },
                            onGoToLoans = { currentTab = 1 },
                            onPayLoan = { loan ->
                                viewModel.selectLoanForPayment(loan)
                                currentTab = 2
                            },
                            onGoToProfile = { currentTab = 3 },
                            onOpenAdminPanel = { viewModel.setAdminPanelOpen(true) }
                        )
                        1 -> LoansScreen(
                            appConfigState = appConfigState,
                            productsState = productsState,
                            profileState = profileState,
                            loansState = myLoansState,
                            preselectedProduct = preselectedProduct,
                            isBusy = isBusy,
                            onClearPreselected = { viewModel.selectProductForApply(null) },
                            onSubmitLoan = { loan, onDone ->
                                viewModel.applyForLoan(loan, onDone)
                            },
                            onCancelLoan = { loanId ->
                                viewModel.cancelLoan(loanId)
                            },
                            onPayLoan = { loan ->
                                viewModel.selectLoanForPayment(loan)
                                currentTab = 2
                            }
                        )
                        2 -> PaymentsScreen(
                            appConfigState = appConfigState,
                            loansState = myLoansState,
                            paymentsState = myPaymentsState,
                            preselectedLoan = preselectedLoan,
                            isBusy = isBusy,
                            isBkashApiConfigured = bkashApiConfigured,
                            isNagadApiConfigured = nagadApiConfigured,
                            onInitiateGateway = { loan, gateway, amount, phone, cfg ->
                                viewModel.initiateGatewayCheckout(loan, gateway, amount, phone, cfg)
                            },
                            onSubmitManualTrx = { loan, gateway, amount, sender, trx, onDone ->
                                viewModel.submitManualTrxPayment(loan, gateway, amount, sender, trx, "repayment", onDone)
                            },
                            onShowMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                        3 -> ProfileScreen(
                            appConfigState = appConfigState,
                            profileState = profileState,
                            userEmail = user.email.orEmpty(),
                            isAdmin = isAdmin,
                            isBusy = isBusy,
                            onSaveProfile = { existing, name, phone, nid, occ, inc, addr, pref, wallet, submit ->
                                viewModel.saveProfile(existing, name, phone, nid, occ, inc, addr, pref, wallet, submit)
                            },
                            onOpenAdminPanel = { viewModel.setAdminPanelOpen(true) },
                            onSignOut = {
                                signOutUser(credentialManager, scope)
                            }
                        )
                    }
                }
            }
        }
    }
}

```
