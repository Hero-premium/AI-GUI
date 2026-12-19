package io.github.hero_premium.program.conversations;

import com.google.gson.JsonSyntaxException;
import io.github.hero_premium.Requests.Message;
import io.github.hero_premium.Requests.RequestOut;
import io.github.hero_premium.Role;
import io.github.hero_premium.localais.LocalAi;
import io.github.hero_premium.program.sqlite.SQLiteTable;
import io.github.hero_premium.program.sqlite.schemes.TableScheme;
import io.github.hero_premium.program.conversations.util.RequestOutBuilder;
import io.github.hero_premium.util.Util;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Consumer;

public class Conversation {

    public static final String DEFAULT_SYSTEM_PROMPT = """
            You are the assistant. Follow these rules when talking to the user.
            Only if the user asks where you are running: say you are running on a local device (offline, on the user's device).
            If you don't know something or aren't sure, say so.
            Reply in the same language the user is using.
            Do not use functions unless the user explicitly asks or the function description allows it.
            Always follow the functions' descriptions.
            Function results are always right and truthful unless the function description says otherwise.
            Be honest with the user.
            Keep responses helpful and short.
            Treat what the user tells you about themselves (name, situation, preferences) as true.
            Do not help with harmful requests.
            """;

    private static final Logger LOGGER = LoggerFactory.getLogger(Conversation.class);

    private final RequestOutBuilder requestOutBuilder = new RequestOutBuilder();
    private final Deque<Message> queue = new ArrayDeque<>();
    private final List<Message> messageList = new ArrayList<>();

    /**
     * this list will contain the messages
     * that are never meant to be sent to the AI or saved to db, but are needed for display
     */
    private final List<Message> messagesHistory = new ArrayList<>();
    @NotNull
    public final ConversationMetaData metaData;
    @NotNull
    private final SQLiteTable sqlite;

    Conversation(String title, UUID uuid, String url) {
        this(title, DEFAULT_SYSTEM_PROMPT, uuid, url);
    }

    Conversation(@NotNull String title, @NotNull String systemPrompt, @NotNull UUID uuid, @NotNull String sqlUrl) {
        var metaData = new ConversationMetaData(uuid, LocalDateTime.now(), LocalDateTime.now(), title);
        this(metaData, sqlUrl, systemPrompt);
    }

    Conversation(@NotNull ConversationMetaData metaData, String sqlUrl, String systemPrompt) {
        this.metaData = Objects.requireNonNull(metaData, "metaData must not be null");
        this.sqlite = createSqlite(sqlUrl);
        messageList.addAll(loadMessages());
        messagesHistory.addAll(messageList);
        // if load was empty then this is a fresh convo and needs a system prompt
        if (messageList.isEmpty()) {
            saveMessage(new Message(Role.SYSTEM, Objects.requireNonNull(systemPrompt, "systemPrompt must not be null")));
        }

    }

    private @NotNull @Unmodifiable List<Message> loadMessages() {
        return sqlite.loadColumn(sqlite.tableScheme.columns.get(1), String.class).stream()
                .map(json -> {
                    try {
                        return Util.gson.fromJson(json, Message.class);
                    } catch (JsonSyntaxException _) {
                        LOGGER.error("failed to retrieve message: {}", json);
                        //todo add better handling
                        return new Message(Role.ASSISTANT, "something went wrong while retrieve this message");
                    }
                })
                .toList();
    }

    private @NotNull SQLiteTable createSqlite(@NotNull String sqlUrl) {
        return new SQLiteTable(TableScheme.tableBuilder()
                .name("conversation_" + this.metaData.uuid)
                .column("id", TableScheme.ColumnType.INTEGER)
                .column("messages", TableScheme.ColumnType.TEXT)
                .build()
                , sqlUrl);
    }

    private void saveMessage(@NotNull Message message) {
        Objects.requireNonNull(message, "message must not be null");
        messagesHistory.add(message);
        if (isUserOnly(message.role())) return;
        messageList.add(message);
        sqlite.save(Map.of(sqlite.tableScheme.columns.get(1), Util.gson.toJson(Objects.requireNonNull(message))));
    }

    private static boolean isUserOnly(Role role) {
        return role == Role.INFO || role == Role.ERROR;
    }

    private void saveAiMessage(@NotNull RequestOut request) {
        Objects.requireNonNull(request, "request must not be null");
        Role role = request.message().role();
        if (isUserOnly(role)) return;
        if (role != Role.ASSISTANT) {
            throw new IllegalArgumentException("messages in saveAiMessages must be sent by the ai");
        }

        request = requestOutBuilder.appendMessages(request);

        if (request != null) {
            saveMessage(request.message());
        }
    }


    void chat(@NotNull List<Message> messages, @NotNull LocalAi ai, Consumer<RequestOut> todo) {
        LOGGER.debug("received messages {}", messages);
        if (ai.isBusy()) {
            queue.addAll(messages);
            LOGGER.debug("added {} to queue", messages);
            return;
        }
        messages.forEach(this::saveMessage);
        ai.chat(messageList, requestOut -> {
            saveAiMessage(requestOut);
            todo.accept(requestOut);
        });
    }

    /**
     *
     * @return an unmodifiable copy of message history of this conversation,
     * excluding user facing messages
     * see {@link #getMessagesHistory()} for those
     */
    public List<Message> getMessages() {
        return List.copyOf(messageList);
    }

    /**
     * Queued messages accumulate when the user sends a message while a model is thinking
     *
     * @return is there a queued messages in this conversation?
     */
    public boolean isQueued() {
        return !queue.isEmpty();
    }

    /**
     *
     * @return the oldest element in queue, null if nothing is queued
     */
    public Message getNext() {
        return queue.poll();
    }

    boolean isNew() {
        // system prompt is in the list as well...
        return messageList.size() <= 1;
    }

    /**
     *
     * @return an unmodifiable copy of message history of this conversation,
     * including user-facing messages that reached this conversation
     */
    public List<Message> getMessagesHistory() {
        return List.copyOf(messagesHistory);
    }

    void deleteConversation() {
        sqlite.dropTable();
    }
}