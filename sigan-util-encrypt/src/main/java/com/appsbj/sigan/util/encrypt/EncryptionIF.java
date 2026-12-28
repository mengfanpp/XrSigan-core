package com.appsbj.sigan.util.encrypt;

/**
 * Common contract for string encryptors used by XrSigan utilities.
 */
public interface EncryptionIF {

    String encrypt(String message) throws EncryptionException;

    String decrypt(String message) throws EncryptionException;

    /**
     * Replace the working key. Implementations that do not support key
     * changes should throw {@link EncryptionException}.
     */
    void setKey(int[] newKey) throws EncryptionException;
}
