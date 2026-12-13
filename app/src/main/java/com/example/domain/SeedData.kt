package com.example.domain

/**
 * Realistic seeded hospital procedures (6) and demo patient profiles (5)
 * showcasing personalized pre-appointment guidance.
 */
object SeedData {

    private const val HOUR_MS = 3_600_000L

    fun defaultLabTests(userId: String = "demo"): List<LabTestDefinition> = listOf(
        LabTestDefinition(
            id = "FBS",
            userId = userId,
            testCode = "FBS",
            displayName = "Fasting Blood Sugar (FBS)",
            aliases = listOf("FBS", "Fasting Blood Sugar", "Fasting Blood Glucose", "Fasting Glucose"),
            fastingPolicy = FastingPolicy.REQUIRED.name,
            // TODO: confirm with DSU lab lead
            fastingHours = 8,
            waterAllowed = true,
            collectionWindow = CollectionWindow.ANYTIME.name,
            wakeToDrawMinHours = 0,
            wakeToDrawMaxHours = 0,
            requiresClinicalIndication = false,
            patientNote = "Empty stomach required before blood draw. Plain water is allowed; avoid tea, coffee, milk, or juice."
        ),
        LabTestDefinition(
            id = "GRBS",
            userId = userId,
            testCode = "GRBS",
            displayName = "General Random Blood Sugar (GRBS)",
            aliases = listOf("GRBS", "RBS", "Random Blood Sugar"),
            fastingPolicy = FastingPolicy.NOT_REQUIRED.name,
            fastingHours = 0,
            waterAllowed = true,
            collectionWindow = CollectionWindow.ANYTIME.name,
            wakeToDrawMinHours = 0,
            wakeToDrawMaxHours = 0,
            requiresClinicalIndication = false,
            patientNote = "Can be done after food at any time of day."
        ),
        LabTestDefinition(
            id = "PPBS",
            userId = userId,
            testCode = "PPBS",
            displayName = "Post-Prandial Blood Sugar (PPBS)",
            aliases = listOf("PPBS", "Postprandial Blood Sugar", "Post-Meal Blood Sugar"),
            fastingPolicy = FastingPolicy.NOT_REQUIRED.name,
            fastingHours = 0,
            waterAllowed = true,
            collectionWindow = CollectionWindow.ANYTIME.name,
            wakeToDrawMinHours = 0,
            wakeToDrawMaxHours = 0,
            requiresClinicalIndication = false,
            patientNote = "Done after food (typically 2 hours after starting your regular meal). No fasting needed."
        ),
        LabTestDefinition(
            id = "HbA1c",
            userId = userId,
            testCode = "HbA1c",
            displayName = "HbA1c (Glycated Hemoglobin)",
            aliases = listOf("HbA1c", "A1C", "Glycosylated Hemoglobin", "3-Month Sugar"),
            fastingPolicy = FastingPolicy.NOT_REQUIRED.name,
            fastingHours = 0,
            waterAllowed = true,
            collectionWindow = CollectionWindow.ANYTIME.name,
            wakeToDrawMinHours = 0,
            wakeToDrawMaxHours = 0,
            requiresClinicalIndication = false,
            patientNote = "Can be done after food; reflects average blood sugar over the past 2–3 months."
        ),
        LabTestDefinition(
            id = "CBC",
            userId = userId,
            testCode = "CBC",
            displayName = "Complete Blood Count (CBC)",
            aliases = listOf("CBC", "Complete Blood Count", "Hemogram", "CBP"),
            fastingPolicy = FastingPolicy.NOT_REQUIRED.name,
            fastingHours = 0,
            waterAllowed = true,
            collectionWindow = CollectionWindow.ANYTIME.name,
            wakeToDrawMinHours = 0,
            wakeToDrawMaxHours = 0,
            requiresClinicalIndication = false,
            patientNote = "Routine blood test with no special fasting or timing conditions."
        ),
        LabTestDefinition(
            id = "THYROID_PROFILE",
            userId = userId,
            testCode = "THYROID_PROFILE",
            displayName = "Thyroid Profile (TSH, T3, T4)",
            aliases = listOf("THYROID_PROFILE", "Thyroid Panel", "TSH", "TFT", "Thyroid Function Test"),
            fastingPolicy = FastingPolicy.PATIENT_DEPENDENT.name,
            fastingHours = 0,
            waterAllowed = true,
            collectionWindow = CollectionWindow.MORNING_AFTER_WAKE.name,
            wakeToDrawMinHours = 1,
            wakeToDrawMaxHours = 2,
            requiresClinicalIndication = false,
            patientNote = "Whether to eat before or after depends on your personal health and thyroid medicine — please confirm with your doctor or lab."
        ),
        LabTestDefinition(
            id = "LFT",
            userId = userId,
            testCode = "LFT",
            displayName = "Liver Function Test (LFT)",
            aliases = listOf("LFT", "Liver Function Test", "Hepatic Panel"),
            fastingPolicy = FastingPolicy.NOT_REQUIRED.name,
            fastingHours = 0,
            waterAllowed = true,
            collectionWindow = CollectionWindow.ANYTIME.name,
            wakeToDrawMinHours = 0,
            wakeToDrawMaxHours = 0,
            requiresClinicalIndication = true,
            patientNote = "Routine blood draw with no special fasting; bring your doctor's clinical indication for ordering this test."
        ),
        LabTestDefinition(
            id = "KFT",
            userId = userId,
            testCode = "KFT",
            displayName = "Kidney Function Test (KFT)",
            aliases = listOf("KFT", "RFT", "Renal Function Test", "Kidney Function Test"),
            fastingPolicy = FastingPolicy.NOT_REQUIRED.name,
            fastingHours = 0,
            waterAllowed = true,
            collectionWindow = CollectionWindow.ANYTIME.name,
            wakeToDrawMinHours = 0,
            wakeToDrawMaxHours = 0,
            requiresClinicalIndication = true,
            patientNote = "Routine blood draw with no special fasting; bring your doctor's clinical indication for ordering this test."
        ),
        LabTestDefinition(
            id = "LIPID_PROFILE",
            userId = userId,
            testCode = "LIPID_PROFILE",
            displayName = "Lipid Profile (Cholesterol)",
            aliases = listOf("LIPID_PROFILE", "Lipid Panel", "Cholesterol", "Fasting Lipid Profile"),
            fastingPolicy = FastingPolicy.REQUIRED.name,
            // TODO: confirm with DSU lab lead
            fastingHours = 10,
            waterAllowed = true,
            collectionWindow = CollectionWindow.ANYTIME.name,
            wakeToDrawMinHours = 0,
            wakeToDrawMaxHours = 0,
            requiresClinicalIndication = false,
            patientNote = "Avoid alcohol and heavy fatty meals the evening before. Plain water is allowed."
        ),
        LabTestDefinition(
            id = "OGTT",
            userId = userId,
            testCode = "OGTT",
            displayName = "Oral Glucose Tolerance Test (OGTT)",
            aliases = listOf("OGTT", "GTT", "Glucose Tolerance Test"),
            fastingPolicy = FastingPolicy.REQUIRED.name,
            // TODO: confirm with DSU lab lead
            fastingHours = 8,
            waterAllowed = true,
            collectionWindow = CollectionWindow.ANYTIME.name,
            wakeToDrawMinHours = 0,
            wakeToDrawMaxHours = 0,
            requiresClinicalIndication = false,
            patientNote = "You will drink a glucose solution at the lab; stay about 2 hours; no eating, smoking or exercise in between."
        ),
        LabTestDefinition(
            id = "IRON_STUDIES",
            userId = userId,
            testCode = "IRON_STUDIES",
            displayName = "Iron Studies (Serum Iron, TIBC, Ferritin)",
            aliases = listOf("IRON_STUDIES", "Iron Profile", "Serum Iron", "TIBC", "Ferritin"),
            fastingPolicy = FastingPolicy.REQUIRED.name,
            // TODO: confirm with DSU lab lead
            fastingHours = 8,
            waterAllowed = true,
            collectionWindow = CollectionWindow.MORNING_AFTER_WAKE.name,
            wakeToDrawMinHours = 1,
            wakeToDrawMaxHours = 3,
            requiresClinicalIndication = false,
            patientNote = "No iron tablets for 24h before unless the doctor says otherwise."
        ),
        LabTestDefinition(
            id = "VIT_D",
            userId = userId,
            testCode = "VIT_D",
            displayName = "Vitamin D (25-OH)",
            aliases = listOf("VIT_D", "Vitamin D", "25-OH Vitamin D", "25-Hydroxy Vitamin D"),
            fastingPolicy = FastingPolicy.NOT_REQUIRED.name,
            fastingHours = 0,
            waterAllowed = true,
            collectionWindow = CollectionWindow.ANYTIME.name,
            wakeToDrawMinHours = 0,
            wakeToDrawMaxHours = 0,
            requiresClinicalIndication = false,
            patientNote = "Routine blood test; can be done at any time without fasting."
        ),
        LabTestDefinition(
            id = "VIT_B12",
            userId = userId,
            testCode = "VIT_B12",
            displayName = "Vitamin B12",
            aliases = listOf("VIT_B12", "B12", "Cobalamin", "Serum Vitamin B12"),
            fastingPolicy = FastingPolicy.PATIENT_DEPENDENT.name,
            fastingHours = 0,
            waterAllowed = true,
            collectionWindow = CollectionWindow.ANYTIME.name,
            wakeToDrawMinHours = 0,
            wakeToDrawMaxHours = 0,
            requiresClinicalIndication = false,
            patientNote = "Some labs prefer an empty stomach; confirm with doctor or DSU lab."
        ),
        LabTestDefinition(
            id = "URINE_ROUTINE",
            userId = userId,
            testCode = "URINE_ROUTINE",
            displayName = "Urine Routine and Microscopy",
            aliases = listOf("URINE_ROUTINE", "Urine R/M", "Urinalysis", "CUE"),
            fastingPolicy = FastingPolicy.NOT_REQUIRED.name,
            fastingHours = 0,
            waterAllowed = true,
            collectionWindow = CollectionWindow.ANYTIME.name,
            wakeToDrawMinHours = 0,
            wakeToDrawMaxHours = 0,
            requiresClinicalIndication = false,
            patientNote = "First morning mid-stream sample in the sterile container from the lab."
        ),
        LabTestDefinition(
            id = "ESR",
            userId = userId,
            testCode = "ESR",
            displayName = "ESR",
            aliases = listOf("ESR", "Erythrocyte Sedimentation Rate", "Sed Rate"),
            fastingPolicy = FastingPolicy.NOT_REQUIRED.name,
            fastingHours = 0,
            waterAllowed = true,
            collectionWindow = CollectionWindow.ANYTIME.name,
            wakeToDrawMinHours = 0,
            wakeToDrawMaxHours = 0,
            requiresClinicalIndication = false,
            patientNote = "Routine blood test with no special fasting or timing conditions."
        ),
        LabTestDefinition(
            id = "PT_INR",
            userId = userId,
            testCode = "PT_INR",
            displayName = "PT / INR (Clotting Test)",
            aliases = listOf("PT_INR", "PT/INR", "Prothrombin Time", "INR", "Coagulation Test"),
            fastingPolicy = FastingPolicy.NOT_REQUIRED.name,
            fastingHours = 0,
            waterAllowed = true,
            collectionWindow = CollectionWindow.ANYTIME.name,
            wakeToDrawMinHours = 0,
            wakeToDrawMaxHours = 0,
            requiresClinicalIndication = false,
            patientNote = "Tell the lab if on Warfarin; never stop the medicine on your own."
        ),
        LabTestDefinition(
            id = "ELECTROLYTES",
            userId = userId,
            testCode = "ELECTROLYTES",
            displayName = "Serum Electrolytes (Na, K, Cl)",
            aliases = listOf("ELECTROLYTES", "Serum Electrolytes", "Sodium Potassium Chloride", "Na K Cl"),
            fastingPolicy = FastingPolicy.NOT_REQUIRED.name,
            fastingHours = 0,
            waterAllowed = true,
            collectionWindow = CollectionWindow.ANYTIME.name,
            wakeToDrawMinHours = 0,
            wakeToDrawMaxHours = 0,
            requiresClinicalIndication = false,
            patientNote = "Tell the lab if on diuretics."
        ),
        LabTestDefinition(
            id = "CREATININE",
            userId = userId,
            testCode = "CREATININE",
            displayName = "Serum Creatinine",
            aliases = listOf("CREATININE", "S. Creatinine", "Creatinine"),
            fastingPolicy = FastingPolicy.NOT_REQUIRED.name,
            fastingHours = 0,
            waterAllowed = true,
            collectionWindow = CollectionWindow.ANYTIME.name,
            wakeToDrawMinHours = 0,
            wakeToDrawMaxHours = 0,
            requiresClinicalIndication = false,
            patientNote = "Avoid heavy exercise the morning of the test."
        )
    )

