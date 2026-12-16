package io.github.hero_premium.clients.web.sockets;

import java.io.IOException;

public class ConnectionClosedException extends IOException {
    public ConnectionClosedException() {
        super();
    }

    public ConnectionClosedException(String message) {
        super(message);
    }

    public ConnectionClosedException(String message, Throwable cause) {
        super(message, cause);
    }

    public ConnectionClosedException(Throwable cause) {
        super(cause);
    }
}
