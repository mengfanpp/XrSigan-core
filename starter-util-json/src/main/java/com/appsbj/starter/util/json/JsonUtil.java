package com.appsbj.starter.util.json;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

/**
 * JSON工具类
 * 提供JSON相关的工具方法
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public class JsonUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(JsonUtil.class);
    
    // 默认的 JsonMapper 实例（Jackson 3，不可变、线程安全）
    private static final ObjectMapper DEFAULT_OBJECT_MAPPER = JsonMapper.shared();
    
    /**
     * 将 Map 转换为 JSON 字符串
     * 优先使用提供的 ObjectMapper，如果没有提供则使用默认的 ObjectMapper
     * 如果 ObjectMapper 转换失败，则使用手动构建的方式（简单情况）
     * 
     * @param map 要转换的 Map 对象
     * @param objectMapper 可选的 ObjectMapper（如果为 null，使用默认实例）
     * @return JSON 字符串，如果转换失败或输入为空则返回 "{}"
     */
    public static String mapToJson(Map<?, ?> map, ObjectMapper objectMapper) {
        if (map == null || map.isEmpty()) {
            return "{}";
        }
        
        try {
            // 优先使用提供的 ObjectMapper，如果没有则使用默认实例
            ObjectMapper mapper = objectMapper != null ? objectMapper : DEFAULT_OBJECT_MAPPER;
            return mapper.writeValueAsString(map);
        } catch (Exception e) {
            logger.debug("ObjectMapper 转换失败，使用手动构建方式", e);
            // 如果 ObjectMapper 转换失败，使用手动构建 JSON（简单情况）
            return buildJsonManually(map);
        }
    }
    
    /**
     * 将 Map 转换为 JSON 字符串（使用默认的 ObjectMapper）
     * 
     * @param map 要转换的 Map 对象
     * @return JSON 字符串，如果转换失败或输入为空则返回 "{}"
     */
    public static String mapToJson(Map<?, ?> map) {
        return mapToJson(map, null);
    }
    
    /**
     * 手动构建 JSON 字符串（简单情况）
     * 用于 ObjectMapper 不可用时的备用方案
     * 
     * @param map 要转换的 Map 对象
     * @return JSON 字符串
     */
    private static String buildJsonManually(Map<?, ?> map) {
        if (map == null || map.isEmpty()) {
            return "{}";
        }
        
        try {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (!first) {
                    sb.append(",");
                }
                first = false;
                
                // 处理 key
                Object key = entry.getKey();
                if (key != null) {
                    sb.append("\"").append(escapeJsonString(key.toString())).append("\":");
                } else {
                    sb.append("\"null\":");
                }
                
                // 处理 value
                Object value = entry.getValue();
                if (value == null) {
                    sb.append("null");
                } else if (value instanceof String) {
                    sb.append("\"").append(escapeJsonString(value.toString())).append("\"");
                } else if (value instanceof Number || value instanceof Boolean) {
                    sb.append(value);
                } else {
                    // 其他类型转为字符串
                    sb.append("\"").append(escapeJsonString(value.toString())).append("\"");
                }
            }
            sb.append("}");
            return sb.toString();
        } catch (Exception e) {
            logger.error("手动构建 JSON 失败", e);
            return "{}";
        }
    }
    
    /**
     * 转义 JSON 字符串中的特殊字符
     * 
     * @param str 原始字符串
     * @return 转义后的字符串
     */
    private static String escapeJsonString(String str) {
        if (str == null) {
            return "";
        }
        
        return str.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
