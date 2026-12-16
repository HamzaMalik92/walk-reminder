package com.hamza.walk.service;

import com.hamza.walk.notify.Notifier;
import java.util.Date;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/** Notifies that it is time to walk, on {@code walklog.walk-cron}. */
@Service
public class WalkReminder extends IReminder {

    public WalkReminder(Notifier notifier) {
        super(notifier);
    }

    @Override
    @Scheduled(cron = "${walklog.walk-cron}")
    void schedule() {
        log.info("Walk time {} - notifying", new Date());
        notifier.show("Time to walk", "Starting now. Screen can wait.");
    }
}
