package model;

public class ErrorLexico {
    private final int nroLinea;
    private final String descripcion;
    private final char charError; // ERROR/WARNING

    public ErrorLexico(int nroLinea, String descripcion, String tipo) {
        this.nroLinea = nroLinea;
        this.descripcion = descripcion;
        this.tipo = tipo;
    }

    public int getNroLinea() { return nroLinea; }
    public String getDescripcion() { return descripcion; }
    public String getTipo() { return charError; }

    @Override
    public String toString() {
        return String.format("[%s] Línea %d: %s", charError, nroLinea, descripcion);
    }
}
