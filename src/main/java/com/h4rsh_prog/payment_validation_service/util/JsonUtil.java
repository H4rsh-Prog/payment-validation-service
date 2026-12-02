package com.h4rsh_prog.payment_validation_service.util;

import java.util.Map;
import org.springframework.stereotype.Component;

import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;

import lombok.AllArgsConstructor;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

@Component
@AllArgsConstructor 
public class JsonUtil {
    private final JsonMapper jsonMapper;

    public String toCanonicalJson(String jsonBody) {
        if (jsonBody == null || jsonBody.isBlank()) {
            throw ErrorEnum.JSON_INPUT_MISSING.getError();
        }

        try {
            JsonNode jsonNode = jsonMapper.readTree(jsonBody);
            return jsonMapper.writeValueAsString(sortObjectKeys(jsonNode));
        } catch (JacksonException exception) {
            throw ErrorEnum.JSON_INPUT_INVALID.getError();
        }
    }

    public String toJsonString(Object object) {
        if (object == null) {
            throw ErrorEnum.JSON_OBJECT_MISSING.getError();
        }

        try {
            return jsonMapper.writeValueAsString(object);
        } catch (JacksonException exception) {
            throw ErrorEnum.JSON_SERIALIZATION_FAILURE.getError();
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

    public <R> R deserialize(String JSON, Class<R> clazz) {
        return jsonMapper.readValue(JSON, clazz);
    }
}