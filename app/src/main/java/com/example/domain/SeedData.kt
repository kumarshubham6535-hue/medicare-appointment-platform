package com.example.domain

/**
 * Realistic seeded hospital procedures (6) and demo patient profiles (5)
 * showcasing personalized pre-appointment guidance.
 */
object SeedData {

    private const val HOUR_MS = 3_600_000L
    private const val DAY_MS = 24 * HOUR_MS

    val HOSPITAL_CENTRES: List<Pair<String, String>> = listOf(
        "DSU Hospital" to "Main Campus, Harohalli, Bengaluru",
        "DSU Diagnostic & Imaging Wing" to "Block B, Ground Floor, Harohalli",
        "DSU Outpatient Specialty Centre" to "Tower C, 2nd Floor, Harohalli"
    )

    fun <T> missingById(
        existingIds: Set<String>,
        seedItems: List<T>,
        idSelector: (T) -> String
    ): List<T> {
        val normalized = existingIds.map { it.trim() }.toSet()
        return seedItems.filter { item ->
            val id = idSelector(item).trim()
            id.isNotEmpty() && id !in normalized
        }
    }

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
        ),
        ProcedureRule(
            id = "ultrasound_abdomen",
            userId = userId,
            procedureCode = "ultrasound_abdomen",
            procedureName = "Ultrasound Abdomen",
            department = "Radiology & Imaging",
            // TODO: confirm with DSU lab lead
            fastingNoFoodHours = 6,
            fastingWaterUntilHours = 0,
            fastingNote = "Keep stomach empty for 6 hours before scan to reduce bowel gas. Drink 3–4 glasses of plain water 1 hour before scan and hold urine so your bladder is comfortably full.",
            requiredLabs = emptyList(),
            medicationRules = listOf(
                MedicationRule(
                    triggerMedOrCondition = "Insulin",
                    actionSummary = "Confirm morning insulin timing with your doctor for the 6-hour fasting window",
                    daysBefore = 0,
                    highRisk = true
                ).toMap(),
                MedicationRule(
                    triggerMedOrCondition = "BP Meds",
                    actionSummary = "Take regular blood pressure tablets with plain water as scheduled",
                    daysBefore = 0,
                    highRisk = false
                ).toMap()
            ),
            requiredDocuments = listOf(
                "Government Photo ID",
                "Doctor Ultrasound Requisition Slip",
                "Previous Ultrasound / Scan Reports (if any)"
            ),
            logistics = listOf(
                "Drink 3–4 glasses of plain water 1 hour before scan; do not empty bladder until after scan",
                "Avoid carbonated drinks, chewing gum, and heavy fatty meals the night before",
                "Wear loose two-piece clothing for easy abdominal access"
            ),
            arriveEarlyMinutes = 20,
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
        ),
        // 6. Completed Blood Panel visit with available report & follow-up instructions
        Appointment(
            id = "appt_ramesh_completed_panel",
            userId = userId,
            accessCode = "PV-3218",
            patientName = "Ramesh Kulkarni",
            patientAge = 62,
            patientDob = "1964-08-19",
            patientPhone = "9845011223",
            language = PatientLanguage.ENGLISH.name,
            procedureId = "fasting_blood_test",
            procedureName = "Fasting Blood Test Panel",
            testCodes = listOf("FBS", "LIPID_PROFILE", "THYROID_PROFILE"),
            appointmentEpochMs = nowEpochMs - 4 * DAY_MS,
            department = "Pathology & Lab",
            doctorName = "Dr. Meera Nair",
            hospitalName = "DSU Diagnostic & Imaging Wing",
            location = "Block B, Ground Floor, Phlebotomy Bay 2",
            bookingStatus = AppointmentStatus.COMPLETED.name,
            slotId = "",
            notes = "Annual metabolic & thyroid review panel",
            reportStatus = ReportStatus.AVAILABLE.name,
            followUpDateText = "In 14 days • 10:30 AM",
            followUpInstructions = "Review Fasting Blood Sugar, Lipid Profile, and Thyroid results with Dr. Meera Nair. Continue current prescribed medications until your follow-up review.",
            doctorNotes = "Sample collection completed without complications. Lipid & FBS reports uploaded to patient portal.",
            medications = listOf("Insulin", "Metformin"),
            conditions = listOf("Diabetes"),
            allergies = "None",
            pregnantStatus = PregnantStatus.NOT_APPLICABLE.name,
            mobilityNeeds = "None",
            portalOpened = true,
            completedItemIds = listOf(
                "fasting_food_fasting_blood_test",
                "doc_fasting_blood_test_0",
                "doc_fasting_blood_test_1",
                "log_arrive_fasting_blood_test"
            ),
            uploadedDocuments = emptyList(),
            rescheduleRequested = false,
            rescheduleReason = "",
            reschedulePreferredSlot = "",
            remindersSentCount = 4,
            lastReminderNote = "Post-visit follow-up reminder queued"
        )
    )

    fun defaultPatientProfile(userId: String = "demo", nowEpochMs: Long = System.currentTimeMillis()): PatientProfile =
        PatientProfile(
            id = "primary",
            userId = userId,
            fullName = "Ramesh Kulkarni",
            photoUri = "",
            dateOfBirth = "1964-08-19",
            gender = "Male",
            mobileNumber = "+91 98450 11223",
            email = "ramesh.kulkarni@example.com",
            residentialAddress = "42, 4th Cross, Jayanagar, Bengaluru 560041",
            emergencyContactName = "Lakshmi Kulkarni (Spouse)",
            emergencyContactNumber = "+91 98450 99887",
            bloodGroup = "B+",
            knownAllergies = "None reported",
            existingConditions = listOf("Diabetes", "Hypertension"),
            currentMedications = listOf("Insulin", "Metformin", "BP Meds"),
            previousSurgeries = "Appendectomy (2012)",
            medicalHistory = "Type 2 Diabetes managed on oral therapy and basal insulin since 2016. Annual cardiac & renal screening normal.",
            familyMedicalHistory = "Father: Type 2 Diabetes; Mother: Hypertension",
            doctorNotes = "Dr. Meera Nair: Patient is adherent to dietary plan. Confirm morning insulin reduction before fasting procedures.",
            notifyInApp = true,
            notifyPush = true,
            notifySms = true,
            notifyEmail = true,
            lastUpdatedEpochMs = nowEpochMs
        )

    fun defaultDoctors(userId: String = "demo"): List<HospitalDoctor> = listOf(
        HospitalDoctor(
            id = "doc_meera_nair",
            userId = userId,
            fullName = "Dr. Meera Nair",
            department = "Gastroenterology",
            specialty = "Senior Gastroenterologist & Endoscopy Lead",
            hospitalName = "DSU Hospital",
            roomLocation = "Tower A, 3rd Floor, Suite 304",
            availableDays = "Mon, Tue, Thu, Sat",
            active = true
        ),
        HospitalDoctor(
            id = "doc_priya_krishnan",
            userId = userId,
            fullName = "Dr. Priya Krishnan",
            department = "Radiology & Imaging",
            specialty = "Consultant Radiologist (MRI & Ultrasound)",
            hospitalName = "DSU Diagnostic & Imaging Wing",
            roomLocation = "Block B, Ground Floor, Imaging Suite 2",
            availableDays = "Mon – Sat",
            active = true
        ),
        HospitalDoctor(
            id = "doc_vikram_joshi",
            userId = userId,
            fullName = "Dr. Vikram Joshi",
            department = "General Surgery",
            specialty = "Consultant General & Day-Care Surgeon",
            hospitalName = "DSU Hospital",
            roomLocation = "Tower A, 2nd Floor, Surgical OPD 205",
            availableDays = "Mon, Wed, Fri",
            active = true
        ),
        HospitalDoctor(
            id = "doc_ananya_sharma",
            userId = userId,
            fullName = "Dr. Ananya Sharma",
            department = "Ophthalmology",
            specialty = "Cataract & Anterior Segment Specialist",
            hospitalName = "DSU Outpatient Specialty Centre",
            roomLocation = "Tower C, 2nd Floor, Eye Clinic 210",
            availableDays = "Tue, Thu, Fri, Sat",
            active = true
        ),
        HospitalDoctor(
            id = "doc_suresh_patil",
            userId = userId,
            fullName = "Dr. Suresh Patil",
            department = "Pathology & Lab",
            specialty = "Chief Clinical Pathologist",
            hospitalName = "DSU Diagnostic & Imaging Wing",
            roomLocation = "Block B, Ground Floor, Central Lab",
            availableDays = "Mon – Sat",
            active = true
        )
    )

    fun defaultAppointmentSlots(userId: String = "demo", nowEpochMs: Long = System.currentTimeMillis()): List<AppointmentSlot> {
        val cal = java.util.Calendar.getInstance(PreparationRuleEngine.HOSPITAL_TIME_ZONE).apply {
            timeInMillis = nowEpochMs
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        fun slotEpoch(daysAhead: Int, hour24: Int, minute: Int): Long {
            val c = cal.clone() as java.util.Calendar
            c.add(java.util.Calendar.DAY_OF_YEAR, daysAhead)
            c.set(java.util.Calendar.HOUR_OF_DAY, hour24)
            c.set(java.util.Calendar.MINUTE, minute)
            return c.timeInMillis
        }
        fun dateLabel(epoch: Long): String = PreparationRuleEngine.formatDateOnly(epoch)
        fun timeLabel(epoch: Long): String = PreparationRuleEngine.formatTimeOnly(epoch)

        data class SlotSpec(
            val id: String,
            val hospital: String,
            val dept: String,
            val docId: String,
            val docName: String,
            val location: String,
            val daysAhead: Int,
            val hour: Int,
            val min: Int,
            val booked: Boolean = false
        )

        val specs = listOf(
            SlotSpec("slot_lab_d1_0800", "DSU Diagnostic & Imaging Wing", "Pathology & Lab", "doc_suresh_patil", "Dr. Suresh Patil", "Block B, Phlebotomy Bay 1", 1, 8, 0),
            SlotSpec("slot_lab_d1_0900", "DSU Diagnostic & Imaging Wing", "Pathology & Lab", "doc_suresh_patil", "Dr. Suresh Patil", "Block B, Phlebotomy Bay 1", 1, 9, 0, booked = true),
            SlotSpec("slot_lab_d2_0730", "DSU Diagnostic & Imaging Wing", "Pathology & Lab", "doc_suresh_patil", "Dr. Suresh Patil", "Block B, Phlebotomy Bay 2", 2, 7, 30),
            SlotSpec("slot_rad_d1_1000", "DSU Diagnostic & Imaging Wing", "Radiology & Imaging", "doc_priya_krishnan", "Dr. Priya Krishnan", "Block B, Imaging Suite 2", 1, 10, 0),
            SlotSpec("slot_rad_d2_0930", "DSU Diagnostic & Imaging Wing", "Radiology & Imaging", "doc_priya_krishnan", "Dr. Priya Krishnan", "Block B, Ultrasound Room 1", 2, 9, 30),
            SlotSpec("slot_rad_d3_1100", "DSU Diagnostic & Imaging Wing", "Radiology & Imaging", "doc_priya_krishnan", "Dr. Priya Krishnan", "Block B, MRI Wing", 3, 11, 0),
            SlotSpec("slot_gastro_d2_0830", "DSU Hospital", "Gastroenterology", "doc_meera_nair", "Dr. Meera Nair", "Tower A, 3rd Floor, Endoscopy Suite", 2, 8, 30),
            SlotSpec("slot_gastro_d3_0930", "DSU Hospital", "Gastroenterology", "doc_meera_nair", "Dr. Meera Nair", "Tower A, 3rd Floor, Suite 304", 3, 9, 30),
            SlotSpec("slot_surg_d2_1030", "DSU Hospital", "General Surgery", "doc_vikram_joshi", "Dr. Vikram Joshi", "Tower A, 2nd Floor, OPD 205", 2, 10, 30),
            SlotSpec("slot_eye_d3_1000", "DSU Outpatient Specialty Centre", "Ophthalmology", "doc_ananya_sharma", "Dr. Ananya Sharma", "Tower C, 2nd Floor, Eye Clinic 210", 3, 10, 0)
        )

        return specs.map { s ->
            val epoch = slotEpoch(s.daysAhead, s.hour, s.min)
            AppointmentSlot(
                id = s.id,
                userId = userId,
                hospitalName = s.hospital,
                department = s.dept,
                doctorId = s.docId,
                doctorName = s.docName,
                location = s.location,
                slotEpochMs = epoch,
                dateLabel = dateLabel(epoch),
                timeLabel = timeLabel(epoch),
                booked = s.booked,
                bookedAppointmentId = if (s.booked) "reserved_external" else ""
            )
        }
    }

    fun defaultMedicalReports(userId: String = "demo", nowEpochMs: Long = System.currentTimeMillis()): List<MedicalReport> = listOf(
        MedicalReport(
            id = "rep_metabolic_panel_1",
            userId = userId,
            appointmentId = "appt_ramesh_completed_panel",
            title = "Fasting Blood Sugar & Lipid Profile Report",
            category = "Lab Report",
            fileName = "DSU_FBS_Lipid_Report.pdf",
            mimeType = "application/pdf",
            fileUri = "",
            status = ReportStatus.AVAILABLE.name,
            uploadedBy = "DSU Central Lab",
            uploadedEpochMs = nowEpochMs - 3 * DAY_MS,
            notes = "Verified by Dr. Suresh Patil. Discuss findings at your follow-up appointment."
        ),
        MedicalReport(
            id = "rep_cbc_dec_2",
            userId = userId,
            appointmentId = "appt_ramesh_endoscopy",
            title = "Complete Blood Count (CBC) — Pre-Endoscopy",
            category = "Lab Report",
            fileName = "CBC_Report_Dec.pdf",
            mimeType = "application/pdf",
            fileUri = "",
            status = ReportStatus.REVIEWED.name,
            uploadedBy = "Patient Upload",
            uploadedEpochMs = nowEpochMs - 12 * HOUR_MS,
            notes = "Reviewed by Gastroenterology pre-op nurse coordinator."
        ),
        MedicalReport(
            id = "rep_thyroid_pending_3",
            userId = userId,
            appointmentId = "appt_ramesh_completed_panel",
            title = "Thyroid Profile (TSH, T3, T4)",
            category = "Lab Report",
            fileName = "Thyroid_Panel_Processing.pdf",
            mimeType = "application/pdf",
            fileUri = "",
            status = ReportStatus.PROCESSING.name,
            uploadedBy = "DSU Central Lab",
            uploadedEpochMs = nowEpochMs - 2 * DAY_MS,
            notes = "Sample under endocrine analyzer verification; expected within 24 hours."
        )
    )

    fun defaultNotificationTemplates(userId: String = "demo"): List<NotificationTemplate> = listOf(
        NotificationTemplate(
            id = "tpl_on_booking",
            userId = userId,
            stageKey = "ON_BOOKING",
            title = "Booking Confirmation & Initial Preparation",
            bodyTemplate = "Your appointment for {procedure} with {doctor} at {hospital} on {dateTime} is confirmed (Code: {code}). Review your 'Before Your Visit' guide.",
            hoursBefore = -1,
            enabled = true
        ),
        NotificationTemplate(
            id = "tpl_24_48h",
            userId = userId,
            stageKey = "PRE_24_48H",
            title = "24–48 Hours Before Visit",
            bodyTemplate = "Reminder: {procedure} is coming up on {dateTime}. Check fasting timing, lab uploads, and confirm any medication instructions with {doctor}.",
            hoursBefore = 36,
            enabled = true
        ),
        NotificationTemplate(
            id = "tpl_night_before",
            userId = userId,
            stageKey = "NIGHT_BEFORE",
            title = "Night Before Preparation Checklist",
            bodyTemplate = "Tomorrow is your {procedure}. {fastingSummary} Pack your ID, insurance card, and previous reports tonight.",
            hoursBefore = 14,
            enabled = true
        ),
        NotificationTemplate(
            id = "tpl_2_3h",
            userId = userId,
            stageKey = "PRE_2_3H",
            title = "2–3 Hours Before Visit — Final Reminder",
            bodyTemplate = "Final reminder for {procedure} at {location}. {waterSummary} Please arrive early for smooth check-in.",
            hoursBefore = 3,
            enabled = true
        ),
        NotificationTemplate(
            id = "tpl_follow_up",
            userId = userId,
            stageKey = "FOLLOW_UP",
            title = "Post-Visit Report & Follow-Up Reminder",
            bodyTemplate = "Follow-up reminder for {procedure} with {doctor}: {followUpSummary}",
            hoursBefore = 0,
            enabled = true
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
