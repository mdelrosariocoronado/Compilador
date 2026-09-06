package model;

public class ErrorLexico {
    private final int nroLinea;
    private final String descripcion;
    private final String tipo; // ERROR/WARNING

    public ErrorLexico(int nroLinea, String descripcion, String tipo) {
        this.nroLinea = nroLinea;
        this.descripcion = descripcion;
        this.tipo = tipo;
    }

    public int getNroLinea() { return nroLinea; }
    public String getDescripcion() { return descripcion; }
    public String getTipo() { return tipo; }

    @Override
    public String toString() {
        return String.format("[%s] Línea %d: %s", tipo, nroLinea, descripcion);
    }
}