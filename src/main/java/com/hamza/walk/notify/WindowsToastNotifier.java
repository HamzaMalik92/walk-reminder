package com.hamza.walk.notify;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

/**
 * Shows a native Windows toast with scenario="reminder", which stays on screen
 * until the user acknowledges it instead of auto-dismissing after ~5s.
 *
 * <p>Driven through PowerShell + WinRT so there is no module to install.
 */
@Component
@ConditionalOnProperty(name = "walklog.notifier", havingValue = "toast")
public class WindowsToastNotifier implements Notifier {

    private static final Logger log = LoggerFactory.getLogger(WindowsToastNotifier.class);

    /**
     * AUMID registered by Windows for PowerShell; a toast needs a registered app id to appear.
     */
    private static final String APP_ID =
            "{1AC14E77-02E7-4E5D-B744-2EB1AE5198B7}\\WindowsPowerShell\\v1.0\\powershell.exe";

    private static final long TIMEOUT_SECONDS = 20;

    /**
     * scenario="reminder" is what keeps the toast on screen; Windows requires it to
     * carry at least one action, otherwise the toast is rejected.
     */
    private static String script(String title, String message) {
        return """
                $ErrorActionPreference = 'Stop'
                [void][Windows.UI.Notifications.ToastNotificationManager, Windows.UI.Notifications, ContentType=WindowsRuntime]
                [void][Windows.Data.Xml.Dom.XmlDocument, Windows.Data.Xml.Dom.XmlDocument, ContentType=WindowsRuntime]
                $xml = New-Object Windows.Data.Xml.Dom.XmlDocument
                $xml.LoadXml(@'
                <toast scenario="reminder">
                  <visual><binding template="ToastGeneric"><text>%s</text><text>%s</text></binding></visual>
                  <actions>
                    <action activationType="system" arguments="dismiss" content="Done"/>
                  </actions>
                </toast>
                '@)
                $toast = New-Object Windows.UI.Notifications.ToastNotification $xml
                [Windows.UI.Notifications.ToastNotificationManager]::CreateToastNotifier('%s').Show($toast)
                """.formatted(xml(title), xml(message), APP_ID);
    }

    /**
     * Escapes for the XML payload, and strips quotes that could break out of the here-string.
     */
    private static String xml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("'", "&apos;")
                .replace("\"", "&quot;");
    }

    /**
     * PowerShell -EncodedCommand expects base64 of UTF-16LE; sidesteps all shell quoting.
     */
    private static String encode(String script) {
        return Base64.getEncoder().encodeToString(script.getBytes(StandardCharsets.UTF_16LE));
    }

    private static String read(InputStream stream) throws IOException {
        return new String(stream.readAllBytes(), StandardCharsets.UTF_8).trim();
    }

    @Override
    public void show(String title, String message) {
        try {
            Process process = new ProcessBuilder(
                    "powershell.exe", "-NoProfile", "-NonInteractive",
                    "-EncodedCommand", encode(script(title, message)))
                    .redirectErrorStream(true)
                    .start();

            if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                log.warn("Toast timed out after {}s", TIMEOUT_SECONDS);
                return;
            }
            if (process.exitValue() != 0) {
                log.warn("Toast failed (exit {}): {}", process.exitValue(), read(process.getInputStream()));
            } else {
                log.info("Toast shown: {} - {}", title, message);
            }
        } catch (IOException e) {
            log.warn("Could not run powershell for toast", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Interrupted while showing toast");
        }
    }
}
