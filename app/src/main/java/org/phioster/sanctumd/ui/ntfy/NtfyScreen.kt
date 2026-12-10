package org.phioster.sanctumd.ui.ntfy

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import org.phioster.sanctumd.model.liveTopicsBeside
import org.phioster.sanctumd.net.maskTopic
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.phioster.sanctumd.model.ServiceConfig
import org.phioster.sanctumd.ui.DashboardViewModel
import org.phioster.sanctumd.ui.common.RefreshBox
import org.phioster.sanctumd.ui.theme.Black
import org.phioster.sanctumd.ui.theme.MatrixGreen
import org.phioster.sanctumd.ui.theme.Mono
import org.phioster.sanctumd.ui.theme.Surface
import org.phioster.sanctumd.ui.common.*
import org.phioster.sanctumd.ui.arr.*
import org.phioster.sanctumd.ui.dashboard.*
import org.phioster.sanctumd.ui.home.*
import org.phioster.sanctumd.ui.jellyfin.*
import org.phioster.sanctumd.ui.nzbget.*
import org.phioster.sanctumd.ui.onboarding.*
import org.phioster.sanctumd.ui.prowlarr.*
import org.phioster.sanctumd.ui.search.*
import org.phioster.sanctumd.ui.seerr.*
import org.phioster.sanctumd.ui.services.*
import org.phioster.sanctumd.ui.settings.*
import org.phioster.sanctumd.ui.shortcuts.*
import org.phioster.sanctumd.ui.theme.*
import org.phioster.sanctumd.ServiceLogo

