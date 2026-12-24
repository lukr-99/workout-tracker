# Changelog

All notable changes to this project will be documented in this file.

The format is inspired by Keep a Changelog, and this project currently uses simple semantic app versions for local releases.

## [Unreleased]

## [2.13.0] - 2026-12-24

### Added

- **A workout lasts one day at most.** If you forget to finish one, its clock stops after 24 hours and
  Ember asks when you really finished. The time of your last ticked set is filled in; you can also tap
  1, 1.5 or 2 hours or pick any time. History, stats and Health Connect get that time. A forgotten
  workout with no exercises is thrown away when you start the next one.

### Changed

- **Settings is a list of categories, and each one opens its own page.** Every row says what it is set
  to now, like "Kilograms, rest 2:00" or "Backs up daily", and Updates is marked while a new version
  waits. Problems, such as a failed backup, show above the list. A change shows "Saved" next to it. In a
  wide window the list and the page sit side by side.

## [2.12.0] - 2026-12-08

### Added

- **Name your workout when you finish it.** If a workout still has the default name, the finish
  sheet now offers a few names to tap, like "Push day", "Morning pull" or "Monday legs", built from
  the muscles you trained, the time and the weekday. You can type your own, or leave it empty to
  keep the default name. It works offline and on Android and in the web edition.
- **Czech language.** Settings, Appearance, Language lets you pick System, English or Čeština. System
  follows the phone or browser. Screens, dialogs, counts (with the right Czech forms for 1, 2 to 4
  and 5 or more), dates and the Android notifications are translated, on Android and in the web
  edition. Text that comes from the data layer, like import problems, is still English. See
  `docs/localization.md`.
- **Accent colours.** Settings, Appearance now lets you pick the colour of buttons, rings and
  highlights: Ember orange (the default), blue, green, rose or purple. Every colour keeps its text
  readable in light and dark. The choice is saved, comes back with a backup and shows from the first
  frame, on Android and in the web edition. Backups are now format 1.14.
- **About page.** Settings, About Ember shows the version, who made Ember, links to send feedback on
  Instagram or GitHub and to report bugs or ideas, what Ember keeps and where, and the credits and
  licences. It is on Android and in the web edition.

## [2.11.0] - 2026-11-11

### Added

- **Claude can look at your training.** Connect Ember to your own Claude server in Settings, Claude,
  then add it to Claude as a connector. When Claude needs your data, Ember asks with a notification:
  Allow shares your workouts, runs (without their GPS track), exercises and templates for 30
  minutes, then they are deleted. Choose "Always share" or "Never" instead, share before a chat, or
  stop sharing at any time. Photos and settings are never sent. See `docs/claude-connector.md`.
- **Templates and exercises from Claude.** Claude can propose a template, with sets, reps, rest and
  supersets for each exercise, or a new exercise with its steps. They show on Home, with Accept and
  Reject, and in Settings, Claude; nothing changes until you accept them.

### Changed

- The privacy policy has a Claude section.

## [2.10.1] - 2026-11-01

### Fixed

- **Turning the phone no longer drops you back to Home.** Rotating to landscape during a workout (or
  in any other open screen, such as an editor or Settings) used to close it and show the main screen.
  The open screen, the selected tab and an open Start chooser now stay as they were. If Android ends
  Ember in the background, the workout screen reopens with the running workout.

## [2.10.0] - 2026-11-01

### Added

- **Better personal record marks.** A second equal set in the same workout is no longer announced
  as a new record, and bodyweight exercises now get a "Most reps ever" record (shown in the Records
  card). When you finish a workout the PR marks are counted again, so a set you edited or unticked
  after its banner keeps no stale PR badge.
- **Web edition (not deployed yet).** Ember can now be built as a web app for iPhone and other
  current browsers, from the same code as the Android app: lifting workouts, templates, history,
  the exercise library, settings, and backup export and import. Data stays in the browser. Runs and
  Health Connect stay Android-only for now. See `docs/web-edition.md`.
