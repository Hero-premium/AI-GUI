package io.github.hero_premium.program.conversations;

import io.github.hero_premium.Requests;
import io.github.hero_premium.Requests.Message;
import io.github.hero_premium.Role;
import io.github.hero_premium.localais.LocalAi;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Consumer;

public class ConversationsManager {

    private final Map<UUID, ConversationMetaData> conversationMetadata;
    private final Map<UUID, Conversation> conversations = new HashMap<>();
    private volatile Conversation currentConversation;
    private final ConversationsDiskManager conversationsDiskManager;
    private final String dataBaseName;

    public ConversationsManager(String dataBaseName) {
        this.dataBaseName = Objects.requireNonNull(dataBaseName, "dataBaseName must not be null");
        this.conversationsDiskManager = new ConversationsDiskManager(dataBaseName);
        conversationMetadata = conversationsDiskManager.loadConversationsMetadata();
        currentConversation = newConversation();
    }


    /**
     * @return the current conversation
     */
    public @NotNull Conversation getCurrentConversation() {
        return currentConversation;
    }

    /**
     * starts a new conversation and returns it
     *
     * @return the new conversation created
     */
    private @NotNull Conversation newConversation(String dataBaseName) {
        currentConversation = new Conversation(ConversationMetaData.createWithDefaults(), dataBaseName, Conversation.DEFAULT_SYSTEM_PROMPT);
        putInMaps(currentConversation);
        conversationsDiskManager.newConversation(currentConversation.metaData);
        return currentConversation;
    }

    private void putInMaps(@NonNull Conversation conversation) {
        ConversationMetaData metaData = conversation.metaData;
        UUID uuid = metaData.uuid;
        conversationMetadata.put(uuid, metaData);
        conversations.put(uuid, conversation);
    }

    /**
     * creates a new conversations using this database, sets it as the current one, then returns it
     *
     * @return the newly created conversation
     */
    public @NotNull Conversation newConversation() {
        return newConversation(dataBaseName);
    }

    /**
     *
     * @param uuid the uuid of the new convo
     * @throws NoSuchElementException if this uuid does not exist.
     */
    public void setCurrentConversation(UUID uuid) {
        currentConversation = ensureConvoExists(uuid);
    }

    public Map<UUID, ConversationMetaData> getConversationMetadata() {
        return Map.copyOf(conversationMetadata);
    }

    public void renameConversation(UUID conversationUuid, String newTitle) {
        ensureConvoExists(conversationUuid).metaData.setTitle(newTitle);
        conversationsDiskManager.renameConversation(conversationUuid, newTitle);
    }

    private @NonNull Conversation ensureConvoExists(UUID conversationUuid) {
        Conversation conversation = conversations.get(conversationUuid);
        if (conversation != null) return conversation;
        var metadata = conversationMetadata.get(conversationUuid);
        if (metadata == null) throw new NoSuchElementException("the uuid " + conversationUuid + " does not exist");
        conversation = new Conversation(metadata, dataBaseName, Conversation.DEFAULT_SYSTEM_PROMPT);
        conversations.put(conversation.metaData.uuid, conversation);
        return conversation;
    }

    public void chat(@NotNull List<Message> messages, @NotNull LocalAi ai, Consumer<Requests.RequestOut> todo) {
        Objects.requireNonNull(messages, "messages must not be null");
        Objects.requireNonNull(ai, "ai must not be null");
        Objects.requireNonNull(todo, "todo must not be null");
        Conversation conversation = currentConversation;
        if (conversation.isNew()) {
            Message message = messages.getLast();
            if (message.role() == Role.USER) {
                // todo make ai powered
                renameConversation(conversation.metaData.uuid, message.content());
            }
        }
        updateLastModified(conversation);
        conversation.chat(messages, ai, todo);
    }

    private void updateLastModified(@NonNull Conversation conversation) {
        LocalDateTime now = LocalDateTime.now();
        ConversationMetaData metaData = conversation.metaData;
        metaData.setLastModifiedAt(now);
        conversationsDiskManager.updateLastModified(conversation.metaData.uuid, now);
    }

    public void chat(Message message, LocalAi ai, Consumer<Requests.RequestOut> todo) {
        chat(List.of(message), ai, todo);
    }

    /**
     * deletes the conversation from the database, cache, and metadata list.
     *
     * @param conversationUuid the conversation uuid
     */
    public void deleteConversation(UUID conversationUuid) {
        Conversation conversation = ensureConvoExists(conversationUuid);
        UUID uuid = conversation.metaData.uuid;
        conversations.remove(uuid);
        conversationMetadata.remove(uuid);
        if (currentConversation.equals(conversation)) {
            if (!conversations.isEmpty())
                currentConversation = conversations.values().iterator().next();
            else if (!conversationMetadata.isEmpty())
                currentConversation = new Conversation(conversationMetadata.values().iterator().next(), dataBaseName, Conversation.DEFAULT_SYSTEM_PROMPT);
            else
                currentConversation = newConversation();
        }
        conversation.deleteConversation();
        conversationsDiskManager.deleteConversation(uuid);
    }
}
