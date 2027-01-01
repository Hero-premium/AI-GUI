package io.github.hero_premium.tools;

import java.util.Map;

public class FakeTool extends Tool {


    public FakeTool() {
        super("fakeTool", "don't use");
    }

    @Override
    protected String useTool(Map<String, Object> arguments) {
        return "";
    }
}
