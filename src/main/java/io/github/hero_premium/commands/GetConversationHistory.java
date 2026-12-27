package io.github.hero_premium.commands;

import io.github.hero_premium.Requests;
import io.github.hero_premium.Role;
import io.github.hero_premium.clients.Client;
import io.github.hero_premium.localais.LocalAi;
import io.github.hero_premium.program.conversations.ConversationsManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GetConversationHistory extends Command {

    public GetConversationHistory() {
        super("/getConversationHistory");
    }

    @Override
    protected @Nullable List<Requests.Message> runCommand(ConversationsManager conversationsManager, Client client, String[] arguments, LocalAi ai) {
        for (Requests.Message message : conversationsManager.getCurrentConversation().getMessages()) {
            boolean noMessage = message.content() == null || message.content().isEmpty();

            if (message.noContentOrToolCalls()) continue;

            String content;
            if (!noMessage) content = message.content();
            else content = message.tool_calls() != null ? message.tool_calls().toString() : "";

            client.displayAIMessage(content);
        }
        return List.of(new Requests.Message(Role.INFO, ""));
    }
}
