package interpreter.model.exp;

import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.value.IValue;

public record ValueExp(IValue e) implements IExp {
    @Override
    public IValue eval(IDictionary<String, IValue> tbl, IHeap heap) {
        return e;
    }

    @Override
    public String toString() {
        return e.toString();
    }
}