package interpreter.model.exp;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.ExpressionException;
import interpreter.model.adt.IDictionary;
import interpreter.model.value.IValue;
import interpreter.model.adt.IHeap;
public interface IExp {
    IValue eval(IDictionary<String, IValue> tbl, IHeap heap) throws ExpressionException, ADTException;
}