- **Web edition: Add to Home Screen note and iPhone safe areas.** In a Safari tab on iPhone or iPad,
  a note explains how to add Ember to the Home Screen and why. The app keeps clear of the notch and
  the home indicator. Gyms show no Set position row and Home no run totals, since the web edition has
  no GPS or Run Mode.

- **Web edition: exercise photos.** "Take photo" opens the camera and "Choose" the photo library
  (Safari offers Take Photo or Photo Library). The photo is turned upright and shrunk to at most
  1280 px on its long side as a JPEG before it is stored in the browser, so it stays a few hundred
  kB. It shows wherever Android shows an exercise photo, and it travels in backups (export and import,
  both ways with the Android app). A full device is reported in the editor and nothing half saved is
  kept. Catalog pictures are still left out of the web edition.
- **Web edition: share the workout image.** "Share as image" draws the same card as Android and
  opens the share sheet with the PNG, or saves it as a download when the browser cannot share files.
  Sharing as text and the Spotify button were already there.

### Changed

- **Muscle recovery is based on research now.** Each muscle recovers at its own speed: abs and
  forearms fastest, quads and hamstrings slowest. Sets close to failure and slow negatives add more
  fatigue, taken from RIR, RPE or the failure tag. Weight lifted no longer counts, so a normal session
  shows as ready in 1 to 3 days instead of 5. Body part names like Quadriceps, Biceps brachii or Core
  now match the right muscle, and Legs, Arms and Full Body spread over their muscles. See
  `docs/research/muscle-recovery.md`.
- **Weekly sets on the muscle map.** A switch on the Progress map shows hard sets per muscle in the
  last 7 days against a 10 to 20 set target, with helper muscles counting half a set. Rows show when
  each muscle will be ready.
- **Info button on the muscle map.** It explains how recovery and weekly sets are counted, what the
  colours mean, and lists the studies behind it with links.
- Photo storage calls (`ExercisePhotos`, `PhotoArchive`) are now `suspend`, so the web edition can
  write to IndexedDB. Android behaves as before.

### Fixed

- **Long workout names on narrow phones.** The name at the top of a live workout wraps to a second
  line instead of being cut off beside the buttons.
- **Web edition: no Run choice.** Start goes straight to a workout and the Runs tab is hidden, since
  the web edition has no Run Mode. The remaining "Runs are not in the web edition yet" note is
  readable in both themes.
- **Unreadable titles in the dark theme.** Some titles drawn straight on the background, such as
  "Delete all data" and "Data", came out black on black. Text now starts in the theme's text
  colour everywhere.

## [2.9.1] - 2026-10-25

### Changed

- **OK on the set number pad.** The big button on the weight and reps pad now says OK. It keeps
  what you typed and takes you back to the workout, but no longer ticks the set as done. Tick the
  check on the row when you finish the set.

## [2.9.0] - 2026-10-22

### Added

- **Locations.** Each workout now has a location: your gyms, Home or Outdoors. A new workout
  starts at the last one you used; tap "Location" at the top of the workout to change it. A past
  workout's location is on its detail screen. Manage gyms in Settings, Locations.
- **Track an exercise per gym.** Cable and machine numbers often differ between gyms. Turn on
  "Track per gym" in the exercise editor, and last time, records, suggestions and progress only
  count workouts at the gym you are in. Turn it off to see all gyms together again; nothing is
  lost. When a set is far from what you lift at another gym, Ember offers to do this for you.
- **Name your main gym.** After the update, Home asks once where you train and can put all your
  past workouts there. To fix single workouts, long-press them in History and move them to a
  location.
- **Gym notes.** Write a note for an exercise at one gym, like "double pulley, seat 4". It shows on
  the exercise while you log it there. Add it from the exercise's three-dot menu in a workout, or
  under "Notes by gym" in the exercise editor. Works for shared exercises too.
