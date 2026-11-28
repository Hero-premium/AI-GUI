package io.github.hero_premium.commands;

import io.github.hero_premium.Requests;
import io.github.hero_premium.Role;
import io.github.hero_premium.clients.Client;
import io.github.hero_premium.localais.LocalAi;
import io.github.hero_premium.program.conversations.Conversation;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GetConversationHistory extends Command {

    /**
     *
     * @throws NullPointerException     if commandLine was null
     * @throws IllegalArgumentException if the command given does not start with /
     */
    public GetConversationHistory() {
        super("/getConversationHistory");
    }

    @Override
    protected @Nullable List<Requests.Message> runCommand(Conversation conversation, Client client, String[] arguments, LocalAi ai) {
        for (Requests.Message message : conversation.getMessages()) {
            boolean noMessage = message.content() == null || message.content().isEmpty();

            if (message.noContentOrToolCalls()) continue;

            String content;
            if (!noMessage) content = message.content();
            else content = message.tool_calls() != null ? message.tool_calls().toString() : "";

            client.displayAIMessage(content);
        }
        return List.of(new Requests.Message(Role.USER_FACING, ""));
    }
}
