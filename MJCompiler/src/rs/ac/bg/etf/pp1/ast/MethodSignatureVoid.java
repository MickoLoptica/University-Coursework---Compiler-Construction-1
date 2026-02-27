// generated with ast extension for cup
// version 0.8
// 10/8/2025 18:18:24


package rs.ac.bg.etf.pp1.ast;

public class MethodSignatureVoid extends MethodSignature {

    private String methodIdent;

    public MethodSignatureVoid (String methodIdent) {
        this.methodIdent=methodIdent;
    }

    public String getMethodIdent() {
        return methodIdent;
    }

    public void setMethodIdent(String methodIdent) {
        this.methodIdent=methodIdent;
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
        buffer.append("MethodSignatureVoid(\n");

        buffer.append(" "+tab+methodIdent);
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [MethodSignatureVoid]");
        return buffer.toString();
    }
}
