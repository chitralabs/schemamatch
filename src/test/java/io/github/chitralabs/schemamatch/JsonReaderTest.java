package io.github.chitralabs.schemamatch;

import io.github.chitralabs.schemamatch.reader.DatasetReader.Dataset;
import io.github.chitralabs.schemamatch.reader.JsonReader;
import io.github.chitralabs.schemamatch.exception.ReaderException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class JsonReaderTest {

    private final JsonReader reader = new JsonReader();

    @Test
    void readsBasicJsonArray() {
        Dataset ds = reader.read(getFixture("baseline.json"));
        assertEquals(4, ds.getHeaders().size());
        assertEquals(3, ds.getRowCount());
        assertTrue(ds.getHeaders().contains("product"));
    }

    @Test
    void emptyArray_returnsEmptyDataset(@TempDir Path tmp) throws IOException {
        Path file = write(tmp, "empty.json", "[]");
        Dataset ds = reader.read(file.toString());
        assertTrue(ds.getHeaders().isEmpty());
        assertEquals(0, ds.getRowCount());
    }

    @Test
    void nullValues_representedAsEmptyString(@TempDir Path tmp) throws IOException {
        Path file = write(tmp, "nulls.json",
                "[{\"id\":\"1\",\"name\":null},{\"id\":\"2\",\"name\":\"Bob\"}]");
        Dataset ds = reader.read(file.toString());
        assertEquals("", ds.getRows().get(0).get(1));
        assertEquals("Bob", ds.getRows().get(1).get(1));
    }

    @Test
    void nonArrayJson_throwsReaderException(@TempDir Path tmp) throws IOException {
        Path file = write(tmp, "bad.json", "{\"key\":\"val\"}");
        assertThrows(ReaderException.class, () -> reader.read(file.toString()));
    }

    @Test
    void missingKey_inSomeObjects(@TempDir Path tmp) throws IOException {
        // Object 2 is missing the "score" key — should fill with empty string
        Path file = write(tmp, "missing.json",
                "[{\"id\":\"1\",\"score\":\"90\"},{\"id\":\"2\"}]");
        Dataset ds = reader.read(file.toString());
        assertEquals(2, ds.getHeaders().size()); // id, score
        assertEquals("", ds.getRows().get(1).get(1)); // score absent → ""
    }

    // ---- helpers --------------------------------------------------------

    private static Path write(Path dir, String name, String content) throws IOException {
        Path f = dir.resolve(name);
        Files.write(f, content.getBytes(StandardCharsets.UTF_8));
        return f;
    }

    private static String getFixture(String name) {
        return JsonReaderTest.class.getClassLoader()
                .getResource("fixtures/" + name).getPath();
    }
}
