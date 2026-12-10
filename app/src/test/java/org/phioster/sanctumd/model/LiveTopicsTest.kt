package org.phioster.sanctumd.model

import org.junit.Assert.assertEquals
import org.junit.Test

class LiveTopicsTest {

    @Test fun `one topic stays one topic`() {
        assertEquals(listOf("alerts"), NotifySettings(ntfyTopic = "alerts").liveTopics())
    }

    @Test fun `commas and spaces both separate`() {
        assertEquals(listOf("alerts", "backups", "x"), NotifySettings(ntfyTopic = " alerts, backups  x ").liveTopics())
    }

    @Test fun `empty parts and repeats are dropped`() {
        assertEquals(listOf("a", "b"), NotifySettings(ntfyTopic = "a,,b, a").liveTopics())
        assertEquals(emptyList<String>(), NotifySettings(ntfyTopic = " , ").liveTopics())
    }

    private val svc = ServiceConfig(type = ServiceType.NTFY, label = "ntfy", baseUrl = "https://ntfy.sh", topics = listOf("spare"))

    /** The service screen shows each live topic as its own chip, but not one it already lists. */
    @Test fun `live topics beside a service skip its own`() {
        val s = NotifySettings(ntfyServer = "https://ntfy.example", ntfyTopic = "alerts, backups, spare")
        assertEquals(listOf("alerts", "backups"), s.liveTopicsBeside(svc))
    }

    /** What the settings screen saves: trimmed server without trailing slash, tidied topic list. */
    @Test fun `a draft from the fields is normalised`() {
        val d = NotifySettings(live = true).withLiveDraft(" https://ntfy.example/ ", "alerts,, backups ", " tk_1 ")
        assertEquals(NotifySettings(live = true, ntfyServer = "https://ntfy.example", ntfyTopic = "alerts, backups", ntfyToken = "tk_1"), d)
    }

    @Test fun `no live server means no live chips`() {
        assertEquals(emptyList<String>(), NotifySettings(ntfyTopic = "alerts").liveTopicsBeside(svc))
    }
}
