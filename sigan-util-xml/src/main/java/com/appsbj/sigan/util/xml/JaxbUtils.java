package com.appsbj.sigan.util.xml;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import org.xml.sax.InputSource;
import org.xml.sax.XMLReader;

import javax.xml.XMLConstants;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.sax.SAXSource;
import javax.xml.transform.stream.StreamResult;
import java.io.ByteArrayOutputStream;
import java.io.StringReader;
import java.io.UnsupportedEncodingException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * JAXB 对象与 XML 互转工具。
 *
 * @author XrSigan
 * @version 2.0.0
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
            SAXParserFactory factory = SAXParserFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            XMLReader xmlReader = factory.newSAXParser().getXMLReader();
            SAXSource source = new SAXSource(xmlReader, new InputSource(reader));
            return unmarshaller.unmarshal(source, clazz).getValue();
        } catch (JAXBException e) {
            throw e;
        } catch (Exception e) {
            throw new JAXBException("XML 解析失败", e);
        }
    }
}
