package br.com.rss.docgenerator.core.exception;

public class DocumentGenerationException extends BusinessException {

    public DocumentGenerationException(String message, Throwable cause) {
        super(message, cause);
    }

    public DocumentGenerationException(String message) {
        super(message);
    }
}
