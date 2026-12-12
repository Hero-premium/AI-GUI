package io.github.hero_premium.clients.web;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.URL;

import static io.github.hero_premium.clients.web.Constants.PAGE_URL;

public final class LaunchHooks {

    private static final Logger LOGGER = LoggerFactory.getLogger(LaunchHooks.class);
    private static TrayIcon trayIcon;

    public static void launch(Runnable closeApplication) {
        startSystemTray(closeApplication);
        openBrowser();
    }

    private static void openBrowser() {
        if (!Desktop.isDesktopSupported()) {
            LOGGER.info("running headless");
            return;
        }
        Desktop desktop = Desktop.getDesktop();
        if (!desktop.isSupported(Desktop.Action.BROWSE)) {
            LOGGER.warn("action browse is not supported");
            return;
        }

        try {
            desktop.browse(URI.create(PAGE_URL));
        } catch (IOException e) {
            LOGGER.warn("failed to browse to Desktop", e);
        }
    }

    private static void startSystemTray(Runnable closeApplication) {
        if (!SystemTray.isSupported()) {
            LOGGER.warn("system tray is not supported");
            return;
        }
        URL imageUrl = LaunchHooks.class.getResource("/icon.png");
        if (imageUrl == null) {
            LOGGER.error("system tray image not found");
            return;
        }
        Image image = Toolkit.getDefaultToolkit().createImage(imageUrl);
        trayIcon = createTrayIcon(image);
        trayIcon.setToolTip("AI-GUI");
        PopupMenu popup = createPopup(closeApplication);
        trayIcon.setPopupMenu(popup);
        try {
            SystemTray.getSystemTray().add(trayIcon);
        } catch (AWTException e) {
            LOGGER.warn("something went wrong while setting the trey", e);
        }
    }

    private static @NonNull PopupMenu createPopup(Runnable closeApplication) {
        PopupMenu popup = new PopupMenu();
        MenuItem close = new MenuItem("close");
        close.addActionListener(_ -> {
            SystemTray.getSystemTray().remove(trayIcon);
            closeApplication.run();
        });
        popup.add(close);
        return popup;
    }

    private static @NonNull TrayIcon createTrayIcon(Image image) {
        TrayIcon trayIcon = new TrayIcon(image);
        trayIcon.setImageAutoSize(true);
        return trayIcon;
    }
}
