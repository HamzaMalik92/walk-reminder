package com.hamza.walk.service;

import com.hamza.walk.notify.Notifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/** Notifies that it is time to walk, on {@code walklog.walk-cron}. */
@Service
public class WalkReminder extends IReminder {

    public WalkReminder(Notifier notifier) {
        super(notifier);
    }

    @Override
    @Scheduled(cron = "${walklog.walk-cron}")
    void schedule() {
        LocalTime now = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);
        log.info("Walk time {} - notifying", now);
        notifier.show("Time to walk", "Starting now. Screen can wait.");
    }
}
