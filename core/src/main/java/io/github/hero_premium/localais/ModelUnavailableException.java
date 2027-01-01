package io.github.hero_premium.localais;

/**
 * thrown to indicate that it was attempted to access a model whose unavailable at ollama
 */
public class ModelUnavailableException extends IllegalStateException {
    public ModelUnavailableException() {
        super();
    }

    public ModelUnavailableException(String message) {
        super(message);
    }

    public ModelUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }

    public ModelUnavailableException(Throwable cause) {
        super(cause);
    }
}