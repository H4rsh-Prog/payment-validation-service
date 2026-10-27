package com.h4rsh_prog.payment_validation_service.util;

import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

@Component
public class JsonUtil {
    private final JsonMapper jsonMapper;

    public JsonUtil(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public String toCanonicalJson(String jsonBody) {
        if (jsonBody == null || jsonBody.isBlank()) {
            Objects.requireNonNull(jsonBody, "jsonBody must not be null");
            throw new RuntimeException("jsonBody must not be blank.");
        }

        try {
            JsonNode jsonNode = jsonMapper.readTree(jsonBody);
            return jsonMapper.writeValueAsString(sortObjectKeys(jsonNode));
        } catch (JacksonException exception) {
            throw new IllegalArgumentException("jsonBody must contain valid JSON", exception);
        }
    }

    public String toJsonString(Object object) {
        Objects.requireNonNull(object, "object must not be null");

        try {
            return jsonMapper.writeValueAsString(object);
        } catch (JacksonException exception) {
            throw new IllegalArgumentException("object could not be converted to JSON", exception);
        }
    }

    private JsonNode sortObjectKeys(JsonNode jsonNode) {
        if (jsonNode.isObject()) {
            ObjectNode sortedObject = jsonMapper.createObjectNode();
            jsonNode.properties().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> sortedObject.set(entry.getKey(), sortObjectKeys(entry.getValue())));
            return sortedObject;
        }

        if (jsonNode.isArray()) {
            ArrayNode sortedArray = jsonMapper.createArrayNode();
            for (JsonNode element : jsonNode) {
                sortedArray.add(sortObjectKeys(element));
            }
            return sortedArray;
        }

        return jsonNode;
    }
}