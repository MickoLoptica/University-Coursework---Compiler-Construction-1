// generated with ast extension for cup
// version 0.8
// 10/8/2025 18:18:24


package rs.ac.bg.etf.pp1.ast;

public class SingleStatementReturnNothing extends SingleStatement {

    public SingleStatementReturnNothing () {
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("SingleStatementReturnNothing(\n");

        buffer.append(tab);
        buffer.append(") [SingleStatementReturnNothing]");
        return buffer.toString();
    }
}
