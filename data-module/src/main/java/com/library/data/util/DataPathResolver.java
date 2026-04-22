package com.library.data.util;

import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Resolves a stable data directory for the application's JSON files.
 */
public final class DataPathResolver {

    private static final String DATA_DIR_PROPERTY = "library.data.dir";
    private static final String FALLBACK_DIR_NAME = ".library-system/data";

    private DataPathResolver() {
    }

    public static String resolve(String fileName) {
        return resolveDataDirectory().resolve(fileName).toString();
    }

    private static Path resolveDataDirectory() {
        String configuredDir = System.getProperty(DATA_DIR_PROPERTY);
        if (configuredDir != null && !configuredDir.isBlank()) {
            return Paths.get(configuredDir).toAbsolutePath().normalize();
        }

        Path projectRoot = findProjectRoot(Paths.get("").toAbsolutePath().normalize());
        if (projectRoot == null) {
            projectRoot = findProjectRoot(resolveCodeSourceLocation());
        }

        if (projectRoot != null) {
            return projectRoot.resolve("data").toAbsolutePath().normalize();
        }

        return Paths.get(System.getProperty("user.home"), FALLBACK_DIR_NAME)
                .toAbsolutePath()
                .normalize();
    }

    private static Path resolveCodeSourceLocation() {
        try {
            Path location = Paths.get(DataPathResolver.class.getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI());
            return Files.isRegularFile(location) ? location.getParent() : location;
        } catch (URISyntaxException | NullPointerException ex) {
            return null;
        }
    }

    private static Path findProjectRoot(Path start) {
        Path current = start;
        while (current != null) {
            if (Files.exists(current.resolve("pom.xml"))
                    && Files.isDirectory(current.resolve("data-module"))
                    && Files.isDirectory(current.resolve("communication-module"))
                    && Files.isDirectory(current.resolve("frontend-module"))) {
                return current;
            }
            current = current.getParent();
        }
        return null;
    }
}
