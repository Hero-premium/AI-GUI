package io.github.hero_premium.commands;

import io.github.hero_premium.Requests;
import io.github.hero_premium.clients.Client;
import io.github.hero_premium.localais.LocalAi;
import io.github.hero_premium.program.conversations.ConversationsManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * defines what a command is, the AI cannot see commands and doesn't know about them
 */
public abstract class Command {


    /**
     * the line the user will have to enter for the command to run, must start with a /
     */
    protected final String commandLine;

    /**
     *
     * @param commandLine the line the user will have to enter for the command to run
     * @throws NullPointerException     if commandLine was null
     * @throws IllegalArgumentException if the command given does not start with /
     */
    public Command(String commandLine) {
        // todo take params
        Objects.requireNonNull(commandLine, "commandLine must not be null");
        commandLine = commandLine.toLowerCase(Locale.ROOT).strip();
        if (!commandLine.startsWith("/")) throw new IllegalArgumentException("commandLine must start with /");
        if (commandLine.length() == 1)
            throw new IllegalArgumentException("commandLine must have at least one letter beside the /");
        if (commandLine.contains(" ")) throw new IllegalArgumentException("commandLine must not contain spaces");
        this.commandLine = commandLine;
    }


    protected abstract @Nullable List<Requests.Message> runCommand(ConversationsManager conversationsManager, Client client, String[] arguments, LocalAi ai);

    @Override
    public String toString() {
        return "command " + commandLine.substring(1);
    }
}
