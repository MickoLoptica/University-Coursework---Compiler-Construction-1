// generated with ast extension for cup
// version 0.8
// 10/8/2025 18:18:24


package rs.ac.bg.etf.pp1.ast;

public class FormParDeclArray extends FormParDecl {

    private Type Type;
    private String formParIdent;

    public FormParDeclArray (Type Type, String formParIdent) {
        this.Type=Type;
        if(Type!=null) Type.setParent(this);
        this.formParIdent=formParIdent;
    }

    public Type getType() {
        return Type;
    }

    public void setType(Type Type) {
        this.Type=Type;
    }

    public String getFormParIdent() {
        return formParIdent;
    }

    public void setFormParIdent(String formParIdent) {
        this.formParIdent=formParIdent;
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
        buffer.append("FormParDeclArray(\n");

        if(Type!=null)
            buffer.append(Type.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(" "+tab+formParIdent);
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [FormParDeclArray]");
        return buffer.toString();
    }
}
