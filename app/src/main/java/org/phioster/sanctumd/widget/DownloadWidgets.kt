package org.phioster.sanctumd.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import org.phioster.sanctumd.MainActivity
import org.phioster.sanctumd.R
import org.phioster.sanctumd.data.DownloadStore
import org.phioster.sanctumd.model.DownloadEntry
import org.phioster.sanctumd.ui.theme.ThemeState
import org.phioster.sanctumd.ui.theme.ThemeStore
import org.phioster.sanctumd.ui.theme.dimInk

private val Bg: Color get() = ThemeState.palette.background
private val Green: Color get() = ThemeState.palette.accent
private val Dim: Color get() = ThemeState.palette.dimInk()

/** itemId sentinel in the Jellyfin deep link: open the downloads page instead of an item. */
const val OPEN_DOWNLOADS_ITEM = "@downloads"

/** Running first, then the queue in the order it will run. */
internal fun activeDownloads(entries: Collection<DownloadEntry>): List<DownloadEntry> =
    entries.filter { it.state == DownloadEntry.STATE_RUNNING || it.state == DownloadEntry.STATE_QUEUED }
        .sortedWith(compareBy({ it.state != DownloadEntry.STATE_RUNNING }, { it.addedAt }))

/** The status line under a title: a one-off percent snapshot, never a live bar. */
internal fun downloadStatusText(e: DownloadEntry): String = when {
    e.error.isNotBlank() -> e.error
    e.state == DownloadEntry.STATE_QUEUED -> "queued"
    e.sizeBytes > 0 -> "${(e.progress * 100).toInt()} %"
    else -> "downloading"
}

private suspend fun loadAll(context: Context): Collection<DownloadEntry> =
    runCatching { DownloadStore(context).read().values }.getOrDefault(emptyList())

/** Opens the downloads page of the server the first active download belongs to. */
private fun downloadsIntent(ctx: Context, serverId: String?): Intent {
    val i = Intent(ctx, MainActivity::class.java).setAction(Intent.ACTION_VIEW)
    return if (serverId != null) {
        i.putExtra("route", "service").putExtra("serviceId", serverId).putExtra("itemId", OPEN_DOWNLOADS_ITEM)
    } else {
        i.putExtra("route", "home")
    }
}

/** 1×1 tile: how many Jellyfin downloads lie ready for offline playback. */
class DownloadsTileWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        ThemeState.palette = ThemeStore.read(context)
        val ready = loadAll(context).filter { it.done }
        provideContent {
            val ctx = LocalContext.current
            Column(
                modifier = GlanceModifier.fillMaxSize().background(Bg).cornerRadius(18.dp).padding(4.dp)
                    .clickable(actionStartActivity(downloadsIntent(ctx, ready.firstOrNull()?.serverId))),
                verticalAlignment = Alignment.Vertical.CenterVertically,
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
            ) {
                Text(
                    ready.size.toString(),
                    maxLines = 1,
                    style = TextStyle(color = ColorProvider(Green), fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                )
                Spacer(GlanceModifier.height(2.dp))
                // A phone, not ↓: next to the NZBGet "↓ queue" tile the two read the same otherwise.
                Row(verticalAlignment = Alignment.Vertical.CenterVertically) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_phone),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(ColorProvider(Dim)),
                        modifier = GlanceModifier.size(11.dp),
                    )
                    Spacer(GlanceModifier.width(2.dp))
                    Text("offline", maxLines = 1, style = TextStyle(color = ColorProvider(Dim), fontSize = 10.sp))
                }
            }
        }
    }
}

/** List widget: titles of the running and queued downloads, refreshed on state changes and ⟳. */
class DownloadsListWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        ThemeState.palette = ThemeStore.read(context)
        val active = activeDownloads(loadAll(context))
        provideContent { Content(active) }
    }

    @Composable
    private fun Content(active: List<DownloadEntry>) {
        val ctx = LocalContext.current
        Column(GlanceModifier.fillMaxSize().background(Bg).cornerRadius(16.dp).padding(10.dp)) {
            Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Vertical.CenterVertically) {
                Text("downloads", style = TextStyle(color = ColorProvider(Green), fontSize = 12.sp, fontWeight = FontWeight.Bold))
                Spacer(GlanceModifier.width(8.dp))
                Text(
                    "⟳",
                    style = TextStyle(color = ColorProvider(Green), fontSize = 15.sp),
                    modifier = GlanceModifier.clickable(actionRunCallback<RefreshDownloadsAction>()),
                )
            }
            Spacer(GlanceModifier.height(6.dp))
            if (active.isEmpty()) {
                Text("no active downloads", style = TextStyle(color = ColorProvider(Dim), fontSize = 12.sp))
            } else {
                LazyColumn {
                    items(active.size) { i -> Item(ctx, active[i]) }
                }
            }
        }
    }

    @Composable
    private fun Item(ctx: Context, e: DownloadEntry) {
        Column(
            GlanceModifier.fillMaxWidth().padding(vertical = 4.dp)
                .clickable(actionStartActivity(downloadsIntent(ctx, e.serverId))),
        ) {
            Text(e.name, maxLines = 1, style = TextStyle(color = ColorProvider(Green), fontSize = 12.sp))
            val sub = listOf(e.subtitle, downloadStatusText(e)).filter { it.isNotBlank() }.joinToString("  ·  ")
            Text(sub, maxLines = 1, style = TextStyle(color = ColorProvider(Dim), fontSize = 10.sp))
        }
    }
}

/** ⟳: re-reads the local download list, no network involved. */
class RefreshDownloadsAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        DownloadsListWidget().updateAll(context)
        DownloadsTileWidget().updateAll(context)
    }
}

class DownloadsTileWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DownloadsTileWidget()
}

class DownloadsListWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DownloadsListWidget()
}

/**
 * Redraws both download widgets. Called on state changes only (start, done, failed, paused, deleted),
 * never per progress tick, so the battery is untouched. A broadcast rather than a coroutine,
 * because the service may be stopping when it calls this.
 */
fun refreshDownloadWidgets(context: Context) {
    val mgr = AppWidgetManager.getInstance(context) ?: return
    for (cls in listOf(DownloadsTileWidgetReceiver::class.java, DownloadsListWidgetReceiver::class.java)) {
        val ids = runCatching { mgr.getAppWidgetIds(ComponentName(context, cls)) }.getOrNull() ?: continue
        if (ids.isEmpty()) continue
        context.sendBroadcast(
            Intent(context, cls).setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids),
        )
    }
}
