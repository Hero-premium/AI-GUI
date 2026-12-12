package io.github.hero_premium.clients.web;

import io.github.hero_premium.clients.Client;
import io.github.hero_premium.program.Program;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.web.socket.TextMessage;

import java.io.IOException;
import java.util.Objects;

import static io.github.hero_premium.util.Util.gson;


public class Server extends Client {

    private static final Logger LOGGER = LoggerFactory.getLogger(Server.class);

    @Override
    public void launchApplication() {
        SpringApplication springApplication = new SpringApplication(Application.class);
        springApplication.addInitializers(context ->
                context.getBeanFactory().registerSingleton("server", this));
        springApplication.setHeadless(false);
        var applicationContext = springApplication.run();
        LaunchHooks.launch(applicationContext::close);
    }

    public Server() {
        LOGGER.info("Server started...");
    }

    // ChatHandler will put the send method here
    private IOConsumer<TextMessage> send;

    @Override
    public void displayUserMessage(@NotNull String message) {
        send(new ToSendMessage(MessageType.USER, message));
    }

    @Override
    public void displayToolsMessage(@Nullable String toolName, @NotNull String message) {
        send(new ToSendMessage(MessageType.TOOL, message, toolName));
    }

    @Override
    public void displayAIMessage(@NotNull String message) {
        send(new ToSendMessage(MessageType.AI, message));
    }

    @Override
    public void displaySystemMessage(@NotNull String message) {
        send(new ToSendMessage(MessageType.SYSTEM, message));
    }

    @Override
    public void endLine(@NonNull String message) {
        send(ToSendMessage.doneAi(message));
    }

    @Override
    public void displayThinking(@NonNull String message) {
        send(new ToSendMessage(MessageType.THINKING, message));
    }

    @Override
    public void endLineOfThinking() {
        send(ToSendMessage.doneThinking());
    }

    private void send(ToSendMessage message) {
        try {
            send.accept(new TextMessage(gson.toJson(message)));
        } catch (ConnectionClosedException _) {
            // NO-OP
        } catch (IOException e) {
            LOGGER.error("IO Error: ", e);
        }
    }

    public void setSend(@NonNull IOConsumer<TextMessage> send) {
        if (this.send != null) throw new IllegalStateException("send already set");
        this.send = Objects.requireNonNull(send, "send must not be null");
    }

    public Program getProgram() {
        return program;
    }

    private record ToSendMessage(MessageType messageType, String message, @Nullable String toolName) {
        private ToSendMessage(MessageType messageType, String message) {
            this(messageType, message, null);
        }

        private static @NonNull ToSendMessage doneThinking() {
            return doneMessage(MessageType.DONE_THINKING, null);
        }

        @Contract("_ -> new")
        private static @NonNull ToSendMessage doneAi(String message) {
            return doneMessage(MessageType.DONE_AI, message);
        }

        private static @NonNull ToSendMessage doneMessage(MessageType type, String message) {
            return new ToSendMessage(type, message);
        }
    }

    private enum MessageType {
        USER,
        AI,
        SYSTEM,
        THINKING,
        TOOL,
        DONE_THINKING,
        DONE_AI
    }
}
