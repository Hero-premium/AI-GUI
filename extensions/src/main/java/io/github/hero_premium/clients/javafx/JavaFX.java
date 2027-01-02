package io.github.hero_premium.clients.javafx;

import io.github.hero_premium.clients.Client;
import io.github.hero_premium.program.loading.Extension;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;
@Extension
public class JavaFX extends Client {

    private static final Logger LOGGER = LoggerFactory.getLogger(JavaFX.class);

    private final VBox messages = new VBox(5);
    private ScrollPane scrollPane;
    private Label currentAiLabel;
    private Label currentThinkingLabel;

    public JavaFX(@NotNull Stage primaryStage) {
        scrollPane = new ScrollPane(messages);
        messages.setPadding(new Insets(10));
        scrollPane.setFitToWidth(true);
        messages.heightProperty().addListener((_, _, _)
                -> scrollPane.setVvalue(1.0));

        BorderPane root = new BorderPane();
        root.setCenter(scrollPane);
        root.setBottom(generateTextField());

        primaryStage.setScene(new Scene(root, 800, 600));
        primaryStage.setTitle("AI GUI");
        primaryStage.show();
    }

    @SuppressWarnings("unused")
    public JavaFX() {
        // NO OP so JavaFXLauncher can call the one with stage
    }

    private void addChild(String message, Pos pos) {
        HBox row = new HBox(new GuiMessage(message).getLabel());
        row.setAlignment(pos);
        Platform.runLater(() -> messages.getChildren().add(row));
    }

    @Override
    public void launchApplication() {
    }

    @Override
    public void displayUserMessage(@NotNull String message) {
        addChild(message, Pos.CENTER_LEFT);
    }

    @Override
    public void displayToolsMessage(@Nullable String toolName, @NotNull String message) {
        addChild("TOOLS: " + toolName + " " + message, Pos.CENTER_RIGHT);
    }

    @Override
    public void displayErrorMessage(@NotNull String message) {
        addChild("IMPORTANT: " + message.toUpperCase(Locale.ROOT), Pos.CENTER);
    }

    @Override
    public void displayInfoMessage(@NotNull String message) {
        displayErrorMessage(message); // I was about to make this properly, then I realized idc
    }

    @Override
    public void displayAIMessage(@NotNull String chunk) {
        Platform.runLater(() -> {
            if (currentAiLabel == null) {
                currentAiLabel = new GuiMessage("").getLabel();
                HBox row = new HBox(currentAiLabel);
                row.setAlignment(Pos.CENTER_RIGHT);
                messages.getChildren().add(row);
            }
            currentAiLabel.setText(currentAiLabel.getText() + chunk);
        });
    }

    @Override
    public void endLine(@NonNull String message) {
        Platform.runLater(() -> currentAiLabel = null);
        addChild(message, Pos.CENTER_RIGHT);
    }

    @Override
    public void displayThinking(@NonNull String message) {
        Platform.runLater(() -> {
            if (currentThinkingLabel == null) {
                currentThinkingLabel = new GuiMessage("").getLabel();
                HBox row = new HBox(currentThinkingLabel);
                row.setAlignment(Pos.CENTER_RIGHT);
                messages.getChildren().add(row);
            }
            currentThinkingLabel.setText(currentThinkingLabel.getText() + message);
        });
    }

    @Override
    public void endLineOfThinking() {
        Platform.runLater(() -> currentThinkingLabel = null);
        addChild("", Pos.CENTER_RIGHT);
    }

    private @NotNull TextField generateTextField() {
        TextField textField = new TextField();
        textField.setOnAction(_ -> {
            sendAndDisplayText(textField.getText());
            textField.clear();
        });
        textField.setPromptText("Type a message...");
        return textField;
    }

    private void sendAndDisplayText(String message) {
        if (message.isBlank()) return;
        displayUserMessage(message);
        Task<Void> task = new Task<>() {
            @Override
            protected @Nullable Void call() {
                program.chat(message);
                return null;
            }
        };
        task.setOnFailed(_ -> {
            LOGGER.error("chat failed", task.getException());
            displayErrorMessage("something went wrong while generating this message");
        });
        Thread.startVirtualThread(task);
    }

    @Override
    public Client getClient() {
        return JavaFXLauncher.launchJavaFX();
    }
}