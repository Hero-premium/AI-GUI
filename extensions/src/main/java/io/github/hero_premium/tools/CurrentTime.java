package io.github.hero_premium.tools;

import io.github.hero_premium.program.loading.Extension;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
@Extension
public class CurrentTime extends Tool {


    public CurrentTime() {
        super("CurrentTime", "call this when you need to know about the current date and time");
    }

    @Override
    protected String useTool(Map<String, Object> tools) {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
