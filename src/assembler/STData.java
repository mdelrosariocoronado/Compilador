package assembler;

import tables.SymbolTable;

import java.util.HashSet;
import java.util.Set;

import model.SymbolTableEntry;

public class STData {
    
    public static  String generateData(){
        StringBuilder data = new StringBuilder();
        int cadenaCont =1;
        data.append(".DATA\n");

        Set<String> declaradas = new HashSet<>();

        data.append("    @aux_int DW ?        \n");
        declaradas.add("@aux_int");  //var del compilador inican con @

        data.append("    @aux_double REAL8 ?    \n");
        declaradas.add("@aux_double");

        data.append(" @fmt_u DB \"%u\", 10, 0\n"); 
        data.append(" @fmt_f DB \"%f\", 10, 0\n");
        


        for (SymbolTableEntry entry : SymbolTable.getAllEntries().values()) {
            String type = entry.getType();
            String rawLexeme = entry.getLexeme();

            boolean isLiteral = Character.isDigit(rawLexeme.charAt(0)) || rawLexeme.startsWith(".") || rawLexeme.contains("$");


            if ("USHORTINT".equalsIgnoreCase(type)) {
                String cleanLexeme = rawLexeme.replace("$us", "");
                String mangled = mangleName(cleanLexeme); //var de usuario lleva _
                
                if (!declaradas.contains(mangled)) {
                    declaradas.add(mangled);
                    if (isLiteral){
                        data.append("    "+ mangled +" DW "+ cleanLexeme +"\n");
                    }else {
                        data.append("    " + mangled +" DW ?\n");
                    }
                }

            } else if ("DOUBLEF".equalsIgnoreCase(type)) {
                String mangled = mangleName(rawLexeme); 
                if (!declaradas.contains(mangled)) {
                    declaradas.add(mangled); 
                    if (isLiteral) { //  constante df (2.50d5 q es 2.50e5) 
                        String realValue = rawLexeme.replace('d', 'e').replace('D', 'E');
                        if (!realValue.contains(".") && !realValue.toLowerCase().contains("e")) { 
                                realValue += ".0"; 
                        } 
                        data.append("   "+mangled +" REAL8 " + realValue +"\n"); 
                    } else { 
                        // df del usuario ( _x_main REAL8 ?) 
                        data.append("   " + mangled+ " REAL8 ?\n"); 
                    } 
                }

            } else if ("CHAIN".equalsIgnoreCase(type)) {
                // target del compilador usa @
                String label = "@cadena" + cadenaCont++;
                entry.setAttribute("asmLabel", label); 

                if (!declaradas.contains(label)) {
                    declaradas.add(label);
                    
                    data.append("    ").append(label)
                        .append(" DB \"").append(rawLexeme).append("\", 10, 0\n");
                }
            }
        }

        return data.toString();
    }


    private static String mangleName(String lexeme) { 
        if (lexeme == null || lexeme.isEmpty()) return ""; 
        String clean = lexeme.replaceAll("[^a-zA-Z0-9_]", "_"); 
        if (clean.startsWith("_") || clean.startsWith("@")) {
             return clean; 
        } 
        return "_" + clean; }

}
