package com.appsbj.starter.util.xml;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.ByteArrayOutputStream;
import java.io.StringReader;
import java.io.UnsupportedEncodingException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 *  用来进行 对象 和 xml  的互转
 *
 *  @author: mengfd
 *
 *  @date: 2025/5/29 14:02
 */
public class JaxbUtils {
    private static final Map<Class<?>, JAXBContext> CONTEXT_CACHE = new ConcurrentHashMap<>();

    //初始容量为8K，当写入的数据超过当前容量时，ByteArrayOutputStream 会自动按一定策略扩容（通常是翻倍）。
    private static final ThreadLocal<ByteArrayOutputStream> MARSHAL_BUFFER =
            ThreadLocal.withInitial(() -> new ByteArrayOutputStream(8192));

    private static JAXBContext getContext(Class<?> clazz) {
        return CONTEXT_CACHE.computeIfAbsent(clazz, c -> {
            try {
                return JAXBContext.newInstance(c);
            } catch (JAXBException e) {
                throw new IllegalStateException("JAXBContext init failed", e);
            }
        });
    }

    /**
     * 将对象转成xml字符串
     *
     * 示例：
     * String s = JaxbUtils.marshal(resService);
     *
     * @param obj
     * @return xml 字符串
     * @throws JAXBException
     */
    public static String marshal(Object obj) throws JAXBException {
        JAXBContext context = getContext(obj.getClass());
        Marshaller marshaller = context.createMarshaller();
        ByteArrayOutputStream baos = MARSHAL_BUFFER.get();
        baos.reset();
        try {
            marshaller.marshal(obj, new StreamResult(baos));
            return baos.toString("UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        } finally {
            marshaller.setEventHandler(null);
            baos.reset();
        }
    }

    /**
     * 将 xml 字符串 转成对象
     *
     * 示例:
     * Service reqService = JaxbUtils.unmarshal(reqStr, Service.class);
     *
     * @param xml
     * @param clazz
     * @return 对象
     * @param <T>
     * @throws JAXBException
     */
    public static <T> T unmarshal(String xml, Class<T> clazz) throws JAXBException {
        JAXBContext context = getContext(clazz);
        Unmarshaller unmarshaller = context.createUnmarshaller();
        try (StringReader reader = new StringReader(xml)) {
            return (T) unmarshaller.unmarshal(new StreamSource(reader), clazz).getValue();
        }
    }
}
