package com.college.foodbot.service;

import com.college.foodbot.error.NotFoundException;
import com.college.foodbot.model.MenuItem;
import com.college.foodbot.repository.MenuRepository;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Menu queries and fuzzy name matching for the chatbot.
 *
 * <p><b>OOP concept: separation of concerns.</b> The service owns menu rules and
 * talks to the {@link MenuRepository} interface, never to a file directly.</p>
 */
public class MenuService {

    private static final Set<String> STOP_WORDS =
            Set.of("with", "and", "the", "combo", "meal", "off", "two", "for");

    private final MenuRepository repository;

    public MenuService(MenuRepository repository) {
        this.repository = repository;
    }

    public List<MenuItem> all() {
        return repository.findAll();
    }

    public List<MenuItem> available() {
        return repository.findAll().stream().filter(MenuItem::isAvailable).toList();
    }

    public MenuItem require(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("No menu item with id " + id));
    }

    public void setAvailable(String id, boolean available) {
        repository.updateAvailability(id, available);
    }

    /** Case-insensitive search over name and description. */
    public List<MenuItem> search(String query) {
        if (query == null || query.isBlank()) {
            return all();
        }
        String needle = normalize(query);
        return repository.findAll().stream()
                .filter(item -> normalize(item.getName()).contains(needle)
                        || normalize(item.getDescription()).contains(needle))
                .toList();
    }

    /**
     * Finds the menu item a free-text sentence is most likely referring to.
     *
     * <p>Scores each item by how many of its name words appear in the sentence
     * as whole words, which makes "add 2 paneer tikka please" resolve to
     * <em>Paneer Tikka</em> without any hard-coded aliases.</p>
     */
    public Optional<MenuItem> findBestMatch(String sentence) {
        if (sentence == null || sentence.isBlank()) {
            return Optional.empty();
        }
        String text = normalize(sentence);

        MenuItem best = null;
        int bestScore = 0;

        for (MenuItem item : repository.findAll()) {
            int score = scoreName(item.getName(), text);
            if (score > bestScore) {
                bestScore = score;
                best = item;
            }
        }
        return bestScore >= 3 ? Optional.ofNullable(best) : Optional.empty();
    }

    private static int scoreName(String name, String sentence) {
        int score = 0;
        for (String token : normalize(name).split(" ")) {
            if (token.length() < 3 || STOP_WORDS.contains(token)) {
                continue;
            }
            if (Pattern.compile("\\b" + Pattern.quote(token) + "\\b").matcher(sentence).find()) {
                score += 3;
            } else if (token.length() >= 4 && sentence.contains(token)) {
                score += 1;
            }
        }
        return score;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", " ")
                .strip()
                .replaceAll("\\s+", " ");
    }
}
