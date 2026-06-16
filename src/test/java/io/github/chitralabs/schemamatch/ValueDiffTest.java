package io.github.chitralabs.schemamatch;

import io.github.chitralabs.schemamatch.diff.ChangeType;
import io.github.chitralabs.schemamatch.diff.ValueDiff;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValueDiffTest {

    @Test
    void changed_isChangedTrue() {
        ValueDiff vd = ValueDiff.changed("score", "90", "95");
        assertTrue(vd.isChanged());
        assertEquals(ChangeType.CHANGED, vd.getChangeType());
        assertEquals("90", vd.getBaselineValue());
        assertEquals("95", vd.getActualValue());
        assertEquals("score", vd.getColumnName());
    }

    @Test
    void equal_isChangedFalse() {
        ValueDiff vd = ValueDiff.equal("name", "Alice");
        assertFalse(vd.isChanged());
        assertEquals(ChangeType.EQUAL, vd.getChangeType());
        assertEquals("Alice", vd.getBaselineValue());
        assertEquals("Alice", vd.getActualValue());
    }

    @Test
    void equals_andHashCode() {
        ValueDiff a = ValueDiff.changed("col", "old", "new");
        ValueDiff b = ValueDiff.changed("col", "old", "new");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void toString_containsColumnName() {
        ValueDiff vd = ValueDiff.changed("price", "9.99", "10.99");
        assertTrue(vd.toString().contains("price"));
    }
}