- **Progress by gym.** The progress chart of an exercise has a switch. "All gyms" draws one line
  per gym with a legend, so you can compare them. Workouts without a gym show as "Unknown
  location". An exercise with no workouts at the current gym can still be opened.
- **Gym suggestion by GPS.** In Settings, Locations, "Set position" saves where a gym or Home is.
  When you start a workout and location is already allowed, Ember takes one quick fix and, if you
  are within 150 m of a saved place (precise location needed), picks it and shows "near <gym>". Without permission or a fix
  nothing changes. Ember also offers once to save the spot when you train at a gym with no position.
- **Core as a body part.** The exercise editor, quick create and the picker filters now offer Core
  next to Abs. Core exercises colour and light up the body map the same way Abs do.

### Changed

- **The exercise picker fills the screen.** Adding or replacing an exercise, in a live workout, a
  template or a past workout, now opens a full-screen list instead of a sheet. Scrolling no longer
  drags the picker closed. Close it with the X or the back gesture.
- **Backups carry training locations.** The backup format is now 1.13. It saves your locations,
  each workout's location, which exercises are tracked per gym, and gym notes. Older backups
  still import.

## [2.8.0] - 2026-10-14

### Added

- **New set tags: Finisher, Explosive, Slow down and Slow up.** Find them in set options next to
  the other tags. A Finisher set shows an F badge. Slow down means a slow lowering phase, slow up
  a slow lifting phase. Backups keep them (export format 1.11; older backups still import).
- **Share a workout as text.** Share on a past workout now offers Share image or Share as text.
  The text lists the workout name, date and every set (weight x reps, warm-ups marked), ready to
  paste into a chat.
- **Open a day from Home's week strip.** Tap a day to open its workout or run. When a day has
  more than one, a small sheet asks which to open. Rest days do nothing.

### Changed

- **Better share images.** The workout image lists each exercise with its best set, marks the
  ones with a PR, and shows "+N more" when they do not all fit. When there is room it also lists
  each exercise's sets. The image is only as tall as it needs to be, from square up to 4:5, so a
  short workout no longer leaves an empty bottom half. The workout and run images got a new
  matching look with the Ember logo, stat tiles, a warm glow and the app's ember colours.
- **Run images show the way round.** Arrows along the route show the direction, and a loop that
  ends where it started gets one start and finish marker instead of two dots on top of each other.

### Fixed

- **Checking for updates works again.** Since 2.6.0, "Check now" in Settings failed with
  "NetworkOnMainThreadException", and the automatic check and the download failed the same way.
  Versions 2.6.0 and 2.7.0 cannot update themselves to this fix, so install it once from the
  releases page on GitHub.

## [2.7.0] - 2026-10-08

### Added

- **Repeat a workout.** An empty workout lists your latest workouts (one per name) with a Copy
  button. Copy loads that workout's exercises, supersets and sets, with last time's reps and
  weight ready to tick. It takes that name unless you already renamed the workout.
- **Switch to a template** from an empty workout. The workout takes the template's name, plan and
  link, so finishing can still offer to update the template.
- **Duplicate a set** from set options. The copy goes right after it with the same reps, weight
  and tags, ready to tick.

### Changed

- **Exercises further down a workout are folded to one row** with their body part and how many
  sets are planned, so the exercise you are on stays in view. Tap a row to open it. The exercise
  with the next set, and its superset partners, stay open.
- **Effort is one tap.** Set options show "reps left in the tank" as chips from 0 to 4+, with the
  matching RPE underneath. Tap the chosen chip again to clear it. 0 now works, which the old
  number pad treated as "clear".
- **The template editor is quicker to arrange.** Hold the dots on a card to drag it to a new place.
  A superset has an Ungroup button on its header, and reps have - and + that move the whole range
  (6-8 becomes 7-9). Tap the reps to set the range exactly.
- **The exercise menu** in a live workout links to the exercise's full history, and offers
  "Superset with next" with the name of the exercise it pairs with. An exercise already in a
  superset offers "Leave the superset" instead.
