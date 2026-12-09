package interpreter.controller;

import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GarbageCollectorTest {
    @Test
    void safeGarbageCollectorKeepsTransitiveReferencesAndDropsUnreachable() {
        List<IValue> symValues = List.of(
                new RefValue(1, new RefType(new IntType())),
                new IntValue(42)
        );
        Map<Integer, IValue> heap = Map.of(
                1, new RefValue(2, new IntType()),
                2, new IntValue(20),
                3, new IntValue(99)
        );

        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(symValues);
        assertEquals(Set.of(1), roots);

        Map<Integer, IValue> unsafeCleaned = GarbageCollector.unsafeGarbageCollector(roots, heap);
        assertEquals(Set.of(1), unsafeCleaned.keySet());

        Map<Integer, IValue> safeCleaned = GarbageCollector.safeGarbageCollector(roots, heap);
        assertEquals(Set.of(1, 2), safeCleaned.keySet());
        assertFalse(safeCleaned.containsKey(3));
    }

    @Test
    void safeGarbageCollectorHandlesCyclesWithoutLooping() {
        Set<Integer> roots = Set.of(1);
        Map<Integer, IValue> heap = Map.of(
                1, new RefValue(2, new RefType(new IntType())),
                2, new RefValue(1, new RefType(new IntType())),
                3, new IntValue(50)
        );

        Map<Integer, IValue> safeCleaned = GarbageCollector.safeGarbageCollector(roots, heap);
        assertEquals(Set.of(1, 2), safeCleaned.keySet());
    }
}