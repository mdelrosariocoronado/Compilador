package model;
import tables. *;


public class Token{
    private Integer idToken;
    private String lexeme;
    private Integer line;
    private Integer pointerST;



    public Token(Integer idToken,String lexeme, Integer line, Integer pointerST) {
        this.idToken = idToken;
        this.lexeme = lexeme;
        this.line = line;
        this.pointerST = pointerST;
    }

    public Integer getIdToken() {
        return idToken;
    }

    public String getLexeme() {
        return lexeme;
    }
    public Integer getLine() {
        return line;
    }
    public Integer getPointerST() {
        return pointerST;
    }

    @Override
    public String toString() {
        String tipo;
        String ptrTS;

        if (this.getPointerST() != null) {
            SymbolTableEntry ts_dir = SymbolTable.getEntry(this.getLexeme());
            tipo = (ts_dir != null) ? ts_dir.getType().toString() : "IDENTIFICADOR";
            ptrTS = String.valueOf(this.getPointerST());
        } else {
            if (this.getIdToken()>0 && this.getIdToken()<256) {
                    
                tipo = "ASCII";
                ptrTS = " - ";
            } else {

            tipo = "PALABRA RESERVADA";
            ptrTS = " - ";
        }
        }
        
        

        return String.format(
            "[LEXER] Line: %-4d | Token ID: %-5d | TIPO: %-18s | Pointer TS: %-18s | Lexema: %s",
            this.getLine(),
            this.getIdToken(),
            tipo,
            ptrTS,
            this.getLexeme()
        );
    }

}