- **The template preview says how long the plan takes** ("about 55 min"), counted from its sets,
  reps and rest. A superset's exercises share one step, labelled 4a and 4b.
- **Templates on Home say when you last did them** ("3 days ago · Bench Press, ...").
- **The Start a run card shows the GPS fix** once location is allowed: "Looking for GPS",
  "GPS ready ±4 m", or "Weak GPS" with a hint. It listens only while Runs is open.
- **The Progress tiles have context.** Workouts says how many this month; Volume covers the last 4
  weeks and compares them with the 4 before; PR sets count the last 30 days; Streak shows your
  best. Weekly volume says how much you lifted this week.
- **A new live run screen.** One card at the bottom shows the distance big, an "On route" badge
  when you run a saved route (or how far off it you are), time, average pace and the current
  split's pace, with Pause and Finish. While recording, the top button minimises the run instead
  of closing it.
- **Light maps.** Maps follow the app's theme, so light mode gets a light map, and the live run has
  a button to switch between light and dark.
- **Reduce motion** in Settings, Appearance: jumps and highlights happen at once and tabs switch
  without fading, on top of Android's own "remove animations". Backups keep it (export format 1.10;
  older backups still import).
- **Health Connect can take each workout as you finish it.** A switch under Health Connect (on by
  default) sends every finished workout and run. Runs already went on their own; now workouts do
  too, and the switch can stop both.
- **Ember looks for updates by itself.** Once a day when you open it, it checks GitHub; when a
  signed update is ready, Home shows a card with Update and Later. Turn it off under Updates.

### Fixed

- "Send workouts and runs" to Health Connect sent only workouts. It now sends runs too, and is
  called "Send everything now".
- An exercise's progress page opened before visiting the Progress tab showed "No sets logged yet".
- **Sets you did not tick no longer count as lifted.** The live header counts ticked sets only, so
  a copied workout no longer shows "9.4k kg · 0 sets" before you start. Finishing with unticked
  sets asks whether to leave them out or count them as done. If you ticked nothing at all, counting
  them is the default, so a workout logged without ticks is never lost.

## [2.6.0] - 2026-10-05

### Added

- **What's new after an update.** Home shows a short card about the release once, until you tap
  Got it. A fresh install shows nothing.
- **Clearer empty screens.** Home, History, Runs, Progress and the Library say what is missing and
  how to fill it, with a button where one helps (New template, Create exercise).
- A hint under a live workout says that tapping a set's number opens its tags, effort, note and
  Remove.
- **Notes you can see while you lift.** Each exercise card in a live workout now shows three
  kinds of notes, and only the ones that exist:
  - the exercise's own note from the Library (seat height, grip), pinned;
  - what you wrote on that exercise last time, with its date;
  - today's note.
- **Notes everywhere in a workout:**
  - a note for the whole workout;
  - a note per exercise, from the card's "Add note" button or its menu;
  - a note per set, from set options.
  - Past workouts can be edited the same way.
- **How-to steps and a guide link for each exercise.** The exercise editor takes steps (one per
  line) and a video or guide link. While logging, the info button on a card shows the steps as a
  numbered list, your note, and an "Open guide" button.
- **Body part picker in the exercise editor.** The editor now uses chips for the main muscle and
  for the muscles it also works, instead of free text. Typing your own body part still works.
- The exercise note shows in the Library catalog and in the exercise picker.
- Templates now have their own note and a note per exercise.
- **Backups hold everything.** Save JSON and automatic backup now include your settings and your
  exercise photos (scaled to 1600 px), and say which app version made them. Export format 1.8.
- **Replace everything** when restoring an Ember backup: after a confirmation that names what will
  be deleted, the phone's data is replaced by the backup exactly, settings and photos included.
  Merge stays the default.
- **Delete all data** in a danger zone at the end of the Data screen. You type "delete" to confirm.
  It also turns off automatic backup, so empty backups cannot push out your good ones, and leaves
  your backup files alone. Not available while a workout or run is live.

