package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MyHeapTest {
    @Test
    void allocateStartsAtOneAndIncrements() throws ADTException {
        MyHeap heap = new MyHeap();
        int addr1 = heap.allocate(new IntValue(10));
        int addr2 = heap.allocate(new IntValue(20));

        assertEquals(1, addr1);
        assertEquals(2, addr2);
        assertTrue(heap.isDefined(1));
        assertFalse(heap.isDefined(0));
        assertEquals(new IntValue(10), heap.get(1));
        assertEquals(new IntValue(20), heap.get(2));
    }

    @Test
    void updateAndMissingAddressBehavior() throws ADTException {
        MyHeap heap = new MyHeap();
        int addr = heap.allocate(new IntValue(10));
        heap.update(addr, new IntValue(30));

        assertEquals(new IntValue(30), heap.get(addr));
        assertThrows(ADTException.class, () -> heap.get(99));
        assertThrows(ADTException.class, () -> heap.update(99, new IntValue(1)));
    }

    @Test
    void setContentReplacesEntriesAndGetContentIsImmutable() throws ADTException {
        MyHeap heap = new MyHeap();
        heap.allocate(new IntValue(10));
        heap.allocate(new IntValue(20));

        Map<Integer, IValue> replacement = Map.of(2, new IntValue(99));
        heap.setContent(replacement);

        assertFalse(heap.isDefined(1));
        assertEquals(new IntValue(99), heap.get(2));
        assertThrows(UnsupportedOperationException.class, () -> heap.getContent().put(3, new IntValue(5)));
    }
}