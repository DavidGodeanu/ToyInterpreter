package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.repository.IRepository;

public class Controller {
    private final IRepository repo;
    private final boolean displayFlag;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    public void allStep() throws MyException {
        PrgState prg = repo.getCrtPrg();
        repo.logPrgStateExec();
        if (displayFlag) {
            System.out.println(prg.toString());
        }
        while (!prg.getExeStack().isEmpty()) {
            prg.oneStep();
            repo.logPrgStateExec();
            prg.getHeap().setContent(
                    GarbageCollector.safeGarbageCollector(
                            GarbageCollector.getAddrFromSymTable(prg.getSymTable().toMap().values()),
                            prg.getHeap().getContent()
                    )
            );
            repo.logPrgStateExec();
            if (displayFlag) {
                System.out.println(prg.toString());
            }
        }
    }
}