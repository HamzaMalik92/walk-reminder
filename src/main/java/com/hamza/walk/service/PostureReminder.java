package com.hamza.walk.service;

import com.hamza.walk.notify.Notifier;
import java.util.Date;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/** Notifies about posture, on {@code walklog.posture-cron}. */
@Service
public class PostureReminder extends IReminder {

    public PostureReminder(Notifier notifier) {
        super(notifier);
    }

    @Override
    @Scheduled(cron = "${walklog.posture-cron}")
    void schedule() {
        log.info("Posture reminder {} - notifying", new Date());
        notifier.show("Attention!", "Fix posture and follow 20-20-20 rule now.");
    }
}
