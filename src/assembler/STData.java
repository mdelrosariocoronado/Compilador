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

        data.append("   @aux_int DW ?        \n");
        declaradas.add("    @aux_int");  //var del compilador inican con @

        data.append("   @aux_double REAL8 ?    \n");
        declaradas.add("    @aux_double");

        data.append("   @fmt_u DB \"%u\", 10, 0\n"); 
        data.append("   @fmt_f DB \"%f\", 10, 0\n");

        data.append("   @msg_overflow_float DB \"Error en tiempo de ejecucion: Se pordujo un Overflow en el producto de puntos flotantes.\", 10, 0\n");
        data.append("   @msg_div_zero DB \"Error en tiempo de ejecucion: Division por cero.\", 10, 0\n");
        data.append("   @msg_overflow_int DB \"Error en tiempo de ejecucion: Overflow en enteros USHORTINT.\", 10, 0\n");
        data.append("   @msg_loss_info DB \"Error en tiempo de ejecucion: Perdida de informacion en conversion de punto flotante a entero.\", 10, 0\n");

        data.append("   @msg_tous_decimal DB \"Error en tiempo de ejecucion: TOUS fallo por perdida de parte decimal.\", 10, 0\n");
        data.append("   @msg_tous_negative DB \"Error en tiempo de ejecucion: TOUS fallo por valor negativo en USHORTINT.\", 10, 0\n");
        data.append("   @msg_tous_overflow DB \"Error en tiempo de ejecucion: TOUS fallo por superar el rango maximo (255).\", 10, 0\n");

        for (SymbolTableEntry entry : SymbolTable.getAllEntries().values()) {
            String rawLexeme = entry.getLexeme();
            String type = entry.getType();

            if (type == null || rawLexeme == null) continue;
            
            String cleanLexeme = rawLexeme.replace("$us", "").replace("$US", "").trim();

            boolean isLiteral = Character.isDigit(cleanLexeme.charAt(0)) 
                                || cleanLexeme.startsWith(".") 
                                || (cleanLexeme.startsWith("-") && cleanLexeme.length() > 1 
                                && (Character.isDigit(cleanLexeme.charAt(1)) || cleanLexeme.charAt(1) == '.'));

            String mangled = mangleName(cleanLexeme); //var de usuario lleva _
            entry.setAttribute("asmLabel", mangled); //guardar nombre para assembler
                

            if ("USHORTINT".equalsIgnoreCase(type)) {
                
                if (!declaradas.contains(mangled)) {
                    declaradas.add(mangled);
                    if (isLiteral){
                        data.append("    "+ mangled +" DW "+ cleanLexeme +"\n");
                    }else {
                        data.append("    " + mangled +" DW ?\n");
                    }
                }

            } else if ("DOUBLEF".equalsIgnoreCase(type)) {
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
                    
                    data.append("    " + label+" DB \""+ rawLexeme +"\", 10, 0\n");
                }
            } else {
                 if (!declaradas.contains(mangled) && !isLiteral) { //inst de clases
                    declaradas.add(mangled);

                    // total sumando los atributos de la clase (2 bytes por USHORTINT, 8 bytes por DOUBLEF)
                    int sizeInBytes = SymbolTable.getSizeBytesClass(type); //obtener bytes de clases
                    data.append("    ").append(mangled).append(" DB ").append(sizeInBytes).append(" DUP(0)\n");
                }
            }
        }

        return data.toString();
    }


    private static String mangleName(String lexeme) { 
        if (lexeme == null || lexeme.isEmpty()) return ""; 
        
        if (lexeme.startsWith("@")) {
            return lexeme; 
        } 
        String clean = lexeme;
        if (clean.startsWith("-")){
            clean= "neg_" + clean.substring(1);
        } 
        
        clean = clean.replaceAll("[^a-zA-Z0-9_]", "_");

        if (clean.startsWith("_")) {
            return clean; 
        } 

        return "_" + clean; 
    }


}
