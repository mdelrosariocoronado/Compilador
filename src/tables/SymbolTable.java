package tables;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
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

    // Tema 30: Busca un atributo primero en la clase del objeto
    // y, si no está, recorre recursivamente las clases padres en el orden de la lista de herencia
    public static SymbolTableEntry findAttribute(SymbolTableEntry classEntry, String attrName) {
        if (classEntry == null) return null;

        // Busca en la lista de atributos propios de la clase
        List<SymbolTableEntry> attrs = (List<SymbolTableEntry>) classEntry.getClassAttributes();
        if (attrs != null) {
            for (SymbolTableEntry attr : attrs) {
                if (attr.getLexeme().equals(attrName)) {
                    return attr;
                }
            }
        }

        // Si no está en la clase propia, busca en las clases de las que hereda en orden
        List<String> parents = (List<String>) classEntry.getInheritsFrom();
        if (parents != null) {
            for (String parentName : parents) {
                SymbolTableEntry found = findAttribute(getEntry(parentName), attrName);
                if (found != null) return found;
            }
        }
        return null;
    }

    // Tema 30: Busca un método primero en la clase del objeto
    // y, si no está, recorre recursivamente las clases padres en el orden de la lista de herencia
    public static SymbolTableEntry findMethod(SymbolTableEntry classEntry, String methodName) {
        if (classEntry == null) return null;

        // Busca en el mapa de métodos propios de la clase
        Map<String, SymbolTableEntry> methods = (Map<String, SymbolTableEntry>) classEntry.getClassMethods();
        if (methods != null && methods.containsKey(methodName)) {
            return methods.get(methodName);
        }

        // Si no está en la clase propia, busca en las clases de las que hereda en orden
        List<String> parents = (List<String>) classEntry.getInheritsFrom();
        if (parents != null) {
            for (String parentName : parents) {
                SymbolTableEntry found = findMethod(getEntry(parentName), methodName);
                if (found != null) return found;
            }
        }
        return null;
    }

    public static void printTableContents() {
        if (table.isEmpty()) {
            System.out.println("La Tabla de Símbolos está vacía.");
            return;
        }

        System.out.println("--------------------------------------------------------------------------------------------------");
        System.out.printf("%-25s | %-6s | %s%n", "LEXEMA", "REFS", "ATRIBUTOS");
        System.out.println("--------------------------------------------------------------------------------------------------");
        
        for (SymbolTableEntry entry : table.values()) {
            // Se usa límite 2 en split para cortar solo en el primer "Atributos: " y no truncar entradas anidadas (como métodos o parámetros)
            System.out.printf("%-25s | %-6d | %s%n", 
                    entry.getLexeme(), 
                    entry.getRefCount(), 
                    (entry.toString().contains("Atributos: ") ? entry.toString().split("Atributos: ", 2)[1] : "{}"));
        }
        System.out.println("--------------------------------------------------------------------------------------------------");
    }


    
    // Limpiamos la tabla (Para reiniciar el estado entre ejecuciones de prueba).
    public static void clear() {
        table.clear();
    }
}