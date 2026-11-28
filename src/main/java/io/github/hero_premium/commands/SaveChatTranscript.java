package io.github.hero_premium.commands;

import io.github.hero_premium.Requests;
import io.github.hero_premium.Role;
import io.github.hero_premium.clients.Client;
import io.github.hero_premium.localais.LocalAi;
import io.github.hero_premium.program.conversations.Conversation;
import io.github.hero_premium.util.Util;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class SaveChatTranscript extends Command {
    private static final Logger LOGGER = LoggerFactory.getLogger(SaveChatTranscript.class);

    public SaveChatTranscript() {
        super("/saveChatTranscript");
    }

    @Override
    protected @Nullable List<Requests.Message> runCommand(@NotNull Conversation conversation, Client client, String[] arguments, LocalAi ai) {
        String result;
        try (FileWriter fileWriter = new FileWriter("transcript.JSON")) {
            fileWriter.write(Util.gson.toJson(conversation.getMessages()));
            result = "saved transcript successfully";
            LOGGER.info(result);
        } catch (IOException e) {
            result = "failed to create transcript";
            LOGGER.error(result, e);
        }
        return List.of(new Requests.Message(Role.USER_FACING, result));
    }
}
