package io.github.hero_premium.clients.web;

import io.github.hero_premium.Requests;
import io.github.hero_premium.Role;
import io.github.hero_premium.clients.Client;
import io.github.hero_premium.clients.ToSendMessage;
import io.github.hero_premium.util.Util;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.springframework.web.socket.TextMessage;

import java.util.ArrayList;
import java.util.List;

import static io.github.hero_premium.clients.ToSendMessage.MessageType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServerTest {

    private static void displayMessage(@NotNull Requests.Message message, Client client) {
        String content = message.content();
        if (content == null) return;
        switch (message.role()) {
            case USER -> client.displayUserMessage(content);
            case TOOL -> client.displayToolsMessage(message.tool_name(), content);
            case ASSISTANT -> client.displayAIMessage(content);
            case INFO -> client.displayInfoMessage(content);
            case ERROR -> client.displayErrorMessage(content);
            case SYSTEM -> {
                // nothing, SYSTEM is AI-facing only
            }
        }
    }

    private static Requests.Message getMessage(Role role, @NotNull String request) {
        return new Requests.Message(role, request);
    }

    private static boolean assertMatch(Role role, MessageType messageType) {
        return switch (role) {
            case null -> false;
            case USER -> messageType == MessageType.USER;
            case TOOL -> messageType == MessageType.TOOL;
            case ASSISTANT -> messageType == MessageType.AI;
            case SYSTEM -> false /*this shouldn't be here*/;
            case INFO -> messageType == MessageType.INFO;
            case ERROR -> messageType == MessageType.ERROR;
        };
    }

    @Test
    void rolesMatch() {
        List<TextMessage> messages = new ArrayList<>();
        Server server = new Server();
        server.setSend(messages::add);
        List<Requests.Message> messageList = List.of(
                getMessage(Role.SYSTEM, "*system prompt nonsense goes here*"),
                getMessage(Role.USER, "hi"),
                getMessage(Role.TOOL, "current time 2016/13/1 54:3:-2"),
                getMessage(Role.ASSISTANT, "sorry i checked the time for no reason"),
                getMessage(Role.ERROR, "the tool fumbled sorry"),
                getMessage(Role.INFO, "this model seem to be struggling, try pro plus max for $999.99 only!")
        );
        messageList.forEach(message -> displayMessage(message, server));
        messageList = messageList.stream()
                .filter(message -> message.role() != Role.SYSTEM)
                .toList();
        assertEquals(messageList.size(), messages.size());
        for (int i = 0; i < messageList.size(); i++) {
            ToSendMessage toSendMessage = Util.gson.fromJson(messages.get(i).getPayload(), ToSendMessage.class);
            Requests.Message message = messageList.get(i);
            assertTrue(assertMatch(message.role(), toSendMessage.messageType()));
        }
    }
}