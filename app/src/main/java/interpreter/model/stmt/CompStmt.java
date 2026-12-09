package interpreter.model.stmt;

import java.util.Optional;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.StatementException;
import interpreter.model.adt.IStack;
import interpreter.model.PrgState;

public record CompStmt(IStmt first, IStmt second) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws StatementException, ExpressionException, ADTException {
        IStack<IStmt> stack = state.getExeStack();
        stack.push(second);
        stack.push(first);
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "(" + first.toString() + ";" + second.toString() + ")";
    }
}