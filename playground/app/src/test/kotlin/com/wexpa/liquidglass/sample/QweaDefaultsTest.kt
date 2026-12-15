package com.wexpa.liquidglass.sample

import org.junit.Assert.assertTrue
import org.junit.Test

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
    fun compatibilityReportDoesNotClaimQweaCpuModesAreShayxoControls() {
        val report = QweaDefaults.compatibilityReport()
        assertTrue(report.contains("Unsupported"))
        assertTrue(report.contains("C++ vs Kotlin"))
        assertTrue(report.contains("does not run QWEA0's View renderer"))
    }
}
