package com.med.usersapi;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** Vérifie la règle de l'hexagone : le domaine et l'application ne dépendent d'aucun framework. */
class HexagonalArchitectureTest {

    private static final Path ROOT = Path.of("src/main/java/com/med/usersapi");

    @Test
    void domainAndApplicationAreFrameworkFree() throws IOException {
        for (String layer : List.of("domain", "application")) {
            try (Stream<Path> files = Files.walk(ROOT.resolve(layer))) {
                files.filter(p -> p.toString().endsWith(".java")).forEach(p -> {
                    String source = read(p);
                    assertThat(source).as(p.toString())
                            .doesNotContain("import org.springframework")
                            .doesNotContain("import jakarta.persistence")
                            .doesNotContain("import io.jsonwebtoken")
                            .doesNotContain("import net.datafaker")
                            .doesNotContain("com.med.usersapi.infrastructure");
                });
            }
        }
    }

    @Test
    void domainDoesNotDependOnApplication() throws IOException {
        try (Stream<Path> files = Files.walk(ROOT.resolve("domain"))) {
            files.filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> assertThat(read(p)).as(p.toString()).doesNotContain("com.med.usersapi.application"));
        }
    }

    private static String read(Path p) {
        try {
            return Files.readString(p);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
