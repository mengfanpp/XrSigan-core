package com.appsbj.starter.util.encrypt;

/**
 * EncryptionIF.java
 * 
 * Interface for all the cryptOr's (PGPCryptor, RSACryptor)
 * 
 * Created: Wed Jun 30 11:23:37 1999
 * 
 * @author Peng Zhao
 */

public interface EncryptionIF {

	public String encrypt(String message) throws EncryptionException;

	public String decrypt(String message) throws EncryptionException;

	/**
	 * Set the key to use for encryption and decryption. Throws an exception on
	 * invalid key or if setting the key is not supported through this
	 * interface.
	 */
	public void setKey(int[] newKey) throws EncryptionException;

} // EncryptionIF
