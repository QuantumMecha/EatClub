package com.eatclub.demo.controller;

import com.eatclub.demo.api.DealsApi;
import com.eatclub.demo.model.DealsResponse;
import com.eatclub.demo.model.ErrorResponse;
import com.eatclub.demo.model.PeakTimeResponse;
import com.eatclub.demo.exception.ClientVisibleException;
import com.eatclub.demo.service.DealsService;

import jakarta.validation.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

/** REST controller implementing the Deals API endpoints defined in openapi.yaml. */
@RestController
public class DealsController implements DealsApi {

    @Autowired
    private DealsService dealsService;

    /** GET /deals/peak — returns the time window during which the most deals are simultaneously active. */
    @Override
    public ResponseEntity<PeakTimeResponse> getPeakDealTime() {
        return ResponseEntity.ok(dealsService.getPeakDealTime());
    }

    /** GET /deals/active — returns all deals active at the given {@code timeOfDay} (HH:mm). */
    @Override
    public ResponseEntity<DealsResponse> getActiveDeals(String timeOfDay) {
        var activeDeals = dealsService.getActiveDeals(timeOfDay);
        return ResponseEntity.ok(new DealsResponse().deals(activeDeals));
    }

    @ExceptionHandler(ClientVisibleException.class)
    public ResponseEntity<ErrorResponse> handleUpstreamError(ClientVisibleException e) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse().error(e.getMessage()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException e) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse().error(e.getMessage()));
    }
}
