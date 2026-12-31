package io.github.hero_premium.clients.web.sockets;

import com.google.gson.JsonSyntaxException;
import io.github.hero_premium.clients.web.ToSendMessage;
import io.github.hero_premium.clients.web.Server;
import io.github.hero_premium.util.Util;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.io.UncheckedIOException;

@Component
public class SocketHandler extends TextWebSocketHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(SocketHandler.class);
    private final Server server;
    private volatile WebSocketSession session;

    public SocketHandler(@NonNull Server server) {
        this.server = server;
        server.setSend(this::send);
    }

    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) {
        this.session = session;
    }

    @Override
    protected void handleTextMessage(@NonNull WebSocketSession session, @NonNull TextMessage message) throws ConnectionClosedException {
        LOGGER.debug("received {}", message);
        RequestFromClient requestFromClient;
        try {
            requestFromClient = Util.gson.fromJson(message.getPayload(), RequestFromClient.class);
        } catch (JsonSyntaxException e) {
            send(createErrorMessage("couldn't parse request"));
            return;
        }
        switch (requestFromClient.requestType()) {
            case null -> send(createErrorMessage("no requestType."));
            case OPEN -> {
                // no op
            }
            case CHAT -> {
                String content = requestFromClient.content();
                if (content == null) {
                    send(createErrorMessage("no content."));
                    return;
                }
                server.getProgram().chat(content);
            }
            case LOAD_MESSAGES -> server.getProgram().loadMessages();
        }
    }

    private static @NonNull TextMessage createErrorMessage(String error) {
        return new TextMessage(new ToSendMessage(error).toJson());
    }

    @Override
    public void afterConnectionClosed(@NonNull WebSocketSession session, @NonNull CloseStatus status) {
        this.session = null;
        if (abnormalCloseStatus(status))
            LOGGER.error("something went wrong with the connection {}", status.getCode());
    }

    private static boolean abnormalCloseStatus(@NonNull CloseStatus status) {
        return !(status.equals(CloseStatus.NORMAL) || status.equals(CloseStatus.GOING_AWAY));
    }

    public void send(WebSocketMessage<?> message) throws ConnectionClosedException {
        if (session == null)
            throw new ConnectionClosedException("session is null");
        if (!session.isOpen())
            throw new ConnectionClosedException("session is not open");

        try {
            session.sendMessage(message);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}