package model;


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
        return "<ID:" + this.getIdToken() + "| Lexeme:"+ this.getLexeme() + "| ACA PONER TIPO QUE ES EL TOKEN"+ ""+ "| Line: "+ this.getLine()+ "| Pointer TS: "+ this.getPointerST() + ">";
    }

}


