package com.hamza.walk.service;

import com.hamza.walk.notify.Notifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/** Notifies about posture, on {@code walklog.posture-cron}. */
@Service
public class PostureReminder extends IReminder {

    public PostureReminder(Notifier notifier) {
        super(notifier);
    }

    @Override
    @Scheduled(cron = "${walklog.posture-cron}")
    void schedule() {
        LocalTime now = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);
        log.info("Posture reminder {} - notifying", now);
        notifier.show("Attention!", "Fix posture and follow 20-20-20 rule now.");
    }
}
