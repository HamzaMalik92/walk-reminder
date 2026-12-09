package com.hamza.walk.service;

import com.hamza.walk.config.WalkConfig;
import com.hamza.walk.notify.Notifier;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalTime;

/** Shared dependencies and state for scheduled reminders. */
@RequiredArgsConstructor
public abstract class IReminder {

    /** Named for the subclass, so log lines say which reminder spoke. */
    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected final WalkConfig walkConfig;
    protected final Notifier notifier;

    /** Last minute we notified for, so a double tick in the same minute only notifies once. */
    protected LocalTime lastNotified;

    /**
     * Runs on each scheduler tick. Implementations carry their own {@code @Scheduled},
     * so each reminder can run at its own rate.
     */
    abstract void schedule();
}
