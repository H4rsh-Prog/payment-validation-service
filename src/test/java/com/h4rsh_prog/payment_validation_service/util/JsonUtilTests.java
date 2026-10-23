package com.h4rsh_prog.payment_validation_service.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

public class JsonUtilTests {
    private final JsonUtil jsonUtil = new JsonUtil(JsonMapper.builder().build());

    @Test
    void sortsObjectKeysRecursivelyAndPreservesArrayOrder() {
        String canonicalJson = jsonUtil.toCanonicalJson(
                "{\"z\":1,\"nested\":{\"b\":true,\"a\":null},\"items\":[{\"d\":4,\"c\":3},2]}");

        assertEquals(
                "{\"items\":[{\"c\":3,\"d\":4},2],\"nested\":{\"a\":null,\"b\":true},\"z\":1}",
                canonicalJson);
    }

    @Test
    void rejectsMalformedJson() {
        assertThrows(IllegalArgumentException.class, () -> jsonUtil.toCanonicalJson("{invalid"));
    }

    @Test
    void convertsObjectToJsonString() {
        assertEquals("{\"amount\":100,\"currency\":\"USD\"}",
                jsonUtil.toJsonString(Map.of("amount", 100, "currency", "USD")));
    }
}