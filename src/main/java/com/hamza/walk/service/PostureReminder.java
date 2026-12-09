package com.hamza.walk.service;

import com.hamza.walk.config.WalkConfig;
import com.hamza.walk.notify.Notifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/** Notifies at the top of every hour. */
@Service
public class PostureReminder extends IReminder {

    public PostureReminder(WalkConfig walkConfig, Notifier notifier) {
        super(walkConfig, notifier);
    }

    @Override
    @Scheduled(fixedRateString = "${walklog.scheduling-rate}")
    void schedule() {
        LocalTime now = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);

        boolean due = now.getMinute() == 0;
        log.debug("tick at {} - due={}", now, due);

        if (!due || now.equals(lastNotified)) {
            return;
        }
        lastNotified = now;

        log.info("Posture reminder {} - notifying", now);
        notifier.show("Attention!", "Fix posture and follow 20-20-20 rule now.");
    }
}
