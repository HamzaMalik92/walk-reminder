package com.hamza.walk.service;

import com.hamza.walk.config.WalkConfig;
import com.hamza.walk.notify.Notifier;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WalkService {

    private static final Logger log = LoggerFactory.getLogger(WalkService.class);

    private final WalkConfig walkConfig;
    private final Notifier notifier;

    /** Last minute we notified for, so a double tick in the same minute only notifies once. */
    private LocalTime lastNotified;

    @Scheduled(fixedRateString = "${walklog.scheduling-rate}")
    void schedule() {
        LocalTime now = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);
        boolean shouldWalk = isWalkTime(now);
        log.debug("tick at {} - shouldWalk={}", now, shouldWalk);

        if (!shouldWalk || now.equals(lastNotified)) {
            return;
        }
        lastNotified = now;

        LocalTime walkAt = pairedWalkTime(now);
        if (walkAt != null) {
            log.info("Heads-up {} for walk at {}", now, walkAt);
            notifier.show("Be ready!", "To Walk in " + walkConfig.getLeadTime().toMinutes() + " min");
        } else {
            log.info("Walk time {} - notifying", now);
            notifier.show("Time to walk", "Starting now. Screen can wait.");
        }
    }

    boolean isWalkTime(LocalTime now) {
        List<LocalTime> times = walkConfig.getTime();
        return times != null && times.contains(now);
    }

    /**
     * The walk this time is a heads-up for, or null when this time is the walk itself.
     * A time counts as a heads-up when the schedule also holds that time plus the lead.
     */
    private LocalTime pairedWalkTime(LocalTime now) {
        List<LocalTime> times = walkConfig.getTime();
        LocalTime candidate = now.plus(walkConfig.getLeadTime());
        return times != null && times.contains(candidate) ? candidate : null;
    }
}
