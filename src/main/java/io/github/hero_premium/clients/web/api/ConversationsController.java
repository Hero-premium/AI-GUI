package io.github.hero_premium.clients.web.api;

import io.github.hero_premium.clients.web.Server;
import io.github.hero_premium.program.conversations.ConversationMetaData;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/conversation")
public class ConversationsController {

    private final Server server;

    public ConversationsController(Server server) {
        this.server = Objects.requireNonNull(server, "server must not be null");
    }

    @GetMapping("/list")
    public List<ConversationMetaData> getConversations() {
        return server.getProgram().getConversations();
    }

    @PostMapping("/rename")
    public void renameConversation(@RequestParam String uuid, @RequestParam String newName) {
        UUID uuidObj = getUuidObj(uuid);
        server.getProgram().renameConversation(uuidObj, newName);
    }

    @PostMapping("/delete")
    public void deleteConversation(@RequestParam String uuid) {
        UUID uuidObj = getUuidObj(uuid);
        server.getProgram().deleteConversation(uuidObj);
    }

    @PostMapping("/set")
    public void setConversation(@RequestParam String uuid) {
        UUID uuidObj = getUuidObj(uuid);
        server.getProgram().setCurrentConversation(uuidObj);
    }

    @GetMapping("/getCurrent")
    public ConversationMetaData getCurrentConversation() {
        return server.getProgram().getCurrentConversation();
    }

    @PostMapping("/new")
    public ConversationMetaData newConversation() {
        return server.getProgram().newConversation();
    }

    private static @NonNull UUID getUuidObj(String uuid) {
        UUID uuidObj;
        try {
            uuidObj = UUID.fromString(uuid);
        } catch (IllegalArgumentException _) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, uuid + " is not a valid UUID");
        }
        return uuidObj;
    }
}
