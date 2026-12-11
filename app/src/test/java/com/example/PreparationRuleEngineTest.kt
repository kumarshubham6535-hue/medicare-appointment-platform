package com.example

import com.example.domain.ChecklistCategory
import com.example.domain.PreparationRuleEngine
import com.example.domain.ReadinessStatus
import com.example.domain.RiskSeverity
import com.example.domain.SeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class PreparationRuleEngineTest {

    private val utc = TimeZone.getTimeZone("UTC")
    private val fixedNow = 1_765_400_000_000L

    @Test
    fun `diabetic patient on insulin for endoscopy gets doctor-confirmation insulin rule and exact fasting cutoff`() {
        val rules = SeedData.defaultProcedureRules("test").associateBy { it.procedureCode }
        val ramesh = SeedData.defaultAppointments("test", fixedNow).first { it.id == "appt_ramesh_endoscopy" }
        val rule = rules.getValue("endoscopy")

        val plan = PreparationRuleEngine.generatePlan(ramesh, rule, fixedNow, utc)

        // Exact fasting cutoff calculation: 8h solid food, 2h water
        assertTrue(plan.fastingWindow.hasFasting)
        assertEquals(ramesh.appointmentEpochMs - 8 * 3_600_000L, plan.fastingWindow.stopFoodEpochMs)
        assertEquals(ramesh.appointmentEpochMs - 2 * 3_600_000L, plan.fastingWindow.stopWaterEpochMs)

        // Insulin & Metformin medication items must both require doctor confirmation
        val medItems = plan.items.filter { it.category == ChecklistCategory.MEDICATION }
        assertTrue(medItems.any { it.title.contains("Insulin", ignoreCase = true) && it.requiresDoctorConfirmation && it.highRisk })
        assertTrue(medItems.any { it.title.contains("Metformin", ignoreCase = true) && it.requiresDoctorConfirmation })
        assertTrue(medItems.all { it.requiresDoctorConfirmation })
    }

    @Test
    fun `warfarin patient for minor surgery is auto-flagged high risk until confirmed`() {
        val rules = SeedData.defaultProcedureRules("test").associateBy { it.procedureCode }
        val sunita = SeedData.defaultAppointments("test", fixedNow).first { it.id == "appt_sunita_surgery" }
        val rule = rules.getValue("minor_surgery")

        val plan = PreparationRuleEngine.generatePlan(sunita, rule, fixedNow, utc)

        assertEquals(ReadinessStatus.AT_RISK, plan.readinessStatus)
        assertTrue(plan.riskFlags.any { it.severity == RiskSeverity.CRITICAL && it.reason.contains("blood thinner", ignoreCase = true) })
        assertTrue(plan.items.any { it.title.contains("Warfarin", ignoreCase = true) && it.requiresDoctorConfirmation })
    }

    @Test
    fun `kidney disease patient for contrast MRI requires creatinine lab and flags when not uploaded within 48h`() {
        val rules = SeedData.defaultProcedureRules("test").associateBy { it.procedureCode }
        val arjun = SeedData.defaultAppointments("test", fixedNow).first { it.id == "appt_arjun_mri" }
        val rule = rules.getValue("mri_contrast")

        val plan = PreparationRuleEngine.generatePlan(arjun, rule, fixedNow, utc)

        assertTrue(plan.items.any { it.category == ChecklistCategory.LABS && it.title.contains("Creatinine", ignoreCase = true) })
        assertEquals(ReadinessStatus.AT_RISK, plan.readinessStatus)
        assertTrue(plan.riskFlags.any { it.severity == RiskSeverity.CRITICAL && it.reason.contains("not uploaded within 48h", ignoreCase = true) })
    }

    @Test
    fun `reschedule request flags patient as AT_RISK immediately`() {
        val rules = SeedData.defaultProcedureRules("test").associateBy { it.procedureCode }
        val kavitha = SeedData.defaultAppointments("test", fixedNow)
            .first { it.id == "appt_kavitha_colonoscopy" }
            .copy(rescheduleRequested = true, rescheduleReason = "Could not complete prep")
        val rule = rules.getValue("colonoscopy")

        val plan = PreparationRuleEngine.generatePlan(kavitha, rule, fixedNow, utc)

        assertEquals(ReadinessStatus.AT_RISK, plan.readinessStatus)
        assertTrue(plan.riskFlags.any { it.reason.contains("Reschedule requested", ignoreCase = true) })
    }

    @Test
    fun `reminders simulation generates 4 timed checkpoints T-7d T-2d T-1d T-3h`() {
        val rules = SeedData.defaultProcedureRules("test").associateBy { it.procedureCode }
        val kavitha = SeedData.defaultAppointments("test", fixedNow).first { it.id == "appt_kavitha_colonoscopy" }
        val plan = PreparationRuleEngine.generatePlan(kavitha, rules.getValue("colonoscopy"), fixedNow, utc)

        assertEquals(listOf("T-7d", "T-2d", "T-1d", "T-3h"), plan.simulatedReminders.map { it.offsetLabel })
        assertEquals(ReadinessStatus.READY, plan.readinessStatus)
        assertEquals(100, plan.readinessPercent)
    }
}
