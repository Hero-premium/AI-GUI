package io.github.hero_premium.localais;

import io.github.hero_premium.Requests;
import io.github.hero_premium.Requests.RequestOut;
import io.github.hero_premium.Role;
import io.github.hero_premium.util.Util;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * the class every AI configuration is meant to extend, provides methods for networking.
 */
public class LocalAi {

    private static final Logger LOGGER = LoggerFactory.getLogger(LocalAi.class);
    private static final String AI_API_URL = "http://localhost:11434/api/chat";

    /**
     * the name of the model, each model have a unique name ollama receives.
     * each model is an object
     */
    public final String modelName;

    private volatile transient boolean interrupted = false;
    private final transient AtomicReference<InputStreamReader> inputStreamReader = new AtomicReference<>();
    private final transient AtomicBoolean isBusy = new AtomicBoolean(false);

    protected LocalAi(String modelName) {
        this.modelName = Objects.requireNonNull(modelName, "modelName must not be null");
    }

    protected void sendRequest(HttpRequest request, Consumer<RequestOut> responseConsumer) {
        ensureIsNotBusy();
        try (var varStreamReader = createInputStreamReader(request);
             BufferedReader reader = new BufferedReader(varStreamReader)
        ) {
            inputStreamReader.set(varStreamReader);
            readLines(responseConsumer, reader);
        } catch (ConnectException e) {
            LOGGER.error("connection failed: ", e);
            responseConsumer.accept(ollamaDownMessage());
        } catch (IOException e) {
            LOGGER.error("IO error: ", e);
            responseConsumer.accept(genericFailureMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.error("Interrupted: ", e);
            responseConsumer.accept(genericFailureMessage());
        } finally {
            inputStreamReader.set(null);
            isBusy.set(false);
            interrupted = false;
        }
    }

    private void ensureIsNotBusy() {
        // if the model is already thinking isBusy would be true and the check will fail therefor throw
        if (!isBusy.compareAndSet(false, true))
            throw new IllegalStateException("cannot accept more than one request at a time");
    }

    private @NonNull RequestOut genericFailureMessage() {
        return RequestOut.failureDefaultsIn(modelName, "something went wrong while generating this response");
    }

    private void readLines(@NonNull Consumer<RequestOut> responseConsumer, @NonNull BufferedReader reader) {
        RequestOut requestOut;
        do {
            if (interrupted) {
                responseConsumer.accept(thisResponseWasInterrupted());
                break;
            }
            try {
                requestOut = Util.gson.fromJson(reader.readLine(), RequestOut.class);
            } catch (IOException _) {
                requestOut = null;
            }
            if (requestOut == null) {
                responseConsumer.accept(thisResponseWasInterrupted());
                break;
            }
            isBusy.set(!requestOut.done());
            responseConsumer.accept(requestOut);
        } while (!requestOut.done());
    }

    private @NonNull RequestOut thisResponseWasInterrupted() {
        return RequestOut.failureDefaultsIn(modelName, "this response was interrupted");
    }

    private @NonNull RequestOut ollamaDownMessage() {
        return RequestOut.failureDefaultsIn(modelName,
                """
                        couldn't reach ollama server,
                        please check that ollama server is up
                        (try 'ollama serve' in the cmd)"""
        );
    }

    private @NonNull
    static InputStreamReader createInputStreamReader(HttpRequest request) throws IOException, InterruptedException {
        InputStream body = Util.client.send(request, HttpResponse.BodyHandlers.ofInputStream()).body();
        return new InputStreamReader(body, StandardCharsets.UTF_8);
    }

    /**
     * sends a message to the AI, then does something with the generated requests out.
     * <p>
     * the reply may be streamed depending on the configuration.
     * <p>
     * a replay may be interrupted with {@link #interrupt()}
     *
     * @param messages the messages to send to the AI, typically the message history
     * @param out      what to do with the generated reply
     * @throws IllegalStateException    if {@code chat} was called while the AI is busy (check with {@link #isBusy()}
     * @throws IllegalArgumentException if one of the requests in has a {@code USER_FACING} role;
     *                                  like {@link Role#INFO} or {@link Role#ERROR}
     */
    public void chat(List<Requests.Message> messages, Consumer<Requests.RequestOut> out) {
        throwIfHasUserFacing(messages);
        sendRequest(buildHttpRequest(new Requests.RequestIn(modelName, messages)), out);
    }

    private static void throwIfHasUserFacing(@NonNull List<Requests.Message> messages) {
        var userFacingList = messages.stream()
                .filter(message -> message.role() == Role.INFO || message.role() == Role.ERROR)
                .toList();
        if (!userFacingList.isEmpty())
            throw new IllegalArgumentException("a user facing message must not reach the ai " + userFacingList);
    }

    /**
     *
     * @return whether the AI is busy generating a reply or not.
     */
    @Contract(pure = true)
    public boolean isBusy() {
        return isBusy.get();
    }

    /**
     * interrupts the AI if it's generating a reply immutably.
     */
    public void interrupt() {
        if (!isBusy()) throw new IllegalStateException("cannot be interrupted if the ai is not thinking");
        try {
            var varInputStream = inputStreamReader.get();
            if (varInputStream != null) varInputStream.close();
        } catch (IOException e) {
            LOGGER.error("IO error: ", e);
        } finally {
            this.interrupted = true;
        }
    }

    protected static HttpRequest buildHttpRequest(Requests.RequestIn requestIn) {
        return HttpRequest.newBuilder()
                .uri(URI.create(AI_API_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(Util.gson.toJson(requestIn)))
                .build();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || o.getClass() != this.getClass()) return false;
        LocalAi that = (LocalAi) o;
        return Objects.equals(this.modelName, that.modelName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(modelName);
    }

    @Override
    public String toString() {
        return "AI: " + modelName;
    }
}