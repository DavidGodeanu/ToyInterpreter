package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.value.IValue;

import java.util.HashMap;
import java.util.Map;

public class MyHeap implements IHeap {
    private final Map<Integer, IValue> heap;
    private int freeLocation;

    public MyHeap() {
        this.heap = new HashMap<>();
        this.freeLocation = 1;
    }

    @Override
    public int allocate(IValue value) {
        int address = freeLocation;
        freeLocation++;
        heap.put(address, value);
        return address;
    }

    @Override
    public IValue get(int address) throws ADTException {
        if (!isDefined(address)) {
            throw new ADTException("Address " + address + " is not defined in the heap.");
        }
        return heap.get(address);
    }

    @Override
    public void update(int address, IValue value) throws ADTException {
        if (!isDefined(address)) {
            throw new ADTException("Cannot update. Address " + address + " is not defined in the heap.");
        }
        heap.put(address, value);
    }

    @Override
    public boolean isDefined(int address) {
        return heap.containsKey(address);
    }

    @Override
    public Map<Integer, IValue> getContent() {
        return Map.copyOf(heap);
    }

    @Override
    public void setContent(Map<Integer, IValue> content) {
        heap.clear();
        heap.putAll(content);
    }

    @Override
    public String toString() {
        return heap.toString();
    }
}