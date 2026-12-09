package com.hamza.walk.service;

import com.hamza.walk.config.WalkConfig;
import com.hamza.walk.notify.Notifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Notifies once at each time listed in {@code walklog.time}. */
@Service
public class WalkReminder extends IReminder {

    public WalkReminder(WalkConfig walkConfig, Notifier notifier) {
        super(walkConfig, notifier);
    }

    @Override
    @Scheduled(fixedRateString = "${walklog.scheduling-rate}")
    void schedule() {
        LocalTime now = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);

        List<LocalTime> times = walkConfig.getTime();
        boolean due = times != null && times.contains(now);
        log.debug("tick at {} - due={}", now, due);

        if (!due || now.equals(lastNotified)) {
            return;
        }
        lastNotified = now;

        log.info("Walk time {} - notifying", now);
        notifier.show("Time to walk", "Starting now. Screen can wait.");
    }
}
