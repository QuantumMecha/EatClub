package com.eatclub.demo.datatypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SanitizedDealTimesTest {

    private final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private Restaurant restaurant(String open, String close) {
        Restaurant r = new Restaurant();
        r.setOpen(open);
        r.setClose(close);
        return r;
    }

    private Deal deal(String start, String open, String close, String end) {
        Deal d = new Deal();
        d.setObjectId("test-id");
        d.setStart(start);
        d.setOpen(open);
        d.setClose(close);
        d.setEnd(end);
        return d;
    }

    // columns: restOpen, restClose, dealStart, dealOpen, dealClose, dealEnd,
    // expectedStart
    @ParameterizedTest(name = "[{index}] restOpen={0} dealStart={2} dealOpen={3} -> start={6}")
    @CsvSource(nullValues = "null", value = {
            "09:00,  22:00,  10:00,  null,  20:00, null,  10:00", // within hours -> unclamped
            "10:00,  22:00,  08:00,  null,  20:00, null,  10:00", // before open -> clamped to restOpen
            "null,   22:00,  10:00,  null,  20:00, null,  10:00", // restOpen null -> 00:00, unclamped
            "null,   null,   10:00,  11:00, 20:00, null,  10:00", // dealStart wins over dealOpen
            "null,   null,   null,   11:00, 20:00, null,  11:00", // dealStart null -> falls back to dealOpen
            "null,   null,   null,   null,  20:00, null,  00:00", // both null -> EARLIEST_TIME
            "9:00am, 10:00pm, 12:00pm, null, 9:00pm, null, 12:00", // 12-hour format
    })
    void getStart_correctlyResolvesEffectiveStart(String restOpen, String restClose,
            String dealStart, String dealOpen, String dealClose, String dealEnd, String expectedStart) {
        var t = new SanitizedDealTimes(restaurant(restOpen, restClose), deal(dealStart, dealOpen, dealClose, dealEnd));
        assertEquals(LocalTime.parse(expectedStart, HH_MM), t.getStart());
    }

    // columns: restOpen, restClose, dealStart, dealOpen, dealClose, dealEnd,
    // expectedEnd
    @ParameterizedTest(name = "[{index}] restClose={1} dealClose={4} dealEnd={5} -> end={6}")
    @CsvSource(nullValues = "null", value = {
            "09:00,  22:00,  10:00, null, 20:00, null,  20:00", // within hours -> unclamped
            "09:00,  20:00,  10:00, null, 22:00, null,  20:00", // after close -> clamped to restClose
            "09:00,  null,   10:00, null, 20:00, null,  20:00", // restClose null -> 23:59, unclamped
            "null,   null,   10:00, null, 20:00, 19:00, 20:00", // dealClose wins over dealEnd
            "null,   null,   10:00, null, null,  19:00, 19:00", // dealClose null -> falls back to dealEnd
            "09:00,  22:00,  10:00, null, null,  null,  22:00", // both null -> LATEST_TIME, clamped to restClose
            "9:00am, 10:00pm, 12:00pm, null, 9:00pm, null, 21:00", // 12-hour format
    })
    void getEnd_correctlyResolvesEffectiveEnd(String restOpen, String restClose,
            String dealStart, String dealOpen, String dealClose, String dealEnd, String expectedEnd) {
        var t = new SanitizedDealTimes(restaurant(restOpen, restClose), deal(dealStart, dealOpen, dealClose, dealEnd));
        assertEquals(LocalTime.parse(expectedEnd, HH_MM), t.getEnd());
    }

    // columns: restOpen, restClose, dealStart, dealOpen, dealClose, dealEnd
    @ParameterizedTest(name = "[{index}]")
    @CsvSource(nullValues = "null", value = {
            "12:00, 22:00, 08:00, null, 10:00, null", // deal ends before restaurant opens
            "09:00, 15:00, 16:00, null, 20:00, null", // deal starts after restaurant closes
            "09:00, 10:00, 10:00, null, 12:00, null", // effectiveStart == effectiveEnd (boundary)
    })
    void constructor_invalidInterval_throws(String restOpen, String restClose,
            String dealStart, String dealOpen, String dealClose, String dealEnd) {
        assertThrows(IllegalArgumentException.class, () -> new SanitizedDealTimes(restaurant(restOpen, restClose),
                deal(dealStart, dealOpen, dealClose, dealEnd)));
    }
}
