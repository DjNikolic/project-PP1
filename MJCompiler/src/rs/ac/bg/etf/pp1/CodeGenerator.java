package rs.ac.bg.etf.pp1;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Stack;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class CodeGenerator extends VisitorAdaptor {
	
	private int mainPc;
	
	private Stack<List<Integer>> jumpCondFactTrue = new Stack<List<Integer>>();
	private Stack<List<Integer>> jumpCondFactFalse = new Stack<List<Integer>>();
	
	private Stack<Integer> jumpOverElse = new Stack<Integer>();
	
	private Stack<Integer> jumpOnDo = new Stack<Integer>();
	private Stack<List<Integer>> jumpBreak = new Stack<List<Integer>>();
	private Stack<List<Integer>> jumpContinue = new Stack<List<Integer>>();
	
	
	private int addStartPC = 0;
	
	public int getMainPc() {
		return mainPc;
	}
	
	
	
	//------------------------------------------------------------------------------------------
	// Program
	//------------------------------------------------------------------------------------------
	
	
	public void visit(ProgramName arg) {
		Obj temp = Tab.find(arg.getNazivPrograma());
		Tab.openScope();
		Collection<Obj> temp2 = temp.getLocalSymbols();
		temp2.forEach(Tab.currentScope()::addToLocals);
		
		
		// chr metoda
		temp = Tab.find("chr");
		temp.setAdr(Code.pc);
		Code.put(Code.enter);
		Code.put(temp.getLevel()); // broj argumenata
		Code.put(temp.getLocalSymbols().size()); // broj argumenata + broj lokalnih promenljivih
		Code.put(Code.load_n);
		Code.put(Code.exit);
		Code.put(Code.return_);
		
		
		// ord metoda
		temp = Tab.find("ord");
		temp.setAdr(Code.pc);
		Code.put(Code.enter);
		Code.put(temp.getLevel()); // broj argumenata
		Code.put(temp.getLocalSymbols().size()); // broj argumenata + broj lokalnih promenljivih
		Code.put(Code.load_n);
		Code.put(Code.exit);
		Code.put(Code.return_);
		
		
		// len metoda
		temp = Tab.find("len");
		temp.setAdr(Code.pc);
		Code.put(Code.enter);
		Code.put(temp.getLevel()); // broj argumenata
		Code.put(temp.getLocalSymbols().size()); // broj argumenata + broj lokalnih promenljivih
		Code.put(Code.load_n);
		Code.put(Code.arraylength);
		Code.put(Code.exit);
		Code.put(Code.return_);
		
		
		// add metoda
		addStartPC = Code.pc;
		temp = Tab.find("add");
		temp.setAdr(Code.pc);
		Code.put(Code.enter);
		Code.put(temp.getLevel()); // broj argumenata
		Code.put(temp.getLocalSymbols().size()); // broj argumenata + broj lokalnih promenljivih
		int jump1 = 0;
		int jump2 = 0;
		int jump3 = 0;
		
		Code.loadConst(0);	// i
		jump1 = Code.pc;
		Code.put(Code.dup);	// i i
		Code.put(Code.load_n);	// i i adr
		Code.loadConst(0);	// i i adr 0
		Code.put(Code.aload);	// i i len
		// uslova za for pretlju
		Code.putFalseJump(Code.lt, 0);	// i ..... i < len
		jump2 = Code.pc - 2;
		// true - nismo do kraja niza
		Code.loadConst(1);	// i 1		
		Code.put(Code.add);	// i+1 = i 
		Code.put(Code.dup);	// i i
		Code.put(Code.load_n);	// i i adr
		Code.put(Code.dup_x1);	// i adr i adr
		Code.put(Code.pop);	// i adr i
		Code.put(Code.aload);	// i val1
		Code.put(Code.load_1);	// i val1 val2
		Code.putFalseJump(Code.ne, 0);	// i ..... val1 != val2
		jump3 = Code.pc - 2;
		Code.putJump(jump1);
		//false - stigli smo do kraja metode
		Code.fixup(jump2);		// popravljamo skok
		// dodavanje velicine
		Code.put(Code.dup);		// i i
		Code.put(Code.load_n);	// i i adr
		Code.put(Code.dup_x1);	// i adr i adr
		Code.put(Code.pop);	// i adr i
		Code.loadConst(1);	// i adr i 1
		Code.put(Code.add);	// i adr i+1 = i
		Code.put(Code.load_1);	// i adr i val
		Code.put(Code.astore);	// i
		Code.put(Code.load_n);	// i adr
		Code.loadConst(0);	// i adr 0 
		Code.put(Code.aload);	// i len
		Code.put(Code.load_n);	// i len adr
		Code.put(Code.dup_x1);	// i adr len adr
		Code.put(Code.pop);	// i adr len
		Code.loadConst(0);	// i adr len 0
		Code.put(Code.dup_x1);	// i adr 0 len 0
		Code.put(Code.pop);	// i adr 0 len
		Code.loadConst(1);// adr 0 len 1
		Code.put(Code.add);	// i adr 0 len+1=len
		Code.put(Code.astore);	// i 
		// izlaz iz metode
		Code.fixup(jump3);
		Code.put(Code.pop);
		
		Code.put(Code.exit);
		Code.put(Code.return_);
		
		
		// addAll metoda
		temp = Tab.find("addAll");
		temp.setAdr(Code.pc);
		Code.put(Code.enter);
		Code.put(temp.getLevel()); // broj argumenata
		Code.put(temp.getLocalSymbols().size()); // broj argumenata + broj lokalnih promenljivih
		jump1 = 0;
		
		Code.put(Code.load_1);	// adr2
		Code.put(Code.arraylength);	// len2
		Code.loadConst(0); 	// len2 i
		jump1 = Code.pc;
		Code.put(Code.dup);	// len2 i i
		Code.put(Code.load_1);	// len2 i i adr2
		Code.put(Code.dup_x1);	//  len2 i adr2 i adr2
		Code.put(Code.pop);	//  len2 i adr2 i 
		Code.put(Code.aload);	//  len2 i val2
		Code.put(Code.load_n);	//  len2 i val2 adr1
		Code.put(Code.dup_x1);	//  len2 i adr1 val2 adr1
		Code.put(Code.pop);		//  len2 i adr1 val2
		Code.put(Code.call);
		Code.put2(addStartPC - Code.pc + 1);	//  len2 i 
		
		Code.loadConst(1); 	//  len2 i 1
		Code.put(Code.add);	//  len2 i+1=i
		Code.put(Code.dup2);	//  len2 i len2 i
		Code.putFalseJump(Code.eq, jump1); // len2 i
		
		Code.put(Code.pop);
		Code.put(Code.pop);
		Code.put(Code.exit);
		Code.put(Code.return_);	
	}
	
	
	
	//------------------------------------------------------------------------------------------
	// Statement
	//------------------------------------------------------------------------------------------
	
	
	
	public void visit(StatementRead arg) {
		Obj temp = arg.getDesignator().obj;
		
		if(temp.getType() == Tab.charType) {
			Code.put(Code.bread);
			Code.store(temp);
		} else {
			Code.put(Code.read);
			Code.store(temp);
		}
	}
	
	
	
	public void visit(StatementPrint arg) {
		PrintOptions temp = arg.getPrintOptions();
		int width = 0;
		
		if(temp instanceof YesPrintOption) {
			YesPrintOption temp2 = (YesPrintOption)temp;
			width = temp2.getN1();
		} 
		
		if(arg.getExpr().struct == Tab.find("set").getType()) {
			if(width == 0) {
				width = 5;
			}
			int jump1 = 0;
			int jump2 = 0;
			
			Code.loadConst(0);		//adr i
			jump1 = Code.pc;
			Code.put(Code.dup2);		// adr i adr i
			Code.put(Code.dup_x2);// adr i i adr i
			Code.put(Code.pop);	// adr i i adr
			Code.loadConst(0);	// adr i i adr 0
			Code.put(Code.aload);	// adr i i len
			Code.putFalseJump(Code.lt, 0);	// adr i ... i < len 
			jump2 = Code.pc - 2;
			// uslov je true
			Code.loadConst(1);	// adr i 1
			Code.put(Code.add);	// adr i
			Code.put(Code.dup2);	// adr i adr i
			Code.put(Code.aload); 	// adr i val
			Code.loadConst(width);	// adr i val width
			Code.put(Code.print);	// adr i
			Code.loadConst(' ');	// adr i val
			Code.loadConst(1);	// adr i val width
			Code.put(Code.bprint);	// adr i
			Code.putJump(jump1);
			Code.fixup(jump2);
			// uslov za false
			Code.put(Code.pop);
			Code.put(Code.pop);
			return;
		}
		
		if(arg.getExpr().struct == Tab.intType || arg.getExpr().struct == Tab.find("bool").getType()) {
			if(width == 0) {
				width = 5;
			}
			Code.loadConst(width);
			Code.put(Code.print);
		}
		else if(arg.getExpr().struct == Tab.charType){
			if(width == 0) {
				width = 1;
			}
			Code.loadConst(width);
			Code.put(Code.bprint);
		}
	}
	
	
	
	public void visit(StatementYesReturn arg) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	
	
	public void visit(StatementNoReturn arg) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	

	
	//------------------------------------------------------------------------------------------
	// Method Declaration
	//------------------------------------------------------------------------------------------
	
	

	public void visit(TypeMethodTypeName arg) {
		arg.obj.setAdr(Code.pc);
		
		Obj temp = Tab.find(arg.getNazivMetode());
		Tab.openScope();
		Collection<Obj> temp2 = temp.getLocalSymbols();
		temp2.forEach(Tab.currentScope()::addToLocals);
		
		Code.put(Code.enter);
		Code.put(temp.getLevel()); // broj argumenata
		Code.put(temp.getLocalSymbols().size()); // broj argumenata + broj lokalnih promenljivih
	}
	
	
	
	public void visit(VoidMethodTypeName arg) {
		if("main".equalsIgnoreCase(arg.getNazivMetode())) {
			mainPc = Code.pc;
		}
		arg.obj.setAdr(Code.pc);
		
		Obj temp = Tab.find(arg.getNazivMetode());
		Tab.openScope();
		Collection<Obj> temp2 = temp.getLocalSymbols();
		temp2.forEach(Tab.currentScope()::addToLocals);
		
		Code.put(Code.enter);
		Code.put(temp.getLevel()); // broj argumenata
		Code.put(temp.getLocalSymbols().size()); // broj argumenata + broj lokalnih promenljivih
	}
	
	
	
	public void visit(MethodDecl arg) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	
	
	//------------------------------------------------------------------------------------------
	// DesignatorStatement
	//------------------------------------------------------------------------------------------
	
	
	
	public void visit(DesignatorStatementJednakoSet arg) {
		Obj des1 =  arg.getDesignator().obj;
		Obj des2 =  arg.getDesignator1().obj;
		Obj des3 =  arg.getDesignator2().obj;
		int jump1 = 0;
		int jump2 = 0;
		
		Code.loadConst(0);	// i
		jump1 = Code.pc;
		Code.put(Code.dup);	// i i
		Code.load(des1);	// i i adr1
		Code.put(Code.dup_x1);	// i adr1 i adr1
		Code.put(Code.pop);	// i adr1 i 
		Code.put(Code.dup);	// i adr1 i i
		Code.load(des2);	// i adr1 i i adr2
		Code.put(Code.dup_x1);	// i adr1 i adr2 i adr2
		Code.put(Code.pop);	// i adr1 i adr2 i
		Code.put(Code.aload);	// i adr1 i val
		Code.put(Code.astore);	// i 
		Code.loadConst(1);	// i 1
		Code.put(Code.add);	// i+i = 1
		Code.put(Code.dup);	// i i
		Code.load(des2);	// i i adr2
		Code.loadConst(0);	// i i adr2 0
		Code.put(Code.aload);	// i i len2	
		Code.putFalseJump(Code.gt, jump1);
		Code.put(Code.pop);	// i
		
		Code.load(des3);	// adr3
		Code.loadConst(0);	// adr3 0 
		Code.put(Code.aload);	// len3
		Code.loadConst(1);	// len3 i=1
		jump2 = Code.pc;
		Code.put(Code.dup);	// len3 i i
		Code.load(des1);	// len3 i i adr1
		Code.put(Code.dup_x1);	// len3 i adr1 i adr1
		Code.put(Code.pop);	// len3 i adr1 i
		Code.load(des3);	// len3 i adr1 i adr3
		Code.put(Code.dup_x1);	// len3 i adr1 adr3 i adr3
		Code.put(Code.pop);	// len3 i adr1 adr3 i
		Code.put(Code.aload);	// len3 i adr1 val
		Code.put(Code.call);
		Code.put2(addStartPC - Code.pc + 1);	// len3 i
		Code.loadConst(1);	// len3 i 1
		Code.put(Code.add);	// len3 i+i=1
		Code.put(Code.dup2);	// len3 i len3 i
		Code.putFalseJump(Code.lt, jump2);	// len3 i
	}
	
	
	public void visit(DesignatorStatement2JednakoSet arg) {
		Obj des1 =  arg.getDesignator().obj;
		Obj des2 =  arg.getDesignator1().obj;
		Obj des3 =  arg.getDesignator2().obj;
		int jump1 = 0;
		int jump2 = 0;
		
		Code.loadConst(0);	// i
		jump1 = Code.pc;
		Code.put(Code.dup);	// i i
		Code.load(des1);	// i i adr1
		Code.put(Code.dup_x1);	// i adr1 i adr1
		Code.put(Code.pop);	// i adr1 i 
		Code.put(Code.dup);	// i adr1 i i
		Code.load(des2);	// i adr1 i i adr2
		Code.put(Code.dup_x1);	// i adr1 i adr2 i adr2
		Code.put(Code.pop);	// i adr1 i adr2 i
		Code.put(Code.aload);	// i adr1 i val
		Code.put(Code.astore);	// i 
		Code.loadConst(1);	// i 1
		Code.put(Code.add);	// i+i = 1
		Code.put(Code.dup);	// i i
		Code.load(des2);	// i i adr2
		Code.loadConst(0);	// i i adr2 0
		Code.put(Code.aload);	// i i len2	
		Code.putFalseJump(Code.gt, jump1);	// i
		Code.put(Code.pop);	//i
		
		Code.load(des3);	// adr3
		Code.loadConst(0);	// adr3 0 
		Code.put(Code.aload);	// len3
		Code.loadConst(1);	// len3 i=1
		jump2 = Code.pc;
		Code.put(Code.dup);	// len3 i i
		Code.load(des1);	// len3 i i adr1
		Code.put(Code.dup_x1);	// len3 i adr1 i adr1
		Code.put(Code.pop);	// len3 i adr1 i
		Code.load(des3);	// len3 i adr1 i adr3
		Code.put(Code.dup_x1);	// len3 i adr1 adr3 i adr3
		Code.put(Code.pop);	// len3 i adr1 adr3 i
		Code.put(Code.aload);	// len3 i adr1 val
		Code.put(Code.call);
		Code.put2(addStartPC - Code.pc + 1);	// len3 i
		Code.loadConst(1);	// len3 i 1
		Code.put(Code.add);	// len3 i+i=1
		Code.put(Code.dup2);	// len3 i len3 i
		Code.putFalseJump(Code.lt, jump2);	// len3 i
	}
	
	
	
	public void visit(DesignatorStatementJednakoExpr arg) {
		Obj temp = arg.getDesignator().obj;
		if( temp.getKind() == Obj.Var ) {	
			Code.store(arg.getDesignator().obj);		// skidamo sa Expr Stack-a VAL i upisujemo ga u lokalnu ili globalnu promeljivu
			return;
		}
		
		if(temp.getKind() == Obj.Elem) {
			if(temp.getType().getElemType() == Tab.charType) {
				Code.put(Code.bastore);		// skidamo sa Expr Stack-a ADR, INDEX i VAL i upisujemo ga u element niza
			} else {
				Code.put(Code.astore);		// skidamo sa Expr Stack-a ADR, INDEX i VAL i upisujemo ga u element niza
			}
		}
	}
	

	
	public void visit(DesignatorStatement2JednakoExpr arg) {
		Obj temp = arg.getDesignator().obj;
		if( temp.getKind() == Obj.Var ) {
			Code.store(arg.getDesignator().obj);		// skidamo sa Expr Stack-a VAL i upisujemo ga u lokalnu ili globalnu promeljivu
			return;
		}
		
		if(temp.getKind() == Obj.Elem) {
			if(temp.getType().getElemType() == Tab.charType) {
				Code.put(Code.bastore);		// skidamo sa Expr Stack-a ADR, INDEX i VAL i upisujemo ga u element niza
			} else {
				Code.put(Code.astore);		// skidamo sa Expr Stack-a ADR, INDEX i VAL i upisujemo ga u element niza
			}
		}
	}
	
	
	
	public void visit(DesignatorStatementPlusPlus arg) {
		Obj temp = arg.getDesignator().obj;

		if( temp.getKind() == Obj.Var ) {
			Code.load(temp);
			Code.loadConst(1);
			Code.put(Code.add);
			Code.store(temp);		// skidamo sa Expr Stack-a VAL i upisujemo ga u lokalnu ili globalnu promeljivu
			return;
		}
		
		Code.put(Code.dup2);
		Code.put(Code.aload);
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.astore);		// skidamo sa Expr Stack-a ADR, INDEX i VAL i upisujemo ga u element niza
	}
	

	
	public void visit(DesignatorStatement2PlusPlus arg) {
		Obj temp = arg.getDesignator().obj;

		if( temp.getKind() == Obj.Var ) {
			Code.load(temp);
			Code.loadConst(1);
			Code.put(Code.add);
			Code.store(temp);		// skidamo sa Expr Stack-a VAL i upisujemo ga u lokalnu ili globalnu promeljivu
			return;
		}
		
		Code.put(Code.dup2);
		Code.put(Code.aload);
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.astore);		// skidamo sa Expr Stack-a ADR, INDEX i VAL i upisujemo ga u element niza
	}
	

	
	public void visit(DesignatorStatementMinusMinus arg) {
		Obj temp = arg.getDesignator().obj;

		if( temp.getKind() == Obj.Var ) {
			Code.load(temp);
			Code.loadConst(1);
			Code.put(Code.sub);
			Code.store(temp);		// skidamo sa Expr Stack-a VAL i upisujemo ga u lokalnu ili globalnu promeljivu
			return;
		}
		
		Code.put(Code.dup2);
		Code.put(Code.aload);
		Code.loadConst(1);
		Code.put(Code.sub);
		Code.put(Code.astore);		// skidamo sa Expr Stack-a ADR, INDEX i VAL i upisujemo ga u element niza
	}
	

	
	public void visit(DesignatorStatement2MinusMinus arg) {
		Obj temp = arg.getDesignator().obj;

		if( temp.getKind() == Obj.Var ) {
			Code.load(temp);
			Code.loadConst(1);
			Code.put(Code.sub);
			Code.store(temp);		// skidamo sa Expr Stack-a VAL i upisujemo ga u lokalnu ili globalnu promeljivu
			return;
		}
		
		Code.put(Code.dup2);
		Code.put(Code.aload);
		Code.loadConst(1);
		Code.put(Code.sub);
		Code.put(Code.astore);		// skidamo sa Expr Stack-a ADR, INDEX i VAL i upisujemo ga u element niza
	}

	
	
	public void visit(DesignatorStatementActPArs arg) {		// funkcija bez znaka dodele levo
		Obj temp = arg.getDesignator().obj;
		int temp2 = temp.getAdr() - Code.pc;
		Code.put(Code.call);		// pozivamo funkciju na pomeraju temp2 od pc-a		
		Code.put2(temp2);
		
		if(temp.getType() != Tab.noType) {
			Code.put(Code.pop);		// skidanje VAL sa Expr Stack-a ako je f-ja imala povratnu vrednost
		}
	}
	
	
	
	public void visit(DesignatorStatement2ActPArs arg) {		// funkcija bez znaka dodele levo
		Obj temp = arg.getDesignator().obj;
		int temp2 = temp.getAdr() - Code.pc;
		Code.put(Code.call);		// pozivamo funkciju na pomeraju temp2 od pc-a		
		Code.put2(temp2);
		
		if(temp.getType() != Tab.noType) {
			Code.put(Code.pop);		// skidanje VAL sa Expr Stack-a ako je f-ja imala povratnu vrednost
		}
	}
	
	
	
	//------------------------------------------------------------------------------------------
	// Designator - ne stavljam u Designator load zato sto to samo stavljam kada je na desnoj strani znaka jednako, stavljam ga u Factor delu
	//------------------------------------------------------------------------------------------
	
	
	
	public void visit(DesignatorPromenljiva arg) {}		// VAL je vec na Expr Stack-u - iz Expr
	
	
	
	public void visit(DesignatorElementNiza arg) {
		Obj temp = Tab.find(arg.getNazivNiza());
		Code.load(temp);		// stavljamo ADR na Expr Stack mesto pre VAL koji je vec na njemu - iz Expr
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
	}
	
	
	
	//------------------------------------------------------------------------------------------
	// Factor
	//------------------------------------------------------------------------------------------
	
	
	
	public void visit(FactorDesignator arg) {
		Obj temp = arg.getDesignator().obj;
		
		if(temp.getKind() == Obj.Var || temp.getKind() == Obj.Con) {	// VAL je vec na Expr Stack-u - iz Expr
			Code.load(temp);		// stavljamo VAL promenljive na Expr Stack jer je na desnoj strani znaka jednako
		}
		
		if(temp.getKind() == Obj.Elem) { // ADR i VAL je vec na Expr Stack-u -  iz Designator( za niz ) i Expr
				
			if(temp.getType().getElemType() == Tab.charType) {
				Code.put(Code.baload);		// stavljamo VAL elementa niza na Expr Stack jer je na desnoj strani znaka jednako, a skidamo ADR i VAL sa istog
			} else {
				Code.put(Code.aload); 		// stavljamo VAL elementa niza na Expr Stack jer je na desnoj strani znaka jednako, a skidamo ADR i VAL sa istog
			}
		}
	}
	
	

	public void visit(FactorDesignatorFunction arg) {		// funkcija sa znaka dodele levo
		Obj temp = arg.getDesignator().obj;
		int temp2 = temp.getAdr() - Code.pc;
		Code.put(Code.call);		// pozivamo funkciju na pomeraju temp2 od pc-a			
		Code.put2(temp2);		// dodaje se VAL na Expr Stack
	}
	
	
	
	public void visit(FactorNumber arg) {
		Code.loadConst(arg.getN1());		// stavljamo VAL na Expr Stack
	}
	
	
	
	public void visit(FactorChar arg) {
		Code.loadConst(arg.getC1().charAt(1));		// stavljamo VAL na Expr Stack
	}
	
	
	
	public void visit(FactorBool arg) {
		if("true".equalsIgnoreCase(arg.getB1())){		// stavljamo VAL na Expr Stack
			Code.loadConst(1);
		} else {
			Code.loadConst(0);
		}
	}
	
	
	
	public void visit(FactorNew arg) {
		// stavio sam ADR niza na Expr Stack, dok je N vec bilo na njemu - iz Expr
		Struct temp = arg.getType().struct;
		
		if(temp.getKind() == Struct.Enum) {	// za set
			Code.loadConst(1);
			Code.put(Code.add);
			Code.put(Code.newarray);
			Code.loadConst(1);
			return;
		}
		
		Code.put(Code.newarray);
		
		if(temp == Tab.charType) {
			Code.loadConst(0);		// vrsta niza
		} else {
			Code.loadConst(1);		// vrsta niza
		}
	}
	
	
	
	public void visit(FactorExpr arg) {}		// VAL je vec na Expr Stack-u - iz Expr
	
	
	
	//------------------------------------------------------------------------------------------
	// Term
	//------------------------------------------------------------------------------------------
	
	
	
	public void visit(TermFactor arg) {}		// VAL je vec na Expr Stack-u - iz Factora
	
	
	
	public void visit(TermMulop arg) {		// VAL1 i VAL2 su vec na Expr Stack-u - iz Factora
		Mulop temp = arg.getMulop();
		
		if(temp instanceof Puta) {
			Code.put(Code.mul);		// skidamo VAL1 i VAL2 a stavljamo VAL na Expr Stack
			return;
		}
		if(temp instanceof Podeljeno) {
			Code.put(Code.div);		// skidamo VAL1 i VAL2 a stavljamo novi VAL na Expr Stack
			return;
		}
		
		Code.put(Code.rem);		// skidamo VAL1 i VAL2 a stavljamo novi VAL na Expr Stack
	}
	
	
	
	//------------------------------------------------------------------------------------------
	// Expr
	//------------------------------------------------------------------------------------------
	
	
	
	public void visit(ExprTermPlus arg) {}		// VAL je vec na Expr Stack-u -  iz Terma
	
	
	
	public void visit(ExprTermMinus arg) {		// VAL je vec na Expr Stack-u -  iz Terma
		Code.put(Code.neg);		// skidamo VAL i stavljamo novi VAL na Expr Stack 	
	}
	
	
	
	public void visit(ExprAddop arg) {		// VAL1 i VAL2 su vec na Expr Stack-u - iz Terma
		Addop temp = arg.getAddop();
		
		if(temp instanceof Plus) {
			Code.put(Code.add);		// skidamo VAL1 i VAL2 a stavljamo novi VAL na Expr Stack
		} else {
			Code.put(Code.sub);		// skidamo VAL1 i VAL2 a stavljamo novi VAL na Expr Stack
		}
	}
	
	
	
	public void visit(ExprMap arg) {
		int adr1 = arg.getDesignator().obj.getAdr();
		Obj des2 = arg.getDesignator1().obj;
		int jmp1 = 0;
		
		Code.loadConst(0);	// ret=0
		Code.loadConst(0);	// ret i=0
		jmp1 = Code.pc;
		
		Code.put(Code.dup);	// ret i i
		Code.load(des2);	// ret i i adr2
		Code.put(Code.dup_x1);	// ret i adr2 i adr2
		Code.put(Code.pop);	// ret i adr2 i 
		Code.put(Code.aload);	// ret i val
		Code.put(Code.call);
		Code.put2(adr1 - Code.pc + 1);	// ret1 i ret2
		
		Code.put(Code.dup_x1);	// ret1 ret2 i ret2
		Code.put(Code.pop);	// ret1 ret2 i
		Code.put(Code.dup_x2);	// i ret1 ret2 i
		Code.put(Code.pop);	// i ret1 ret2
		Code.put(Code.add);	// i ret
		Code.put(Code.dup_x1);	// ret i ret
		Code.put(Code.pop);	// ret i
		Code.loadConst(1);// ret i 1
		Code.put(Code.add);	// ret i+1=i
		Code.put(Code.dup);	// ret i i
		Code.load(des2);	// ret i i adr2
		Code.put(Code.arraylength);	// ret i i len
		Code.putFalseJump(Code.ge, jmp1);	// ret i
		Code.put(Code.pop);	// ret
	}
	
	
	
	//------------------------------------------------------------------------------------------
	// Condition
	//------------------------------------------------------------------------------------------
	
	
	
	public void visit(CondFact arg) {
		CondFactOptions temp = arg.getCondFactOptions();
		
		if(temp instanceof YesCondFactOption) {		// dva VAL su vec na Expr Stack-u - iz Expr
			Relop temp2 = ((YesCondFactOption) temp).getRelop();
			
			if(temp2 instanceof JeJednako)		// skidamo dva VAL sa Expr Stack-a ovim operacijama
				Code.putFalseJump(Code.eq, 0);
			else if(temp2 instanceof NijeJednako)
				Code.putFalseJump(Code.ne, 0);
			else if(temp2 instanceof Vece)
				Code.putFalseJump(Code.gt, 0);
			else if(temp2 instanceof VeceIliJednako)
				Code.putFalseJump(Code.ge, 0);
			else if(temp2 instanceof Manje)
				Code.putFalseJump(Code.lt, 0);
			else		// ManjeIliJednako
				Code.putFalseJump(Code.le, 0);
			
			jumpCondFactFalse.peek().add(Code.pc - 2);		// svaki CodeFact stavljamo da primi adresu na koju skace ako je false
		} 
		else {				// jedno VAL je vec na Expr Stack-u - iz Expr
			Code.loadConst(0);
			Code.putFalseJump(Code.ne, 0);		// skidamo dva VAL sa Expr Stack-a ovim operacijama
			jumpCondFactFalse.peek().add(Code.pc - 2);		// svaki CodeFact stavljamo da primi adresu na koju skace ako je false
		}
	}
	
	
	
	public void visit(ConditionIli arg) {
		Code.putJump(0) ;		// treba fixup za skok na if	
		jumpCondFactTrue.peek().add(Code.pc - 2);
		
		int temp = 0;
		while(temp < jumpCondFactFalse.peek().size()) {
			Code.fixup(jumpCondFactFalse.peek().get(temp));
			temp++;
		}
		jumpCondFactFalse.peek().clear();
	}
	
	
	
	//------------------------------------------------------------------------------------------
	// IF - ELSE
	//------------------------------------------------------------------------------------------
	
	
	
	public void visit(IfStart arg) {
		jumpCondFactTrue.push(new ArrayList<Integer>());
		jumpCondFactFalse.push(new ArrayList<Integer>());
	}
	
	
	
	public void visit(IfCondition arg) {		// pocetak if-a
		int temp = 0;
		while(temp < jumpCondFactTrue.peek().size()) {
			Code.fixup(jumpCondFactTrue.peek().get(temp));
			temp++;
		}
		
		jumpCondFactTrue.peek().clear();	// mogu ovde i pop da stavim
	}
	
	
	
	public void visit(NoElseOption arg) {	// nema else dela
		int temp = 0;
		while(temp < jumpCondFactFalse.peek().size()) {
			Code.fixup(jumpCondFactFalse.peek().get(temp));
			temp++;
		}
		jumpCondFactFalse.peek().clear();
	}
	
	
	
	public void visit(ElseStart arg) {	// nema else dela
		Code.putJump(0);	// da preskocimo else granu
		jumpOverElse.push(Code.pc - 2);
		
		int temp = 0;
		while(temp < jumpCondFactFalse.peek().size()) {
			Code.fixup(jumpCondFactFalse.peek().get(temp));
			temp++;
		}
		jumpCondFactFalse.peek().clear();
	}
	
	
	
	public void visit(YesElseOption arg) {
		Code.fixup(jumpOverElse.pop());
	}
	
	
	
	public void visit(StatementIf arg) {	// zavrsetak if-elsa celog
		jumpCondFactTrue.pop();
		jumpCondFactFalse.pop();
	}
	
	
	
	//------------------------------------------------------------------------------------------
	// DO - WHILE
	//------------------------------------------------------------------------------------------
	
	
	public void visit(DoWhileStart arg) {
		jumpCondFactTrue.push(new ArrayList<Integer>());
		jumpCondFactFalse.push(new ArrayList<Integer>());
		jumpOnDo.push(Code.pc);
		jumpBreak.push(new ArrayList<Integer>());
		jumpContinue.push(new ArrayList<Integer>());
	}
	
	
	
	public void visit(StatementDoWhile arg) {
		// ovde postavljamo CondFact-false da skoci i oslobadjamo se 2 reda Steka
		int temp = 0;
		while(temp < jumpCondFactFalse.peek().size()) {
			Code.fixup(jumpCondFactFalse.peek().get(temp));
			temp++;
		}
		jumpCondFactFalse.peek().clear();
		
		temp = 0;
		while(temp < jumpBreak.peek().size()) {
			Code.fixup(jumpBreak.peek().get(temp));
			temp++;
		}
		
		jumpCondFactTrue.pop();
		jumpCondFactFalse.pop();
		jumpBreak.pop();
		jumpOnDo.pop();
	}
	
	
	
	public void visit(DoWhileCondition arg) {
		// vrv sam ga bezveze izdvoio
	}
	
	
	
	public void visit(YesDoWhileCondition arg) {
		// ovde ako je true bio uslov skacemo na do-gore a na false izlazimo iz doWhile-a
		int temp = 0;
		while(temp < jumpCondFactTrue.peek().size()) {
			Code.fixup(jumpCondFactTrue.peek().get(temp));
			temp++;
		}
		jumpCondFactTrue.peek().clear();
		
		temp = jumpOnDo.peek();
		Code.putJump(temp);			// skacemo na do
	}
	
	
	
	public void visit(NoDoWhileCondition arg) {
		// ovde odmah skacemo na do-gore
		int temp = 0;
		while(temp < jumpCondFactTrue.peek().size()) {
			Code.fixup(jumpCondFactTrue.peek().get(temp));
			temp++;
		}
		jumpCondFactTrue.peek().clear();
		
		temp = jumpOnDo.peek();
		Code.putJump(temp);			// skacemo na do
	}
	
	
	
	public void visit(DoWhileConditionDesignatorStatement arg) {
		//ovde ako je true bio uslov skacemo na do-gore a na false izlazimo iz doWhile-a
		int temp = 0;
		while(temp < jumpCondFactTrue.peek().size()) {
			Code.fixup(jumpCondFactTrue.peek().get(temp));
			temp++;
		}
		jumpCondFactTrue.peek().clear();
		
		//temp = jumpOnDo.get(jumpOnDo.size() - 1);
		temp = jumpOnDo.peek();
		Code.putJump(temp);			// skacemo na do
	}
	
	
	
	public void visit(StatementBreak arg) {
		Code.putJump(0); // skok na izlaz iz petlje
		jumpBreak.peek().add(Code.pc - 2);
	}
	
	
	
	public void visit(StatementContinue arg) {
		Code.putJump(0); // skok na while iz petlje
		jumpContinue.peek().add(Code.pc - 2);
	}
	
	
	
	public void visit(DoWhileEnd arg) {
		int temp = 0;
		while(temp < jumpContinue.peek().size()) {
			Code.fixup(jumpContinue.peek().get(temp));
			temp++;
		}
		jumpContinue.pop();	
	}
	
	

}
