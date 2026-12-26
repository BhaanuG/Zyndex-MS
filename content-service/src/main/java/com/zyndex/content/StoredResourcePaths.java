package com.zyndex.content;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Resolve database file references only within the configured upload root. */
final class StoredResourcePaths {
    private StoredResourcePaths() {}

    static Path existingFile(Path configuredRoot, String reference) {
        try {
            Path root = configuredRoot.toRealPath();
            if (reference == null || reference.isBlank()) throw invalid();
            String portable = reference.replace('\\', '/');
            if (portable.startsWith("/") || portable.matches("^[A-Za-z]:.*")) throw invalid();
            if (portable.startsWith("uploads/")) portable = portable.substring("uploads/".length());
            Path relative = Path.of(portable);
            if (relative.isAbsolute() || relative.toString().isBlank()) throw invalid();
            for (Path segment : relative) {
                if (segment.toString().equals("..") || segment.toString().equals(".")) throw invalid();
            }
            return regularFile(root, root.resolve(relative));
        } catch (InvalidPathException ex) {
            throw invalid();
        } catch (IOException ex) {
            throw missing();
        }
    }

    private static Path regularFile(Path root, Path candidate) throws IOException {
        if (!candidate.normalize().startsWith(root)) throw invalid();
        Path real = candidate.toRealPath();
        if (!real.startsWith(root) || !Files.isRegularFile(real, LinkOption.NOFOLLOW_LINKS)) throw invalid();
        return real;
    }

    static Path previewPath(Path configuredRoot, Path source, String name) {
        try {
            Path root = configuredRoot.toRealPath();
            Path parent = source.getParent().toRealPath();
            Path target = parent.resolve(name).normalize();
            if (!parent.startsWith(root) || !target.getParent().equals(parent)) throw invalid();
            if (Files.isSymbolicLink(target)) throw invalid();
            return target;
        } catch (IOException ex) {
            throw missing();
        }
    }

    static Path validatePreview(Path configuredRoot, Path target) {
        try {
            if (Files.isSymbolicLink(target)) throw invalid();
            return regularFile(configuredRoot.toRealPath(), target);
        } catch (IOException ex) {
            throw missing();
        }
    }

    static void writePreview(Path configuredRoot, Path target, PDDocument document) throws IOException {
        Path root = configuredRoot.toRealPath();
        Path parent = target.getParent().toRealPath();
        if (!parent.startsWith(root) || !target.getParent().equals(parent) || Files.isSymbolicLink(target)) {
            throw invalid();
        }
        Path temporary = Files.createTempFile(parent, ".preview-", ".pdf");
        try {
            document.save(temporary.toFile());
            Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static ApiException invalid() {
        return new ApiException(HttpStatus.NOT_FOUND, "Resource file is missing from the server.");
    }

    private static ApiException missing() {
        return invalid();
    }
}
