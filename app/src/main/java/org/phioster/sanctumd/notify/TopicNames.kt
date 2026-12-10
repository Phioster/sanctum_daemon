package org.phioster.sanctumd.notify

import org.phioster.sanctumd.model.NotifySettings
import org.phioster.sanctumd.model.liveTopics
import org.phioster.sanctumd.net.maskTopic

/**
 * How a pushed message names its topic in the notification title. The first live-push topic needs
 * no prefix. Further live topics on a token-protected server show their name in full: there the
 * name is no secret. Every other topic (often an open ntfy.sh topic, where the name IS the access
 * secret) shows only a masked prefix, so the lock screen never leaks it.
 */
class TopicNames(settings: NotifySettings) {
    private val live = if (settings.live) settings.liveTopics() else emptyList()
    private val protected = settings.ntfyToken.isNotBlank()

    /** The prefix for [topic], or null for none. */
    fun prefix(topic: String): String? = when {
        topic.isBlank() || topic == live.firstOrNull() -> null
        topic in live && protected -> topic
        else -> maskTopic(topic)
    }
}