    /**
     * Pure helper returning only seed lab tests whose document IDs (testCode) are not yet
     * present in [existingIds], so admin-edited tests are never overwritten during seeding.
     */
    fun missingLabTests(
        existingIds: Set<String>,
        seedTests: List<LabTestDefinition> = defaultLabTests()
    ): List<LabTestDefinition> {
        val normalizedExisting = existingIds.map { it.trim() }.toSet()
        return seedTests.filter { test ->
            val docId = test.testCode.trim()
            docId.isNotEmpty() && docId !in normalizedExisting
        }
    }

    fun defaultProcedureRules(userId: String = "demo"): List<ProcedureRule> = listOf(
        ProcedureRule(
            id = "endoscopy",
            userId = userId,
            procedureCode = "endoscopy",
            procedureName = "Upper GI Endoscopy",
            department = "Gastroenterology",
            fastingNoFoodHours = 8,
            fastingWaterUntilHours = 2,
            fastingNote = "Do not chew gum or tobacco during fasting.",
            requiredLabs = listOf(
                LabRequirement(
                    labName = "Complete Blood Count (CBC)",
                    deadlineDaysBefore = 5,
                    conditionFilter = "ALL",
                    details = "Required within 5 days before sedation.",
                    testCode = "CBC"
                ).toMap(),
                LabRequirement(
                    labName = "Fasting Blood Sugar (FBS)",
                    deadlineDaysBefore = 3,
                    conditionFilter = "Diabetes",
                    details = "Recent fasting blood sugar helps adjust fasting sedation safely.",
                    testCode = "FBS"
                ).toMap(),
                LabRequirement(
                    labName = "HbA1c (Glycated Hemoglobin)",
                    deadlineDaysBefore = 3,
                    conditionFilter = "Diabetes",
                    details = "Recent 3-month glucose control check prior to sedation.",
                    testCode = "HbA1c"
                ).toMap()
            ),
            medicationRules = listOf(
                MedicationRule(
                    triggerMedOrCondition = "Insulin",
                    actionSummary = "Hold rapid-acting morning insulin and confirm basal dose reduction on fasting day",
                    daysBefore = 0,
                    highRisk = true
                ).toMap(),
                MedicationRule(
                    triggerMedOrCondition = "Metformin",
                    actionSummary = "Hold morning dose on the day of fasting procedure",
                    daysBefore = 0,
                    highRisk = false
                ).toMap(),
                MedicationRule(
                    triggerMedOrCondition = "Warfarin",
                    actionSummary = "Review anticoagulation hold 5 days before endoscopy biopsy",
                    daysBefore = 5,
                    highRisk = true
                ).toMap(),
                MedicationRule(
                    triggerMedOrCondition = "BP Meds",
                    actionSummary = "Take regular morning BP pill with a tiny sip of water 2h prior",
                    daysBefore = 0,
                    highRisk = false
                ).toMap()
            ),
            requiredDocuments = listOf(
                "Government Photo ID",
                "Health Insurance Card",
                "Previous GI / Prescription Reports",
                "Signed Sedation Consent Form"
            ),
            logistics = listOf(
                "Remove all jewelry, dentures, and nail polish",
                "Wear loose, short-sleeved comfortable clothing"
            ),
            arriveEarlyMinutes = 30,
            escortRequired = true
        ),
        ProcedureRule(
            id = "mri_contrast",
            userId = userId,
            procedureCode = "mri_contrast",
            procedureName = "MRI with IV Contrast",
            department = "Radiology & Imaging",
            fastingNoFoodHours = 4,
            fastingWaterUntilHours = 1,
            fastingNote = "Light meal allowed up to 4 hours prior; stay hydrated earlier in the day.",
            requiredLabs = listOf(
                LabRequirement(
                    labName = "Serum Creatinine & eGFR",
                    deadlineDaysBefore = 7,
                    conditionFilter = "Kidney Disease",
                    details = "Mandatory kidney function check within 7 days before gadolinium contrast."
                ).toMap()
            ),
            medicationRules = listOf(
                MedicationRule(
                    triggerMedOrCondition = "Metformin",
                    actionSummary = "Discuss holding Metformin on scan day and 48h after contrast if eGFR is reduced",
                    daysBefore = 1,
                    highRisk = true
                ).toMap(),
                MedicationRule(
                    triggerMedOrCondition = "Kidney Disease",
                    actionSummary = "Confirm contrast safety & pre-scan hydration plan with nephrologist/radiologist",
                    daysBefore = 2,
                    highRisk = true
                ).toMap()
            ),
            requiredDocuments = listOf(
                "Government Photo ID",
                "Insurance Pre-Authorization Card",
                "Doctor Referral Letter",
                "Implant / Pacemaker Safety Card (if any)"
            ),
            logistics = listOf(
                "Remove all metallic jewelry, watches, hairpins, and coins",
                "Wear metal-free cotton clothing without zippers"
            ),
            arriveEarlyMinutes = 30,
            escortRequired = false
        ),
        ProcedureRule(
            id = "minor_surgery",
            userId = userId,
            procedureCode = "minor_surgery",
            procedureName = "Minor Day-Care Surgery",
            department = "General Surgery",
            fastingNoFoodHours = 8,
            fastingWaterUntilHours = 2,
            fastingNote = "Strict empty stomach required for anesthesia safety.",
            requiredLabs = listOf(
                LabRequirement(
                    labName = "PT / INR Coagulation Profile",
                    deadlineDaysBefore = 2,
                    conditionFilter = "ALL",
                    details = "Needed within 48h to confirm safe clotting time before incision."
                ).toMap(),
                LabRequirement(
                    labName = "ECG & Pre-Anesthesia Blood Panel",
                    deadlineDaysBefore = 5,
                    conditionFilter = "Hypertension",
                    details = "Required for surgical clearance with blood pressure history."
                ).toMap()
            ),
            medicationRules = listOf(
                MedicationRule(
                    triggerMedOrCondition = "Warfarin",
                    actionSummary = "Hold Warfarin 5 days prior and check bridging plan",
                    daysBefore = 5,
                    highRisk = true
                ).toMap(),
                MedicationRule(
                    triggerMedOrCondition = "Aspirin",
                    actionSummary = "Confirm whether to hold Aspirin 5 days before surgery",
                    daysBefore = 5,
                    highRisk = true
                ).toMap(),
                MedicationRule(
                    triggerMedOrCondition = "BP Meds",
                    actionSummary = "Confirm which morning blood pressure tablets to take with a sip of water",
                    daysBefore = 1,
                    highRisk = false
                ).toMap()
            ),
            requiredDocuments = listOf(
                "Government Photo ID",
                "Insurance Card & Approval",
                "Signed Surgical Consent Form",
                "Full List of Current Medications"
            ),
            logistics = listOf(
                "Shower with mild antiseptic soap the morning of surgery",
                "Do not apply lotions, perfumes, or jewelry",
                "Wear loose button-front clothing"
            ),
            arriveEarlyMinutes = 45,
            escortRequired = true
        ),
        ProcedureRule(
            id = "colonoscopy",
            userId = userId,
            procedureCode = "colonoscopy",
            procedureName = "Diagnostic Colonoscopy",
            department = "Gastroenterology",
            fastingNoFoodHours = 12,
            fastingWaterUntilHours = 3,
            fastingNote = "Clear liquids only the day before; finish bowel prep solution as prescribed.",
            requiredLabs = listOf(
                LabRequirement(
                    labName = "CBC & Electrolytes",
                    deadlineDaysBefore = 7,
                    conditionFilter = "ALL",
                    details = "Baseline hemoglobin and potassium check before bowel prep."
                ).toMap()
            ),
            medicationRules = listOf(
                MedicationRule(
                    triggerMedOrCondition = "Warfarin",
                    actionSummary = "Hold Warfarin 5 days prior if polyp removal is anticipated",
                    daysBefore = 5,
                    highRisk = true
                ).toMap(),
                MedicationRule(
                    triggerMedOrCondition = "Insulin",
                    actionSummary = "Adjust insulin during clear-liquid day to avoid low blood sugar",
                    daysBefore = 1,
                    highRisk = true
                ).toMap(),
                MedicationRule(
                    triggerMedOrCondition = "BP Meds",
                    actionSummary = "Take morning blood pressure pill with a small sip of water",
                    daysBefore = 0,
                    highRisk = false
                ).toMap()
            ),
            requiredDocuments = listOf(
                "Government Photo ID",
                "Insurance Card",
                "Previous Endoscopy / Lab Reports",
                "Signed Procedure Consent Form"
            ),
            logistics = listOf(
                "Start prescribed bowel cleansing solution 1 day before",
                "Wear loose comfortable clothes and leave valuables at home"
            ),
            arriveEarlyMinutes = 30,
            escortRequired = true
        ),
        ProcedureRule(
            id = "cataract_surgery",
            userId = userId,
            procedureCode = "cataract_surgery",
            procedureName = "Cataract Phaco Surgery",
            department = "Ophthalmology",
            fastingNoFoodHours = 4,
            fastingWaterUntilHours = 2,
            fastingNote = "Light breakfast allowed if more than 4 hours before local-anesthesia slot.",
            requiredLabs = listOf(
                LabRequirement(
                    labName = "Random Blood Sugar & Biometry Report",
                    deadlineDaysBefore = 5,
                    conditionFilter = "ALL",
                    details = "Confirm lens calculation (A-scan) and safe sugar level."
                ).toMap()
            ),
            medicationRules = listOf(
                MedicationRule(
                    triggerMedOrCondition = "Aspirin",
                    actionSummary = "Confirm with ophthalmologist whether to continue or pause blood thinners",
                    daysBefore = 3,
                    highRisk = false
                ).toMap(),
                MedicationRule(
                    triggerMedOrCondition = "Insulin",
                    actionSummary = "Adjust morning diabetes medicine according to your 4h fasting slot",
                    daysBefore = 0,
                    highRisk = true
                ).toMap()
            ),
            requiredDocuments = listOf(
                "Government Photo ID",
                "Insurance Card",
                "Eye Biometry (IOL) Measurement Sheet",
                "Signed Eye Surgery Consent Form"
            ),
            logistics = listOf(
                "Start antibiotic eye drops 1 day before as prescribed",
                "Wash face thoroughly; no eye makeup, cream, or jewelry",
                "Bring dark protective sunglasses for the ride home"
            ),
            arriveEarlyMinutes = 45,
            escortRequired = true
        ),
        ProcedureRule(
            id = "fasting_blood_test",
            userId = userId,
            procedureCode = "fasting_blood_test",
            procedureName = "Fasting Blood Test Panel",
            department = "Pathology & Lab",
            fastingNoFoodHours = 0,
            fastingWaterUntilHours = 0,
            fastingNote = "Fasting depends on the specific lab tests selected for your visit.",
            requiredLabs = emptyList(),
            medicationRules = listOf(
                MedicationRule(
                    triggerMedOrCondition = "Insulin",
                    actionSummary = "Bring morning insulin with you to take right after blood draw & breakfast",
                    daysBefore = 0,
                    highRisk = true
                ).toMap()
            ),
            requiredDocuments = listOf(
                "Government Photo ID",
                "Doctor Lab Requisition Slip"
            ),
            logistics = listOf(
                "Drink 1-2 glasses of plain water so blood draw is easier",
                "Wear a shirt with easily rolled-up sleeves"
            ),
            arriveEarlyMinutes = 15,
            escortRequired = false
        )
    )

