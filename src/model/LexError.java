package model;

public class LexError {
    private final int nroLinea;
    private final String descripcion;
    private final String lexemaFallo; // ERROR/WARNING

    public LexError(int nroLinea, String descripcion, String lexemaFallo) {
        this.nroLinea = nroLinea;
        this.descripcion = descripcion;
        this.lexemaFallo = lexemaFallo;
    }

    public int getNroLinea() { return nroLinea; }
    public String getDescripcion() { return descripcion; }
    public String getLexemaFallo() { return lexemaFallo; }

    @Override
    public String toString() {
        return String.format("[%s] Línea %d: %s", lexemaFallo, nroLinea, descripcion);
    }
}
