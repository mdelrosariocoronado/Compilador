package semantic;

public final class CompatibilityMatrix {
    private CompatibilityMatrix() {}

    // Tipos indexados por DataType
    // 0: USHORTINT, 1: DOUBLEF, 2: CLASE, 3: ERROR

    private static final DataType E = DataType.ERROR;

    // Matriz para operadores aritméticos (+, -, *, /)
    // Fila = tipo izquierdo, Columna = tipo derecho
    // Solo operaciones entre el mismo tipo primitivo son válidas
    private static final DataType[][] ARITHMETIC = {
    /*                USHORTINT           DOUBLEF             CLASE   ERROR */
    /* USHORTINT */ { DataType.USHORTINT, E,                  E,      E },
    /* DOUBLEF   */ { E,                  DataType.DOUBLEF,   E,      E },
    /* CLASE     */ { E,                  E,                  E,      E },
    /* ERROR     */ { E,                  E,                  E,      E }
    };

    // Matriz para asignación(:=) (Fila = tipo destino (variable), Columna = tipo origen (expresión))
    private static final DataType[][] ASSIGNMENT = {
    /*                USHORTINT           DOUBLEF             CLASE           ERROR */
    /* USHORTINT */ { DataType.USHORTINT, E,                  E,              E },
    /* DOUBLEF   */ { E,                  DataType.DOUBLEF,   E,              E },
    /* CLASE     */ { E,                  E,                  DataType.CLASE, E },
    /* ERROR     */ { E,                  E,                  E,              E }
    };

    // Matriz para operadores relacionales (==, !=, <, >, <=, >=)
    private static final boolean[][] RELATIONAL = {
    /*                USHORTINT  DOUBLEF  CLASE   ERROR */
    /* USHORTINT */ { true,      true,    false,  false },
    /* DOUBLEF   */ { true,      true,    false,  false },
    /* CLASE     */ { false,     false,   false,  false },
    /* ERROR     */ { false,     false,   false,  false }
    };

    /* Devuelve el tipo de resultado de una operación aritmetica entre el operando izquierdo y el derecho. */
    public static DataType getArithmeticType(DataType left, DataType right) {
        if (left == null || right == null) return DataType.ERROR;
        return ARITHMETIC[left.ordinal()][right.ordinal()];
    }

    /* Devuelve el tipo de resultado de una asignacion (dest := src), o ERROR si es incompatible. */
    public static DataType getAssignmentType(DataType dest, DataType src) {
        if (dest == null || src == null) return DataType.ERROR;
        return ASSIGNMENT[dest.ordinal()][src.ordinal()];
    }

    /* Devuelve verdadero si la comparacion relacional entre izquierda y derecha es valida. */
    public static boolean isRelationalValid(DataType left, DataType right) {
        if (left == null || right == null) return false;
        return RELATIONAL[left.ordinal()][right.ordinal()];
    }
}
