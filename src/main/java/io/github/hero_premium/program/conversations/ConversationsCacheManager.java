package io.github.hero_premium.program.conversations;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.*;

class ConversationsCacheManager {

    private static final int MAX_CONVERSATIONS_IN_CACHE = 10;

    private final Map<UUID, ConversationMetaData> conversationsMetadata;
    private final Map<UUID, Conversation> conversations = new HashMap<>();
    private final String dataBaseName;

    ConversationsCacheManager(Map<UUID, ConversationMetaData> conversationMetadata, String dataBaseName) {
        this.conversationsMetadata = conversationMetadata;
        this.dataBaseName = dataBaseName;
    }

    Conversation getConversation(UUID conversationUuid) {
        Conversation conversation = conversations.get(conversationUuid);
        if (conversation != null) return conversation;
        var metadata = conversationsMetadata.get(conversationUuid);
        if (metadata == null) throw new NoSuchElementException("the uuid " + conversationUuid + " does not exist");
        conversation = new Conversation(metadata, dataBaseName, Conversation.DEFAULT_SYSTEM_PROMPT);
        conversations.put(conversation.metaData.uuid, conversation);
        return conversation;
    }

    List<ConversationMetaData> getConversationMetadata() {
        return conversationsMetadata.values().stream()
                .sorted(Comparator.comparing(ConversationMetaData::getLastModifiedAt).reversed())
                .toList();
    }

    private void putInMaps(@NonNull Conversation conversation) {
        ConversationMetaData metaData = conversation.metaData;
        UUID uuid = metaData.uuid;
        conversationsMetadata.put(uuid, metaData);
        conversations.put(uuid, conversation);
    }

    Conversation newConversation() {
        var conversation = new Conversation(ConversationMetaData.createWithDefaults(), dataBaseName, Conversation.DEFAULT_SYSTEM_PROMPT);
        putInMaps(conversation);
        return conversation;
    }

    void removeConversation(UUID conversationUuid) {
        conversationsMetadata.remove(conversationUuid);
        conversations.remove(conversationUuid);
    }

    @Nullable Conversation getLatestConversation() {
        List<ConversationMetaData> conversationsSorted = getConversationMetadata();
        if (conversationsSorted.isEmpty()) return null;
        ConversationMetaData first = conversationsSorted.getFirst();
        return getConversation(first.uuid);
    }

    boolean conversationExists(UUID uuid) {
        return conversationsMetadata.containsKey(uuid);
    }

}
