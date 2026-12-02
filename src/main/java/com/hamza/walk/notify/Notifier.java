package com.hamza.walk.notify;

public interface Notifier {

    /** Shows a desktop notification. Never throws — notification is best-effort. */
    void show(String title, String message);
}
