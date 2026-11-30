package com.college.foodbot.model;

import com.college.foodbot.interfaces.Priced;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.util.Objects;

/**
 * Base type for everything sold by the restaurant.
 *
 * <p><b>OOP concepts demonstrated here</b></p>
 * <ul>
 *   <li><b>Abstraction</b> - the class is abstract; it defines <em>what</em> a menu
 *       item is, not <em>how</em> a specific item is priced.</li>
 *   <li><b>Encapsulation</b> - every field is private and validated on the way in;
 *       callers can only read through getters.</li>
 *   <li><b>Inheritance</b> - {@link FoodItem}, {@link Beverage} and
 *       {@link ComboMeal} extend this class.</li>
 *   <li><b>Polymorphism</b> - {@link #price()} is declared by the {@link Priced}
 *       interface and implemented differently by each subclass.</li>
 * </ul>
 *
 * <p>The Jackson annotations let a single JSON file store mixed item types; the
 * {@code kind} field acts as a type discriminator when reading the file back.</p>
 */
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "kind")
@JsonSubTypes({
        @JsonSubTypes.Type(value = FoodItem.class, name = FoodItem.KIND),
        @JsonSubTypes.Type(value = Beverage.class, name = Beverage.KIND),
        @JsonSubTypes.Type(value = ComboMeal.class, name = ComboMeal.KIND)
})
public abstract class MenuItem implements Priced {

    private final String id;
    private final String name;
    private final String description;
    private final double basePrice;
    private boolean available;

    // Presentation and discovery metadata shared by every dish.
    private final String category;
    private final String imageUrl;
    private final double rating;
    private final int prepMinutes;
    private final boolean vegetarian;

    /** Backward-compatible constructor used by the original seed data and tests. */
    protected MenuItem(String id, String name, String description, double basePrice, boolean available) {
        this(id, name, description, basePrice, available,
                "Miscellaneous", "", 4.0, 15, false);
    }

    protected MenuItem(String id, String name, String description, double basePrice, boolean available,
                       String category, String imageUrl, double rating, int prepMinutes, boolean vegetarian) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
        this.description = description == null ? "" : description.strip();
        if (basePrice < 0) {
            throw new IllegalArgumentException("Base price cannot be negative: " + basePrice);
        }
        if (rating < 0 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 0 and 5");
        }
        if (prepMinutes <= 0) {
            throw new IllegalArgumentException("Prep time must be positive");
        }
        this.basePrice = basePrice;
        this.available = available;
        this.category = category == null || category.isBlank() ? "Miscellaneous" : category.strip();
        this.imageUrl = imageUrl == null ? "" : imageUrl.strip();
        this.rating = rating;
        this.prepMinutes = prepMinutes;
        this.vegetarian = vegetarian;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getCategory() {
        return category;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public double getRating() {
        return rating;
    }

    public int getPrepMinutes() {
        return prepMinutes;
    }

    public boolean isVegetarian() {
        return vegetarian;
    }

    /**
     * Encapsulated mutation: availability can only change through this method,
     * never by assigning the field directly.
     */
    public void setAvailable(boolean available) {
        this.available = available;
    }

    /** Discriminator used by JSON persistence and by the API. */
    public abstract String kind();

    /** Short human-readable summary used by the chatbot. */
    public String summary() {
        return name + " - " + formattedPrice();
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.strip();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof MenuItem menuItem)) {
            return false;
        }
        return id.equals(menuItem.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return kind() + "[" + id + " " + name + " " + formattedPrice() + "]";
    }
}
