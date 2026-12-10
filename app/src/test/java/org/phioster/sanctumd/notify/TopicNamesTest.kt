package org.phioster.sanctumd.notify

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.phioster.sanctumd.model.NotifySettings

class TopicNamesTest {
    private val withToken = TopicNames(NotifySettings(live = true, ntfyServer = "https://n.example", ntfyTopic = "alerts, backups", ntfyToken = "tk_1"))

    @Test fun `the first live topic needs no prefix`() { assertNull(withToken.prefix("alerts")) }

    @Test fun `further live topics on a protected server show in full`() { assertEquals("backups", withToken.prefix("backups")) }

    @Test fun `any other topic stays masked`() { assertEquals("open••••••", withToken.prefix("openrandom123")) }

    /** Without a token the live server is open too, so its names are secrets as well. */
    @Test fun `live topics without a token stay masked`() {
        val open = TopicNames(NotifySettings(live = true, ntfyServer = "https://ntfy.sh", ntfyTopic = "alerts, backups123"))
        assertEquals("back••••••", open.prefix("backups123"))
    }
}
