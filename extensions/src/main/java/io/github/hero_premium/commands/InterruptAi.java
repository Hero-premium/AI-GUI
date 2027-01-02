package io.github.hero_premium.commands;

import io.github.hero_premium.Requests;
import io.github.hero_premium.Role;
import io.github.hero_premium.clients.Client;
import io.github.hero_premium.localais.LocalAi;
import io.github.hero_premium.program.conversations.ConversationsManager;
import io.github.hero_premium.program.loading.Extension;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.List;

@Extension
public class InterruptAi extends Command {

    public InterruptAi() {
        super("/interruptAi");
    }

    @Override
    protected @Nullable List<Requests.Message> runCommand(ConversationsManager conversationsManager, Client client, String[] arguments, @NonNull LocalAi ai) {
        if (ai.isBusy()) {
            ai.interrupt();
            return null;
        }
        return List.of(new Requests.Message(Role.INFO, "ai is not thinking so it cannot be interrupted"));
    }
}
