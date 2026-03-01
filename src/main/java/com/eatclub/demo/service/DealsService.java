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
import com.eatclub.demo.model.PeakTimeResponse;

/**
 * Service for querying and analysing restaurant deals from the upstream
 * challenge data.
 */
@Service
public class DealsService {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private record DealEvent(LocalTime time, int delta) {
    }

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

    /**
     * Returns the time window during which the most deals are simultaneously
     * active, using a sweep-line algorithm.
     */
    public PeakTimeResponse getPeakDealTime() {
        ChallengeData data = challengeDataService.fetch();
        List<DealEvent> events = buildSortedDealEvents(data);
        return sweepForPeakWindow(events);
    }

    private List<DealEvent> buildSortedDealEvents(ChallengeData data) {
        List<DealEvent> events = new ArrayList<>();
        for (Restaurant restaurant : data.getRestaurants()) {
            for (Deal deal : restaurant.getDeals()) {
                var sanitizedDeal = new SanitizedDealTimes(restaurant, deal);
                events.add(new DealEvent(sanitizedDeal.getStart(), +1));
                events.add(new DealEvent(sanitizedDeal.getEnd(), -1));
            }
        }
        // sort by time, with -1 before +1 at the same time so deals ending on the
        // hour aren't counted as overlapping with deals starting on that same hour
        events.sort(Comparator.comparing(DealEvent::time).thenComparingInt(DealEvent::delta));
        return events;
    }

    private PeakTimeResponse sweepForPeakWindow(List<DealEvent> events) {
        int count = 0;
        int peak = 0;
        LocalTime peakStart = LocalTime.of(0, 0);
        LocalTime peakEnd = LocalTime.of(0, 0);
        for (DealEvent event : events) {
            if (event.delta() > 0) {
                count++;
                if (count > peak) {
                    peak = count;
                    peakStart = event.time();
                }
            } else {
                if (count == peak)
                    peakEnd = event.time();
                count--;
            }
        }
        return new PeakTimeResponse().peakTimeStart(peakStart.format(HH_MM)).peakTimeEnd(peakEnd.format(HH_MM));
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
