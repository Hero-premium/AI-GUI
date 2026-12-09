package io.github.hero_premium.clients.web;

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
public class ChatHandler extends TextWebSocketHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(ChatHandler.class);
    private final Server server;
    private volatile WebSocketSession session;

    public ChatHandler(@NonNull Server server) {
        this.server = server;
        server.setSend(this::send);
    }

    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) {
        this.session = session;
    }

    @Override
    protected void handleTextMessage(@NonNull WebSocketSession session, @NonNull TextMessage message) {
        LOGGER.info("received {}", message);
        server.getProgram().chat(message.getPayload());
    }

    @Override
    public void afterConnectionClosed(@NonNull WebSocketSession session, @NonNull CloseStatus status) {
        this.session = null;
        if (!status.equals(CloseStatus.NORMAL) || !status.equals(CloseStatus.GOING_AWAY))
            LOGGER.error("something went wrong with the connection {}", status.getCode());
    }

    public void send(WebSocketMessage<?> message) throws ConnectionClosedException {
        if (session == null) {
            throw new ConnectionClosedException("session is null");
        } else if (!session.isOpen()) {
            throw new ConnectionClosedException("session is not open");
        }
        try {
            session.sendMessage(message);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}