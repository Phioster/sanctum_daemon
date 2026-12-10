package org.phioster.sanctumd.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.phioster.sanctumd.data.ServiceStore
import org.phioster.sanctumd.model.ServiceConfig
import org.phioster.sanctumd.model.ServiceType
import org.phioster.sanctumd.model.ServiceStatus
import org.phioster.sanctumd.model.liveTopicsBeside
import org.phioster.sanctumd.model.ArrDetail
import org.phioster.sanctumd.model.ArrEpisode
import org.phioster.sanctumd.model.ArrHistoryItem
import org.phioster.sanctumd.model.ArrLibraryItem
import org.phioster.sanctumd.model.ArrLookupItem
import org.phioster.sanctumd.model.ArrMissingItem
import org.phioster.sanctumd.model.ArrProfile
import org.phioster.sanctumd.model.ArrQueueItem
import org.phioster.sanctumd.model.ArrRelease
import org.phioster.sanctumd.model.NzbHistoryEntry
import org.phioster.sanctumd.model.NzbQueueItem
import org.phioster.sanctumd.model.ProwlarrCategory
import org.phioster.sanctumd.model.ProwlarrHistoryItem
import org.phioster.sanctumd.model.ProwlarrIndexerItem
import org.phioster.sanctumd.model.ProwlarrRelease
import org.phioster.sanctumd.model.ProwlarrSystemInfo
import org.phioster.sanctumd.model.ProwlarrTaskItem
import org.phioster.sanctumd.model.SeerrIssueItem
import org.phioster.sanctumd.model.SeerrRequestItem
import org.phioster.sanctumd.net.arrAdd
import org.phioster.sanctumd.net.arrAlbums
import org.phioster.sanctumd.net.arrTracks
import org.phioster.sanctumd.net.arrCutoff
import org.phioster.sanctumd.net.arrDelete
import org.phioster.sanctumd.net.arrDetail
import org.phioster.sanctumd.net.arrEpisodes
import org.phioster.sanctumd.net.arrGrab
import org.phioster.sanctumd.net.arrHistory
import org.phioster.sanctumd.net.arrCalendar
import org.phioster.sanctumd.net.arrLibrary
import org.phioster.sanctumd.net.arrManualImportExecute
import org.phioster.sanctumd.net.arrManualImportScan
import org.phioster.sanctumd.net.arrReleases
import org.phioster.sanctumd.net.arrSearchAll
import org.phioster.sanctumd.net.arrSystem
import org.phioster.sanctumd.net.serviceSearch
import org.phioster.sanctumd.net.seerrTitleExtras
import org.phioster.sanctumd.net.arrLibrarySearch
import org.phioster.sanctumd.net.arrLookup
import org.phioster.sanctumd.net.arrMetadataProfiles
import org.phioster.sanctumd.net.arrProfiles
import org.phioster.sanctumd.net.arrRootFolders
import org.phioster.sanctumd.net.arrMissing
import org.phioster.sanctumd.net.arrQueue
import org.phioster.sanctumd.net.arrQueueRemove
import org.phioster.sanctumd.net.arrSearchItem
import org.phioster.sanctumd.net.clearJellyfinSession
import org.phioster.sanctumd.net.fetchStatus
import org.phioster.sanctumd.net.nzbgetHistory
import org.phioster.sanctumd.net.nzbgetQueue
import org.phioster.sanctumd.net.nzbServerDetails
import org.phioster.sanctumd.net.runNzbAppendUrl
import org.phioster.sanctumd.net.runNzbEditQueue
import org.phioster.sanctumd.net.runNzbRate
import org.phioster.sanctumd.net.seerrApprove
import org.phioster.sanctumd.net.seerrDecline
import org.phioster.sanctumd.net.seerrAddComment
import org.phioster.sanctumd.net.seerrDeleteIssueById
import org.phioster.sanctumd.net.seerrDiscover
import org.phioster.sanctumd.net.seerrIssueDetail
import org.phioster.sanctumd.net.seerrMediaDetail
import org.phioster.sanctumd.net.seerrRequestStats
import org.phioster.sanctumd.net.seerrUsers
import org.phioster.sanctumd.net.seerrIssues
import org.phioster.sanctumd.net.seerrRequest
import org.phioster.sanctumd.net.seerrRequests
import org.phioster.sanctumd.net.seerrSearch
import org.phioster.sanctumd.net.seerrSeasons
import org.phioster.sanctumd.net.seerrSetIssueStatus
import org.phioster.sanctumd.net.jellyfinActivity
import org.phioster.sanctumd.net.jellyfinCreateUser
import org.phioster.sanctumd.net.jellyfinDevices
import org.phioster.sanctumd.net.jellyfinDeleteUser
import org.phioster.sanctumd.net.jellyfinItemDetail
import org.phioster.sanctumd.net.jellyfinItems
import org.phioster.sanctumd.net.jellyfinLatest
import org.phioster.sanctumd.net.jellyfinAddLibrary
import org.phioster.sanctumd.net.jellyfinAddLibraryPath
import org.phioster.sanctumd.net.jellyfinAddTuner
import org.phioster.sanctumd.net.jellyfinAddXmltvProvider
import org.phioster.sanctumd.net.jellyfinChannels
import org.phioster.sanctumd.net.jellyfinDeleteProvider
import org.phioster.sanctumd.net.jellyfinDeleteTuner
import org.phioster.sanctumd.net.jellyfinLiveTv
import org.phioster.sanctumd.net.jellyfinDeleteLibrary
import org.phioster.sanctumd.net.jellyfinInstallPackage
import org.phioster.sanctumd.net.jellyfinLibraries
import org.phioster.sanctumd.net.jellyfinLibraryViews
import org.phioster.sanctumd.net.jellyfinLogContent
import org.phioster.sanctumd.net.jellyfinLogFiles
import org.phioster.sanctumd.net.jellyfinPackages
import org.phioster.sanctumd.net.jellyfinPlugins
import org.phioster.sanctumd.net.jellyfinRemoveLibraryPath
import org.phioster.sanctumd.net.jellyfinRenameLibrary
import org.phioster.sanctumd.net.jellyfinSetPluginEnabled
import org.phioster.sanctumd.net.jellyfinUninstallPlugin
import org.phioster.sanctumd.net.jellyfinResume
import org.phioster.sanctumd.net.jellyfinScanItem
import org.phioster.sanctumd.net.jellyfinSetPassword
import org.phioster.sanctumd.net.jellyfinSetPolicy
import org.phioster.sanctumd.net.jellyfinPlayCommand
import org.phioster.sanctumd.net.jellyfinRestart
import org.phioster.sanctumd.net.jellyfinRunTask
import org.phioster.sanctumd.net.jellyfinSendMessage
import org.phioster.sanctumd.net.jellyfinSessions
import org.phioster.sanctumd.net.jellyfinSystemInfo
import org.phioster.sanctumd.net.jellyfinTasks
import org.phioster.sanctumd.net.jellyfinUsers
import org.phioster.sanctumd.net.runJellyfinScan
import org.phioster.sanctumd.net.runNzbgetPause
import org.phioster.sanctumd.net.runNzbgetResume
import org.phioster.sanctumd.net.arrPushRelease
import org.phioster.sanctumd.net.prowlarrCategories
import org.phioster.sanctumd.net.prowlarrGrab
import org.phioster.sanctumd.net.prowlarrHistory
import org.phioster.sanctumd.net.prowlarrIndexers
import org.phioster.sanctumd.net.prowlarrSearch
import org.phioster.sanctumd.net.prowlarrSystem
import org.phioster.sanctumd.net.prowlarrTasks
import org.phioster.sanctumd.net.prowlarrTestIndexer
import org.phioster.sanctumd.net.prowlarrDeleteIndexer
import org.phioster.sanctumd.net.prowlarrToggleIndexer
import org.phioster.sanctumd.net.runProwlarrTestAll
import org.phioster.sanctumd.net.runSearchMissing

/** Where a launcher shortcut wants to navigate. [serviceId] is set for kind "service". */
data class PendingRoute(val kind: String, val serviceId: String? = null, val itemId: String? = null)

class DashboardViewModel(app: Application) : AndroidViewModel(app) {

    // Home navigation state lives here (not in composables) so it survives when HomeShell
    // leaves composition. Otherwise back from a service always lands on the first tab.
    val homeTab = androidx.compose.runtime.mutableIntStateOf(0)

    /** Bumped by pull-to-refresh on a dashboard tab; dashboard cards key their data
     *  load on it, so incrementing forces every card to reload. */
    val dashRefreshTick = androidx.compose.runtime.mutableIntStateOf(0)

    // Per-card data cache so switching dashboard tabs doesn't refetch. Keyed by "cardId#field";
    // invalidated per card via cardDataTick (only pull-to-refresh bumps dashRefreshTick).
    val cardDataCache = HashMap<String, Any?>()
    val cardDataTick = HashMap<String, Int>()

    /** A pending navigation from a launcher shortcut, consumed once by the UI. */
    private val _pendingRoute = MutableStateFlow<PendingRoute?>(null)
    val pendingRoute: StateFlow<PendingRoute?> = _pendingRoute.asStateFlow()
    fun setRoute(route: PendingRoute?) { _pendingRoute.value = route }
    fun consumeRoute() { _pendingRoute.value = null }

