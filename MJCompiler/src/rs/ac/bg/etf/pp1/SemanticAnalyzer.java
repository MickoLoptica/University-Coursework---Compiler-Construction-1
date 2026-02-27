package rs.ac.bg.etf.pp1;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class SemanticAnalyzer extends VisitorAdaptor {

	private Struct boolType = Tab.find("bool").getType();
	private Struct setType = Tab.find("set").getType();
	
	public int nVars;
	
	private boolean errorDetected = false;
	private Obj currentProgam;
	private Struct currentType;
	private int currentConstValue;
	private Struct constantType;
	private Obj mainMethod;
	private Obj currentMethod;
	private Struct currentMethodType;
	private Struct currentAssignRightSideType;
	private int loopCnt = 0;
	private boolean returnHappened;
	private boolean errorHappened;
	private List<Struct> currentActPars = new ArrayList<>();
	private Obj currentCalledMethod;
	
	Logger log = Logger.getLogger(getClass());
	
	public void report_error(String message, SyntaxNode info) {
		errorDetected  = true;
		StringBuilder msg = new StringBuilder(message);
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.error(msg.toString());
	}

	public void report_info(String message, SyntaxNode info) {
		StringBuilder msg = new StringBuilder(message); 
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.info(msg.toString());
	}
	
	public boolean passed() {
		return !errorDetected;
	}
	
	public String visitObjNode(Obj objToVisit) {
		String output = "";
		switch (objToVisit.getKind()) {
		case Obj.Con:  output += "Con "; break;
		case Obj.Var:  output += "Var "; break;
		case Obj.Type: output += "Type "; break;
		case Obj.Meth: output += "Meth "; break;
		case Obj.Fld:  output += "Fld "; break;
		case Obj.Prog: output += "Prog "; break;
		}
		output += objToVisit.getName();
		output += ": ";
		switch (objToVisit.getType().getKind()) {
		case Struct.None: output += "none"; break;
		case Struct.Int: output += "int"; break;
		case Struct.Char: output += "char"; break;
		case Struct.Array: 
			output += "Arr of ";
			switch (objToVisit.getType().getElemType().getKind()) {
			case Struct.None: output += "none"; break;
			case Struct.Int: output += "int"; break;
			case Struct.Char: output += "char"; break;
			case Struct.Bool: output += "bool"; break;
			case Struct.Enum: output += "set"; break;
			}
			break;
		case Struct.Bool: output += "bool"; break;
		case Struct.Enum: output += "set"; break;
		}
		output += ", ";
		output += Integer.toString(objToVisit.getAdr());
		output += ", ";
		output += objToVisit.getLevel() + " ";
		return output;
		
	}

	/* Program */
	
	@Override
	public void visit(Program program) {
		nVars = Tab.currentScope().getnVars();
		Tab.chainLocalSymbols(currentProgam);
		Tab.closeScope();
		currentProgam = null;
		if(mainMethod == null || mainMethod.getLevel() > 0)
			report_error("Program nema adekvatnu main metodu", program);
	}
	
	@Override
	public void visit(ProgramName programName) {
		currentProgam = Tab.insert(Obj.Prog, programName.getProgramName(), Tab.noType);
		Tab.openScope();
	}
	
	/* ConstDecl */
	
	@Override
	public void visit(ConstDecl constDecl) {
		Obj constObj = Tab.find(constDecl.getConstIdent());
		if(constObj != Tab.noObj) {
			report_error("Dvostruka definicija konstante: " + constDecl.getConstIdent(), constDecl);
		}
		else {
			if(constantType.assignableTo(currentType)) {
				constObj = Tab.insert(Obj.Con, constDecl.getConstIdent(), currentType);
				constObj.setAdr(currentConstValue);
			}
			else {
				report_error("Neadekvatna dodela konstanti: " + constDecl.getConstIdent(), constDecl);
			}
		}
	}
	
	@Override
	public void visit(ConstNumber constNumber) {
		currentConstValue = constNumber.getValue();
		constantType = Tab.intType;
	}
	
	@Override
	public void visit(ConstChar constChar) {
		currentConstValue = constChar.getValue();
		constantType = Tab.charType;
	}
	
	@Override
	public void visit(ConstBool constBool) {
		currentConstValue = constBool.getValue();
		constantType = boolType;
	}
	
	/* VarDecl */
	
	@Override
	public void visit(VarDeclVar varDeclVar) {
		Obj varObj = null;
		if(currentMethod == null) {
			varObj = Tab.find(varDeclVar.getVarIdent());
		}
		else {
			varObj = Tab.currentScope().findSymbol(varDeclVar.getVarIdent());
		}
		if(varObj == null || varObj == Tab.noObj) {
			varObj = Tab.insert(Obj.Var, varDeclVar.getVarIdent(), currentType);	
		}
		else{
			report_error("Dvostruka definicija promenljive: " + varDeclVar.getVarIdent(), varDeclVar);
		}
	}

	@Override
	public void visit(VarDeclArray varDeclArray) {
		Obj varObj = null;
		if(currentMethod == null) {
			varObj = Tab.find(varDeclArray.getVarIdent());
		}
		else {
			varObj = Tab.currentScope().findSymbol(varDeclArray.getVarIdent());
		}
		if(varObj == null || varObj == Tab.noObj) {
			varObj = Tab.insert(Obj.Var, varDeclArray.getVarIdent(), new Struct(Struct.Array, currentType));
		}
		else {
			report_error("Dvostruka definicija promenljive: " + varDeclArray.getVarIdent(), varDeclArray);
		}
	}
	
	/* MethodDecl */
	
	@Override
	public void visit(MethodDecl methodDecl) {
		if (!errorHappened) {
			Tab.chainLocalSymbols(currentMethod);
			Tab.closeScope();
			if(currentMethod.getType() != Tab.noType && !returnHappened) {
				report_error("Ne postoji iskaz return unutar metode: " + currentMethod.getName(), methodDecl);
			}
			currentMethod = null;
			returnHappened = false;
			errorHappened = false;
		}
	}
	
	@Override
	public void visit(MethodSignatureVoid methodSignatureVoid) {
		Obj methodObj = Tab.find(methodSignatureVoid.getMethodIdent());
		if (methodObj == null || methodObj == Tab.noObj) {
			currentMethod = Tab.insert(Obj.Meth, methodSignatureVoid.getMethodIdent(), Tab.noType);
			methodSignatureVoid.obj = currentMethod;
			currentMethodType = Tab.noType;
			Tab.openScope();
			if(methodSignatureVoid.getMethodIdent().equalsIgnoreCase("main")) {
				mainMethod = currentMethod;
			}
		}
		else {
			report_error("Dvostruka definicija metode: " + methodSignatureVoid.getMethodIdent(), methodSignatureVoid);
			errorHappened = true;
		}
	}
	
	@Override
	public void visit(MethodSignatureType methodSignatureType) {
		Obj methodObj = Tab.find(methodSignatureType.getMethodIdent());
		if (methodObj == null || methodObj == Tab.noObj) {
			currentMethod = Tab.insert(Obj.Meth, methodSignatureType.getMethodIdent(), currentType);
			methodSignatureType.obj = currentMethod;
			currentMethodType = currentType;
			Tab.openScope();
		}
		else {
			report_error("Dvostruka definicija metode: " + methodSignatureType.getMethodIdent(), methodSignatureType);
			errorHappened = true;
		}
	}
	
	/* FormPars */
	
	@Override
	public void visit(FormParDeclVar formParDeclVar) {
		Obj varObj = null;
		if(currentMethod == null) {
			report_error("Definicija formalnog parametra van metode", formParDeclVar);
		}
		else {
			varObj = Tab.currentScope().findSymbol(formParDeclVar.getFormParIdent());
			if(varObj == null || varObj == Tab.noObj) {
				varObj = Tab.insert(Obj.Var, formParDeclVar.getFormParIdent(), currentType);
				varObj.setFpPos(currentMethod.getLevel() + 1);
				currentMethod.setLevel(currentMethod.getLevel() + 1);
			}
			else {
				report_error("Dvostruka definicija formalnog parametra: " + formParDeclVar.getFormParIdent(), formParDeclVar);
			}
		}
	}
	
	@Override
	public void visit(FormParDeclArray formParDeclArray) {
		Obj varObj = null;
		if(currentMethod == null) {
			report_error("Definicija formalnog parametra van metode", formParDeclArray);
		}
		else {
			varObj = Tab.currentScope().findSymbol(formParDeclArray.getFormParIdent());
			if(varObj == null || varObj == Tab.noObj) {
				varObj = Tab.insert(Obj.Var, formParDeclArray.getFormParIdent(), new Struct(Struct.Array, currentType));
				varObj.setFpPos(currentMethod.getLevel() + 1);
				currentMethod.setLevel(currentMethod.getLevel() + 1);
			}
			else {
				report_error("Dvostruka definicija formalnog parametra: " + formParDeclArray.getFormParIdent(), formParDeclArray);
			}
		}
	}
	
	/* Type */
	
	@Override
	public void visit(Type type) {
		Obj typeObj = Tab.find(type.getTypeIdent());
		if(typeObj == Tab.noObj) {
			report_error("Nepostojeci tip podatka: " + type.getTypeIdent(), type);
			currentType = Tab.noType;
			type.struct = Tab.noType;
		}
		else if(typeObj.getKind() != Obj.Type) {
			report_error("Neadekvatan tip podatka: " + type.getTypeIdent(), type);
			currentType = Tab.noType;
			type.struct = Tab.noType;
		}
		else {
			currentType = typeObj.getType();
			type.struct = typeObj.getType();
		}
	}
	
	/* Statement */
	//Sve provere su u zasebnim granama
	
	/* DesignatorStatement - Assignop */
	
	@Override
	public void visit(DesignatorStatementAssign designatorStatementAssign) {
		int kind = designatorStatementAssign.getDesignator().obj.getKind();
		if(kind != Obj.Var && kind != Obj.Elem) {
			report_error("Dodela u neadekvatan objekat: " + designatorStatementAssign.getDesignator().obj.getName(), designatorStatementAssign);
		}
		else if (designatorStatementAssign.getDesignatorStatementAssignValue() instanceof DesignatorStatementAssignValueExpr) {
			if (!currentAssignRightSideType.assignableTo(designatorStatementAssign.getDesignator().obj.getType())) {
				report_error("Neadekvatna dodela vrednosti u promenljivu", designatorStatementAssign);
			}
		}
		else if (designatorStatementAssign.getDesignatorStatementAssignValue() instanceof DesignatorStatementAssignValueSetop) {
			if (designatorStatementAssign.getDesignator().obj.getType() != setType || currentAssignRightSideType != setType) {
				report_error("Neadekvatna dodela vrednosti u promenljivu", designatorStatementAssign);
			}
		}
	}
	
	@Override
	public void visit(DesignatorStatementAssignValueExpr designatorStatementAssignValueExpr) {
		currentAssignRightSideType = designatorStatementAssignValueExpr.getExpr().struct;
	}
	
	/* DesignatorStatement - Inc, Dec */
	
	@Override
	public void visit(DesignatorStatementInc designatorStatementInc) {
		int kind = designatorStatementInc.getDesignator().obj.getKind();
		if(kind != Obj.Var && kind != Obj.Elem) {
			report_error("Inkrement neadekvatnog objekta: " + designatorStatementInc.getDesignator().obj.getName(), designatorStatementInc);
		}	
		else if(!designatorStatementInc.getDesignator().obj.getType().equals(Tab.intType)) {
			report_error("Inkrement promenljive koja nije tipa int: " + designatorStatementInc.getDesignator().obj.getName(), designatorStatementInc);
		}
	}
	
	@Override
	public void visit(DesignatorStatementDec designatorStatementDec) {
		int kind = designatorStatementDec.getDesignator().obj.getKind();
		if(kind != Obj.Var && kind != Obj.Elem) {
			report_error("Dekrement neadekvatnog objekta: " + designatorStatementDec.getDesignator().obj.getName(), designatorStatementDec);
		} 
		else if(!designatorStatementDec.getDesignator().obj.getType().equals(Tab.intType)) {
			report_error("Dekrement promenljive koja nije tipa int: " + designatorStatementDec.getDesignator().obj.getName(), designatorStatementDec);
		}	
	}
	
	/* DesignatorStatement - Method */
	
	@Override
	public void visit(DesignatorStatementMethod designatorStatementMethod) {
		if(designatorStatementMethod.getDesignator().obj.getKind() != Obj.Meth) {
			report_error("Poziv objekta koji nije metoda kao metode: " + designatorStatementMethod.getDesignator().obj.getName(), designatorStatementMethod);
		}
		else {
			currentCalledMethod = designatorStatementMethod.getDesignator().obj;
			if (currentCalledMethod.getLevel() != currentActPars.size()) {
				report_error("Razlicit broj formalnih i stvarnih argumenata metode", designatorStatementMethod);
			}
			else {
				int currentFormPar = 0;
				for (Iterator<Obj> formParsIter = currentCalledMethod.getLocalSymbols().iterator(); currentFormPar < currentCalledMethod.getLevel() && formParsIter.hasNext();) {
					Struct formalPar = formParsIter.next().getType();
					Struct actualPar = currentActPars.get(currentFormPar);
					if (!actualPar.assignableTo(formalPar)) {
						report_error("Stvarni argument na poziciji " + currentFormPar + " nije kompatibilan sa formalnim argumentom na odgovarajucoj poziciji", designatorStatementMethod);
					}
					currentFormPar++;
				}
			}
			currentActPars.clear();
			report_info("Pretraga na " + designatorStatementMethod.getLine() + "(" + designatorStatementMethod.getDesignator().obj.getName() + "), nadjeno " + visitObjNode(designatorStatementMethod.getDesignator().obj), null);
		}
	}
	
	/* DesignatorStatement - Setop */
	
	@Override
	public void visit(DesignatorStatementAssignValueSetop designatorStatementAssignValueSetop) {
		Obj left = designatorStatementAssignValueSetop.getDesignator().obj;
		Obj right = designatorStatementAssignValueSetop.getDesignator1().obj;
		if (left.getType() != setType || right.getType() != setType) {
			report_error("Skupovne operacije nad promenljivama koje nisu skupovi", designatorStatementAssignValueSetop);
		}
		currentAssignRightSideType = setType;
	}
	
	/* Statement - Break */
	
	@Override
	public void visit(SingleStatementBreak singleStatementBreak) {
		if(loopCnt == 0) {
			report_error("Break naredba se ne nalazi unutar tela petlje.", singleStatementBreak);
		}	
	}
	
	/* Statement - Continue */
	
	@Override
	public void visit(SingleStatementContinue singleStatementContinue) {
		if(loopCnt == 0)
			report_error("Continue naredba se ne nalazi unutar tela petlje.", singleStatementContinue);
	}
	
	/* Statement - Read */
	
	@Override
	public void visit(SingleStatementRead singleStatementRead) {
		int kind = singleStatementRead.getDesignator().obj.getKind();
		Struct type = singleStatementRead.getDesignator().obj.getType();
		if(kind != Obj.Var && kind != Obj.Elem) {
			report_error("Read operacija nad objektom koji nije promenljiva: " + singleStatementRead.getDesignator().obj.getName(), singleStatementRead);
		}
		else if(!type.equals(Tab.intType) && !type.equals(Tab.charType) && !type.equals(boolType)) {
			report_error("Read operacija nad promenljivom koja nije int, char ili bool tipa: " + singleStatementRead.getDesignator().obj.getName(), singleStatementRead);
		}
	}
	
	/* Statement - Print */
	
	@Override
	public void visit(SingleStatementPrint1 singleStatementPrint1) {
		Struct type = singleStatementPrint1.getExpr().struct;
		if(!type.equals(Tab.intType) && !type.equals(Tab.charType) && !type.equals(boolType) && !type.equals(setType) && singleStatementPrint1.getExpr().struct.getKind() != Struct.Array) {
			report_error("Print operacija nad izrazom koji nije int, char ili bool tipa", singleStatementPrint1);
		}
	}
	
	@Override
	public void visit(SingleStatementPrint2 singleStatementPrint2) {
		Struct type = singleStatementPrint2.getExpr().struct;
		if(!type.equals(Tab.intType) && !type.equals(Tab.charType) && !type.equals(boolType) && !type.equals(setType) && singleStatementPrint2.getExpr().struct.getKind() != Struct.Array) {
			report_error("Print operacija nad izrazom koji nije int, char ili bool tipa", singleStatementPrint2);
		}
	}
	
	/* Statement - Return */
	
	@Override
	public void visit(SingleStatementReturnNothing singleStatementReturnNothing) {
		if (currentMethod == null) {
			report_error("Return van funkcije", singleStatementReturnNothing);
		}
		else if (currentMethodType != Tab.noType) {
			report_error("Return metode koja nije void ne vraca vrednost", singleStatementReturnNothing);
		}
		returnHappened = true;
	}
	
	@Override
	public void visit(SingleStatementReturnExpr singleStatementReturnExpr) {
		if (currentMethod == null) {
			report_error("Return van funkcije", singleStatementReturnExpr);
		}
		else if (!singleStatementReturnExpr.getExpr().struct.assignableTo(currentMethodType)) {
			report_error("Return ne vraca vrednost odgovarajuceg tipa", singleStatementReturnExpr);
		}
		returnHappened = true;
	}
	
	/* Statement - If */
	//uslov da Condition mora da je tipa bool proveren u CondFact
	
	/* Statement - DoWhile */
	
	@Override
	public void visit(DoNonterminal doNonterminal) {
		loopCnt++;
	}
	
	@Override
	public void visit(SingleStatementDoWhile1 singleStatementDoWhile1) {
		loopCnt--;
	}
	
	@Override
	public void visit(SingleStatementDoWhile2 singleStatementDoWhile2) {
		loopCnt--;
	}
	
	@Override
	public void visit(SingleStatementDoWhile3 singleStatementDoWhile3) {
		loopCnt--;
	}
	
	/* ActPars */
	
	public void visit(ActPar actPar) {
		currentActPars.add(actPar.getExpr().struct);
	}
	
	/* Condition */
	
	/* CondTerm */
	
	/* CondFact */
	
	@Override
	public void visit(CondFactMore condFactMore) {
		Struct left = condFactMore.getExpr().struct;
		Struct right = condFactMore.getExpr1().struct;
		if(left.compatibleWith(right)) {
			if(left.isRefType() || right.isRefType()) {
				if(condFactMore.getRelop() instanceof RelopEqual || condFactMore.getRelop() instanceof RelopNotequal) {
					condFactMore.struct = boolType;
				}
				else {
					report_error("Poredjenje ref tipova sa neadekvatnim relacionim operatorom.", condFactMore);
					condFactMore.struct = Tab.noType;
				}
			}
			else {
				condFactMore.struct = boolType;
			}
		}
		else {
			report_error("Logicki operandi nisu kompatibilni.", condFactMore);
			condFactMore.struct = Tab.noType;
		}
	}
	
	@Override
	public void visit(CondFactEnd condFactEnd) {
		if(!condFactEnd.getExpr().struct.equals(boolType)) {
			report_error("Logicki operand nije tipa bool.", condFactEnd);
			condFactEnd.struct = Tab.noType;
		}
		else {
			condFactEnd.struct = boolType;
		}
	}
	
	/* Expr */
	
	@Override
	public void visit(Expr expr) {
		expr.struct = expr.getAddopTermList().struct;
	}
	
	/* Expr - Minus */
	
	@Override 
	public void visit(SignedFactorPositive signedFactorPositive) {
		signedFactorPositive.struct = signedFactorPositive.getFactor().struct;
	}
	
	@Override
	public void visit(SignedFactorNegative signedFactorNegative) {
		if (signedFactorNegative.getFactor().struct.equals(Tab.intType)) {
			signedFactorNegative.struct = Tab.intType;
		}
		else {
			report_error("Negacija vrednosti koja nije tipa int", signedFactorNegative);
			signedFactorNegative.struct = Tab.noType;
		}	
	}
	
	/* Expr - Addop */
	
	@Override
	public void visit(AddopTermListMore addopTermListMore) {
		Struct left = addopTermListMore.getAddopTermList().struct;
		Struct right = addopTermListMore.getTerm().struct;
		if(left.equals(Tab.intType) && right.equals(Tab.intType))
			addopTermListMore.struct = Tab.intType;
		else {
			report_error("Addop operacija nad vrednostima koje nisu tipa int", addopTermListMore);
			addopTermListMore.struct = Tab.noType;
		}
	}
	
	@Override
	public void visit(AddopTermListEnd addopTermListEnd) {
		addopTermListEnd.struct = addopTermListEnd.getTerm().struct;
	}
	
	/* Expr - Map */
	
	@Override
	public void visit(FactorMap factorMap) {
		Obj function = factorMap.getDesignator().obj;
	    Obj array = factorMap.getDesignator1().obj;
	    if (function.getKind() != Obj.Meth) {
	        report_error("Levi operand nije funkcija", factorMap);
	    }
	    else if (function.getLevel() != 1) {
	        report_error("Funkcija sa brojem parametara razlicitim od 1", factorMap);
	    }
	    else if (!function.getType().equals(Tab.intType)) {
	        report_error("Funkcija ne vraca int vrednost", factorMap);
	    }
	    else {
	    	Obj param = function.getLocalSymbols().iterator().next();
	    	if (!param.getType().equals(Tab.intType)) {
	            report_error("Parametar funkcije nije int tipa", factorMap);
	        }
	    	else if (array.getType().getKind() != Struct.Array || !array.getType().getElemType().equals(Tab.intType)) {
	            report_error("Desni operand nije niz celobrojnih vrednosti", factorMap);
	        }
	    	else {
	    		factorMap.struct = Tab.intType;
	    	}
	    }
	}
	
	/* Term */
	
	@Override
	public void visit(Term term) {
		term.struct = term.getMulopFactorList().struct;
	}
	
	/* Term - Mulop */
	
	@Override
	public void visit(MulopFactorListMore mulopFactorListMore) {
		Struct left = mulopFactorListMore.getMulopFactorList().struct;
		Struct right = mulopFactorListMore.getSignedFactor().struct;
		if(left.equals(Tab.intType) && right.equals(Tab.intType))
			mulopFactorListMore.struct = Tab.intType;
		else {
			report_error("Mulop operacija nad vrednostima koje nisu tipa int", mulopFactorListMore);
			mulopFactorListMore.struct = Tab.noType;
		}
	}
	
	@Override
	public void visit(MulopFactorListEnd mulopFactorListEnd) {
		mulopFactorListEnd.struct = mulopFactorListEnd.getSignedFactor().struct;
	}
	
	/* Factor */
	
	@Override 
	public void visit(FactorVar factorVar) {
		factorVar.struct = factorVar.getDesignator().obj.getType();
	}
	
	@Override
	public void visit(FactorNumber factorNumber) {
		factorNumber.struct = Tab.intType;
	}
	
	@Override
	public void visit(FactorChar factorChar) {
		factorChar.struct = Tab.charType;
	}
	
	@Override
	public void visit(FactorBool factorBool) {
		factorBool.struct = boolType;
	}
	
	@Override
	public void visit(FactorExpr factorExpr) {
		factorExpr.struct = factorExpr.getExpr().struct;
	}
	
	/* Factor - Function */
	
	@Override
	public void visit(FactorFunction factorFunction) {
		if(factorFunction.getDesignator().obj.getKind() != Obj.Meth) {
			report_error("Poziv neadekvatne metode: " + factorFunction.getDesignator().obj.getName(), factorFunction);
			factorFunction.struct = Tab.noType;
		}
		else {
			currentCalledMethod = factorFunction.getDesignator().obj;
			if (currentCalledMethod.getLevel() != currentActPars.size()) {
				report_error("Razlicit broj formalnih i stvarnih argumenata metode", factorFunction);
			}
			else {
				int currentFormPar = 0;
				for (Iterator<Obj> formParsIter = currentCalledMethod.getLocalSymbols().iterator(); currentFormPar < currentCalledMethod.getLevel() && formParsIter.hasNext();) {
					Struct formalPar = formParsIter.next().getType();
					Struct actualPar = currentActPars.get(currentFormPar);
					if (!actualPar.assignableTo(formalPar)) {
						report_error("Stvarni argument na poziciji " + currentFormPar + " nije kompatibilan sa formalnim argumentom na odgovarajucoj poziciji", factorFunction);
					}
					currentFormPar++;
				}
			}
			currentActPars.clear();
			factorFunction.struct = factorFunction.getDesignator().obj.getType();
		}
	}
	
	/* Factor - New */
	
	@Override
	public void visit(FactorNew factorNew) {
		if(!factorNew.getExpr().struct.equals(Tab.intType)) {
			report_error("Velicina niza nije int tipa.", factorNew);
			factorNew.struct = Tab.noType;
		}
		else {
			if (currentType.equals(setType)) {
				factorNew.struct = setType;
			}
			else {
				factorNew.struct = new Struct(Struct.Array, currentType);
			}
		}
	}
	
	/* Designator */
	
	@Override
	public void visit(DesignatorVar designatorVar) {
		Obj varObj = Tab.find(designatorVar.getDesignatorIdent());
		if(varObj == Tab.noObj) {
			report_error("Pristup nedefinisanoj promenljivoj: " + designatorVar.getDesignatorIdent(), designatorVar);
			designatorVar.obj = Tab.noObj;
		}
		else if(varObj.getKind() != Obj.Var && varObj.getKind() != Obj.Con && varObj.getKind() != Obj.Meth) {
			report_error("Neadekvatna promenljiva: " + designatorVar.getDesignatorIdent(), designatorVar);
			designatorVar.obj = Tab.noObj;
		}
		else {
			designatorVar.obj = varObj;
			report_info("Pretraga na " + designatorVar.getLine() + "(" + designatorVar.getDesignatorIdent() + "), nadjeno " + visitObjNode(designatorVar.obj), null);
		}
	}
	
	@Override
	public void visit(DesignatorArray designatorArray) {
		Obj arrObj = designatorArray.getDesignatorArrayName().obj;
		if(arrObj == Tab.noObj) {
			report_error("Nedefinisana promenljiva za indeksiranje", designatorArray);
			designatorArray.obj = Tab.noObj;
		}
		else if (arrObj.getType().getKind() != Struct.Array) {
	        report_error("Indeksiranje promenljive koja nije niz", designatorArray);
	        designatorArray.obj = Tab.noObj;
	    }
		else if(!designatorArray.getExpr().struct.equals(Tab.intType)) {
			report_error("Indeksiranje vrednoscu koja nije tipa int", designatorArray);
			designatorArray.obj = Tab.noObj;
		}
		else {
			designatorArray.obj = new Obj(Obj.Elem, arrObj.getName() + "[$]", arrObj.getType().getElemType());
		}
	}
	
	@Override
	public void visit(DesignatorArrayName designatorArrayName) {
		Obj arrObj = Tab.find(designatorArrayName.getDesignatorIdent());
		if(arrObj == Tab.noObj) {
			report_error("Pristup nedefinisanoj promenljivoj niza: " + designatorArrayName.getDesignatorIdent(), designatorArrayName);
			designatorArrayName.obj = Tab.noObj;
		}
		else if(arrObj.getKind() != Obj.Var || arrObj.getType().getKind() != Struct.Array) {
			report_error("Pristup promenljivoj koja nije niz kao nizu: " + designatorArrayName.getDesignatorIdent(), designatorArrayName);
			designatorArrayName.obj = Tab.noObj;
		}
		else {
			designatorArrayName.obj = arrObj;
			report_info("Pretraga na " + designatorArrayName.getLine() + "(" + designatorArrayName.getDesignatorIdent() + "), nadjeno " + visitObjNode(designatorArrayName.obj), null);
		}
	}
	
	/* Assignop */
	
	/* Relop */
	
	/* Addop */
	
	/* Mulop */
	
	/* Setop */
	
}