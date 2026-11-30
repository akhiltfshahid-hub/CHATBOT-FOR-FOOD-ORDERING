package com.college.foodbot.chatbot;

import com.college.foodbot.model.MenuItem;
import com.college.foodbot.service.MenuService;

import java.util.List;

/** Lists every available dish and returns them for rich card rendering. */
public class MenuHandler extends BaseHandler {

    private final MenuService menu;

    public MenuHandler(MenuService menu) {
        this.menu = menu;
    }

    @Override
    public Intent intent() {
        return Intent.MENU;
    }

    @Override
    public ChatReply handle(ChatSession session, String message) {
        List<MenuItem> available = menu.available();
        return ChatReply.withItems(
                "Here's everything available right now. Tap a dish to add it, or just tell me what you'd like.",
                itemSuggestions(available),
                available);
    }
}
