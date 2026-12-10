package org.phioster.sanctumd.model

import kotlinx.serialization.Serializable

/** User preferences for background notifications. */
@Serializable
data class NotifySettings(
    val enabled: Boolean = false,
    val newMedia: Boolean = true, // Jellyfin: newly added items
    val imports: Boolean = true, // Radarr/Sonarr/Lidarr: download imported
    val requests: Boolean = true, // Seerr: new pending requests
    val health: Boolean = false, // Radarr/Sonarr/Lidarr: health warnings/errors
    val lowDisk: Boolean = true, // a media disk drops below [lowDiskGb] free
    val lowDiskGb: Int = 15,
    val intervalMin: Int = 15, // background check interval (WorkManager min is 15)

    // Live push: Sanctumd subscribes directly to a topic on the user's ntfy server.
    val live: Boolean = false,
    val ntfyServer: String = "", // e.g. https://ntfy.sh or https://ntfy.myhomelab.xyz
    val ntfyTopic: String = "", // e.g. alerts, or several: "alerts, backups" (see liveTopics)
    val ntfyToken: String = "", // optional ntfy access token (tk_...)
)

/** The live-push topics: [NotifySettings.ntfyTopic] split at commas or spaces, empty parts and repeats dropped.
 *  Kept as one string so settings saved before multiple topics existed load unchanged. */
fun NotifySettings.liveTopics(): List<String> =
    ntfyTopic.split(',', ' ').map { it.trim() }.filter { it.isNotBlank() }.distinct()

/** These settings with the live-push fields as typed on the settings screen, tidied for saving. */
fun NotifySettings.withLiveDraft(server: String, topics: String, token: String): NotifySettings =
    copy(ntfyServer = server.trim().trimEnd('/'), ntfyTopic = copy(ntfyTopic = topics).liveTopics().joinToString(", "), ntfyToken = token.trim())

/** Live-push topics a ntfy service shows beside its own (as "live · …" chips and in its topic count),
 *  leaving out any it already lists itself. None while no live server is set. */
fun NotifySettings.liveTopicsBeside(config: ServiceConfig): List<String> =
    if (ntfyServer.isBlank()) emptyList() else liveTopics().filter { it !in config.topics }
