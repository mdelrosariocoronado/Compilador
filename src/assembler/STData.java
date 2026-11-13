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

        data.append("    @aux_int DW ?        ;\n");
        declaradas.add("@aux_int");  //var del compilador inican con @

        data.append("    @aux_double REAL8 ?   ; \n");
        declaradas.add("@aux_double");
        


        for (SymbolTableEntry entry : SymbolTable.getAllEntries().values()) {
            String type = entry.getType();
            String rawLexeme = entry.getLexeme();

            if ("USHORTINT".equalsIgnoreCase(type)) {
                String cleanName = rawLexeme.replaceAll("[^a-zA-Z0-9_]", "_");
                String mangled = "_" + cleanName; //var de usuario lleva _
                
                if (!declaradas.contains(mangled)) {
                    declaradas.add(mangled);
                    data.append("    ").append(mangled).append(" DW ?\n");
                }

            } else if ("DOUBLEF".equalsIgnoreCase(type)) {
                String cleanName = rawLexeme.replaceAll("[^a-zA-Z0-9_]", "_"); //var de usuario lleva _
                String mangled = "_" + cleanName;
                
                if (!declaradas.contains(mangled)) {
                    declaradas.add(mangled);

                    if (rawLexeme.matches("^[0-9].*")) {
                        String realValue = rawLexeme.replace("$df", "").replace("$us", "");
                        data.append("    " + mangled + " REAL8 " +realValue + "\n");
                    } else {
                        data.append("    " + mangled + " REAL8 ?\n");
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


}
