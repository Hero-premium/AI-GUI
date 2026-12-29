package io.github.hero_premium.program.conversations;

import io.github.hero_premium.Requests;
import io.github.hero_premium.Requests.Message;
import io.github.hero_premium.Role;
import io.github.hero_premium.localais.LocalAi;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

public class ConversationsManager {


    @NonNull
    private volatile Conversation currentConversation;
    private final ConversationsDiskManager conversationsDiskManager;
    private final ConversationsCacheManager conversationsCacheManager;

//    public ConversationsManager(String dataBaseName) {
//        this(dataBaseName, false);
//    }

    public ConversationsManager(String dataBaseName, boolean createNewConvoOnLaunch) {
        Objects.requireNonNull(dataBaseName, "dataBaseName must not be null");
        this.conversationsDiskManager = new ConversationsDiskManager(dataBaseName);
        this.conversationsCacheManager = new ConversationsCacheManager(conversationsDiskManager.loadConversationsMetadata(), dataBaseName);
        var conversation = conversationsCacheManager.getLatestConversation();
        if (createNewConvoOnLaunch) {
            currentConversation = newConversation();
        } else {
            currentConversation = conversation == null ? newConversation() : conversation;
        }
    }


    /**
     * @return the current conversation
     */
    public @NotNull Conversation getCurrentConversation() {
        return currentConversation;
    }

    public boolean conversationExists(UUID uuid) {
        Objects.requireNonNull(uuid, "uuid must not be null");
        return conversationsCacheManager.conversationExists(uuid);
    }

    /**
     * creates a new conversations using this database, sets it as the current one, then returns it
     *
     * @return the newly created conversation
     */
    public @NotNull Conversation newConversation() {
        currentConversation = conversationsCacheManager.newConversation();
        conversationsDiskManager.newConversation(currentConversation.metaData);
        return currentConversation;
    }

    /**
     *
     * @param uuid the uuid of the new convo
     * @throws NoSuchElementException if this uuid does not exist.
     */
    public void setCurrentConversation(UUID uuid) {
        currentConversation = conversationsCacheManager.getConversation(uuid);
    }

    /**
     * @return an unmodifiable list of the conversations metadata,
     * those metadata are the same as in the database and are ordered by the last modifed date
     */
    public List<ConversationMetaData> getConversationMetadata() {
        return conversationsCacheManager.getConversationMetadata();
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
        conversationsCacheManager.getConversation(conversationUuid).metaData.setTitle(newTitle);
        conversationsDiskManager.renameConversation(conversationUuid, newTitle);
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
        conversation.chat(messages, ai, requestOut -> {
            outConsumer.accept(requestOut);
            if (requestOut.done())
                updateLastModified(conversation);
        });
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
        Conversation conversationToDel = conversationsCacheManager.getConversation(conversationUuid);
        UUID uuid = conversationToDel.metaData.uuid;
        conversationsDiskManager.deleteConversation(uuid);
        conversationsCacheManager.removeConversation(uuid);
        if (currentConversation.equals(conversationToDel)) {
            var conversation = conversationsCacheManager.getLatestConversation();
            currentConversation = conversation == null ? newConversation() : conversation;
        }
        conversationToDel.deleteConversation();

    }
}