### Changed

- **Faster set logging.** Each set row shows what you did last time in a Previous column, and
  the set you are on has an orange outline. Tapping weight or reps opens a new number pad with
  both values side by side, quick steps (2.5 kg or 5 lb, 1 rep), a button that copies the set
  before, and Next and Done set. Done set saves the set and starts the rest timer.
- The rest timer floats at the bottom and says which set is next.
- **Templates learn from your workouts.** When you finish a workout that started from a template
  and did it differently (added or skipped an exercise, more or fewer sets), Ember lists the
  changes and asks whether to update the template, keep it as it is, or save the changes as a new
  template. The finish sheet also shows the time, weight lifted, sets and PRs.
- A template with a plan starts each exercise with its planned number of sets and its supersets.
- **A template preview.** Tapping a template on Home or in the Library shows its note, the plan
  per exercise with your best set last time, and when you last did it, with Edit and Start
  workout. The start button on Home still starts right away.
- **A rebuilt template editor.** Each exercise has steppers for sets and rest, a rep range, a note,
  and a menu to move it, remove it, or join it to the exercise above as a superset. Add exercises
  uses the same picker as the live workout, several at a time.
- **Add exercises on the go.** The picker lists your recent exercises first with what you did last
  time, lets you tick several and add them at once, and can add them as a superset.
- **Create an exercise without leaving the workout.** Type a name the library does not have and
  pick Create: a short form asks for the name, kind, main muscle, what else it works and the
  equipment. Steps, photo and guide link can be added later from the Library.
- An empty workout shows a big Add exercises button and your recent exercises as chips that add
  with one tap.
- **An exercise menu with history.** The three dots on an exercise now open a sheet with the last
  three times you did it (sets and best estimated 1RM), then Replace exercise, Superset with
  previous, Move up or down, a note for today, How to do it, and Remove.
- **Replace an exercise mid-workout.** When the machine is taken, swap the exercise for another
  of the same kind and keep the sets you already logged.
- The live workout header shows the elapsed time, the weight lifted and the sets done, with a
  bigger Finish button.
- Orange text and links are darker in light mode, so they are easier to read.
- **New tabs: Home, Library, Start, Runs, Progress.** The Library (exercises and templates) is now
  a tab. Settings moved to the gear on Home. Tab labels are bigger.
- **A new Home.** It shows today's date, your workout in progress with a Resume button, this
  week's days with a mark for each workout and run, the week's workouts, weight lifted and
  distance run, your templates with a start button, and your recent workouts and runs together.
- The Library lists exercises in one card with a body-part dot, the equipment and your pinned
  note, opens on Exercises, and its body-part filters show the same colour dots.
- Progress has one header above the Progress, Running and History switch, and its tiles and
  cards (and those on other screens) have the new bordered style.
- **A new Runs tab.** This week's distance, a big Start a run card, Plan a route and Import GPX
  side by side, saved routes as cards with their shape, and recent runs with their shape, time,
  pace and distance.
- **A new Settings page.** One scrolling page with a card per section (Appearance, Workouts,
  Health Connect, Your data, Updates) and a chip row that jumps to a section, lights it up briefly
  and follows you as you scroll. Theme, units, rest, backups and updates save as soon as you change
  them. With animations turned off in Android, the jump is instant and nothing flashes.
- **New fonts.** Titles and numbers use Barlow Condensed and everything else Barlow, bundled with
  the app so it looks the same offline.
- **Light mode works on every screen.** Labels, hints and status colours used to stay dark-mode
  grey or pale yellow in light mode. Every screen now reads its colours from one light or dark
  set, in the warmer palette of the redesign. The ember orange stays the same.
- The live exercise card moved "Move up", "Move down", "Superset with previous" and "Remove" into a
  menu, giving the exercise name room on narrow phones.
