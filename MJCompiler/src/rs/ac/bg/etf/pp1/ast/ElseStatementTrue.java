// generated with ast extension for cup
// version 0.8
// 10/8/2025 18:18:24


package rs.ac.bg.etf.pp1.ast;

public class ElseStatementTrue extends ElseStatement {

    private ElseNonterminal ElseNonterminal;
    private Statement Statement;

    public ElseStatementTrue (ElseNonterminal ElseNonterminal, Statement Statement) {
        this.ElseNonterminal=ElseNonterminal;
        if(ElseNonterminal!=null) ElseNonterminal.setParent(this);
        this.Statement=Statement;
        if(Statement!=null) Statement.setParent(this);
    }

    public ElseNonterminal getElseNonterminal() {
        return ElseNonterminal;
    }

    public void setElseNonterminal(ElseNonterminal ElseNonterminal) {
        this.ElseNonterminal=ElseNonterminal;
    }

    public Statement getStatement() {
        return Statement;
    }

    public void setStatement(Statement Statement) {
        this.Statement=Statement;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(ElseNonterminal!=null) ElseNonterminal.accept(visitor);
        if(Statement!=null) Statement.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(ElseNonterminal!=null) ElseNonterminal.traverseTopDown(visitor);
        if(Statement!=null) Statement.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(ElseNonterminal!=null) ElseNonterminal.traverseBottomUp(visitor);
        if(Statement!=null) Statement.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("ElseStatementTrue(\n");

        if(ElseNonterminal!=null)
            buffer.append(ElseNonterminal.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Statement!=null)
            buffer.append(Statement.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [ElseStatementTrue]");
        return buffer.toString();
    }
}
