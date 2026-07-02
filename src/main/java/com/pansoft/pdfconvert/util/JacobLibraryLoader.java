package com.pansoft.pdfconvert.util;

import com.jacob.com.LibraryLoader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

public final class JacobLibraryLoader {
    private static final AtomicBoolean LOADED = new AtomicBoolean(false);
    private static final String LIB_RESOURCE_X64 = "lib/jacob-1.18-x64.dll";
    private static final String JACOB_DLL_PATH_PROPERTY = "jacob.dll.path";

    private JacobLibraryLoader() {
    }

    public static void loadJacobLibrary() {
        if (LOADED.get()) {
            return;
        }
        synchronized (JacobLibraryLoader.class) {
            if (LOADED.get()) {
                return;
            }
            String resourcePath = resolveLibraryResource();
            Path libraryPath = resolveLibraryPath(resourcePath);
            System.setProperty(JACOB_DLL_PATH_PROPERTY, libraryPath.toAbsolutePath().toString());
            LibraryLoader.loadJacobLibrary();
            LOADED.set(true);
        }
    }

    private static String resolveLibraryResource() {
        String osArch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        if (!osArch.contains("64")) {
            throw new IllegalStateException("Only 64-bit Windows is supported by the bundled jacob library.");
        }
        return LIB_RESOURCE_X64;
    }

    private static Path resolveLibraryPath(String resourcePath) {
        String fileName = resourcePath.substring(resourcePath.lastIndexOf('/') + 1);
        for (Path candidate : getInstalledLibraryCandidates(fileName)) {
            if (Files.exists(candidate)) {
                return candidate;
            }
        }
        return extractLibrary(resourcePath);
    }

    private static List<Path> getInstalledLibraryCandidates(String fileName) {
        List<Path> candidates = new ArrayList<Path>();
        addCandidate(candidates, System.getProperty("catalina.base"), "bin", fileName);
        addCandidate(candidates, System.getProperty("catalina.home"), "bin", fileName);
        addCandidate(candidates, System.getProperty("java.home"), "bin", fileName);

        String javaHome = System.getProperty("java.home");
        if (javaHome != null && !javaHome.trim().isEmpty()) {
            Path javaHomePath = Paths.get(javaHome);
            Path javaHomeParent = javaHomePath.getParent();
            if (javaHomeParent != null) {
                candidates.add(javaHomeParent.resolve("bin").resolve(fileName));
            }
        }
        return candidates;
    }

    private static void addCandidate(List<Path> candidates, String root, String child, String fileName) {
        if (root != null && !root.trim().isEmpty()) {
            candidates.add(Paths.get(root, child, fileName));
        }
    }

    private static Path extractLibrary(String resourcePath) {
        String fileName = resourcePath.substring(resourcePath.lastIndexOf('/') + 1);
        Path targetDir = Paths.get(System.getProperty("java.io.tmpdir"), "pdfconvert-native");
        Path targetFile = targetDir.resolve(fileName);
        try {
            Files.createDirectories(targetDir);
            try (InputStream inputStream = JacobLibraryLoader.class.getClassLoader().getResourceAsStream(resourcePath)) {
                if (inputStream == null) {
                    throw new IllegalStateException("Bundled jacob library not found: " + resourcePath);
                }
                Files.copy(inputStream, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }
            targetFile.toFile().deleteOnExit();
            return targetFile;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to extract jacob library from classpath.", e);
        }
    }
}
