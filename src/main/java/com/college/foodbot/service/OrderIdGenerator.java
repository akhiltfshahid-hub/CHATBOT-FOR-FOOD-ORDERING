package com.college.foodbot.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Generates human-friendly, sortable order ids such as {@code ORD-20261126-0007}.
 *
 * <p><b>OOP concept: encapsulation.</b> The counter is private and only reachable
 * through {@link #next()}, which is safe for concurrent requests.</p>
 */
public class OrderIdGenerator {

    private static final DateTimeFormatter DAY = DateTimeFormatter.BASIC_ISO_DATE;

    private final AtomicInteger counter;

    public OrderIdGenerator(int startingSequence) {
        this.counter = new AtomicInteger(Math.max(1, startingSequence));
    }

    public String next() {
        int sequence = counter.getAndIncrement();
        return "ORD-" + LocalDate.now().format(DAY) + "-" + String.format("%04d", sequence);
    }
}
