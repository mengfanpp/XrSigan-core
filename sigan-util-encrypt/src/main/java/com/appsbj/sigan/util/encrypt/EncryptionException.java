package com.appsbj.sigan.util.encrypt;

/**
 * 加解密失败时抛出的受检异常。
 *
 * @author XrSigan
 * @version 2.0.0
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
