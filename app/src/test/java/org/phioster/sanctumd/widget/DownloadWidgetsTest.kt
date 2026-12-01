package org.phioster.sanctumd.widget

import org.junit.Assert.assertEquals
import org.junit.Test
import org.phioster.sanctumd.model.DownloadEntry

/** The widgets show only what is still coming in, the running one first. */
class DownloadWidgetsTest {

    private fun e(id: String, state: String, addedAt: Long = 0, size: Long = 0, got: Long = 0, error: String = "") =
        DownloadEntry(itemId = id, serverId = "s", name = id, state = state, addedAt = addedAt, sizeBytes = size, downloadedBytes = got, error = error)

    @Test
    fun `running comes first, then the queue in order, finished and paused are left out`() {
        val all = listOf(
            e("q2", DownloadEntry.STATE_QUEUED, addedAt = 2), e("done", DownloadEntry.STATE_DONE),
            e("q1", DownloadEntry.STATE_QUEUED, addedAt = 1), e("run", DownloadEntry.STATE_RUNNING, addedAt = 9),
            e("paused", DownloadEntry.STATE_PAUSED), e("failed", DownloadEntry.STATE_FAILED),
        )
        assertEquals(listOf("run", "q1", "q2"), activeDownloads(all).map { it.itemId })
    }

    @Test
    fun `status line is a percent snapshot, queued, or the waiting reason`() {
        assertEquals("42 %", downloadStatusText(e("a", DownloadEntry.STATE_RUNNING, size = 100, got = 42)))
        assertEquals("queued", downloadStatusText(e("a", DownloadEntry.STATE_QUEUED)))
        assertEquals("waiting for Wi-Fi", downloadStatusText(e("a", DownloadEntry.STATE_QUEUED, error = "waiting for Wi-Fi")))
        assertEquals("downloading", downloadStatusText(e("a", DownloadEntry.STATE_RUNNING)))
    }
}
