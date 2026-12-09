package interpreter.model.exp;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.ExpressionException;
import interpreter.model.adt.IDictionary;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;
import interpreter.model.adt.IHeap;
public record ReadHeapExp(IExp exp) implements IExp {
    @Override
    public IValue eval(IDictionary<String, IValue> tbl, IHeap heap) throws ExpressionException, ADTException {
        IValue val = exp.eval(tbl, heap);
        if (!(val instanceof RefValue ref)) {
            throw new ExpressionException("rH: " + exp + " is not a reference");
        }
        if (!heap.isDefined(ref.address())) {
            throw new ExpressionException("rH: address " + ref.address() + " is not in the heap");
        }
        return heap.get(ref.address());
    }

    @Override
    public String toString() {
        return "rH(" + exp + ")";
    }
}