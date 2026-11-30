package com.college.foodbot.api;

import com.college.foodbot.model.Beverage;
import com.college.foodbot.model.ComboMeal;
import com.college.foodbot.model.FoodItem;
import com.college.foodbot.model.MenuItem;

/**
 * Flat, frontend-friendly projection of a {@link MenuItem}.
 *
 * <p><b>OOP concept: polymorphism at the boundary.</b> Pattern matching extracts
 * subclass-specific fields, so the browser receives one uniform JSON shape for
 * dishes, drinks and combos.</p>
 */
public record MenuItemView(
        String id,
        String name,
        String description,
        double price,
        String kind,
        String category,
        String imageUrl,
        double rating,
        boolean available,
        boolean vegetarian,
        int spiceLevel,
        int prepMinutes,
        int volumeMl,
        boolean hot,
        double discountPercent,
        String summary) {

    public static MenuItemView from(MenuItem item) {
        boolean vegetarian = item.isVegetarian();
        int spiceLevel = item instanceof FoodItem food ? food.getSpiceLevel() : 0;
        int prepMinutes = item.getPrepMinutes();
        int volumeMl = item instanceof Beverage drink ? drink.getVolumeMl() : 0;
        boolean hot = item instanceof Beverage drink && drink.isHot();
        double discount = item instanceof ComboMeal combo ? combo.discountPercent() : 0.0;

        return new MenuItemView(
                item.getId(),
                item.getName(),
                item.getDescription(),
                Numbers.round(item.price()),
                item.kind(),
                item.getCategory(),
                item.getImageUrl(),
                Numbers.round(item.getRating()),
                item.isAvailable(),
                vegetarian,
                spiceLevel,
                prepMinutes,
                volumeMl,
                hot,
                discount,
                item.summary());
    }
}
