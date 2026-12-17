package io.github.hero_premium.clients.web.sockets;

import io.github.hero_premium.util.Util;

public record RequestFromClient(RequestType requestType, String content) {
    public String toJson() {
        return Util.gson.toJson(this);
    }
}
