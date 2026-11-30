package com.college.foodbot.repository;

import com.college.foodbot.error.StorageException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Shared JSON file plumbing: one configured {@link ObjectMapper} and safe,
 * atomic file writes.
 *
 * <p>Writes go to a temporary file first and are then moved into place, so a
 * crash mid-write can never leave a half-written menu or order file.</p>
 */
public final class JsonSupport {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    private JsonSupport() {
    }

    public static ObjectMapper mapper() {
        return MAPPER;
    }

    /** Reads a JSON file, returning {@code null} when it is missing or empty. */
    public static <T> T read(Path file, TypeReference<T> type) {
        try {
            if (!Files.exists(file) || Files.size(file) == 0) {
                return null;
            }
            return MAPPER.readValue(file.toFile(), type);
        } catch (IOException e) {
            throw new StorageException("Could not read " + file, e);
        }
    }

    /**
     * Atomically writes {@code value} as pretty-printed JSON using the declared
     * type. The explicit type matters for polymorphic collections: without it
     * Jackson would infer the runtime class and omit the {@code kind}
     * discriminator.
     */
    public static void write(Path file, Object value, TypeReference<?> declaredType) {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            MAPPER.writerFor(declaredType)
                    .withDefaultPrettyPrinter()
                    .writeValue(tmp.toFile(), value);
            try {
                Files.move(tmp, file,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new StorageException("Could not write " + file, e);
        }
    }
}
