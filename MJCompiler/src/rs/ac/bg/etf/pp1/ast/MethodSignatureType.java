// generated with ast extension for cup
// version 0.8
// 10/8/2025 18:18:24


package rs.ac.bg.etf.pp1.ast;

public class MethodSignatureType extends MethodSignature {

    private Type Type;
    private String methodIdent;

    public MethodSignatureType (Type Type, String methodIdent) {
        this.Type=Type;
        if(Type!=null) Type.setParent(this);
        this.methodIdent=methodIdent;
    }

    public Type getType() {
        return Type;
    }

    public void setType(Type Type) {
        this.Type=Type;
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
        if(Type!=null) Type.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(Type!=null) Type.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(Type!=null) Type.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("MethodSignatureType(\n");

        if(Type!=null)
            buffer.append(Type.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(" "+tab+methodIdent);
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [MethodSignatureType]");
        return buffer.toString();
    }
}
