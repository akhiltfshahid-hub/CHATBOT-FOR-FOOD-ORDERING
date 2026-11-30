package com.college.foodbot.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The person placing the order.
 *
 * <p><b>OOP concept: encapsulation.</b> Fields are private and final; the
 * constructor rejects blank or malformed input so an invalid customer can never
 * exist in memory.</p>
 */
public class Customer {

    private final String name;
    private final String phone;
    private final String address;

    @JsonCreator
    public Customer(
            @JsonProperty("name") String name,
            @JsonProperty("phone") String phone,
            @JsonProperty("address") String address) {
        this.name = requireText(name, "name");
        this.phone = requirePhone(phone);
        this.address = requireText(address, "address");
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.strip();
    }

    private static String requirePhone(String phone) {
        if (phone == null) {
            throw new IllegalArgumentException("phone must not be null");
        }
        String digits = phone.replaceAll("[^0-9]", "");
        if (digits.length() < 10) {
            throw new IllegalArgumentException("phone must contain at least 10 digits");
        }
        return digits;
    }

    @Override
    public String toString() {
        return name + " (" + phone + ")";
    }
}
