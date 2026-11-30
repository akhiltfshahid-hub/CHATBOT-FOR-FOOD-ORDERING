package com.college.foodbot.interfaces;

/**
 * Anything that has a monetary price.
 *
 * <p><b>OOP concept: interface + polymorphism.</b> {@code MenuItem} and
 * {@code CartLine} both implement this contract, so calling code can total a
 * mixed collection without knowing the concrete type.</p>
 */
public interface Priced {

    /** @return the price in rupees. */
    double price();

    /** Default method: shared formatting logic for every implementation. */
    default String formattedPrice() {
        return String.format(java.util.Locale.forLanguageTag("en-IN"), "\u20B9%.2f", price());
    }
}
