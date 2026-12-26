package com.zyndex.content;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class StoredResourcePathsTest {
    @TempDir Path temp;

    @Test void onlyFilesInsideUploadRootCanBeResolved() throws Exception {
        Path root = Files.createDirectories(temp.resolve("uploads"));
        Path valid = Files.writeString(root.resolve("valid.txt"), "ok");
        Path outside = Files.writeString(temp.resolve("private.txt"), "private");
        assertEquals(valid.toRealPath(), StoredResourcePaths.existingFile(root, "uploads/valid.txt"));
        assertEquals(valid.toRealPath(), StoredResourcePaths.existingFile(root, "valid.txt"));
        assertThrows(ApiException.class, () -> StoredResourcePaths.existingFile(root, "../private.txt"));
        assertThrows(ApiException.class, () -> StoredResourcePaths.existingFile(root, "uploads/../private.txt"));
        assertThrows(ApiException.class, () -> StoredResourcePaths.existingFile(root, outside.toString()));
        assertThrows(ApiException.class, () -> StoredResourcePaths.existingFile(root, "C:\\private.txt"));
        Files.createSymbolicLink(root.resolve("escape.txt"), outside);
        assertThrows(ApiException.class, () -> StoredResourcePaths.existingFile(root, "escape.txt"));
        Files.createSymbolicLink(root.resolve("preview.pdf"), outside);
        assertThrows(ApiException.class, () -> StoredResourcePaths.previewPath(root, valid, "preview.pdf"));
    }
}
