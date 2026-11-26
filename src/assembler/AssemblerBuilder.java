package assembler;

import java.util.Map;

import ast.Node;
import model.SymbolTableEntry;
import tables.SymbolTable;

//generacion completa del archivo .asm MASM32:
//header, .DATA, .CODE ,funciones , main, rutinas de error y cierre.

public class AssemblerBuilder {

    private final AsmFinal asm;
    private final AsmFinal codeAsm;
    private final AssemblerGenVisitor visitor;

    public AssemblerBuilder() {
        this.asm = new AsmFinal();
        this.codeAsm = new AsmFinal();
        this.visitor = new AssemblerGenVisitor(codeAsm);
    }

    public void build(Node rootAST, Map<String, Node> functionASTs, String outputPath) {
        String dataSection = STData.generateData();
        emitCodeSection(rootAST, functionASTs);
        emitHeader();
        asm.append(dataSection);
        asm.append(visitor.getTempDeclarations()+ "\n"); //var temporales para llamadas 
        asm.append(codeAsm.toString());
        emitErrorHandlers();
        emitFooter();

        asm.saveAsmFile(outputPath);
        System.out.println("   CODIGO ASSEMBLER GENERADO (.ASM)   ");
        System.out.println(asm);
    }

    
    // includes

    private void emitHeader() {
        asm.append(".386\n");
        asm.append(".model flat, stdcall\n");
        asm.append("option casemap : none\n\n");

        asm.append("include C:\\masm32\\include\\windows.inc\n");
        asm.append("include C:\\masm32\\include\\kernel32.inc\n");
        asm.append("include C:\\masm32\\include\\masm32.inc\n\n");
        asm.append("includelib C:\\masm32\\lib\\kernel32.lib\n");
        asm.append("includelib C:\\masm32\\lib\\masm32.lib\n");
        asm.append("includelib C:\\masm32\\lib\\msvcrt.lib\n\n");

        asm.append("printf PROTO C : VARARG\n\n");
    }

    //  .CODE 

    private void emitCodeSection(Node rootAST, Map<String, Node> functionASTs) {
        codeAsm.append(".CODE\n");

        emitFunctions(functionASTs); 

        codeAsm.append("start:\n");
        rootAST.accept(visitor);

        // cierre sin errores
        codeAsm.append("\n    invoke ExitProcess, 0\n");
    }

   
    private void emitFunctions(Map<String, Node> functionASTs) {
        if (functionASTs == null) return;

        for (Map.Entry<String, Node> entry : functionASTs.entrySet()) {
            String funcName = entry.getKey();
            Node   funcBody = entry.getValue();

            String label = "_" + funcName.replace(":", "_");
            codeAsm.append(label + ":\n");

            visitor.setCurrentClass(visitor.getClassOfMethod(SymbolTable.getEntry(funcName)));
            if (funcBody != null) {
                funcBody.accept(visitor);
            }
            visitor.setCurrentClass(null);

            // valor de retorno por defecto (0 o 0.0)
            boolean isDouble = isReturnDouble(funcName);
            if (isDouble) {
                codeAsm.append("    FLDZ\n");
            } else {
                codeAsm.append("    MOV AX, 0\n");
            }

            codeAsm.append("    RET\n\n");
        }
    }

    // determina si una función retorna DOUBLEF consultando la tabla de símbolos.
    
    private boolean isReturnDouble(String funcName) {
        String baseName = funcName.contains(":")
                ? funcName.substring(0, funcName.indexOf(':'))
                : funcName;

        SymbolTableEntry funcEntry = SymbolTable.getEntry(funcName);
        if (funcEntry == null) {
            funcEntry = SymbolTable.getEntry(baseName);
        }
        if (funcEntry == null) return false;

        String returnType = "";
        if (funcEntry.getAttribute("tipo retorno") != null) {
            returnType = funcEntry.getAttribute("tipo retorno").toString();
        } else if (funcEntry.getAttribute("tipo") != null) {
            returnType = funcEntry.getAttribute("tipo").toString();
        } else if (funcEntry.getType() != null) {
            returnType = funcEntry.getType();
        }

        return returnType != null
                && (returnType.toUpperCase().contains("DOUBLE")
                 || returnType.toUpperCase().contains("DF"));
    }

    //  rutinas de error en tiempo de ejecucion 

    private void emitErrorHandlers() {
        emitErrorHandler("_error_overflow_float",  "@msg_overflow_float");
        emitErrorHandler("_error_div_zero",        "@msg_div_zero");
        emitErrorHandler("_error_overflow_int",    "@msg_overflow_int");
        emitErrorHandler("_error_loss_info",       "@msg_loss_info");
        emitErrorHandler("_error_tous_decimal",    "@msg_tous_decimal");
        emitErrorHandler("_error_tous_negative",   "@msg_tous_negative");
        emitErrorHandler("_error_tous_overflow",   "@msg_tous_overflow");
        emitErrorHandler("_error_index_bounds",    "@msg_index_bounds");
    }

    private void emitErrorHandler(String label, String msgLabel) {
        asm.append(label + ":\n");
        asm.append("    invoke StdOut, addr " + msgLabel + "\n");
        asm.append("    invoke ExitProcess, 1\n\n");
    }

    // cierre 

    private void emitFooter() {
        asm.append("END start\n");
    }
}
