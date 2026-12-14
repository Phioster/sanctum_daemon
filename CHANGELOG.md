# Changelog

All notable changes to **Sanctumd**, grouped by milestone. Newest first.
Versioning is `major.minor.patch`; the app is in daily use, now at 3.0.

## Unreleased
- Widgets no longer show every server offline after a refresh without network (battery saver cuts
  background apps off). The refresh waits for network, and a run that reaches no server keeps the
  last picture and tries again.
- The 1×1 shortcut icon widget follows the theme: background and icon in the theme colours instead
  of a fixed grey with a white icon.
- The two download widgets take on a new theme right away, like the other widgets, instead of
  keeping the old colours until their next redraw.
- Two homescreen widgets for Jellyfin offline downloads: a 1×1 tile (phone symbol, "offline") with the
  number of episodes ready offline, and a list with the titles still coming in. They redraw when a download starts, finishes or fails,
  not on every byte; ⟳ shows the current percent. A tap opens the downloads page.
- "Continue watching" has a preview picture in the widget list.
- Offline downloads no longer stop halfway. A dropped connection is retried and continues from
  the partial file; the phone stays awake for the transfer with the screen off; a download cut
  off when Android ended the app picks up again on the next start instead of hanging at its
  last percent; a cut-off stream is no longer marked complete.
- The watch leaderboard card opens on a tap: everybody's watch time, longest first, and per
  person the titles they watched with plays, time and the last day.
- Playback statistics no longer trust broken rows of the Playback Reporting plugin: a negative
  duration or a single play of more than six hours counts as zero time. One such row had turned
  the total into a negative number, in the stats screen and in the watch-time leaderboard.
- The playback tiles sit two per row, so the numbers have room; hours show one decimal.
- NZBGet has a block list in its menu: every release the duplicate check still remembers, one
  row per name, with a search field and "unblock". A history entry offers "Unblock release",
  which clears that name in one step so the same NZB can be grabbed again.
- Sanctumd no longer shows up in the share menu for every unknown file type. An .nzb still
  arrives through "open with", the file picker in NZBGet, or sharing from apps that know the
  NZB type.

## F-Droid groundwork (v3.0.1)
Nothing changes in the app. The build can now be reproduced from source by F-Droid, so a future
F-Droid listing can ship the same signed APK as this release page and updates work across both.
- Release builds no longer embed Google's encrypted dependency report.
- The Gradle version is pinned in `gradle/wrapper/gradle-wrapper.properties`.
- Store texts, icon and screenshots live in `fastlane/metadata`.
- Get it through Obtainium with the badge in the README.

## Sanctumd 3.0 (v3.0.0)
The first public release since 2.1.6. It collects the thirty-three versions below (2.1.7 to
2.1.39), which were only built for testing: **the app went from watching your stack to running it.**
- **Jellyfin administered from the phone:** server, transcoding and library settings, remote
  control with audio and subtitle tracks, Quick Connect, API keys, backups, plugins and their
  updates, metadata and artwork, collections, playlists, versions, music with lyrics and Instant Mix.
- **The \*arr apps beyond the queue:** edit titles, files per episode, rename to the naming
  scheme, tags, quality profiles, indexers, download clients, import lists and exclusions,
  blocklist, logs, backups; Prowlarr apps, tags and proxies.
- **Seerr:** edit, retry and fix requests, season details, people, recommendations, quotas,
  blocklist and Seerr's own settings.
- **NZBGet:** why a download failed and what to do about it, volume per news server, .nzb upload
  and sharing.
- **Everything else:** a demo mode to try it without a server, your own themes with a
  readability check, pushes with pictures and action buttons, one menu per service, pull to
  refresh everywhere.
- Nothing changed in the app since 2.1.39; this version is that build, released.

## Lyrics, Instant Mix and "more like this" (v2.1.39)
- **Lyrics** ("lyrics" in now playing): whatever lyrics Jellyfin has for the song. Timed lyrics
  follow along: the line being sung lights up and stays in view, and tapping a line jumps
  there. Plain lyrics read like a page. The cover shrinks while they are open so more lines fit.
- **Instant Mix**: "instant mix" in now playing starts Jellyfin's mix from the song that is
  playing, "mix" next to play and shuffle does it from a whole album. The mix replaces the queue,
  with covers taken from each song's album.
- **More like this**: under an album's running order, a row of albums Jellyfin finds close to
  it; a tap opens that album.

## Volume per news server, and NZB files from the share menu (v2.1.38)
- **News servers** (NZBGet menu): how much each provider delivered today, in 7 and 30 days and
  in total, the last 30 days as bars, and how many articles it actually had, green, amber or red.
  Fill servers are marked as such, switched-off ones say "off". Every server keeps the counter
  you reset yourself (to track a block account, say), with "reset" next to it.
- **Upload NZB files.** Share an .nzb from the browser, a file manager or a mail app to
  Sanctumd, or open it with Sanctumd: a dialog asks which NZBGet (when there are several),
  which category (read from NZBGet) and whether to add it paused. "Upload NZB" in the NZBGet
  menu does the same from a file picker; adding by URL is still there.
- Files that aren't NZBs are turned away before anything is sent, and the upload goes through
  Safe Mode. The share only opens the dialog after the app lock.

## A tidier service menu (v2.1.37)
- **The ⋮ menu is a sheet now.** Radarr, Sonarr and Lidarr had grown a dropdown of fifteen
  plain lines, taller than the screen. It opens as a sheet from the bottom instead: the main
  actions as buttons on top ("Search & add", "Manual import"), the rest as tiles with icons in
  groups (Library, Connections, System). Prowlarr, NZBGet, Seerr and Jellyfin use the same sheet.
- **Removing a service asks first.** "remove" sits apart at the bottom, in red, and needs a
  second tap. Before, "Delete" was one slip below "Edit" and removed the service at once.

