package io.github.hero_premium.program.conversations;

import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public final class ConversationMetaData {
    public static final String DEFAULT_NEW_CONVERSATION_NAME = "untitled";

    @NotNull
    public final UUID uuid;
    @NotNull
    public final LocalDateTime createdAt;
    @NotNull
    private LocalDateTime lastModifiedAt;
    @NotNull
    private String title;

    public ConversationMetaData(UUID uuid, LocalDateTime createdAt, LocalDateTime lastModifiedAt, String title) {
        this.uuid = Objects.requireNonNull(uuid, "uuid must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.lastModifiedAt = Objects.requireNonNull(lastModifiedAt, "lastModifiedAt must not be null");
        this.title = Objects.requireNonNull(title, "title must not be null");
    }

    public @NonNull LocalDateTime getLastModifiedAt() {
        return lastModifiedAt;
    }

    public @NonNull String getTitle() {
        return title;
    }

    void setTitle(String title) {
        this.title = Objects.requireNonNull(title, "title must not be null");
    }

    void setLastModifiedAt(LocalDateTime lastModifiedAt) {
        this.lastModifiedAt = Objects.requireNonNull(lastModifiedAt, "lastModifiedAt must not be null");
    }

    public static @NonNull ConversationMetaData createWithDefaults() {
        return new ConversationMetaData(UUID.randomUUID(), LocalDateTime.now(), LocalDateTime.now(), DEFAULT_NEW_CONVERSATION_NAME);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof ConversationMetaData that)) return false;
        return Objects.equals(this.uuid, that.uuid);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(uuid);
    }

    @Override
    public String toString() {
        return "ConversationMetaData[" +
                "uuid=" + uuid + ", " +
                "createdAt=" + createdAt + ", " +
                "lastModifiedAt=" + lastModifiedAt + ", " +
                "title=" + title + ']';
    }

}
