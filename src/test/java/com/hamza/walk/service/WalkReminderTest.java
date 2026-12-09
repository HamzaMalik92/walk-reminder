package com.hamza.walk.service;

import com.hamza.walk.config.WalkConfig;
import com.hamza.walk.notify.Notifier;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WalkReminderTest {

    static class RecordingNotifier implements Notifier {
        final List<String> shown = new ArrayList<>();

        @Override
        public void show(String title, String message) {
            shown.add(title + "|" + message);
        }
    }

    private WalkReminder reminderFor(List<LocalTime> times, RecordingNotifier notifier) {
        WalkConfig config = new WalkConfig();
        config.setTime(times);
        return new WalkReminder(config, notifier);
    }

    @Test
    void notifiesOnlyOncePerScheduledMinute() {
        LocalTime thisMinute = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);
        RecordingNotifier notifier = new RecordingNotifier();
        WalkReminder reminder = reminderFor(List.of(thisMinute), notifier);

        reminder.schedule();
        reminder.schedule();
        reminder.schedule();

        assertEquals(1, notifier.shown.size());
        assertEquals("Time to walk|Starting now. Screen can wait.", notifier.shown.get(0));
    }

    @Test
    void doesNotNotifyOutsideScheduledTimes() {
        LocalTime notNow = LocalTime.now().truncatedTo(ChronoUnit.MINUTES).plusMinutes(5);
        RecordingNotifier notifier = new RecordingNotifier();
        WalkReminder reminder = reminderFor(List.of(notNow), notifier);

        reminder.schedule();

        assertEquals(List.of(), notifier.shown);
    }

    @Test
    void handlesNullTimeList() {
        RecordingNotifier notifier = new RecordingNotifier();
        WalkReminder reminder = reminderFor(null, notifier);

        reminder.schedule();

        assertEquals(List.of(), notifier.shown);
    }
}
