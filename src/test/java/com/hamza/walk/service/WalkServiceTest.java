package com.hamza.walk.service;

import com.hamza.walk.config.WalkConfig;
import com.hamza.walk.notify.Notifier;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WalkServiceTest {

    static class RecordingNotifier implements Notifier {
        final List<String> shown = new ArrayList<>();

        @Override
        public void show(String title, String message) {
            shown.add(title + "|" + message);
        }
    }

    private WalkService serviceFor(List<LocalTime> times, RecordingNotifier notifier) {
        WalkConfig config = new WalkConfig();
        config.setTime(times);
        return new WalkService(config, notifier);
    }

    @Test
    void notifiesOnlyOncePerScheduledMinute() {
        LocalTime thisMinute = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);
        RecordingNotifier notifier = new RecordingNotifier();
        WalkService service = serviceFor(List.of(thisMinute), notifier);

        service.schedule();
        service.schedule();
        service.schedule();

        assertEquals(1, notifier.shown.size());
    }

    @Test
    void doesNotNotifyOutsideScheduledTimes() {
        LocalTime notNow = LocalTime.now().truncatedTo(ChronoUnit.MINUTES).plusMinutes(5);
        RecordingNotifier notifier = new RecordingNotifier();
        WalkService service = serviceFor(List.of(notNow), notifier);

        service.schedule();

        assertEquals(List.of(), notifier.shown);
    }

    @Test
    void handlesNullTimeList() {
        RecordingNotifier notifier = new RecordingNotifier();
        WalkService service = serviceFor(null, notifier);

        service.schedule();

        assertEquals(List.of(), notifier.shown);
    }

    @Test
    void headsUpWhenScheduleAlsoHoldsTimePlusLead() {
        LocalTime thisMinute = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);
        RecordingNotifier notifier = new RecordingNotifier();
        WalkService service = serviceFor(List.of(thisMinute, thisMinute.plusMinutes(5)), notifier);

        service.schedule();

        assertEquals(1, notifier.shown.size());
        assertEquals("Be ready!|To Walk in 5 min", notifier.shown.get(0));
    }

    @Test
    void walkMessageWhenNothingFollowsIt() {
        LocalTime thisMinute = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);
        RecordingNotifier notifier = new RecordingNotifier();
        WalkService service = serviceFor(List.of(thisMinute), notifier);

        service.schedule();

        assertEquals(1, notifier.shown.size());
        assertEquals("Time to walk|Starting now. Screen can wait.", notifier.shown.get(0));
    }
}
