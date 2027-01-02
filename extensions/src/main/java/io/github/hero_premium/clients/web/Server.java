package io.github.hero_premium.clients.web;

import io.github.hero_premium.clients.Client;
import io.github.hero_premium.clients.web.sockets.ConnectionClosedException;
import io.github.hero_premium.program.ConfigManager;
import io.github.hero_premium.program.Program;
import io.github.hero_premium.program.loading.Extension;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.web.socket.TextMessage;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;

import static io.github.hero_premium.clients.web.ToSendMessage.MessageType;
import static io.github.hero_premium.clients.web.ToSendMessage.doneThinking;

@Extension
public class Server extends Client {

    private static final Logger LOGGER = LoggerFactory.getLogger(Server.class);

    @Override
    public void launchApplication() {
        SpringApplication springApplication = new SpringApplication(Application.class);
        springApplication.addInitializers(context ->
                context.getBeanFactory().registerSingleton("server", this));
        springApplication.setHeadless(false);
        if (!ConfigManager.serverLan())
            springApplication.setDefaultProperties(
                    Map.of("server.address", "127.0.0.1")
            );
        var applicationContext = springApplication.run();
        LaunchHooks.launch(applicationContext::close);
    }

    // ChatHandler will put the send method here
    private IOConsumer<TextMessage> send;

    @Override
    public void displayUserMessage(@NotNull String message) {
        send(new ToSendMessage(MessageType.USER, message));
    }

    @Override
    public void displayToolsMessage(@Nullable String toolName, @NotNull String message) {
        send(new ToSendMessage(MessageType.TOOL, message, toolName, null));
    }

    @Override
    public void displayAIMessage(@NotNull String message) {
        send(new ToSendMessage(MessageType.AI, message));
    }

    @Override
    public void displayErrorMessage(@NotNull String message) {
        send(new ToSendMessage(MessageType.ERROR, message));
    }

    @Override
    public void displayInfoMessage(@NotNull String message) {
        send(new ToSendMessage(MessageType.INFO, message));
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
        send(doneThinking());
    }

    @Override
    public void endLine() {
        endLine("");
    }

    private void send(@NonNull ToSendMessage message) {
        try {
            send.accept(new TextMessage(message.toJson()));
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

}
