package rs.ac.bg.etf.pp1;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.symboltable.*;
import rs.etf.pp1.symboltable.concepts.*;

public class SemanticAnalyzer extends VisitorAdaptor {
	
	boolean errorDetected = false;
	int nVars;
	
	int varDeclCount = 0;
	
	
	int doWhileCount = 0;
	Struct currType = Tab.noType;
	Obj currMethod = null;
	List<Struct> actPars = new ArrayList<Struct>();
	boolean returnFound = false;
	boolean mainFound = false;
	DumpSymbolTableVisitorWithBool symbolVisitor;
	
	
	Logger log = Logger.getLogger(getClass());
	
	
	public SemanticAnalyzer() {
		Struct boolStruct = new Struct(Struct.Bool);
		Tab.currentScope().addToLocals(new Obj(Obj.Type, "bool", boolStruct));
		
		Struct setStruct = new Struct(Struct.Enum);
		Tab.currentScope().addToLocals(new Obj(Obj.Type, "set", setStruct));
		
		Obj temp;
		Tab.currentScope().addToLocals(temp = new Obj(Obj.Meth, "add", Tab.noType, 0, 2));
		{
			Tab.openScope();
			Tab.currentScope().addToLocals(new Obj(Obj.Var, "a", Tab.find("set").getType(), 0, 1));
			Tab.currentScope().addToLocals(new Obj(Obj.Var, "b", Tab.intType, 1, 1));
			temp.setLocals(Tab.currentScope().getLocals());
			Tab.closeScope();
		}
		
		Tab.currentScope().addToLocals(temp = new Obj(Obj.Meth, "addAll", Tab.noType, 0, 2));
		{
			Tab.openScope();
			Tab.currentScope().addToLocals(new Obj(Obj.Var, "a", Tab.find("set").getType(), 0, 1));
			Tab.currentScope().addToLocals(new Obj(Obj.Var, "b", new Struct(Struct.Array, Tab.intType), 1, 1));
			temp.setLocals(Tab.currentScope().getLocals());
			Tab.closeScope();
		}
	}
	
	
	public void report_error(String message, SyntaxNode info) {
		errorDetected = true;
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
	
	
	public boolean passed(){
    	return !errorDetected;
    }
	
	
	//------------------------------------------------------------------------------------------
	// Program	- gotovo
	//------------------------------------------------------------------------------------------
	
	
	public void visit(ProgramName arg) {
		arg.obj = Tab.insert(Obj.Prog, arg.getNazivPrograma(), Tab.noType);
		Tab.openScope();
	}
	
	
	
	public void visit(Program arg) {
		nVars = Tab.currentScope.getnVars();
		Tab.chainLocalSymbols(arg.getProgramName().obj);
		Tab.closeScope();
		
		if(!mainFound) {
			report_error("Greska na liniji : " + arg.getLine() + ", main funkcija nije pronadjena u programu!", null);
		}
		
		mainFound = false;
	}
	
	
	//------------------------------------------------------------------------------------------
	// Type	- gotovo
	//------------------------------------------------------------------------------------------
	
	
	public void visit(Type arg) {
		Obj objType = Tab.find(arg.getNazivTipa());
		
		if(objType == Tab.noObj) {
			report_error("Greska na liniji : " + arg.getLine() + ", objektni cvor sa imenom " + arg.getNazivTipa() + " ne postoji u tabeli simbola! ", null);  
			arg.struct = Tab.noType;
    		currType = Tab.noType;
    		return;
		}
		
		if(objType.getKind() != Obj.Type) {
			report_error("Greska na liniji : " + arg.getLine() + ", objektni cvor sa imenom " + arg.getNazivTipa() + " nije tipa TYPE! ", null); 
			arg.struct = Tab.noType;
    		currType = Tab.noType;
    		return;
		}
		
		arg.struct = objType.getType();
		currType = objType.getType();	
	}
	
	
	//------------------------------------------------------------------------------------------
	// VarDecl	- gotovo
	//------------------------------------------------------------------------------------------
	
	
	public void visit(IdentVarDecl1 arg) {
		if(currType == Tab.noType) {
			return;
		}
		
		if(Tab.currentScope().findSymbol(arg.getNazivPromenljive()) != null) {
			report_error("Greska na liniji : " + arg.getLine() + ", ime promenljive " + arg.getNazivPromenljive() + " je vec definisana u trenutnom opsegu! ", null);
    		return;
		}
		
		varDeclCount++;
		//report_info("Deklarisana promenljiva "+ arg.getNazivPromenljive() + " na liniji : " + arg.getLine() , null);
		Tab.insert(Obj.Var, arg.getNazivPromenljive(), currType);
	} 
	
	
	
	public void visit(IdentVarDecl2 arg) {
		if(currType == Tab.noType) {
			return;
		}
		
		if(Tab.currentScope().findSymbol(arg.getNazivPromenljive()) != null) {
			report_error("Greska na liniji : " + arg.getLine() + ", ime promenljive " + arg.getNazivPromenljive() + " je vec definisana u trenutnom opsegu! ", null);
    		return;
		}
		
		varDeclCount++;
		//report_info("Deklarisana promenljiva "+ arg.getNazivPromenljive() + " na liniji : " + arg.getLine() , null);
		Tab.insert(Obj.Var, arg.getNazivPromenljive(), currType);
	}
	
	
	
	public void visit(ArrayVarDecl1 arg) {
		if(currType == Tab.noType) {
			return;
		}
		
		if(Tab.currentScope().findSymbol(arg.getNazivNiza()) != null) {
			report_error("Greska na liniji : " + arg.getLine() + ", ime promenljive " + arg.getNazivNiza() + " je vec definisana u trenutnom opsegu! ", null);
    		return;
		}
		
		varDeclCount++;
		//report_info("Deklarisana promenljiva "+ arg.getNazivNiza() + " na liniji : " + arg.getLine() , null);
		Struct temp = new Struct(Struct.Array, currType);
		Tab.insert(Obj.Var, arg.getNazivNiza(), temp);	
	}
	
	
	
	public void visit(ArrayVarDecl2 arg) {
		if(currType == Tab.noType) {
			return;
		}
		
		if(Tab.currentScope().findSymbol(arg.getNazivNiza()) != null) {
			report_error("Greska na liniji : " + arg.getLine() + ", ime promenljive " + arg.getNazivNiza() + " je vec definisana u trenutnom opsegu! ", null);
    		return;
		}
		
		varDeclCount++;
		//report_info("Deklarisana promenljiva "+ arg.getNazivNiza() + " na liniji : " + arg.getLine() , null);
		Struct temp = new Struct(Struct.Array, currType);
		Tab.insert(Obj.Var, arg.getNazivNiza(), temp);	
	}
	
	
	//------------------------------------------------------------------------------------------
	// MethodDecl	- gotovo, mozda jedna promisao samo
	//------------------------------------------------------------------------------------------
	
	
	public void visit(VoidMethodTypeName arg) {
		if(Tab.find(arg.getNazivMetode()) != Tab.noObj) {
			report_error("Greska na liniji : " + arg.getLine() + ", ime metode " + arg.getNazivMetode() + " je vec definisano u tabeli simbola! ", null);
			arg.obj = Tab.noObj;
			currMethod = Tab.noObj;
    		return;
		}
		
		//report_info("Deklarisana metoda "+ arg.getNazivMetode() + " na liniji : " + arg.getLine() , null);
		currMethod = Tab.insert(Obj.Meth, arg.getNazivMetode(), Tab.noType);
		arg.obj = currMethod;
		Tab.openScope();	 
	}
	
	
	
	public void visit(TypeMethodTypeName arg) {
		if(Tab.find(arg.getNazivMetode()) != Tab.noObj) {
			report_error("Greska na liniji : " + arg.getLine() + ", ime metode " + arg.getNazivMetode() + " je vec definisano u tabeli simbola! ", null);
			arg.obj = Tab.noObj;
			currMethod = Tab.noObj;
    		return;
		}
		
		//report_info("Deklarisana metoda "+ arg.getNazivMetode() + " na liniji : " + arg.getLine() , null);
		currMethod = Tab.insert(Obj.Meth, arg.getNazivMetode(), arg.getType().struct);
		arg.obj = currMethod;
		Tab.openScope(); 
	}
	
	
	
	public void visit(MethodDecl arg) {
		FormParsOptional temp1 = arg.getMethodSignature().getFormParsOptional();
		MethodTypeName temp2 = arg.getMethodSignature().getMethodTypeName();
		
		if(currMethod == Tab.noObj){
			return;
		}
		
		if(temp2.obj.getName().equals("main") &&
				temp1 instanceof NoFormParsOptional &&
				temp2 instanceof VoidMethodTypeName) {
			mainFound = true;
		}
		
		if(temp2 instanceof TypeMethodTypeName && 
				!returnFound) {
			report_error("Greska na liniji : " + arg.getLine() + ", metoda " + temp2.obj.getName() + " nije vVOID metoda i nema RETURN iskaz u njenom telu! ", null);
		}
		
		Tab.chainLocalSymbols(currMethod);
    	Tab.closeScope();
    	returnFound = false;
    	currMethod = Tab.noObj;
	}

	
	//------------------------------------------------------------------------------------------
	// Statement	- moraju da se dorade neke stvari kao i da se pogleda tacnost nekih stvari, i uslov za Condition za doWhile i if
	//------------------------------------------------------------------------------------------
	
	
	public void visit(StatementYesReturn arg) {
		if(currMethod == Tab.noObj) {
			report_error("Greska na liniji : " + arg.getLine() + ", naredba RETURN je pozvana izvan tela metode! ", null);
			return;
		}
		
		if(!currMethod.getType().equals(arg.getExpr().struct)) {
			report_error("Greska na liniji : " + arg.getLine() + ", tip EXPR i tip povratne vrednosti metode nisu ekvivalentni tipovi! ", null);
			return;
		}
		
		returnFound = true;
	}
	
	
	
	public void visit(StatementNoReturn arg) {
		if(currMethod == Tab.noObj) {
			report_error("Greska na liniji : " + arg.getLine() + ", naredba RETURN je pozvana izvan tela metode! ", null);
			return;
		}
		
		if(currMethod.getType() != Tab.noType) {
			report_error("Greska na liniji : " + arg.getLine() + ", naredba RETURN je bez Expr a metoda nije deklarisana kao VOID! ", null);
			return;
		}
		
		returnFound = true;
	}
	

	
	public void visit(DoWhileStart arg) {
		doWhileCount++;
	}
	
	
	
	public void visit(StatementDoWhile arg) {
		doWhileCount--;
	}
	

	
	public void visit(StatementBreak arg) {
		if(doWhileCount == 0) {
			report_error("Greska na liniji : " + arg.getLine() + " BREAK se nalazi u telu DO WHILE petlje ", null);
		}
	}
	
	
	
	public void visit(StatementContinue arg) {
		if(doWhileCount == 0) {
			report_error("Greska na liniji : " + arg.getLine() + " CONTINUE se nalazi u telu DO WHILE petlje ", null);
		}
	}
	
	

	public void visit(StatementRead arg) {
		if(arg.getDesignator().obj.getKind() != Obj.Var &&
				arg.getDesignator().obj.getKind() != Obj.Elem) {
			report_error("Greska na liniji : " + arg.getLine() + " u READ statementu DESINGNATOR nije niti promenljiva niti element niza! ", null);
			return;			
		}
		
		Struct designatorType = arg.getDesignator().obj.getType();
		
		if(designatorType != Tab.intType && designatorType != Tab.charType && designatorType != Tab.find("bool").getType()) {
			report_error("Greska na liniji : " + arg.getLine() + " u READ statementu DESINGNATOR nije niti INT niti CHAR niti BOOL tipa! ", null);
			return;	
		}
	}

	
	
	public void visit(StatementPrint arg) {
		Struct temp;
		
		if(arg.getExpr().struct.getKind() == Struct.Array) {
			temp = arg.getExpr().struct.getElemType();
		} else {
			temp = arg.getExpr().struct;
		}
		
		if(arg.getExpr().struct != Tab.intType &&
				arg.getExpr().struct != Tab.charType &&
				arg.getExpr().struct != Tab.find("bool").getType() &&
				arg.getExpr().struct != Tab.find("set").getType()) {
			report_error("Greska na liniji : " + arg.getLine() + " u PRINT statementu EXPR nije niti INT niti CHAR niti BOOL niti SET tipa! ", null);
			return;	
		}
	}
	
	
	//------------------------------------------------------------------------------------------
	// Designator
	//------------------------------------------------------------------------------------------
	
	// ovde sam stao
	public void visit(DesignatorPromenljiva arg) {
		Obj objDesignator = Tab.find(arg.getNazivPromenljive());
		
		if(objDesignator == Tab.noObj) {
			report_error("Greska na liniji : " + arg.getLine() + ", simbol " + arg.getNazivPromenljive() + " nije definisan u tabeli simbola! ", null);
			arg.obj = Tab.noObj;
    		return;
		}
		
		arg.obj = objDesignator;
		Obj temp = arg.obj;
		symbolVisitor  = new DumpSymbolTableVisitorWithBool();
		symbolVisitor.visitObjNode(objDesignator);
		
		if(currMethod != Tab.noObj && !currMethod.getName().equals("main")) {
			Collection<Obj> colection = currMethod.getLocalSymbols();
			Iterator<Obj> iterator = colection.iterator();
			Obj temp2;
			
			for( int i = 0 ; iterator.hasNext() ; ) {
				temp2 = iterator.next();
				if(temp2.equals(temp) && i < currMethod.getLevel()) {
					report_info("Koristi se formalni parametar " + arg.getNazivPromenljive() + " na liniji " + arg.getLine()  + " : "+ symbolVisitor.getOutput(), null);
					return;
				}
				i++;
			}
		}
		
		if(objDesignator.getKind() == Obj.Con) {
			report_info("Koristi se konstanta " + arg.getNazivPromenljive() + " na liniji " + arg.getLine()  + " : "+ symbolVisitor.getOutput(), null);
			return;
		}
		
		if(objDesignator.getKind() == Obj.Var) {
			if(objDesignator.getLevel() == 0) {
				report_info("Koristi se globalna promenljiva " + arg.getNazivPromenljive() + " na liniji " + arg.getLine()  + " : "+ symbolVisitor.getOutput(), null);
			} else {
				report_info("Koristi se lokalna promenljiva " + arg.getNazivPromenljive() + " na liniji " + arg.getLine()  + " : "+ symbolVisitor.getOutput(), null);
			}
			return;
		}	
	}
	
	
	
	public void visit(DesignatorElementNiza arg) {
		Obj objDesignator = Tab.find(arg.getNazivNiza());
		
		if(objDesignator == Tab.noObj) {
			report_error("Greska na liniji : " + arg.getLine() + ", simbol " + arg.getNazivNiza() + " nije definisan u tabeli simbola! ", null);
			arg.obj = Tab.noObj;
    		return;
		}
		
		if(objDesignator.getType().getKind() != Struct.Array) {
			report_error("Greska na liniji : " + arg.getLine() + ", tip Designatora " + arg.getNazivNiza() + " nije nije tipa ARRAY! ", null);
			arg.obj = Tab.noObj;
    		return;
		}
		
		if(arg.getExpr().struct.getKind() != Struct.Int) {
			report_error("Greska na liniji : " + arg.getLine() + ", tip Expr nije nije tipa INT! ", null);
			arg.obj = Tab.noObj;
    		return;
		}
		
		arg.obj = new Obj(Obj.Elem, arg.getNazivNiza(), objDesignator.getType().getElemType());
		Obj temp = arg.obj;
		symbolVisitor  = new DumpSymbolTableVisitorWithBool();
		symbolVisitor.visitObjNode(objDesignator);
		
		if(currMethod != Tab.noObj && !currMethod.getName().equals("main")) {
			Collection<Obj> colection = currMethod.getLocalSymbols();
			Iterator<Obj> iterator = colection.iterator();
			Obj temp2;
			
			for( int i = 0 ; iterator.hasNext() ; ) {
				temp2 = iterator.next();
				if(temp2.equals(temp) && i < currMethod.getLevel()) {
					report_info("Koristi se formalni parametar " + arg.getNazivNiza() + " na liniji " + arg.getLine()  + " : "+ symbolVisitor.getOutput(), null);
					return;
				}
				i++;
			}
		}
		
		if(objDesignator.getKind() == Obj.Elem) {
			report_info("Koristi se element niza " + arg.getNazivNiza() + " na liniji " + arg.getLine()  + " : "+ symbolVisitor.getOutput(), null);
			return;
		}
	}
	
	
	//------------------------------------------------------------------------------------------
	// Factor
	//------------------------------------------------------------------------------------------
	
	
	public void visit(FactorDesignator arg) {
		arg.struct = arg.getDesignator().obj.getType();
	}
	

	
	public void visit(FactorDesignatorFunction arg) {
		if(arg.getDesignator().obj.getKind() != Obj.Meth) {
			report_error("Greska na liniji : " + arg.getLine() + ", simbol " + arg.getDesignator().obj.getName() + " nije metoda! ", null);
			arg.struct = Tab.noType;
			return;
		}
		
		Collection<Obj> collection = arg.getDesignator().obj.getLocalSymbols();
		Iterator<Obj> iterator = collection.iterator();
		
		for(int i = 0 ; i < actPars.size(); i++) {
			Struct temp1 = actPars.get(i);
			Struct temp2 = iterator.next().getType();
			
			if(!temp2.assignableTo(temp1)) {
				report_error("Greska na liniji : " + arg.getLine() + ", stvaran parametar metode " + arg.getDesignator().obj.getName() + " se ne moze dodeliti fomralnom argumentu metode! ", null);
				arg.struct = Tab.noType;
				actPars.clear();
				return;
			}
		}
		
		actPars.clear();
		symbolVisitor  = new DumpSymbolTableVisitorWithBool();
		symbolVisitor.visitObjNode(arg.getDesignator().obj);
		report_info("Koristi se globalna metoda " + arg.getDesignator().obj.getName() + " na liniji " + arg.getLine()  + " : "+ symbolVisitor.getOutput(), null);
		
		arg.struct = arg.getDesignator().obj.getType();
	}
	
	
	
	public void visit(FactorNumber arg) {
		arg.struct = Tab.intType;
	}
	
	
	
	public void visit(FactorChar arg) {
		arg.struct = Tab.charType;
	}
	
	
	
	public void visit(FactorBool arg) {
		arg.struct = Tab.find("bool").getType();
	}
	
	
	
	public void visit(FactorNew arg) {
		if(!(arg.getExpr().struct.equals(Tab.intType))) {
			report_error("Greska na liniji : " + arg.getLine() + ", EXPR u uglastim zagradama nije tipa INT! ", null);
			arg.struct = Tab.noType;
			return;
		}
		
		if(arg.getType().struct == Tab.find("set").getType()) { // ovo je za set
			arg.struct = Tab.find("set").getType();
			return;
		}
		
		arg.struct = new Struct(Struct.Array, arg.getType().struct);  // ovo je za niz
	}
	
	
	
	public void visit(FactorExpr arg) {
		arg.struct = arg.getExpr().struct;
	}
	
	
	//------------------------------------------------------------------------------------------
	// Term
	//------------------------------------------------------------------------------------------
	
	
	public void visit(TermFactor arg) {
		arg.struct = arg.getFactor().struct;
	}
	
	
	
	public void visit(TermMulop arg) {
		if(!arg.getFactor().struct.equals(Tab.intType)) {
			report_error("Greska na liniji : " + arg.getLine() + ", FACTOR nije tipa INT! ", null);
			arg.struct = Tab.noType;
			return;
		}
		
		if(!arg.getTerm().struct.equals(Tab.intType)) {
			report_error("Greska na liniji : " + arg.getLine() + ", TERM nije tipa INT! ", null);
			arg.struct = Tab.noType;
			return;
		}
		
		arg.struct = Tab.intType;
	}
	
	
	//------------------------------------------------------------------------------------------
	// Expr
	//------------------------------------------------------------------------------------------
	
	
	public void visit(ExprTermPlus arg) {
		arg.struct = arg.getTerm().struct;
	}
	
	
	
	public void visit(ExprTermMinus arg) {
		if(!arg.getTerm().struct.equals(Tab.intType)) {
			report_error("Greska na liniji : " + arg.getLine() + ", TERM nije tipa INT! ", null);
			arg.struct = Tab.noType;
			return;
		}
		
		arg.struct = Tab.intType;
	}
	
	

	public void visit(ExprAddop arg) {
		Struct temp1 = arg.getExpr1().struct;
		if(!(temp1.equals(Tab.intType) || (temp1.getKind() == Struct.Array && temp1.getElemType().equals(Tab.intType))))  {
			report_error("Greska na liniji : " + arg.getLine() + ", EXPR nije tipa INT! ", null);
			arg.struct = Tab.noType;
			return;
		}
		
		Struct temp2 = arg.getTerm().struct;
		if(!(temp2.equals(Tab.intType) || (temp2.getKind() == Struct.Array && temp2.getElemType().equals(Tab.intType)))) {
			report_error("Greska na liniji : " + arg.getLine() + ", TERM nije tipa INT! ", null);
			arg.struct = Tab.noType;
			return;
		}
		
		if(!temp1.compatibleWith(temp2)) {
			report_error("Greska na liniji : " + arg.getLine() + ", tipovi Term i Expr nisu kompatibilni! ", null);
			arg.struct = Tab.noType;
			return;
		}
		
		arg.struct = Tab.intType;
	}
	
	
	
	public void visit(ExprNormal arg) {
		arg.struct = arg.getExpr1().struct;
	}
	
	
	
	public void visit(ExprMap arg) {
		if(arg.getDesignator().obj.getKind() != Obj.Meth) {
			report_info("Greska na liniji : " + arg.getLine() + ", designator sa leve strane MAP mora biti METH! ", null);
			arg.struct = Tab.noType;
			return;
		}
		
		if(arg.getDesignator().obj.getLevel() == 0) {
			report_info("Greska na liniji : " + arg.getLine() + ", metoda sa leve strane MAP mora primati jedan argument tipa INT! ", null);
			arg.struct = Tab.noType;
			return;
		}
		
		Collection<Obj> collection = arg.getDesignator().obj.getLocalSymbols();
		Iterator<Obj> iterator = collection.iterator();
		Obj temp = iterator.next();
		
		if(arg.getDesignator().obj.getLevel() != 1 || temp.getType() != Tab.intType) {
			report_info("Greska na liniji : " + arg.getLine() + ", metoda sa leve strane MAP mora primati jedan argument tipa INT! ", null);
			arg.struct = Tab.noType;
			return;
		}
		
		if(arg.getDesignator().obj.getType() != Tab.intType) {
			report_info("Greska na liniji : " + arg.getLine() + ", metoda sa leve strane MAP mora imati povratnu vrednost tipa INT! ", null);
			arg.struct = Tab.noType;
			return;
		}
		
		if(arg.getDesignator1().obj.getType().getKind() != Struct.Array) {
			report_info("Greska na liniji : " + arg.getLine() + ", designator sa desne strane MAP mora biti tipa ARRAY! ", null);
			arg.struct = Tab.noType;
			return;
		}
		
		if(arg.getDesignator1().obj.getType().getElemType() != Tab.intType) {
			report_info("Greska na liniji : " + arg.getLine() + ", niz sa desne strane MAP mora biti tipa INT! ", null);
			arg.struct = Tab.noType;
			return;
		}
		
		arg.struct = Tab.intType;
	}
	
	
	//------------------------------------------------------------------------------------------
	// ConstDecl
	//------------------------------------------------------------------------------------------
	

	public void visit(NumberConstDeclOption arg) {
		if(Tab.find(arg.getNazivKonstante()) != Tab.noObj) {
			report_error("Greska na liniji : " + arg.getLine() + ", ime konstante " + arg.getNazivKonstante() + " je vec definisano u tabeli simbola! ", null);
    		return;
		}
		
		if(currType == Tab.noType) {
			return;
		}
		
		if(!currType.equals(Tab.intType)) {
			report_error("Greska na liniji : " + arg.getLine() + ", tip konstante nije tipa INT ", null);
    		return;
		}
		
		Obj temp = Tab.insert(Obj.Con, arg.getNazivKonstante(), currType);
		temp.setAdr(arg.getVrednostKonstante());
		temp.setLevel(0);
		
		//report_info("Vrednost konstante " + arg.getNazivKonstante() + " na liniji " + arg.getLine()  + " je " + arg.getVrednostKonstante(), null);
	}
	
	
	
	public void visit(CharConstDeclOption arg) {
		if(Tab.find(arg.getNazivKonstante()) != Tab.noObj) {
			report_error("Greska na liniji : " + arg.getLine() + ", ime konstante " + arg.getNazivKonstante() + " je vec definisano u tabeli simbola! ", null);
    		return;
		}
		
		if(currType == Tab.noType) {
			return;
		}
		
		if(!currType.equals(Tab.charType)) {
			report_error("Greska na liniji : " + arg.getLine() + ", tip konstante nije tipa CHAR ", null);
    		return;
		}
		
		Obj temp = Tab.insert(Obj.Con, arg.getNazivKonstante(), currType);
		char value = arg.getVrednostKonstante().charAt(1);
		temp.setAdr(value);
		temp.setLevel(0);
		//report_info("Vrednost konstante " + arg.getNazivKonstante() + " na liniji " + arg.getLine()  + " je " + value, null);
	}



	public void visit(BoolConstDeclOption arg) {
		if(Tab.find(arg.getNazivKonstante()) != Tab.noObj) {
			report_error("Greska na liniji : " + arg.getLine() + ", ime konstante " + arg.getNazivKonstante() + " je vec definisano u tabeli simbola! ", null);
    		return;
		}
		
		if(currType == Tab.noType) {
			return;
		}
		
		if(!currType.equals(Tab.find("bool").getType())) {
			report_error("Greska na liniji : " + arg.getLine() + ", tip konstante nije tipa BOOL ", null);
    		return;
		}
		
		Obj temp = Tab.insert(Obj.Con, arg.getNazivKonstante(), currType);
		if(arg.getVrednostKonstante().equals("true")) {
			temp.setAdr(1);
		} else {
			temp.setAdr(0);
		}
		temp.setLevel(0);
		//report_info("Vrednost konstante " + arg.getNazivKonstante() + " na liniji " + arg.getLine()  + " je " + arg.getVrednostKonstante(), null);
	}


	//------------------------------------------------------------------------------------------
	// DesignatorStatement
	//------------------------------------------------------------------------------------------


	public void visit(DesignatorStatementPlusPlus arg) {
		if(arg.getDesignator().obj.getKind() != Obj.Var && arg.getDesignator().obj.getKind() != Obj.Elem) {
			report_error("Greska na liniji : " + arg.getLine() + ", objektni cvor " + arg.getDesignator().obj.getName() + " nije niti VAR niti ELEM", null);
			arg.struct = Tab.noType;
			return;
		}
		
		if(arg.getDesignator().obj.getType() != Tab.intType) {
			report_error("Greska na liniji : " + arg.getLine() + ", objektni cvor " + arg.getDesignator().obj.getName() + " nije tipa INT", null);
			arg.struct = Tab.noType;
			return;
		}
		
		arg.struct = Tab.intType;
	}
	
	
	
	public void visit(DesignatorStatement2PlusPlus arg) {
		if(arg.getDesignator().obj.getKind() != Obj.Var && arg.getDesignator().obj.getKind() != Obj.Elem) {
			report_error("Greska na liniji : " + arg.getLine() + ", objektni cvor " + arg.getDesignator().obj.getName() + " nije niti VAR niti ELEM", null);
			arg.struct = Tab.noType;
			return;
		}
		
		if(arg.getDesignator().obj.getType() != Tab.intType) {
			report_error("Greska na liniji : " + arg.getLine() + ", objektni cvor " + arg.getDesignator().obj.getName() + " nije tipa INT", null);
			arg.struct = Tab.noType;
			return;
		}
		
		arg.struct = Tab.intType;
	}
	
	
	
	public void visit(DesignatorStatementMinusMinus arg) {
		if(arg.getDesignator().obj.getKind() != Obj.Var && arg.getDesignator().obj.getKind() != Obj.Elem) {
			report_error("Greska na liniji : " + arg.getLine() + ", objektni cvor " + arg.getDesignator().obj.getName() + " nije niti VAR niti ELEM", null);
			arg.struct = Tab.noType;
			return;
		}
		
		if(arg.getDesignator().obj.getType() != Tab.intType) {
			report_error("Greska na liniji : " + arg.getLine() + ", objektni cvor " + arg.getDesignator().obj.getName() + " nije tipa INT", null);
			arg.struct = Tab.noType;
			return;
		}
		
		arg.struct = Tab.intType;
	}
	
	
	
	public void visit(DesignatorStatement2MinusMinus arg) {
		if(arg.getDesignator().obj.getKind() != Obj.Var && arg.getDesignator().obj.getKind() != Obj.Elem) {
			report_error("Greska na liniji : " + arg.getLine() + ", objektni cvor " + arg.getDesignator().obj.getName() + " nije niti VAR niti ELEM", null);
			arg.struct = Tab.noType;
			return;
		}
		
		if(arg.getDesignator().obj.getType() != Tab.intType) {
			report_error("Greska na liniji : " + arg.getLine() + ", objektni cvor " + arg.getDesignator().obj.getName() + " nije tipa INT", null);
			arg.struct = Tab.noType;
			return;
		}
		
		arg.struct = Tab.intType;
	}
	
	
	
	public void visit(DesignatorStatementJednakoExpr arg) {
		if(arg.getDesignator().obj.getKind() != Obj.Var && arg.getDesignator().obj.getKind() != Obj.Elem) {
			report_error("Greska na liniji : " + arg.getLine() + ", objektni cvor " + arg.getDesignator().obj.getName() + " nije niti VAR niti ELEM", null);
			arg.struct = Tab.noType;
			return;
		}
		
		if(!arg.getExpr().struct.assignableTo(arg.getDesignator().obj.getType())) {
			report_error("Greska na liniji : " + arg.getLine() + ", tip objektnog cvor " + arg.getDesignator().obj.getName() + " nije kompatibilan tipu Expr", null);
			arg.struct = Tab.noType;
			return;
		}
		
		arg.struct = arg.getExpr().struct;
	}
	
	
	
	public void visit(DesignatorStatement2JednakoExpr arg) {
		if(arg.getDesignator().obj.getKind() != Obj.Var && arg.getDesignator().obj.getKind() != Obj.Elem) {
			report_error("Greska na liniji : " + arg.getLine() + ", objektni cvor " + arg.getDesignator().obj.getName() + " nije niti VAR niti ELEM", null);
			arg.struct = Tab.noType;
			return;
		}
		
		if(!arg.getExpr().struct.assignableTo(arg.getDesignator().obj.getType())) {
			report_error("Greska na liniji : " + arg.getLine() + ", tip objektnog cvor " + arg.getDesignator().obj.getName() + " nije kompatibilan tipu Expr", null);
			arg.struct = Tab.noType;
			return;
		}
		
		arg.struct = arg.getExpr().struct;
	}
	
	
	
	public void visit(DesignatorStatementActPArs arg) {
		if(arg.getDesignator().obj.getKind() != Obj.Meth) {
			report_error("Greska na liniji : " + arg.getLine() + ", tip objektnog cvora " + arg.getDesignator().obj.getName() + " nije METH", null);
			arg.struct = Tab.noType;
			actPars.clear();
			return;
		}
		
		if(arg.getDesignator().obj.getLevel() != actPars.size()) {
			report_error("Greska na liniji : " + arg.getLine() + ", broj formalnin i stvarnih argumenata metode " + arg.getDesignator().obj.getName() + " nije isti! ", null);
			arg.struct = Tab.noType;
			actPars.clear();
			return;
		}
		
		Collection<Obj> collection = arg.getDesignator().obj.getLocalSymbols();
		Iterator<Obj> iterator = collection.iterator();
		
		for(int i = 0 ; i < actPars.size(); i++) {
			Struct temp1 = actPars.get(i);
			Struct temp2 = iterator.next().getType();
			
			if(!temp2.assignableTo(temp1)) {
				report_error("Greska na liniji : " + arg.getLine() + ", stvaran parametar metode " + arg.getDesignator().obj.getName() + " se ne moze dodeliti fomralnom argumentu metode!  ", null);
				arg.struct = Tab.noType;
				actPars.clear();
				return;
			}
		}
		
		actPars.clear();
		symbolVisitor  = new DumpSymbolTableVisitorWithBool();
		symbolVisitor.visitObjNode(arg.getDesignator().obj);
		report_info("Koristi se globalna metoda " + arg.getDesignator().obj.getName() + " na liniji " + arg.getLine()  + " : "+ symbolVisitor.getOutput(), null);	
	}
	
	
	
	public void visit(DesignatorStatement2ActPArs arg) {
		if(arg.getDesignator().obj.getKind() != Obj.Meth) {
			report_error("Greska na liniji : " + arg.getLine() + ", tip objektnog cvora " + arg.getDesignator().obj.getName() + " nije METH", null);
			arg.struct = Tab.noType;
			actPars.clear();
			return;
		}
		
		if(arg.getDesignator().obj.getLevel() != actPars.size()) {
			report_error("Greska na liniji : " + arg.getLine() + ", broj formalnin i stvarnih argumenata metode " + arg.getDesignator().obj.getName() + " nije isti! ", null);
			arg.struct = Tab.noType;
			actPars.clear();
			return;
		}
		
		Collection<Obj> collection = arg.getDesignator().obj.getLocalSymbols();
		Iterator<Obj> iterator = collection.iterator();
		
		for(int i = 0 ; i < actPars.size(); i++) {
			Struct temp1 = actPars.get(i);
			Struct temp2 = iterator.next().getType();
			
			if(!temp2.assignableTo(temp1)) {
				report_error("Greska na liniji : " + arg.getLine() + ", stvaran parametar metode " + arg.getDesignator().obj.getName() + " se ne moze dodeliti fomralnom argumentu metode!  ", null);
				arg.struct = Tab.noType;
				actPars.clear();
				return;
			}
		}
		
		actPars.clear();
		symbolVisitor  = new DumpSymbolTableVisitorWithBool();
		symbolVisitor.visitObjNode(arg.getDesignator().obj);
		report_info("Koristi se globalna metoda " + arg.getDesignator().obj.getName() + " na liniji " + arg.getLine()  + " : "+ symbolVisitor.getOutput(), null);
	}
	
	
	
	public void visit(DesignatorStatementJednakoSet arg) {
		if(!Tab.find("set").getType().equals(arg.getDesignator().obj.getType()) ||
				!Tab.find("set").getType().equals(arg.getDesignator1().obj.getType()) ||
				!Tab.find("set").getType().equals(arg.getDesignator2().obj.getType())) {
			report_error("Greska na liniji : " + arg.getLine() + ", svi Designatori nisu tipa SET!  ", null);
			arg.struct = Tab.noType;
			return;
		}	
	}
	
	
	
	public void visit(DesignatorStatement2JednakoSet arg) {
		if(!Tab.find("set").getType().equals(arg.getDesignator().obj.getType()) ||
				!Tab.find("set").getType().equals(arg.getDesignator1().obj.getType()) ||
				!Tab.find("set").getType().equals(arg.getDesignator2().obj.getType())) {
			report_error("Greska na liniji : " + arg.getLine() + ", svi Designatori nisu tipa SET!  ", null);
			arg.struct = Tab.noType;
			return;
		}	
	}


	//------------------------------------------------------------------------------------------
	// CondFact
	//------------------------------------------------------------------------------------------

	
	public void visit(CondFact arg) {
		if(arg.getCondFactOptions() instanceof YesCondFactOption) {		// ovo je za proveru instance netermianala, kojoj smeni pripada
			YesCondFactOption temp = (YesCondFactOption) arg.getCondFactOptions();
			Relop operator = temp.getRelop();
			
			if(!arg.getExpr().struct.compatibleWith(temp.getExpr().struct)) {	// da li su dva expr kompatibilni ili ne
				report_error("Greska na liniji : " + arg.getLine() + ", tipvi oba EXPR moraju biti kompatibilni! ", null);	
				return;
			}
			
			
			if(arg.getExpr().struct.getKind() == Struct.Array && 
				temp.getExpr().struct.getKind() == Struct.Array &&
				!(operator instanceof JeJednako || operator instanceof NijeJednako)) {
				report_error("Greska na liniji : " + arg.getLine() + ", relacioni operatori koji su dozvoljeni za niz su == i != ", null);
				return;
			}
			
		}
	}
	
	
	//------------------------------------------------------------------------------------------
	// Form Pars
	//------------------------------------------------------------------------------------------
	
	
	public void visit(IdentFormPars1 arg) {
		if(currMethod != Tab.noObj) {
			Obj temp = Tab.currentScope().findSymbol(arg.getNazivPromenljive());
			
			if(temp == null) {
				currMethod.setLevel(currMethod.getLevel()+1);
				Tab.insert(Obj.Var, arg.getNazivPromenljive(), currType);
				currMethod.setLocals(Tab.currentScope().getLocals());
			} else {
				report_error("Greska na liniji : " + arg.getLine() + ", formalni parametar funckije sa imenom " + arg.getNazivPromenljive() + " je vec definisan u opsegu!", null);	
			}
		}
	}
	
	
	
	public void visit(IdentFormPars2 arg) {
		if(currMethod != Tab.noObj) {
			Obj temp = Tab.currentScope().findSymbol(arg.getNazivPromenljive());
			
			if(temp == null) {
				currMethod.setLevel(currMethod.getLevel()+1);
				Tab.insert(Obj.Var, arg.getNazivPromenljive(), currType);
				currMethod.setLocals(Tab.currentScope().getLocals());
			} else {
				report_error("Greska na liniji : " + arg.getLine() + ", formalni parametar funckije sa imenom " + arg.getNazivPromenljive() + " je vec definisan u opsegu!", null);	
			}
		}
	}
	
	
	
	public void visit(ArrayFormPars1 arg) {
		if(currMethod != Tab.noObj) {
			Obj temp = Tab.currentScope().findSymbol(arg.getNazivNiza());
			
			if(temp == null) {
				currMethod.setLevel(currMethod.getLevel()+1);
				Struct temp2 = new Struct(Struct.Array, currType);
				Tab.insert(Obj.Var, arg.getNazivNiza(), temp2);
				currMethod.setLocals(Tab.currentScope().getLocals());
			} else {
				report_error("Greska na liniji : " + arg.getLine() + ", formalni parametar funckije sa imenom " + arg.getNazivNiza() + " je vec definisan u opsegu!", null);	
			}
		}
	}
	
	
	
	public void visit(ArrayFormPars2 arg) {
		if(currMethod != Tab.noObj) {
			Obj temp = Tab.currentScope().findSymbol(arg.getNazivNiza());
			
			if(temp == null) {
				currMethod.setLevel(currMethod.getLevel()+1);
				Struct temp2 = new Struct(Struct.Array, currType);
				Tab.insert(Obj.Var, arg.getNazivNiza(), temp2);
				currMethod.setLocals(Tab.currentScope().getLocals());
			} else {
				report_error("Greska na liniji : " + arg.getLine() + ", formalni parametar funckije sa imenom " + arg.getNazivNiza() + " je vec definisan u opsegu!", null);	
			}
		}
	}
	
	
	//------------------------------------------------------------------------------------------
	// Act Pars
	//------------------------------------------------------------------------------------------

	
	public void visit(OneActPars arg) {
		actPars.add(arg.getExpr().struct);
	}
	
	
	
	public void visit(ManyActPars arg) {
		actPars.add(arg.getExpr().struct);
	}
		
			
}
