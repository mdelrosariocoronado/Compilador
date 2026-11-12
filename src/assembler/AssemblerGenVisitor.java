package assembler;


import ast.*;

public class AssemblerGenVisitor implements AstVisitorPattern {
    //usamos ASTvisitor aca para recorrer el arbol ast, generando las instrucciones que van a AsmFinal

    private RegisterManagement regManager;
    private JumpLabels labelManager;

    private AsmFinal asm;

    public AssemblerGenVisitor (AsmFinal asm){
        this.asm = asm;
        this.regManager = new RegisterManagement();
        this.labelManager = new JumpLabels();
    }

    public String getAsm (){
        return asm.toString();
    }

    @Override 
    public void visit(Block node){
        for (Node sentence : node.getSentences()) {
            sentence.accept(this);
        }
    }

     @Override 
    public void visit(Operation node){
        String op = node.getLexeme();

        if ("REPEAT_WHILE".equalsIgnoreCase(op)){
            generateRepeatWhile(node);
        } else if ("IF".equalsIgnoreCase(op)){
            generateIf(node);
        } else if (":=".equalsIgnoreCase(op)){
            generateAssig(node);
        } else {
            generateBinaryOp(node);
        }
        
    }


    public void generateRepeatWhile(Operation node){
        String startLabel = labelManager.newLabel();
        String endLabel = labelManager.newLabel();

        asm.append(startLabel+":\n");


        if (node.getLeft() != null ) node.getLeft().accept(this);
        if (node.getRight() != null ) node.getRight().accept(this);

        asm.append("    JNE " + startLabel + "\n");
        asm.append(endLabel + ":\n");

    }

    public void generateIf(Operation node){
        String elseLabel = labelManager.newLabel();
        String endLabel = labelManager.newLabel();

        if (node.getLeft() != null){
            node .getLeft().accept(this);
        }

        asm.append("    JE "+ elseLabel +"\n");

        if (node.getRight()!= null ){
            node.getRight().accept(this);
        }

        asm.append("    JMP"+ endLabel +":\n");

        asm.append(elseLabel + ":\n");

        asm.append(endLabel+ ":\n");
    }

    public void generateAssig( Operation node){
        if( node.getRight() != null){
            node.getRight().accept(this);
        }
        String target = getMangledName(node.getLeft());

        asm.append("    MOV"+ target +"AX\n");

    }

    private String getMangledName(Node node){
        if (node instanceof Leaf){
            return "_" + node.getLexeme().replace(":","_").replace("$", "_");
        }
        return node.getLexeme();
    }


    public void generateBinaryOp(Operation node){
        String operator = node.getLexeme();

        if (node.getLeft() != null){
            node.getLeft().accept(this);
        }

        String regLeft = regManager.getFreeRegs();
        asm.append("    MOV " + regLeft + ", AX\n");

        if (node.getRight() != null){
            node.getRight().accept(this);
        }

        switch (operator){ 
            case "+":
                asm.append("    ADD "+ regLeft + ", AX\n");
                asm.append("    MOV AX, "+ regLeft+ "\n");
                break;

            case "-":
                asm.append("    SUB "+ regLeft + ", AX\n");
                asm.append("    MOV AX, "+ regLeft+ "\n");
                break;
            case "/":
                asm.append("    MOV CX, AX \n"); //mover divisor a cx
                asm.append("    MOV AX, "+ regLeft+ "\n"); //dividendo a AX
                asm.append("    CWD\n"); //extender signo de ax a dx:ax
                asm.append("    IDIV CX\n"); //result en AX
                break;

            case "*":

                asm.append("    IMUL AX, "+ regLeft+ ", AX\n");
                asm.append("    MOV AX, "+ regLeft+ "\n");
                break;

            case "<":
            case ">":
            case "==":
            case ">=":
            case "<=":
            case "!=":
                
                asm.append("    CMP AX, "+ regLeft+ ", AX\n");
                break;

        }

        regManager.freeRegs(regLeft);

    }

     @Override 
    public void visit(FuncCall node){
        
    }

     @Override 
    public void visit(Leaf node){
        String lexeme = node.getLexeme();

        if (isNumericConstant(lexeme)){
            String value = extractNumericValue(lexeme);
            asm.append("    MOV AX," +value + "\n");
        } else {
            String varName = getMangledName(node);
            asm.append("    MOV AX," +varName + "\n");
        }
    }

    private boolean isNumericConstant(String lexeme) {
        if (lexeme == null || lexeme.isEmpty()) return false;
        return lexeme.matches("^\\d+.*");
    }

    private String extractNumericValue(String lexeme) {
        if (lexeme == null) return "";
        return lexeme.split("\\$")[0];
    }


     @Override 
    public void visit(UnaryOp node){
        String op = node.getLexeme();

        if ("cuerpo".equalsIgnoreCase(op) || "cond".equalsIgnoreCase(op) || "then".equalsIgnoreCase(op) || "else".equalsIgnoreCase(op)){
            if (node.getChild()!= null){
                node.getChild().accept(this);
            }
        } else if ( "POUT".equalsIgnoreCase(op)){
            if (node.getChild()!= null){
                asm.append("    invoke Stdout, addr "+ node.getChild().getLexeme()+"\n");
            }
        }
    }

}
