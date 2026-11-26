package tables;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lexer.Lexer;
import model.ArrayStrings;
import model.ArraySymbolTableEntry;
import model.HashMapStringSymbolTableEntry;
import model.SymbolTableEntry;
import model.Token;

import semantic.CompatibilityMatrix;
import semantic.DataType;
import semantic.Scope;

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

    // Libera una referencia al lexema sin ambito que cargo el lexico, cuando el simbolo
    // pasa a registrarse con name mangling (ej: x -> x:main:aa). Si nadie mas lo referencia, se elimina de la TS.
    public static void releaseRawEntry(String lexeme) {
        SymbolTableEntry raw = table.get(lexeme);
        if (raw == null) return;
        if (raw.getRefCount() <= 1) {
            table.remove(lexeme);
        } else {
            raw.decrementRef();
        }
    }

    // Tema 30: Busca un método primero en la clase del objeto
    // y, si no está, recorre recursivamente las clases padres en el orden de la lista de herencia
    public static SymbolTableEntry findMethod(SymbolTableEntry classEntry, String methodName) {
        if (classEntry == null) return null;

        // Busca en el mapa de métodos propios de la clase
        Map<String, SymbolTableEntry> methods = (HashMapStringSymbolTableEntry) classEntry.getClassMethods();
        if (methods != null && methods.containsKey(methodName)) {
            return methods.get(methodName);
        }

        // Si no está en la clase propia, busca en las clases de las que hereda en orden
        List<String> parents = (ArrayStrings) classEntry.getInheritsFrom();
        if (parents != null) {
            for (String parentName : parents) {
                SymbolTableEntry found = findMethod(getEntry(parentName), methodName);
                if (found != null) return found;
            }
        }
        return null;
    }

    // Tema 29: Devuelve todos los atributos de una clase en su orden posicional: primero los atributos propios
    // (en orden de declaracion) y luego los de las clases de las que hereda, en el orden de la lista EXTENDS.
    // Es el mismo orden de busqueda del Tema 30, asi obj[i] equivale a "el i-esimo atributo que alcanzaria la busqueda por nombre".
    public static List<SymbolTableEntry> getAllAttributes(SymbolTableEntry classEntry) {
        List<SymbolTableEntry> result = new ArrayList<>();
        if (classEntry == null) return result;

        // Atributos propios de la clase
        List<SymbolTableEntry> ownAttributes = (ArraySymbolTableEntry) classEntry.getClassAttributes();
        if (ownAttributes != null) {
            result.addAll(ownAttributes);
        }

        // Atributos heredados, recorriendo los padres en orden. Se evita repetir un atributo si una misma clase base se alcanza por dos caminos
        List<String> parents = (ArrayStrings) classEntry.getInheritsFrom();
        if (parents != null) {
            for (String parentName : parents) {
                for (SymbolTableEntry attr : getAllAttributes(getEntry(parentName))) {
                    if (!result.contains(attr)) {
                        result.add(attr);
                    }
                }
            }
        }
        return result;
    }

    // Tema 25: Determina si dos clases poseen la misma estructura (o estructuras compatibles segun las reglas
    // de compatibilidad del lenguaje) para permitir la asignacion directa entre instancias de distintas clases.
    public static boolean areStructurallyCompatible(SymbolTableEntry destClass, SymbolTableEntry srcClass) {
        if (destClass == null || srcClass == null) {
            return false;
        }
        if (destClass == srcClass) {
            return true;
        }

        List<SymbolTableEntry> destAttrs = getAllAttributes(destClass);
        List<SymbolTableEntry> srcAttrs = getAllAttributes(srcClass);

        if (destAttrs.size() != srcAttrs.size()) {
            return false;
        }

        for (int i = 0; i < destAttrs.size(); i++) {
            String destType = destAttrs.get(i).getType();
            String srcType = srcAttrs.get(i).getType();
            if (destType == null || srcType == null) {
                return false;
            }

            SymbolTableEntry destAttrClass = getEntry(destType);
            SymbolTableEntry srcAttrClass = getEntry(srcType);
            boolean destIsClass = destAttrClass != null && "nombre de clase".equals(destAttrClass.getUse());
            boolean srcIsClass = srcAttrClass != null && "nombre de clase".equals(srcAttrClass.getUse());

            if (destIsClass && srcIsClass) {
                if (!areStructurallyCompatible(destAttrClass, srcAttrClass)) {
                    return false;
                }
            } else if (!destIsClass && !srcIsClass) {
                DataType result = CompatibilityMatrix.getAssignmentType(
                    DataType.of(destType),
                    DataType.of(srcType)
                );
                if (result == DataType.ERROR) {
                    return false;
                }
            } else {
                return false;
            }
        }
        return true;
    }

    private static String formatFunctionEntry(SymbolTableEntry entry) {
        String indent = String.format("%-25s | %-6s | ", "", "");
        StringBuilder sb = new StringBuilder();

        sb.append("{uso=").append(entry.getUse())
          .append(", tipo=").append(entry.getType()).append(", \n");

        @SuppressWarnings("unchecked")
        List<SymbolTableEntry> params = (List<SymbolTableEntry>) entry.getParameters();

        if (params == null || params.isEmpty()) {
            sb.append(indent).append("  ├─ parametros=[], \n");
        } else {
            sb.append(indent).append("  ├─ parametros=[\n");
            for (int i = 0; i < params.size(); i++) {
                SymbolTableEntry param = params.get(i);
                boolean isLastParam = (i == params.size() - 1);

                String lexemeBranch = isLastParam ? "└─ " : "├─ ";
                sb.append(indent).append("  ├─   ").append(lexemeBranch).append("Lexema: '").append(param.getLexeme().trim()).append("'\n");

                String attrPrefix = isLastParam ? "  ├─                " : "  ├─   ├─          ";
                sb.append(indent).append(attrPrefix).append("└─ Atributos: {\n");

                String propPrefix = isLastParam ? "  ├─                    " : "  ├─   ├─              ";

                Map<String, Object> attrMap = param.getAttributes();
                if (attrMap != null && !attrMap.isEmpty()) {
                    List<Map.Entry<String, Object>> entries = new ArrayList<>(attrMap.entrySet());
                    for (int j = 0; j < entries.size(); j++) {
                        Map.Entry<String, Object> e = entries.get(j);
                        boolean isLastProp = (j == entries.size() - 1);
                        String propBranch = isLastProp ? "└─ " : "├─ ";

                        sb.append(indent).append(propPrefix)
                          .append(propBranch).append(e.getKey()).append("=").append(e.getValue());

                        if (isLastProp) {
                            sb.append(isLastParam ? "}], \n" : "}, \n");
                        } else {
                            sb.append(", \n");
                        }
                    }
                } else {
                    sb.append(indent).append(propPrefix).append("└─ }")
                      .append(isLastParam ? "], \n" : ", \n");
                }
            }
        }

        sb.append(indent).append("  ├─ referencia a la raiz del AST=")
          .append(entry.getAstRootReference()).append(",\n");
        sb.append(indent).append("  └─ tipo retorno=")
          .append(entry.getReturnType()).append("}");

        return sb.toString();
    }

    private static String formatEntryAttributes(SymbolTableEntry entry) {
        if ("nombre de clase".equals(entry.getUse())) {
            // sigue abajo el formateo de clase
        } else if ("funcion".equals(entry.getUse()) || "metodo".equals(entry.getUse())) {
            return formatFunctionEntry(entry);
        } else {
            return entry.toString().contains("Atributos: ") 
                    ? entry.toString().split("Atributos: ", 2)[1] 
                    : "{}";
        }

        String indent = String.format("%-25s | %-6s | ", "", "");
        StringBuilder sb = new StringBuilder();

        sb.append("{uso=nombre de clase, tipo=").append(entry.getType());
        sb.append(", hereda de=").append(entry.getInheritsFrom() != null ? entry.getInheritsFrom().toString() : "[]");

        // Métodos de clase
        @SuppressWarnings("unchecked")
        Map<String, SymbolTableEntry> methods = (Map<String, SymbolTableEntry>) entry.getClassMethods();
        if (methods == null || methods.isEmpty()) {
            sb.append("\n").append(indent).append("  metodos de clase={}");
        } else {
            sb.append("\n").append(indent).append("  metodos de clase={\n");
            List<String> methodNames = new ArrayList<>(methods.keySet());
            for (int i = 0; i < methodNames.size(); i++) {
                boolean isLast = (i == methodNames.size() - 1);
                String branch = isLast ? "└─ " : "├─ ";
                sb.append(indent).append("    ").append(branch).append(methodNames.get(i));
                if (isLast) {
                    sb.append("}");
                } else {
                    sb.append("\n");
                }
            }
        }

        // Atributos de clase
        @SuppressWarnings("unchecked")
        List<SymbolTableEntry> attrs = (List<SymbolTableEntry>) entry.getClassAttributes();
        if (attrs == null || attrs.isEmpty()) {
            sb.append("\n").append(indent).append("  atributos de clase=[]}");
        } else {
            sb.append("\n").append(indent).append("  atributos de clase=[\n");
            for (int i = 0; i < attrs.size(); i++) {
                SymbolTableEntry attr = attrs.get(i);
                boolean isLastAttr = (i == attrs.size() - 1);

                String lexemeBranch = isLastAttr ? "└─ " : "├─ ";
                sb.append(indent).append("    ").append(lexemeBranch).append("Lexema: '").append(attr.getLexeme().trim()).append("'\n");

                String attrPrefix = isLastAttr ? "                 " : "    ├─          ";
                sb.append(indent).append(attrPrefix).append("└─ Atributos: {\n");

                String propPrefix = isLastAttr ? "                     " : "    ├─              ";

                Map<String, Object> attrMap = attr.getAttributes();
                if (attrMap != null && !attrMap.isEmpty()) {
                    List<Map.Entry<String, Object>> entries = new ArrayList<>(attrMap.entrySet());
                    for (int j = 0; j < entries.size(); j++) {
                        Map.Entry<String, Object> e = entries.get(j);
                        boolean isLastProp = (j == entries.size() - 1);
                        String propBranch = isLastProp ? "└─ " : "├─ ";
                        sb.append(indent).append(propPrefix).append(propBranch)
                          .append(e.getKey()).append("=").append(e.getValue());
                        if (isLastProp) {
                            sb.append("}\n");
                        } else {
                            sb.append(",\n");
                        }
                    }
                } else {
                    sb.append(indent).append(propPrefix).append("└─ }\n");
                }
            }
            sb.append(indent).append("]}");
        }

        return sb.toString();
    }

    public static void printTableContents() {
        if (table.isEmpty()) {
            System.out.println("La Tabla de Simbolos esta vacia.");
            return;
        }

        System.out.println("--------------------------------------------------------------------------------------------------");
        System.out.printf("%-25s | %-6s | %s%n", "LEXEMA", "REFS", "ATRIBUTOS");
        System.out.println("--------------------------------------------------------------------------------------------------");
        
        for (SymbolTableEntry entry : table.values()) {
            System.out.printf("%-25s | %-6d | %s%n", 
                    entry.getLexeme(), 
                    entry.getRefCount(), 
                    formatEntryAttributes(entry));
        }
        System.out.println("--------------------------------------------------------------------------------------------------");
    }


    
    // Limpiamos la tabla (Para reiniciar el estado entre ejecuciones de prueba).
    public static void clear() {
        table.clear();
    }

    public static SymbolTableEntry resolveScopedEntry(Token t, Scope scope) {
        model.SymbolTableEntry entry = (scope != null) ? scope.checkScope(t.getLexeme()) : null;
        if (entry == null) {
            entry = SymbolTable.getEntry(t.getLexeme());
        } else {
            SymbolTable.releaseRawEntry(t.getLexeme());
            entry.incrementRef();
        }
        return entry;
    }

    //metodo para obtener el tamanio de la clase para consultar en STDATA en la generacion del assembler.
    public static int getSizeBytesClass(String className) {
        SymbolTableEntry classEntry = SymbolTable.getEntry(className);
        if (classEntry == null) return 0;

        int totalBytes = 0;

        // sumar atributos heredados (tiene extends)
        @SuppressWarnings("unchecked")
        List<String> parents = (List<String>) classEntry.getInheritsFrom();
        if (parents != null) {
            for (String parentName : parents) {
                totalBytes += getSizeBytesClass(parentName);
            }
        }

        //sumar atributos propios declarados en la clase
        @SuppressWarnings("unchecked")
        List<SymbolTableEntry> ownAttrs = (List<SymbolTableEntry>) classEntry.getClassAttributes();
        if (ownAttrs != null) {
            for (SymbolTableEntry attr : ownAttrs) {
                String type = attr.getType();
                if ("DOUBLEF".equalsIgnoreCase(type)) {
                    totalBytes += 8;
                } else if ("USHORTINT".equalsIgnoreCase(type)) {
                    totalBytes += 2;
                } else {
                    // atributo es una instancia de otra clase
                    totalBytes += getSizeBytesClass(type);
                }
            }
        }

        return totalBytes;
    }


    public static String getAttTypeUnique(SymbolTableEntry entry){
        List<SymbolTableEntry> atributtes = getAllAttributes(entry);
        if (atributtes == null || atributtes.isEmpty()) return null;

        String firstType = atributtes.get(0).getType();
        if (! "USHORTINT".equals(firstType) && !"DOUBLEF".equals(firstType)){
            return null; //otro caso
        }

        for(int i =1; i < atributtes.size(); i++ ){
            if (! firstType.equals(atributtes.get(i).getType())) {
                return null; //ya hay 2 que sean distintos
            }
        }
        return firstType; //todos son el mismo tipo

    }

}