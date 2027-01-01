package io.github.hero_premium.clients.web;

import java.io.IOException;

@FunctionalInterface
public interface IOConsumer<T> {
    void accept(T arg) throws IOException;
}
