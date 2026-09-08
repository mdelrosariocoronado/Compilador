package model;

public class ErrorLexico {
    private final int nroLinea;
    private final String descripcion;
    private final char charError; // ERROR/WARNING

    public ErrorLexico(int nroLinea, String descripcion, char charError) {
        this.nroLinea = nroLinea;
        this.descripcion = descripcion;
        this.charError = charError;
    }

    public int getNroLinea() { return nroLinea; }
    public String getDescripcion() { return descripcion; }
    public char getCharError() { return charError; }

    @Override
    public String toString() {
        return String.format("[%s] Línea %d: %s", charError, nroLinea, descripcion);
    }
}
