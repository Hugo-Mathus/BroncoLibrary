package com.broncolibrary.repository;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public final class FileStorage {
    private final Path filePath;
    public FileStorage(Path path) { filePath = path.toAbsolutePath(); }

    public boolean exists() { return Files.exists(filePath); }

    public String read() {
        try { return Files.readString(filePath, StandardCharsets.UTF_8); }
        catch (IOException e) { throw new UncheckedIOException("Cannot read library data.", e); }
    }

    public void write(String content) {
        Path temp = null;
        try {
            Files.createDirectories(filePath.getParent());
            temp = Files.createTempFile(filePath.getParent(), "library-", ".tmp");
            Files.writeString(temp, content, StandardCharsets.UTF_8);
            try {
                Files.move(temp, filePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, filePath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot save library data.", e);
        } finally {
            if (temp != null) {
                try { Files.deleteIfExists(temp); } catch (IOException ignored) { }
            }
        }
    }
}
