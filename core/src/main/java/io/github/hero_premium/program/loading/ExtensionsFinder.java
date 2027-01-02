package io.github.hero_premium.program.loading;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;

public class ExtensionsFinder {

    public static void onLaunch() throws IOException {
        createExtensionsFolder();
    }

    private static void createExtensionsFolder() throws IOException {
        Files.createDirectories(Path.of("extensions"));
    }
}
