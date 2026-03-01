package com.eatclub.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.eatclub.demo.datatypes.ChallengeData;
import com.fasterxml.jackson.databind.JsonNode;

import org.junit.jupiter.api.Test;

class DataFetchServiceTest {

    private final DataFetchService service = new DataFetchService();

    @Test
    void serialisedObjectMatchesOriginalJson() throws Exception {
        String json = new String(getClass().getResourceAsStream("/challengedata.json").readAllBytes());

        ChallengeData data = service.mapper.readValue(json, ChallengeData.class);

        JsonNode expected = service.mapper.readTree(json);
        JsonNode actual = service.mapper.valueToTree(data);
        assertEquals(expected, actual);
    }
}
