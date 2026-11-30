package com.college.foodbot.chatbot;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pulls a quantity out of free text ("add 2 paneer", "add two chai").
 *
 * <p><b>OOP concept: single responsibility.</b> Parsing lives in one small,
 * testable utility instead of being repeated in every handler.</p>
 */
public final class QuantityParser {

    private static final Map<String, Integer> WORD_NUMBERS = Map.ofEntries(
            Map.entry("a", 1), Map.entry("an", 1), Map.entry("one", 1),
            Map.entry("two", 2), Map.entry("three", 3), Map.entry("four", 4),
            Map.entry("five", 5), Map.entry("six", 6), Map.entry("seven", 7),
            Map.entry("eight", 8), Map.entry("nine", 9), Map.entry("ten", 10));

    private static final Pattern DIGITS = Pattern.compile("\\b(\\d{1,2})\\b");

    private QuantityParser() {
    }

    /** @return the requested quantity, defaulting to 1. */
    public static int parse(String message) {
        if (message == null) {
            return 1;
        }
        Matcher digits = DIGITS.matcher(message);
        if (digits.find()) {
            int value = Integer.parseInt(digits.group(1));
            if (value >= 1 && value <= 50) {
                return value;
            }
        }
        for (String word : message.toLowerCase(Locale.ROOT).split("\\W+")) {
            Integer value = WORD_NUMBERS.get(word);
            if (value != null) {
                return value;
            }
        }
        return 1;
    }

    /** Removes the numeric quantity so it cannot confuse dish matching. */
    public static String strip(String message) {
        return message == null ? "" : message.replaceAll("\\b\\d{1,2}\\b", " ").strip();
    }
}
