package com.architharness.inventoryreservation.product;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.test.web.servlet.MvcResult;

final class JsonTestSupport {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private JsonTestSupport() {
    }

    static Long extractId(MvcResult result) throws Exception {
        JsonNode response = OBJECT_MAPPER.readTree(result.getResponse().getContentAsString());
        return response.get("id").asLong();
    }
}
