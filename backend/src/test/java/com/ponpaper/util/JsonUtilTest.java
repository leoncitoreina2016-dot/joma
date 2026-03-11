package com.ponpaper.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.LinkedHashMap;

public class JsonUtilTest {

    @Test
    void toJson_serializesMap() {
        var map = new LinkedHashMap<String, Object>();
        map.put("status", "ok");
        map.put("value", 42);
        String json = JsonUtil.toJson(map);
        assertTrue(json.contains("\"status\":\"ok\""));
        assertTrue(json.contains("\"value\":42"));
    }
}
