package com.wexpa.liquidglass.sample

import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import com.wexpa.liquidglass.GlassPullShape

class QweaDefaultsTest {
    @Test
    fun reportIncludesPinnedSourceAndCoreDefaults() {
        val report = QweaDefaults.report()
        assertTrue(report.contains(QweaDefaults.SOURCE_REVISION))
        assertTrue(report.contains("blurMethod: SMART"))
        assertTrue(report.contains("refractionHeight: 160 px"))
        assertTrue(report.contains("enableDynamicBackground (demo initialisation): true"))
        assertTrue(report.contains("HOME") && report.contains("CONTROL_CENTER"))
    }

    @Test
    fun rubberyAndJellyModesUsePullableMaterialDeformation() {
        val rubber = LabSettings(interactionMode = "Rubbery", elasticity = 0.63f).interactionResponse()
        assertTrue(rubber.pull)
        assertEquals(GlassPullShape.Adaptive, rubber.pullShape)
        assertEquals(1.10f + 0.05f * 0.63f, rubber.pressScale, 0.0001f)
        assertEquals(0.06f + 0.05f * 0.63f, rubber.pullElongation, 0.0001f)

        val jelly = LabSettings(interactionMode = "Jelly").interactionResponse(freeBody = true)
        assertTrue(jelly.pull)
        assertEquals(GlassPullShape.Free, jelly.pullShape)
        assertTrue(jelly.pressScale > rubber.pressScale)

        val reduced = LabSettings(interactionMode = "Reduced motion").interactionResponse()
        assertFalse(reduced.pull)
    }

    @Test
    fun compatibilityReportDoesNotClaimQweaCpuModesAreShayxoControls() {
        val report = QweaDefaults.compatibilityReport()
        assertTrue(report.contains("Unsupported"))
        assertTrue(report.contains("C++ vs Kotlin"))
        assertTrue(report.contains("does not run QWEA0's View renderer"))
    }
}
