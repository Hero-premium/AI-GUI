package io.github.hero_premium.program.conversations;

import io.github.hero_premium.Requests;
import io.github.hero_premium.Role;
import io.github.hero_premium.localais.LocalAi;
import io.github.hero_premium.program.sqlite.Constants;
import org.junit.jupiter.api.Test;

import java.net.http.HttpRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConversationsManagerTest {

    private static ConversationsManager conversationManager() {
        ConversationsManager conversationsManager = new ConversationsManager(Constants.TO_MEMORY_URL);
        conversationsManager.newConversation();
        return conversationsManager;
    }

    private static class FakeAi extends LocalAi {

        private final List<Requests.RequestOut> toSay;

        protected FakeAi(List<String> toSay) {
            super("fake ai boi");
            this.toSay = toSay.stream()
                    .map(message -> new Requests.RequestOut(
                            modelName,
                            "",
                            new Requests.Message(Role.ASSISTANT, message),
                            true,
                            "testy",
                            0,
                            0,
                            0,
                            0,
                            0,
                            0,
                            0
                    ))
                    .toList();
        }

        @Override
        public void sendRequest(HttpRequest request, Consumer<Requests.RequestOut> responseConsumer) {
            toSay.forEach(responseConsumer);
        }
    }

    public static Requests.Message userMessage() {
        return new Requests.Message(Role.USER, "hi");
    }

    @Test
    void normalChat() {
        ConversationsManager conversationsManager = conversationManager();
        FakeAi fakeAi = new FakeAi(List.of("fake ai boi"));
        List<Requests.RequestOut> replies = new ArrayList<>();
        conversationsManager.chat(userMessage(), fakeAi, replies::add);
        assertEquals("fake ai boi", replies.getFirst().message().content());
    }

    @Test
    void conversationRename() {
        ConversationsManager conversationsManager = conversationManager();
        String title = conversationsManager.getCurrentConversation().metaData.getTitle();
        assertEquals(ConversationMetaData.DEFAULT_NEW_CONVERSATION_NAME, title);
        conversationsManager.chat(userMessage(), new FakeAi(List.of("doesn't matter")), _ -> {
        });
        title = conversationsManager.getCurrentConversation().metaData.getTitle();
        assertEquals("hi", title); // hi is the message the user sent (userMessage())
    }

    @Test
    void doesntRenameLater() {
        ConversationsManager conversationsManager = conversationManager();
        String title = conversationsManager.getCurrentConversation().metaData.getTitle();
        assertEquals(ConversationMetaData.DEFAULT_NEW_CONVERSATION_NAME, title);
        conversationsManager.chat(userMessage(), new FakeAi(List.of("doesn't matter")), _ -> {
        });
        title = conversationsManager.getCurrentConversation().metaData.getTitle();
        assertEquals("hi", title);
        conversationsManager.chat(new Requests.Message(Role.USER, "please don't rename"), new FakeAi(List.of("doesn't matter")), _ -> {
        });
        title = conversationsManager.getCurrentConversation().metaData.getTitle();
        assertEquals("hi", title); // hi is the message the user sent (userMessage())
    }

    @Test
    void renamesInDataBaseAsWell() {
        ConversationsManager conversationsManager = conversationManager();
        String title = conversationsManager.getCurrentConversation().metaData.getTitle();
        assertEquals(ConversationMetaData.DEFAULT_NEW_CONVERSATION_NAME, title);
        UUID currentConvoUUID = conversationsManager.getCurrentConversation().metaData.uuid;
        conversationsManager.renameConversation(currentConvoUUID, "new name goes here");
        title = conversationsManager.getCurrentConversation().metaData.getTitle();
        assertEquals("new name goes here", title);
        conversationsManager = conversationManager(); // a new manager will have a diff internal map but the same database
        conversationsManager.setCurrentConversation(currentConvoUUID);
        title = conversationsManager.getCurrentConversation().metaData.getTitle();
        assertEquals("new name goes here", title);
    }

    @Test
    void conversationSwitching() {
        ConversationsManager conversationsManager = conversationManager();
        conversationsManager.chat(userMessage(), new FakeAi(List.of("conversation 1")), _ -> {
        });
        Conversation currentConversation = conversationsManager.getCurrentConversation();
        assertEquals("conversation 1", currentConversation.getMessagesHistory().get(2).content());
        Conversation theNewConversation = conversationsManager.newConversation();
        conversationsManager.chat(userMessage(), new FakeAi(List.of("conversation 2")), _ -> {
        });
        assertEquals("conversation 2", theNewConversation.getMessagesHistory().get(2).content());
        conversationsManager.setCurrentConversation(currentConversation.metaData.uuid);
        assertEquals("conversation 1", currentConversation.getMessagesHistory().get(2).content());
        conversationsManager.setCurrentConversation(theNewConversation.metaData.uuid);
        assertEquals("conversation 2", theNewConversation.getMessagesHistory().get(2).content());
    }

    @Test
    void deletion() {
        ConversationsManager conversationsManager = conversationManager();
        Conversation conversation = conversationsManager.getCurrentConversation();
        conversationsManager.newConversation();
        conversationsManager.deleteConversation(conversation.metaData.uuid);
        assertTrue(conversationsManager.getConversationMetadata()
                .stream()
                .map(conversationMetaData -> conversationMetaData.uuid)
                .noneMatch(uuid -> uuid.equals(conversation.metaData.uuid))
        );
    }

    @Test
    void deletedFromDbAsWell() {
        ConversationsManager conversationsManager = conversationManager();
        Conversation conversation = conversationsManager.getCurrentConversation();
        conversationsManager.newConversation();
        conversationsManager.deleteConversation(conversation.metaData.uuid);
        assertTrue(conversationsManager.getConversationMetadata()
                .stream()
                .map(conversationMetaData -> conversationMetaData.uuid)
                .noneMatch(uuid -> uuid.equals(conversation.metaData.uuid))
        );
        conversationsManager = conversationManager();
        assertTrue(conversationsManager.getConversationMetadata()
                .stream()
                .map(conversationMetaData -> conversationMetaData.uuid)
                .noneMatch(uuid -> uuid.equals(conversation.metaData.uuid))
        );
    }
}