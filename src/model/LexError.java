package model;

public class LexError {
    private final int line_number;
    private final String msg;
    private final String lexemeChar;
    private final boolean isWarning;

    // errores comunes
    public LexError(int line_number, String msg, String lexemeChar) {
        this(line_number, msg, lexemeChar, false);
    }

    // constructor para distingir warnings 
    public LexError(int line_number, String msg, String lexemeChar, boolean isWarning) {
        this.line_number = line_number;
        this.msg = msg;
        this.lexemeChar = lexemeChar;
        this.isWarning = isWarning;
    }

    public int getline_number() { return line_number; }
    public String getmsg() { return msg; }
    public String getlexemeChar() { return lexemeChar; }
    public boolean isWarning() { return isWarning; }

    
    //formato para consola y reporte
    
    

@Override
    public String toString() {
        String etiqueta = isWarning ? "WARNING" : "ERROR LEXICO";
        if (lexemeChar != null && !lexemeChar.isEmpty()) {
            return String.format("Linea %d [%s]: %s -> '%s'", line_number, etiqueta, msg, lexemeChar);
        }
        return String.format("Linea %d [%s]: %s", line_number, etiqueta, msg);
    }


}