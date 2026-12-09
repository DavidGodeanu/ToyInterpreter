package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {
    @Test
    void forkCreatesChildWithCopiedSymbolsAndSharedHeapOutputAndFiles() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        new VarDeclStmt("x", new IntType()).execute(parent);
        new AssignStmt("x", new ValueExp(new IntValue(7))).execute(parent);
        IStmt body = new AssignStmt("x", new ValueExp(new IntValue(9)));

        ForkStmt fork = new ForkStmt(body);
        PrgState child = fork.execute(parent).orElseThrow();

        assertNotSame(parent, child);
        assertNotEquals(parent.getId(), child.getId());
        assertNotSame(parent.getExeStack(), child.getExeStack());
        assertNotSame(parent.getSymTable(), child.getSymTable());
        assertEquals(new IntValue(7), child.getSymTable().lookup("x"));
        assertSame(parent.getOut(), child.getOut());
        assertSame(parent.getFileTable(), child.getFileTable());
        assertSame(parent.getHeap(), child.getHeap());
        assertEquals(body, child.getExeStack().toList().getFirst());

        child.oneStep();
        assertEquals(new IntValue(9), child.getSymTable().lookup("x"));
        assertEquals(new IntValue(7), parent.getSymTable().lookup("x"));
        parent.getSymTable().update("x", new IntValue(11));
        assertEquals(new IntValue(9), child.getSymTable().lookup("x"));
        assertEquals("fork(" + body + ")", fork.toString());
    }
}