    fun defaultAppointments(userId: String = "demo", nowEpochMs: Long = System.currentTimeMillis()): List<Appointment> = listOf(
        // 1. Diabetic patient on insulin going for an endoscopy (Kannada)
        Appointment(
            id = "appt_ramesh_endoscopy",
            userId = userId,
            accessCode = "PV-4821",
            patientName = "Ramesh Kulkarni",
            patientAge = 62,
            patientDob = "1964-08-19",
            patientPhone = "9845011223",
            language = PatientLanguage.KANNADA.name,
            procedureId = "endoscopy",
            procedureName = "Upper GI Endoscopy",
            appointmentEpochMs = nowEpochMs + 28 * HOUR_MS,
            department = "Gastroenterology",
            doctorName = "Dr. Meera Nair",
            medications = listOf("Insulin", "Metformin"),
            conditions = listOf("Diabetes"),
            allergies = "None",
            pregnantStatus = PregnantStatus.NOT_APPLICABLE.name,
            mobilityNeeds = "None",
            portalOpened = true,
            completedItemIds = listOf(
                "fasting_food_endoscopy",
                "lab_endoscopy_0",
                "doc_endoscopy_0",
                "doc_endoscopy_1"
            ),
            uploadedDocuments = listOf(
                "lab_endoscopy_0|CBC_Report_Dec.pdf|${nowEpochMs - 12 * HOUR_MS}",
                "doc_endoscopy_0|Aadhaar_ID.jpg|${nowEpochMs - 10 * HOUR_MS}"
            ),
            rescheduleRequested = false,
            rescheduleReason = "",
            reschedulePreferredSlot = "",
            remindersSentCount = 1,
            lastReminderNote = "T-2d WhatsApp reminder sent"
        ),
        // 2. Patient on Warfarin going for minor surgery (Hindi) — HIGH RISK
        Appointment(
            id = "appt_sunita_surgery",
            userId = userId,
            accessCode = "PV-7390",
            patientName = "Sunita Deshmukh",
            patientAge = 68,
            patientDob = "1958-03-11",
            patientPhone = "9820455678",
            language = PatientLanguage.HINDI.name,
            procedureId = "minor_surgery",
            procedureName = "Minor Day-Care Surgery",
            appointmentEpochMs = nowEpochMs + 34 * HOUR_MS,
            department = "General Surgery",
            doctorName = "Dr. Vikram Joshi",
            medications = listOf("Warfarin", "Aspirin", "BP Meds"),
            conditions = listOf("Hypertension", "Atrial Fibrillation"),
            allergies = "Penicillin",
            pregnantStatus = PregnantStatus.NOT_APPLICABLE.name,
            mobilityNeeds = "None",
            portalOpened = true,
            completedItemIds = listOf("doc_minor_surgery_0"),
            uploadedDocuments = listOf("doc_minor_surgery_0|Voter_ID.jpg|${nowEpochMs - 6 * HOUR_MS}"),
            rescheduleRequested = false,
            rescheduleReason = "",
            reschedulePreferredSlot = "",
            remindersSentCount = 2,
            lastReminderNote = "Urgent Warfarin check reminder sent"
        ),
        // 3. Patient with Kidney Disease going for Contrast MRI (English) — HIGH RISK (no creatinine uploaded)
        Appointment(
            id = "appt_arjun_mri",
            userId = userId,
            accessCode = "PV-6104",
            patientName = "Arjun Menon",
            patientAge = 59,
            patientDob = "1967-11-04",
            patientPhone = "9900123456",
            language = PatientLanguage.ENGLISH.name,
            procedureId = "mri_contrast",
            procedureName = "MRI with IV Contrast",
            appointmentEpochMs = nowEpochMs + 30 * HOUR_MS,
            department = "Radiology & Imaging",
            doctorName = "Dr. Priya Krishnan",
            medications = listOf("Metformin", "BP Meds"),
            conditions = listOf("Kidney Disease", "Diabetes"),
            allergies = "Mild iodine sensitivity",
            pregnantStatus = PregnantStatus.NOT_APPLICABLE.name,
            mobilityNeeds = "None",
            portalOpened = true,
            completedItemIds = listOf("doc_mri_contrast_0", "doc_mri_contrast_1"),
            uploadedDocuments = emptyList(),
            rescheduleRequested = false,
            rescheduleReason = "",
            reschedulePreferredSlot = "",
            remindersSentCount = 1,
            lastReminderNote = "Creatinine lab upload requested"
        ),
        // 4. Ready patient going for Colonoscopy (English)
        Appointment(
            id = "appt_kavitha_colonoscopy",
            userId = userId,
            accessCode = "PV-5512",
            patientName = "Kavitha Rao",
            patientAge = 54,
            patientDob = "1972-02-25",
            patientPhone = "9880987654",
            language = PatientLanguage.ENGLISH.name,
            procedureId = "colonoscopy",
            procedureName = "Diagnostic Colonoscopy",
            appointmentEpochMs = nowEpochMs + 22 * HOUR_MS,
            department = "Gastroenterology",
            doctorName = "Dr. Meera Nair",
            medications = listOf("BP Meds"),
            conditions = listOf("Hypertension"),
            allergies = "None",
            pregnantStatus = PregnantStatus.NO.name,
            mobilityNeeds = "None",
            portalOpened = true,
            completedItemIds = listOf(
                "fasting_food_colonoscopy",
                "fasting_water_colonoscopy",
                "lab_colonoscopy_0",
                "med_colonoscopy_2",
                "doc_colonoscopy_0",
                "doc_colonoscopy_1",
                "doc_colonoscopy_2",
                "doc_colonoscopy_3",
                "log_arrive_colonoscopy",
                "log_escort_colonoscopy",
                "log_colonoscopy_0",
                "log_colonoscopy_1"
            ),
            uploadedDocuments = listOf(
                "lab_colonoscopy_0|CBC_Electrolytes.pdf|${nowEpochMs - 24 * HOUR_MS}",
                "doc_colonoscopy_0|Govt_ID.jpg|${nowEpochMs - 24 * HOUR_MS}"
            ),
            rescheduleRequested = false,
            rescheduleReason = "",
            reschedulePreferredSlot = "",
            remindersSentCount = 2,
            lastReminderNote = "T-1d confirmation received"
        ),
        // 5. Elderly patient with wheelchair need going for Cataract Surgery (Hindi) — NOT OPENED
        Appointment(
            id = "appt_rafiq_cataract",
            userId = userId,
            accessCode = "PV-9043",
            patientName = "Mohammed Rafiq",
            patientAge = 71,
            patientDob = "1955-06-30",
            patientPhone = "9741239876",
            language = PatientLanguage.HINDI.name,
            procedureId = "cataract_surgery",
            procedureName = "Cataract Phaco Surgery",
            appointmentEpochMs = nowEpochMs + 38 * HOUR_MS,
            department = "Ophthalmology",
            doctorName = "Dr. Ananya Sharma",
            medications = listOf("Aspirin"),
            conditions = listOf("Hypertension"),
            allergies = "None",
            pregnantStatus = PregnantStatus.NOT_APPLICABLE.name,
            mobilityNeeds = "Wheelchair at main entrance",
            portalOpened = false,
            completedItemIds = emptyList(),
            uploadedDocuments = emptyList(),
            rescheduleRequested = false,
            rescheduleReason = "",
            reschedulePreferredSlot = "",
            remindersSentCount = 1,
            lastReminderNote = "Initial SMS invite sent"
        )
    )

    fun defaultAuditLogs(userId: String = "demo"): List<AuditLog> = listOf(
        AuditLog(
            id = "audit_seed_1",
            userId = userId,
            actorName = "Dr. Meera Nair (Clinical Lead)",
            procedureCode = "endoscopy",
            procedureName = "Upper GI Endoscopy",
            changeSummary = "Standardized fasting window to 8h solid food / 2h clear water and added morning Insulin confirmation rule."
        ),
        AuditLog(
            id = "audit_seed_2",
            userId = userId,
            actorName = "Dr. Priya Krishnan (Radiology)",
            procedureCode = "mri_contrast",
            procedureName = "MRI with IV Contrast",
            changeSummary = "Enforced mandatory 7-day Serum Creatinine & eGFR lab check for Kidney Disease patients."
        )
    )
}
