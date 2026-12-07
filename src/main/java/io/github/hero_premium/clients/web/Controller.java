package io.github.hero_premium.clients.web;

import io.github.hero_premium.program.Program;
import io.github.hero_premium.util.Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

@RestController
public class Controller {
    private static final Logger LOGGER = LoggerFactory.getLogger(Controller.class);
    private final Server server;

    public Controller(Server server) {
        this.server = Objects.requireNonNull(server, "server must not be null");
    }

    @GetMapping("/models")
    @CrossOrigin(origins = "http://localhost:63342")
    public String getModels() {
        return Util.gson.toJson(server.getProgram().getAllAis());
    }

    @PostMapping("/setModel")
    @CrossOrigin(origins = "http://localhost:63342")
    public void setModel(@RequestBody String model) {
        LOGGER.debug("received {}", model);
        Program program = server.getProgram();
        if (!program.getAllAis().containsKey(model))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "model not found");
        if (!program.setAi(model))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Model unavailable");
    }

    @GetMapping("/currentModel")
    @CrossOrigin(origins = "http://localhost:63342")
    public String getCurrentModel() {
        return server.getProgram().getSelectedModel();
    }
}