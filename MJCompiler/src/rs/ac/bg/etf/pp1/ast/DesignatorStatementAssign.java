// generated with ast extension for cup
// version 0.8
// 10/8/2025 18:18:24


package rs.ac.bg.etf.pp1.ast;

public class DesignatorStatementAssign extends DesignatorStatement {

    private Designator Designator;
    private Assignop Assignop;
    private DesignatorStatementAssignValue DesignatorStatementAssignValue;

    public DesignatorStatementAssign (Designator Designator, Assignop Assignop, DesignatorStatementAssignValue DesignatorStatementAssignValue) {
        this.Designator=Designator;
        if(Designator!=null) Designator.setParent(this);
        this.Assignop=Assignop;
        if(Assignop!=null) Assignop.setParent(this);
        this.DesignatorStatementAssignValue=DesignatorStatementAssignValue;
        if(DesignatorStatementAssignValue!=null) DesignatorStatementAssignValue.setParent(this);
    }

    public Designator getDesignator() {
        return Designator;
    }

    public void setDesignator(Designator Designator) {
        this.Designator=Designator;
    }

    public Assignop getAssignop() {
        return Assignop;
    }

    public void setAssignop(Assignop Assignop) {
        this.Assignop=Assignop;
    }

    public DesignatorStatementAssignValue getDesignatorStatementAssignValue() {
        return DesignatorStatementAssignValue;
    }

    public void setDesignatorStatementAssignValue(DesignatorStatementAssignValue DesignatorStatementAssignValue) {
        this.DesignatorStatementAssignValue=DesignatorStatementAssignValue;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(Designator!=null) Designator.accept(visitor);
        if(Assignop!=null) Assignop.accept(visitor);
        if(DesignatorStatementAssignValue!=null) DesignatorStatementAssignValue.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(Designator!=null) Designator.traverseTopDown(visitor);
        if(Assignop!=null) Assignop.traverseTopDown(visitor);
        if(DesignatorStatementAssignValue!=null) DesignatorStatementAssignValue.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(Designator!=null) Designator.traverseBottomUp(visitor);
        if(Assignop!=null) Assignop.traverseBottomUp(visitor);
        if(DesignatorStatementAssignValue!=null) DesignatorStatementAssignValue.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("DesignatorStatementAssign(\n");

        if(Designator!=null)
            buffer.append(Designator.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Assignop!=null)
            buffer.append(Assignop.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(DesignatorStatementAssignValue!=null)
            buffer.append(DesignatorStatementAssignValue.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [DesignatorStatementAssign]");
        return buffer.toString();
    }
}
