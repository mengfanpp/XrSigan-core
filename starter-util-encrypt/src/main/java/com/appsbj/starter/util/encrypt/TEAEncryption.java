package com.appsbj.starter.util.encrypt;

import java.io.PrintStream;
import java.io.UnsupportedEncodingException;

/**
 * Encryption class implementing TEA (Tiny Encryption Algorithm). This version
 * runs in CBC mode, little-endian 32-bit word conversion of Strings to 8859_1
 * bytes. IV for CBC is the current time in seconds since the start of the
 * epoch, duplicated. The TEA homepage is http://vader.brad.ac.uk/tea/tea.shtml.
 * 
 * Acronyms: IV = initial value CBC = Cipher Block Chaining TEA is a block
 * cipher, in that it encrypts 8 bytes at a time. Block ciphers operate in
 * different modes. Electronic Code Block (ECB) just encrypts plaintext a chunk
 * at a time. This leaves initial structure of text intact, providing potential
 * hints to a hacker. CBC is a "feedback" mode, where the plaintext is combined
 * with the previous ciphertext before encrypting. An initial value is needed to
 * start off this process.
 * 
 * <p>
 * Char-byte encodings must allow string termination with ASCII nulls (zero
 * byte). 8859_1 does, others may not.
 * 
 * @author Peng Zhao
 * Created: Wed Jun 30 11:23:37 1999
 */
public class TEAEncryption implements EncryptionIF {
	private static final String defaultEncoding = "8859_1";
	private static final int[] defaultKey = { 0x9a7b832e, 0x08fc263c,
			0x319edc56, 0x85c6fe72 };
	private static boolean debug = false;

	private String encoding = defaultEncoding;
	private int[] key = defaultKey;

	// /////////////////////////////////////////////////////////////////////
	//
	// Static methods.
	//
	// /////////////////////////////////////////////////////////////////////

	/**
	 * Encrypt the data in the value buffer v using the key value k. The data in
	 * v must begin at v[2], the first two slots are used for IV. v must have an
	 * even length, k must have length 4. The encrypted data takes up all of v
	 * upon return.
	 */
	static public void code(int[] v, int[] k) throws IllegalArgumentException {
		if (v == null || v.length % 2 != 0) {
			throw new IllegalArgumentException(
					"Data array must be non-null, have an even length.");
		}
		if (k == null || k.length != 4) {
			throw new IllegalArgumentException(
					"Key array must be non-null, length 4.");
		}

		int[] feedback = new int[2];

		feedback[0] = feedback[1] = v[0] = v[1] = (int) (System
				.currentTimeMillis() / 1000);

		for (int vi = 2; vi < v.length; vi += 2) {
			int y = v[vi] ^ feedback[0], z = v[vi + 1] ^ feedback[1], sum = 0, delta = 0x9e3779b9, n = 32;

			while (n-- > 0) {
				sum += delta;
				y += ((z << 4) + k[0]) ^ (z + sum) ^ ((z >>> 5) + k[1]);
				z += ((y << 4) + k[2]) ^ (y + sum) ^ ((y >>> 5) + k[3]);
			}
			feedback[0] = v[vi] = y;
			feedback[1] = v[vi + 1] = z;
		}
	}

	/**
	 * Decrypt the data in the value buffer v using the key value k. v must have
	 * an even length, k must have length 4. The decrypted data starts at v[2]
	 * upon return.
	 */
	static public void decode(int[] v, int[] k) throws IllegalArgumentException {
		if (v == null || v.length % 2 != 0) {
			throw new IllegalArgumentException(
					"Data array must be non-null, have an even length.");
		}
		if (k == null || k.length != 4) {
			throw new IllegalArgumentException(
					"Key array must be non-null, length 4.");
		}

		int[] feedback = new int[2];

		feedback[0] = v[0];
		feedback[1] = v[1];

		for (int vi = 2; vi < v.length; vi += 2) {
			int y = v[vi], z = v[vi + 1], delta = 0x9e3779b9, sum = delta << 5, n = 32;

			while (n-- > 0) {
				z -= ((y << 4) + k[2]) ^ (y + sum) ^ ((y >>> 5) + k[3]);
				y -= ((z << 4) + k[0]) ^ (z + sum) ^ ((z >>> 5) + k[1]);
				sum -= delta;
			}
			y ^= feedback[0];
			z ^= feedback[1];
			feedback[0] = v[vi];
			feedback[1] = v[vi + 1];
			v[vi] = y;
			v[vi + 1] = z;
		}
	}

