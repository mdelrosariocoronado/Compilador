package semantic;

public enum DataType {
    USHORTINT,  // Entero sin signo de 16 bits
    DOUBLEF,    // Flotante de 64 bits
    CLASE,      // Tipo definido por el usuario (instancia de una clase)
    ERROR;      // Centinela para error semántico

    public static DataType of(String typeName) {
        if (typeName == null) return ERROR;
        switch (typeName.toUpperCase()) {
            case "USHORTINT":
                return USHORTINT;
            case "DOUBLEF":
                return DOUBLEF;
            case "CLASE":
                return CLASE;
            default:
                return ERROR;
        }
    }
}