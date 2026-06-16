package io.github.chitralabs.schemamatch;

import io.github.chitralabs.schemamatch.diff.ChangeType;
import io.github.chitralabs.schemamatch.diff.ColumnDiff;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ColumnDiffTest {

    @Test
    void addedColumn_hasCorrectChangeType() {
        ColumnDiff diff = ColumnDiff.added("new_col");
        assertEquals(ChangeType.ADDED, diff.getChangeType());
        assertEquals("new_col", diff.getActualColumnName());
        assertNull(diff.getBaselineColumnName());
    }

    @Test
    void removedColumn_hasCorrectChangeType() {
        ColumnDiff diff = ColumnDiff.removed("old_col");
        assertEquals(ChangeType.REMOVED, diff.getChangeType());
        assertEquals("old_col", diff.getBaselineColumnName());
        assertNull(diff.getActualColumnName());
    }

    @Test
    void renamedColumn_carryBothNames() {
        ColumnDiff diff = ColumnDiff.renamed("first_name", "firstName");
        assertEquals(ChangeType.RENAMED, diff.getChangeType());
        assertEquals("first_name", diff.getBaselineColumnName());
        assertEquals("firstName", diff.getActualColumnName());
    }

    @Test
    void typeChanged_carrysBothTypes() {
        ColumnDiff diff = ColumnDiff.typeChanged("score", "INTEGER", "DECIMAL");
        assertEquals(ChangeType.TYPE_CHANGED, diff.getChangeType());
        assertEquals("score", diff.getBaselineColumnName());
        assertEquals("score", diff.getActualColumnName());
        assertEquals("INTEGER", diff.getBaselineType());
        assertEquals("DECIMAL", diff.getActualType());
    }

    @Test
    void equals_andHashCode_areConsistent() {
        ColumnDiff a = ColumnDiff.added("col");
        ColumnDiff b = ColumnDiff.added("col");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void toString_containsChangeType() {
        ColumnDiff diff = ColumnDiff.removed("x");
        assertTrue(diff.toString().contains("REMOVED"));
    }
}
