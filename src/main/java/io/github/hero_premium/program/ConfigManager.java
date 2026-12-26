package io.github.hero_premium.program;

import com.google.gson.JsonSyntaxException;
import io.github.hero_premium.util.Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigManager.class);

    private record Config(boolean serverLan) {
    }

    private static final Config DEFAULT_CONFIG = new Config(false);
    private static final Config currentConfig;

    static {
        currentConfig = loadConfig();
    }

    private static Config loadConfig() {
        Path path = Path.of("config.json");
        if (Files.exists(path)) {
            try {
                String con = Files.readString(path);
                Config config = Util.gson.fromJson(con, Config.class);
                return config == null ? DEFAULT_CONFIG : config;
            } catch (IOException e) {
                LOGGER.error("Failed to load config from {}", path, e);
            } catch (JsonSyntaxException e) {
                LOGGER.error("failed to parse json from {} ", path, e);
            }
            return DEFAULT_CONFIG;
        }
        try {
            Files.writeString(path, Util.gson.toJson(DEFAULT_CONFIG));
        } catch (IOException e) {
            LOGGER.error("Failed to save config to {}", path, e);
        }
        return DEFAULT_CONFIG;
    }

    public static boolean serverLan() {
        return currentConfig.serverLan();
    }
}
