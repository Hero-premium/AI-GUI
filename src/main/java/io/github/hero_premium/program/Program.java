package io.github.hero_premium.program;

import io.github.hero_premium.Requests.Message;
import io.github.hero_premium.Requests.RequestOut;
import io.github.hero_premium.Role;
import io.github.hero_premium.clients.Client;
import io.github.hero_premium.commands.CommandsRegistry;
import io.github.hero_premium.localais.LocalAi;
import io.github.hero_premium.localais.LocalAiRegistry;
import io.github.hero_premium.localais.LocalAiStorer;
import io.github.hero_premium.program.conversations.Conversation;
import io.github.hero_premium.program.conversations.ConversationMetaData;
import io.github.hero_premium.program.conversations.ConversationsManager;
import io.github.hero_premium.program.sqlite.Constants;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class Program {


    private static final Logger LOGGER = LoggerFactory.getLogger(Program.class);
    public static final String DEFAULT_MODEL = "qwen3:4b";
    @NotNull
    private final ConversationsManager conversationsManager;
    @NotNull
    private final ToolHandler toolHandler = new ToolHandler();
    @NotNull
    private final ThinkingDisplayHandler thinkingDisplayHandler = new ThinkingDisplayHandler();
    @NotNull
    private final Client client;
    private volatile LocalAi ai;

    public Program(@NotNull Client client) {
        LocalAi varAi = getDefaultModel();
        this(client, varAi);
    }

    public Program(Client client, String aiName) {
        LocalAiStorer localAiStorer = LocalAiRegistry.AIS.get(aiName);
        this(client, localAiStorer != null && localAiStorer.isAvailable() ? localAiStorer.localAi() : null);
    }

    Program(@NotNull Client client, @Nullable LocalAi ai) {
        this(client, ai, Constants.DEFAULT_URL);
    }

    public Program(@NotNull Client client, @Nullable LocalAi ai, @NotNull String sqlUrl) {
        this(client, ai, sqlUrl, false);
    }

    Program(@NotNull Client client, @Nullable LocalAi ai, @NotNull String sqlUrl, boolean createNewConvoOnLaunch) {
        Objects.requireNonNull(client, "client must not be null");
        this.conversationsManager = new ConversationsManager(sqlUrl, createNewConvoOnLaunch);
        this.ai = ai;
        Client varClient = Objects.requireNonNull(client.getClient(), "client.getClient() must not return null");
        this.client = varClient;
        varClient.setProgram(this);
    }


    /**
     * to set the current AI to the given AI.
     *
     * @param aiName the name of the new AI.
     * @return true if the process succeeded, false otherwise (e.g. model is unavailable).
     * @throws NullPointerException if the passed AI name was null.
     */
    public boolean setAi(@NotNull String aiName) {
        LocalAiStorer localAiStorer = LocalAiRegistry.AIS.get(Objects.requireNonNull(aiName, "aiName must not be null"));
        if (localAiStorer == null || !localAiStorer.isAvailable()) return false;
        this.ai = localAiStorer.localAi();
        return true;
    }

    /**
     * calls the client launch method
     */
    public void launch() {
        client.launchApplication();
        if (ai == null) {
            client.displayErrorMessage("""
                    no AIs were loaded, please make sure ollama is up and have at least one installed model,\
                     then relaunch this application""");
        }
    }

    /**
     * call this to chat with the AI, it handles tools and commands and queue
     *
     * @param message the message of what to tell the AI
     */
    public void chat(String message) {
        chat(new Message(Role.USER, message));
    }

    void chat(@NotNull Message message) {
        if (ai == null) {
            client.displayErrorMessage("""
                    chat is blocked until an available model is loaded, \
                    please make sure ollama is up or install a model then try again""");
            return;
        }
        String content = message.content();
        if (content == null || content.isBlank()) return;
        if (handleCommands(content)) return;

        conversationsManager.chat(message, ai, requestOut -> chatHandler(requestOut, conversationsManager));

    }


    private void chatHandler(@NotNull RequestOut requestOut, ConversationsManager conversation) {
        thinkingDisplayHandler.display(requestOut, client);
        requestOut = toolHandler.handleTools(
                requestOut,
                conversationsManager,
                ai,
                client,
                this::chatHandler);
        if (requestOut == null) return;
        displayMessage(requestOut.message());
        if (requestOut.done()) {
            client.endLine();
            handleQueue(conversation.getCurrentConversation());
        }
    }


    private void displayMessage(@NotNull Message message) {
        String content = message.content();
        if (content == null) return;
        switch (message.role()) {
            case null -> LOGGER.warn("message role is null, content: {}", content);
            case USER -> client.displayUserMessage(content);
            case TOOL -> client.displayToolsMessage(message.tool_name(), content);
            case ASSISTANT -> client.displayAIMessage(content);
            case INFO -> client.displayInfoMessage(content);
            case ERROR -> client.displayErrorMessage(content);
            case SYSTEM -> {
                // nothing, SYSTEM is AI-facing only
            }
        }
    }

    private void handleQueue(@NonNull Conversation conversation) {
        if (conversation.isQueued() && !ai.isBusy()) {
            Message next = conversation.getNext();
            displayMessage(next);
            chat(next);
        }
    }

    private boolean handleCommands(@NotNull String request) {
        if (!request.startsWith("/")) return false;
        for (Message message : CommandsRegistry.findAndRunCommand(request, conversationsManager, client, ai)) {
            displayMessage(message);
        }
        return true;
    }

    private static @Nullable LocalAi getDefaultModel() {
        LocalAiStorer localAiStorer = LocalAiRegistry.AIS.get(DEFAULT_MODEL);
        return localAiStorer != null && localAiStorer.isAvailable() ? localAiStorer.localAi() :
                LocalAiRegistry.AIS.values()
                        .stream()
                        .filter(LocalAiStorer::isAvailable)
                        .map(LocalAiStorer::localAi)
                        .findFirst()
                        .orElse(null);
    }


    public Map<String, LocalAiStorer> getAllAis() {
        return LocalAiRegistry.AIS;
    }

    /**
     *
     * @return an ordered list (by the last modified date) of every conversation metadata
     */
    public List<ConversationMetaData> getConversations() {
        return conversationsManager.getConversationMetadata();
    }

    /**
     * sets the current conversation to the one corresponding to this UUID
     * <p>
     * it's recommended to call {@link #loadMessages()} after this
     *
     * @param uuid the uuid of the conversation
     */
    public void setCurrentConversation(UUID uuid) {
        conversationsManager.setCurrentConversation(uuid);
    }

    /**
     *
     * @return the metadata of the current conversation
     */
    public ConversationMetaData getCurrentConversation() {
        return conversationsManager.getCurrentConversation().metaData;
    }

    /**
     * starts a new conversation, selects it, then returns its metadata
     * <p>
     * it's recommended to call {@link #loadMessages()} after this
     *
     * @return the metadata of the newly created conversation
     */
    public ConversationMetaData newConversation() {
        return conversationsManager.newConversation().metaData;
    }

    /**
     * deleted the conversation, its metadata, messages, and everything about it from the memoey and database
     *
     * @param uuid the uuid of the conversation to delete
     */
    public void deleteConversation(UUID uuid) {
        conversationsManager.deleteConversation(uuid);
    }

    /**
     * changes the title of a conversation to the given title, in memory and database
     *
     * @param uuid    the uuid of the conversation who'll change the title
     * @param newName the new title
     */
    public void renameConversation(UUID uuid, String newName) {
        conversationsManager.renameConversation(uuid, newName);
    }

    /**
     *
     * @param uuid the uuid of the conversation being looked for
     * @return true if a conversation with this uuid exists, else false
     */
    public boolean conversationExists(UUID uuid) {
        return conversationsManager.conversationExists(uuid);
    }

    /**
     *
     * @return the currently selected model, null if non is selected
     */
    public String getSelectedModel() {
        return ai == null ? null : ai.modelName;
    }

    /**
     * interrupts the AI if it's thinking
     *
     * @see LocalAi#interrupt()
     */
    public void interruptAI() {
        if (ai != null) ai.interrupt();
    }

    /**
     *
     * @return true if the AI is busy generating a reply, else false
     * @see LocalAi#isBusy()
     */
    public boolean aiIsBusy() {
        return ai != null && ai.isBusy();
    }

    /**
     * goes throw the message history and asks the client to display them
     * non-user-facing messages are skipped and assistant messages gets an {@code endline} command immediately
     */
    public void loadMessages() {
        conversationsManager.getCurrentConversation()
                .getMessagesHistory()
                .stream()
                .filter(message -> message.role() != Role.SYSTEM)
                .filter(message -> {
                    String content = message.content();
                    return !(content == null || content.isBlank());
                })
                .forEach(message -> {
                    displayMessage(message);
                    if (message.role() == Role.ASSISTANT) client.endLine();
                });
    }
}