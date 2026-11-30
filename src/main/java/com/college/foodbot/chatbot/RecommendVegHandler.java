package com.college.foodbot.chatbot;

import com.college.foodbot.model.FoodItem;
import com.college.foodbot.model.MenuItem;
import com.college.foodbot.service.MenuService;

import java.util.Comparator;
import java.util.List;

/** Suggests highly rated vegetarian dishes from the real menu service. */
public class RecommendVegHandler extends BaseHandler {

    private final MenuService menu;

    public RecommendVegHandler(MenuService menu) {
        this.menu = menu;
    }

    @Override
    public Intent intent() {
        return Intent.RECOMMEND_VEG;
    }

    @Override
    public ChatReply handle(ChatSession session, String message) {
        List<MenuItem> picks = menu.available().stream()
                .filter(item -> item instanceof FoodItem food && food.isVegetarian())
                .sorted(Comparator.comparingDouble(MenuItem::getRating).reversed())
                .limit(5)
                .toList();
        if (picks.isEmpty()) {
            return ChatReply.text("No vegetarian dishes are available right now.", List.of("Help"));
        }

        String reply = "Here are my top vegetarian picks, rated by customers:\n"
                + String.join("\n", picks.stream().map(item ->
                        "⭐ " + item.getRating() + "  " + item.getName()
                                + " — " + money(item.price())).toList());
        return ChatReply.withItems(reply, itemSuggestions(picks), picks);
    }
}
