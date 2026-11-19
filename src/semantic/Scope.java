package semantic;

import tables.SymbolTable;

import java.util.ArrayDeque;
import java.util.Deque;

import model.SymbolTableEntry;


public class Scope {
    private Deque<String> scope_filo;

    public Scope(){
        this.scope_filo = new ArrayDeque<>();
        this.scope_filo.push("main");
    }
        

    // nuevo ambito

    public void newScope(String name){
        scope_filo.push(name);
    }

    // salir del ambito actual

    public void exitScope(){
        if (scope_filo.size() > 1) { //dejando siempre el main
            scope_filo.pop();
        }
        
    }

    // ambito actual
    public String getCurrentScope() {
        StringBuilder scopes = new StringBuilder(); //para poder modificar el string
        // iterar hasta encontrar alcance final
        java.util.Iterator<String> i = scope_filo.descendingIterator(); //iterador en orden inverso (ultimo al primero)
        while (i.hasNext()) {
            scopes.append(":").append(i.next());
        }
        return scopes.toString(); // Devuelve p. ej. ":main:aa"
    }


    //  declarar/formar nuevo nombre 
    public String mangling(String id){
        return id+ getCurrentScope(); //crea el nombre nuevo segun el id
    }

    // busca desde local hasta main el id
    public SymbolTableEntry checkScope(String id) {
        if (id == null) {
            return null;
        }

        String current_scope = getCurrentScope();
        if (current_scope == null || current_scope.isEmpty()) {
            current_scope = ":main";
        }

        while (!current_scope.isEmpty()) {
            String key = id + current_scope;

            if (SymbolTable.contains(key)){
                return SymbolTable.getEntry(key); //lo encontro en el ambito
            }

            int last_scope = current_scope.lastIndexOf(":");
            if (last_scope > 0){
                current_scope = current_scope.substring(0, last_scope);
            } else {
                break; //se llego al final de la pila (main)
            }
        }

        return null; //no visible
    }


    public boolean isLocal(String id){
        return SymbolTable.contains(mangling(id));
    }

}