- The template editor uses the same exercise picker as the live workout, with filters and search.
- wger sync now stores an exercise's description as how-to steps, not as your personal note.
- Export format 1.7 adds `instructions` and `videoUrl` to exercises. Older exports still import.
- Database version 8, an additive migration with no data change.
- Database version 9 and export format 1.9: template exercises can hold a plan (target sets, a
  rep range, rest and a superset group). Existing templates have no plan and work as before, and
  older backups still import.
- **Debug builds are a separate app**, "Ember dev" (`com.lukr99.workout.debug`, version
  `x.y.z-dev`). They install beside the real app and can never replace it or wipe its data. The
  updater does not run in them.
- The repository follows the CodePrint baseline: new AGENTS, ARCHITECTURE, CONTRIBUTING, SECURITY
  and CONTEXT docs, a pitfalls log, and a CI job that validates the repository.
- **Updates are verified before they install.** The updater now takes exactly
  `Ember-<version>.apk` from a release, not just the first APK, and only over HTTPS. It checks the
  file against the release's published SHA-256 and checks that it is signed by the same key as
  the installed app. Only then does it open the installer. A release without a checksum is shown
  as "cannot be verified" instead of being installed.
- Updates has a link to all releases on GitHub, the manual way to update.
- The update dialog says "Ember" instead of the old "Workout Tracker".
- `tools/publish-release.ps1` builds the signed APK, checks its signing key, writes the checksum
  and creates a draft GitHub Release with both files.
- Developer loop:
  - stable test tags that show up as resource ids;
  - JVM screenshot tests in light and dark (Robolectric and Roborazzi);
  - a Maestro launch smoke flow;
  - the CodePrint `emulator`, `ui-check` and `agent-doctor` scripts.
  - The bundled exercise image index moved to `src/main/resources`, so tests read the same file.
- Code layout follows CodePrint: one type per file, one numbered file per database migration, the
  backup worker built through the app's own WorkManager setup, and the largest data and view model
  files split by job, with new JVM tests for each piece. The app behaves the same.

### Fixed

- **Saving a template wiped its notes**, including the "Created from workout on ..." note.
- **Adding the same exercise twice to a template crashed the editor.**
- **Saving an exercise wiped its secondary muscles.** The editor never passed them on.
- The exercise editor could open an existing exercise as a blank new one while a Library search
  or filter hid it.
- **A restore was not all or nothing.** Runs and routes were saved after the main transaction, so a
  failure there left a half-restored phone. Everything now commits in one transaction, and a failed
  restore leaves no trace.
- A restored exercise kept a photo path from the phone that made the backup, which pointed at a
  file that does not exist here. The path is now cleared, or replaced by the photo in the backup.

## [2.5.2] - 2026-09-20

### Fixed

- **In-app update failed to install**: the updater never checked that a download actually finished.
  A dropped connection simply ends the response stream without raising anything, so a partial APK
  was handed to Android's package installer, which rejected it as corrupt — looking like an install
  problem rather than the half-finished download it was. The download now verifies the transferred
  byte count against the size GitHub reports, checks the HTTP status, streams to a `.part` file that
  is only put in place once complete, and deletes it otherwise.
- **Silent updater failures**: every error was discarded by `runCatching { }.getOrNull()`, leaving
  "Download failed — try again later." and nothing in the logs. Failures now show the actual reason
  and are logged.

### Changed

- **Update download is ~3x smaller**: release builds ship only `arm64-v8a`. The universal APK
  carried native libraries for four architectures — 49 MB of its 52 MB — so roughly 39 MB of every
  update was code no phone could run. Debug builds keep every ABI so emulator tests still run.
- The Updates section now reports real download progress instead of an indeterminate spinner.

## [2.5.1] - 2026-09-20

### Fixed

