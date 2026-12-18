package com.oritong.chocomocha_core;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiBoundaryTest {
    @Test
    void apiPackageContainsNoLoaderSpecificImports() throws IOException {
        Path projectRoot = Path.of(System.getProperty("chocomocha.projectDir", "."));
        Path apiRoot = projectRoot.resolve("src/main/java/com/oritong/chocomocha_core/api");
        assertTrue(Files.isDirectory(apiRoot), "API directory should exist: " + apiRoot.toAbsolutePath());

        List<Path> javaFiles;
        try (Stream<Path> walk = Files.walk(apiRoot)) {
            javaFiles = walk.filter(path -> path.toString().endsWith(".java")).toList();
        }
        assertFalse(javaFiles.isEmpty(), "Expected API Java files");

        for (Path file : javaFiles) {
            String source = Files.readString(file, StandardCharsets.UTF_8);
            assertFalse(
                source.contains("net.minecraftforge.") || source.contains("net.neoforged."),
                "Loader-specific import found in " + file
            );
        }
    }
}
