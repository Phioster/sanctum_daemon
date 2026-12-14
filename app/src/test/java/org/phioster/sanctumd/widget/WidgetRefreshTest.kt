package org.phioster.sanctumd.widget

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetRefreshTest {
    @Test fun everyFetchFailedKeepsOldSnapshot() = assertTrue(nothingReached(total = 5, failed = 5))

    @Test fun oneServerUpIsWritten() = assertFalse(nothingReached(total = 5, failed = 4))

    @Test fun noServicesIsWritten() = assertFalse(nothingReached(total = 0, failed = 0))
}
