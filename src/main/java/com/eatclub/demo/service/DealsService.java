package com.eatclub.demo.service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.eatclub.demo.datatypes.ChallengeData;
import com.eatclub.demo.datatypes.Deal;
import com.eatclub.demo.datatypes.Restaurant;
import com.eatclub.demo.datatypes.SanitizedDealTimes;
import com.eatclub.demo.model.ActiveDeal;

/**
 * Service for querying and analysing restaurant deals from the upstream
 * challenge data.
 */
@Service
public class DealsService {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    @Autowired
    private DataFetchService challengeDataService;

    /**
     * Returns all deals active at {@code timeOfDay} (HH:mm), clamped to each
     * restaurant's open hours.
     * O(n²) over deals — acceptable given the small, static dataset.
     */
    public List<ActiveDeal> getActiveDeals(String timeOfDay) {
        ChallengeData data = challengeDataService.fetch();
        LocalTime time = LocalTime.parse(timeOfDay, HH_MM);
        List<ActiveDeal> results = new ArrayList<>();
        for (Restaurant restaurant : data.getRestaurants()) {
            for (Deal deal : restaurant.getDeals()) {
                var sanitizedDeal = new SanitizedDealTimes(restaurant, deal);
                if (!time.isBefore(sanitizedDeal.getStart()) && time.isBefore(sanitizedDeal.getEnd())) {
                    results.add(toActiveDeal(restaurant, deal));
                }
            }
        }
        return results;
    }

    private ActiveDeal toActiveDeal(Restaurant restaurant, Deal deal) {
        return new ActiveDeal()
                .restaurantObjectId(UUID.fromString(restaurant.getObjectId()))
                .restaurantName(restaurant.getName())
                .restaurantAddress1(restaurant.getAddress1())
                .restarantSuburb(restaurant.getSuburb())
                .restaurantOpen(restaurant.getOpen())
                .restaurantClose(restaurant.getClose())
                .dealObjectId(UUID.fromString(deal.getObjectId()))
                .discount(deal.getDiscount())
                .dineIn(ActiveDeal.DineInEnum.fromValue(deal.getDineIn()))
                .lightning(ActiveDeal.LightningEnum.fromValue(deal.getLightning()))
                .qtyLeft(deal.getQtyLeft());
    }
}
