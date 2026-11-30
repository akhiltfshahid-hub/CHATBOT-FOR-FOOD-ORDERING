package com.college.foodbot.repository;

import com.college.foodbot.error.NotFoundException;
import com.college.foodbot.model.MenuItem;
import com.fasterxml.jackson.core.type.TypeReference;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JSON-file implementation of {@link MenuRepository}.
 *
 * <p>Loads {@code menu.json} on startup. If the file is missing or empty the
 * seed menu is written first, so a fresh clone is immediately usable.</p>
 *
 * <p><b>OOP concepts: interface implementation + encapsulation.</b> The mutable
 * list is private; every public method is synchronised and hands out copies.</p>
 */
public class JsonMenuRepository implements MenuRepository {

    private static final TypeReference<List<MenuItem>> MENU_TYPE = new TypeReference<>() {
    };

    private final Path file;
    private final List<MenuItem> items = new ArrayList<>();

    public JsonMenuRepository(Path dataDir) {
        this(dataDir, MenuSeeder.defaultMenu());
    }

    /** Test-friendly constructor allowing an explicit seed. */
    public JsonMenuRepository(Path dataDir, List<MenuItem> seed) {
        this.file = dataDir.resolve("menu.json");
        List<MenuItem> loaded = JsonSupport.read(file, MENU_TYPE);
        if (loaded == null || loaded.isEmpty()) {
            items.addAll(seed);
            persist();
        } else {
            items.addAll(loaded);
        }
    }

    @Override
    public synchronized List<MenuItem> findAll() {
        return List.copyOf(items);
    }

    @Override
    public synchronized Optional<MenuItem> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return items.stream().filter(item -> item.getId().equals(id)).findFirst();
    }

    @Override
    public synchronized void saveAll(List<MenuItem> updated) {
        if (updated == null || updated.isEmpty()) {
            throw new IllegalArgumentException("Menu must not be empty");
        }
        items.clear();
        items.addAll(updated);
        persist();
    }

    @Override
    public synchronized void updateAvailability(String id, boolean available) {
        MenuItem item = findById(id)
                .orElseThrow(() -> new NotFoundException("No menu item with id " + id));
        item.setAvailable(available);
        persist();
    }

    private void persist() {
        JsonSupport.write(file, items, MENU_TYPE);
    }
}
