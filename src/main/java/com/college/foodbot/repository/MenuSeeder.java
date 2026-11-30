package com.college.foodbot.repository;

import com.college.foodbot.model.Beverage;
import com.college.foodbot.model.FoodItem;
import com.college.foodbot.model.MenuItem;

import java.util.List;

/**
 * Seeds exactly 25 dishes on first run.
 *
 * <p>Each dish carries an id, name, description, INR price, category, vegetarian
 * marker, rating, preparation time and a local photograph under
 * {@code /images}. Keeping photos inside the jar makes the app work offline and
 * avoids third-party image hosts disappearing.</p>
 */
public final class MenuSeeder {

    private MenuSeeder() {
    }

    public static List<MenuItem> defaultMenu() {
        return List.of(
                food("chicken-biryani", "Chicken Biryani",
                        "Long-grain basmati layered with spiced chicken, saffron and fried onions.",
                        390, "Biryani", false, 3, 4.8, 30),
                food("mutton-biryani", "Mutton Biryani",
                        "Slow-cooked mutton dum biryani with whole spices and a side of raita.",
                        490, "Biryani", false, 3, 4.9, 35),
                food("veg-biryani", "Veg Biryani",
                        "Fragrant seasonal vegetables and basmati rice with mint and cashews.",
                        290, "Biryani", true, 2, 4.5, 25),
                food("paneer-tikka", "Paneer Tikka",
                        "Char-grilled cottage cheese marinated in yoghurt and tandoori spices.",
                        240, "North Indian", true, 2, 4.7, 20),
                food("butter-chicken", "Butter Chicken",
                        "Tandoori chicken in a silky tomato, butter and fenugreek gravy.",
                        340, "North Indian", false, 2, 4.8, 28),
                food("paneer-butter-masala", "Paneer Butter Masala",
                        "Soft paneer cubes in a rich, creamy tomato and cashew sauce.",
                        310, "North Indian", true, 1, 4.6, 25),
                food("masala-dosa", "Masala Dosa",
                        "Crisp golden dosa filled with spiced potato masala, served with sambar.",
                        140, "South Indian", true, 2, 4.7, 18),
                food("idli-sambar", "Idli Sambar",
                        "Steamed rice cakes with aromatic lentil sambar and coconut chutney.",
                        90, "South Indian", true, 1, 4.4, 12),
                food("veg-hakka-noodles", "Veg Hakka Noodles",
                        "Wok-tossed noodles with crunchy vegetables and soy-ginger seasoning.",
                        180, "Chinese", true, 2, 4.3, 15),
                food("chicken-fried-rice", "Chicken Fried Rice",
                        "Wok-fried rice with tender chicken, egg, spring onion and soy.",
                        220, "Chinese", false, 2, 4.5, 16),
                food("veg-manchurian", "Veg Manchurian",
                        "Crisp vegetable dumplings glazed in a tangy Indo-Chinese sauce.",
                        190, "Chinese", true, 2, 4.4, 18),
                food("chicken-65", "Chicken 65",
                        "Fiery South Indian fried chicken with curry leaves and green chilli.",
                        250, "South Indian", false, 4, 4.6, 20),
                food("margherita-pizza", "Margherita Pizza",
                        "Classic thin crust, San Marzano tomato, mozzarella and fresh basil.",
                        290, "Pizza", true, 1, 4.6, 22),
                food("farmhouse-pizza", "Farmhouse Pizza",
                        "Loaded pizza with mushrooms, peppers, onion, sweet corn and mozzarella.",
                        390, "Pizza", true, 1, 4.7, 25),
                food("veg-burger", "Veg Burger",
                        "Crunchy vegetable patty, lettuce, tomato and house mayo in a brioche bun.",
                        150, "Burgers", true, 1, 4.2, 15),
                food("chicken-burger", "Chicken Burger",
                        "Juicy grilled chicken, lettuce and spicy yogurt dressing in a brioche bun.",
                        190, "Burgers", false, 2, 4.5, 17),
                food("chole-bhature", "Chole Bhature",
                        "Spicy chickpea curry with pillowy deep-fried bhature and onion salad.",
                        180, "North Indian", true, 3, 4.6, 22),
                food("pav-bhaji", "Pav Bhaji",
                        "Buttery mashed vegetable bhaji served with toasted pav and lemon.",
                        160, "Street Food", true, 2, 4.5, 18),
                food("samosa", "Samosa",
                        "Two golden, flaky pastries stuffed with spiced potato and peas.",
                        40, "Street Food", true, 2, 4.4, 10),
                food("french-fries", "French Fries",
                        "Crisp salted potato fries with a side of house tomato ketchup.",
                        90, "Street Food", true, 0, 4.1, 8),
                food("gulab-jamun", "Gulab Jamun",
                        "Warm milk dumplings soaked in cardamom rose syrup.",
                        90, "Desserts", true, 0, 4.7, 8),
                food("brownie", "Brownie",
                        "Dense dark chocolate brownie with a crisp top and gooey centre.",
                        120, "Desserts", true, 0, 4.5, 10),
                food("ice-cream", "Ice Cream",
                        "Two generous scoops of creamy vanilla bean ice cream.",
                        110, "Desserts", true, 0, 4.3, 5),
                drink("fresh-lime-soda", "Fresh Lime Soda",
                        "Freshly squeezed lime with chilled soda, salt and mint.",
                        105, "Beverages", 250, false, 4.4, 5),
                drink("mango-lassi", "Mango Lassi",
                        "Creamy chilled yoghurt blended with ripe Alphonso mango pulp.",
                        145, "Beverages", 300, false, 4.7, 6)
        );
    }

    private static FoodItem food(String id, String name, String description, double basePrice,
                                 String category, boolean vegetarian, int spice,
                                 double rating, int prepMinutes) {
        return new FoodItem(id, name, description, basePrice, true,
                vegetarian, spice, category, imageFor(id), rating, prepMinutes);
    }

    private static Beverage drink(String id, String name, String description, double basePrice,
                                  String category, int volumeMl, boolean hot,
                                  double rating, int prepMinutes) {
        return new Beverage(id, name, description, basePrice, true,
                volumeMl, hot, category, imageFor(id), rating, prepMinutes, true);
    }

    private static String imageFor(String id) {
        return "/images/" + id + ".jpg";
    }
}
