package assembler;


import java.util.List;
import java.util.Map;

import ast.*;
import model.SymbolTableEntry;
import tables.SymbolTable;

public class AssemblerGenVisitor implements AstVisitorPattern {
    // Usamos AstVisitorPattern para recorrer el arbol AST, generando las instrucciones que van a AsmFinal

    private static final String ERR_OVERFLOW_INT = "_error_overflow_int";
    private static final String ERR_OVERFLOW_FLOAT = "_error_overflow_float";
    private static final String ERR_DIV_ZERO = "_error_div_zero";
    private static final String ERR_LOSS_INFO = "_error_loss_info";
    private static final String ERR_TOUS_DECIMAL = "_error_tous_decimal";
    private static final String ERR_TOUS_NEGATIVE = "_error_tous_negative";
    private static final String ERR_TOUS_OVERFLOW = "_error_tous_overflow";
    private static final String ERR_INDEX_BOUNDS = "_error_index_bounds";

    private static class PositionalAccessInfo {
        final String target;
        final int bytesOffset;
        final boolean isDouble;

        PositionalAccessInfo(String target, int bytesOffset, boolean isDouble) {
            this.target = target;
            this.bytesOffset = bytesOffset;
            this.isDouble = isDouble;
        }
    }
    
    private JumpLabels labelManager;
    private AsmFinal asm;
    private SymbolTableEntry currentClass;

    public AssemblerGenVisitor (AsmFinal asm){
        this.asm = asm;
        this.labelManager = new JumpLabels();
    }

    //correccion 2 de reentrega
    public void setCurrentClass(SymbolTableEntry currentClass) {
        this.currentClass = currentClass;
    }

    public SymbolTableEntry getClassOfMethod(SymbolTableEntry methodEntry) {
        // busca en TS la clase a la que pertenece un metodo
        if (methodEntry == null) {
            return null;
        }

        for (SymbolTableEntry entry : SymbolTable.getAllEntries().values()) {
            boolean isClass = "nombre de clase".equals(entry.getUse());
            if (isClass && entry.getClassMethods() instanceof Map) {
                Map<?, ?> methods = (Map<?, ?>) entry.getClassMethods();
                if (methods.containsValue(methodEntry)) {
                    return entry;
                }
            }
        }
        return null;
    }

    private int getCurrentClassAttributeOffset(Node node) {
        //para devolver offset (leaf -> atributo de clase actual) o sino -1 
        if (currentClass == null || !(node instanceof Leaf)) {
            return -1;
        }

        Leaf leaf = (Leaf) node;
        SymbolTableEntry entry = leaf.getEntry() != null
                ? leaf.getEntry()
                : SymbolTable.getEntry(leaf.getLexeme());
        if (entry == null) {
            return -1;
        }

        List<SymbolTableEntry> classAttrs = SymbolTable.getAllAttributes(currentClass);
        int attrIndex = findAttributeIndex(classAttrs, entry);
        if (attrIndex < 0) {
            return -1;
        }

        return getAccumulatedOffset(currentClass, attrIndex);
    }

    private int getInheritedBaseOffset(SymbolTableEntry instanceClass, SymbolTableEntry methodClass) {
        // calcula en que byte si se llama metodo heredadp
        if (instanceClass == null || methodClass == null || instanceClass == methodClass) {
            return 0;
        }

        List<SymbolTableEntry> methodClassAttrs = SymbolTable.getAllAttributes(methodClass);
        if (methodClassAttrs.isEmpty()) {
            return 0;
        }

        SymbolTableEntry firstParentAttr = methodClassAttrs.get(0);
        List<SymbolTableEntry> instanceAttrs = SymbolTable.getAllAttributes(instanceClass);
        int startIndex = findAttributeIndex(instanceAttrs, firstParentAttr);
        if (startIndex < 0) {
            return 0;
        }

        return getAccumulatedOffset(instanceClass, startIndex);
    }

    private int findAttributeIndex(List<SymbolTableEntry> attributes, SymbolTableEntry target) {
        for (int i = 0; i < attributes.size(); i++) {
            SymbolTableEntry current = attributes.get(i);
            if (current == target || current.getLexeme().equals(target.getLexeme())) {
                return i;
            }
        }
        return -1;
    }

    public String getAsm (){
        return asm.toString();
    }

