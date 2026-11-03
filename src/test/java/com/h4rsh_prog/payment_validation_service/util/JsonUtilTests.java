package com.h4rsh_prog.payment_validation_service.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;
import com.h4rsh_prog.payment_validation_service.exception.dto.Error;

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
        Error error = assertThrows(Error.class, () -> jsonUtil.toCanonicalJson("{invalid"));
        assertEquals(ErrorEnum.JSON_INPUT_INVALID.getError().getCode(), error.getCode());
    }

    @Test
    void rejectsMissingJsonInput() {
        Error error = assertThrows(Error.class, () -> jsonUtil.toCanonicalJson(" "));
        assertEquals(ErrorEnum.JSON_INPUT_MISSING.getError().getCode(), error.getCode());
    }

    @Test
    void rejectsNullObjectForSerialization() {
        Error error = assertThrows(Error.class, () -> jsonUtil.toJsonString(null));
        assertEquals(ErrorEnum.JSON_OBJECT_MISSING.getError().getCode(), error.getCode());
    }

    @Test
    void convertsObjectToJsonString() {
        Map<String, Object> object = new LinkedHashMap<>();
        object.put("amount", 100);
        object.put("currency", "USD");

        assertEquals("{\"amount\":100,\"currency\":\"USD\"}",
            jsonUtil.toJsonString(object));
    }
}