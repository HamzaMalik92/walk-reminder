package com.hamza.walk.notify;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.awt.AWTException;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.image.BufferedImage;

@Component
@ConditionalOnProperty(name = "walklog.notifier", havingValue = "tray", matchIfMissing = true)
public class TrayNotifier implements Notifier {

    private static final Logger log = LoggerFactory.getLogger(TrayNotifier.class);

    private TrayIcon trayIcon;

    @PostConstruct
    void register() {
        if (GraphicsEnvironment.isHeadless()) {
            log.warn("Headless JVM (java.awt.headless={}) - desktop notifications disabled",
                    System.getProperty("java.awt.headless"));
            return;
        }
        if (!SystemTray.isSupported()) {
            log.warn("System tray not supported - desktop notifications disabled");
            return;
        }
        try {
            SystemTray tray = SystemTray.getSystemTray();
            TrayIcon icon = new TrayIcon(icon(tray.getTrayIconSize()), "Walk reminder");
            icon.setImageAutoSize(true);
            tray.add(icon);
            this.trayIcon = icon;
            log.info("Tray notifier registered");
        } catch (AWTException e) {
            log.warn("Could not register tray icon - desktop notifications disabled", e);
        }
    }

    @PreDestroy
    void unregister() {
        if (trayIcon != null) {
            SystemTray.getSystemTray().remove(trayIcon);
            trayIcon = null;
        }
    }

    @Override
    public void show(String title, String message) {
        if (trayIcon == null) {
            log.info("[notification] {} - {}", title, message);
            return;
        }
        try {
            trayIcon.displayMessage(title, message, TrayIcon.MessageType.INFO);
        } catch (RuntimeException e) {
            log.warn("Failed to show notification", e);
        }
    }

    /** Tray icons need an image; draw a simple dot rather than ship a .png. */
    private static BufferedImage icon(Dimension size) {
        BufferedImage image = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(0x2E7D32));
            g.fillOval(0, 0, size.width - 1, size.height - 1);
        } finally {
            g.dispose();
        }
        return image;
    }
}
