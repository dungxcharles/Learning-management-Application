package com.learnclass.storage;

/**
 * Thrown when file validation or storage fails — Spec §5.3, NFR-03.
 * Carries an HTTP status hint (400 bad request / 413 payload too large / 500 storage failure).
 */
public class FileStorageException extends RuntimeException {

    private final int status;

    public FileStorageException(String message, int status) {
        this(message, status, null);
    }

    public FileStorageException(String message, int status, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    public int status() {
        return status;
    }

    public static FileStorageException badRequest(String message) {
        return new FileStorageException(message, 400);
    }

    public static FileStorageException tooLarge(String message) {
        return new FileStorageException(message, 413);
    }

    public static FileStorageException storageError(String message, Throwable cause) {
        return new FileStorageException(message, 500, cause);
    }
}