	/**
	 * Translate a String into an int array using the given char-byte encoding
	 * to convert characters to bytes, then grouping, shifting, and oring bytes
	 * to create ints.
	 */
	public static int[] toIntArrayFromString(String message, String encoding)
			throws UnsupportedEncodingException, IllegalArgumentException {
		if (message == null || encoding == null) {
			throw new IllegalArgumentException(
					"Message and encoding may not be null.");
		}

		byte[] b = message.getBytes(encoding);

		// (b.length & ~7) + 8 --> round up to nearest multiple of 8
		// divide by 4 since 4 bytes fit in an int
		// add 2 at the beginning for the CBC IV
		int[] v = new int[((b.length & ~7) + 8) / 4 + 2];

		v[0] = v[1] = 0x20202020;
		v[v.length - 1] = v[v.length - 2] = 0; // Pad with zero if these don't
												// get set.

		// Translate message in 4-byte chunks, little-endian order.
		int vi, bi;
		for (vi = 2, bi = 0; bi + 3 < b.length; vi++, bi += 4) {
			v[vi] = (b[bi + 3] << 24) | (b[bi + 2] << 16 & 0xff0000)
					| (b[bi + 1] << 8 & 0xff00) | (b[bi + 0] & 0xff);
		}

		// Translate trailing 0-3 bytes, little-endian order.
		/*
		 * int shift = 0; while ( bi < b.length ) { v[vi] |= b[bi] << shift;
		 * shift += 8; bi++; }
		 */
		// chars with a 1 in the 8th bit, when assigned to an int, have
		// this bit sign-extended. The code below masks away any 1's caused
		// by this side-effect.
		if (bi < b.length) {
			v[vi] |= b[bi++];
			v[vi] &= 0xff;
		}
		if (bi < b.length) {
			v[vi] |= b[bi++] << 8;
			v[vi] &= 0xffff;
		}
		if (bi < b.length) {
			v[vi] |= b[bi] << 16;
			v[vi] &= 0xffffff;
		}

		return v;
	}

	/**
	 * Translate an int array back into a String by converting the ints into
	 * bytes by shifting and masking, then converting the bytes into character
	 * Strings using the given char-byte encoding.
	 */
	public static String toStringFromIntArray(int[] v, String encoding)
			throws UnsupportedEncodingException {
		if (v == null || encoding == null) {
			throw new IllegalArgumentException(
					"Data buffer and encoding may not be null.");
		}
		byte[] b = new byte[(v.length - 2) * 4];

		// Translate ints into bytes, little-endian order.
		for (int vi = 2, bi = 0; vi < v.length; vi++, bi += 4) {
			int i = v[vi];
			b[bi + 0] = (byte) (i & 0xff);
			i >>>= 8;
			b[bi + 1] = (byte) (i & 0xff);
			i >>>= 8;
			b[bi + 2] = (byte) (i & 0xff);
			i >>>= 8;
			b[bi + 3] = (byte) (i & 0xff);
		}

		// Pick up terminating null for length of real data.
		int bi;
		for (bi = b.length - 8; bi < b.length && b[bi] != 0; bi++)
			;

		return new String(b, 0, bi, encoding);
	}

	/**
	 * Translate an int array into a hex string.
	 */
	public static String toHexStringFromIntArray(int[] v) {
		if (v == null) {
			throw new IllegalArgumentException("Data buffer may not be null.");
		}

		StringBuffer buf = new StringBuffer(v.length * 4 * 2);

		for (int vi = 0; vi < v.length; vi++) {
			int i = v[vi];
			byte b8, b7, b6, b5, b4, b3, b2, b1;
			b8 = (byte) (i & 0xf);
			i >>>= 4;
			b7 = (byte) (i & 0xf);
			i >>>= 4;
			b6 = (byte) (i & 0xf);
			i >>>= 4;
			b5 = (byte) (i & 0xf);
			i >>>= 4;
			b4 = (byte) (i & 0xf);
			i >>>= 4;
			b3 = (byte) (i & 0xf);
			i >>>= 4;
			b2 = (byte) (i & 0xf);
			i >>>= 4;
			b1 = (byte) (i & 0xf);

			buf.append(Character.forDigit(b1, 16));
			buf.append(Character.forDigit(b2, 16));
			buf.append(Character.forDigit(b3, 16));
			buf.append(Character.forDigit(b4, 16));
			buf.append(Character.forDigit(b5, 16));
			buf.append(Character.forDigit(b6, 16));
			buf.append(Character.forDigit(b7, 16));
			buf.append(Character.forDigit(b8, 16));
		}

		return buf.toString();
	}

	/**
	 * Translate a hex string into an int array.
	 */
	public static int[] toIntArrayFromHexString(String hex)
			throws IllegalArgumentException {
		if (hex == null) {
			throw new IllegalArgumentException("Hex string may not be null.");
		}

		char[] c = hex.toCharArray();
		if (c.length % 8 != 0) {
			throw new IllegalArgumentException(
					"Hex string must have length a multiple of 8 to convert to int.");
		}
		int[] v = new int[c.length / 8];

		for (int vi = 0; vi < v.length; vi++) {
			v[vi] = 0;

			for (int ci = vi * 8; ci < (vi + 1) * 8; ci++) {
				int i = Character.digit(c[ci], 16);

				v[vi] = (v[vi] << 4) | i;
			}
		}

		return v;
	}

