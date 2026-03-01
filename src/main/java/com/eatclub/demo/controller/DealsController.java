package com.eatclub.demo.controller;

import com.eatclub.demo.api.DealsApi;
import com.eatclub.demo.model.DealsResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller implementing the Deals API endpoints defined in openapi.yaml.
 */
@RestController
public class DealsController implements DealsApi {

    /**
     * GET /deals/active — returns all deals active at the given {@code timeOfDay}
     * (HH:mm).
     */
    @Override
    public ResponseEntity<DealsResponse> getActiveDeals(String timeOfDay) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
