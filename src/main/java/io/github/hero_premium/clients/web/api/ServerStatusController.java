package io.github.hero_premium.clients.web.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ServerStatusController {

    @GetMapping("/status")
    public ServerStatus check() {
        // todo back this up
        return new ServerStatus("Server is ready", true);
    }

    public record ServerStatus(String message, boolean ready) {
    }
}
