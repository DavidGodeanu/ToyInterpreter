package interpreter.repository;

import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {
    @TempDir
    Path dir;

    @Test
    void getAndSetProgramListUseCopies() {
        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());
        IRepository repo = new Repository(first, dir.resolve("log.txt").toString());

        List<PrgState> returned = repo.getPrgList();
        returned.clear();
        assertEquals(List.of(first), repo.getPrgList());

        List<PrgState> supplied = new ArrayList<>(List.of(second));
        repo.setPrgList(supplied);
        supplied.clear();
        assertEquals(List.of(second), repo.getPrgList());
    }

    @Test
    void logUsesTheStatePassedToIt() throws Exception {
        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());
        IRepository repo = new Repository(first, dir.resolve("log.txt").toString());

        repo.logPrgStateExec(second);

        assertTrue(Files.readString(dir.resolve("log.txt")).startsWith("Id: " + second.getId()));
    }
}
