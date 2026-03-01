package com.eatclub.demo.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.eatclub.demo.config.ApplicationConfig;
import com.eatclub.demo.datatypes.ChallengeData;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;

@Service
public class DataFetchService {

    @Autowired
    private ApplicationConfig properties;

    final JsonMapper mapper = JsonMapper.builder()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .defaultPropertyInclusion(
                    JsonInclude.Value.construct(JsonInclude.Include.NON_NULL, JsonInclude.Include.NON_NULL))
            .build();

    private final HttpClient httpClient = HttpClient.newHttpClient();

    /** Fetch the eatclub data from an upstream url */
    public ChallengeData fetch() {
        try {
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(properties.getUpstreamUrl())).build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new RuntimeException("Upstream returned HTTP " + response.statusCode());
            }
            return mapper.readValue(response.body(), ChallengeData.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse data from upstream source.", e);
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch data from upstream source.", e);
        }
    }
}
