package io.github.chitralabs.schemamatch;

import io.github.chitralabs.schemamatch.diff.ChangeType;
import io.github.chitralabs.schemamatch.diff.RowDiff;
import io.github.chitralabs.schemamatch.diff.ValueDiff;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RowDiffTest {

    @Test
    void insertedRow() {
        RowDiff rd = RowDiff.inserted(5, "key-abc");
        assertEquals(ChangeType.INSERTED, rd.getChangeType());
        assertEquals(5, rd.getRowIndex());
        assertEquals("key-abc", rd.getKeyValue());
        assertTrue(rd.getValueDiffs().isEmpty());
    }

    @Test
    void deletedRow() {
        RowDiff rd = RowDiff.deleted(3, "key-xyz");
        assertEquals(ChangeType.DELETED, rd.getChangeType());
        assertEquals(3, rd.getRowIndex());
        assertEquals("key-xyz", rd.getKeyValue());
    }

    @Test
    void modifiedRow_hasValueDiffs() {
        List<ValueDiff> diffs = List.of(
                ValueDiff.changed("score", "90", "95"),
                ValueDiff.equal("name", "Alice")
        );
        RowDiff rd = RowDiff.modified(2, "1", diffs);
        assertEquals(ChangeType.MODIFIED, rd.getChangeType());
        assertEquals(2, diffs.size());
        assertEquals(1, rd.getChangedValues().size()); // only the changed one
    }

    @Test
    void modifiedRow_withNullKey() {
        RowDiff rd = RowDiff.modified(0, null, List.of(ValueDiff.changed("x", "a", "b")));
        assertNull(rd.getKeyValue());
        assertEquals(ChangeType.MODIFIED, rd.getChangeType());
    }

    @Test
    void valueDiffs_areImmutable() {
        List<ValueDiff> original = new java.util.ArrayList<>();
        original.add(ValueDiff.changed("col", "a", "b"));
        RowDiff rd = RowDiff.modified(0, null, original);
        assertThrows(UnsupportedOperationException.class,
                () -> rd.getValueDiffs().add(ValueDiff.equal("x", "y")));
    }

    @Test
    void equals_andHashCode() {
        RowDiff a = RowDiff.deleted(1, "k");
        RowDiff b = RowDiff.deleted(1, "k");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
