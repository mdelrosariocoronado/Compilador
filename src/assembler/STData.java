package assembler;

import java.util.HashSet;
import java.util.Set;

import model.SymbolTableEntry;
import tables.SymbolTable;

public class STData {

    public static String generateData() {
        StringBuilder data = new StringBuilder();
        int cadenaCont =1;
        data.append(".DATA\n");

        Set<String> declaradas = new HashSet<>();
        emitSysDefinitions(data, declaradas);

        for (SymbolTableEntry entry : SymbolTable.getAllEntries().values()) {

            String rawLexeme = entry.getLexeme();
            String use = (String) entry.getAttribute("uso");
            String type = entry.getType();
            boolean isChain = "CHAIN".equalsIgnoreCase(entry.getType()) || "CHAIN".equalsIgnoreCase(type);
            if (!isChain && type == null) {
                    continue;
                }

            if (type == null || rawLexeme == null) continue;
            

            if (use != null) {
                if ("nombre de programa".equalsIgnoreCase(use)){ 
                    continue; 
                } if ("clase".equalsIgnoreCase(use) 
                    || "nombre de clase".equalsIgnoreCase(use)) { 
                        continue; 
                } if ("funcion".equalsIgnoreCase( use) || "metodo".equalsIgnoreCase( use )) { 
                    continue;  
                } if ("atributo".equalsIgnoreCase( use ) || "atributo de clase".equalsIgnoreCase(use) ||  isClassAttribute(entry)) { 
                    continue; 
                } if ("COMPTIME".equalsIgnoreCase(use)) { 
                    continue; 
                } 
            }

            

            String cleanLexeme = rawLexeme.replace("$us", "").replace("$US", "")
                                          .replace("$df", "").replace("$DF", "").trim();

            boolean isLiteral = isNumericLiteral(cleanLexeme);
            String mangled = mangleName(cleanLexeme);
            entry.setAttribute("asmLabel", mangled);

            if ("USHORTINT".equalsIgnoreCase(type)) {
                emitUshortEntry(data, declaradas, mangled, cleanLexeme, isLiteral);
            } else if ("DOUBLEF".equalsIgnoreCase(type)) {
                emitDoubleEntry(data, declaradas, mangled, rawLexeme, isLiteral);
            } else if ("CHAIN".equalsIgnoreCase(type)) {
                cadenaCont = emitStringEntry(data, declaradas, entry, rawLexeme, cadenaCont);
            } else {
                emitClassInstance(data, declaradas, mangled, type, isLiteral);
            }
        }

        return data.toString();
    }

    private static void emitSysDefinitions(StringBuilder data, Set<String> declaradas) {
        data.append("   @aux_int DD ?        \n");
        declaradas.add("@aux_int");

        data.append("   @aux_double REAL8 ?    \n");
        declaradas.add("@aux_double");

        data.append("   @this DD ?\n");
        declaradas.add("@this");

        data.append("   @fmt_u DB \"%u\", 10, 0\n");
        data.append("   @fmt_f DB \"%f\", 10, 0\n");

        data.append("   @msg_overflow_float DB \"Error en tiempo de ejecucion: Se produjo un Overflow en el producto de puntos flotantes.\", 10, 0\n");
        data.append("   @msg_div_zero DB \"Error en tiempo de ejecucion: Division por cero.\", 10, 0\n");
        data.append("   @msg_overflow_int DB \"Error en tiempo de ejecucion: Overflow en enteros USHORTINT.\", 10, 0\n");
        data.append("   @msg_loss_info DB \"Error en tiempo de ejecucion: Perdida de informacion en conversion de punto flotante a entero.\", 10, 0\n");

        data.append("   @msg_tous_decimal DB \"Error en tiempo de ejecucion: TOUS fallo por perdida de parte decimal.\", 10, 0\n");
        data.append("   @msg_tous_negative DB \"Error en tiempo de ejecucion: TOUS fallo por valor negativo en USHORTINT.\", 10, 0\n");
        data.append("   @msg_tous_overflow DB \"Error en tiempo de ejecucion: TOUS fallo por superar el rango maximo (255).\", 10, 0\n");
        data.append("   @msg_index_bounds DB \"Error en tiempo de ejecucion: Indice posicional fuera de rango.\", 10, 0\n");
    }

