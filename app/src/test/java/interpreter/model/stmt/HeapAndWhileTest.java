package interpreter.model.stmt;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class HeapAndWhileTest {
    private PrgState state;

    @BeforeEach
    void setUp() {
        state = PrgState.of(new NopStmt());
    }

    @Test
    void refVariableDefaultsToAddressZero() throws MyException {
        new VarDeclStmt("v", new RefType(new IntType())).execute(state);
        assertEquals(new RefValue(0, new IntType()), state.getSymTable().lookup("v"));
    }

    @Test
    void nestedRefTypeEqualityAndRefValueFormattingWork() {
        RefType refInt = new RefType(new IntType());
        RefType nested1 = new RefType(new RefType(new IntType()));
        RefType nested2 = new RefType(new RefType(new IntType()));
        RefType nestedBool = new RefType(new RefType(new BoolType()));

        assertEquals(nested1, nested2);
        assertEquals(nested1.hashCode(), nested2.hashCode());
        assertNotEquals(nested1, refInt);
        assertNotEquals(nested1, nestedBool);
        assertEquals("(1, int)", new RefValue(1, new IntType()).toString());
    }

    @Test
    void newStmtAllocatesAndUpdatesSymTable() throws MyException {
        new VarDeclStmt("v", new RefType(new IntType())).execute(state);
        assertEquals(Optional.empty(), new NewStmt("v", new ValueExp(new IntValue(20))).execute(state));

        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
        assertEquals(new IntValue(20), state.getHeap().get(1));
    }

    @Test
    void newStmtErrorsThrowStatementException() throws MyException {
        assertThrows(StatementException.class, () -> new NewStmt("missing", new ValueExp(new IntValue(1))).execute(state));

        new VarDeclStmt("x", new IntType()).execute(state);
        assertThrows(StatementException.class, () -> new NewStmt("x", new ValueExp(new IntValue(1))).execute(state));

        new VarDeclStmt("v", new RefType(new IntType())).execute(state);
        assertThrows(StatementException.class, () -> new NewStmt("v", new ValueExp(new BoolValue(true))).execute(state));
    }

    @Test
    void readHeapExpReadsValueAndThrowsOnInvalidRefOrAddress() throws MyException {
        new VarDeclStmt("x", new IntType()).execute(state);
        assertThrows(ExpressionException.class, () -> new ReadHeapExp(new VarExp("x")).eval(state.getSymTable(), state.getHeap()));

        new VarDeclStmt("v", new RefType(new IntType())).execute(state);
        assertThrows(ExpressionException.class, () -> new ReadHeapExp(new VarExp("v")).eval(state.getSymTable(), state.getHeap()));

        new NewStmt("v", new ValueExp(new IntValue(42))).execute(state);
        assertEquals(new IntValue(42), new ReadHeapExp(new VarExp("v")).eval(state.getSymTable(), state.getHeap()));
    }

    @Test
    void writeHeapStmtUpdatesValueAndThrowsOnErrors() throws MyException {
        assertThrows(StatementException.class, () -> new WriteHeapStmt("missing", new ValueExp(new IntValue(1))).execute(state));

        new VarDeclStmt("x", new IntType()).execute(state);
        assertThrows(StatementException.class, () -> new WriteHeapStmt("x", new ValueExp(new IntValue(1))).execute(state));

        new VarDeclStmt("v", new RefType(new IntType())).execute(state);
        assertThrows(StatementException.class, () -> new WriteHeapStmt("v", new ValueExp(new IntValue(1))).execute(state));

        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);
        assertThrows(StatementException.class, () -> new WriteHeapStmt("v", new ValueExp(new BoolValue(false))).execute(state));

        assertEquals(Optional.empty(), new WriteHeapStmt("v", new ValueExp(new IntValue(30))).execute(state));
        assertEquals(new IntValue(30), state.getHeap().get(1));
    }

    @Test
    void whileStmtPushesBodyAndItselfWhenTrueAndSkipsWhenFalse() throws MyException {
        state.getExeStack().pop();
        IStmt body = new PrintStmt(new ValueExp(new IntValue(1)));
        WhileStmt trueWhile = new WhileStmt(new ValueExp(new BoolValue(true)), body);

        assertEquals(Optional.empty(), trueWhile.execute(state));
        assertEquals(body, state.getExeStack().pop());
        assertEquals(trueWhile, state.getExeStack().pop());
        assertTrue(state.getExeStack().isEmpty());

        WhileStmt falseWhile = new WhileStmt(new ValueExp(new BoolValue(false)), body);
        assertEquals(Optional.empty(), falseWhile.execute(state));
        assertTrue(state.getExeStack().isEmpty());

        WhileStmt invalidWhile = new WhileStmt(new ValueExp(new IntValue(5)), body);
        assertThrows(StatementException.class, () -> invalidWhile.execute(state));
    }
}