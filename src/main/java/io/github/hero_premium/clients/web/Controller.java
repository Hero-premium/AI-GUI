package io.github.hero_premium.clients.web;

import io.github.hero_premium.program.Program;
import io.github.hero_premium.util.Util;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

@RestController
@CrossOrigin(origins = "http://localhost:63342")
public class Controller {

    private final Server server;

    public Controller(Server server) {
        this.server = Objects.requireNonNull(server, "server must not be null");
    }

    @GetMapping("/models")
    public String getModels() {
        return Util.gson.toJson(server.getProgram().getAllAis());
    }

    @PostMapping("/setModel")
    public void setModel(@RequestBody String model) {
        Program program = server.getProgram();
        if (!program.getAllAis().containsKey(model))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Model not found");
        if (!program.setAi(model))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Model unavailable");
    }

    @GetMapping("/currentModel")
    public String getCurrentModel() {
        return server.getProgram().getSelectedModel();
    }

    @PostMapping("/interruptModel")
    public void interruptModel() {
        Program program = server.getProgram();
        if (!program.aiIsBusy())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ai is not busy");
        program.interruptAI();
    }

    @GetMapping("/modelIsBusy")
    public boolean modelIsBusy() {
        return server.getProgram().aiIsBusy();
    }

    @GetMapping("/")
    public ServerStatus check() {
        // todo back this up
        return new ServerStatus("Server is ready", true);
    }

    public record ServerStatus(String message, boolean ready) {
    }
}