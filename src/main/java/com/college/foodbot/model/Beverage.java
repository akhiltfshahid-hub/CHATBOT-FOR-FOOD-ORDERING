package com.college.foodbot.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A drink.
 *
 * <p><b>OOP concept: inheritance + polymorphism.</b> Shares the {@link MenuItem}
 * contract but prices itself differently: iced drinks carry a chilling charge.</p>
 */
public class Beverage extends MenuItem {

    public static final String KIND = "BEVERAGE";

    /** Extra charge for serving the drink iced. */
    private static final double ICED_SURCHARGE = 15.0;

    private final int volumeMl;
    private final boolean hot;

    /** Full constructor used by the JSON seed and the API. */
    @JsonCreator
    public Beverage(
            @JsonProperty("id") String id,
            @JsonProperty("name") String name,
            @JsonProperty("description") String description,
            @JsonProperty("basePrice") double basePrice,
            @JsonProperty("available") boolean available,
            @JsonProperty("volumeMl") int volumeMl,
            @JsonProperty("hot") boolean hot,
            @JsonProperty("category") String category,
            @JsonProperty("imageUrl") String imageUrl,
            @JsonProperty("rating") double rating,
            @JsonProperty("prepMinutes") int prepMinutes,
            @JsonProperty("vegetarian") boolean vegetarian) {
        super(id, name, description, basePrice, available,
                category, imageUrl, rating, prepMinutes, vegetarian);
        if (volumeMl <= 0) {
            throw new IllegalArgumentException("Volume must be positive");
        }
        this.volumeMl = volumeMl;
        this.hot = hot;
    }

    /** Original constructor kept so existing tests and legacy JSON keep working. */
    public Beverage(String id, String name, String description, double basePrice, boolean available,
                    int volumeMl, boolean hot) {
        this(id, name, description, basePrice, available, volumeMl, hot,
                "Beverages", "", 4.0, 5, true);
    }

    public int getVolumeMl() {
        return volumeMl;
    }

    public boolean isHot() {
        return hot;
    }

    @Override
    public String kind() {
        return KIND;
    }

    /**
     * <b>Polymorphism:</b> same {@code price()} signature as {@link FoodItem},
     * completely different calculation.
     */
    @Override
    public double price() {
        return getBasePrice() + (hot ? 0.0 : ICED_SURCHARGE);
    }
}