    private static void emitUshortEntry(StringBuilder data, Set<String> declaradas, String mangled, String cleanLexeme, boolean isLiteral) {
        if (!declaradas.contains(mangled)) {
            declaradas.add(mangled);
            if (isLiteral) {
                data.append("    " + mangled + " DW " + cleanLexeme + "\n");
            } else {
                data.append("    " + mangled + " DW ?\n");
            }
        }
    }

    private static void emitDoubleEntry(StringBuilder data, Set<String> declaradas, String mangled, String rawLexeme, boolean isLiteral) {
        if (!declaradas.contains(mangled)) {
            declaradas.add(mangled);
            if (isLiteral) {
                String realValue = rawLexeme.replace('d', 'e').replace('D', 'E');
                if (realValue.startsWith(".")) {
                    realValue = "0" + realValue;
                } else if (realValue.startsWith("-.")) {
                    realValue = "-0." + realValue.substring(2);
                }
                if (realValue.endsWith(".")) {
                    realValue += "0";
                } else if (!realValue.contains(".") && !realValue.toLowerCase().contains("e")) {
                    realValue += ".0";
                }
                data.append("   " + mangled + " REAL8 " + realValue + "\n");
            } else {
                data.append("   " + mangled + " REAL8 ?\n");
            }
        }
    }

    private static int emitStringEntry(StringBuilder data, Set<String> declaradas, SymbolTableEntry entry, String rawLexeme, int cadenaCont) {
        String label = "@cadena" + cadenaCont++;
        entry.setAttribute("asmLabel", label);

        if (!declaradas.contains(label)) {
            declaradas.add(label);
            if (rawLexeme == null || rawLexeme.isEmpty()) {
                data.append("    " + label + " DB 10, 0\n");
            } else {
                data.append("    " + label + " DB '" + rawLexeme + "', 10, 0\n");
            }
        }
        return cadenaCont;
    }

    private static void emitClassInstance(StringBuilder data, Set<String> declaradas, String mangled, String type, boolean isLiteral) {
        if (!declaradas.contains(mangled) && !isLiteral) {
            declaradas.add(mangled);
            int sizeInBytes = SymbolTable.getSizeBytesClass(type);
            data.append("    " + mangled + " DB " + sizeInBytes + " DUP(0)\n");
        }
    }

    private static boolean isClassAttribute(SymbolTableEntry entry) {
        if (entry == null) return false;

        Object useValue = entry.getAttribute("uso");
        if (useValue == null) return false;

        String uso = useValue.toString();
        return "atributo".equalsIgnoreCase(uso)
            || "atributo de clase".equalsIgnoreCase(uso);
    }

    public static boolean isNumericLiteral(String lexeme) {
        if (lexeme == null || lexeme.isEmpty()) return false;
        char first = lexeme.charAt(0);
        if (Character.isDigit(first) || first == '.') return true;
        if (first == '-' && lexeme.length() > 1) {
            char second = lexeme.charAt(1);
            return Character.isDigit(second) || second == '.';
        }
        return false;
    }

    public static String mangleName(String lexeme) {
        if (lexeme == null || lexeme.isEmpty()) return "";

        String clean = lexeme.trim();
        if (clean.startsWith("@")) {
            return clean;
        }

        clean = clean.replace("$us", "").replace("$US", "")
                     .replace("$df", "").replace("$DF", "").trim();

        if (clean.startsWith("-")) {
            clean = "neg_" + clean.substring(1);
        }

        clean = clean.replaceAll("[^a-zA-Z0-9_]", "_");

        if (!clean.startsWith("_")) {
            clean = "_" + clean;
        }

        return clean;
    }
}
