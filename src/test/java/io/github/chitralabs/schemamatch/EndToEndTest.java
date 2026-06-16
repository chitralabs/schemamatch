package io.github.chitralabs.schemamatch;

import io.github.chitralabs.schemamatch.diff.ChangeType;
import io.github.chitralabs.schemamatch.diff.RowDiff;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * End-to-end tests that exercise the full pipeline:
 * file read → diff engine → result assertions.
 */
class EndToEndTest {

    @Test
    void identicalCsvFiles_returnZeroDiffs() {
        DiffResult r = SchemaMatcher.diff(fixture("identical_a.csv"), fixture("identical_b.csv"));
        assertTrue(r.isIdentical(), "Identical files should produce zero diffs");
        assertEquals(0, r.getColumnDiffCount());
        assertEquals(0, r.getRowDiffCount());
    }

    @Test
    void divergingCsvFiles_detectRowModifications() {
        DiffResult r = SchemaMatcher.diff(fixture("baseline_simple.csv"), fixture("actual_simple.csv"));

        assertFalse(r.isIdentical());

        // Row 2 (Bob): age changed 25→26, department unchanged, score unchanged
        // Row 3 (Carol): score changed 92.3→99.9
        // Row 5 (Eve): department changed Marketing→Finance
        // Row 11 (Kira): inserted
        long modifiedCount = r.getRowDiffs().stream()
                .filter(rd -> rd.getChangeType() == ChangeType.MODIFIED)
                .count();
        assertTrue(modifiedCount >= 2, "Expected at least 2 modified rows, got: " + modifiedCount);

        long insertedCount = r.getRowDiffs().stream()
                .filter(rd -> rd.getChangeType() == ChangeType.INSERTED)
                .count();
        assertEquals(1, insertedCount, "Expected exactly 1 inserted row (Kira)");
    }

    @Test
    void keyColumnDiff_matchesByKey() {
        DiffResult r = SchemaMatcher.options()
                .keyColumn("id")
                .diff(fixture("baseline_simple.csv"), fixture("actual_simple.csv"));

        assertFalse(r.isIdentical());

        // Row with id=2 (Bob) should show modification
        List<RowDiff> modified = r.getRowDiffs().stream()
                .filter(rd -> rd.getChangeType() == ChangeType.MODIFIED)
                .collect(java.util.stream.Collectors.toList());
        assertTrue(modified.stream().anyMatch(rd -> "2".equals(rd.getKeyValue())),
                "Expected key=2 (Bob) to be in modified rows");

        // Row with id=11 (Kira) should be inserted
        assertTrue(r.getRowDiffs().stream()
                .anyMatch(rd -> rd.getChangeType() == ChangeType.INSERTED
                             && "11".equals(rd.getKeyValue())),
                "Expected key=11 (Kira) to be inserted");
    }

    @Test
    void jsonDiff_detectsChangedAndInserted() {
        DiffResult r = SchemaMatcher.options()
                .keyColumn("id")
                .diff(fixture("baseline.json"), fixture("actual.json"));

        assertFalse(r.isIdentical());

        // id=2: price changed 14.99→15.99
        assertTrue(r.getRowDiffs().stream()
                .anyMatch(rd -> rd.getChangeType() == ChangeType.MODIFIED
                             && "2".equals(rd.getKeyValue())),
                "Expected id=2 to be modified");

        // id=3 deleted, id=4 inserted
        long deleted  = r.getRowDiffs().stream().filter(rd -> rd.getChangeType() == ChangeType.DELETED).count();
        long inserted = r.getRowDiffs().stream().filter(rd -> rd.getChangeType() == ChangeType.INSERTED).count();
        assertTrue(deleted >= 1);
        assertTrue(inserted >= 1);
    }

    @Test
    void htmlReport_isGeneratedWithoutError(@TempDir Path tmp) {
        String report = tmp.resolve("report.html").toString();
        SchemaMatcher.diff(fixture("baseline_simple.csv"), fixture("actual_simple.csv"))
                     .report(report);
        assertTrue(java.nio.file.Files.exists(java.nio.file.Paths.get(report)));
        // Minimal content check
        try {
            String content = java.nio.file.Files.readString(java.nio.file.Paths.get(report));
            assertTrue(content.contains("schemamatch"), "HTML should mention library name");
            assertTrue(content.contains("<table>"), "HTML should contain a table");
        } catch (java.io.IOException e) {
            fail("Could not read report file: " + e.getMessage());
        }
    }

    @Test
    void jsonReport_isGeneratedWithoutError(@TempDir Path tmp) {
        String report = tmp.resolve("report.json").toString();
        SchemaMatcher.diff(fixture("baseline_simple.csv"), fixture("actual_simple.csv"))
                     .report(report);
        assertTrue(java.nio.file.Files.exists(java.nio.file.Paths.get(report)));
        try {
            String content = java.nio.file.Files.readString(java.nio.file.Paths.get(report));
            assertTrue(content.contains("\"identical\""), "JSON should have identical field");
        } catch (java.io.IOException e) {
            fail("Could not read report file: " + e.getMessage());
        }
    }

    @Test
    void toleranceOption_suppressesSmallNumericDifferences(@TempDir Path tmp) throws Exception {
        // Write two CSVs where scores differ by < 1%
        Path base = tmp.resolve("b.csv");
        Path act  = tmp.resolve("a.csv");
        write(base, "id,score\n1,100.00\n2,50.00\n");
        write(act,  "id,score\n1,100.50\n2,50.25\n");  // 0.5% diff

        DiffResult strict = SchemaMatcher.diff(base.toString(), act.toString());
        assertFalse(strict.isIdentical(), "Should detect diff without tolerance");

        DiffResult lenient = SchemaMatcher.options()
                .tolerance(0.01) // 1%
                .diff(base.toString(), act.toString());
        assertTrue(lenient.isIdentical(), "Should be identical within 1% tolerance");
    }

    // ---- helpers --------------------------------------------------------

    private static String fixture(String name) {
        return EndToEndTest.class.getClassLoader()
                .getResource("fixtures/" + name).getPath();
    }

    private static void write(Path p, String content) throws Exception {
        java.nio.file.Files.write(p, content.getBytes());
    }
}
