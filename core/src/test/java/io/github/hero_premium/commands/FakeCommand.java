package io.github.hero_premium.commands;

import io.github.hero_premium.Requests;
import io.github.hero_premium.clients.Client;
import io.github.hero_premium.localais.LocalAi;
import io.github.hero_premium.program.conversations.ConversationsManager;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class FakeCommand extends Command {


    public FakeCommand() {
        super("/fakeCommand");
    }

    @Override
    protected @Nullable List<Requests.Message> runCommand(ConversationsManager conversationsManager, Client client, String[] arguments, LocalAi ai) {
        return List.of();
    }
}
