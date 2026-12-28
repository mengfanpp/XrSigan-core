package com.appsbj.sigan.util.encrypt;

/**
 * 字符串加解密器的公共接口。
 *
 * @author XrSigan
 * @version 2.0.0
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
