# Walk

A small Spring Boot background app with two desktop reminders: one tells you to get up and
walk, the other nudges you about posture. Both run on cron schedules you configure.

No web server, no UI — it runs quietly in the background and talks to you only through
Windows notifications.

## How it works

Each reminder is a `@Scheduled` cron task. Cron fires on the clock rather than polling, so
there is no timer to drift and no duplicate-suppression to get wrong.

| Reminder | Default cron | Fires | Notification |
|---|---|---|---|
| `WalkReminder` | `0 30 12,16,17 * * *` | 12:30, 16:30, 17:30 | **Time to walk** — Starting now. Screen can wait. |
| `PostureReminder` | `0 0 * * * *` | top of every hour | **Attention!** — Fix posture and follow 20-20-20 rule now. |

Both extend `IReminder`, which holds the shared `Notifier` and logger; a subclass only
declares its cron and its message.

### Cron syntax

Spring uses **six** fields — classic Unix cron has five, Spring adds seconds at the front.
A moment fires only when every field matches; `*` means "any value".

```
 ┌───────────── second        0-59
 │ ┌─────────── minute        0-59
 │ │ ┌───────── hour          0-23
 │ │ │ ┌─────── day of month  1-31
 │ │ │ │ ┌───── month         1-12 or JAN-DEC
 │ │ │ │ │ ┌─── day of week   0-7 or SUN-SAT
 │ │ │ │ │ │
 0 * * * * *
```

Read it as a sentence rather than as "every N":

```
0  *  *  *  *  *
│  │  │  └──┴──┴── any day, any month, any weekday
│  │  └────────── any hour
│  └───────────── any minute
└──────────────── second must be 0
```

→ *"whenever the second is 0"* → once a minute.

| Operator | Meaning | Example | Fires |
|---|---|---|---|
| `*` | any value | `0 0 * * * *` | every hour, on the hour |
| `,` | this or this | `0 30 12,16,17 * * *` | 12:30, 16:30, 17:30 |
| `-` | range | `0 0 9-17 * * *` | hourly, 9am to 5pm |
| `/` | step | `0 */15 * * * *` | :00, :15, :30, :45 |

Cron uses the JVM's default timezone unless `@Scheduled(cron = "...", zone = "...")` says
otherwise, and the JVM reads that zone once at startup.

## Configuration

All settings live in `src/main/resources/application.properties`.

| Property | Example | Meaning |
|---|---|---|
| `walklog.walk-cron` | `0 30 12,16,17 * * *` | When the walk reminder fires |
| `walklog.posture-cron` | `0 0 * * * *` | When the posture reminder fires |
| `walklog.notifier` | `toast` | `toast` or `tray` — see below |

Any of them can be overridden at launch without rebuilding:

```bash
java -jar walk.jar "--walklog.walk-cron=0 0 9,13,17 * * *"
```

Quote the whole argument: a cron expression contains spaces.

## Notifiers

Two implementations of the `Notifier` interface; exactly one is active, chosen by
`walklog.notifier`.

| Value | Class | Behaviour |
|---|---|---|
| `toast` | `WindowsToastNotifier` | Native Windows toast with `scenario="reminder"` — **stays on screen until acknowledged**. Driven via PowerShell + WinRT, so there is nothing to install. |
| `tray` | `TrayNotifier` | AWT system-tray balloon. Auto-dismisses after ~5s. The default when the property is absent. |

An unrecognised value leaves no `Notifier` bean and startup fails loudly, rather than
silently picking the wrong one.

> `TrayNotifier` needs a non-headless JVM. `WalkApplication.main` sets
> `java.awt.headless=false` before Spring starts, because `spring.main.headless` cannot
> override an already-set system property (Gradle's `bootRun` sets it to `true`).

## Build and run

```bash
./gradlew test        # run the test suite
./gradlew bootJar     # build build/libs/walk-0.0.1-SNAPSHOT.jar
./gradlew bootRun     # run from source
```

Requires JDK 17.

## Running at login (Windows)

1. Build the jar and copy it somewhere stable, e.g. `%USERPROFILE%\WalkReminder\walk.jar`
   (not `build\libs` — `gradlew clean` deletes it).
2. Create `walk.vbs` next to it, so it launches without a console window:

   ```vbs
   Set sh = CreateObject("WScript.Shell")
   sh.Run """C:\path\to\jdk\bin\javaw.exe"" -jar ""C:\Users\you\WalkReminder\walk.jar"" --logging.file.name=C:\Users\you\WalkReminder\walk.log", 0, False
   ```

   `javaw.exe` rather than `java.exe` is what keeps a black console window off your desktop.
3. Press `Win`+`R`, type `shell:startup`, and drop `walk.vbs` in that folder.

It then starts at every login. Disable it by deleting the file, or from
Task Manager → Startup apps.

## Logs

With `--logging.file.name` set as above, reminders are recorded:

```
13:04:10  Walk time 13:04 - notifying
13:04:11  Toast shown: Time to walk - Starting now. Screen can wait.
```

`Walk time` means the cron fired; `Toast shown` means the notification actually reached
Windows. Both present is a healthy reminder; the first without the second means the toast
was rejected.

## Notes

- Cron carries no date, so the schedule repeats every day the app is running.
- Nothing is queued while the app is down; a missed time is simply missed.
- Windows Focus Assist / Do Not Disturb suppresses toasts silently — the log will still
  show `Toast shown`.
