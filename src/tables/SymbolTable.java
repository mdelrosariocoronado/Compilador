package tables;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import lexer.Lexer;
import model.SymbolTableEntry;
import model.Token;

public class SymbolTable {

    private static final Map<String, SymbolTableEntry> table = new HashMap<>();

    public static SymbolTableEntry lookupOrInsert(String lexeme, String tokenType) {
        if (table.containsKey(lexeme)) {
        SymbolTableEntry entry = table.get(lexeme);
        entry.incrementRef(); 
        return entry;
        }
        
        SymbolTableEntry newEntry = new SymbolTableEntry(lexeme, tokenType);
        table.put(lexeme, newEntry);
        return newEntry;
    }

    // Metodo centralizado para dar de alta en TS y retornar el Token
    public static Token saveInTS(Lexer lexer, String tokenType, int idToken) {
        String lexeme = lexer.getLexeme();

        SymbolTableEntry entry = SymbolTable.lookupOrInsert(lexeme, tokenType);

        Integer pointerST = entry.hashCode();

        return new Token(idToken, lexeme, lexer.getCurrentLine(), pointerST);
    }

    public static boolean contains(String lexeme) {
        return table.containsKey(lexeme);
    }

    public static SymbolTableEntry getEntry(String lexeme) {
        return table.get(lexeme);
    }

    public static Map<String, SymbolTableEntry> getAllEntries() {
        return Collections.unmodifiableMap(table);
    }

    // agrega entrada
    public static void putEntry(String lexeme, SymbolTableEntry entry) {
        table.put(lexeme, entry);
    }
    // eliminar una entrada si se le cambia la clave
    public static void removeEntry(String lexeme) {
        table.remove(lexeme);
    }

    public static void printTableContents() {
        if (table.isEmpty()) {
            System.out.println("La Tabla de Símbolos está vacía.");
            return;
        }

        System.out.println("--------------------------------------------------------------------------------------------------");
        System.out.printf("%-25s | %-16s | %-6s | %s%n", "LEXEMA", "TIPO DE TOKEN", "REFS", "ATRIBUTOS");
        System.out.println("--------------------------------------------------------------------------------------------------");
        
        for (SymbolTableEntry entry : table.values()) {
            System.out.printf("%-25s | %-16s | %-6d | %s%n", 
                    entry.getLexeme(), 
                    entry.getTokenType(), 
                    entry.getRefCount(), 
                    (entry.toString().contains("Atributos: ") ? entry.toString().split("Atributos: ")[1] : "{}"));
        }
        System.out.println("--------------------------------------------------------------------------------------------------");
    }


    
    // Limpiamos la tabla (Para reiniciar el estado entre ejecuciones de prueba).
    public static void clear() {
        table.clear();
    }
}