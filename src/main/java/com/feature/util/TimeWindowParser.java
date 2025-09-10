package com.feature.util;

import org.apache.flink.streaming.api.windowing.time.Time;

/**
 * @author yihaibo
 */
public class TimeWindowParser {
    public static Time parse(String windowStr) {
        if (windowStr == null || windowStr.isEmpty()) {
            throw new IllegalArgumentException("Window string cannot be null or empty");
        }

        if (windowStr.endsWith("s")) {
            int seconds = Integer.parseInt(windowStr.replace("s", ""));
            return Time.seconds(seconds);
        } else if (windowStr.endsWith("m")) {
            int minutes = Integer.parseInt(windowStr.replace("m", ""));
            return Time.minutes(minutes);
        } else if (windowStr.endsWith("h")) {
            int hours = Integer.parseInt(windowStr.replace("h", ""));
            return Time.hours(hours);
        } else if (windowStr.endsWith("d")) {
            int days = Integer.parseInt(windowStr.replace("d", ""));
            return Time.days(days);
        }

        throw new IllegalArgumentException("Unsupported window format: " + windowStr);
    }
}
