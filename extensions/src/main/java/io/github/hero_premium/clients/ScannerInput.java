package io.github.hero_premium.clients;


import io.github.hero_premium.program.loading.Extension;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;

@SuppressWarnings("unused")
@Extension
public class ScannerInput extends Client {

    private static final Logger LOGGER = LoggerFactory.getLogger(ScannerInput.class);

    @Override
    public void launchApplication() {
        try (Scanner scanner = new Scanner(System.in)) {
            while (scanner.hasNextLine()) handleChat(scanner.nextLine());
        }
        displayErrorMessage("Thanks for using this application.");
    }

    private void handleChat(String message) {
        displayUserMessage(message);
        try {
            program.chat(message);
        } catch (Exception e) {
            displayErrorMessage("something went wrong while generating this response");
            LOGGER.error("something went wrong", e);
        }
    }

    @Override
    public void displayUserMessage(@NotNull String message) {
        if (message.isBlank()) return;
        IO.println("user: " + message);
    }

    @Override
    public void displayToolsMessage(@Nullable String toolName, @NotNull String message) {
        IO.println("TOOLS [ " + toolName + " " + message + " ]");
    }

    @Override
    public void displayAIMessage(@NotNull String message) {
        IO.print(message);
    }

    @Override
    public void displayErrorMessage(@NotNull String message) {
        IO.println("error: " + message);
    }

    @Override
    public void displayInfoMessage(@NotNull String message) {
        IO.println(message);
    }

    @Override
    public void endLine() {
        endLine("User turn!");
    }

    @Override
    public void endLine(@NonNull String message) {
        IO.println(message);
    }

    @Override
    public void displayThinking(@NonNull String message) {
        IO.print(message);
    }

    @Override
    public void endLineOfThinking() {
        IO.println("reply:");
    }
}
