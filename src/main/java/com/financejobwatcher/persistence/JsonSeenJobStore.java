package com.financejobwatcher.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.financejobwatcher.domain.model.JobIdentity;
import com.financejobwatcher.domain.port.SeenJobStore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class JsonSeenJobStore implements SeenJobStore {

    private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() {
    };

    private final Path file;
    private final ObjectMapper objectMapper;

    public JsonSeenJobStore(Path file) {
        this(file, new ObjectMapper());
    }

    JsonSeenJobStore(Path file, ObjectMapper objectMapper) {
        this.file = file;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean contains(JobIdentity identity) {
        return readKeys().contains(storageKey(identity));
    }

    @Override
    public void markSeen(JobIdentity identity) {
        Set<String> keys = readKeys();
        if (keys.add(storageKey(identity))) {
            writeKeys(keys);
        }
    }

    private Set<String> readKeys() {
        if (Files.notExists(file)) {
            return new LinkedHashSet<>();
        }
        try {
            return new LinkedHashSet<>(objectMapper.readValue(file.toFile(), STRING_LIST));
        } catch (IOException | RuntimeException exception) {
            throw new SeenJobStoreException("Could not read seen job store: " + file, exception);
        }
    }

    private void writeKeys(Set<String> keys) {
        Path parent = file.toAbsolutePath().getParent();
        Path temporary = parent.resolve(file.getFileName() + ".tmp");
        try {
            Files.createDirectories(parent);
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(temporary.toFile(), keys);
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (java.nio.file.AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            deleteQuietly(temporary);
            throw new SeenJobStoreException("Could not write seen job store: " + file, exception);
        }
    }

    private static String storageKey(JobIdentity identity) {
        return identity.source().name() + "|" + identity.key();
    }

    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // Keep the original persistence exception.
        }
    }
}