## Renaming, tags, import lists, download clients and proxies (v2.1.36)
- **Rename files** (a title's menu in Sonarr, Radarr and Lidarr): shows which files the naming
  scheme would rename, old name above new, all ticked; untick what should stay and rename the rest.
- **Tags**: the service menu lists every tag with where it is used ("3 series · 1 download
  client"), to add, rename or delete; a title's menu sets its tags, and a tag typed there is
  created and picked in one go. Prowlarr has the same for its indexers (indexer menu, Tags).
- **Import lists**: what is set up, whether each adds automatically and how often it refreshes,
  and "Sync now".
- **Download clients**: protocol, priority, enabled, and "Test all", which shows per client
  whether the *arr can reach it and, if not, why.
- **Prowlarr indexer proxies** (FlareSolverr, SOCKS…): which exist, whether any indexer uses them
  through a tag, and "Test all".

## Jellyfin server, transcoding and library settings (v2.1.35)
- **Server settings** (new "Server" tile in the Jellyfin dashboard): server name, Quick Connect,
  metadata language and country, chapter images, when something counts as watched or
  resumable, library scan pacing, trickplay (hardware, key frames only, interval, widths,
  quality) and how long logs and activity are kept.
- **Transcoding** (new "Transcoding" tile): hardware acceleration (NVENC, Quick Sync, VA-API,
  AMF, V4L2, Rockchip, VideoToolbox) with its device, which codecs decode in hardware, 10-bit
  decoding, hardware/HEVC/AV1 encoding, tone mapping, encoder preset and quality, threads,
  deinterlacing, downmix, throttling and segment deletion.
- **Library options** ("options" in a library's dialog): enabled, real-time monitoring,
  metadata refresh interval, language and country, NFO saving, embedded titles, series
  grouping, chapter and trickplay images, subtitle downloads and languages, and the metadata
  and image providers per item type: tick which run, arrows for their order.
- Only what you touch changes: each page reads the server's whole settings object and sends
  it back with just your edits, so fields the app doesn't show stay exactly as they were.
  Changed fields are marked, the save button counts them, "undo changes" resets, and numbers
  out of range are flagged before anything is sent. Saving goes through Safe Mode.

## Theme editor, and red for the AE86 (v2.1.34)
- **Make your own themes.** Settings, theme, "new theme": pick the three colours a preset row
  shows (accent, background, cards), by hex or with hue, saturation and brightness sliders,
  starting from any preset. A live preview shows a card, numbers, muted text, a chip and a
  button in your colours; save as many named themes as you like, edit or delete them later.
- **It tells you where it stays readable.** Under every slider a strip shows green where the
  theme reads well, amber where it gets tight and red where it doesn't, checked the way the
  app actually draws (text on background and cards, muted text, error red and warning amber)
  and in every background mode, so switching to OLED or anthracite later can't break it.
  "make readable" moves the colours into the green; unreadable themes can't be saved.
- **AE86 Panda goes Initial D.** White ink stays, the background and cards are now a deep red,
  strong enough to survive "OLED black".

## Demo mode, cleaner switch (v2.1.33)
- **Switching shows the right world at once.** Turning demo mode on or off now drops the
  cards' cached data and reloads them, so the dashboard no longer shows the previous
  world's calendar or leaderboard until a pull-to-refresh.
- New screenshots in the README and on the website, all taken in demo mode.

## Demo mode (v2.1.32)
- **Try it without a server.** "no server yet? try the demo" under the add-service form (and
  in the empty service list), or "demo mode" in Settings, opens a busy made-up server: a
  Jellyfin with films, shows and music, six people watching, Radarr/Sonarr/Lidarr with a full
  calendar, downloads running in NZBGet, Seerr requests, Prowlarr indexers and ntfy pushes
  with posters. Titles, posters and cast are public TMDb data; albums come from Apple's
  public charts.
- **Your own setup stays untouched.** The demo answers inside the app and never reaches the
  network for its data; your services and dashboard stay stored as they were, background
  checks, widgets and notifications keep using them, and nothing typed in the demo is saved.
- **Easy way out.** While the demo runs, an amber "DEMO exit" chip sits in the home bar; one
  tap and your own services are back.

## Pictures in pushes, and Seerr's settings (v2.1.31)
- **Pictures in pushes.** A ntfy message with an image attached (a webhook's poster) shows it
  large in the expanded notification and as its thumbnail; the topic list shows it too. The
  login token only goes along when the image sits on the ntfy server itself.
- **Tags and Markdown.** Tags that stand for an emoji ("warning", "tada", …) lead the title like
  in the ntfy app, the rest show as #labels; Markdown messages are bold/italic/code in the app
  and plain text in the shade.
- **Test message.** "Send test message" in the ntfy menu publishes to the topic, to check the
  whole push path end to end.
- **Seerr settings.** "Settings" in the Seerr menu edits the General page: title and URL,
  display language, image caching, discover and streaming region, discover language, the
  blocklist-by-tag options, hide available/blocklisted, partial and special requests, the
  YouTube URL. Only these fields change; everything else is sent back as it was.
- **Jobs & cache.** Interval jobs get "edit" (every N minutes/hours), a running job "cancel",
  and below the jobs the API caches with hits, keys and size, each with "flush".

## Episodes before requesting, and actors' pages (v2.1.30)
- **Season details when requesting.** In the request dialog of a series every season opens
  into its episode list with air dates; dates still ahead are marked, so a half-aired season
  is visible before asking for it.
- **Person pages.** A face in a title's cast opens that person: photo, birth, biography and
  everything else they played in, newest first; a tap opens that title.

## Video playlists play on (v2.1.29)
- **Up next in a playlist.** A film or episode started from a playlist (by a tap, or "play all")
  runs on through the list: near the end the same card as for episodes shows what comes next
  and where ("UP NEXT · 3/12"), counts down when autoplay is on, and "play now" jumps right
  away. Songs in a mixed list are skipped; at the list's end playback stops instead of jumping
  into a series.

## Playlists, picking several titles, merging versions (v2.1.28)
- **Playlists.** The Jellyfin media home has a PLAYLISTS row with every playlist and "+ new".
  An opened playlist shows its running order: move titles up and down, remove them, rename
  the list, share it (public, or with chosen users who may or may not edit) and delete it.
  A music playlist plays as one queue, with "play all" and "shuffle"; in a list with films a
  tap opens the title.
- **Add to playlist.** A film, episode or song has "Add to playlist…" in its menu, into an
  existing list or a new one.
- **Pick several.** A long press on a title in a library starts picking; tap more, then add
  them all to a playlist at once.
- **Merge versions.** With two or more films picked, "merge versions" folds them into one
  title with versions, the counterpart to "Split versions".

## Logs, backups and import exclusions for the *arr apps (v2.1.27)
- **Logs.** Sonarr, Radarr, Lidarr and Prowlarr have "Logs" in their menu: newest first,
  from errors only up to info; a line with an exception opens it on a tap.
- **Backups.** "Backups" lists the app's backups, makes one now and deletes old ones (second
  tap). Restoring stays in the web UI, since it restarts the app.
- **Import exclusions.** Sonarr and Radarr list the titles an import list must not add again;
  "remove" lets the list add a title on its next sync. Until now exclusions could only be set
  while deleting.

## Tracks on the TV, and plugin repositories (v2.1.26)
- **Audio and subtitle tracks from the remote.** While something plays, "remote" lists its
  audio tracks and subtitles (with "off"); a tap switches the TV over.
- **Plugin repositories.** "repositories" under the plugin catalog lists where plugins come
  from; switch one off, remove it (second tap) or add one by name and manifest URL.

## Pull to refresh, and lists that keep up by themselves (v2.1.25)
- **Pull to refresh everywhere.** Sonarr/Radarr (list and detail), NZBGet, Prowlarr, Seerr,
  Jellyfin, ntfy and the stats screen refresh with a pull down, like the home screen.
- **Auto refresh where things move on their own,** and only while the screen is open; in the
  background it stops:
  - NZBGet queue every 3 s while downloading or unpacking, every 15 s when idle;
  - Sonarr/Radarr queue and history every 10 s;
  - Jellyfin Now Playing every 5 s, and the task list every 3 s while a task runs;
  - Seerr requests every 30 s.
  Libraries, settings and catalogs only refresh on a pull, since nothing changes there by
  itself.

## Jellyfin admin: keys, remote, plugin updates (v2.1.24)
- **Cancel a task.** A running scheduled task has "cancel" next to its progress.
- **API keys.** A new "API keys" tile lists the server's keys with the app that uses them; a
  tap copies a key, "+ new key" creates one, and revoking asks first, since whatever uses the
  key stops reaching Jellyfin.
- **Plugin updates.** The plugin list checks the catalog and marks plugins with a newer
  version; "update to vX" installs it (restart the server afterwards).
- **Remote control.** Sessions that accept commands get "remote": arrows, OK, back, home,
  the OSD and volume, for a TV on the couch, also while nothing plays.
- **Split versions.** A film Jellyfin merged from several files can be split again from its
  menu.
- **Upload a subtitle.** "Upload subtitle…" on a film or episode sends a .srt/.ass/.vtt from
  the phone, with language, forced and hearing-impaired flags.

## A queue that says more, and acts on several at once (v2.1.23)
- **Richer queue rows.** Each download shows its ETA at the current speed (counting the items
  ahead of it), category, priority, how old the release is and, once articles are missing,
  its health in amber. While one is being repaired or unpacked, that step and its progress
  appear under it.
- **Pause for a while.** "pause for…" next to the pause buttons stops downloading for 30
  minutes, an hour or three; NZBGet resumes by itself, and the header says until when.
- **Post-processing on hold.** The menu pauses or resumes repair and unpack separately from
  downloading, e.g. while the disk is busy.
- **Several at once.** A long press on a queue item starts picking; tap more, then pause,
  resume, move to the top or delete them all in one go.

## Seerr's log opens (v2.1.22)
- **"Logs" failed with a JSON error.** Seerr's spec describes the log as a bare list, but
  Seerr 3.3 pages it like every other list. Both shapes are read now.

## More from Seerr: upcoming, related, blocklist, quotas, logs (v2.1.21)
- **Upcoming.** Discover has an "upcoming" view: films and series not out yet, alternating.
- **Recommended and similar.** A title's page ends with two poster rows; a tap opens that one.
- **Blocklist.** "block from discover" on a title's page keeps it out of discover and requests;
  "Blocklist" in the Seerr menu lists what is blocked and lets a title back in.
- **Delete the file through Seerr.** A request whose title is available can delete the file
  in Radarr or Sonarr from its detail, after a second tap.
- **Per-user requests and quota.** A user in "Users & stats" opens their movie and series
  quota and their recent requests.
- **Seerr's log.** "Logs" in the Seerr menu, from errors only up to info.

## Collections, and buttons on pushes (v2.1.20)
- **Jellyfin collections.** "Collections…" in a title's menu lists every collection with the
  ones holding the title ticked; a tap adds or removes it, and a new collection can be started
  from the title right there.
- **ntfy action buttons.** A push that carries actions now shows them as buttons, up to three,
  as the ntfy app does. "view" opens its address; "http" sends the request the publisher
  described (method, headers, body) without opening the app, and can dismiss the notification
  afterwards. Only http(s) addresses are accepted.

## NZBGet's log, and a request changed before approving (v2.1.19)
- **NZBGet log.** "Log" in the NZBGet menu shows the server's last 200 messages, newest
  first, errors in red and warnings in amber, with a switch to hide everything else. "Show
  log" on a history entry shows that one download's messages, where a failed unpack or a
  server's refusal is spelled out.
- **Edit a pending Seerr request.** Next to Approve and Decline: "Edit" changes the quality
  profile, the folder (the private archive, say) and, for a series, the seasons before the
  request goes out. Seerr replaces what it is sent, so a series always sends its seasons back.

## What airs next, what is missing, and server backups (v2.1.18)
- **Upcoming and missing episodes.** Two new tiles on the Jellyfin dashboard: "Upcoming"
  lists the next episodes of your shows with their air date, "Missing" the aired episodes
  Jellyfin knows of but has no file for, newest first. Browsing still hides those on purpose.
- **Server backups.** The "Backups" tile lists the server's backup archives and creates a new
  one; the database is always in it, metadata, trickplay and subtitles are optional. Creating
  waits up to ten minutes for the archive instead of giving up after twenty seconds.
  "restore" rolls the server back after a confirmation that spells out the date. Needs
  Jellyfin 10.11 or newer and says so on older servers.

## Edit Jellyfin metadata and pick the artwork (v2.1.17)
- **Edit metadata.** "Edit metadata…" in the detail menu changes title, original and sort
  title, year, overview, genres, tags and parental rating, and can lock the item so the next
  refresh doesn't undo the edit. Jellyfin replaces the whole item on save, so the edit is
  written onto the full item the server sent; cast, provider ids and studios stay as they are.
- **Pick the artwork.** "Images…" shows what the metadata providers offer as poster,
  backdrop, logo or thumb, with provider, language and size. A tap sets it; "upload from
  phone" takes one from the gallery instead.

## Edit a title, and see what is on disk (v2.1.16)
- **Edit a series or movie after adding it.** "Edit" in the title's menu changes the quality
  profile, for a series also its type (standard, anime, daily) and season folders, for a
  movie when it counts as available. Only the chosen fields change; everything else is
  written back exactly as Sonarr or Radarr sent it.
- **The file behind every episode and movie.** An episode with a file now shows its quality
  and size instead of just "downloaded", amber while the profile still wants an upgrade; a
  movie shows the same under its facts. Tapping it opens the details: video, audio and
  languages, subtitles, release group and path, and "Delete file", which removes the file but
  keeps the entry, so a monitored title is searched again. Deleting asks for a second tap.

## Episodes from the first one, or the newest (v2.1.15)
- **A season now reads from episode 1.** Sonarr sends a season newest first, so a season of
  60 episodes opened on episode 60. The order is now episode 1 first, and the switch next to
  "EPISODES" turns it to newest first. The choice is remembered for every series.

## Push priorities, and Prowlarr's apps in view (v2.1.14)
- **ntfy priorities are honoured.** Every live push used to land on one loud channel. Priority
  1 and 2 now arrive silently on "Live push · quiet", priority 5 on its own "Live push ·
  urgent" channel, which Android lets you allow through Do Not Disturb on its own. 3 and 4
  stay on the original "Live push" channel, so its settings still apply.
- **Prowlarr's connected apps.** "System, apps & tasks" lists the apps Prowlarr feeds its
  indexers to, with their sync level, and "sync indexers to apps" pushes them now, the same
  as Prowlarr's own "Sync App Indexers" button.

## Why a download failed, and what to do about it (v2.1.13)
- **NZBGet history says why.** "FAILURE/UNPACK" only named the stage. A failed entry now
  carries the reason under it: password protected, disk full, repair failed, or the health
  next to the minimum it needed.
- **Three new actions on a history entry.** "Retry failed articles" fetches only what was
  missing instead of the whole download; "Post-process again" reruns repair and unpack;
  "Mark bad, grab another" tells Sonarr/Radarr the release is bad, so they blocklist it and
  look for a different one.

## Seerr repairs: retry, fix a stuck status, run a job now (v2.1.12)
- **Retry a failed request.** A request that never reached Radarr or Sonarr shows "Retry
  request" in its detail. Seerr versions without the route say so instead of failing quietly.
- **Fix a stuck status.** The request detail now shows the title's own media status next to
  the request's. "Mark available" ends a "processing" that outlived the download; "Reset
  media" clears Seerr's entry and its requests so the title can be requested afresh. Reset
  asks for a second tap, and files in Radarr/Sonarr are not touched.
- **Run a job now.** The Seerr menu has "Jobs": every scheduled job with its next run, each
  startable on the spot. The way out when Seerr waits hours for its next Jellyfin scan.

## A title's history, a refresh, and a season searched in one tap (v2.1.11)
- **History per title.** The menu of a series, film or artist has "History": everything
  that was grabbed, imported, failed or deleted for it, newest first, with the episode named
  for a series. A grab can be blocklisted from there, as in the global history.
- **Refresh & scan.** Re-reads the metadata and rescans the folder of one title, the button
  Sonarr and Radarr have on their own pages. The command takes a list of ids, and an empty
  list would refresh the whole library, so the title's id is always sent.
- **Automatic season search.** The search icon of a season header now offers "Automatic
  search" next to "Interactive search": one tap and Sonarr looks for the whole season itself,
  season packs first.

## Quick Connect button in tone (v2.1.10)
- **The Quick Connect button sat on a grey slab** between the green-tinted server card and
  tiles. It now uses their tint.

## Four Jellyfin server tools (v2.1.9)
- **Approve a Quick Connect code from the phone.** The TV client shows a code while it signs
  in, and until now it had to be approved in Jellyfin's web interface. The Jellyfin dashboard
  now has a button for it: type the code and the other device is signed in as your user.
- **Refresh metadata the way Jellyfin's own dialog does.** The detail menu of any title has
  "Refresh metadata…": scan for new files, search for missing metadata, or replace all of
  it, optionally replacing the images too, the usual fix for a wrong poster. The quick scan
  buttons also send the modes explicitly now; without them the server falls back to `None`.
- **Disk space at a glance.** A new Storage tile lists every library folder and the server's
  own folders with free and used space, the bar turning amber above 90 %. It needs Jellyfin
  10.11 or newer and says so on older servers.
- **Remove a device.** Each device in the list can be removed, which signs it out. The device
  this app is signed in as is marked and cannot be removed from here.
- Four empty lists read "no st.devices" and the like, a leftover of an old rename. Fixed.

## Seasons in reading order (v2.1.8)
- **Season 1 now comes first.** A Sonarr series listed its seasons newest first, with the
  specials somewhere in the middle of the scroll. They now read top to bottom from season 1,
  and the specials stay at the very end.

## Seasons you can monitor and fold away (v2.1.7)
- **A Sonarr season can be monitored on its own.** Until now a series had a monitor switch
  for the whole series and one per episode, but nothing in between, so following a single
  season meant tapping every episode. Each season header now has its own switch. It sets the
  season the way Sonarr's own page does, and then sets that season's episodes to match.
- **Seasons fold open and closed.** A long series used to be one endless list of episodes.
  As on Sonarr's website, only the newest season starts open; tapping a season header opens
  or closes it.

## A TV that finds its server, and a cleaner Continue Watching (v2.1.6)
- **Server search found nothing when the server was a phone with its screen off.** A
  Jellyfin server running on an Android phone drops broadcasts while the screen is off: the
  Wi-Fi chip discards them unless an app holds a multicast lock. Direct messages still get
  through, so the search now also asks every address in the local /24 network directly.
- **Continue Watching showed a season and a series next to the episode.** Without asking for
  videos only, Jellyfin also reports the season and the series of a half-watched episode as
  resumable, each as its own tile. The query now asks for videos only, as Jellyfin's own web
  client does. This applies to the app, the TV client and the widget alike.
- **The TV detail buttons no longer get squashed.** A series shows four buttons in one row.
  On the TV the width ran out: the third shrank to a sliver with its label wrapping letter by
  letter, and the fourth disappeared. The row now wraps, and button labels stay on one line.

## Notifications that say when they are blocked, and a calendar that pages again (v2.1.5)
2.1.4 was set in the build but never published, so its changes ship here as well.
- **Notifications could stop without a trace.** Android can take the notification
  permission away again, after a reinstall or a dialog dismissed once. The app only asked
  for it at the moment a switch went from off to on, so with the switches already on it
  never asked again: live push stayed connected, the system dropped every message, and
  nothing on screen said so. Both notification screens now show a warning while Android is
  blocking them. Tapping it opens the system settings, which still works after Android has
  stopped offering the permission dialog at all.
- **Webhook text arrived with HTML entities in it.** Jellyfin's webhook templates escape the
  values they insert, so a title with a non-breaking space showed up as
  `Lion Fist -&#160;Kampf der Champions`. Entities are now decoded before a notification is
  shown. Anything not recognised stays exactly as it came in, so a bare `&` survives.
- **The month arrows in the universal calendar were gone.** When they became icons, their
  size was set before their padding, and the padding ate the whole width: zero pixels left
  to draw in. The jump-to-today button only appears in another month, so it vanished with
  them. The tab arrow in home edit mode had the same fault.
- **Dashboard rows open the item, not just the service.** Queue, missing, calendar, history
  and the universal calendar now jump to the film, series or artist a row is about, and the
  media dialog links through to it. Seerr requests and the NZBGet history still open the
  service: the first does not carry the id, the second has no item to open.
- **Every install is its own device in Jellyfin.** All installs reported the same device id,
  so phone and TV were one device to the server, and the version shown there was a stale
  `0.3.0`. The id is now generated once per install and the version comes from the build.
  After updating, the app appears in Jellyfin as a new device; the old `sanctumd` entry can
  be deleted there.
- **New theme preset: Solarpunk.** A sage accent on dark forest-floor surfaces, for
  wallpapers that are green and muted rather than neon.

## Onboarding unblocked, and a dialog that stopped waiting (v2.1.3)
- **The first screen after installing was half-hidden.** With three-button navigation the
  `next` button of the intro sat under the system bar: label cut off, a tap in the middle
  went to Android. Gesture navigation hid the problem. A new automated walk through the
  intro found it on its first run. Two more screens had the same gap in a milder form.
- **"System & health" stopped waiting for the slowest answer.** It asked for version,
  health and disk usage and waited for all three. Disk usage is not broken, it is slow:
  on a server that is not a tidy Docker host it walks every mount point, which can pass a
  minute, and the shared 20 s read timeout cut it off every time. Version and health now
  appear at once and the disks fill in when they arrive, so the numbers show up at all.
- **The same dialog now shows the About block:** .NET, database and version, migration
  level, mode, uptime, data and startup directory. All of it was already in the answer;
  only the version was being read out of it.
- **Picture-in-picture engages by itself** from Android 12 when you leave during
  playback, and shrinks out of the video instead of the whole black screen. Android 9 and
  10 now reach into the camera cutout too; they had been handed a value they do not know.
- **Small print.** Five icons that carried the only information in their place said
  nothing to a screen reader. Fourteen German strings were still in the television
  client. Six Lint errors are gone, including a `StateFlow.value` read inside composition.
  The Lint report is no longer discarded after every build, and the launch smoke test
  runs when the app changes, not only when the test does.

---

## The player taken apart, and the TV client on a real television (v2.1.2)
- **The television client ran on a television.** 2.1.1 shipped it untested on real
  hardware. It has now been driven with a remote on an Android TV box: the D-pad moves
  focus and playback works. That last part is the point, because libmpv and its codecs
  are the whole reason the TV flavour exists, and no emulator here could answer whether
  it loads on a 32-bit stick.
- **Settings subpages open at the top.** Opening "about" showed the page already scrolled
  down, with the name and version above the fold. The list and an opened subpage shared
  one scroll position; they keep separate ones now.
- **Arrows and dots come from the theme.** Expand arrows, the calendar's month arrows,
  the bullets in the dashboard and the shortcuts, the folder marker in the \*arr browser,
  the player's seek indicator and the selection dots in the television menu were plain
  characters inside labels. They are icons now. The D-pad help stays as characters on
  purpose: it describes keys on a remote.
- **The player screen taken apart.** Its five overlays moved into their own file. The
  `PlayerScreen` composable went from 689 lines to 565 and the television player from 414
  to 397. Those count the function; the file itself only went from 1099 to 1063, since the
  code moved next door.
- **Small print.** The \*arr import dialog says "unmatched" instead of a bare dash. The
  last German strings in the television client were translated. The launch smoke test runs
  again after installing from a path that stopped existing when the flavours arrived.

---

## A new signing key, and four screens taken apart (v2.1.1)
- **Signed with a new key.** The password to the old one was only in the build secrets,
  where nobody can read it back. If those were ever lost, the app could never be updated
  again and everyone would have had to uninstall it. So the key was replaced now, while
  the release had no downloads yet and it costs almost nothing. The cost is one
  reinstall: this build cannot update over 2.1.0, Android refuses that. Export your
  configuration first (settings, backup / data), install, then import it back.
- **Four screens taken apart.** Seerr went from 810 lines to 378, the \*arr screen from
  668 to 370, Jellyfin from 585 to 433, Prowlarr from 474 to 280. Dialogs now hold and
  load their own state instead of being fed by the screen behind them. Nothing about
  this is visible; it is the kind of work that makes the next change possible.
- **Characters stopped standing in for icons.** A tick, a star and a heart were sitting
  in labels where the font decides how they look. They come from the theme now. Three
  German strings in the television client were translated as well.

## A second app for the television (v2.1)
- **Films play again.** 2.0 handed libmpv all its HTTP headers as one string, and the option
  that takes them splits on commas. A Jellyfin `Authorization` header is made of commas, so
  the server received a torn-up request and answered 400. Each header now goes in on its own.
  Nothing plays on 2.0; anyone on it needs this build.
- **An Android TV client**, built from the same source as a second APK. It is a Jellyfin
  streaming client and nothing else: the dashboard, the service list, the widgets and the
  background services are *removed* in the TV manifest rather than merely hidden, so the
  build has one launchable screen and no way to reach the rest.
- **Signing in from the sofa.** Servers are found by broadcast on the local network;
  Quick Connect shows a code on the television that you approve on your phone, because
  typing a password with a remote control is miserable. Username and password still work
  where Quick Connect is switched off.
- **https is tried before http** when you type a bare address, and the sign-in screen says
  so when the address it settled on is unencrypted. The password and the Quick Connect
  secret travel over that address moments later, and nobody inspects a URL bar on a TV.
- **libmpv does the decoding**, which is the whole point on a cheap stick: the codec gaps
  that make other clients stutter stop mattering. The panel's refresh rate is matched
  before playback begins, never during it. Switching mid-stream tears the picture.

## Small print (v2.0.1)
- **The task switcher no longer shows what the lock hides.** With the app lock on, the
  screen was covered on open, but Android had already taken its thumbnail for the
  recents list, and that one anybody could see. On Android 13 and up the thumbnail is
  suppressed while the lock is on. Screenshots keep working; only the preview goes.

## Everything the audit found, and a number to point at (v2.0)
- **A tagged release at last.** Until now the only way to get Sanctumd was the
  rolling dev build, whatever master happened to be that hour. 2.0 is the first
  version with a tag behind it and a signed APK built by the release workflow.
- **A full security audit of the repository**, and every real finding fixed.
  That is why the number jumps rather than creeps.
- **Credentials stopped leaking into URLs.** The Jellyfin token travelled in the
  query string of every music stream and artwork request, where server logs and
  proxy logs keep it; it now rides in a header on the track. Redirects can no
  longer switch from https to plain http with the credentials still attached.
- **The media session answers only to this app.** Any installed app could
  connect to the player's MediaSession and read what it published.
- **Download filenames are built, not borrowed.** The server's `container`
  string went into a path unchecked. A `../` in it wrote outside the download
  directory. Names are assembled from sanitised characters now, and the finished
  path is verified against its directory before a byte is written.
- **TLS verification is never off.** With the bundled CA file missing, mpv fell
  back to `tls-verify=no` for every stream, silently. It verifies always, and
  adds the bundle only when it is really there.
- **The lock no longer flashes the dashboard** before it covers it: an unset
  preference read as "off" for one frame.
- **Smaller edges closed.** Widget configuration screens check the widget is
  theirs before writing to it, notification ids are allocated here instead of
  taken from whatever the ntfy server sends, only http and https open in the
  browser, and destructive-action prompts name the host rather than a whole URL
  with its query string.
- **A build without the release key says so in its version name**, so it cannot
  be mistaken for one.
- **The stats screen speaks English again.** Its section headings, playback tiles
  and the trends hint had drifted into German. The app is English-only for now, so
  they are back in line, as are the last few German code comments. The language
  names in the player stay as they are: a track labelled "Deutsch" is found by
  matching that word, and a language is written in its own language.
- **Music plays again.** Tapping a track did nothing at all: the detail sheet closed
  itself and *then* launched the fetch, but `rememberCoroutineScope()` dies with its
  composable: the coroutine was cancelled before it ever reached the network. Fetching
  a track and handing it to the player now runs in the view model's scope, which
  outlives the screen, as playback that continues in the background should.
- **And it says so when it cannot.** Three layers of the music path each swallowed
  their own error, so a failure produced no message, no log line and no clue. The
  reason the bug above hid as long as it did. All three speak now, on screen and in
  the log.
- **The lock screen gets its controls back.** The audit's session callback admitted
  only this package, but media3 routes the lock screen, Bluetooth and car head units
  through the platform session under a fixed sentinel package name, so the callback
  shut them all out. It is withdrawn: the credential it was guarding left the metadata
  in the same round, which was always the real protection.
- **No cover means no cover URL.** An album without artwork still handed every one of
  its tracks the album's image address, so each one pointed at a 404 and the session's
  bitmap loader ran into it once per track.
- **The Jellyfin tile counts music too.** It showed films, series and what is playing,
  and passed over the song count the server had been sending all along.
- **An album is an album now.** Music used to open the same expanding folder rows a
  series does: a tap drilled one level deeper and a track needed the detail sheet before
  it played. A Jellyfin album opens its own screen instead: the cover, the artist and
  year, the running time, and a numbered track list where a tap plays and a long press
  still opens the details. Play and shuffle sit on the album itself, and Now Playing has
  the shuffle and repeat controls a player is expected to have (all, one, off).
- **Looking a title up before adding it.** Radarr, Sonarr and Lidarr answered a search
  with a list of titles and years, and the first tap went straight to the add dialog,
  even though the plot, the poster, the runtime and the rating were in the answer and thrown away.
  A search now has its own screen with posters, and a hit opens an info screen: cover,
  rating, runtime, genres, plot, and whether the service already holds it. Adding is one
  button there rather than the only thing the list can do. Seerr's search does the same,
  through the detail sheet it already had. Both are reached from a menu entry that now
  says **Search** instead of "Add new" / "New request". It was findable only if you
  already knew it was there.
- **One place for the app's symbols.** The same action wore two different icons two
  screens apart: some buttons drew a vector icon, others carried the character in their
  label (`"⬇  download"`), and the mono font has no glyph for several of those, so
  Android substituted a different font per character. Every action icon now comes from
  one registry, named for what it means rather than what it looks like, the way colours
  come from the theme. The mini player, the download tiles, the card editor, the Live TV
  rows and the session controls draw icons now instead of characters; what stays text is
  what was always text: a tick in a table, a chevron, the star on a pinned service. The
  home screen widgets keep their character: a widget renders through RemoteViews, where
  an icon has to be a drawable rather than the vector the app uses.
- **And the warning colours come from the theme too.** Amber marked pending downloads,
  blocked imports and "tap again to confirm" in 32 places, each one writing the colour
  out by hand: two slightly different ambers, as it turned out, plus a third copy of
  the error red. They are three named tokens now. Like the error red they deliberately
  do not follow the palette: a warning tinted to match the accent stops reading as one.
- **The app lock promises only what it keeps.** The switch read "Require
  fingerprint/face or device PIN on open", which sounds like the data is sealed
  behind it. It is not, on purpose: the Keystore key is not bound to user
  authentication, because live push, widgets and downloads have to decrypt while
  the phone is in your pocket, that is the whole reason they exist. The lock
  gates the screen, and the switch, the hint beneath it and SECURITY.md now all
  say so.

## The about screen answers for itself (v1.58)
- **What the app is**, on the page people open first: the services it speaks to, and
  tappable links to the source, this changelog, the issue tracker and the licence. The
  repository address used to be text you could not even tap.
- **A diagnostics block built for a bug report.** Version, Android, device and the kinds
  of services configured, with one tap to copy it. Kinds and a count only: no labels, no
  addresses, no keys, so it is safe to paste into a public issue.
- **The bundled work of others**, with their licences.

## Where a title streams, and Jellyfin 12 (v1.55 – v1.56)
- **Streaming availability** in the Seerr, Radarr and Sonarr detail screens:
  the services a film or series runs on, as a row of provider logos. The data
  comes from TMDB through the Seerr you already configured; the app carries no
  TMDB key of its own. Availability is always per country, so the region is
  shown and selectable, and a region TMDB knows nothing about drops the row
  entirely rather than showing an empty one. Cast and availability now arrive in
  a single Seerr call instead of two.
- **Media segments.** Intro and outro markers are queried the way Jellyfin 12
  expects, with the repeated-parameter form, and the remaining Jellyfin calls
  were moved to the procedures valid from server 12 on.

## Ambient glow (v1.53 – v1.57)
- **Colour bleeds out of the picture into the letterbox bars**, YouTube-style,
  following the scene. libmpv renders into a SurfaceView, so the app never sees
  the frames: the colours come from Jellyfin's **trickplay** tiles instead, one
  small sheet covering minutes of film.
- Items without trickplay **fall back to the artwork's colours**; items with
  neither keep their black bars.
- An **ambient line in the info panel** says what the glow is currently doing,
  a **switch** in the player settings turns it off, and the seekbar was pared
  back to match.
- The wash is **averaged down to ten pixels** before it is stretched out, so it
  reads as fields of colour rather than a recognisable picture. That downscale
  is the whole blur. There is no blur pass to pay for on old hardware.

## Playback statistics (v1.50 – v1.52)
- **A statistics screen for playback.** What was watched, by whom, and what it
  cost the server, in the house style, with readable labels and bar fills that
  are actually visible.
- Sections and chart titles were given **distinct levels** so a page reads as a
  hierarchy instead of a list of equals.
- **Transcoding is counted honestly**: live TV no longer counts as avoidable
  transcoding, and a remux is counted apart from a real re-encode, because they cost
  the server entirely different things.

## Deeper service coverage (v1.44 – v1.49)
- **Series and seasons get pages of their own**, and the Jellyfin screen was
  split into one file per tab behind them.
- **Seerr requests reach Radarr and Sonarr.** A request made here lands in the
  service that has to act on it.
- **Collections**, with the films still missing from them and their download
  status.
- **Lidarr can hand-import a stuck download** instead of leaving it wedged.
- **Notifications carry the time the event happened** and open the thing they
  are about; a failing watchlist now says so instead of looking empty.

## Themes and the services list (v1.34 – v1.43)
- **Theme presets with a separate background choice**, then **two-tone presets**:
  Synthwave reworked, Tron and Toxic in place of Nord and Gruvbox, Japan Neon
  flipped to pink on blue. Every two-tone theme tints its surfaces; the accent
  carries everything visible, the base colour only the surfaces underneath.
- **The services list became arrangeable.** Groups, view modes, pinning with a
  star, long-press actions, and a mixed view that keeps pinned services as cards
  while the rest become tiles with their stat numbers in them.
- **Choose which screen the app opens on.**

## Watching, not just browsing (v1.25 – v1.33)
- **Watched state you can see and change.** A check badge on finished items,
  tap to toggle, and unwatched-episode counts on folders.
- **Seasons and albums expand in place** instead of drilling into a new screen.
- **The player runs a whole evening on its own**: autoplay next with a
  configurable lead time (45 s by default), intro and outro skip with a segment
  readout in the info panel, picture-in-picture, a sleep timer and a resume
  prompt.
- **Library sort, filter and search**, favourites, casting to another device,
  downloading at a smaller quality, and a **continue-watching home-screen
  widget**.

## The player becomes a player (v1.20 – v1.24)
- **Pinch to zoom, pan, double-tap to reset**, with zoom snapping to fit / 2× /
  3× / 4× and a YouTube-style zoom-to-fill for aspect ratios that do not match
  the screen.
- **Brightness and volume swipes** got sensitivity and edge-margin settings.
- **The camera cutout is respected by default**, and fit uses the full width of
  the phone; zoom fills into the cutout when you ask it to.
- **Resume was broken and is fixed.** Mpv was never given a start position, so
  every resumed item wiped its own progress.

## Prowlarr, Seerr and the Jellyfin media tab (v1.11 – v1.19)
- **Prowlarr indexers can be added and edited in the app.** A dynamic field
  form built from the schema catalogue, a Test button in the add dialog, and the
  server's real validation message instead of a bare 400.
- **Seerr** gained genre and category rows in Discover, category screens with
  sorting, a full-screen media detail with a banner in place of the old dialog,
  and a watchlist that adds, removes, reflects its state and reports the actual
  error when it cannot.
- **Lidarr album monitoring**, and a whole-item monitor toggle in the detail
  screen that also fixes artist monitoring.
- **The Jellyfin media tab moved to the front** and was redesigned: a media home
  with per-row styling (accent, poster size, fan-art background, hide), a browse
  grid, full-screen detail, and shared section/hint primitives underneath it all.

## Playback, downloads and music (v1.2 – v1.10)
- **In-app Jellyfin video playback** with streaming and progress reporting,
  gradient scrims, a settings panel and swipe gestures.
- **libmpv as the video engine.** It plays everything, including PGS and ASS
  subtitles, and verifies TLS against a bundled CA bundle rather than trusting
  everything.
- **Offline downloads**: a download manager, Wi-Fi-only, whole seasons at once,
  per-episode progress in the notification, and downloads shown in the Jellyfin
  media tab while offline.
- **A background music player** (media3 MediaSession) with a now-playing queue
  and music downloads.
- **Statistics across services.** A cross-service overview with bar charts,
  per-service metrics and time-series trends, plus a **player info panel** with
  media details and live playback metrics.
- Individual Jellyfin libraries can be hidden or shown.

## 1.1.0 (2026-07-21)
A structural round: no new features, but the codebase is now one you can change
safely.

- **Renamed to Sanctumd throughout.** Code, package and theme moved to
  `org.phioster.sanctumd`. The installed package id, the DataStore names and the
  Keystore alias deliberately keep their historic name; changing those would
  orphan existing installs' data. Placed home-screen widgets have to be added
  again once after this update.
- **Split the two files everything lived in.** `MainActivity.kt` (7030 lines) and
  the network layer (2827 lines) became 30 files along the boundaries that were
  already there: one package per screen, one file per service API. The largest
  file left is under 1000 lines; MainActivity is 350.
- **A test layer, and CI gates on it.** JVM unit tests cover the config export
  (round trip, wrong password, legacy format), the ntfy stream parser, the API
  response mapping and auth headers against recorded responses, and the dashboard
  edit rules. A red test now blocks the APK.
- **Safe mode.** Every call that changes something on a server (deletes, grabs,
  imports, request decisions, restarts, shortcuts) runs through one guard. Turn
  safe mode on (settings → security) and those calls are refused before they
  reach the network, which makes testing against a live homelab a mechanism
  rather than a matter of care.
- **One service registry.** Logos and quick actions are described once per
  service instead of in five places, with a test that fails when a new service
  type is left undescribed. See `docs/adding-a-service.md`.

## 1.0.0 (2026-07-20)
First release. Sanctumd was in daily use throughout the 0.x line; 1.0 marks the
reviewed, release-signed milestone. There is no `v1.0.0` tag: the git history was
cleaned at this point (below), and the tag did not survive it. `backup-pre-scrub`
still sits on the commit before.

- **Security & correctness review.** No critical findings. Applied hardening:
  atomic service-status updates; PBKDF2 raised to 210k iterations with a
  **versioned** portable-export format (older backups still import); the
  config store now surfaces a recovery banner for unreadable/corrupt data
  instead of a silently-empty list; per-card dashboard cache eviction.
- **Release signing.** Reproducible signed APKs built in CI (keystore from
  encrypted secrets, never in the repo).
- Repo prepared for release: accurate README, hardened `.gitignore`
  (release-keystore & secret patterns), this changelog, cleaned git history,
  `SECURITY.md` + issue templates.

## Notifications & live push (v0.47 – v0.83)
- **Live push** via a direct **ntfy** topic subscription, a special-use
  foreground service streams messages into local notifications instantly,
  reusing the topic your services already webhook to. Per-server connection
  merging, offline catch-up, and a masked topic in the notification title.
- **Polling fallback** worker (WorkManager) for new media / imports / requests /
  health, with per-item baselining so there is no backlog spam.
- Card data cached per-tab so switching tabs no longer refetches; pull-to-refresh
  is the refresh trigger.

## Customizable dashboard & widgets (v0.36 – v0.71)
- **Widget home.** Editable category tabs + a full-page Services drawer, with a
  broad set of per-service cards (queues, missing, coming-soon, recently-added,
  poster rows, statistics, watch leaderboard).
- **Per-card styling.** Title, entry count, accent colour, header icon, poster
  size, fan-art Ken-Burns backgrounds, and flat / solid / glass themes; plus
  Section and Quick-Button cards and a Universal Calendar.
- **Home-screen widgets** (Glance): shortcuts, status, quick actions, an
  upcoming-calendar agenda, and 1×1 stat tiles.
- Global search across all services; dashboard auto-refresh & reorder;
  finger-following swipe navigation.

## Security, portability & onboarding (v0.55 – v0.75)
- Service credentials **AES-256-GCM encrypted** (Android Keystore); secrets
  excluded from cloud backup.
- **Biometric app-lock** (device-credential fallback).
- **Config export / import.** Password-protected (PBKDF2 → AES-GCM) portable file.
- First-run onboarding flow; optional 18+ content filter; open-in-app buttons.

## Service integrations (v0.18 – v0.52)
- **Jellyfin admin.** Dashboard, scheduled tasks, activity log, restart, user
  management with per-library access, media browsing with cast, Now Playing
  controls, plugins, libraries, server logs.
- **Radarr / Sonarr / Lidarr.** Full list tabs, add, interactive search &
  release picker, grab, manual import, per-episode monitoring, System & health.
- **Seerr** (Jellyseerr): requests, issues, discover, watchlist, per-season requests,
  media detail, users & stats.
- **Prowlarr.** Indexers, search, history, tasks, send-to-arr.
- **NZBGet.** Queue, history, pause/resume, edit, add-URL.

## Foundation (v0.1 – v0.17)
- Project scaffold, CI (GitHub Actions debug APK), service config model with
  Cloudflare Access custom headers, matrix-terminal theme, first integrations.
