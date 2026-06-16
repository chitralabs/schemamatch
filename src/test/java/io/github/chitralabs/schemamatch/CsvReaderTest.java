package io.github.chitralabs.schemamatch;

import io.github.chitralabs.schemamatch.reader.CsvReader;
import io.github.chitralabs.schemamatch.reader.DatasetReader.Dataset;
import io.github.chitralabs.schemamatch.exception.ReaderException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CsvReaderTest {

    private final CsvReader reader = new CsvReader();

    @Test
    void readsFixture_simpleBaseline() {
        String path = getFixture("baseline_simple.csv");
        Dataset ds = reader.read(path);
        assertEquals(5, ds.getHeaders().size());
        assertEquals(10, ds.getRowCount());
        assertEquals("id", ds.getHeaders().get(0));
        assertEquals("Alice", ds.getRows().get(0).get(1));
    }

    @Test
    void identicalFiles_readCorrectly() {
        Dataset a = reader.read(getFixture("identical_a.csv"));
        Dataset b = reader.read(getFixture("identical_b.csv"));
        assertEquals(a.getHeaders(), b.getHeaders());
        assertEquals(a.getRows(), b.getRows());
    }

    @Test
    void quotedFields_embeddedComma(@TempDir Path tmp) throws IOException {
        Path file = tmp.resolve("quoted.csv");
        try (PrintWriter pw = new PrintWriter(file.toFile())) {
            pw.println("name,address,score");
            pw.println("Alice,\"123 Main St, Apt 4\",95");
            pw.println("Bob,Home,87");
        }
        Dataset ds = reader.read(file.toString());
        assertEquals(2, ds.getRowCount());
        assertEquals("123 Main St, Apt 4", ds.getRows().get(0).get(1));
    }

    @Test
    void emptyFile_returnsEmptyDataset(@TempDir Path tmp) throws IOException {
        Path file = tmp.resolve("empty.csv");
        file.toFile().createNewFile();
        Dataset ds = reader.read(file.toString());
        assertTrue(ds.getHeaders().isEmpty());
        assertEquals(0, ds.getRowCount());
    }

    @Test
    void singleRowFile_headerOnly(@TempDir Path tmp) throws IOException {
        Path file = tmp.resolve("header_only.csv");
        try (PrintWriter pw = new PrintWriter(file.toFile())) {
            pw.println("col1,col2,col3");
        }
        Dataset ds = reader.read(file.toString());
        assertEquals(3, ds.getHeaders().size());
        assertEquals(0, ds.getRowCount());
    }

    @Test
    void escapedDoubleQuotes(@TempDir Path tmp) throws IOException {
        Path file = tmp.resolve("escaped.csv");
        try (PrintWriter pw = new PrintWriter(file.toFile())) {
            pw.println("id,quote");
            pw.println("1,\"He said \"\"hello\"\" to her\"");
        }
        Dataset ds = reader.read(file.toString());
        assertEquals("He said \"hello\" to her", ds.getRows().get(0).get(1));
    }

    @Test
    void tabDelimiter_tsvFile(@TempDir Path tmp) throws IOException {
        Path file = tmp.resolve("data.tsv");
        try (PrintWriter pw = new PrintWriter(file.toFile())) {
            pw.println("a\tb\tc");
            pw.println("1\t2\t3");
        }
        Dataset ds = new CsvReader('\t').read(file.toString());
        assertEquals(3, ds.getHeaders().size());
        assertEquals(List.of("1", "2", "3"), ds.getRows().get(0));
    }

    @Test
    void nonExistentFile_throwsReaderException() {
        assertThrows(ReaderException.class, () -> reader.read("/no/such/file.csv"));
    }

    // ---- helpers ---------------------------------------------------------

    private static java.util.List<String> List(String... items) {
        return java.util.Arrays.asList(items);
    }

    private static String getFixture(String name) {
        return CsvReaderTest.class.getClassLoader()
                .getResource("fixtures/" + name).getPath();
    }
}
