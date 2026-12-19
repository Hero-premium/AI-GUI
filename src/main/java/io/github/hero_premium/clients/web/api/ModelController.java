package io.github.hero_premium.clients.web.api;

import io.github.hero_premium.clients.web.Server;
import io.github.hero_premium.program.Program;
import io.github.hero_premium.util.Util;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

@RestController
@RequestMapping("/model")
public class ModelController {

    private final Server server;

    public ModelController(Server server) {
        this.server = Objects.requireNonNull(server, "server must not be null");
    }

    @GetMapping("/list")
    public String getModels() {
        return Util.gson.toJson(server.getProgram().getAllAis());
    }

    @PostMapping("/set")
    public void setModel(@RequestBody String model) {
        Program program = server.getProgram();
        if (!program.getAllAis().containsKey(model))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Model not found");
        if (!program.setAi(model))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Model unavailable");
    }

    @GetMapping("/current")
    public String getCurrentModel() {
        return server.getProgram().getSelectedModel();
    }

    @PostMapping("/interrupt")
    public void interruptModel() {
        Program program = server.getProgram();
        if (!program.aiIsBusy())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ai is not busy");
        program.interruptAI();
    }

    @GetMapping("/IsBusy")
    public boolean modelIsBusy() {
        return server.getProgram().aiIsBusy();
    }
}