/** ntfy service screen: per-topic message history (read-only; live pushes come via the stream service). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NtfyScreen(
    vm: DashboardViewModel,
    config: ServiceConfig,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val accent = Color(config.type.accent)
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    // The live-push topic from Settings, shown read-only: a poll on open, never a second
    // subscription, so its messages can't notify twice.
    val ns by vm.notifySettings.collectAsState()
    val liveConfig = remember(ns.ntfyServer, ns.ntfyToken) {
        if (ns.ntfyServer.isBlank()) null
        else ServiceConfig(id = "live-push", type = org.phioster.sanctumd.model.ServiceType.NTFY, label = "live", baseUrl = ns.ntfyServer, apiKey = ns.ntfyToken)
    }
    val liveTopics = ns.liveTopicsBeside(config)
    // One tab per topic: the live-push ones first (the user's own server), then the service's own.
    val tabs = (if (liveConfig != null) liveTopics.map { true to it } else emptyList()) + config.topics.map { false to it }
    var sel by remember { mutableStateOf(0) }
    val cur = tabs.getOrNull(sel) ?: tabs.firstOrNull()
    val onLive = cur?.first == true
    val src = if (onLive) liveConfig!! else config
    val srcTopic = cur?.second.orEmpty()
    var messages by remember { mutableStateOf<List<org.phioster.sanctumd.model.NtfyMessage>?>(null) }
    var listError by remember { mutableStateOf<String?>(null) }
    var barMenu by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    /** [clear] shows "loading…" first; a pull keeps the list until the new one is there. */
    suspend fun load(clear: Boolean = true) {
        listError = null
        if (clear) messages = null
        try {
            messages = vm.ntfyMessages(src, srcTopic)
        } catch (c: kotlinx.coroutines.CancellationException) {
            throw c
        } catch (t: Throwable) {
            listError = t.message
        }
    }
    LaunchedEffect(srcTopic, onLive) { if (srcTopic.isNotBlank()) load() }
    var refreshing by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Black,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ServiceLogo(config.type, 22.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(config.label, fontFamily = Mono, color = MatrixGreen)
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MatrixGreen) } },
                actions = {
                    IconButton(onClick = { scope.launch { load() } }) { Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = MatrixGreen) }
                    IconButton(onClick = { barMenu = true }) { Icon(Icons.Filled.MoreVert, contentDescription = "Menu", tint = MatrixGreen) }
                    DropdownMenu(expanded = barMenu, onDismissRequest = { barMenu = false }) {
                        if (srcTopic.isNotBlank()) {
                            DropdownMenuItem(text = { Text("Send test message", fontFamily = Mono) }, onClick = {
                                barMenu = false
                                scope.launch {
                                    val r = org.phioster.sanctumd.net.ntfyPublishTest(src, srcTopic)
                                    android.widget.Toast.makeText(context, r, android.widget.Toast.LENGTH_SHORT).show()
                                    if (!r.startsWith("error")) { kotlinx.coroutines.delay(1500); load(clear = false) }
                                }
                            })
                        }
                        DropdownMenuItem(text = { Text("Edit service", fontFamily = Mono) }, onClick = { barMenu = false; onEdit() })
                        DropdownMenuItem(text = { Text("Delete service", fontFamily = Mono) }, onClick = { barMenu = false; confirmDelete = true })
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Black, titleContentColor = MatrixGreen),
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            if (tabs.size > 1) {
                // Equal-width tabs, the selected one underlined; nothing is cut off at the edge.
                Row(Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { i, (live, t) ->
                        val on = cur == (live to t)
                        Column(
                            Modifier.weight(1f).clickable { sel = i }.padding(top = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                // An own topic of a one-topic service is named by its server (e.g. "ntfy.sh"):
                                // the masked name alone read like a garbled live topic.
                                if (live) t else if (config.topics.size == 1) hostOf(config.baseUrl) else maskTopic(t), fontFamily = Mono, fontSize = 14.sp, maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                color = if (on) MatrixGreen else MatrixGreen.copy(alpha = 0.5f),
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                            Spacer(Modifier.height(8.dp))
                            androidx.compose.foundation.layout.Box(
                                Modifier.fillMaxWidth(0.8f).height(2.dp)
                                    .background(if (on) MatrixGreen else androidx.compose.ui.graphics.Color.Transparent),
                            )
                        }
                    }
                }
                HorizontalDivider(color = MatrixGreen.copy(alpha = 0.15f))
                Text(
                    if (onLive) "live push · ${hostOf(src.baseUrl)}" else "service · ${hostOf(src.baseUrl)} · ${maskTopic(srcTopic)}",
                    fontFamily = Mono, fontSize = 11.sp, color = MatrixGreen.copy(alpha = 0.5f),
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                )
            }
            val msgs = messages
            when {
                srcTopic.isBlank() -> Text("no topics configured, edit the service", fontFamily = Mono, color = MatrixGreen.copy(alpha = 0.6f), fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp))
                listError != null -> Text("error: $listError", fontFamily = Mono, color = WarnAmber, fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp))
                msgs == null -> Text("loading…", fontFamily = Mono, color = MatrixGreen.copy(alpha = 0.6f), fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp))
                msgs.isEmpty() -> Text("no messages in the last 48 h (ntfy.sh keeps only 12 h)", fontFamily = Mono, color = MatrixGreen.copy(alpha = 0.6f), fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp))
                else -> RefreshBox(refreshing, { scope.launch { refreshing = true; load(clear = false); refreshing = false } }, Modifier.fillMaxSize()) {
                    LazyColumn(Modifier.fillMaxSize()) {
                        items(msgs) { m ->
                            NtfyMessageRow(m, src, accent)
                            HorizontalDivider(color = MatrixGreen.copy(alpha = 0.08f))
                        }
                        item { Spacer(Modifier.height(24.dp)) }
                    }
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = Surface,
            title = { Text("Delete ${config.label}?", fontFamily = Mono, color = MatrixGreen) },
            confirmButton = { TextButton(onClick = { confirmDelete = false; onDelete() }) { Text("Delete", fontFamily = Mono, color = ErrRed) } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel", fontFamily = Mono, color = MatrixGreen) } },
        )
    }
}

/** The host of a server address for a short label, the address itself when it has none. */
private fun hostOf(url: String): String = runCatching { java.net.URI(url).host }.getOrNull().orEmpty().ifBlank { url }
