package io.github.hero_premium.commands;

import io.github.hero_premium.Requests;
import io.github.hero_premium.Role;
import io.github.hero_premium.clients.Client;
import io.github.hero_premium.localais.LocalAi;
import io.github.hero_premium.program.conversations.Conversation;
import io.github.hero_premium.program.conversations.ConversationsManager;
import io.github.hero_premium.util.Util;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class SaveChatTranscript extends Command {
    private static final Logger LOGGER = LoggerFactory.getLogger(SaveChatTranscript.class);
    private static final Path WORKING_DIRECTORY = Path.of("");

    public SaveChatTranscript() {
        super("/saveChatTranscript");
    }

    @Override
    protected @Nullable List<Requests.Message> runCommand(@NotNull ConversationsManager conversationsManager, Client client, String[] arguments, LocalAi ai) {
        /*
        args:
        non: save a transcript named transcript.JSON to the working directory if it doesn't already exist
        one String:
         save a transcript with the name provided to the working directory

        one string and one boolean:
         save a transcript with the name provided to the working directory if a file with this name does not already exist
    protected @Nullable List<Requests.Message> runCommand(ConversationsManager conversationsManager, Client client, String[] arguments, LocalAi ai) {

        string then boolean then string:
         save a transcript with the name provided to the provided directory if a file with this name does not already exist
         */
        Conversation conversation = conversationsManager.getCurrentConversation();
        return switch (arguments.length) {
            case 0 -> noArgs(conversation);
            case 1 -> saveTranscriptIfAbsent(conversation, arguments[0], WORKING_DIRECTORY);
            case 2 -> compareBoolean(arguments, conversation, WORKING_DIRECTORY);
            case 3 -> compareBoolean(arguments, conversation, Path.of(arguments[2]));
            default -> List.of(new Requests.Message(Role.INFO, "too many parameters!"));
        };

    }

    private @NonNull List<Requests.Message> compareBoolean(String[] arguments, @NonNull Conversation conversation, Path path) {
        try {
            return Util.strictBooleanParser(arguments[1]) ?
                    saveTranscriptIfAbsent(conversation, arguments[0], path) :
                    saveTranscript(conversation, arguments[0], path);
        } catch (IllegalArgumentException e) {
            return List.of(new Requests.Message(Role.INFO, "arg two must either be true or false " + arguments[1] + " is not valid"));
        }
    }

    private static List<Requests.Message> noArgs(Conversation conversation) {
        return saveTranscriptIfAbsent(conversation, "transcript.JSON", WORKING_DIRECTORY);
    }

    private static @NonNull List<Requests.Message> saveTranscript(Conversation conversation, String name, Path file) {
        String result;
        try {
            Files.writeString(file.resolve(name), Util.gson.toJson(conversation.getMessages()));
            result = "saved transcript successfully";
            LOGGER.info(result);
        } catch (IOException e) {
            result = "failed to create transcript";
            LOGGER.error(result, e);
        }
        return List.of(new Requests.Message(Role.INFO, result));
    }

    private static @NonNull List<Requests.Message> saveTranscriptIfAbsent(Conversation conversation, String name, Path file) {
        if (!Files.exists(file.resolve(name))) {
            return saveTranscript(conversation, name, file);
        }
        return List.of(new Requests.Message(Role.INFO, "transcript with this name already exists"));
    }
}
