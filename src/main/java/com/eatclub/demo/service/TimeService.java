package com.eatclub.demo.service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.Locale;

import org.springframework.stereotype.Service;

@Service
public class TimeService {

    public static final String EARLIEST_TIME = "00:00";
    public static final String LATEST_TIME = "23:59";

    /** Converts a 12-hour am/pm time string (e.g. {@code "3:00pm"}) to 24-hour HH:mm format.
     * Already-valid 24-hour strings are returned unchanged. Returns {@code null} if {@code time} is null. */
    public static String to24Hour(String time) {
        if (time == null) {
            return null;
        }
        try {
            DateTimeFormatter input = new DateTimeFormatterBuilder()
                    .parseCaseInsensitive()
                    .appendPattern("h:mma")
                    .toFormatter(Locale.ENGLISH);
            LocalTime parsed = LocalTime.parse(time.replace(" ", ""), input);
            return parsed.format(DateTimeFormatter.ofPattern("HH:mm"));
        } catch (DateTimeParseException e) {
            return time;
        }
    }
}
