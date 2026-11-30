package com.college.foodbot.chatbot;

import com.college.foodbot.model.MenuItem;
import com.college.foodbot.service.MenuService;

import java.util.List;
import java.util.regex.Pattern;

/** Handles "show biryani", "find pizza", "search dosa" style requests. */
public class MenuSearchHandler extends BaseHandler {

    private static final Pattern LEADING_VERB =
            Pattern.compile("^(show|find|search|see|display|look for|browse)\\s+", Pattern.CASE_INSENSITIVE);
    private static final Pattern FILLER =
            Pattern.compile("\\b(me|the|some|for|please|any|dishes|dish|food|items)\\b", Pattern.CASE_INSENSITIVE);

    private final MenuService menu;

    public MenuSearchHandler(MenuService menu) {
        this.menu = menu;
    }

    @Override
    public Intent intent() {
        return Intent.MENU_SEARCH;
    }

    @Override
    public ChatReply handle(ChatSession session, String message) {
        String query = LEADING_VERB.matcher(message == null ? "" : message.strip()).replaceFirst("");
        query = FILLER.matcher(query).replaceAll(" ").replaceAll("\\s+", " ").strip();

        List<MenuItem> matches = menu.search(query).stream()
                .filter(MenuItem::isAvailable)
                .toList();
        if (matches.isEmpty()) {
            matches = menu.findBestMatch(query)
                    .filter(MenuItem::isAvailable)
                    .map(List::of)
                    .orElseGet(List::of);
        }
        if (matches.isEmpty()) {
            return ChatReply.text("I couldn't find '" + query + "' on the menu. Try \"show menu\".",
                    List.of("Show menu", "Help"));
        }

        String reply = "Here's what I found for '" + query + "':\n"
                + String.join("\n", matches.stream().map(MenuItem::summary).toList());
        return ChatReply.withItems(reply, itemSuggestions(matches), matches);
    }
}