    public String getTempDeclarations() {
        return labelManager.generateTempDeclarations();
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
        } else if (":=".equalsIgnoreCase(op) || "=".equals(op) || "Asignacion en expresion".equalsIgnoreCase(op)){
            generateAssig(node);
            return;
        } else if (".".equals(op)) {  // llamar metodos de clases (obj.metodo)
            generateMethodCall(node);
        } else if ("[]".equals(op)){
            generateAttributes(node);
        } else if ("+".equals(op) || "-".equals(op) || "*".equals(op) || "/".equals(op) ||
            "==".equals(op) || "!=".equals(op) || "<".equals(op) || "<=".equals(op) || 
            ">".equals(op)  || ">=".equals(op))
        {       
            boolean isDouble = "DOUBLEF".equalsIgnoreCase(node.getType())
                || (node.getLeft() != null && "DOUBLEF".equalsIgnoreCase(node.getLeft().getType()));
            if (isDouble) {
                generateBinaryOpDF(node);
            } else {
                generateBinaryOp(node);
            }
        }   
        
    }

    private PositionalAccessInfo resolvePositionalAccess(Operation indexNode) {
        Leaf objLeaf = (Leaf) indexNode.getLeft();
        Node offsetNode = indexNode.getRight();
        String target = getMangledName(objLeaf);

        int pos = parseOffsetValue(offsetNode);

        String className = null;
        if (objLeaf != null) {
            if (objLeaf.getEntry() != null) {
                className = objLeaf.getEntry().getType();
            }
            if (className == null) {
                className = objLeaf.getType();
            }
        }

        SymbolTableEntry classEntry = getClassEntry(className);
        int bytesOffset = getAccumulatedOffset(classEntry, pos);
        String attrType = getAttributeType(classEntry, pos);
        if (attrType == null) {
            attrType = indexNode.getType();
        }

        boolean isDouble = "DOUBLEF".equalsIgnoreCase(attrType);
        return new PositionalAccessInfo(target, bytesOffset, isDouble);
    }


    private boolean isStaticPositionalIndex(Node indexNode) {
        if (!(indexNode instanceof Leaf)) return false;
        SymbolTableEntry entry = ((Leaf) indexNode).getEntry();
        if (entry == null) return false;
        return isNumericConstant(entry.getLexeme()) || "COMPTIME".equals(entry.getUse());
    }

    public void generateAttributes(Operation node){
        if (isStaticPositionalIndex(node.getRight())) {
            //camino estatico
            PositionalAccessInfo info = resolvePositionalAccess(node);
            if (info.isDouble) {
                asm.append("    FLD qword ptr [" + info.target + " + " + info.bytesOffset + "]\n");
            } else {
                asm.append("    MOV AX, word ptr [" + info.target + " + " + info.bytesOffset + "]\n");
            }
            return; //corta aca
        }
        //camino dinamico (clases de mismo tipo con var/param USHORTINT)
        String mangled = getMangledName(node.getLeft());
        SymbolTableEntry objEntry = ((Leaf) node.getLeft()).getEntry();
        SymbolTableEntry classEntry = getClassEntry(objEntry.getType());
        int totalAttrs = SymbolTable.getAllAttributes(classEntry).size();
        String attrType = node.getType(); // tiene el tipo desde parser en positionalAccess
        
        node.getRight().accept(this); // evaluamos indice 

        //pasa a 32 bits en EBX y validar rango [0, totalAttrs - 1]
        asm.append("    MOVZX EBX, AX\n");
        asm.append("    CMP EBX, " + totalAttrs + "\n");
        asm.append("    JAE " + ERR_INDEX_BOUNDS + "\n");
    
        //Leer desde memoria escalando por 2 bytes (USHORTINT) u 8 bytes (DOUBLEF)
        if ("DOUBLEF".equals(attrType)) {
            asm.append("    FLD QWORD PTR [" + mangled + " + EBX*8]\n");
        } else {
            asm.append("    MOV AX, WORD PTR [" + mangled + " + EBX*2]\n");
        }

    }

    public void generateMethodCall(Operation node){
        if (node.getRight() instanceof FuncCall) {
            Leaf receiver = (node.getLeft() instanceof Leaf) ? (Leaf) node.getLeft() : null;
            emitCall((FuncCall) node.getRight(), receiver);
        } else if (node.getRight() instanceof Operation) {
            node.getRight().accept(this);
        } else if (node.getRight() instanceof Leaf) {
            Leaf objLeaf = (Leaf) node.getLeft();
            String mangled_obj = getMangledName(objLeaf); 
            
            if ("DOUBLEF".equalsIgnoreCase(node.getType())) {
                asm.append("    FLD qword ptr [" + mangled_obj + "]\n");
            } else {
                asm.append("    MOV AX, word ptr [" + mangled_obj + "]\n");
            }
        }
        return;
    }


    public void generateRepeatWhile(Operation node){
        String startLabel = labelManager.newLabel();
        String endLabel = labelManager.newLabel();

        asm.append(startLabel+":\n");


        if (node.getLeft() != null ) node.getLeft().accept(this);
            
        if (node.getRight() != null ) {
            Node condReal = node.getRight();
            if (condReal instanceof UnaryOp && "condicion".equalsIgnoreCase(condReal.getLexeme())) {
                condReal = ((UnaryOp) condReal).getChild(); // O .getChild() / .getRight() segun el metodo del UnaryOp
            }

            if (condReal != null) {
                condReal.accept(this);

                String op = (condReal.getLexeme() != null) ? condReal.getLexeme() : "==";
                
                
                String jumpInst = getJumpTrue(op);

                asm.append("    " + jumpInst +" " +startLabel +"\n");
            }
        }

        asm.append(endLabel + ":\n");

    }

    private String getJumpTrue(String op) {
        switch (op.toUpperCase()) {
            
        case "==": return "JE";
        case "!=": return "JNE";
        case "<":  return "JB";   
        case "<=": return "JBE";  
        case ">":  return "JA";   
        case ">=": return "JAE";  
        default:   return "JNE";
        }

    }

    
    public void generateIf(Operation node) {
        String elseLabel = labelManager.newLabel();
        String endLabel = labelManager.newLabel();


        Node condReal = node.getLeft();
        if (condReal instanceof UnaryOp && "condicion".equalsIgnoreCase(condReal.getLexeme())) {
            condReal = ((UnaryOp) condReal).getChild();
        }

        if (condReal != null) {
            condReal.accept(this); 
        }

        
        String op = (condReal instanceof Operation) ? condReal.getLexeme() : "==";
        String jumpFalse = getJumpFalse(op);

    
        asm.append("    " + jumpFalse + " " + elseLabel + "\n");

        Node bodyNode = node.getRight(); 
        Node thenNode = null;
        Node elseNode = null;

        if (bodyNode instanceof Operation && "cuerpo".equalsIgnoreCase(bodyNode.getLexeme())) {
            thenNode = ((Operation) bodyNode).getLeft(); 
            elseNode = ((Operation) bodyNode).getRight();
        } else {
            thenNode = bodyNode;
        }

   
        Node blockThenReal = thenNode;
        if (thenNode instanceof UnaryOp && "then".equalsIgnoreCase(thenNode.getLexeme())) {
            blockThenReal = ((UnaryOp) thenNode).getChild();
        }

        
        if (blockThenReal != null) {
            blockThenReal.accept(this);
        }

        asm.append("    JMP " + endLabel + "\n");

        asm.append(elseLabel + ":\n");

        if (elseNode != null) {
            Node blockElseReal = elseNode;
            if (elseNode instanceof UnaryOp && "else".equalsIgnoreCase(elseNode.getLexeme())) {
                blockElseReal = ((UnaryOp) elseNode).getChild();
            }
            if (blockElseReal != null) {
                blockElseReal.accept(this);
            }
        }

        asm.append(endLabel + ":\n");
    }   


    private String getJumpFalse(String op) {
        switch (op.toUpperCase()) {
            case "==": return "JNE";  
            case "!=": return "JE";   
            case "<":  return "JAE";  
            case "<=": return "JA";   
            case ">":  return "JBE"; 
            case ">=": return "JB";   
            default:   return "JNE";
        }
    }

    public void generateAssig(Operation node) {
        Node left = node.getLeft();
        Node right = node.getRight();

        if (left instanceof Leaf) {
            SymbolTableEntry leftEntry = ((Leaf) left).getEntry();
            if (leftEntry != null && leftEntry.getAttribute("uso") != null
                    && "COMPTIME".equalsIgnoreCase(leftEntry.getAttribute("uso").toString())) {
                return; 
            }
        }

        if (left instanceof Leaf && right instanceof Leaf) {
            Leaf leftLeaf = (Leaf) left;
            Leaf rightLeaf = (Leaf) right;
            SymbolTableEntry leftClass = getLeafClass(leftLeaf);
            SymbolTableEntry rightClass = getLeafClass(rightLeaf);
            if (leftClass != null && rightClass != null) {
                copyObjects(leftLeaf, leftClass, rightLeaf, rightClass);
                return;
            }
        }

        boolean isDouble = false;
        String target = "";
        int bytesOffset = 0;
        boolean isPositional = false;
        boolean isDynamicPositional = false;
        Node dynamicIndexNode = null;
        int totalClassAttributes = 0;
        boolean isDotAccess = false;
        boolean isSimpleVar = false;

        if (left instanceof Operation && "[]".equals(((Operation) left).getLexeme())) {
            isPositional = true;
            Operation indexNode = (Operation) left;
            Leaf objLeaf = (Leaf) indexNode.getLeft();
            Node offsetNode = indexNode.getRight();
            target = getMangledName(objLeaf);

            String className = null;
            if (objLeaf != null) {
                if (objLeaf.getEntry() != null) {
                    className = objLeaf.getEntry().getType();
                }
                if (className == null) {
                    className = objLeaf.getType();
                }
            }
            SymbolTableEntry classEntry = getClassEntry(className);

            if (isStaticPositionalIndex(offsetNode)) {
                // estatico en clase heterogenea
                int pos = parseOffsetValue(offsetNode);
                bytesOffset = getAccumulatedOffset(classEntry, pos);
                String attrType = getAttributeType(classEntry, pos);
                if (attrType == null) {
                    attrType = left.getType();
                }
                isDouble = "DOUBLEF".equalsIgnoreCase(attrType);
            } else {
                // dinamico en clase homogenea
                isDynamicPositional = true;
                dynamicIndexNode = offsetNode;
                totalClassAttributes = SymbolTable.getAllAttributes(classEntry).size();
                isDouble = "DOUBLEF".equalsIgnoreCase(left.getType());
            }

        } else if (left instanceof Operation && ".".equals(((Operation) left).getLexeme())) {
            isDotAccess = true;
            Operation dotNode = (Operation) left;
            Leaf objLeaf = (Leaf) dotNode.getLeft();
            target = getMangledName(objLeaf);
            bytesOffset = 0;
            isDouble = "DOUBLEF".equalsIgnoreCase(left.getType());
        } else if (left instanceof Leaf) {
            isSimpleVar = true;
            Leaf leftLeaf = (Leaf) left;
            target = getMangledName(leftLeaf);
            isDouble = "DOUBLEF".equalsIgnoreCase(leftLeaf.getType());
            if (!isDouble && leftLeaf.getEntry() != null) {
                isDouble = "DOUBLEF".equalsIgnoreCase(leftLeaf.getEntry().getType());
            }
        }

        if (!isDouble && node.getType() != null) {
            isDouble = "DOUBLEF".equalsIgnoreCase(node.getType());
        }
        if (!isDouble && right != null && "DOUBLEF".equalsIgnoreCase(right.getType())) {
            isDouble = true;
        }

        int attrOffset = -1;
        if (left instanceof Leaf) {
            attrOffset = getCurrentClassAttributeOffset(left);
        }

        if (right != null) {
            right.accept(this);
        }

        boolean isInline = "Asignacion en expresion".equalsIgnoreCase(node.getLexeme());
        String fstOp = isInline ? "    FST " : "    FSTP ";

        if (isDynamicPositional) {
            //emision en ejecucion
            if (isDouble){
                dynamicIndexNode.accept(this);
                asm.append("    MOVZX EBX, AX\n");
                asm.append("    CMP EBX, " + totalClassAttributes + "\n");
                asm.append("    JAE " + ERR_INDEX_BOUNDS + "\n");
                asm.append(fstOp + "qword ptr [" + target + " + EBX*8]\n");
            } else {
                asm.append("    PUSH AX\n");
                dynamicIndexNode.accept(this);
                asm.append("    MOVZX EBX, AX\n");
                asm.append("    POP AX\n");
                asm.append("    CMP EBX, " + totalClassAttributes + "\n");
                asm.append("    JAE " + ERR_INDEX_BOUNDS + "\n");
                asm.append("    MOV word ptr [" + target + " + EBX*2], AX\n");
            }
        } else if (isPositional || isDotAccess) {
            //estatica
                if (isDouble) {
                    asm.append(fstOp + "qword ptr [" + target + " + " + bytesOffset + "]\n");
                } else {
                    asm.append("    MOV word ptr [" + target + " + " + bytesOffset + "], AX\n");
                }
            } else if (attrOffset >= 0) {
                asm.append("    MOV ESI, @this\n");
                if (isDouble) {
                    asm.append(fstOp + "qword ptr [ESI + " + attrOffset + "]\n");
                } else {
                    asm.append("    MOV word ptr [ESI + " + attrOffset + "], AX\n");
                }
            } else if (isSimpleVar) {
                if (isDouble) {
                    asm.append(fstOp + target + "\n");
                } else {
                    asm.append("    MOV " + target + ", AX\n");
                }
            }
    }

    private SymbolTableEntry getClassEntry(String className) {
        if (className == null || className.isEmpty()) return null;
        SymbolTableEntry entry = SymbolTable.getEntry(className);
        if (entry != null && "nombre de clase".equals(entry.getUse())) {
            return entry;
        }
        for (SymbolTableEntry e : SymbolTable.getAllEntries().values()) {
            if ("nombre de clase".equals(e.getUse())) {
                String lex = e.getLexeme();
                if (lex.equals(className) || lex.startsWith(className + ":") || className.startsWith(lex + ":")) {
                    return e;
                }
            }
        }
        return entry;
    }

    private SymbolTableEntry getLeafClass(Leaf leaf) {
        if (leaf == null) return null;
        String type = (leaf.getEntry() != null && leaf.getEntry().getType() != null)
                ? leaf.getEntry().getType()
                : leaf.getType();
        return getValidClassEntry(type);
    }

    private SymbolTableEntry getValidClassEntry(String className) {
        SymbolTableEntry entry = getClassEntry(className);
        return (entry != null && "nombre de clase".equals(entry.getUse())) ? entry : null;
    }

    private int getAttributeSizeBytes(String attrType) {
        if ("DOUBLEF".equalsIgnoreCase(attrType)) {
            return 8;
        }
        SymbolTableEntry attrClass = getValidClassEntry(attrType);
        return (attrClass != null) ? SymbolTable.getSizeBytesClass(attrClass.getLexeme()) : 2;
    }

    private String memOperand(String target, int offset, boolean viaThis) {
        return viaThis ? "[ESI + " + offset + "]" : "[" + target + " + " + offset + "]";
    }

    private void copyObjects(Leaf destLeaf, SymbolTableEntry destClass, Leaf srcLeaf, SymbolTableEntry srcClass) {
        int destAttrOffset = getCurrentClassAttributeOffset(destLeaf);
        int srcAttrOffset = getCurrentClassAttributeOffset(srcLeaf);
        boolean destViaThis = destAttrOffset >= 0;
        boolean srcViaThis = srcAttrOffset >= 0;

        if (destViaThis || srcViaThis) {
            asm.append("    MOV ESI, @this\n");
        }

        copyObjectAttributes(
                getMangledName(destLeaf), Math.max(0, destAttrOffset), destViaThis, destClass,
                getMangledName(srcLeaf), Math.max(0, srcAttrOffset), srcViaThis, srcClass);
    }

    private void copyObjectAttributes(
            String destTarget, int destBaseOffset, boolean destViaThis, SymbolTableEntry destClass,
            String srcTarget, int srcBaseOffset, boolean srcViaThis, SymbolTableEntry srcClass) {
        List<SymbolTableEntry> destAttrs = SymbolTable.getAllAttributes(destClass);
        List<SymbolTableEntry> srcAttrs = SymbolTable.getAllAttributes(srcClass);
        int count = Math.min(destAttrs.size(), srcAttrs.size());

        int destOffset = destBaseOffset;
        int srcOffset = srcBaseOffset;

        for (int i = 0; i < count; i++) {
            String destType = destAttrs.get(i).getType();
            String srcType = srcAttrs.get(i).getType();

            SymbolTableEntry destAttrClass = getValidClassEntry(destType);
            SymbolTableEntry srcAttrClass = getValidClassEntry(srcType);

            if (destAttrClass != null && srcAttrClass != null) {
                copyObjectAttributes(destTarget, destOffset, destViaThis, destAttrClass,
                                     srcTarget, srcOffset, srcViaThis, srcAttrClass);
            } else {
                String srcAddr = memOperand(srcTarget, srcOffset, srcViaThis);
                String destAddr = memOperand(destTarget, destOffset, destViaThis);

                if ("DOUBLEF".equalsIgnoreCase(destType)) {
                    asm.append("    FLD qword ptr " + srcAddr + "\n");
                    asm.append("    FSTP qword ptr " + destAddr + "\n");
                } else {
                    asm.append("    MOV AX, word ptr " + srcAddr + "\n");
                    asm.append("    MOV word ptr " + destAddr + ", AX\n");
                }
            }

            destOffset += getAttributeSizeBytes(destType);
            srcOffset += getAttributeSizeBytes(srcType);
        }
    }

    private int getAccumulatedOffset(SymbolTableEntry classEntry, int targetIndex) {
        if (classEntry == null) return targetIndex * 2;
        List<SymbolTableEntry> attrs = SymbolTable.getAllAttributes(classEntry);
        int offset = 0;
        for (int i = 0; i < targetIndex && i < attrs.size(); i++) {
            offset += getAttributeSizeBytes(attrs.get(i).getType());
        }
        return offset;
    }

    private String getAttributeType(SymbolTableEntry classEntry, int targetIndex) {
        if (classEntry != null) {
            List<SymbolTableEntry> attrs = SymbolTable.getAllAttributes(classEntry);
            if (targetIndex >= 0 && targetIndex < attrs.size()) {
                return attrs.get(targetIndex).getType();
            }
        }
        return null;
    }

    public String getMangledName(Node node) {
        if (node == null || node.getLexeme() == null) return "";
        
        String rawLexeme = node.getLexeme().trim();
        if (rawLexeme.isEmpty()) return "";

        // si ya tiene etiqueta
        SymbolTableEntry entry = SymbolTable.getEntry(rawLexeme);
        if (entry != null && entry.getAttribute("asmLabel") != null) {
            return (String) entry.getAttribute("asmLabel");
        }

        String cleanLexeme = rawLexeme.replace("$us", "").replace("$US", "")
                                    .replace("$df", "").replace("$DF", "").trim();

        String name = cleanLexeme;

        if (name.startsWith("-")) {
            name = "_neg_" + name.substring(1).replace('.', '_');
        } else {
            name = name.replace('.', '_');
        }

        if (!name.startsWith("_") && !name.startsWith("@")) {
            name = "_" + name;
        }

        return name;
    }

    private int parseOffsetValue(Node node) {
        if (node instanceof Leaf) {
            Leaf leaf = (Leaf) node;
            SymbolTableEntry entry = leaf.getEntry();
            if (entry != null && entry.getValue() != null) {
                String valStr = entry.getValue().toString();
                if (valStr.contains("$")) {
                    valStr = valStr.substring(0, valStr.indexOf('$'));
                }
                try {
                    return Integer.parseInt(valStr.trim());
                } catch (NumberFormatException ignored) {}
            }
            String lex = leaf.getLexeme();
            if (lex != null) {
                if (lex.contains("$")) {
                    lex = lex.substring(0, lex.indexOf('$'));
                }
                try {
                    return Integer.parseInt(lex.trim());
                } catch (NumberFormatException ignored) {}
            }
        }
        return 0;
    }


    public void generateBinaryOp(Operation node){
        //maneja los ushortint que usan AX,BX, ...
        String operator = node.getLexeme()!= null ? node.getLexeme() : node.getLexeme();        

        if (node.getLeft() != null){
            node.getLeft().accept(this);
        }

        // guarda el resultado del lado izquierdo en la pila de la CPU
        asm.append("    PUSH AX\n");

        if (node.getRight() != null){
            node.getRight().accept(this); //result queda en AX
        }

        asm.append("    MOV BX, AX\n"); // Mover resultado del lado derecho a BX
        asm.append("    POP AX\n");     // Recuperar resultado del lado izquierdo a AX

        switch (operator){ 
            case "+":
                asm.append("    ADD AX, BX\n");
                asm.append("    CMP AX, 255\n");
                asm.append("    JA _error_overflow_int\n"); 
                break;

            case "-":
                asm.append("    SUB AX, BX\n");
                break;
            case "/":
                asm.append("    CMP BX, 0\n"); //se lee el divisor despues del dividendo
                asm.append("    JE _error_div_zero\n"); // CHEQUEO div por 0  CONSIGNA E

                asm.append("    XOR DX, DX\n");
                asm.append("    DIV BX\n");     // AX = DX:AX / BX
                break;

            case "*":
                asm.append("    MUL BX\n"); //
                break;

            case "<":
            case ">":
            case "==":
            case ">=":
            case "<=":
            case "!=":
                
                asm.append("    CMP AX, BX\n"); 
                break;

        }

    }

    public void generateBinaryOpDF(Operation node){
        //maneja los doublef que usan st(0), 1, FMUL, FDIV porque usan el coprocesador matematico

        String operator = node.getLexeme()!= null ? node.getLexeme() : node.getLexeme();     

        if (node.getLeft() != null) {
            node.getLeft().accept(this);
        }
        
        
        if (node.getRight() != null) {
            node.getRight().accept(this);
        }

        switch (operator){ 
            case "+":
                 asm.append("    FADDP ST(1), ST(0)\n"); //st(0) = st(1)+st(0)
                break;

            case "-":
                asm.append("    FSUBP ST(1), ST(0)\n"); //st(0) = st(1)-st(0)
                break;
            case "/":
                asm.append("    FLDZ\n"); //0 en el tope para comparar conel divior
                asm.append("    FCOMP\n"); 
                asm.append("    FSTSW AX\n");
                asm.append("    SAHF\n");
                //asm.append("    TEST AL, 04h\n"); // Bit 2 = excepcion de div por 0  CONSIGNA E
                asm.append("    JE _error_div_zero\n");
                asm.append("    FDIVP ST(1), ST(0)\n"); // ST(1) / ST(0) y desapila
                break;

            case "*":
                asm.append("    FMULP ST(1), ST(0)\n"); // st(0) = st(1) * st(0)
                asm.append("    FST @aux_double\n"); // copia con 64 bits para forzar el chequeo de overflow (FPU internam es de 80 bits, no de 64)
                asm.append("    FSTSW AX\n"); //palabra de stado al reg ax
                asm.append("    TEST AL, 08h\n"); //el bit 3 (overflow exception) ((mascara 08h))
                asm.append("    JNZ _error_overflow_float\n"); // bit activo (!=0) salta a rutina de error
                break;

            case "<":
            case ">":
            case "==":
            case ">=":
            case "<=":
            case "!=":
                
                asm.append("    FXCH\n");
                asm.append("    FCOMPP\n");    
                asm.append("    FSTSW AX\n");  
                asm.append("    SAHF\n");
                break;

        }


    }


        

     @Override 
    public void visit(FuncCall node){
        emitCall(node, null);
    }

    private void emitCall(FuncCall node, Leaf receiver){
        if (node == null) return;

        SymbolTableEntry entry = SymbolTable.getEntry(node.getLexeme());
        String funcName = "";
        
         if (entry != null && entry.getAttribute("asmLabel") != null) {
            funcName = (String) entry.getAttribute("asmLabel");
        } else {
            funcName = getMangledName(node);
            if (funcName == null || funcName.trim().isEmpty()) {
                funcName = "_" + node.getLexeme();
            }
        }

        funcName = funcName.replace(":", "_");
        
        if (!funcName.startsWith("_")) {
            funcName = "_" + funcName;
        }

        List<Node> arguments = node.getArguments();

        // Correccion 1 entrega final
        if (arguments != null && !arguments.isEmpty()) {
            int n = arguments.size();
            String[] aux_temp = new String[n];
            String[] param_formal = new String[n];
            boolean[] doubleArray = new boolean[n];

            for (int i = 0; i < n; i++) {  // evaluar cada argumento y guardar en aux temporales
                Node arg = arguments.get(i);
                if (arg instanceof Operation && ":=".equals(arg.getLexeme())) {
                     Operation copyOp = (Operation) arg;
                    Node formalNode = copyOp.getLeft();
                    Node realExpr = copyOp.getRight();

                    boolean isDouble = "DOUBLEF".equalsIgnoreCase(copyOp.getType())
                            || (formalNode != null && "DOUBLEF".equalsIgnoreCase(formalNode.getType()))
                            || (realExpr != null && "DOUBLEF".equalsIgnoreCase(realExpr.getType()));

                    param_formal[i] = getMangledName(formalNode);
                    doubleArray[i] = isDouble;

                    if (realExpr != null) {
                        realExpr.accept(this);
                        String temp = isDouble ? labelManager.newTempDouble() : labelManager.newTempInt();
                        aux_temp[i] = temp;

                        if (isDouble) {
                            asm.append("    FSTP " + temp + "\n");
                        } else {
                            asm.append("    MOV " + temp + ", AX\n");
                        }
                    }
                } else if (arg != null) {
                    arg.accept(this);
                }
            }

            for (int i = 0; i < n; i++) { //// copiar desde los temporales hacia los parametros formales y luego invocar CALL.
                if (aux_temp[i] != null && param_formal[i] != null && !param_formal[i].isEmpty()) {
                    if (doubleArray[i]) {
                        asm.append("    FLD " + aux_temp[i] + "\n");
                        asm.append("    FSTP " + param_formal[i] + "\n");
                    } else {
                        asm.append("    MOV AX, " + aux_temp[i] + "\n");
                        asm.append("    MOV " + param_formal[i] + ", AX\n");
                    }
                }
            }
        }

        if (receiver != null) {
            String objName = getMangledName(receiver);
            String instClassName = receiver.getEntry() != null ? receiver.getEntry().getType() : receiver.getType();
            SymbolTableEntry instanceClass = getClassEntry(instClassName);
            SymbolTableEntry methodClass = getClassOfMethod(entry);
            int baseOffset = getInheritedBaseOffset(instanceClass, methodClass);

            asm.append("    PUSH @this\n");
            asm.append("    LEA EAX, [" + objName + " + " + baseOffset + "]\n");
            asm.append("    MOV @this, EAX\n");
            asm.append("    CALL " + funcName + "\n");
            asm.append("    POP @this\n");
        } else {
            asm.append("    CALL " + funcName + "\n");
        }
    }


     @Override 
    public void visit(Leaf node){
        String type = node.getType();
        int attrOffset = getCurrentClassAttributeOffset(node);
        if (attrOffset >= 0) {
            asm.append("    MOV ESI, @this\n");
            if ("DOUBLEF".equalsIgnoreCase(type)) {
                asm.append("    FLD qword ptr [ESI + " + attrOffset + "]\n");
            } else {
                asm.append("    MOV AX, word ptr [ESI + " + attrOffset + "]\n");
            }
            return;
        }

        String mangled = getMangledName(node);

        if ("DOUBLEF".equalsIgnoreCase(type)) {
            asm.append("    FLD "+ mangled + " \n");
        } else {
            //es ushortint
            String lexeme = node.getLexeme();
            if (isNumericConstant(lexeme)){
                String value = lexeme.replaceAll("[^0-9]", ""); //lexema sin $ y us
                asm.append("    MOV AX, " + value  + "\n");
            } else {
                asm.append("    MOV AX, " + mangled + "\n");
            }
        }
    }

    private boolean isNumericConstant(String lexeme) {
        if (lexeme == null) return false;
        return lexeme.matches("^\\d+.*$");
    }

     @Override 
    public void visit(UnaryOp node){
        String op = node.getLexeme()!= null ? node.getLexeme() : node.getLexeme();

        if ("cuerpo".equalsIgnoreCase(op) || "cond".equalsIgnoreCase(op) || "then".equalsIgnoreCase(op) || "else".equalsIgnoreCase(op)){
            if (node.getChild()!= null){
                node.getChild().accept(this);
            }
        } else if ( "POUT".equalsIgnoreCase(op)){
            generatePout(node);
        } else if ("TOUS".equalsIgnoreCase(op)){
            generateTous(node);
        } else if ("-".equals(node.getLexeme())){
            if ("DOUBLEF".equalsIgnoreCase(node.getType())) {
                if (node.getChild() != null) {
                    node.getChild().accept(this); 
                }
                asm.append("    FCHS\n"); 
            }

        } else if ("RET".equalsIgnoreCase(op)){
            generateReturnUnary(node);
            return;
        }
    }

    private void generateReturnUnary(UnaryOp node){
        Node expr = node.getChild();
        if (expr != null) {
            expr.accept(this);
        } else {
            if ("DOUBLEF".equalsIgnoreCase(node.getType())) {
                asm.append("    FLDZ\n");
            } else {
                asm.append("    MOV AX, 0\n");
            }
        }
        asm.append("    RET\n\n");
    }

    private void generateTous(UnaryOp node){
        if (node.getChild() != null) {
            node.getChild().accept(this);
        }
        asm.append("    FLD ST(0)\n"); //copia del float original
        asm.append("    FISTP @aux_int\n"); // convertimos ST(0) a entero de 32 bits en aux
        asm.append("    FILD @aux_int\n"); //cargamos nuevo entero a FPU como flotante
        //comparamos
        asm.append("    FCOMPP\n");
        asm.append("    FSTSW AX\n");
        asm.append("    SAHF\n");

        //si son iguales, no hay perdida decimal
        asm.append("    JNE _error_tous_decimal\n");

        //chequear rango del us en 32 bits (EAX; si pasa, AX queda con el valor 0..255)
        asm.append("    MOV EAX, @aux_int\n");
        asm.append("    CMP EAX, 0\n");
        asm.append("    JL _error_tous_negative\n");  //para los neg
        asm.append("    CMP EAX, 255\n");
        asm.append("    JA _error_tous_overflow\n");  //fuera de rango
    }

    private void generatePout (UnaryOp node){
        if (node.getChild()!= null){
            Node child = node.getChild();
            String childLexeme = child.getLexeme();
            String type = child.getType();

            if ("CHAIN".equalsIgnoreCase(type) || child instanceof Leaf) {
                //buscar en ts si es cadena o nodo simple
                SymbolTableEntry entry = SymbolTable.getEntry(childLexeme);
                if (entry != null && "CHAIN".equalsIgnoreCase(entry.getType())) {
                    String label = (String) entry.getAttribute("asmLabel");
                    if (label != null && !label.isEmpty()) {
                        asm.append("    invoke StdOut, addr " + label  + "\n");
                        return;
                    }
                }
            }
                
           if ("USHORTINT".equalsIgnoreCase(type)){
                child.accept(this);
                asm.append("    MOVZX EAX, AX\n");
                asm.append("    invoke printf, addr @fmt_u, EAX\n");
            } else if ("DOUBLEF".equalsIgnoreCase(type)) {
                child.accept(this);
                asm.append("    FSTP @aux_double\n");
                asm.append("    invoke printf, addr @fmt_f, dword ptr [@aux_double], dword ptr [@aux_double + 4]\n");
            }
        }
    }

}

