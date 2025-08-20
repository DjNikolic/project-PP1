package rs.ac.bg.etf.pp1;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;

import java_cup.runtime.Symbol;

import org.apache.log4j.Logger;
import org.apache.log4j.xml.DOMConfigurator;

import rs.ac.bg.etf.pp1.ast.Program;
import rs.ac.bg.etf.pp1.util.Log4JUtils;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;

public class Compiler {
	
	static {
		DOMConfigurator.configure(Log4JUtils.instance().findLoggerConfigFile());
		Log4JUtils.instance().prepareLogFile(Logger.getRootLogger());
	}
	
	
	public static void tsdump() {
		Tab.dump(new DumpSymbolTableVisitorWithBool());
	}
	
	
	public static void main(String[] args) throws Exception {
		
		Logger log = Logger.getLogger(Compiler.class);
		
		Reader br = null;
		
		try {
			
			File sourceCode = null;
			
			if(args.length < 2) {
				sourceCode = new File("test/testCodeGenerator.mj");
			} else {
				sourceCode = new File("test/" + args[0]);
			}
			
			log.info("Compiling source file: " + sourceCode.getAbsolutePath());
			
			br = new BufferedReader(new FileReader(sourceCode));
			Yylex lexer = new Yylex(br);
			
			System.out.println("=====================SINTAKSNA ANALIZA=========================");
			
			MJParser p = new MJParser(lexer);
	        Symbol s = p.parse();  //pocetak parsiranja
	        
	        Program prog = (Program)(s.value); 
	        Tab.init();
	        
	        System.out.println("=====================SINTAKSNO STABLO=========================");
	     	log.info(prog.toString(""));
	        

			// ispis prepoznatih programskih konstrukcija
			System.out.println("=====================SEMANTICKA ANALIZA=========================");
			
			SemanticAnalyzer v = new SemanticAnalyzer();
			prog.traverseBottomUp(v); 
	      
			
			log.info("Broj deklarisanih promenljivih je " + v.varDeclCount);
			
			tsdump();
			
			
			if(!p.errorDetected && v.passed()){
				
				File objFile = null;
				
				if(args.length < 2) {
					objFile = new File("test/program.obj");
				} else {
					objFile = new File("test/" + args[1]);
				}
				
				
				if(objFile.exists()) {
					objFile.delete(); 
				}
				
				System.out.println("=====================GENERISANJE KODA=========================");
				
				CodeGenerator codeGenerator = new CodeGenerator();
				prog.traverseBottomUp(codeGenerator);
				Code.dataSize = v.nVars;
				Code.mainPc = codeGenerator.getMainPc();
				Code.write(new FileOutputStream(objFile));
				
				System.out.println("=====================USPESNO GENERISANJE KODA=========================");
				
			}else{
				if(p.errorDetected) {
					System.out.println("=====================SINTAKSNA ANALIZA KODA NIJE ISPRAVNO ZAVRSENA=========================");
				} else {
					System.out.println("=====================SEMANTICKA ANALIZA KODA NIJE ISPRAVNO ZAVRSENA=========================");
				}
			}
			
		} 
		finally {
			if (br != null) try { br.close(); } catch (IOException e1) { log.error(e1.getMessage(), e1); }
		}

	}

}