	/**
	 * Encrypt implementation as static method with default char-byte conversion
	 * and key.
	 */
	public static String encryptStatic(String message)
			throws EncryptionException {
		String sysKey = System.getProperty("encryption.key");

		if (sysKey == null || sysKey.length() == 0)
			return encryptStatic(message, defaultKey, defaultEncoding);
		else
			return encryptStatic(message, toIntArrayFromHexString(sysKey),
					defaultEncoding);
	}

	/**
	 * Decrypt implementation as static method with default char-byte conversion
	 * and key.
	 */
	public static String decryptStatic(String message)
			throws EncryptionException {
		String sysKey = System.getProperty("encryption.key");

		if (sysKey == null || sysKey.length() == 0)
			return decryptStatic(message, defaultKey, defaultEncoding);
		else
			return decryptStatic(message, toIntArrayFromHexString(sysKey),
					defaultEncoding);
	}

	/**
	 * Encrypt implementation as static method using given key and encoding.
	 */
	public static String encryptStatic(String message, int[] key,
			String encoding) throws EncryptionException {
		try {

			if (debug)
				System.out.println("Encrypt: [" + message + "]");

			int[] v = toIntArrayFromString(message, encoding);

			if (debug) {
				System.out.println("Before coding:");
				printIntArray(System.out, v);
			}

			code(v, key);

			if (debug) {
				System.out.println("After coding:");
				printIntArray(System.out, v);
			}

			String encrypted = toHexStringFromIntArray(v);

			if (debug)
				System.out.println("Encrypted: [" + encrypted + "]");

			return encrypted;
		} catch (Exception e) {
			throw new EncryptionException("TEA encryption error " + e);
		}
	}

	/**
	 * Decrypt implementation with default char-byte conversion and key value.
	 */
	public static String decryptStatic(String message, int[] key,
			String encoding) throws EncryptionException {
		try {

			if (debug)
				System.out.println("Decrypt: [" + message + "]");

			int[] v = toIntArrayFromHexString(message);

			if (debug) {
				System.out.println("Before decoding:");
				printIntArray(System.out, v);
			}

			decode(v, key);

			if (debug) {
				System.out.println("After decoding:");
				printIntArray(System.out, v);
			}

			String decrypted = toStringFromIntArray(v, encoding);

			if (debug)
				System.out.println("Decrypted: [" + decrypted + "]");

			return decrypted;

		} catch (Exception e) {
			throw new EncryptionException("TEA decryption error " + e);
		}
	}

	/**
	 * Print out contents of int array for debug purposes.
	 */
	public static void printIntArray(PrintStream out, int[] v) {
		int vi;
		for (vi = 0; vi + 3 < v.length; vi += 4) {
			out.println(NumberCodec.toHexString(v[vi + 0]) + " , "
					+ NumberCodec.toHexString(v[vi + 1]) + " , "
					+ NumberCodec.toHexString(v[vi + 2]) + " , "
					+ NumberCodec.toHexString(v[vi + 3]));
		}

		for (; vi < v.length - 1; vi++) {
			out.print(NumberCodec.toHexString(v[vi]) + " , ");
		}

		if (vi < v.length)
			out.println(NumberCodec.toHexString(v[vi]));
	}

	/**
	 * Test encryption/decryption.
	 */
	public static void main(String[] args) {
		if (args.length != 1) {
			System.out
					.println("Usage: java TEAEncryption <string to test with>");
			System.exit(1);
		}

		debug = true;

		try {
			decryptStatic(encryptStatic(args[0]));
		} catch (Exception e) {
			e.printStackTrace(System.out);
		}
	}

	// /////////////////////////////////////////////////////////////////////
	//
	// Instance methods.
	//
	// /////////////////////////////////////////////////////////////////////

	/**
	 * Set the encoding used to convert Strings to bytes.
	 */
	public void setEncoding(String newEncoding) throws IllegalArgumentException {
		if (newEncoding == null)
			throw new IllegalArgumentException("Encoding may not be null.");

		encoding = newEncoding;
	}

	/**
	 * Get the encoding used to convert Strings to bytes.
	 */
	public String getEncoding() {
		return encoding;
	}

	/**
	 * Set the key used to encrypt data.
	 */
	public void setKey(int[] newKey) throws EncryptionException {
		if (newKey == null || newKey.length != 4)
			throw new EncryptionException("Key must be non-null and length 4.");

		key = newKey;
	}

	/**
	 * Default EncryptionIF implementation with default char-byte conversion and
	 * key.
	 */
	public String encrypt(String message) throws EncryptionException {
		return encryptStatic(message, key, encoding);
	}

	/**
	 * Default EncryptionIF implementation with default char-byte conversion and
	 * key.
	 */
	public String decrypt(String message) throws EncryptionException {
		return decryptStatic(message, key, encoding);
	}
}
