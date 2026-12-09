package interpreter.model.adt;

import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MyHeapConcurrencyTest {
    @Test
    void concurrentAllocationsGetDistinctAddresses() throws Exception {
        int allocationCount = 10_000;
        IHeap heap = new MyHeap();
        ExecutorService executor = Executors.newFixedThreadPool(8);
        try {
            List<Future<Integer>> futures = new ArrayList<>();
            for (int i = 0; i < allocationCount; i++) {
                int value = i;
                futures.add(executor.submit(() -> heap.allocate(new IntValue(value))));
            }

            Set<Integer> addresses = new HashSet<>();
            for (Future<Integer> future : futures) {
                assertTrue(addresses.add(future.get()));
            }

            assertEquals(allocationCount, addresses.size());
            assertEquals(allocationCount, heap.getContent().size());
        } finally {
            executor.shutdownNow();
        }
    }
}
