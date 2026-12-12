package io.github.hero_premium.clients.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.io.IOException;
import java.net.URI;

import static io.github.hero_premium.clients.web.Constants.PAGE_URL;

public final class LaunchHooks {

    private static final Logger LOGGER = LoggerFactory.getLogger(LaunchHooks.class);

    public static void launch() {
        startSystemTray();
        openBrowser();
    }

    private static void openBrowser() {
        if (!Desktop.isDesktopSupported()) return;
        Desktop desktop = Desktop.getDesktop();
        try {
            desktop.browse(URI.create(PAGE_URL));
        } catch (IOException e) {
            LOGGER.warn("failed to browse to Desktop", e);
        }
    }

    private static void startSystemTray() {

    }
}
