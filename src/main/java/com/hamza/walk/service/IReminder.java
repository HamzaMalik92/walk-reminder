package com.hamza.walk.service;

import com.hamza.walk.notify.Notifier;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Shared dependencies for scheduled reminders. */
@RequiredArgsConstructor
public abstract class IReminder {

    /** Named for the subclass, so log lines say which reminder spoke. */
    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected final Notifier notifier;

    /** Shows this reminder's notification, on the schedule its own cron defines. */
    abstract void schedule();
}
