package com.appsbj.sigan.util.json;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonUtilTest {

    @Test
    void emptyOrNullMapBecomesEmptyObject() {
        assertEquals("{}", JsonUtil.mapToJson(null));
        assertEquals("{}", JsonUtil.mapToJson(Map.of()));
    }

    @Test
    void serializesStringsNumbersAndBooleans() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", "admin");
        map.put("count", 2);
        map.put("ok", true);
        String json = JsonUtil.mapToJson(map);
        assertTrue(json.contains("\"name\":\"admin\""));
        assertTrue(json.contains("\"count\":2"));
        assertTrue(json.contains("\"ok\":true"));
    }
}
