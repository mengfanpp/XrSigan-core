package com.appsbj.starter.util.redis;

/**
 * Redis 对象序列化工具。
 * <p>
 * Java {@code ObjectInputStream} 反序列化存在 gadget RCE 风险，已禁用。
 * 请改用 Redis 字符串 / Hash / JSON 等安全存储方式。
 */
public final class SerializeUtil {

    private SerializeUtil() {
    }

    public static byte[] serialize(Object obj) {
        throw new UnsupportedOperationException(
                "Java Object serialization is disabled for security; use Redis string/hash APIs or JSON");
    }

    public static Object unSerialize(byte[] bytes) {
        throw new UnsupportedOperationException(
                "Java Object deserialization is disabled for security; use Redis string/hash APIs or JSON");
    }
}
