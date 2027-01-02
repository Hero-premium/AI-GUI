package io.github.hero_premium.commands;

import io.github.hero_premium.Requests;
import io.github.hero_premium.clients.Client;
import io.github.hero_premium.localais.LocalAi;
import io.github.hero_premium.program.conversations.ConversationsManager;
import io.github.hero_premium.program.loading.Extension;
import io.github.hero_premium.tools.ToolRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.Collectors;

@Extension
public class GetAllTools extends Command {

    public GetAllTools() {
        super("/getAllTools");
    }

    @Override
    protected @Nullable List<Requests.Message> runCommand(ConversationsManager conversationsManager, @NotNull Client client, String[] arguments, LocalAi ai) {
        String s = ToolRegistry.TOOLS.values().stream()
                .map(tool -> tool.toString() + "\n")
                .collect(Collectors.joining());
        client.endLine(s);
        return List.of();
    }
}
