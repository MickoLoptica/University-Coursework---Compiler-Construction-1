package rs.ac.bg.etf.pp1;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

import java_cup.runtime.Symbol;

import org.apache.log4j.Logger;
import org.apache.log4j.xml.DOMConfigurator;

import rs.ac.bg.etf.pp1.ast.*;
import rs.ac.bg.etf.pp1.util.Log4JUtils;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.*;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class Compiler {

	static {
		DOMConfigurator.configure(Log4JUtils.instance().findLoggerConfigFile());
		Log4JUtils.instance().prepareLogFile(Logger.getRootLogger());
	}
	
	public static void main(String[] args) throws Exception {
		
		Logger log = Logger.getLogger(Compiler.class);
		
		Reader br = null;
		try {
			File sourceCode = new File("test/test302.mj");
			log.info("Compiling source file: " + sourceCode.getAbsolutePath());
			
			br = new BufferedReader(new FileReader(sourceCode));
			Yylex lexer = new Yylex(br);
			
			MJParser p = new MJParser(lexer);
	        Symbol s = p.parse(); //pocetak parsiranja
	        
	        Program prog = (Program)(s.value);
	        Tab.init();
	        //ispis sintaksnog stabla
			log.info(prog.toString(""));
			log.info("===================================");
			
			
			Struct boolType = new Struct(Struct.Bool);
			Obj boolObj = Tab.insert(Obj.Type, "bool", boolType);
			boolObj.setAdr(-1);
			boolObj.setLevel(-1);
			
			Struct setType = new Struct(Struct.Enum);
			Obj setObj = Tab.insert(Obj.Type, "set", setType);
			setObj.setAdr(-1);
			setObj.setLevel(-1);
			
			Obj addMethod = Tab.insert(Obj.Meth, "add", Tab.noType);
			Tab.openScope();
			Tab.insert(Obj.Var, "s", setType);
			Tab.insert(Obj.Var, "x", Tab.intType);
			Tab.chainLocalSymbols(addMethod);
			Tab.closeScope();

			Obj addAllMethod = Tab.insert(Obj.Meth, "addAll", Tab.noType);
			Tab.openScope();
			Tab.insert(Obj.Var, "s", setType);
			Tab.insert(Obj.Var, "arr", new Struct(Struct.Array, Tab.intType));
			Tab.chainLocalSymbols(addAllMethod);
			Tab.closeScope();
			
			List<String> uni_meths = new ArrayList<>();
			uni_meths.add("chr");
			uni_meths.add("ord");
			uni_meths.add("len");
			uni_meths.add("add");
			uni_meths.add("addAll");
			for(String meth: uni_meths) {
				Obj method = Tab.find(meth);
				int pos = 0;
				for(Obj fp: method.getLocalSymbols()) {
					fp.setFpPos(pos++);
				}
				method.setLevel(pos);
			}
	
			//ispis prepoznatih programskih konstrukcija
			SemanticAnalyzer v = new SemanticAnalyzer();
			prog.traverseBottomUp(v);
			
			log.info("===================================");
			Tab.dump();
			
			if(!p.errorDetected && v.passed()){
				File objFile = new File("test/program.obj");
				if(objFile.exists()) objFile.delete();
				
				CodeGenerator codeGenerator = new CodeGenerator();
				prog.traverseBottomUp(codeGenerator);
				Code.dataSize = v.nVars;
				Code.mainPc = codeGenerator.getMainPc();
				Code.write(new FileOutputStream(objFile));
				log.info("Parsiranje uspesno zavrseno!");
			}else{
				log.error("Parsiranje NIJE uspesno zavrseno!");
			}
		} 
		finally {
			if (br != null) try { br.close(); } catch (IOException e1) { log.error(e1.getMessage(), e1); }
		}

	}
	
	
}