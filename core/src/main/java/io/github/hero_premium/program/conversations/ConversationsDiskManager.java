package io.github.hero_premium.program.conversations;

import io.github.hero_premium.sqlite.schemes.TableScheme;
import io.github.hero_premium.sqlite.schemes.TableScheme.Column;
import io.github.hero_premium.sqlite.schemes.TableScheme.ColumnType;
import io.github.hero_premium.sqlite.SQLiteTable;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.github.hero_premium.sqlite.schemes.TableScheme.tableBuilder;

class ConversationsDiskManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConversationsDiskManager.class);
    public static final String CONVERSATION_PREFIX = "conversation_";
    private final SQLiteTable sqliteTable;

    ConversationsDiskManager(String dataBaseName) {
        this.sqliteTable = new SQLiteTable(tableBuilder()
                .name("conversations")
                .column("uuid", ColumnType.TEXT)
                .column("createdAt", TableScheme.ColumnType.TEXT)
                .column("lastModifiedAt", ColumnType.TEXT)
                .column("title", ColumnType.TEXT)
                .build(), dataBaseName
        );
    }

    @Contract(value = " -> new", pure = true)
    @NonNull Map<UUID, ConversationMetaData> loadConversationsMetadata() {
        List<Column> columns = sqliteTable.tableScheme.columns;

        List<String> uuids = sqliteTable.loadColumn(columns.getFirst(), String.class);
        List<String> createdAts = sqliteTable.loadColumn(columns.get(1), String.class);
        List<String> lastModifiedAts = sqliteTable.loadColumn(columns.get(2), String.class);
        List<String> titles = sqliteTable.loadColumn(columns.get(3), String.class);
        return getMetadata(uuids, createdAts, lastModifiedAts, titles);
    }

    private static @NonNull Map<UUID, ConversationMetaData> getMetadata(@NonNull List<String> uuids, List<String> createdAts, List<String> lastModifiedAts, List<String> titles) {
        Map<UUID, ConversationMetaData> conversations = new HashMap<>();
        for (int i = 0; i < uuids.size(); i++) {
            UUID uuid = getUuid(uuids.get(i));
            LocalDateTime createdAt = getLocalTime(createdAts.get(i), uuid, "createdAt");
            LocalDateTime lastModifiedAt = getLocalTime(lastModifiedAts.get(i), uuid, "lastModifiedAt");
            String title = titles.get(i);
            title = title == null ? "untitled" : title;

            var metadata = new ConversationMetaData(uuid, createdAt, lastModifiedAt, title);
            conversations.put(metadata.uuid, metadata);
        }
        return conversations;
    }

    private static @NonNull LocalDateTime getLocalTime(String localTimeStr, UUID uuid, String fieldName) {
        if (localTimeStr == null) {
            LOGGER.warn("{} for {} is null", fieldName, uuid);
            return LocalDateTime.now();
        }
        try {
            return LocalDateTime.parse(localTimeStr);
        } catch (DateTimeParseException e) {
            LOGGER.warn("failed to parse {} for {}, for conversation with uuid {}", localTimeStr, fieldName, uuid, e);
            return LocalDateTime.now();
        }
    }

    private static @NonNull UUID getUuid(String uuid) {
        if (uuid == null) {
            LOGGER.warn("some uuid is null");
            return UUID.randomUUID();
        }
        if (!uuid.startsWith(CONVERSATION_PREFIX)) {
            LOGGER.warn("uuid {} doesn't start with '{}' somehow", uuid, CONVERSATION_PREFIX);
            return UUID.randomUUID();
        }
        String uuidStr = uuid.substring(CONVERSATION_PREFIX.length());
        try {
            return UUID.fromString(uuidStr);
        } catch (IllegalArgumentException e) {
            LOGGER.warn("failed to parse {}", uuidStr, e);
            return UUID.randomUUID();
        }
    }

    void newConversation(@NonNull ConversationMetaData conversationMetadata) {
        List<Column> columns = sqliteTable.tableScheme.columns;
        sqliteTable.save(Map.of(
                columns.getFirst(), "conversation_" + conversationMetadata.uuid,
                columns.get(1), LocalDateTime.now().toString(),
                columns.get(2), LocalDateTime.now().toString(),
                columns.get(3), conversationMetadata.getTitle()
        ));
    }

    void deleteConversation(@NonNull UUID uuid) {
        if (!sqliteTable.deleteRow(sqliteTable.tableScheme.columns.getFirst(), getUuidString(uuid))) {
            throw new IllegalArgumentException("failed to delete " + uuid + " maybe it doesn't exist?");
        }
    }


    void renameConversation(@NonNull UUID uuid, String newTitle) {
        Column titleColumn = sqliteTable.tableScheme.columns.get(3);
        updateRow(uuid, newTitle, titleColumn);
    }

    void updateLastModified(@NonNull UUID uuid, LocalDateTime now) {
        Column lastModifiedAt = sqliteTable.tableScheme.columns.get(2);
        updateRow(uuid, now.toString(), lastModifiedAt);
    }

    private void updateRow(UUID uuid, String newValue, Column columnToUpdate) {
        Column uuidColumn = sqliteTable.tableScheme.columns.getFirst();
        if (!sqliteTable.updateRow(Map.of(columnToUpdate, newValue), uuidColumn, getUuidString(uuid))) {
            throw new IllegalArgumentException("failed to update " + uuid + " maybe it doesn't exist?");
        }
    }

    private static @NonNull String getUuidString(@NonNull UUID uuid) {
        return CONVERSATION_PREFIX.concat(uuid.toString());
    }
}