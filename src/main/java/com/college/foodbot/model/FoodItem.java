package com.college.foodbot.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A cooked dish.
 *
 * <p><b>OOP concept: inheritance + polymorphism.</b> Extends {@link MenuItem}
 * and supplies its own pricing rule (a small packaging charge for takeaway
 * boxes) plus food-specific data such as spice level. Category, image, rating,
 * veg marker and prep time are inherited from the common base class.</p>
 */
public class FoodItem extends MenuItem {

    public static final String KIND = "FOOD";

    /** Flat charge for the takeaway container. */
    private static final double PACKAGING_CHARGE = 10.0;

    private final int spiceLevel;

    /** Full constructor used by the JSON seed and the API. */
    @JsonCreator
    public FoodItem(
            @JsonProperty("id") String id,
            @JsonProperty("name") String name,
            @JsonProperty("description") String description,
            @JsonProperty("basePrice") double basePrice,
            @JsonProperty("available") boolean available,
            @JsonProperty("vegetarian") boolean vegetarian,
            @JsonProperty("spiceLevel") int spiceLevel,
            @JsonProperty("category") String category,
            @JsonProperty("imageUrl") String imageUrl,
            @JsonProperty("rating") double rating,
            @JsonProperty("prepMinutes") int prepMinutes) {
        super(id, name, description, basePrice, available,
                category, imageUrl, rating, prepMinutes, vegetarian);
        if (spiceLevel < 0 || spiceLevel > 5) {
            throw new IllegalArgumentException("Spice level must be between 0 and 5");
        }
        this.spiceLevel = spiceLevel;
    }

    /** Original constructor kept so existing tests and legacy JSON keep working. */
    public FoodItem(String id, String name, String description, double basePrice, boolean available,
                    boolean vegetarian, int spiceLevel, int prepMinutes) {
        this(id, name, description, basePrice, available, vegetarian, spiceLevel,
                "Mains", "", 4.0, prepMinutes);
    }

    public int getSpiceLevel() {
        return spiceLevel;
    }

    @Override
    public String kind() {
        return KIND;
    }

    /**
     * <b>Polymorphism:</b> a food item costs its base price plus the takeaway
     * packaging charge.
     */
    @Override
    public double price() {
        return getBasePrice() + PACKAGING_CHARGE;
    }
}
