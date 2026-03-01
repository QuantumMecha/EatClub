package com.eatclub.demo.service;

import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class TimeServiceTest {

    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource({
            "3:00pm,  15:00", // afternoon
            "9:00pm,  21:00", // evening
            "1:00am,  01:00", // early morning
            "10:00am, 10:00", // morning, same digits
            "12:00pm, 12:00", // noon
            "12:00am, 00:00", // midnight
            "11:59pm, 23:59", // last minute of day
    })
    void to24Hour_amPm_convertsCorrectly(String input, String expected) {
        assertEquals(expected.strip(), TimeService.to24Hour(input.strip()));
    }

    @ParameterizedTest(name = "{0} passes through unchanged")
    @ValueSource(strings = { "10:00", "00:00", "15:00", "23:59" })
    void to24Hour_alreadyIn24HourFormat_returnsUnchanged(String input) {
        assertEquals(input, TimeService.to24Hour(input));
    }

    // --- isValid24HourTime --- test that the api spec validator is what we want

    @ParameterizedTest(name = "{0} is valid")
    @ValueSource(strings = { "00:00", "00:01", "09:00", "10:00", "12:00", "15:00", "17:20", "23:59" })
    void isValid24HourTime_validInput_doesNotThrow(String timeOfDay) {
        isValid24HourTime(timeOfDay);
    }

    @ParameterizedTest(name = "{0} is invalid")
    @ValueSource(strings = {
            "10:00pm", "3:00pm", "10:00am", // 12-hour formats
            "1:00", "9:00", // missing leading zero
            "24:00", "25:00", // hour out of range
            "10:60", "15:60", // minute out of range
            "10:5", // minute not zero-padded
            "1000", "1500", // missing colon
            "10:000", // extra digit
            "10:", ":00", // missing component
            "-10:00", "aa:bb", "abc", "", // non-numeric / empty
    })
    void isValid24HourTime_invalidInput_returnsFalse(String timeOfDay) {
        assertFalse(isValid24HourTime(timeOfDay));
    }

    public boolean isValid24HourTime(String timeOfDay) {
        return Pattern.compile("^([01]\\d|2[0-3]):[0-5]\\d$").matcher(timeOfDay).matches();
    }
}
