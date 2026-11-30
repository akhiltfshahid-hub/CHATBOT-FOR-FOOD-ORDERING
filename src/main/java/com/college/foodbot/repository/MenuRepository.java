package com.college.foodbot.repository;

import com.college.foodbot.model.MenuItem;

import java.util.List;
import java.util.Optional;

/**
 * Read/write contract for the menu.
 *
 * <p><b>OOP concept: interface + dependency inversion.</b> Services depend on
 * this contract, not on the JSON file, so the storage can be swapped for a
 * database later without touching business logic.</p>
 */
public interface MenuRepository {

    List<MenuItem> findAll();

    Optional<MenuItem> findById(String id);

    void saveAll(List<MenuItem> items);

    void updateAvailability(String id, boolean available);
}