- **Live logging crash**: marking sets done could kill the app outright. When a set earned a
  personal record, its "PR" chip appeared in the exercise card, and the card measured its height
  with intrinsics to size the superset rail — which a lazily-laid-out chip strip cannot answer, so
  Compose threw `IllegalStateException`. Because the PR flag is persisted into the draft, reopening
  the app crashed it again within seconds, leaving a force-stop as the only way out. The chip strip
  no longer uses a lazy list, and the superset rail is painted rather than measured, so neither
  half of the fault can recur. The same crash could be triggered by any tagged set, not just a PR.

## [2.5.0] - 2026-08-30

### Added

- **Per-exercise KG/LB input**: tap the unit chip on any live exercise to enter the machine's shown
  weight directly; storage remains metric and other exercises keep their own unit choice.
- **Combinable set tags**: warm-up, drop, to failure, failed early, negative, and back-off can now be
  selected together. Legacy single set types remain compatible with older history and exports.
- **Exercise lifecycle**: exercises can be started, timed, finished, collapsed into a compact stats
  summary, expanded again, or reopened. Logging the first set starts its timer automatically.
- **Superset editor**: clearer position/count visuals plus controls to add adjacent exercises,
  remove individual members, or ungroup the block.
- **Exact share preview**: workout detail now shows the rendered postcard before opening Android's
  share sheet, and exercise cards expose sets, reps, volume, best set, and elapsed time.
- **Guided Windows installer**: a release-packaging command creates a double-click installer for a
  USB-connected Android phone, including first-time USB-debugging guidance.

### Data

- Room schema **v7** adds non-destructive exercise timing/unit fields and set-tag JSON. Portable
  exports are now **v1.6** and still accept every published format from v1.0 onward.

## [2.4.0] - 2026-08-24

### Fixed

- **Live logging**: a completed ("done") set now persists via the set's `performedAtUtc`, so its
  checkmark — and any reps/weight typed just before — survive leaving the screen or the OS reclaiming
  the process. The draft is also flushed when the app is backgrounded.
- **Exercise picker**: the catalog list now owns its scroll gesture, so a fling no longer drags the
  bottom sheet closed mid-scroll without a selection.
- **Run + lift**: when a run and a lift are both live, the centre action asks which to resume instead
  of always reopening the run (the lift was previously unreachable).
- **PR celebration**: the personal-record banner is now opaque, elevated, sits clear of the top bar,
  and stays visible longer.
- **Exercise art / sync**: broader image matching for imported/custom names (singularised-token
  fallback), and wger sync now resolves site-relative image URLs to absolute.

### Added

- **Shareable workout postcard**: a past workout can be shared as a branded image summarising volume,
  sets, exercises, time and any personal records (Workout detail → Share).

## [2.3.0] - 2026-08-22

### Added

- **In-app updater**: Settings → *Updates* now checks GitHub Releases for a newer build and, when one
  is available, downloads its APK and hands it to the system installer. No third-party dependencies
  (`HttpURLConnection` + `org.json`). In-place installs require the release APK to be signed with the
  same key as the installed build, so the first release APK is installed manually; thereafter it
  upgrades in place. Adds the `REQUEST_INSTALL_PACKAGES` permission and a FileProvider `updates/` path.

## [2.2.0] - 2026-08-10

Run Mode reliability & map pass.

### Fixed

- **Background & locked-screen tracking**: a partial wake lock now keeps the CPU awake for the duration of
  a run, so GPS fixes and the live clock keep flowing while the app is backgrounded or the phone is locked
  — instead of arriving in sparse bursts that showed up as skipped, straight-line paths.
- **Paused-and-walked segments no longer connect or count**: pausing, walking somewhere (traffic, a
  crossing), then resuming no longer joins the two ends on the map or adds the walked distance to your
  total. The trace breaks at each manual resume; distance, splits, and personal-record windows all skip
  the gap. Persisted via a new `run_points.segmentStart` flag (DB schema **v6**, additive migration).
- **Runs & routes are now in backups and exports**: the JSON export and the automatic backup only ever
  wrote strength data — runs and saved routes were silently omitted, so a restore couldn't bring them
  back. Both directions now round-trip Run Mode data (runs with their full traces, including pause
  breaks, plus saved routes). Existing backups made before this fix do **not** contain runs.

