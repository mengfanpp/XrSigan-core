package com.appsbj.sigan.util.encrypt;

/**
 * Checked failure raised by encrypt/decrypt operations.
 */
public class EncryptionException extends Exception {

    public EncryptionException() {
        super();
    }

    public EncryptionException(String message) {
        super(message);
    }

    public EncryptionException(String message, Throwable cause) {
        super(message, cause);
    }
}
