package br.com.japa.dbzur.core.content;

import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class MechanicsCatalogResourcesTest {
    @Test
    void parsesEveryCommittedMechanicDefinitionWithTheRuntimeParser() throws IOException {
        Path root = Path.of("src/main/resources/data/dbzur/dbzur");
        assertTrue(Files.isDirectory(root));

        Map<String, Integer> counts = new HashMap<>();
        int total = 0;

        try (Stream<Path> paths = Files.walk(root)) {
            for (Path file : paths.filter(path -> path.toString().endsWith(".json")).toList()) {
                Path relative = root.relativize(file);
                String category = relative.getName(0).toString();
                String resourcePath = relative.toString()
                    .replace(file.getFileSystem().getSeparator(), "/")
                    .replaceFirst("\\.json$", "");
                ResourceLocation id = new ResourceLocation("dbzur", resourcePath);

                try (var reader = Files.newBufferedReader(file)) {
                    MechanicDefinition.parse(
                        category,
                        id,
                        JsonParser.parseReader(reader).getAsJsonObject()
                    );
                }

                counts.merge(category, 1, Integer::sum);
                total++;
            }
        }

        assertEquals(896, total);
        assertEquals(Map.ofEntries(
            Map.entry("races", 24),
            Map.entry("classes", 24),
            Map.entry("forms", 128),
            Map.entry("techniques", 256),
            Map.entry("planets", 64),
            Map.entry("missions", 128),
            Map.entry("masters", 64),
            Map.entry("traits", 64),
            Map.entry("wishes", 32),
            Map.entry("life_stages", 16),
            Map.entry("recipes", 64),
            Map.entry("events", 32)
        ), counts);
    }
}
