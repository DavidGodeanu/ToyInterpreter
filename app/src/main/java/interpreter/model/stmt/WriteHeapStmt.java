package interpreter.model.stmt;

import java.util.Optional;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;
import interpreter.model.adt.IHeap;
public record WriteHeapStmt(String varName, IExp exp) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws StatementException, ExpressionException, ADTException {
        IDictionary<String, IValue> symTable = state.getSymTable();
        IHeap heap = state.getHeap();
        if (!symTable.isDefined(varName)) {
            throw new StatementException("wH: " + varName + " is not declared");
        }
        if (!(symTable.lookup(varName) instanceof RefValue ref)) {
            throw new StatementException("wH: " + varName + " is not a reference");
        }
        if (!heap.isDefined(ref.address())) {
            throw new StatementException("wH: address " + ref.address() + " is not in the heap");
        }
        IValue value = exp.eval(symTable, heap);
        if (!value.getType().equals(ref.locationType())) {
            throw new StatementException("wH: " + exp + " has type " + value.getType()
                    + ", expected " + ref.locationType());
        }
        heap.update(ref.address(), value);
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "wH(" + varName + ", " + exp + ")";
    }
}