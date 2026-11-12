package assembler;

import tables.SymbolTable;
import model.SymbolTableEntry;

public class STData {
    
    public static  String generateData(){
        StringBuilder data = new StringBuilder();
        data.append(".DATA\n");
        data.append("   @aux_int DW ?\n"); // var aux para operaciones de ushortint
        data.append("   @aux_int DQ ?\n"); // var aux para operaciones de doublef

        for (SymbolTableEntry entry : SymbolTable.getAllEntries().values()) {
            String mangledName = "_" + entry.getLexeme().replace(":", "_").replace("$", "_");
            String type = entry.getType();

            if ("USHORTINT".equalsIgnoreCase(type)){
                data.append("   ").append(mangledName).append(" DW ?\n");
            } else if ("DOUBLEF".equalsIgnoreCase(type)){
                data.append("   ").append(mangledName).append(" DQ ?\n");
            }else if ("CHAIN".equalsIgnoreCase(type)){
                data.append("   ").append(mangledName).append(" DB \"").append(entry.getLexeme()).append("\",10, 0\n");
            }

        }
        return data.toString();
    }


}