### Changed

- **Live map view**: the camera follows your heading (rotates so the road ahead is up) at a closer,
  street-level zoom, so the route you're on is legible mid-run. The recenter button re-arms both.
- **Live-run compass**: moved out from under the stats panel into the right-edge control group (next to
  the recenter and music buttons), and made a toggle — one tap locks the map to the phone's heading
  (road ahead up), the next returns it to north-up. The needle always points to true north; an ember
  tint means it's currently locked to your heading.

## [2.1.1] - 2026-08-08

Written up on 2026-10-04 from the git history.

### Fixed

- Android 16 no longer warns that the app's native libraries are not 16 KB aligned. MapLibre,
  DataStore and `androidx.graphics:graphics-path` moved to aligned versions.

## [2.1.0] - 2026-08-08

Written up on 2026-10-04 from the git history. Details are in `docs/run-mode/`.

### Added

- **Run Mode**: live GPS runs in a foreground service, with a dark map, pace and splits.
- Run detail with stats, charts and personal records, plus a running section in Progress.
  Runs sync to Health Connect.
- **Route planner**: tap to drop points, snap to roads and save. A run can start from a saved route,
  shown as a faint guide.
- A small music button that opens Spotify.
- Spoken split cues, GPX import and export, offline map tiles, run sharing and route management.

### Changed

- The app is now called **Ember**. The shell has five items with a central Start action.

## [2.0.0] - 2026-07-26

Written up on 2026-10-04 from the git history. Details are in `docs/rework/`.

### Changed

- **Native rewrite**: the app is now Kotlin, Jetpack Compose and Room. The .NET MAUI proof of
  concept is kept on the `release/1.0` branch and tag `v1.0.0`.

### Added

- Live workout logging with a number pad, set types, RIR and RPE, supersets and a rest timer.
- Templates, an exercise catalog with custom exercises, photos and wger images.
- History with editing after the fact.
- Progress with e1RM and volume charts, personal records and a muscle recovery body map.
- Progression suggestions when adding an exercise.
- JSON and CSV export and import, a Lyfta CSV importer, Health Connect sync and automatic backup.

## [1.0.0] - 2026-07-25

### Milestone

- Marks the `.NET MAUI` implementation as the **frozen 1.0 proof-of-concept**. This version
  is preserved as a historical stepping stone on the `release/1.0` branch and the `v1.0.0` tag.
- Consolidates the 0.1–0.3 line: reliable offline logging, templates, live sessions, exercise
  catalog with `wger` sync, list-first browse screens with floating navigation, full editing of
  completed workouts, toast notifications, persisted theme selection, and JSON/CSV export.

### Notes

- Active development continues on `feature/app-rework`, a ground-up rewrite as a **native
  Android (Kotlin + Jetpack Compose)** app. See `docs/rework/` for the migration plan.
- The MAUI app remains buildable from this tag as a reference for behaviour and data shape.

## [0.1.0] - 2026-04-01

### Added

- Android-first `.NET MAUI` app scaffold with local Git and GitHub-backed repository setup
- Dark-theme shell navigation with pages for Home, Templates, Catalog, History, Workout Detail, Workout Editor, and Settings
- Core workout domain model for exercises, templates, sessions, entries, strength sets, cardio data, analytics snapshots, and exports
- Local SQLite persistence layer with seeded exercises and history-safe workout snapshots
- Custom exercise support plus manual sync/import support for public exercise metadata through `wger`
- JSON and CSV export services for future desktop-manager compatibility
- Basic analytics-ready queries for workout history, consistency, and exercise progression
- Repository tests covering initialization, template-to-session behavior, analytics, and export inclusion
- Project documentation covering architecture decisions and roadmap milestones

### Notes

- The current version is a foundation release focused on reliable offline logging and future compatibility.
- Progression graphs and richer statistics are planned on top of the existing history and analytics service layer in future milestones.
