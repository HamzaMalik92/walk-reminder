package com.hamza.walk.service;

import com.hamza.walk.notify.Notifier;
import org.junit.jupiter.api.Test;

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

    @Test
    void showsTheWalkNotification() {
        RecordingNotifier notifier = new RecordingNotifier();

        new WalkReminder(notifier).schedule();

        assertEquals(List.of("Time to walk|Starting now. Screen can wait."), notifier.shown);
    }

    @Test
    void showsThePostureNotification() {
        RecordingNotifier notifier = new RecordingNotifier();

        new PostureReminder(notifier).schedule();

        assertEquals(List.of("Attention!|Fix posture and follow 20-20-20 rule now."), notifier.shown);
    }
}
