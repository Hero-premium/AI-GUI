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

    private @NotNull Conversation newConversation(String dataBaseName) {
        currentConversation = new Conversation(ConversationMetaData.createWithDefaults(), dataBaseName, Conversation.DEFAULT_SYSTEM_PROMPT);
        putInMaps(currentConversation);
        conversationsDiskManager.newConversation(currentConversation.metaData);
        return currentConversation;
    }

    public boolean conversationExists(UUID uuid) {
        Objects.requireNonNull(uuid, "uuid must not be null");
        return conversationMetadata.containsKey(uuid);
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

    /**
     * @return an unmodifiable list of the conversations metadata,
     * those metadata are the same as in the database and are ordered by the last modifed date
     */
    public List<ConversationMetaData> getConversationMetadata() {
        return conversationMetadata.values().stream()
                .sorted(Comparator.comparing(ConversationMetaData::getLastModifiedAt).reversed())
                .toList();
    }

    /**
     * renames a conversation in metadata and database
     *
     * @param conversationUuid the id of the conversation to change name of
     * @param newTitle         the new title to set
     * @throws NullPointerException   if newTitle was null
     * @throws NoSuchElementException if this uuid does not exist.
     */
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

    /**
     * this handles the Ais memory per chat and handles queuing too,
     * also updates the conversation last edited and title if this conversation was new
     *
     * @param messages    a list of the new messages, list in case of multiple tool usage
     * @param ai          the current AI
     * @param outConsumer what to do with the generate response, supports streaming
     */
    public void chat(@NotNull List<Message> messages, @NotNull LocalAi ai, Consumer<Requests.RequestOut> outConsumer) {
        Objects.requireNonNull(messages, "messages must not be null");
        Objects.requireNonNull(ai, "ai must not be null");
        Objects.requireNonNull(outConsumer, "outConsumer must not be null");
        Conversation conversation = currentConversation;
        if (conversation.isNew()) {
            Message message = messages.getLast();
            if (message.role() == Role.USER) {
                // todo make AI powered
                renameConversation(conversation.metaData.uuid, message.content());
            }
        }
        updateLastModified(conversation);
        conversation.chat(messages, ai, outConsumer);
    }

    private void updateLastModified(@NonNull Conversation conversation) {
        LocalDateTime now = LocalDateTime.now();
        ConversationMetaData metaData = conversation.metaData;
        metaData.setLastModifiedAt(now);
        conversationsDiskManager.updateLastModified(conversation.metaData.uuid, now);
    }

    /**
     * this handles the Ais memory per chat and handles queuing too,
     * also updates the conversation last edited and title if this conversation was new
     *
     * @param message     the message to send to the AI
     * @param ai          the current AI
     * @param outConsumer what to do with the generate response, supports streaming
     */
    public void chat(Message message, LocalAi ai, Consumer<Requests.RequestOut> outConsumer) {
        chat(List.of(message), ai, outConsumer);
    }

    /**
     * deletes the conversation from the database, cache, and metadata list.
     *
     * @param conversationUuid the conversation uuid
     * @throws NoSuchElementException if this uuid does not exist.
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
