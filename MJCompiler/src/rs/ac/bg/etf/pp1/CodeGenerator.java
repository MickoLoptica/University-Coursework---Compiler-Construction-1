package rs.ac.bg.etf.pp1;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class CodeGenerator extends VisitorAdaptor {

	private int mainPC;
	private Map<String, Integer> labels = new HashMap<>();
	private Map<String, List<Integer>> patchAddrs = new HashMap<>();
	private final static int fieldSize = 4;
	
	private Struct boolType = Tab.find("bool").getType();
	private Struct setType = Tab.find("set").getType();
	
	private Stack<Integer> skipCondFact = new Stack<>();
	private Stack<Integer> skipCondition = new Stack<>();
	private Stack<Integer> skipThen = new Stack<>();
	private Stack<Integer> skipElse = new Stack<>();
	private Stack<List<Integer>> breakJump = new Stack<>();
	private Stack<List<Integer>> continueJumps = new Stack<>();
	private Stack<Integer> doBegin = new Stack<>();
	private Stack<Integer> mapStartJump = new Stack<>();
	private Stack<Integer> mapEndJump = new Stack<>();
	
	private Stack<Integer> whileBegin = new Stack<>();
	private Stack<Integer> forBegin = new Stack<>();
	
	public int getMainPc() {
		return this.mainPC;
	}
	
	private void initializePredeclaredMethods() {
        Obj ordMethod = Tab.find("ord");
        Obj chrMethod = Tab.find("chr");
        ordMethod.setAdr(Code.pc);
        chrMethod.setAdr(Code.pc);
        Code.put(Code.enter);
        Code.put(1);
        Code.put(1);
        Code.put(Code.load_n);
        Code.put(Code.exit);
        Code.put(Code.return_);
 
        Obj lenMethod = Tab.find("len");
        lenMethod.setAdr(Code.pc);
        Code.put(Code.enter);
        Code.put(1);
        Code.put(1);
        Code.put(Code.load_n);
        Code.put(Code.arraylength);
        Code.put(Code.exit);
        Code.put(Code.return_);
        
        Obj addMethod = Tab.find("add");
        addMethod.setAdr(Code.pc);
        Code.put(Code.enter);  
        Code.put(2);
        Code.put(2);
        Code.put(Code.load_n); // a   					//provera da li je skup pun
        Code.put(Code.arraylength); // a.length
        Code.put(Code.const_1); // a.length, 1
        Code.put(Code.sub); // a.length-1
        Code.put(Code.load_n); // a.length-1, a
        Code.put(Code.const_n); // a.length-1, a, 0
        Code.put(Code.aload); // a.length-1, a[0]		// nulti element sluzi da se vidi koliko pozicija skupa je zauzeto
        Code.putFalseJump(Code.ne, Code.pc + 55); // 	//ako je skup pun, kraj funkcije, ne radi se nista
        Code.put(Code.load_n); // a
        Code.put(Code.const_n); // a, 0
        Code.put(Code.aload); // a[0]
        Code.put(Code.const_n); // a[0], 0
        Code.putFalseJump(Code.eq, Code.pc + 7); //	// skup nije prazan, mora da se proverava. U suprotnom se odmah dodaje element
        Code.put(Code.const_n); // 0
        Code.putJump(Code.pc + 25); // 0
        Code.put(Code.const_1); // i=1	
        Code.put(Code.dup);     // i, i					// pocetak petlje
        Code.put(Code.load_n);  // i, i, a
        Code.put(Code.dup_x1);	// i, a, i, a
        Code.put(Code.pop); 	// i, a, i
        Code.put(Code.aload);   // i, a[i]
        Code.put(Code.load_1);  // i, a[i], b
        Code.putFalseJump(Code.ne, Code.pc + 33); // i 				//kraj funckije ako je a[i] == b
        Code.put(Code.dup);      // i, i
        Code.put(Code.load_n);   // i, i, a
        Code.put(Code.const_n);	 // i, i, a, 0
        Code.put(Code.aload); // i, i, a[0]
        Code.putFalseJump(Code.lt, Code.pc + 8); // i				// skace van petlje ako i >= a[0]
        Code.put(Code.const_1);  // i, 1
        Code.put(Code.add);      // i+1
        Code.putJump(Code.pc - 18); // i  					// nazad na pocetak petlje
        Code.put(Code.const_1); // i, 1
        Code.put(Code.add); // i+1
        Code.put(Code.dup); // i+1, i+1
        Code.put(Code.load_n); // i+1, i+1, a
        Code.put(Code.dup_x1); // i+1, a, i+1, a
        Code.put(Code.pop); // i+1, a, i+1
        Code.put(Code.load_1); // i+1, a, i+1, b
        Code.put(Code.astore); // i+1					// a[i+1] = b;
        Code.put(Code.load_n); // i+1, a
        Code.put(Code.dup_x1); // a, i+1, a
        Code.put(Code.pop); // a, i+1
        Code.put(Code.const_n); // a, i+1, 0
        Code.put(Code.dup_x1); // a, 0, i+1, 0
        Code.put(Code.pop); // a, 0, i+1
        Code.put(Code.astore); //						// a[0] = i+1
        Code.putJump(Code.pc + 4);
        Code.put(Code.pop); //  			// za slucaj da je element pronadjen i da je ostalo jedno i na steku
        Code.put(Code.exit);
        Code.put(Code.return_);
 
        Obj addAllMethod = Tab.find("addAll");
        addAllMethod.setAdr(Code.pc);
        Code.put(Code.enter);
        Code.put(2);
        Code.put(2);
        Code.put(Code.load_1); // b
        Code.put(Code.dup); // b, b
        Code.put(Code.const_n); // b, b, i=0
        Code.put(Code.dup_x1); // b, i, b, i
        Code.put(Code.aload); // b, i, b[i]
        Code.put(Code.load_n); // b, i, b[i], a
        Code.put(Code.dup_x1); // b, i, a, b[i], a
        Code.put(Code.pop); // b, i, a, b[i]
        Code.put(Code.call); 
        Code.put2(addMethod.getAdr() - Code.pc + 1); // b, i
        Code.put(Code.dup_x1); // i, b, i
        Code.put(Code.dup_x1); // i, i, b, i
        Code.put(Code.pop); // i, i, b
        Code.put(Code.arraylength); // i, i, b.length
        Code.put(Code.dup_x1); // i, b.length, i, b.length
        Code.put(Code.pop); // i, b.length, i
        Code.put(Code.const_1); // i, b.length, i, 1
        Code.put(Code.add); // i, b.length, i+1
        Code.putFalseJump(Code.ne, Code.pc + 12); // i     		// stigli smo do kraja niza, skace se na kraj
        Code.put(Code.const_1); // i, 1
        Code.put(Code.add); // i+1
        Code.put(Code.load_1); // i+1, b
        Code.put(Code.dup_x1); // b, i+1, b
        Code.put(Code.dup_x1); // b, b, i+1, b
        Code.put(Code.pop); // b, b, i+1
        Code.putJump(Code.pc - 25); // b, b, i+1				// vracamo se na pocetak petlje
        Code.put(Code.exit);
        Code.put(Code.return_);
    }
	
	CodeGenerator() {
		this.initializePredeclaredMethods();
	}
	
	/* Program */
	
	/* ConstDecl */
	
	/* VarDecl */
	
	/* MethodDecl */
	
	@Override
	public void visit(MethodDecl methodDecl) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	@Override
	public void visit(MethodSignatureVoid methodSignatureVoid) {
		methodSignatureVoid.obj.setAdr(Code.pc);
		if(methodSignatureVoid.getMethodIdent().equalsIgnoreCase("main")) {
			this.mainPC = Code.pc;
		}
		Code.put(Code.enter);
		Code.put(methodSignatureVoid.obj.getLevel());
		Code.put(methodSignatureVoid.obj.getLocalSymbols().size());
	}
	
	@Override
	public void visit(MethodSignatureType methodSignatureType) {
		methodSignatureType.obj.setAdr(Code.pc);
		Code.put(Code.enter);
		Code.put(methodSignatureType.obj.getLevel());
		Code.put(methodSignatureType.obj.getLocalSymbols().size());
	}
	
	/* FormPars */
	
	/* Type */
	
	/* Statement */
	
	/* DesignatorStatement - Assignop */
	
	@Override
	public void visit(DesignatorStatementAssign designatorStatementAssign) {
		Code.store(designatorStatementAssign.getDesignator().obj);
	}
	
	/* DesignatorStatement - Inc, Dec */
	
	@Override
	public void visit(DesignatorStatementInc designatorStatementInc) {
		if(designatorStatementInc.getDesignator().obj.getKind() == Obj.Elem) {
			Code.put(Code.dup2);
		}
		Code.load(designatorStatementInc.getDesignator().obj);
		Code.loadConst(1);
		Code.put(Code.add);
		Code.store(designatorStatementInc.getDesignator().obj);
	}
	
	@Override
	public void visit(DesignatorStatementDec designatorStatementDec) {
		if(designatorStatementDec.getDesignator().obj.getKind() == Obj.Elem) {
			Code.put(Code.dup2);
		}
		Code.load(designatorStatementDec.getDesignator().obj);
		Code.loadConst(1);
		Code.put(Code.sub);
		Code.store(designatorStatementDec.getDesignator().obj);
	}
	
	/* DesignatorStatement - Method */
	
	@Override
	public void visit(DesignatorStatementMethod designatorStatementMeth) {
		int offset = designatorStatementMeth.getDesignator().obj.getAdr() - Code.pc;
		Code.put(Code.call);
		Code.put2(offset);
		if(designatorStatementMeth.getDesignator().obj.getType() != Tab.noType) {
			Code.put(Code.pop);
		}
	}
	
	/* DesignatorStatement - Setop */
	
	public void visit(DesignatorStatementAssignValueSetop designatorStatementAssignValueSetop) {
		Code.load(designatorStatementAssignValueSetop.getDesignator().obj); // s1
		Code.put(Code.arraylength); // s1.length
		Code.load(designatorStatementAssignValueSetop.getDesignator1().obj); // s1.length, s2
		Code.put(Code.arraylength); // s1.length, s2.length
		Code.put(Code.add); // s1.length+s2.length
		Code.put(Code.const_1); // s1.length+s2.length, 1
		Code.put(Code.sub); // s1.length+s2.length-1
		Code.put(Code.newarray);
		Code.put(1); // s3
		Code.put(Code.dup); // s3, s3
		Code.load(designatorStatementAssignValueSetop.getDesignator().obj); // s3, s3, s1
		Code.put(Code.const_1); // s3, s3, s1, i=1
		Code.put(Code.dup_x2); // s3, i, s3, s1, i				// petlja za upis clanova prvog skupa
		Code.put(Code.aload); // s3, i, s3, s1[i]
		Code.put(Code.call); 
        Code.put2(14 - Code.pc); // s3, i
        Code.put(Code.const_1); // s3, i, 1
        Code.put(Code.add); // s3, i+1
        Code.put(Code.dup_x1); // i+1, s3, i+1
        Code.put(Code.pop); // i+1, s3
        Code.put(Code.dup_x1); // s3, i+1, s3
        Code.put(Code.dup_x1); // s3, s3, i+1, s3
        Code.put(Code.pop); // s3, s3, i+1
        Code.put(Code.dup); // s3, s3, i+1, i+1
        Code.load(designatorStatementAssignValueSetop.getDesignator().obj); // s3, s3, i+1, i+1, s1
        Code.put(Code.dup_x2); // s3, s3, s1, i+1, i+1, s1
        Code.put(Code.const_n); // s3, s3, s1, i+1, i+1, s1, 0
        Code.put(Code.aload); // s3, s3, s1, i+1, i+1, s1[0]
        Code.putFalseJump(Code.gt, Code.pc - 19); // s3, s3, s1, i+1
        Code.put(Code.pop); // s3, s3, s1
        Code.put(Code.pop); // s3, s3
		Code.load(designatorStatementAssignValueSetop.getDesignator1().obj); // s3, s3, s2
		Code.put(Code.const_1); // s3, s3, s2, i=1
		Code.put(Code.dup_x2); // s3, i, s3, s1, i				// petlja za upis clanova drugog skupa
		Code.put(Code.aload); // s3, i, s3, s2[i]
		Code.put(Code.call); 
        Code.put2(14 - Code.pc); // s3, i
        Code.put(Code.const_1); // s3, i, 1
        Code.put(Code.add); // s3, i+1
        Code.put(Code.dup_x1); // i+1, s3, i+1
        Code.put(Code.pop); // i+1, s3
        Code.put(Code.dup_x1); // s3, i+1, s3
        Code.put(Code.dup_x1); // s3, s3, i+1, s3
        Code.put(Code.pop); // s3, s3, i+1
        Code.put(Code.dup); // s3, s3, i+1, i+1
        Code.load(designatorStatementAssignValueSetop.getDesignator1().obj); // s3, s3, i+1, i+1, s2
        Code.put(Code.dup_x2); // s3, s3, s2, i+1, i+1, s2
        Code.put(Code.const_n); // s3, s3, s2, i+1, i+1, s2, 0
        Code.put(Code.aload); // s3, s3, s2, i+1, i+1, s2[0]
        Code.putFalseJump(Code.gt, Code.pc - 19); // s3, s3, s2, i+1
        Code.put(Code.pop); // s3, s3, s2
        Code.put(Code.pop); // s3, s3
        Code.put(Code.pop); // s3
	}
	
	/* Statement - Break */
	
	@Override
	public void visit(SingleStatementBreak singleStatementBreak) {
		Code.putJump(0);
		breakJump.peek().add(Code.pc - 2);
	}
	
	/* Statement - Continue */
	
	@Override
	public void visit(SingleStatementContinue singleStatementContinue) {
		Code.putJump(0);
		continueJumps.peek().add(Code.pc - 2);
	}
	
	/* Statement - Read */
	
	@Override
	public void visit(SingleStatementRead singleStatementRead) {
		if(singleStatementRead.getDesignator().obj.getType().equals(Tab.charType)) {
			Code.put(Code.bread);
		}
		else {
			Code.put(Code.read);
		}
		Code.store(singleStatementRead.getDesignator().obj);
	}
	
	/* Statement - Print */
	
	@Override
	public void visit(SingleStatementPrint1 singleStatementPrint1) {
		Code.loadConst(0);
		if(singleStatementPrint1.getExpr().struct.equals(Tab.charType)) {
			Code.put(Code.bprint);
		}
		else if (singleStatementPrint1.getExpr().struct.getKind() == Struct.Array) {
			printArray();
		}
		else if (singleStatementPrint1.getExpr().struct.equals(setType)) {
			printSet();
		}
		else {
			Code.put(Code.print);
		}
	}
	
	@Override
	public void visit(SingleStatementPrint2 singleStatementPrint2) {
		Code.loadConst(0); // width
		if(singleStatementPrint2.getExpr().struct.equals(Tab.charType)) {
			Code.put(Code.bprint);
		}
		else if (singleStatementPrint2.getExpr().struct.getKind() == Struct.Array) { // arr, width
			printArray();
		}
		else if (singleStatementPrint2.getExpr().struct.equals(setType)) {
			printSet();
		}
		else {
			Code.put(Code.print);
		}
	}
	
	private void printArray() { // arr, width
        Code.put(Code.dup_x1); // width, arr, width
        Code.put(Code.pop); // width, arr
        Code.put(Code.dup_x1); // arr, width, arr
		Code.put(Code.const_n); // arr, width, arr, i=0
		Code.put(Code.dup_x1); // arr, width, i, arr, i
		Code.put(Code.aload); // arr, width, i, arr[i]
		Code.put(Code.dup_x2); // arr, arr[i], width, i, arr[i]
		Code.put(Code.pop); // arr, arr[i], width, i
		Code.put(Code.dup_x2); // arr, i, arr[i], width, i
		Code.put(Code.pop); // arr, i, arr[i], width
		Code.put(Code.dup_x2); // arr, width, i, arr[i], width
		Code.put(Code.print); // arr, width, i
		
		Code.loadConst(' '); // arr, width, i, ' '
		Code.loadConst(0); // arr, width, i, ' ', 0
		Code.put(Code.bprint); // arr, width, i
		
		Code.put(Code.dup_x2); // i, arr, width, i
		Code.put(Code.pop); // i, arr, width
		Code.put(Code.dup_x2); // width, i, arr, width
		Code.put(Code.pop); // width, i, arr
		Code.put(Code.dup_x2); // arr, width, i, arr
		Code.put(Code.arraylength); // arr, width, i, arr.length
		Code.put(Code.dup_x1); // arr, width, arr.length, i, arr.length
		Code.put(Code.pop); // arr, width, arr.length, i
		Code.put(Code.const_1); // arr, width, arr.length, i, 1
		Code.put(Code.add); // arr, width, arr.length, i+1
		Code.put(Code.dup_x1); // arr, width, i+1, arr.length, i+1
		Code.put(Code.dup_x1); // arr, width, i+1, i+1, arr.length, i+1
		Code.put(Code.pop); // arr, width, i+1, i+1, arr.length
		Code.putFalseJump(Code.lt, Code.pc + 13); // arr, width, i+1			// i+1 >= arr.length
		Code.put(Code.dup_x2); // i+1, arr, width, i+1
		Code.put(Code.pop); // i+1, arr, width
		Code.put(Code.dup_x2); // width, i+1, arr, width
		Code.put(Code.pop); // width, i+1, arr
		Code.put(Code.dup_x2); // arr, width, i+1, arr
		Code.put(Code.dup_x1); // arr, width, arr, i+1, arr
		Code.put(Code.pop); // arr, width, arr, i+1
		Code.putJump(Code.pc - 38);
		Code.put(Code.pop); // arr, width
		Code.put(Code.pop); // arr
		Code.put(Code.pop); //
	}
	
	private void printSet() { // set, width
        Code.put(Code.dup_x1); // width, set, width
        Code.put(Code.pop); // width, set
        Code.put(Code.dup_x1); // set, width, set
		Code.put(Code.const_1); // set, width, set, i=1
		Code.put(Code.dup_x1); // set, width, i, set, i
		Code.put(Code.aload); // set, width, i, set[i]
		Code.put(Code.dup_x2); // set, set[i], width, i, set[i]
		Code.put(Code.pop); // set, set[i], width, i
		Code.put(Code.dup_x2); // set, i, set[i], width, i
		Code.put(Code.pop); // set, i, set[i], width
		Code.put(Code.dup_x2); // set, width, i, set[i], width
		Code.put(Code.print); // set, width, i
		
		Code.loadConst(' '); // set, width, i, ' '
		Code.loadConst(0); // set, width, i, ' ', 0
		Code.put(Code.bprint); // set, width, i
		
		Code.put(Code.dup_x2); // i, set, width, i
		Code.put(Code.pop); // i, set, width
		Code.put(Code.dup_x2); // width, i, set, width
		Code.put(Code.pop); // width, i, set
		Code.put(Code.dup_x2); // set, width, i, set
		Code.put(Code.const_n); // set, width, i, set, 0
		Code.put(Code.aload); // set, width, i, set[0]
		Code.put(Code.dup_x1); // set, width, set[0], i, set[0]
		Code.put(Code.pop); // set, width, set[0], i
		Code.put(Code.const_1); // set, width, set[0], i, 1
		Code.put(Code.add); // set, width, set[0], i+1
		Code.put(Code.dup_x1); // set, width, i+1, set[0], i+1
		Code.put(Code.dup_x1); // set, width, i+1, i+1, set[0], i+1
		Code.put(Code.pop); // set, width, i+1, i+1, set[0]
		Code.putFalseJump(Code.le, Code.pc + 13); // set, width, i+1		// i+1 > set[0]
		Code.put(Code.dup_x2); // i+1, set, width, i+1
		Code.put(Code.pop); // i+1, set, width
		Code.put(Code.dup_x2); // width, i+1, set, width
		Code.put(Code.pop); // width, i+1, set
		Code.put(Code.dup_x2); // set, width, i+1, set
		Code.put(Code.dup_x1); // set, width, set, i+1, set
		Code.put(Code.pop); // set, width, set, i+1
		Code.putJump(Code.pc - 39);
		Code.put(Code.pop); // set, width
		Code.put(Code.pop); // set
		Code.put(Code.pop); //
	}
	
	/* Statement - Return */
	
	@Override
	public void visit(SingleStatementReturnNothing singleStatementReturnNothing) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	@Override
	public void visit(SingleStatementReturnExpr singleStatementReturnExpr) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	/* Statement - If */
	
	public void visit(ElseStatementTrue elseStatementTrue) {
		Code.fixup(skipElse.pop());
	}
	
	public void visit(ElseStatementFalse elseStatementFalse) {
		Code.fixup(skipThen.pop());
	}
	
	public void visit(ElseNonterminal elseNonterminal) {
		Code.putJump(0);
		skipElse.push(Code.pc - 2);
		Code.fixup(skipThen.pop());
	}
	
	/* Statement - DoWhile */
	@Override
	public void visit(DoNonterminal doNonterminal) {
	    doBegin.push(Code.pc);
	    breakJump.push(new ArrayList<Integer>());
	    continueJumps.push(new ArrayList<Integer>());
	}

	@Override
	public void visit(WhileNonterminal whileNonterminal) {
	    while (!continueJumps.peek().isEmpty()) {
	        Code.fixup(continueJumps.peek().remove(0));
	    }
	    continueJumps.pop();
	}

	@Override
	public void visit(SingleStatementDoWhile1 singleStatementDoWhile1) {
	    Code.putJump(doBegin.pop());
	    Code.fixup(skipThen.pop());
	    while (!breakJump.peek().isEmpty()) {
	        Code.fixup(breakJump.peek().remove(0));
	    }
	    breakJump.pop();
	}

	@Override
	public void visit(SingleStatementDoWhile2 singleStatementDoWhile2) {
	    Code.putJump(doBegin.pop());
	    Code.fixup(skipThen.pop());
	    while (!breakJump.peek().isEmpty()) {
	        Code.fixup(breakJump.peek().remove(0));
	    }
	    breakJump.pop();
	}

	@Override
	public void visit(SingleStatementDoWhile3 singleStatementDoWhile3) {
	    Code.putJump(doBegin.pop());
	    Code.fixup(skipThen.pop());
	    while (!breakJump.peek().isEmpty()) {
	        Code.fixup(breakJump.peek().remove(0));
	    }
	    breakJump.pop();
	}
	
	/* ActPars */
	
	/* Condition */
	
	@Override
	public void visit(ConditionCorrect conditionCorrect) {
		Code.putJump(0);
		skipThen.push(Code.pc - 2);
		while(!skipCondition.empty()) {
			Code.fixup(skipCondition.pop());
		}
	}
	
	/* CondTerm */
	
	@Override
	public void visit(CondTerm condTerm) {
		Code.putJump(0);
		skipCondition.push(Code.pc - 2);
		while(!skipCondFact.empty()) {
			Code.fixup(skipCondFact.pop());
		}
	}
	
	/* CondFact */
	
	@Override
	public void visit(CondFactMore condFactMore) {
		Code.putFalseJump(returnRelop(condFactMore.getRelop()), 0);
		skipCondFact.push(Code.pc - 2);
	}
	
	@Override
	public void visit(CondFactEnd condFactEnd) {
		Code.loadConst(0);
		Code.putFalseJump(Code.ne, 0);
		skipCondFact.push(Code.pc - 2);
	}
	
	/* Expr */
	
	/* Expr - Minus */
	
	@Override
	public void visit(SignedFactorNegative signedFactorNegative) {
		Code.put(Code.neg);
	}
	
	/* Expr - Addop */
	
	@Override
	public void visit(AddopTermListMore addopTermListMore) {
		if(addopTermListMore.getAddop() instanceof AddopPlus) {
			Code.put(Code.add);
		}
		else if(addopTermListMore.getAddop() instanceof AddopMinus) {
			Code.put(Code.sub);
		}
	}
	
	/* Expr - Map */
	
	@Override
	public void visit(FactorMap factorMap) { // funkcija koja je levi designator se poziva za svaki element niza koji je desni designator, a onda se sve povratne vrednosti sabiraju
		Code.put(Code.const_n); // sum=0
		Code.load(factorMap.getDesignator1().obj); // sum, arr
		Code.put(Code.const_n); // sum, arr, i=0
		Code.put(Code.dup_x1); // sum, i, arr, i
		Code.put(Code.aload); // sum, i, arr[i]
		Code.put(Code.call);
		Code.put2(factorMap.getDesignator().obj.getAdr() - Code.pc + 1); // sum, i, f(arr[i])
		Code.put(Code.dup_x2); // f(arr[i]), sum, i, f(arr[i])
		Code.put(Code.pop); // f(arr[i]), sum, i
		Code.put(Code.dup_x2); // i, f(arr[i]), sum, i
		Code.put(Code.pop); // i, f(arr[i]), sum
		Code.put(Code.add); // i, sum+f(arr[i])
		Code.put(Code.dup_x1); // sum+f(arr[i]), i, sum+f(arr[i])
		Code.put(Code.pop); // sum+f(arr[i]), i
		Code.load(factorMap.getDesignator1().obj); // sum+f(arr[i]), i, arr
		Code.put(Code.dup_x1); // sum+f(arr[i]), arr, i, arr
		Code.put(Code.pop); // sum+f(arr[i]), arr, i
		Code.put(Code.const_1); // sum+f(arr[i]), arr, i, 1
		Code.put(Code.add); // sum+f(arr[i]), arr, i+1
		Code.put(Code.dup); // sum+f(arr[i]), arr, i+1, i+1
		Code.load(factorMap.getDesignator1().obj); // sum+f(arr[i]), arr, i+1, i+1, arr
		Code.put(Code.arraylength); // sum+f(arr[i]), arr, i+1, i+1, arr.length
		Code.putFalseJump(Code.eq, Code.pc - 24); // // sum+f(arr[i]), arr, i+1
		Code.put(Code.pop); // sum, arr
		Code.put(Code.pop); // sum
	}
	
	/* Term */
	
	/* Term - Mulop */
	
	@Override
	public void visit(MulopFactorListMore mulopFactorListMore) {
		if(mulopFactorListMore.getMulop() instanceof MulopMul) {
			Code.put(Code.mul);
		}
		else if(mulopFactorListMore.getMulop() instanceof MulopDiv) {
			Code.put(Code.div);
		}
		else if(mulopFactorListMore.getMulop() instanceof MulopRem) {
			Code.put(Code.rem);
		}
	}
	
	/* Factor */
	
	@Override
	public void visit(FactorVar factorVar) {
		Code.load(factorVar.getDesignator().obj);
	}
	
	@Override
	public void visit(FactorNumber factorNumber) {
		Code.loadConst(factorNumber.getN1());
	}
	
	@Override
	public void visit(FactorChar factorChar) {
		Code.loadConst(factorChar.getC1());
	}
	
	@Override
	public void visit(FactorBool factorBool) {
		Code.loadConst(factorBool.getB1());
	}
	
	/* Factor - Function */
	
	@Override
	public void visit(FactorFunction factorFunction) {
		int offset = factorFunction.getDesignator().obj.getAdr() - Code.pc;
		Code.put(Code.call);
		Code.put2(offset);
	}
	
	/* Factor - New */ 
	
	@Override
	public void visit(FactorNew factorNew) {
		if (factorNew.getType().struct.equals(setType)) {
			Code.put(Code.const_1);
			Code.put(Code.add);
		}
		Code.put(Code.newarray);
		if(factorNew.getType().struct.equals(Tab.charType)) {
			Code.put(0);
		}
		else {
			Code.put(1);
		}
	}
	
	/* Designator */
	
	@Override
	public void visit(DesignatorArrayName designatorArrayName) {
		Code.load(designatorArrayName.obj);
	}
	
	/* Assignop */
	
	/* Relop */
	
	private int returnRelop(Relop relop) {
		if(relop instanceof RelopEqual) {
			return Code.eq;
		}
		else if(relop instanceof RelopNotequal) {
			return Code.ne;
		}
		else if(relop instanceof RelopLess) {
			return Code.lt;
		}
		else if(relop instanceof RelopLessequal) {
			return Code.le;
		}
		else if(relop instanceof RelopGreater) {
			return Code.gt;
		}
		else if(relop instanceof RelopGreaterequal) {
			return Code.ge;
		}
		else {
			return 0;
		}	
	}
	
	/* Addop */
	
	/* Mulop */
	
	/* Setop */

}