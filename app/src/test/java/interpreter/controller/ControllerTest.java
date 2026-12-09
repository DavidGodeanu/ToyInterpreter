package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ArithExp;
import interpreter.model.exp.ArithOp;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.RelOp;
import interpreter.model.exp.RelationalExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.AssignStmt;
import interpreter.model.stmt.CompStmt;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.NewStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.stmt.WhileStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.IRepository;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {
    @TempDir
    Path dir;

    private PrgState runSilently(IStmt program) throws MyException, InterruptedException {
        PrgState state = PrgState.of(program);
        IRepository repo = new Repository(state, dir.resolve("log.txt").toString());
        Controller ctrl = new Controller(repo, false);
        ctrl.allStep();
        return state;
    }

    @Test
    void testOneStepEmptyStackThrows() throws MyException {
        PrgState state = PrgState.of(new PrintStmt(new ValueExp(new IntValue(1))));

        state.oneStep();
        var ex = assertThrows(StatementException.class, state::oneStep);
        assertTrue(ex.getMessage().toLowerCase().contains("empty"));
    }

    @Test
    void testExample1() throws Exception {
        PrgState result = runSilently(Examples.EX1);
        assertTrue(result.getExeStack().isEmpty());
        assertEquals(1, result.getOut().size());
        assertEquals(new IntValue(2), result.getOut().get(0));
    }

    @Test
    void testExample2() throws Exception {
        PrgState result = runSilently(Examples.EX2);
        assertTrue(result.getExeStack().isEmpty());
        assertEquals(1, result.getOut().size());
        assertEquals(new IntValue(18), result.getOut().get(0));
    }

    @Test
    void testExample3() throws Exception {
        PrgState result = runSilently(Examples.EX3);
        assertTrue(result.getExeStack().isEmpty());
        assertEquals(1, result.getOut().size());
        assertEquals(new IntValue(2), result.getOut().get(0));
    }

    @Test
    void logFileContainsTheFiveSectionsInOrder() throws Exception {
        runSilently(Examples.EX1);
        String log = Files.readString(dir.resolve("log.txt"));
        assertTrue(log.startsWith("Id: "));
        int a = log.indexOf("ExeStack:");
        int b = log.indexOf("SymTable:");
        int c = log.indexOf("Out:");
        int d = log.indexOf("FileTable:");
        int e = log.indexOf("Heap:");
        assertTrue(0 <= a && a < b && b < c && c < d && d < e);
    }

    @Test
    void fileExampleReadsBothNumbersAndClosesTheFile() throws Exception {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");
        PrgState state = PrgState.of(Examples.fileExample(in.toString()));
        new Controller(new Repository(state, dir.resolve("log4.txt").toString()), false).allStep();
        assertEquals(new IntValue(15), state.getOut().get(0));
        assertEquals(new IntValue(50), state.getOut().get(1));
        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    @Test
    void fileExampleOnEmptyFilePrintsZeros() throws Exception {
        Path in = dir.resolve("empty.in");
        Files.writeString(in, "");
        PrgState state = PrgState.of(Examples.fileExample(in.toString()));
        new Controller(new Repository(state, dir.resolve("log_empty.txt").toString()), false).allStep();
        assertEquals(new IntValue(0), state.getOut().get(0));
        assertEquals(new IntValue(0), state.getOut().get(1));
        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    @Test
    void example5PrintsFive() throws Exception {
        PrgState state = PrgState.of(Examples.EX5);
        new Controller(new Repository(state, dir.resolve("log5.txt").toString()), false).allStep();
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(5), state.getOut().get(0));
    }

    @Test
    void example6AllocatesNestedReferences() throws Exception {
        PrgState state = runSilently(Examples.EX6);
        assertEquals(
                List.of(new RefValue(1, new IntType()), new RefValue(2, new RefType(new IntType()))),
                state.getOut().toList()
        );
    }

    @Test
    void example7ReadsNestedHeapValues() throws Exception {
        PrgState state = runSilently(Examples.EX7);
        assertEquals(List.of(new IntValue(20), new IntValue(25)), state.getOut().toList());
    }

    @Test
    void example8WritesHeapValue() throws Exception {
        PrgState state = runSilently(Examples.EX8);
        assertEquals(List.of(new IntValue(20), new IntValue(35)), state.getOut().toList());
    }

    @Test
    void example9SafeGarbageCollectorPreservesTransitiveReference() throws Exception {
        PrgState state = runSilently(Examples.EX9);
        assertEquals(List.of(new IntValue(20)), state.getOut().toList());
        assertTrue(state.getHeap().isDefined(1));
        assertTrue(state.getHeap().isDefined(2));
        assertTrue(state.getHeap().isDefined(3));
    }

    @Test
    void garbageCollectorDropsUnreachableAddressAfterReallocation() throws Exception {
        IStmt program = new CompStmt(
                new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(
                        new NewStmt("v", new ValueExp(new IntValue(20))),
                        new CompStmt(
                                new NewStmt("v", new ValueExp(new IntValue(30))),
                                new PrintStmt(new ReadHeapExp(new VarExp("v")))
                        )
                )
        );
        PrgState state = runSilently(program);
        assertEquals(List.of(new IntValue(30)), state.getOut().toList());
        assertFalse(state.getHeap().isDefined(1));
        assertTrue(state.getHeap().isDefined(2));
    }

    @Test
    void example10WhileLoopCountsDownToZero() throws Exception {
        PrgState state = runSilently(Examples.EX10);
        assertEquals(
                List.of(new IntValue(4), new IntValue(3), new IntValue(2), new IntValue(1), new IntValue(0)),
                state.getOut().toList()
        );
    }

    @Test
    void whileLoopWithZeroIterationsSkipsBody() throws Exception {
        IStmt program = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt("v", new ValueExp(new IntValue(0))),
                        new CompStmt(
                                new WhileStmt(
                                        new RelationalExp(RelOp.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                        new CompStmt(
                                                new PrintStmt(new VarExp("v")),
                                                new AssignStmt(
                                                        "v",
                                                        new ArithExp(ArithOp.SUB, new VarExp("v"), new ValueExp(new IntValue(1)))
                                                )
                                        )
                                ),
                                new PrintStmt(new VarExp("v"))
                        )
                )
        );
        PrgState state = runSilently(program);
        assertEquals(List.of(new IntValue(0)), state.getOut().toList());
    }

    @Test
    void whileLoopWithOneIterationRunsBodyOnce() throws Exception {
        IStmt program = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt("v", new ValueExp(new IntValue(1))),
                        new CompStmt(
                                new WhileStmt(
                                        new RelationalExp(RelOp.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                        new CompStmt(
                                                new PrintStmt(new VarExp("v")),
                                                new AssignStmt(
                                                        "v",
                                                        new ArithExp(ArithOp.SUB, new VarExp("v"), new ValueExp(new IntValue(1)))
                                                )
                                        )
                                ),
                                new PrintStmt(new VarExp("v"))
                        )
                )
        );
        PrgState state = runSilently(program);
        assertEquals(List.of(new IntValue(1), new IntValue(0)), state.getOut().toList());
    }

    @Test
    void removeCompletedPrgKeepsOnlyRunningStates() throws Exception {
        PrgState running = PrgState.of(new NopStmt());
        PrgState completed = PrgState.of(new NopStmt());
        completed.getExeStack().pop();
        Controller controller = new Controller(
                new Repository(running, dir.resolve("remove_completed.log").toString()),
                false
        );

        assertEquals(List.of(running), controller.removeCompletedPrg(List.of(running, completed)));
    }

    @Test
    void garbageCollectorKeepsHeapLocationReachableOnlyFromChildThread() throws Exception {
        PrgState mainState = PrgState.of(new NopStmt());
        new VarDeclStmt("parentRef", new RefType(new IntType())).execute(mainState);
        new NewStmt("parentRef", new ValueExp(new IntValue(10))).execute(mainState);

        PrgState childState = new ForkStmt(new NopStmt()).execute(mainState).orElseThrow();
        new VarDeclStmt("childRef", new RefType(new IntType())).execute(childState);
        new NewStmt("childRef", new ValueExp(new IntValue(20))).execute(childState);
        mainState.getSymTable().remove("parentRef");
        childState.getSymTable().remove("parentRef");

        Controller controller = new Controller(
                new Repository(mainState, dir.resolve("gc_child_root.log").toString()),
                false
        );
        controller.collectGarbage(List.of(mainState, childState));

        assertFalse(mainState.getHeap().isDefined(1));
        assertTrue(mainState.getHeap().isDefined(2));
        assertFalse(mainState.getSymTable().isDefined("childRef"));
        assertTrue(childState.getSymTable().isDefined("childRef"));
    }

    @Test
    void example11RunsForkThreadsAndProducesTheExpectedResult() throws Exception {
        PrgState mainState = PrgState.of(Examples.EX11);
        IRepository repo = new Repository(mainState, dir.resolve("log11.txt").toString());

        new Controller(repo, false).allStep();

        Map<Object, Long> outCounts = mainState.getOut().toList().stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        assertEquals(
                Map.of(new IntValue(10), 1L, new IntValue(30), 2L, new IntValue(32), 1L),
                outCounts
        );
        assertEquals(new IntValue(10), mainState.getSymTable().lookup("v"));
        assertEquals(new IntValue(30), mainState.getHeap().get(1));

        List<PrgState> lastRoundStates = repo.getPrgList();
        assertEquals(1, lastRoundStates.size());
        PrgState childState = lastRoundStates.getFirst();
        assertNotEquals(mainState.getId(), childState.getId());
        assertEquals(new IntValue(32), childState.getSymTable().lookup("v"));
    }
}