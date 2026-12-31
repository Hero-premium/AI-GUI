package io.github.hero_premium.clients.web;

import io.github.hero_premium.util.Util;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public record ToSendMessage(MessageType messageType, String message, @Nullable String toolName, String error) {
    public ToSendMessage(MessageType messageType, String message) {
        this(messageType, message, null, null);
    }

    public ToSendMessage(String error) {
        this(null, null, null, error);
    }

    public String toJson() {
        return Util.gson.toJson(this);
    }

    public static @NonNull ToSendMessage doneThinking() {
        return doneMessage(MessageType.DONE_THINKING, null);
    }

    @Contract("_ -> new")
    public static @NonNull ToSendMessage doneAi(String message) {
        return doneMessage(MessageType.DONE_AI, message);
    }

    public static @NonNull ToSendMessage doneMessage(MessageType type, String message) {
        return new ToSendMessage(type, message);
    }

    public enum MessageType {
        USER,
        AI,
        ERROR,
        INFO,
        THINKING,
        TOOL,
        DONE_THINKING,
        DONE_AI
    }
}

