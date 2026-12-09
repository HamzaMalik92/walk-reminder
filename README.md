# Walk

A small Spring Boot background app with two desktop reminders: one tells you to get up and
walk at the times you configure, the other nudges you about posture at the top of every hour.

No web server, no UI — it runs quietly in the background and talks to you only through
Windows notifications.

## How it works

Two reminders share a scheduler that ticks every `walklog.scheduling-rate`.

| Reminder | Fires | Notification |
|---|---|---|
| `WalkReminder` | each time in `walklog.time` | **Time to walk** — Starting now. Screen can wait. |
| `PostureReminder` | every hour at minute `00` | **Attention!** — Fix posture and follow 20-20-20 rule now. |

```properties
walklog.time=12:30,16:30,17:30
```

Both extend `IReminder`, which holds the shared dependencies and a guard so each matching
minute notifies only once, however often the scheduler ticks within it.

## Configuration

All settings live in `src/main/resources/application.properties`.

| Property | Example | Meaning |
|---|---|---|
| `walklog.time` | `12:30,16:30` | Walk times, 24-hour `HH:mm`, comma-separated |
| `walklog.scheduling-rate` | `1m` | How often the scheduler checks the clock |
| `walklog.notifier` | `toast` | `toast` or `tray` — see below |

Any of them can be overridden at launch without rebuilding:

```bash
java -jar walk.jar --walklog.time=09:55,10:00
```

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

`Walk time` means the scheduler fired; `Toast shown` means the notification actually
reached Windows. Both present is a healthy reminder. Per-tick lines are logged at `DEBUG`
and suppressed by default — enable with `--logging.level.com.hamza.walk=DEBUG` if you need
to see exactly when the process was alive.

## Notes

- Times carry no date, so the schedule repeats every day the app is running.
- Nothing is queued while the app is down; a missed time is simply missed.
- Windows Focus Assist / Do Not Disturb suppresses toasts silently — the log will still
  show `Toast shown`.