    private val bundleJson = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }

    /** Serialize services + notify settings + dashboard layout and encrypt them with
     *  [password] into a portable file (see [org.phioster.sanctumd.security.PortableCrypto]). */
    suspend fun exportConfig(password: String): ByteArray {
        val bundle = org.phioster.sanctumd.model.ConfigBundle(
            services = _services.value,
            notify = notifyStore.currentSettings(),
            tabs = _tabs.value,
        )
        val plain = bundleJson.encodeToString(org.phioster.sanctumd.model.ConfigBundle.serializer(), bundle)
        return org.phioster.sanctumd.security.PortableCrypto.encrypt(plain, password)
    }

    /** Decrypt + apply an exported bundle, replacing the current config. Returns the
     *  number of services imported, or a failure (wrong password / bad file). */
    suspend fun importConfig(data: ByteArray, password: String): Result<Int> = runCatching {
        val plain = org.phioster.sanctumd.security.PortableCrypto.decrypt(data, password)
        val bundle = bundleJson.decodeFromString(org.phioster.sanctumd.model.ConfigBundle.serializer(), plain)
        store.save(bundle.services)
        notifyStore.save(bundle.notify)
        dashStore.save(bundle.tabs)
        val ctx = getApplication<Application>()
        if (bundle.notify.enabled) org.phioster.sanctumd.notify.Notifications.schedule(ctx, bundle.notify.intervalMin)
        else org.phioster.sanctumd.notify.Notifications.cancel(ctx)
        org.phioster.sanctumd.notify.NtfyStreamService.restart(ctx)
        bundle.services.size
    }

    /** Set when navigating away from inside the Services drawer; HomeShell reopens it once on return. */
    var reopenDrawer: Boolean = false

    /** True until the "open on the services list" preference has been honoured for this launch. */
    var startScreenPending: Boolean = true

    /** App-lock session state: survives rotation (VM outlives the activity), reset on process death. */
    val unlocked = androidx.compose.runtime.mutableStateOf(false)

    private val store = ServiceStore(app)
    private val dashStore = org.phioster.sanctumd.data.DashboardStore(app)
    private val notifyStore = org.phioster.sanctumd.data.NotifyStore(app)
    private val downloadStore = org.phioster.sanctumd.data.DownloadStore(app)
    private val statsHistoryStore = org.phioster.sanctumd.data.StatsHistoryStore(app)

    /** Live offline-download registry (itemId -> entry) for the downloads UI + detail button state. */
    val downloads: kotlinx.coroutines.flow.Flow<Map<String, org.phioster.sanctumd.model.DownloadEntry>> = downloadStore.downloads

    val notifySettings: StateFlow<org.phioster.sanctumd.model.NotifySettings> =
        notifyStore.settings.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, org.phioster.sanctumd.model.NotifySettings())

    /** Persists notification prefs; (re)schedules the poller and starts/stops the live-push service. */
    fun saveNotifySettings(s: org.phioster.sanctumd.model.NotifySettings) {
        viewModelScope.launch {
            notifyStore.save(s)
            val ctx = getApplication<Application>()
            if (s.enabled) org.phioster.sanctumd.notify.Notifications.schedule(ctx, s.intervalMin)
            else org.phioster.sanctumd.notify.Notifications.cancel(ctx)
            // Restart so the stream re-evaluates all subscriptions (settings topic +
            // NTFY-service topics); it stops itself when none remain.
            org.phioster.sanctumd.notify.NtfyStreamService.restart(ctx)
        }
    }

    private val _services = MutableStateFlow<List<ServiceConfig>>(emptyList())
    val services: StateFlow<List<ServiceConfig>> = _services.asStateFlow()

    // Becomes true after the first load from the store, so the UI can tell "empty" from "not loaded yet".
    private val _servicesLoaded = MutableStateFlow(false)
    val servicesLoaded: StateFlow<Boolean> = _servicesLoaded.asStateFlow()

    /** True after a cross-device restore: the encrypted services blob exists but its Keystore key doesn't. */
    val servicesUnreadable: StateFlow<Boolean> = store.decryptFailed

    /** Drop the unreadable blob so the user can re-add their services. */
    fun clearUnreadableServices() = viewModelScope.launch { store.clearUnreadable() }

    /**
     * null while the setting is still being read. The gate must not treat "not yet known" as
     * "not locked": with `false` as the initial value the protected screen composed on every cold
     * start and the lock only slid in front of it afterwards.
     */
    val appLock: StateFlow<Boolean?> =
        dashStore.appLock.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, null)

    fun setAppLock(enabled: Boolean) = viewModelScope.launch { dashStore.setAppLock(enabled) }

    /** Safe mode. Mirrored into [org.phioster.sanctumd.net.SafeMode] because the guard sits
     *  in plain suspend functions that have no access to a store or a scope. */
    val safeMode: StateFlow<Boolean> =
        dashStore.safeMode.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, false)

    init {
        viewModelScope.launch {
            dashStore.safeMode.collect { org.phioster.sanctumd.net.SafeMode.enabled = it }
        }
    }

    fun setSafeMode(enabled: Boolean) = viewModelScope.launch {
        org.phioster.sanctumd.net.SafeMode.enabled = enabled // takes effect before the write lands
        dashStore.setSafeMode(enabled)
    }

    /** null until loaded; then true once the first-run onboarding is completed/dismissed. */
    val onboardingDone: StateFlow<Boolean?> =
        dashStore.onboardingDone.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, null)

    fun setOnboardingDone(done: Boolean) = viewModelScope.launch { dashStore.setOnboardingDone(done) }

    /** When true, adult / XXX content is filtered out of Jellyfin browsing and Seerr discovery. */
    val hideAdult: StateFlow<Boolean> =
        dashStore.hideAdult.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, false)

    fun setHideAdult(enabled: Boolean) = viewModelScope.launch { dashStore.setHideAdult(enabled) }

    /** Country the streaming availability on detail screens is read for; "" follows the device. */
    val watchRegion: StateFlow<String> =
        dashStore.watchRegion.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, "")

    fun setWatchRegion(code: String) = viewModelScope.launch { dashStore.setWatchRegion(code) }

    /** Dashboard gestures: tab-swipe (upper area) + drawer-open swipe (bottom band, fraction ≤ 0.5). */
    val swipeTabs: StateFlow<Boolean> =
        dashStore.swipeTabs.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, true)
    val swipeDrawer: StateFlow<Boolean> =
        dashStore.swipeDrawer.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, true)
    val drawerBand: StateFlow<Float> =
        dashStore.drawerBand.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, 0.4f)
    val downloadsWifiOnly: StateFlow<Boolean> =
        dashStore.downloadsWifiOnly.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, false)

    val playerSwipeMagnitude: StateFlow<Float> =
        dashStore.playerSwipeMagnitude.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, 1.5f)
    val playerSwipeMargin: StateFlow<Float> =
        dashStore.playerSwipeMargin.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, 0f)
    fun setPlayerSwipeMagnitude(v: Float) = viewModelScope.launch { dashStore.setPlayerSwipeMagnitude(v) }
    fun setPlayerSwipeMargin(v: Float) = viewModelScope.launch { dashStore.setPlayerSwipeMargin(v) }

    /** Playback preferences (track languages, subtitle look, autoplay, segment skipping, resume). */
    /** Where the last manual import was scanned; the folder browser opens there. */
    val lastImportPath: StateFlow<String> =
        dashStore.lastImportPath.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, "")
    fun rememberImportPath(path: String) { viewModelScope.launch { dashStore.setLastImportPath(path) } }

    val audioLanguage: StateFlow<String> =
        dashStore.audioLanguage.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, "de")
    val subtitleLanguage: StateFlow<String> =
        dashStore.subtitleLanguage.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, "de")
    val subtitleMode: StateFlow<String> =
        dashStore.subtitleMode.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, "forced")
    val subtitleScale: StateFlow<Float> =
        dashStore.subtitleScale.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, 1f)
    val autoplayNext: StateFlow<Boolean> =
        dashStore.autoplayNext.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, true)
    val autoSkipSegments: StateFlow<Boolean> =
        dashStore.autoSkipSegments.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, false)
    val askResume: StateFlow<Boolean> =
        dashStore.askResume.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, true)
    val ambientGlow: StateFlow<Boolean> =
        dashStore.ambientGlow.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, true)
    fun setAmbientGlow(v: Boolean) = viewModelScope.launch { dashStore.setAmbientGlow(v) }
    fun setAudioLanguage(v: String) = viewModelScope.launch { dashStore.setAudioLanguage(v) }
    fun setSubtitleLanguage(v: String) = viewModelScope.launch { dashStore.setSubtitleLanguage(v) }
    fun setSubtitleMode(v: String) = viewModelScope.launch { dashStore.setSubtitleMode(v) }
    fun setSubtitleScale(v: Float) = viewModelScope.launch { dashStore.setSubtitleScale(v) }
    fun setAutoplayNext(v: Boolean) = viewModelScope.launch { dashStore.setAutoplayNext(v) }
    fun setAutoSkipSegments(v: Boolean) = viewModelScope.launch { dashStore.setAutoSkipSegments(v) }
    fun setAskResume(v: Boolean) = viewModelScope.launch { dashStore.setAskResume(v) }
    val nextEpisodeLead: StateFlow<Int> =
        dashStore.nextEpisodeLead.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, 45)
    fun setNextEpisodeLead(v: Int) = viewModelScope.launch { dashStore.setNextEpisodeLead(v) }

    /** Intro/outro segments for an item (native MediaSegments, else the Intro Skipper plugin). */
    suspend fun jellyfinSegments(config: ServiceConfig, itemId: String) =
        org.phioster.sanctumd.net.jellyfinMediaSegments(config, itemId)
    /** The episode that follows [itemId] in its series, or null. */
    suspend fun jellyfinNextEpisode(config: ServiceConfig, itemId: String) =
        org.phioster.sanctumd.net.jellyfinNextEpisode(config, itemId)
    fun setDownloadsWifiOnly(enabled: Boolean) = viewModelScope.launch { dashStore.setDownloadsWifiOnly(enabled) }
    val smartDownloads: StateFlow<Boolean> =
        dashStore.smartDownloads.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, false)
    val smartDownloadCount: StateFlow<Int> =
        dashStore.smartDownloadCount.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, 3)
    fun setSmartDownloads(enabled: Boolean) = viewModelScope.launch {
        dashStore.setSmartDownloads(enabled)
        if (enabled) runSmartDownloadsNow()
    }
    fun setSmartDownloadCount(n: Int) = viewModelScope.launch { dashStore.setSmartDownloadCount(n); runSmartDownloadsNow() }
    /** One smart-downloads pass, in the view model's scope so leaving the screen doesn't cut it off. */
    fun runSmartDownloads() = viewModelScope.launch { runSmartDownloadsNow() }
    private suspend fun runSmartDownloadsNow() = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        runCatching { org.phioster.sanctumd.service.SmartDownloads.run(getApplication()) }
    }
    fun forgetSmartSeries(serverId: String, seriesId: String) = viewModelScope.launch {
        org.phioster.sanctumd.service.SmartDownloads.untrack(getApplication(), serverId, seriesId)
    }
    fun forgetSmartServer(serverId: String) = viewModelScope.launch {
        org.phioster.sanctumd.service.SmartDownloads.untrackServer(getApplication(), serverId)
    }
    val downloadsDeleteWatched: StateFlow<Boolean> =
        dashStore.downloadsDeleteWatched.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, false)
    fun setDownloadsDeleteWatched(enabled: Boolean) = viewModelScope.launch { dashStore.setDownloadsDeleteWatched(enabled) }
    val hiddenLibraries: StateFlow<Map<String, List<String>>> =
        dashStore.hiddenLibraries.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, emptyMap())
    fun setHiddenLibraries(serviceId: String, hidden: List<String>) = viewModelScope.launch { dashStore.setHiddenLibraries(serviceId, hidden) }

    val mediaRowStyles: StateFlow<Map<String, org.phioster.sanctumd.model.MediaRowStyle>> =
        dashStore.mediaRowStyles.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, emptyMap())
    fun setMediaRowStyle(rowKey: String, style: org.phioster.sanctumd.model.MediaRowStyle) = viewModelScope.launch { dashStore.setMediaRowStyle(rowKey, style) }

    fun setSwipeTabs(enabled: Boolean) = viewModelScope.launch { dashStore.setSwipeTabs(enabled) }
    fun setSwipeDrawer(enabled: Boolean) = viewModelScope.launch { dashStore.setSwipeDrawer(enabled) }
    fun setDrawerBand(fraction: Float) = viewModelScope.launch { dashStore.setDrawerBand(fraction) }

    private val _statuses = MutableStateFlow<Map<String, ServiceStatus>>(emptyMap())
    val statuses: StateFlow<Map<String, ServiceStatus>> = _statuses.asStateFlow()

    private val _tabs = MutableStateFlow<List<org.phioster.sanctumd.model.DashTab>>(emptyList())
    val tabs: StateFlow<List<org.phioster.sanctumd.model.DashTab>> = _tabs.asStateFlow()

    init {
        viewModelScope.launch {
            store.services.collect { list ->
                _services.value = list
                _servicesLoaded.value = true
                refreshAll()
            }
        }
        // Cards keep their ids in demo mode, so their cached data would show the other world.
        viewModelScope.launch {
            org.phioster.sanctumd.demo.DemoMode.enabled.drop(1).collect {
                cardDataCache.clear()
                cardDataTick.clear()
                dashRefreshTick.intValue++
            }
        }
        viewModelScope.launch {
            dashStore.tabs.collect { list ->
                _tabs.value = if (list.isEmpty()) listOf(defaultHomeTab()) else list
            }
        }
    }

    private fun defaultHomeTab() = org.phioster.sanctumd.model.DashTab(
        id = java.util.UUID.randomUUID().toString(),
        name = "Home",
        cards = emptyList(),
    )

    private fun persistTabs(list: List<org.phioster.sanctumd.model.DashTab>) {
        _tabs.value = list
        viewModelScope.launch { dashStore.save(list) }
    }

    fun addTab(name: String, icon: String = "", accent: Long = 0) {
        persistTabs(_tabs.value + org.phioster.sanctumd.model.DashTab(java.util.UUID.randomUUID().toString(), name.ifBlank { "Tab" }, icon = icon, accent = accent))
    }

    fun setTabIcon(tabId: String, icon: String) {
        persistTabs(_tabs.value.map { if (it.id == tabId) it.copy(icon = icon) else it })
    }

    fun setTabAccent(tabId: String, accent: Long) {
        persistTabs(_tabs.value.map { if (it.id == tabId) it.copy(accent = accent) else it })
    }

    fun moveTab(tabId: String, direction: Int): Int {
        val (moved, target) = _tabs.value.movedTab(tabId, direction)
            ?: return _tabs.value.indexOfFirst { it.id == tabId }
        persistTabs(moved)
        return target
    }

    fun removeTab(tabId: String) {
        val list = _tabs.value.filterNot { it.id == tabId }
        persistTabs(list.ifEmpty { listOf(defaultHomeTab()) })
    }

    fun renameTab(tabId: String, name: String) {
        persistTabs(_tabs.value.map { if (it.id == tabId) it.copy(name = name.ifBlank { it.name }) else it })
    }

    fun addCard(tabId: String, type: org.phioster.sanctumd.model.CardType, serviceId: String) {
        val card = org.phioster.sanctumd.model.DashCard(java.util.UUID.randomUUID().toString(), type, serviceId)
        persistTabs(_tabs.value.withCardAdded(tabId, card))
    }

    fun removeCard(tabId: String, cardId: String) {
        forgetCard(cardId)
        persistTabs(_tabs.value.withCardRemoved(tabId, cardId))
    }

    /** Drop a card's cached data + tick so a removed card doesn't linger in the cache. */
    private fun forgetCard(cardId: String) {
        cardDataCache.keys.removeAll { it.startsWith("$cardId#") }
        cardDataTick.remove(cardId)
    }

    fun updateCard(tabId: String, cardId: String, title: String, count: Int, accent: Long, icon: String, posterSize: String, background: Boolean, theme: String, density: String) {
        persistTabs(_tabs.value.withCardUpdated(tabId, cardId, title, count, accent, icon, posterSize, background, theme, density))
    }

    /** Cards and tabs with a fixed colour; they ignore a theme change, which can leave odd mixes. */
    fun customColourCount(): Int = _tabs.value.sumOf { t -> t.cards.count { it.accent != 0L } + (if (t.accent != 0L) 1 else 0) }

    /** Every card and tab back to "follows the theme". */
    fun resetColoursToTheme() {
        persistTabs(_tabs.value.map { t -> t.copy(accent = 0, cards = t.cards.map { it.copy(accent = 0) }) })
    }

    fun moveCard(tabId: String, cardId: String, direction: Int) {
        persistTabs(_tabs.value.movedCard(tabId, cardId, direction))
    }

    fun refreshAll() {
        _services.value.forEach { config ->
            viewModelScope.launch {
                setStatus(config.id, ServiceStatus.Loading)
                setStatus(config.id, fetchStatus(config, notifySettings.value.liveTopicsBeside(config)))
            }
        }
    }

    /** Like [refreshAll] but suspends until every service status has reloaded, so a
     *  pull-to-refresh spinner can stay up until the work is actually done. */
    suspend fun refreshAllSuspend() = kotlinx.coroutines.coroutineScope {
        _services.value.forEach { config ->
            launch {
                setStatus(config.id, ServiceStatus.Loading)
                setStatus(config.id, fetchStatus(config, notifySettings.value.liveTopicsBeside(config)))
            }
        }
    }

    /** Adds a new service or replaces an existing one with the same id. */
    fun upsertService(config: ServiceConfig) {
        clearJellyfinSession(config.id)
        viewModelScope.launch {
            val list = _services.value
            val idx = list.indexOfFirst { it.id == config.id }
            val updated = if (idx >= 0) list.toMutableList().apply { this[idx] = config } else list + config
            store.save(updated)
            // The ntfy stream snapshots its subscriptions on start. Re-read them.
            if (config.type == org.phioster.sanctumd.model.ServiceType.NTFY) {
                org.phioster.sanctumd.notify.NtfyStreamService.restart(getApplication())
            }
        }
    }

    fun removeService(id: String) {
        viewModelScope.launch {
            val wasNtfy = _services.value.firstOrNull { it.id == id }?.type == org.phioster.sanctumd.model.ServiceType.NTFY
            store.save(_services.value.filterNot { it.id == id })
            if (wasNtfy) org.phioster.sanctumd.notify.NtfyStreamService.restart(getApplication())
        }
    }

    suspend fun ntfyMessages(config: ServiceConfig, topic: String): List<org.phioster.sanctumd.model.NtfyMessage> =
        org.phioster.sanctumd.net.ntfyHistory(config, topic)

    suspend fun runShortcut(config: ServiceConfig, sc: org.phioster.sanctumd.model.HttpShortcut): String =
        org.phioster.sanctumd.net.runHttpShortcut(config, sc)

    /** Reorder a service card. [direction] = -1 to move up, +1 to move down. */
    fun moveService(id: String, direction: Int) {
        viewModelScope.launch {
            val list = _services.value.toMutableList()
            val idx = list.indexOfFirst { it.id == id }
            val target = idx + direction
            if (idx < 0 || target < 0 || target >= list.size) return@launch
            list[idx] = list[target].also { list[target] = list[idx] }
            store.save(list)
        }
    }

    /** Move [id] so it lands directly where [targetId] sits. The primitive behind drag & drop.
     *  Reordering works on the global list, so a drag inside a group leaves other groups alone. */
    fun moveServiceTo(id: String, targetId: String) {
        viewModelScope.launch {
            val list = _services.value.toMutableList()
            val from = list.indexOfFirst { it.id == id }
            val to = list.indexOfFirst { it.id == targetId }
            if (from < 0 || to < 0 || from == to) return@launch
            list.add(to, list.removeAt(from))
            store.save(list)
        }
    }

    /** Assign a service to a group ("" = ungrouped). */
    fun setServiceGroup(id: String, group: String) {
        viewModelScope.launch {
            store.save(_services.value.map { if (it.id == id) it.copy(group = group.trim()) else it })
        }
    }

    /** Pin/unpin a service to the top of the list. */
    fun setServicePinned(id: String, pinned: Boolean) {
        viewModelScope.launch {
            store.save(_services.value.map { if (it.id == id) it.copy(pinned = pinned) else it })
        }
    }

    /** Services-list presentation + which surface the app opens on. */
    val serviceViewMode: StateFlow<String> =
        dashStore.serviceViewMode.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, "cards")
    fun setServiceViewMode(v: String) = viewModelScope.launch { dashStore.setServiceViewMode(v) }
    val collapsedGroups: StateFlow<Set<String>> =
        dashStore.collapsedGroups.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, emptySet())
    fun toggleGroupCollapsed(group: String) = viewModelScope.launch {
        val cur = collapsedGroups.value
        dashStore.setCollapsedGroups(if (group in cur) cur - group else cur + group)
    }
    val startScreen: StateFlow<String> =
        dashStore.startScreen.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, "dashboard")
    fun setStartScreen(v: String) = viewModelScope.launch { dashStore.setStartScreen(v) }

    /** One-off connection test used by the Add-service screen. */
    suspend fun test(config: ServiceConfig): ServiceStatus = fetchStatus(config)

    /** Live status (key stat numbers) for a Statistics card. */
    suspend fun serviceStats(config: ServiceConfig): ServiceStatus = fetchStatus(config)

    /** Watch-time leaderboard (needs the Jellyfin Playback Reporting plugin). */
    suspend fun jellyfinTopWatchers(config: ServiceConfig): List<org.phioster.sanctumd.model.JellyWatchStat> =
        org.phioster.sanctumd.net.jellyfinTopWatchers(config)
    suspend fun jellyfinWatchers(config: ServiceConfig): List<org.phioster.sanctumd.model.JellyWatcher> =
        org.phioster.sanctumd.net.jellyfinWatchers(config)
    suspend fun jellyfinWatcherTitles(config: ServiceConfig, userId: String): List<org.phioster.sanctumd.model.JellyWatchedTitle> =
        org.phioster.sanctumd.net.jellyfinWatcherTitles(config, userId)

    /** Triggers a Jellyfin library scan; returns a result line for the UI. */
    suspend fun jellyfinScan(config: ServiceConfig): String = runJellyfinScan(config)
    suspend fun jellyfinSessionList(config: ServiceConfig): List<org.phioster.sanctumd.model.JellySession> = jellyfinSessions(config)
    suspend fun jellyfinUserList(config: ServiceConfig): List<org.phioster.sanctumd.model.JellyUser> = jellyfinUsers(config)
    suspend fun jellyfinControl(config: ServiceConfig, sessionId: String, cmd: String): String =
        jellyfinPlayCommand(config, sessionId, cmd)
    suspend fun jellyfinMessage(config: ServiceConfig, sessionId: String, text: String): String =
        jellyfinSendMessage(config, sessionId, text)
    suspend fun jellyfinInfo(config: ServiceConfig): org.phioster.sanctumd.model.JellySystemInfo = jellyfinSystemInfo(config)
    suspend fun jellyfinTaskList(config: ServiceConfig): List<org.phioster.sanctumd.model.JellyTask> = jellyfinTasks(config)
    suspend fun jellyfinRunTaskById(config: ServiceConfig, taskId: String): String = jellyfinRunTask(config, taskId)
    suspend fun jellyfinActivityLog(config: ServiceConfig): List<org.phioster.sanctumd.model.JellyActivity> = jellyfinActivity(config)
    suspend fun jellyfinRestartServer(config: ServiceConfig): String = jellyfinRestart(config)
    suspend fun jellyfinDeviceList(config: ServiceConfig): List<org.phioster.sanctumd.model.JellyDevice> =
        jellyfinDevices(config)
    suspend fun jellyfinCollectionList(config: ServiceConfig, itemId: String): List<org.phioster.sanctumd.net.JellyCollection> =
        org.phioster.sanctumd.net.jellyfinCollectionsFor(config, itemId)
    suspend fun jellyfinNewCollection(config: ServiceConfig, name: String, itemId: String): String =
        org.phioster.sanctumd.net.jellyfinCreateCollection(config, name, itemId)
    suspend fun jellyfinToggleCollection(config: ServiceConfig, collectionId: String, itemId: String, add: Boolean): String =
        org.phioster.sanctumd.net.jellyfinSetInCollection(config, collectionId, itemId, add)
    suspend fun arrLogLines(config: ServiceConfig, level: String): List<org.phioster.sanctumd.net.ArrLogLine> = org.phioster.sanctumd.net.arrLogs(config, level)
    suspend fun arrBackupList(config: ServiceConfig): List<org.phioster.sanctumd.net.ArrBackup> = org.phioster.sanctumd.net.arrBackups(config)
    suspend fun arrBackupNow(config: ServiceConfig): String = org.phioster.sanctumd.net.arrCreateBackup(config)
    suspend fun arrBackupDelete(config: ServiceConfig, id: Int): String = org.phioster.sanctumd.net.arrDeleteBackup(config, id)
    suspend fun arrExclusionList(config: ServiceConfig): List<org.phioster.sanctumd.net.ArrExclusion> = org.phioster.sanctumd.net.arrExclusions(config)
    suspend fun arrExclusionRemove(config: ServiceConfig, id: Int): String = org.phioster.sanctumd.net.arrRemoveExclusion(config, id)
    suspend fun jellyfinCancelTaskById(config: ServiceConfig, taskId: String): String = org.phioster.sanctumd.net.jellyfinCancelTask(config, taskId)
    suspend fun jellyfinApiKeyList(config: ServiceConfig): List<org.phioster.sanctumd.net.JellyApiKey> = org.phioster.sanctumd.net.jellyfinApiKeys(config)
    suspend fun jellyfinNewApiKey(config: ServiceConfig, app: String): String = org.phioster.sanctumd.net.jellyfinCreateApiKey(config, app)
    suspend fun jellyfinRevokeKey(config: ServiceConfig, token: String): String = org.phioster.sanctumd.net.jellyfinRevokeApiKey(config, token)
    suspend fun jellyfinRemoteCmd(config: ServiceConfig, sessionId: String, command: String): String =
        org.phioster.sanctumd.net.jellyfinRemote(config, sessionId, command)
    suspend fun jellyfinSplit(config: ServiceConfig, itemId: String): String = org.phioster.sanctumd.net.jellyfinSplitVersions(config, itemId)
    suspend fun jellyfinTrack(config: ServiceConfig, sessionId: String, audio: Boolean, index: Int): String =
        org.phioster.sanctumd.net.jellyfinSetTrack(config, sessionId, audio, index)
    suspend fun jellyfinRepoList(config: ServiceConfig): List<org.phioster.sanctumd.net.JellyRepo> = org.phioster.sanctumd.net.jellyfinRepos(config)
    suspend fun jellyfinRepoSave(config: ServiceConfig, repos: List<org.phioster.sanctumd.net.JellyRepo>): String =
        org.phioster.sanctumd.net.jellyfinSaveRepos(config, repos)
    suspend fun jellyfinSubtitleUpload(
        config: ServiceConfig, itemId: String, language: String, format: String, forced: Boolean, hearingImpaired: Boolean, bytes: ByteArray,
    ): String = org.phioster.sanctumd.net.jellyfinUploadSubtitle(config, itemId, language, format, forced, hearingImpaired, bytes)
    suspend fun jellyfinUpcomingList(config: ServiceConfig): List<org.phioster.sanctumd.net.JellyEpisodeLine> =
        org.phioster.sanctumd.net.jellyfinUpcoming(config)
    suspend fun jellyfinMissingList(config: ServiceConfig): List<org.phioster.sanctumd.net.JellyEpisodeLine> =
        org.phioster.sanctumd.net.jellyfinMissing(config)
    suspend fun jellyfinBackupList(config: ServiceConfig): List<org.phioster.sanctumd.net.JellyBackup> =
        org.phioster.sanctumd.net.jellyfinBackups(config)
    suspend fun jellyfinMakeBackup(config: ServiceConfig, metadata: Boolean, trickplay: Boolean, subtitles: Boolean): String =
        org.phioster.sanctumd.net.jellyfinCreateBackup(config, metadata, trickplay, subtitles)
    suspend fun jellyfinRestore(config: ServiceConfig, path: String): String =
        org.phioster.sanctumd.net.jellyfinRestoreBackup(config, path)
    suspend fun jellyfinRemoveDevice(config: ServiceConfig, deviceId: String): String =
        org.phioster.sanctumd.net.jellyfinDeleteDevice(config, deviceId)
    suspend fun jellyfinStorageList(config: ServiceConfig): List<org.phioster.sanctumd.model.JellyStorageFolder> =
        org.phioster.sanctumd.net.jellyfinStorage(config)
    suspend fun jellyfinApproveCode(config: ServiceConfig, code: String, asUserId: String? = null): String =
        org.phioster.sanctumd.net.jellyfinApproveQuickConnect(config, code, asUserId)
    suspend fun jellyfinOwnUserId(config: ServiceConfig): String = org.phioster.sanctumd.net.jellyfinOwnUserId(config)
    suspend fun jellyfinMetadataOf(config: ServiceConfig, itemId: String): org.phioster.sanctumd.net.JellyMetadata =
        org.phioster.sanctumd.net.jellyfinMetadata(config, itemId)
    suspend fun jellyfinSaveMeta(config: ServiceConfig, itemId: String, m: org.phioster.sanctumd.net.JellyMetadata): String =
        org.phioster.sanctumd.net.jellyfinSaveMetadata(config, itemId, m)
    suspend fun jellyfinRemoteImageList(config: ServiceConfig, itemId: String, type: String): List<org.phioster.sanctumd.net.JellyRemoteImage> =
        org.phioster.sanctumd.net.jellyfinRemoteImages(config, itemId, type)
    suspend fun jellyfinPickImage(config: ServiceConfig, itemId: String, type: String, url: String): String =
        org.phioster.sanctumd.net.jellyfinPickRemoteImage(config, itemId, type, url)
    suspend fun jellyfinUploadImageBytes(config: ServiceConfig, itemId: String, type: String, bytes: ByteArray, mime: String): String =
        org.phioster.sanctumd.net.jellyfinUploadImage(config, itemId, type, bytes, mime)
    suspend fun jellyfinRefresh(config: ServiceConfig, itemId: String, mode: org.phioster.sanctumd.model.JellyRefreshMode, replaceImages: Boolean): String =
        org.phioster.sanctumd.net.jellyfinRefreshItem(config, itemId, mode, replaceImages)
    suspend fun jellyfinLibraryList(config: ServiceConfig): List<org.phioster.sanctumd.model.JellyLibrary> =
        jellyfinLibraries(config)
    suspend fun jellyfinAddUser(config: ServiceConfig, name: String, password: String): String =
        jellyfinCreateUser(config, name, password)
    suspend fun jellyfinRemoveUser(config: ServiceConfig, userId: String): String =
        jellyfinDeleteUser(config, userId)
    suspend fun jellyfinUpdatePolicy(
        config: ServiceConfig,
        userId: String,
        admin: Boolean,
        disabled: Boolean,
        allowDownloads: Boolean,
        enableAllFolders: Boolean,
        enabledFolders: List<String>,
    ): String = jellyfinSetPolicy(config, userId, admin, disabled, allowDownloads, enableAllFolders, enabledFolders)
    suspend fun jellyfinResetPassword(config: ServiceConfig, userId: String, newPassword: String): String =
        jellyfinSetPassword(config, userId, newPassword)
    suspend fun jellyfinViews(config: ServiceConfig): List<org.phioster.sanctumd.model.JellyMediaItem> =
        jellyfinLibraryViews(config)
    // Drop adult / XXX items when the 18+ filter is on.
    private fun noAdult(list: List<org.phioster.sanctumd.model.JellyMediaItem>) =
        if (hideAdult.value) list.filterNot { it.adult } else list
    suspend fun jellyfinContinue(config: ServiceConfig): List<org.phioster.sanctumd.model.JellyMediaItem> =
        noAdult(jellyfinResume(config))
    suspend fun jellyfinRecent(config: ServiceConfig, parentId: String? = null): List<org.phioster.sanctumd.model.JellyMediaItem> =
        noAdult(jellyfinLatest(config, parentId))
    suspend fun jellyfinItemList(
        config: ServiceConfig,
        parentId: String,
        seasonNumber: Int? = null,
        sortBy: String = "IsFolder,SortName",
        descending: Boolean = false,
        unwatchedOnly: Boolean = false,
    ): List<org.phioster.sanctumd.model.JellyMediaItem> =
        noAdult(jellyfinItems(config, parentId, seasonNumber, sortBy, descending, unwatchedOnly))
    /** A series' or season's episodes as a play queue, starting at the first unwatched one. */
    suspend fun jellyfinFolderQueue(config: ServiceConfig, id: String, kind: String, seasonNumber: Int?) =
        org.phioster.sanctumd.net.jellyfinFolderQueue(config, id, kind, seasonNumber)
    /** The next unwatched episode of each series in progress (phone media home). */
    suspend fun jellyfinNextUpList(config: ServiceConfig): List<org.phioster.sanctumd.model.JellyMediaItem> =
        noAdult(org.phioster.sanctumd.net.jellyfinNextUp(config))
    suspend fun jellyfinFavoriteList(config: ServiceConfig): List<org.phioster.sanctumd.model.JellyMediaItem> =
        noAdult(org.phioster.sanctumd.net.jellyfinFavorites(config))
    suspend fun jellyfinSetFavorite(config: ServiceConfig, itemId: String, favorite: Boolean) =
        org.phioster.sanctumd.net.jellyfinSetFavorite(config, itemId, favorite)
    /** Which of these items the user has already watched (used to clear finished downloads). */
    suspend fun jellyfinPlayedIds(config: ServiceConfig, ids: List<String>): Set<String> =
        org.phioster.sanctumd.net.jellyfinPlayedIds(config, ids)
    /** Hand an item to another Jellyfin client to play. */
    suspend fun jellyfinPlayOn(config: ServiceConfig, sessionId: String, itemId: String): String =
        org.phioster.sanctumd.net.jellyfinPlayOnSession(config, sessionId, itemId)
    suspend fun jellyfinMediaDetail(config: ServiceConfig, itemId: String): org.phioster.sanctumd.model.JellyMediaDetail =
        jellyfinItemDetail(config, itemId)
    // ---- Playback (streaming + progress reporting) ----
    suspend fun jellyfinPlaybackSource(config: ServiceConfig, itemId: String, maxBitrate: Int? = null): org.phioster.sanctumd.net.PlaybackSource =
        org.phioster.sanctumd.net.jellyfinPlaybackSource(config, itemId, maxBitrate)
    suspend fun jellyfinAlbumTracks(config: ServiceConfig, albumId: String): List<org.phioster.sanctumd.net.MusicTrack> =
        org.phioster.sanctumd.net.jellyfinAlbumTracks(config, albumId)

    suspend fun jellyfinAlbum(config: ServiceConfig, albumId: String): org.phioster.sanctumd.net.MusicAlbum =
        org.phioster.sanctumd.net.jellyfinAlbum(config, albumId)
    suspend fun jellyfinTrack(config: ServiceConfig, itemId: String): org.phioster.sanctumd.net.MusicTrack =
        org.phioster.sanctumd.net.jellyfinTrack(config, itemId)

    /**
     * Fetching a track and handing it to the player belongs here, not in a screen. The detail sheet
     * closes itself before it asks to play, and a rememberCoroutineScope() dies with its composable
     *. So the fetch was cancelled before it ever reached the network, and 1.59.0 had no way to say
     * so. viewModelScope outlives the composition.
     */
    fun playJellyfinTrack(config: ServiceConfig, itemId: String) = viewModelScope.launch {
        val ctx = getApplication<Application>()
        runCatching { org.phioster.sanctumd.net.jellyfinTrack(config, itemId) }
            .onSuccess {
                org.phioster.sanctumd.ui.player.MusicController
                    .play(ctx, listOf(it), 0, config.customHeaders)
            }
            .onFailure {
                org.phioster.sanctumd.ui.player.MusicController
                    .report(ctx, "music: ${it.message ?: it.javaClass.simpleName}", it)
            }
    }

    /**
     * Same for a whole album. See [playJellyfinTrack] for why it is not left to the screen.
     * [startIndex] is which track the tap landed on; the rest of the album follows as the queue,
     * which is what a music player does and what a list of "play just this one" would not.
     */
    suspend fun jellyfinPlaylistList(config: ServiceConfig): List<org.phioster.sanctumd.net.JellyPlaylist> = org.phioster.sanctumd.net.jellyfinPlaylists(config)
    suspend fun jellyfinPlaylistDetailOf(config: ServiceConfig, id: String): org.phioster.sanctumd.net.JellyPlaylistDetail =
        org.phioster.sanctumd.net.jellyfinPlaylistDetail(config, id)
    suspend fun jellyfinPlaylistCreate(config: ServiceConfig, name: String, ids: List<String>): String =
        org.phioster.sanctumd.net.jellyfinCreatePlaylist(config, name, ids)
    suspend fun jellyfinPlaylistAdd(config: ServiceConfig, id: String, ids: List<String>): String = org.phioster.sanctumd.net.jellyfinAddToPlaylist(config, id, ids)
    suspend fun jellyfinPlaylistRemove(config: ServiceConfig, id: String, entryIds: List<String>): String =
        org.phioster.sanctumd.net.jellyfinRemoveFromPlaylist(config, id, entryIds)
    suspend fun jellyfinPlaylistMove(config: ServiceConfig, id: String, entryId: String, to: Int): String =
        org.phioster.sanctumd.net.jellyfinMovePlaylistEntry(config, id, entryId, to)
    suspend fun jellyfinPlaylistUpdate(config: ServiceConfig, id: String, name: String? = null, public: Boolean? = null): String =
        org.phioster.sanctumd.net.jellyfinUpdatePlaylist(config, id, name, public)
    suspend fun jellyfinPlaylistShare(config: ServiceConfig, id: String, userId: String, canEdit: Boolean?): String =
        org.phioster.sanctumd.net.jellyfinSharePlaylist(config, id, userId, canEdit)
    suspend fun jellyfinPlaylistDelete(config: ServiceConfig, id: String): String = org.phioster.sanctumd.net.jellyfinDeletePlaylist(config, id)
    suspend fun jellyfinMerge(config: ServiceConfig, ids: List<String>): String = org.phioster.sanctumd.net.jellyfinMergeVersions(config, ids)

    /** A ready-made queue, e.g. a playlist; same player path as an album. */
    fun playJellyfinTracks(config: ServiceConfig, tracks: List<org.phioster.sanctumd.net.MusicTrack>, startIndex: Int, shuffle: Boolean) {
        val from = if (shuffle && tracks.isNotEmpty()) tracks.indices.random() else startIndex
        org.phioster.sanctumd.ui.player.MusicController.play(getApplication<Application>(), tracks, from, config.customHeaders, shuffle = shuffle)
    }

    suspend fun jellyfinLyricsOf(config: ServiceConfig, trackId: String) = org.phioster.sanctumd.net.jellyfinLyrics(config, trackId)
    suspend fun jellyfinSimilarOf(config: ServiceConfig, itemId: String) = org.phioster.sanctumd.net.jellyfinSimilar(config, itemId)

    /** Replaces the queue with Jellyfin's Instant Mix from [itemId] (a track, album or artist). */
    fun playJellyfinInstantMix(config: ServiceConfig, itemId: String) = viewModelScope.launch {
        val ctx = getApplication<Application>()
        runCatching { org.phioster.sanctumd.net.jellyfinInstantMix(config, itemId) }
            .onSuccess { tracks ->
                if (tracks.isEmpty()) org.phioster.sanctumd.ui.player.MusicController.report(ctx, "music: Jellyfin found nothing to mix with this")
                else org.phioster.sanctumd.ui.player.MusicController.play(ctx, tracks, 0, config.customHeaders)
            }
            .onFailure {
                org.phioster.sanctumd.ui.player.MusicController.report(ctx, "music: ${it.message ?: it.javaClass.simpleName}", it)
            }
    }

    fun playJellyfinAlbum(
        config: ServiceConfig,
        albumId: String,
        startIndex: Int = 0,
        shuffle: Boolean = false,
    ) = viewModelScope.launch {
        val ctx = getApplication<Application>()
        runCatching { org.phioster.sanctumd.net.jellyfinAlbumTracks(config, albumId) }
            .onSuccess { tracks ->
                // Shuffle is the player's mode, not a reordered list: media3 then owns what comes
                // next, and the lock screen shows the same thing the app does. Shuffled playback
                // starts somewhere random, the way pressing shuffle on an album is meant to.
                val from = if (shuffle && tracks.isNotEmpty()) tracks.indices.random() else startIndex
                org.phioster.sanctumd.ui.player.MusicController
                    .play(ctx, tracks, from, config.customHeaders, shuffle = shuffle)
            }
            .onFailure {
                org.phioster.sanctumd.ui.player.MusicController
                    .report(ctx, "music: ${it.message ?: it.javaClass.simpleName}", it)
            }
    }

    // ---- Stats screen: aggregate numbers + bar charts across every configured service ----
    suspend fun loadStats(): org.phioster.sanctumd.model.StatsData = kotlinx.coroutines.coroutineScope {
        val svcs = services.value
        // Every service fetches concurrently; each statsForService also parallelizes its own calls.
        val parts = svcs
            .map { svc -> async(kotlinx.coroutines.Dispatchers.IO) { runCatching { statsForService(svc) }.getOrNull() } }
            .awaitAll()
            .filterNotNull()
        // Opportunistic once/day snapshot, built from the metrics we already fetched, no second
        // network pass. So a trend point exists even before the daily worker fires.
        val today = java.time.LocalDate.now().toEpochDay()
        val metrics = parts.fold(emptyMap<String, Long>()) { acc, p -> acc + p.third }
        if (metrics.isNotEmpty() && statsHistoryStore.read().none { it.epochDay == today }) {
            runCatching { statsHistoryStore.append(org.phioster.sanctumd.data.StatsSnapshot(today, metrics)) }
        }
        val (trendTiles, trends) = org.phioster.sanctumd.ui.stats.buildTrends(svcs, statsHistoryStore.read())
        org.phioster.sanctumd.model.StatsData(
            tiles = parts.flatMap { it.first },
            charts = parts.flatMap { it.second },
            trendTiles = trendTiles,
            trends = trends,
        )
    }

    private fun statBar(label: String, value: Int) =
        org.phioster.sanctumd.model.StatBar(label, value.toFloat(), value.toString())
    private fun freeGb(bytes: Long) = "%.0f GB".format(bytes / 1_000_000_000.0)
    private fun gbFromMb(mb: Long) = if (mb >= 1_000_000L) "%.1f TB".format(mb / 1_000_000.0) else "%.0f GB".format(mb / 1_000.0)

    private suspend fun statsForService(
        svc: ServiceConfig,
    ): Triple<List<org.phioster.sanctumd.model.StatTile>, List<org.phioster.sanctumd.model.StatChart>, Map<String, Long>> = kotlinx.coroutines.coroutineScope {
        val accent = svc.type.brand
        val id = svc.id
        val tiles = mutableListOf<org.phioster.sanctumd.model.StatTile>()
        val charts = mutableListOf<org.phioster.sanctumd.model.StatChart>()
        val metrics = mutableMapOf<String, Long>()
        val io = kotlinx.coroutines.Dispatchers.IO
        when (svc.type) {
            ServiceType.JELLYFIN -> {
                // Independent calls fire in parallel, then we await.
                val countsD = async(io) { org.phioster.sanctumd.net.jellyfinCounts(svc) }
                val usersD = async(io) { runCatching { org.phioster.sanctumd.net.jellyfinUsers(svc).size }.getOrNull() }
                val libsD = async(io) { runCatching { org.phioster.sanctumd.net.jellyfinLibraries(svc).size }.getOrNull() }
                val playingD = async(io) { runCatching { org.phioster.sanctumd.net.jellyfinSessions(svc).count { s -> s.nowPlaying.isNotEmpty() } }.getOrNull() }
                val c = countsD.await()
                tiles += org.phioster.sanctumd.model.StatTile("${svc.label} · movies", c.movies.toString(), accent)
                tiles += org.phioster.sanctumd.model.StatTile("${svc.label} · episodes", c.episodes.toString(), accent)
                usersD.await()?.let { tiles += org.phioster.sanctumd.model.StatTile("${svc.label} · users", it.toString(), accent) }
                libsD.await()?.let { tiles += org.phioster.sanctumd.model.StatTile("${svc.label} · libraries", it.toString(), accent) }
                playingD.await()?.let { tiles += org.phioster.sanctumd.model.StatTile("${svc.label} · now playing", it.toString(), accent) }
                charts += org.phioster.sanctumd.model.StatChart(
                    "${svc.label} · library",
                    listOf(statBar("Movies", c.movies), statBar("Series", c.series), statBar("Episodes", c.episodes), statBar("Songs", c.songs)),
                    accent,
                )
                metrics["$id|movies"] = c.movies.toLong()
                metrics["$id|series"] = c.series.toLong()
                metrics["$id|episodes"] = c.episodes.toLong()
                metrics["$id|songs"] = c.songs.toLong()
            }
            ServiceType.RADARR, ServiceType.SONARR, ServiceType.LIDARR -> {
                val libD = async(io) { runCatching { org.phioster.sanctumd.net.arrLibrary(svc) }.getOrDefault(emptyList()) }
                val missingD = async(io) { runCatching { org.phioster.sanctumd.net.arrMissing(svc).size }.getOrDefault(0) }
                val queueD = async(io) { runCatching { org.phioster.sanctumd.net.arrQueue(svc).size }.getOrNull() }
                val healthD = async(io) { runCatching { org.phioster.sanctumd.net.arrHealthCount(svc) }.getOrNull() }
                val disksD = async(io) { runCatching { org.phioster.sanctumd.net.arrDiskSpace(svc) }.getOrDefault(emptyList()) }
                val now = java.time.Instant.now()
                val upcomingD = async(io) { runCatching { org.phioster.sanctumd.net.arrCalendarRange(svc, now, now.plus(java.time.Duration.ofDays(7))) }.getOrDefault(emptyList()) }
                val lib = libD.await()
                val missing = missingD.await()
                tiles += org.phioster.sanctumd.model.StatTile("${svc.label} · items", lib.size.toString(), accent)
                tiles += org.phioster.sanctumd.model.StatTile("${svc.label} · missing", missing.toString(), accent)
                val storageMb = lib.sumOf { it.sizeMb }
                if (storageMb > 0) tiles += org.phioster.sanctumd.model.StatTile("${svc.label} · storage", gbFromMb(storageMb), accent)
                queueD.await()?.let { tiles += org.phioster.sanctumd.model.StatTile("${svc.label} · queue", it.toString(), accent) }
                healthD.await()?.let { tiles += org.phioster.sanctumd.model.StatTile("${svc.label} · health", it.toString(), accent) }
                val disks = disksD.await()
                if (disks.isNotEmpty()) {
                    charts += org.phioster.sanctumd.model.StatChart(
                        "${svc.label} · disk used",
                        disks.map { d ->
                            val usedFrac = if (d.totalBytes > 0) (d.totalBytes - d.freeBytes).toFloat() / d.totalBytes else 0f
                            org.phioster.sanctumd.model.StatBar(
                                d.path.takeLast(22), usedFrac * 100f,
                                "${(usedFrac * 100).toInt()}% · ${freeGb(d.freeBytes)} free",
                            )
                        },
                        accent,
                    )
                }
                val largest = lib.filter { it.sizeMb > 0 }.sortedByDescending { it.sizeMb }.take(8)
                if (largest.isNotEmpty()) {
                    charts += org.phioster.sanctumd.model.StatChart(
                        "${svc.label} · largest titles",
                        largest.map { org.phioster.sanctumd.model.StatBar(it.title, it.sizeMb.toFloat(), gbFromMb(it.sizeMb)) },
                        accent,
                    )
                }
                val upcoming = upcomingD.await()
                if (upcoming.isNotEmpty()) {
                    val byDay = upcoming.groupingBy { it.date }.eachCount().toSortedMap()
                    charts += org.phioster.sanctumd.model.StatChart(
                        "${svc.label} · upcoming 7d",
                        byDay.map { (day, n) -> statBar(day.takeLast(5), n) },
                        accent,
                    )
                }
                metrics["$id|items"] = lib.size.toLong()
                metrics["$id|missing"] = missing.toLong()
                if (storageMb > 0) metrics["$id|storageMb"] = storageMb
                disks.forEach { d -> metrics["$id|diskfree:${d.path}"] = d.freeBytes }
            }
            ServiceType.PROWLARR -> {
                val stats = org.phioster.sanctumd.net.prowlarrIndexerStats(svc).sortedByDescending { it.third }
                val totalGrabs = stats.sumOf { it.third }
                val totalQueries = stats.sumOf { it.second }
                tiles += org.phioster.sanctumd.model.StatTile("${svc.label} · grabs", totalGrabs.toString(), accent)
                tiles += org.phioster.sanctumd.model.StatTile("${svc.label} · queries", totalQueries.toString(), accent)
                val grabBars = stats.take(12).filter { it.third > 0 }
                if (grabBars.isNotEmpty()) {
                    charts += org.phioster.sanctumd.model.StatChart("${svc.label} · grabs per indexer", grabBars.map { statBar(it.first, it.third) }, accent)
                }
                val queryBars = stats.sortedByDescending { it.second }.take(12).filter { it.second > 0 }
                if (queryBars.isNotEmpty()) {
                    charts += org.phioster.sanctumd.model.StatChart("${svc.label} · queries per indexer", queryBars.map { statBar(it.first, it.second) }, accent)
                }
                metrics["$id|grabs"] = totalGrabs.toLong()
                metrics["$id|queries"] = totalQueries.toLong()
            }
            ServiceType.SEERR -> {
                val rsD = async(io) { runCatching { org.phioster.sanctumd.net.seerrRequestStats(svc) }.getOrDefault(emptyList()) }
                val usersD = async(io) { runCatching { org.phioster.sanctumd.net.seerrUsers(svc) }.getOrDefault(emptyList()) }
                val rs = rsD.await()
                val bars = rs.mapNotNull { (k, v) -> v.toIntOrNull()?.let { org.phioster.sanctumd.model.StatBar(k, it.toFloat(), v) } }
                rs.firstOrNull { it.first.equals("pending", true) }?.let { tiles += org.phioster.sanctumd.model.StatTile("${svc.label} · pending", it.second, accent) }
                if (bars.any { it.value > 0 }) charts += org.phioster.sanctumd.model.StatChart("${svc.label} · requests", bars, accent)
                val users = usersD.await().filter { it.requestCount > 0 }.sortedByDescending { it.requestCount }.take(8)
                if (users.isNotEmpty()) {
                    charts += org.phioster.sanctumd.model.StatChart(
                        "${svc.label} · top requesters",
                        users.map { statBar(it.name, it.requestCount) },
                        accent,
                    )
                }
                rs.forEach { (k, v) -> v.toLongOrNull()?.let { metrics["$id|req_${k.lowercase()}"] = it } }
            }
            else -> {}
        }
        Triple(tiles, charts, metrics)
    }
    suspend fun jellyfinReportStart(config: ServiceConfig, src: org.phioster.sanctumd.net.PlaybackSource, positionMs: Long) =
        org.phioster.sanctumd.net.jellyfinReportStart(config, src, positionMs)
    suspend fun jellyfinReportProgress(config: ServiceConfig, src: org.phioster.sanctumd.net.PlaybackSource, positionMs: Long, isPaused: Boolean) =
        org.phioster.sanctumd.net.jellyfinReportProgress(config, src, positionMs, isPaused)
    suspend fun jellyfinReportStopped(config: ServiceConfig, src: org.phioster.sanctumd.net.PlaybackSource, positionMs: Long) =
        org.phioster.sanctumd.net.jellyfinReportStopped(config, src, positionMs)
    /** Fire-and-forget progress report. Used when the app goes to the background, where a swipe-kill
     *  can follow immediately and the player's own 10s loop would never get another turn. */
    fun jellyfinReportProgressAsync(config: ServiceConfig, src: org.phioster.sanctumd.net.PlaybackSource, positionMs: Long, isPaused: Boolean) {
        viewModelScope.launch { runCatching { org.phioster.sanctumd.net.jellyfinReportProgress(config, src, positionMs, isPaused) } }
    }
    /** Fire-and-forget stop report, survives the player screen leaving composition. */
    fun jellyfinReportStoppedAsync(config: ServiceConfig, src: org.phioster.sanctumd.net.PlaybackSource, positionMs: Long) {
        viewModelScope.launch { runCatching { org.phioster.sanctumd.net.jellyfinReportStopped(config, src, positionMs) } }
    }
    /** Mark a media item watched/unwatched (folders cascade to their children server-side). */
    suspend fun jellyfinSetWatched(config: ServiceConfig, itemId: String, played: Boolean) =
        org.phioster.sanctumd.net.jellyfinSetPlayed(config, itemId, played)
    suspend fun jellyfinScanLibrary(config: ServiceConfig, itemId: String): String =
        jellyfinScanItem(config, itemId)
    suspend fun jellyfinLogList(config: ServiceConfig): List<org.phioster.sanctumd.model.JellyLogFile> =
        jellyfinLogFiles(config)
    suspend fun jellyfinLogText(config: ServiceConfig, name: String): String =
        jellyfinLogContent(config, name)
    suspend fun jellyfinCreateLibrary(config: ServiceConfig, name: String, collectionType: String, path: String): String =
        jellyfinAddLibrary(config, name, collectionType, path)
    suspend fun jellyfinRemoveLibrary(config: ServiceConfig, name: String): String =
        jellyfinDeleteLibrary(config, name)
    suspend fun jellyfinRenameLibraryTo(config: ServiceConfig, name: String, newName: String): String =
        jellyfinRenameLibrary(config, name, newName)
    suspend fun jellyfinLibraryAddPath(config: ServiceConfig, libraryName: String, path: String): String =
        jellyfinAddLibraryPath(config, libraryName, path)
    suspend fun jellyfinLibraryRemovePath(config: ServiceConfig, libraryName: String, path: String): String =
        jellyfinRemoveLibraryPath(config, libraryName, path)
    suspend fun arrRenameList(config: ServiceConfig, id: Int) = org.phioster.sanctumd.net.arrRenamePreview(config, id)
    suspend fun arrRenameRun(config: ServiceConfig, id: Int, files: List<Int>) = org.phioster.sanctumd.net.arrRenameFiles(config, id, files)
    suspend fun arrTagList(config: ServiceConfig) = org.phioster.sanctumd.net.arrTags(config)
    suspend fun arrTagCreate(config: ServiceConfig, label: String) = org.phioster.sanctumd.net.arrCreateTag(config, label)
    suspend fun arrTagRename(config: ServiceConfig, id: Int, label: String) = org.phioster.sanctumd.net.arrRenameTag(config, id, label)
    suspend fun arrTagDelete(config: ServiceConfig, id: Int) = org.phioster.sanctumd.net.arrDeleteTag(config, id)
    suspend fun arrItemTagIds(config: ServiceConfig, id: Int) = org.phioster.sanctumd.net.arrItemTags(config, id)
    suspend fun arrItemTagsSet(config: ServiceConfig, id: Int, tags: List<Int>) = org.phioster.sanctumd.net.arrSetItemTags(config, listOf(id), tags)
    suspend fun arrImportListSyncNow(config: ServiceConfig) = org.phioster.sanctumd.net.arrImportListSync(config)
    suspend fun arrProviders(config: ServiceConfig, which: String) = when (which) {
        "importlists" -> org.phioster.sanctumd.net.arrImportLists(config)
        "proxies" -> org.phioster.sanctumd.net.prowlarrProxies(config)
        else -> org.phioster.sanctumd.net.arrDownloadClients(config)
    }
    suspend fun arrProvidersTest(config: ServiceConfig, which: String) =
        if (which == "proxies") org.phioster.sanctumd.net.prowlarrTestProxies(config) else org.phioster.sanctumd.net.arrTestDownloadClients(config)
    suspend fun jfServerSettings(config: ServiceConfig) = org.phioster.sanctumd.net.jellyfinServerSettings(config)
    suspend fun jfSaveServerSettings(config: ServiceConfig, s: kotlinx.serialization.json.JsonObject) = org.phioster.sanctumd.net.jellyfinSaveServerSettings(config, s)
    suspend fun jfEncodingSettings(config: ServiceConfig) = org.phioster.sanctumd.net.jellyfinEncodingSettings(config)
    suspend fun jfSaveEncodingSettings(config: ServiceConfig, s: kotlinx.serialization.json.JsonObject) = org.phioster.sanctumd.net.jellyfinSaveEncodingSettings(config, s)
    suspend fun jfLibraryOptions(config: ServiceConfig, id: String, type: String) = org.phioster.sanctumd.net.jellyfinLibraryOptions(config, id, type)
    suspend fun jfSaveLibraryOptions(config: ServiceConfig, id: String, name: String, o: kotlinx.serialization.json.JsonObject) =
        org.phioster.sanctumd.net.jellyfinSaveLibraryOptions(config, id, name, o)
    suspend fun jfChoiceSources(config: ServiceConfig, available: kotlinx.serialization.json.JsonObject? = null) =
        org.phioster.sanctumd.net.jellyfinChoiceSources(config, available)
    suspend fun jellyfinPluginList(config: ServiceConfig): List<org.phioster.sanctumd.model.JellyPlugin> =
        jellyfinPlugins(config)
    suspend fun jellyfinPluginEnable(config: ServiceConfig, id: String, version: String, enabled: Boolean): String =
        jellyfinSetPluginEnabled(config, id, version, enabled)
    suspend fun jellyfinPluginUninstall(config: ServiceConfig, id: String, version: String): String =
        jellyfinUninstallPlugin(config, id, version)
    suspend fun jellyfinCatalog(config: ServiceConfig): List<org.phioster.sanctumd.model.JellyPackage> =
        jellyfinPackages(config)
    suspend fun jellyfinCatalogInstall(config: ServiceConfig, name: String, guid: String): String =
        jellyfinInstallPackage(config, name, guid)
    suspend fun jellyfinLiveTvStatus(config: ServiceConfig): org.phioster.sanctumd.model.JellyLiveTv =
        jellyfinLiveTv(config)
    suspend fun jellyfinChannelList(config: ServiceConfig): List<org.phioster.sanctumd.model.JellyChannel> =
        jellyfinChannels(config)
    suspend fun jellyfinTunerAdd(config: ServiceConfig, type: String, url: String): String =
        jellyfinAddTuner(config, type, url)
    suspend fun jellyfinTunerDelete(config: ServiceConfig, id: String): String =
        jellyfinDeleteTuner(config, id)
    suspend fun jellyfinProviderAdd(config: ServiceConfig, path: String): String =
        jellyfinAddXmltvProvider(config, path)
    suspend fun jellyfinProviderDelete(config: ServiceConfig, id: String): String =
        jellyfinDeleteProvider(config, id)

    /** Cross-service search: query every configured service in parallel, flatten the hits. */
    suspend fun globalSearch(term: String): List<org.phioster.sanctumd.model.SearchResult> =
        kotlinx.coroutines.coroutineScope {
            _services.value
                .map { cfg -> async { serviceSearch(cfg, term) } }
                .awaitAll()
                .flatten()
                .let { if (hideAdult.value) it.filterNot { r -> r.adult } else it }
        }

    suspend fun searchMissing(config: ServiceConfig): String = runSearchMissing(config)
    suspend fun prowlarrTestAll(config: ServiceConfig): String = runProwlarrTestAll(config)
    suspend fun prowlarrIndexerList(config: ServiceConfig): List<ProwlarrIndexerItem> = prowlarrIndexers(config)
    suspend fun prowlarrToggle(config: ServiceConfig, id: Int, enable: Boolean): String =
        prowlarrToggleIndexer(config, id, enable)
    suspend fun prowlarrDelete(config: ServiceConfig, id: Int): String =
        prowlarrDeleteIndexer(config, id)
    suspend fun prowlarrTest(config: ServiceConfig, id: Int): String = prowlarrTestIndexer(config, id)
    suspend fun prowlarrIndexerEditOf(config: ServiceConfig, id: Int): org.phioster.sanctumd.model.ProwlarrIndexerEdit =
        org.phioster.sanctumd.net.prowlarrIndexerEdit(config, id)
    suspend fun prowlarrSaveIndexerOf(config: ServiceConfig, id: Int, values: Map<String, String>): String =
        org.phioster.sanctumd.net.prowlarrSaveIndexer(config, id, values)
    suspend fun prowlarrIndexerSchemasOf(config: ServiceConfig): List<org.phioster.sanctumd.net.ProwlarrSchemaEntry> =
        org.phioster.sanctumd.net.prowlarrIndexerSchemas(config)
    suspend fun prowlarrAddIndexerOf(config: ServiceConfig, entry: org.phioster.sanctumd.net.ProwlarrSchemaEntry, name: String, values: Map<String, String>): String =
        org.phioster.sanctumd.net.prowlarrAddIndexer(config, entry, name, values)
    suspend fun prowlarrTestNewIndexerOf(config: ServiceConfig, entry: org.phioster.sanctumd.net.ProwlarrSchemaEntry, name: String, values: Map<String, String>): String =
        org.phioster.sanctumd.net.prowlarrTestNewIndexer(config, entry, name, values)
    suspend fun prowlarrSearchList(config: ServiceConfig, query: String, categoryId: Int): List<ProwlarrRelease> =
        prowlarrSearch(config, query, categoryId)
    suspend fun prowlarrGrabRelease(config: ServiceConfig, release: ProwlarrRelease): String =
        prowlarrGrab(config, release)
    fun prowlarrCategoryOptions(): List<ProwlarrCategory> = prowlarrCategories
    suspend fun prowlarrHistoryList(config: ServiceConfig): List<ProwlarrHistoryItem> = prowlarrHistory(config)
    suspend fun prowlarrAppList(config: ServiceConfig): List<org.phioster.sanctumd.model.ProwlarrApp> =
        org.phioster.sanctumd.net.prowlarrApps(config)
    suspend fun prowlarrSyncApps(config: ServiceConfig): String = org.phioster.sanctumd.net.runProwlarrAppSync(config)
    suspend fun prowlarrTaskList(config: ServiceConfig): List<ProwlarrTaskItem> = prowlarrTasks(config)
    suspend fun prowlarrSystemInfo(config: ServiceConfig): ProwlarrSystemInfo = prowlarrSystem(config)
    suspend fun sendReleaseToArr(arrConfig: ServiceConfig, release: ProwlarrRelease): String =
        arrPushRelease(arrConfig, release)
    /** Configured Radarr/Sonarr services, for the "send to" menu. */
    suspend fun arrIndexersOf(config: ServiceConfig): List<org.phioster.sanctumd.model.ArrIndexerItem> =
        org.phioster.sanctumd.net.arrIndexers(config)
    suspend fun arrTestIndexers(config: ServiceConfig): String =
        org.phioster.sanctumd.net.arrTestAllIndexers(config)

    /** Every Servarr app that owns indexers, a lockout normally hits all of them at once. */
    fun indexerServices(): List<ServiceConfig> = _services.value.filter {
        it.type == ServiceType.RADARR || it.type == ServiceType.SONARR || it.type == ServiceType.LIDARR
    }
    suspend fun arrRepairAllIndexers(): List<Pair<String, String>> =
        org.phioster.sanctumd.net.arrRepairIndexers(indexerServices())

    /** The configured Prowlarr, if there is one, the text-search counterpart to [arrTargets]. */
    fun prowlarrService(): ServiceConfig? = _services.value.firstOrNull { it.type == ServiceType.PROWLARR }

    fun arrTargets(): List<ServiceConfig> =
        _services.value.filter { it.type == ServiceType.RADARR || it.type == ServiceType.SONARR }
    suspend fun nzbgetPause(config: ServiceConfig): String = runNzbgetPause(config)
    suspend fun nzbgetResume(config: ServiceConfig): String = runNzbgetResume(config)

    suspend fun queue(config: ServiceConfig): List<NzbQueueItem> = nzbgetQueue(config)
    suspend fun nzbPauseState(config: ServiceConfig): org.phioster.sanctumd.model.NzbPauseState = org.phioster.sanctumd.net.nzbgetPauseState(config)
    suspend fun nzbPauseFor(config: ServiceConfig, minutes: Int): String = org.phioster.sanctumd.net.runNzbPauseFor(config, minutes)
    suspend fun nzbPostPause(config: ServiceConfig, pause: Boolean): String = org.phioster.sanctumd.net.runNzbPostPause(config, pause)
    suspend fun nzbEditMany(config: ServiceConfig, command: String, ids: List<Int>): String =
        org.phioster.sanctumd.net.runNzbEditMany(config, command, ids)
    suspend fun history(config: ServiceConfig, hidden: Boolean): List<NzbHistoryEntry> = nzbgetHistory(config, hidden)
    suspend fun nzbBlocks(config: ServiceConfig): List<org.phioster.sanctumd.model.NzbBlock> = org.phioster.sanctumd.net.nzbgetBlocks(config)
    suspend fun nzbUnblock(config: ServiceConfig, name: String, alsoId: Int? = null): String =
        org.phioster.sanctumd.net.runNzbUnblock(config, name, alsoId)
    suspend fun nzbLog(config: ServiceConfig): List<org.phioster.sanctumd.model.NzbLogEntry> = org.phioster.sanctumd.net.nzbgetLog(config)
    suspend fun nzbItemLog(config: ServiceConfig, id: Int): List<org.phioster.sanctumd.model.NzbLogEntry> =
        org.phioster.sanctumd.net.nzbgetItemLog(config, id)
    suspend fun nzbEdit(config: ServiceConfig, command: String, id: Int, editText: String = ""): String =
        runNzbEditQueue(config, command, id, editText)
    suspend fun nzbRate(config: ServiceConfig, kbps: Int): String = runNzbRate(config, kbps)
    suspend fun nzbAddUrl(config: ServiceConfig, url: String, category: String): String =
        runNzbAppendUrl(config, url, category)
    suspend fun nzbServer(config: ServiceConfig): List<Pair<String, String>> = nzbServerDetails(config)
    suspend fun nzbVolumes(config: ServiceConfig) = org.phioster.sanctumd.net.nzbServerVolumes(config)
    suspend fun nzbResetVolume(config: ServiceConfig, serverId: Int, label: String): String =
        org.phioster.sanctumd.net.runNzbResetVolume(config, serverId, label)
    suspend fun nzbCategoryList(config: ServiceConfig): List<String> = org.phioster.sanctumd.net.nzbCategories(config)
    suspend fun nzbAddFile(config: ServiceConfig, name: String?, bytes: ByteArray, category: String, paused: Boolean): String =
        org.phioster.sanctumd.net.runNzbAppendFile(config, name, bytes, category, paused)

    /** An .nzb shared to the app, waiting for the upload dialog (shown behind the app lock). */
    private val _pendingNzb = MutableStateFlow<org.phioster.sanctumd.ui.nzbget.PendingNzb?>(null)
    val pendingNzb: StateFlow<org.phioster.sanctumd.ui.nzbget.PendingNzb?> = _pendingNzb.asStateFlow()
    fun setPendingNzb(file: org.phioster.sanctumd.ui.nzbget.PendingNzb?) { _pendingNzb.value = file }

    suspend fun arrMissingList(config: ServiceConfig): List<ArrMissingItem> = arrMissing(config)
    suspend fun arrQueueList(config: ServiceConfig): List<ArrQueueItem> = arrQueue(config)
    suspend fun arrSearch(config: ServiceConfig, id: Int): String = arrSearchItem(config, id)
    suspend fun arrRemove(config: ServiceConfig, id: Int): String = arrQueueRemove(config, id)
    suspend fun arrLibraryList(config: ServiceConfig): List<ArrLibraryItem> = arrLibrary(config)
    suspend fun arrLibSearch(config: ServiceConfig, id: Int): String = arrLibrarySearch(config, id)
    suspend fun arrLookupList(config: ServiceConfig, term: String): List<ArrLookupItem> = arrLookup(config, term)
    suspend fun arrProfilesList(config: ServiceConfig): List<ArrProfile> = arrProfiles(config)
    suspend fun arrRootFoldersList(config: ServiceConfig): List<String> = arrRootFolders(config)
    suspend fun arrMetaProfilesList(config: ServiceConfig): List<ArrProfile> = arrMetadataProfiles(config)
    suspend fun arrAddItem(config: ServiceConfig, raw: String, qualityProfileId: Int, rootFolderPath: String, monitored: Boolean, metadataProfileId: Int = 0): String =
        arrAdd(config, raw, qualityProfileId, rootFolderPath, monitored, metadataProfileId)
    suspend fun arrCutoffList(config: ServiceConfig): List<ArrMissingItem> = arrCutoff(config)
    suspend fun arrDetailOf(config: ServiceConfig, id: Int): ArrDetail = arrDetail(config, id)
    suspend fun arrSetLibraryMonitored(config: ServiceConfig, id: Int, monitored: Boolean): String =
        org.phioster.sanctumd.net.arrSetLibraryMonitored(config, id, monitored)
    suspend fun arrSetSeasonMonitored(config: ServiceConfig, seriesId: Int, season: Int, monitored: Boolean, episodeIds: List<Int>): String =
        org.phioster.sanctumd.net.arrSetSeasonMonitored(config, seriesId, season, monitored, episodeIds)
    suspend fun arrEpisodesOf(config: ServiceConfig, seriesId: Int): List<ArrEpisode> = arrEpisodes(config, seriesId)
    suspend fun arrSetEpisodeMonitored(config: ServiceConfig, episodeId: Int, monitored: Boolean): String =
        org.phioster.sanctumd.net.arrSetEpisodeMonitored(config, episodeId, monitored)
    suspend fun arrAlbumsOf(config: ServiceConfig, artistId: Int): List<org.phioster.sanctumd.model.ArrAlbum> =
        arrAlbums(config, artistId)
    suspend fun arrTracksOf(config: ServiceConfig, albumId: Int): List<org.phioster.sanctumd.model.ArrTrack> =
        arrTracks(config, albumId)
    suspend fun arrSetAlbumMonitored(config: ServiceConfig, albumId: Int, monitored: Boolean): String =
        org.phioster.sanctumd.net.arrSetAlbumMonitored(config, listOf(albumId), monitored)
    suspend fun arrReleasesFor(config: ServiceConfig, movieId: Int?, episodeId: Int?, albumId: Int? = null, seriesId: Int? = null, seasonNumber: Int? = null): List<ArrRelease> =
        arrReleases(config, movieId, episodeId, albumId, seriesId, seasonNumber)
    suspend fun arrGrabRelease(config: ServiceConfig, guid: String, indexerId: Int): String =
        arrGrab(config, guid, indexerId)
    suspend fun arrDeleteItem(config: ServiceConfig, id: Int, deleteFiles: Boolean): String =
        arrDelete(config, id, deleteFiles)
    suspend fun arrHistoryList(config: ServiceConfig): List<ArrHistoryItem> = arrHistory(config)
    suspend fun arrCalendarList(config: ServiceConfig): List<org.phioster.sanctumd.model.ArrCalendarItem> = arrCalendar(config)

    /** Merged upcoming releases across every Radarr/Sonarr/Lidarr service, tagged with
     *  the owning config, sorted by date (used by the unified calendar screen). */
    suspend fun unifiedCalendar(): List<Pair<ServiceConfig, org.phioster.sanctumd.model.ArrCalendarItem>> =
        kotlinx.coroutines.coroutineScope {
            _services.value
                .filter {
                    it.type == org.phioster.sanctumd.model.ServiceType.RADARR ||
                        it.type == org.phioster.sanctumd.model.ServiceType.SONARR ||
                        it.type == org.phioster.sanctumd.model.ServiceType.LIDARR
                }
                .map { svc -> async { runCatching { arrCalendar(svc) }.getOrDefault(emptyList()).map { svc to it } } }
                .map { it.await() }
                .flatten()
                .sortedBy { it.second.date }
        }

    /** Merged releases across all *arr for an arbitrary [from]..[to] date range (month calendar). */
    suspend fun unifiedCalendarRange(
        from: java.time.LocalDate,
        to: java.time.LocalDate,
    ): List<Pair<ServiceConfig, org.phioster.sanctumd.model.ArrCalendarItem>> = kotlinx.coroutines.coroutineScope {
        val startI = from.atStartOfDay(java.time.ZoneOffset.UTC).toInstant()
        val endI = to.plusDays(1).atStartOfDay(java.time.ZoneOffset.UTC).toInstant()
        _services.value
            .filter {
                it.type == org.phioster.sanctumd.model.ServiceType.RADARR ||
                    it.type == org.phioster.sanctumd.model.ServiceType.SONARR ||
                    it.type == org.phioster.sanctumd.model.ServiceType.LIDARR
            }
            .map { svc -> async { runCatching { org.phioster.sanctumd.net.arrCalendarRange(svc, startI, endI) }.getOrDefault(emptyList()).map { svc to it } } }
            .map { it.await() }
            .flatten()
    }

    suspend fun arrSearchAllItems(config: ServiceConfig, cutoff: Boolean): String = arrSearchAll(config, cutoff)
    suspend fun arrRssSyncNow(config: ServiceConfig): String = org.phioster.sanctumd.net.arrRssSync(config)
    suspend fun arrSystemInfo(config: ServiceConfig): org.phioster.sanctumd.model.ArrSystemInfo = arrSystem(config)

    /** Loaded apart from [arrSystemInfo] so a slow /diskspace does not hold up the dialog. */
    suspend fun arrDiskUsage(config: ServiceConfig): List<Pair<String, String>>? =
        org.phioster.sanctumd.net.arrDisks(config)
    suspend fun jellyfinSubtitles(config: ServiceConfig, itemId: String, language: String): List<org.phioster.sanctumd.model.JellySubtitle> =
        org.phioster.sanctumd.net.jellyfinSubtitleCandidates(config, itemId, language)
    suspend fun jellyfinGetSubtitle(config: ServiceConfig, itemId: String, subtitleId: String): String =
        org.phioster.sanctumd.net.jellyfinDownloadSubtitle(config, itemId, subtitleId)
    suspend fun jellyfinIdentifySearch(
        config: ServiceConfig,
        itemId: String,
        kind: String,
        name: String,
        year: Int?,
    ): List<org.phioster.sanctumd.model.JellyIdentifyCandidate> =
        org.phioster.sanctumd.net.jellyfinIdentifyCandidates(config, itemId, kind, name, year)
    suspend fun jellyfinIdentifyApply(config: ServiceConfig, itemId: String, rawCandidate: String): String =
        org.phioster.sanctumd.net.jellyfinApplyIdentify(
            config, itemId, org.phioster.sanctumd.net.JellyIdentifyCandidateRaw(rawCandidate),
        )
    suspend fun jellyfinDelete(config: ServiceConfig, itemId: String): String =
        org.phioster.sanctumd.net.jellyfinDeleteItem(config, itemId)
    suspend fun arrQueueForLibraryItem(config: ServiceConfig, itemId: Int): List<org.phioster.sanctumd.model.ArrQueueItem> =
        org.phioster.sanctumd.net.arrQueueForItem(config, itemId)
    suspend fun jellyfinPlayback(config: ServiceConfig): org.phioster.sanctumd.model.JellyPlaybackStats =
        org.phioster.sanctumd.net.jellyfinPlaybackStats(config)
    suspend fun arrCollectionOf(config: ServiceConfig, tmdbCollectionId: Int): org.phioster.sanctumd.model.ArrCollection? =
        org.phioster.sanctumd.net.arrCollectionByTmdb(config, tmdbCollectionId)
    suspend fun arrAddFromCollection(
        config: ServiceConfig,
        collection: org.phioster.sanctumd.model.ArrCollection,
        movie: org.phioster.sanctumd.model.ArrCollectionMovie,
        searchNow: Boolean,
    ): String = org.phioster.sanctumd.net.arrAddCollectionMovie(config, collection, movie, searchNow)
    suspend fun arrFindByIds(config: ServiceConfig, tmdbId: String?, tvdbId: String?): org.phioster.sanctumd.model.ArrLibraryItem? =
        org.phioster.sanctumd.net.arrFindByProviderId(config, tmdbId, tvdbId)
    suspend fun arrDeleteItem(config: ServiceConfig, id: Int, deleteFiles: Boolean, addImportExclusion: Boolean): String =
        org.phioster.sanctumd.net.arrDelete(config, id, deleteFiles, addImportExclusion)
    suspend fun arrRemoveAndBlock(config: ServiceConfig, id: Int): String =
        org.phioster.sanctumd.net.arrQueueRemove(config, id, blocklist = true)
    suspend fun arrBlocklistOf(config: ServiceConfig): List<org.phioster.sanctumd.model.ArrBlocklistItem> =
        org.phioster.sanctumd.net.arrBlocklist(config)
    suspend fun arrRefresh(config: ServiceConfig, id: Int): String = org.phioster.sanctumd.net.arrRefreshItem(config, id)
    suspend fun arrFilesOf(config: ServiceConfig, itemId: Int): Map<Int, org.phioster.sanctumd.model.ArrFileInfo> =
        org.phioster.sanctumd.net.arrFiles(config, itemId)
    suspend fun arrRemoveFile(config: ServiceConfig, fileId: Int): String = org.phioster.sanctumd.net.arrDeleteFile(config, fileId)
    suspend fun arrEdit(
        config: ServiceConfig,
        id: Int,
        qualityProfileId: Int,
        seriesType: String?,
        seasonFolder: Boolean?,
        minimumAvailability: String?,
    ): String = org.phioster.sanctumd.net.arrUpdateItem(config, id, qualityProfileId, seriesType, seasonFolder, minimumAvailability)
    suspend fun arrSearchSeason(config: ServiceConfig, seriesId: Int, season: Int): String =
        org.phioster.sanctumd.net.arrSeasonSearch(config, seriesId, season)
    suspend fun arrHistoryOf(config: ServiceConfig, id: Int): List<ArrHistoryItem> = org.phioster.sanctumd.net.arrItemHistory(config, id)
    suspend fun arrBlockFromHistory(config: ServiceConfig, id: Int): String =
        org.phioster.sanctumd.net.arrBlocklistFromHistory(config, id)
    suspend fun arrUnblock(config: ServiceConfig, id: Int): String =
        org.phioster.sanctumd.net.arrBlocklistRemove(config, id)
    suspend fun arrParse(config: ServiceConfig, title: String): org.phioster.sanctumd.model.ArrParsedRelease? =
        org.phioster.sanctumd.net.arrParseRelease(config, title)
    suspend fun arrMoveItem(config: ServiceConfig, id: Int, rootFolderPath: String): String =
        org.phioster.sanctumd.net.arrMoveToRootFolder(config, id, rootFolderPath)
    suspend fun arrCloneProfile(config: ServiceConfig, sourceId: Int, newName: String): String =
        org.phioster.sanctumd.net.arrCloneProfileUnrestricted(config, sourceId, newName)
    suspend fun arrBlockedQueue(config: ServiceConfig): List<org.phioster.sanctumd.model.ArrQueueItem> =
        org.phioster.sanctumd.net.arrBlockedQueueItems(config)
    suspend fun arrBrowsePath(config: ServiceConfig, path: String): org.phioster.sanctumd.model.ArrFsListing =
        org.phioster.sanctumd.net.arrBrowse(config, path)
    suspend fun arrManualScan(config: ServiceConfig, folder: String, downloadId: String = ""): List<org.phioster.sanctumd.model.ArrImportItem> =
        arrManualImportScan(config, folder, downloadId)
    suspend fun arrManualImport(config: ServiceConfig, rawItems: List<String>): String =
        arrManualImportExecute(config, rawItems)
    /** Patches a scanned manual-import row to target [movieId] (Radarr, unmatched files). */
    fun arrAssignImportMovie(rawJson: String, movieId: Int, title: String): String =
        org.phioster.sanctumd.net.arrImportAssignMovie(rawJson, movieId, title)
    /** Patches a scanned manual-import row to target concrete episodes (Sonarr, unmatched files). */
    fun arrAssignImportEpisodes(rawJson: String, seriesId: Int, seriesTitle: String, episodeIds: List<Int>): String =
        org.phioster.sanctumd.net.arrImportAssignEpisodes(rawJson, seriesId, seriesTitle, episodeIds)
    /**
     * Cast and streaming availability for a Radarr/Sonarr title, resolved through Seerr.
     *
     * Empty without a configured Seerr. It is the only TMDB source the app has.
     */
    suspend fun arrTitleExtras(tmdbId: Int, isTv: Boolean): org.phioster.sanctumd.model.SeerrTitleExtras {
        val seerr = _services.value.firstOrNull { it.type == ServiceType.SEERR }
            ?: return org.phioster.sanctumd.model.SeerrTitleExtras()
        return seerrTitleExtras(seerr, tmdbId, isTv, watchRegion.value)
    }
    /** The film's original language via Seerr, or "" when there is no Seerr or no answer. */
    suspend fun originalLanguage(tmdbId: Int, isTv: Boolean): String {
        val seerr = _services.value.firstOrNull { it.type == ServiceType.SEERR } ?: return ""
        return runCatching { org.phioster.sanctumd.net.seerrOriginalLanguage(seerr, tmdbId, isTv) }.getOrDefault("")
    }
    fun hasSeerr(): Boolean = _services.value.any { it.type == ServiceType.SEERR }

    suspend fun seerrList(config: ServiceConfig, filter: String): List<SeerrRequestItem> =
        seerrRequests(config, filter)
    suspend fun seerrIssuesList(config: ServiceConfig, filter: String): List<SeerrIssueItem> =
        seerrIssues(config, filter)
    suspend fun seerrApproveReq(config: ServiceConfig, id: Int): String = seerrApprove(config, id)
    suspend fun seerrDeclineReq(config: ServiceConfig, id: Int): String = seerrDecline(config, id)
    suspend fun seerrSearchList(config: ServiceConfig, query: String): List<org.phioster.sanctumd.model.SeerrDiscoverItem> =
        seerrSearch(config, query).let { if (hideAdult.value) it.filterNot { r -> r.adult } else it }
    suspend fun seerrDiscoverList(config: ServiceConfig, kind: String): List<org.phioster.sanctumd.model.SeerrDiscoverItem> =
        seerrDiscover(config, kind).let { if (hideAdult.value) it.filterNot { d -> d.adult } else it }
    suspend fun seerrWatchlistOf(config: ServiceConfig): List<org.phioster.sanctumd.model.SeerrDiscoverItem> =
        org.phioster.sanctumd.net.seerrWatchlist(config)
    suspend fun seerrAddToWatchlistOf(config: ServiceConfig, tmdbId: Int, mediaType: String, title: String): String =
        org.phioster.sanctumd.net.seerrAddToWatchlist(config, tmdbId, mediaType, title)
    suspend fun seerrRemoveFromWatchlistOf(config: ServiceConfig, tmdbId: Int, mediaType: String): String =
        org.phioster.sanctumd.net.seerrRemoveFromWatchlist(config, tmdbId, mediaType)
    suspend fun seerrGenresOf(config: ServiceConfig, kind: String): List<Pair<Int, String>> =
        org.phioster.sanctumd.net.seerrGenres(config, kind)
    suspend fun seerrDiscoverGenreOf(config: ServiceConfig, kind: String, genreId: Int, sortBy: String? = null, page: Int = 1): List<org.phioster.sanctumd.model.SeerrDiscoverItem> =
        org.phioster.sanctumd.net.seerrDiscoverGenre(config, kind, genreId, sortBy, page).let { if (hideAdult.value) it.filterNot { d -> d.adult } else it }
    suspend fun seerrMediaDetailById(config: ServiceConfig, tmdbId: Int, mediaType: String): org.phioster.sanctumd.model.SeerrMediaDetail =
        seerrMediaDetail(config, tmdbId, mediaType, watchRegion.value)
    suspend fun seerrStats(config: ServiceConfig): List<Pair<String, String>> = seerrRequestStats(config)
    suspend fun seerrUserList(config: ServiceConfig): List<org.phioster.sanctumd.model.SeerrUserInfo> = seerrUsers(config)
    suspend fun seerrSeasonsList(config: ServiceConfig, tmdbId: Int): List<org.phioster.sanctumd.model.SeerrSeason> =
        seerrSeasons(config, tmdbId)
    suspend fun seerrRequestMedia(
        config: ServiceConfig,
        tmdbId: Int,
        mediaType: String,
        seasons: List<Int>?,
        rootFolder: String? = null,
        serverId: Int? = null,
        profileId: Int? = null,
    ): String = seerrRequest(config, tmdbId, mediaType, seasons, rootFolder, serverId, profileId)
    suspend fun seerrReportIssue(config: ServiceConfig, mediaId: Int, issueType: Int, message: String): String =
        org.phioster.sanctumd.net.seerrCreateIssue(config, mediaId, issueType, message)
    suspend fun seerrOptionsOf(config: ServiceConfig, mediaType: String): org.phioster.sanctumd.model.SeerrServiceOptions =
        org.phioster.sanctumd.net.seerrServiceOptions(config, mediaType)
    suspend fun seerrRequestDetailOf(config: ServiceConfig, id: Int): org.phioster.sanctumd.model.SeerrRequestDetail =
        org.phioster.sanctumd.net.seerrRequestDetail(config, id)
    suspend fun seerrRetryReq(config: ServiceConfig, id: Int): String = org.phioster.sanctumd.net.seerrRetryRequest(config, id)
    suspend fun seerrMain(config: ServiceConfig): org.phioster.sanctumd.net.SeerrMainSettings = org.phioster.sanctumd.net.seerrMainSettings(config)
    suspend fun seerrMainSave(config: ServiceConfig, s: org.phioster.sanctumd.net.SeerrMainSettings): String =
        org.phioster.sanctumd.net.seerrSaveMainSettings(config, s)
    suspend fun seerrRegionList(config: ServiceConfig): List<org.phioster.sanctumd.net.SeerrOption> = org.phioster.sanctumd.net.seerrRegions(config)
    suspend fun seerrLanguageList(config: ServiceConfig): List<org.phioster.sanctumd.net.SeerrOption> = org.phioster.sanctumd.net.seerrLanguages(config)
    suspend fun seerrCacheList(config: ServiceConfig): List<org.phioster.sanctumd.net.SeerrCache> = org.phioster.sanctumd.net.seerrCaches(config)
    suspend fun seerrCacheFlush(config: ServiceConfig, id: String): String = org.phioster.sanctumd.net.seerrFlushCache(config, id)
    suspend fun seerrJobSchedule(config: ServiceConfig, id: String, cron: String): String = org.phioster.sanctumd.net.seerrScheduleJob(config, id, cron)
    suspend fun seerrJobCancel(config: ServiceConfig, id: String): String = org.phioster.sanctumd.net.seerrCancelJob(config, id)
    suspend fun seerrEpisodesOf(config: ServiceConfig, tmdbId: Int, season: Int): List<org.phioster.sanctumd.net.SeerrEpisode> =
        org.phioster.sanctumd.net.seerrSeasonEpisodes(config, tmdbId, season)
    suspend fun seerrPersonOf(config: ServiceConfig, personId: Int): org.phioster.sanctumd.net.SeerrPerson =
        org.phioster.sanctumd.net.seerrPerson(config, personId).let { p ->
            if (hideAdult.value) p.copy(credits = p.credits.filterNot { it.adult }) else p
        }
    suspend fun seerrRelatedOf(config: ServiceConfig, tmdbId: Int, mediaType: String, kind: String): List<org.phioster.sanctumd.model.SeerrDiscoverItem> =
        org.phioster.sanctumd.net.seerrRelated(config, tmdbId, mediaType, kind).let { if (hideAdult.value) it.filterNot { d -> d.adult } else it }
    suspend fun seerrBlocklistOf(config: ServiceConfig): List<org.phioster.sanctumd.net.SeerrBlockedItem> = org.phioster.sanctumd.net.seerrBlocklist(config)
    suspend fun seerrBlockTitle(config: ServiceConfig, tmdbId: Int, mediaType: String, title: String): String =
        org.phioster.sanctumd.net.seerrBlock(config, tmdbId, mediaType, title)
    suspend fun seerrUnblockTitle(config: ServiceConfig, tmdbId: Int, mediaType: String): String =
        org.phioster.sanctumd.net.seerrUnblock(config, tmdbId, mediaType)
    suspend fun seerrDeleteMediaFile(config: ServiceConfig, mediaId: Int, is4k: Boolean): String =
        org.phioster.sanctumd.net.seerrDeleteFile(config, mediaId, is4k)
    suspend fun seerrQuotaOf(config: ServiceConfig, userId: Int): org.phioster.sanctumd.net.SeerrQuota = org.phioster.sanctumd.net.seerrQuota(config, userId)
    suspend fun seerrRequestsBy(config: ServiceConfig, userId: Int): List<org.phioster.sanctumd.model.SeerrRequestItem> =
        org.phioster.sanctumd.net.seerrRequests(config, "all", userId)
    suspend fun seerrLogLines(config: ServiceConfig, filter: String): List<org.phioster.sanctumd.net.SeerrLogLine> =
        org.phioster.sanctumd.net.seerrLogs(config, filter)
    suspend fun seerrUpdateReq(
        config: ServiceConfig,
        d: org.phioster.sanctumd.model.SeerrRequestDetail,
        serverId: Int?,
        profileId: Int?,
        rootFolder: String?,
        seasons: List<Int>,
    ): String = org.phioster.sanctumd.net.seerrUpdateRequest(config, d.id, d.mediaType, d.is4k, serverId, profileId, rootFolder, seasons)
    suspend fun seerrOptionsFor(config: ServiceConfig, mediaType: String): org.phioster.sanctumd.model.SeerrServiceOptions =
        org.phioster.sanctumd.net.seerrServiceOptions(config, mediaType)
    suspend fun seerrSeasonsOf(config: ServiceConfig, tmdbId: Int): List<org.phioster.sanctumd.model.SeerrSeason> =
        org.phioster.sanctumd.net.seerrSeasons(config, tmdbId)
    suspend fun seerrMarkAvailable(config: ServiceConfig, mediaId: Int, is4k: Boolean): String =
        org.phioster.sanctumd.net.seerrMarkAvailable(config, mediaId, is4k)
    suspend fun seerrResetMedia(config: ServiceConfig, mediaId: Int): String = org.phioster.sanctumd.net.seerrResetMedia(config, mediaId)
    suspend fun seerrJobList(config: ServiceConfig): List<org.phioster.sanctumd.model.SeerrJob> = org.phioster.sanctumd.net.seerrJobs(config)
    suspend fun seerrRunJob(config: ServiceConfig, jobId: String): String = org.phioster.sanctumd.net.seerrRunJob(config, jobId)
    suspend fun seerrDeleteReq(config: ServiceConfig, id: Int): String =
        org.phioster.sanctumd.net.seerrDeleteRequest(config, id)
    suspend fun seerrIssueDetailOf(config: ServiceConfig, id: Int): org.phioster.sanctumd.model.SeerrIssueDetail =
        seerrIssueDetail(config, id)
    suspend fun seerrComment(config: ServiceConfig, id: Int, message: String): String =
        seerrAddComment(config, id, message)
    suspend fun seerrIssueStatus(config: ServiceConfig, id: Int, resolved: Boolean): String =
        seerrSetIssueStatus(config, id, resolved)
    suspend fun seerrDeleteIssue(config: ServiceConfig, id: Int): String =
        seerrDeleteIssueById(config, id)

    private fun setStatus(id: String, status: ServiceStatus) {
        // update {} keeps the read-modify-write atomic even if this is ever called
        // off the main thread (refreshAll fans out one coroutine per service).
        _statuses.update { it + (id to status) }
    }
}
