package com.college.foodbot.model;

import com.college.foodbot.interfaces.Discountable;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A bundle of items sold together at a discount.
 *
 * <p><b>OOP concepts demonstrated here</b></p>
 * <ul>
 *   <li><b>Inheritance</b> - still a {@link MenuItem}, so it can sit in the same
 *       menu list as individual dishes.</li>
 *   <li><b>Composition</b> - owns a list of other menu items.</li>
 *   <li><b>Interface implementation</b> - implements {@link Discountable}, which
 *       supplies the discount maths as a default method.</li>
 *   <li><b>Polymorphism</b> - pricing sums its children and then discounts,
 *       proving callers need not care what kind of item they hold.</li>
 * </ul>
 */
public class ComboMeal extends MenuItem implements Discountable {

    public static final String KIND = "COMBO";

    private final List<MenuItem> items;
    private final double discountPercent;

    /** Full constructor used by the JSON seed and the API. */
    @JsonCreator
    public ComboMeal(
            @JsonProperty("id") String id,
            @JsonProperty("name") String name,
            @JsonProperty("description") String description,
            @JsonProperty("basePrice") double basePrice,
            @JsonProperty("available") boolean available,
            @JsonProperty("items") List<MenuItem> items,
            @JsonProperty("discountPercent") double discountPercent,
            @JsonProperty("category") String category,
            @JsonProperty("imageUrl") String imageUrl,
            @JsonProperty("rating") double rating,
            @JsonProperty("prepMinutes") int prepMinutes,
            @JsonProperty("vegetarian") boolean vegetarian) {
        super(id, name, description, basePrice, available,
                category, imageUrl, rating, prepMinutes, vegetarian);
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("A combo must contain at least one item");
        }
        if (discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Discount must be between 0 and 100");
        }
        for (MenuItem item : items) {
            if (item instanceof ComboMeal) {
                throw new IllegalArgumentException("Combos cannot contain other combos");
            }
        }
        // Defensive copy: the caller keeps no reference to our internal state.
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.discountPercent = discountPercent;
    }

    /** Original constructor kept so existing tests and legacy JSON keep working. */
    public ComboMeal(String id, String name, String description, double basePrice, boolean available,
                     List<MenuItem> items, double discountPercent) {
        this(id, name, description, basePrice, available, items, discountPercent,
                "Combos", "", 4.0, 20, true);
    }

    /** Returns an unmodifiable view - encapsulation of the internal collection. */
    public List<MenuItem> getItems() {
        return items;
    }

    @Override
    public double discountPercent() {
        return discountPercent;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    @Override
    public String kind() {
        return KIND;
    }

    /**
     * <b>Polymorphism + interface default method:</b> the combo's full price is
     * the sum of its children, reduced by the discount rule inherited from
     * {@link Discountable}.
     */
    @Override
    public double price() {
        double fullPrice = items.stream().mapToDouble(MenuItem::price).sum();
        return applyDiscountTo(fullPrice);
    }

    @Override
    public String summary() {
        return super.summary() + " (save " + (int) discountPercent + "%)";
    }
}
