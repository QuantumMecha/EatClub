package com.eatclub.demo.datatypes;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import com.eatclub.demo.service.TimeService;

import lombok.Getter;

/**
 * Effective start/end times for a deal, clamped to the restaurant's open/close
 * window.
 */
@Getter
public class SanitizedDealTimes {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private final LocalTime start;
    private final LocalTime end;

    /**
     * Computes the effective deal interval for the given restaurant and deal.
     * Times are clamped to the restaurant's open/close window.
     * Throws {@link IllegalArgumentException} if the deal falls entirely outside
     * the restaurant's hours.
     */
    public SanitizedDealTimes(Restaurant restaurant, Deal deal) {
        LocalTime restOpen = parseTimeWithFallbacks(restaurant.getOpen(), TimeService.EARLIEST_TIME);
        LocalTime restClose = parseTimeWithFallbacks(restaurant.getClose(), TimeService.LATEST_TIME);
        LocalTime dealStart = parseTimeWithFallbacks(deal.getStart(), deal.getOpen(), TimeService.EARLIEST_TIME);
        LocalTime dealEnd = parseTimeWithFallbacks(deal.getClose(), deal.getEnd(), TimeService.LATEST_TIME);

        LocalTime effectiveStart = dealStart.isBefore(restOpen) ? restOpen : dealStart;
        LocalTime effectiveEnd = dealEnd.isAfter(restClose) ? restClose : dealEnd;

        if (!effectiveStart.isBefore(effectiveEnd))
            throw new IllegalArgumentException(
                    "Deal " + deal.getObjectId() + " falls entirely outside restaurant hours.");

        this.start = effectiveStart;
        this.end = effectiveEnd;
    }

    private static LocalTime parseTimeWithFallbacks(String... times) {
        for (String time : times) {
            String hhMm = TimeService.to24Hour(time);
            if (hhMm != null)
                return LocalTime.parse(hhMm, HH_MM);
        }
        throw new IllegalStateException("No non-null time value provided");
    }
}
