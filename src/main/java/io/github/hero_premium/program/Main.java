package io.github.hero_premium.program;

import io.github.hero_premium.clients.Client;
import io.github.hero_premium.program.sqlite.SQLiteTable;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Main {


    static {
        System.setProperty("startTime",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")));
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);
    private static final String DEFAULT_CLIENT = "io.github.hero_premium.clients.web.Server";

    static void main(String @NotNull [] args) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException, ClassNotFoundException {
        addShutdownHook();
        if (args.length == 0) {
            LOGGER.info("No arguments provided");
            LOGGER.debug("falling back to the default client {}", DEFAULT_CLIENT);
            new Program(createClient(DEFAULT_CLIENT)).launch();
            return;
        }
        LOGGER.info("{} provided", args[0]);
        new Program(createClient(args[0])).launch();
    }

    private static @NotNull Client createClient(String className) throws ClassNotFoundException, NoSuchMethodException, InstantiationException, IllegalAccessException, InvocationTargetException {
        Class<?> aClass = Class.forName(className);

        Class<? extends Client> subclass = aClass.asSubclass(Client.class);
        Constructor<? extends Client> constructor = subclass.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    private static void addShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            LOGGER.info("closing SQLite connections...");
            SQLiteTable.closeAll();
        }));
    }
}