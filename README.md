# Walk

A small Spring Boot background app that reminds you to get up and walk. It shows a desktop
notification a few minutes before each scheduled walk, and another when it's time to go.

No web server, no UI — it runs quietly in the background and talks to you only through
Windows notifications.

## How it works

You give it a list of times. A time counts as a **heads-up** when the list also contains
that time plus `lead-time`; otherwise it's the **walk** itself.

```properties
walklog.lead-time=5m
walklog.time=12:25,12:30,16:25,16:30,17:25,17:30
```

| Time | Why | Notification |
|---|---|---|
| 12:25 | `12:25 + 5m = 12:30` is in the list | **Be ready!** — To Walk in 5 min |
| 12:30 | `12:30 + 5m = 12:35` is not | **Time to walk** — Starting now. Screen can wait. |

So the schedule itself decides which is which — no hardcoded minute values. A scheduler
ticks every `scheduling-rate` and compares the current minute against the list; a guard
makes sure each scheduled minute notifies only once, even at sub-minute tick rates.

## Configuration

All settings live in `src/main/resources/application.properties`.

| Property | Example | Meaning |
|---|---|---|
| `walklog.time` | `12:25,12:30` | Times to notify at, 24-hour `HH:mm`, comma-separated |
| `walklog.lead-time` | `5m` | Gap that makes a time a heads-up for a later one |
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
