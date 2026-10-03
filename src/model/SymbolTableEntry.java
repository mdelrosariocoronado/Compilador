package model;

import java.util.HashMap;
import java.util.Map;

public class SymbolTableEntry {
    private final String lexeme;
    private String tokenType;
    private final Map<String, Object> attributes;
    private int refCount;

    public SymbolTableEntry(String lexeme, String tokenType) {
        this.lexeme = lexeme;
        this.tokenType = tokenType;
        this.attributes = new HashMap<>();
        this.refCount = 1;
    }

    public String getLexeme() {
        return lexeme;
    }

    public String getTokenType() {
        return tokenType;
    }

    public int getRefCount() { 
        return refCount; 
    }
    
    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public void setAttribute(String key, Object value) {
        this.attributes.put(key, value);
    }

    public Object getAttribute(String key) {
        return this.attributes.get(key);
    }

    public void incrementRef() {
         this.refCount++; 
    }
    public void decrementRef() {
         if (this.refCount > 0) this.refCount--;
    }

    // uso (use)
    public void setUse(Object use) { setAttribute("uso", use); }
    public Object getUse() { return (Object) getAttribute("uso"); }

    // tipo (type)
    public void setType(Object type) { setAttribute("tipo", type); }
    public Object getType() { return (Object) getAttribute("tipo"); }

    // valor (value)
    public void setValue(Object value) { setAttribute("valor", value); }
    public Object getValue() { return (Object) getAttribute("valor"); }

    // ambito (scope)
    public void setScope(Object scope) { setAttribute("ambito", scope); }
    public Object getScope() { return (Object) getAttribute("ambito"); }

    // tipo retorno (return type)
    public void setReturnType(Object returnType) { setAttribute("tipo retorno", returnType); }
    public Object getReturnType() { return (Object) getAttribute("tipo retorno"); }

    // parametros (parameters)
    public void setParameters(Object parameters) { setAttribute("parametros", parameters); }
    public Object getParameters() { return (Object) getAttribute("parametros"); }

    // referencia a la raiz del AST (AST root reference)
    public void setAstRootReference(Object astRootReference) { setAttribute("referencia a la raiz del AST", astRootReference); }
    public Object getAstRootReference() { return (Object) getAttribute("referencia a la raiz del AST"); }

    // atributos de clase (class attributes)
    public void setClassAttributes(Object classAttributes) { setAttribute("atributos de clase", classAttributes); }
    public Object getClassAttributes() { return (Object) getAttribute("atributos de clase"); }

    // metodos de clase (class methods)
    public void setClassMethods(Object classMethods) { setAttribute("metodos de clase", classMethods); }
    public Object getClassMethods() { return (Object) getAttribute("metodos de clase"); }

    // tipo de clase (class type)
    public void setClassType(Object classType) { setAttribute("tipo de clase", classType); }
    public Object getClassType() { return (Object) getAttribute("tipo de clase"); }

    // hereda de (inherits from)
    public void setInheritsFrom(Object inheritsFrom) { setAttribute("hereda de", inheritsFrom); }
    public Object getInheritsFrom() { return (Object) getAttribute("hereda de"); }

    // comptime
    public void setComptime(Object comptime) { setAttribute("comptime", comptime); }
    public Object getComptime() { return (Object) getAttribute("comptime"); }

    @Override
    public String toString() {
        return String.format("Lexema: '%-22s' | Tipo: %-12s | Atributos: %s", 
                lexeme, tokenType, attributes.isEmpty() ? "{}" : attributes.toString());
    }
}