package org.phioster.sanctumd.model

import org.junit.Assert.assertEquals
import org.junit.Test

class LiveTopicsTest {

    @Test fun `one topic stays one topic`() {
        assertEquals(listOf("homelab"), NotifySettings(ntfyTopic = "homelab").liveTopics())
    }

    @Test fun `commas and spaces both separate`() {
        assertEquals(listOf("homelab", "glenn", "x"), NotifySettings(ntfyTopic = " homelab, glenn  x ").liveTopics())
    }

    @Test fun `empty parts and repeats are dropped`() {
        assertEquals(listOf("a", "b"), NotifySettings(ntfyTopic = "a,,b, a").liveTopics())
        assertEquals(emptyList<String>(), NotifySettings(ntfyTopic = " , ").liveTopics())
    }

    private val svc = ServiceConfig(type = ServiceType.NTFY, label = "ntfy", baseUrl = "https://ntfy.sh", topics = listOf("backup"))

    /** The service screen shows each live topic as its own chip, but not one it already lists. */
    @Test fun `live topics beside a service skip its own`() {
        val s = NotifySettings(ntfyServer = "https://ntfy.example", ntfyTopic = "homelab, glenn, backup")
        assertEquals(listOf("homelab", "glenn"), s.liveTopicsBeside(svc))
    }

    @Test fun `no live server means no live chips`() {
        assertEquals(emptyList<String>(), NotifySettings(ntfyTopic = "homelab").liveTopicsBeside(svc))
    }
}
