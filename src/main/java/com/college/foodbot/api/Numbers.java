package com.college.foodbot.api;

/** Shared numeric helper so every payload rounds money the same way. */
final class Numbers {

    private Numbers() {
    }

    static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
