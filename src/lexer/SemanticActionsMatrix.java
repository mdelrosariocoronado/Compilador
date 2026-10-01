package lexer;

import lexer.actions.*;

public class SemanticActionsMatrix {

    public static final int ESTADOS = 17;
    public static final int COLUMNAS = 29;

    // Instancias de acciones semánticas
    private static final SemanticAction AS1 = new AS_ADD_LEX();
    private static final SemanticAction AS2 = new AS_ID_OR_TPR();
    private static final SemanticAction AS3 = new AS_OP_TOKEN();
    private static final SemanticAction AS4 = new AS_CHECK_US();
    private static final SemanticAction AS5 = new AS_CHECK_DF();
    private static final SemanticAction AS6 = new AS_TS_CHAIN();
    private static final SemanticAction AS7 = new AS_OP_OR_ASSIG();
    private static final SemanticAction ASSL = new AS_PLUS_LINE();
    private static final SemanticAction ASClean = new AS_CL_LEX();

    private static final SemanticAction ASErr1 = new ASErr1();
    private static final SemanticAction ASErr2_1 = new ASErr2("'$' o '.'");
    private static final SemanticAction ASErr2_2 = new ASErr2("=");
    private static final SemanticAction ASErr2_3 = new ASErr2("dígito (0-9)");
    private static final SemanticAction ASErr2_4 = new ASErr2("'+', '-' o dígito (0-9)");
    private static final SemanticAction ASErr2_5 = new ASErr2("'}'", "}");
    private static final SemanticAction ASErr3 = new ASErr3(AS4);
    private static final SemanticAction ASErr4 = new ASErr4(AS5);
    private static final SemanticAction ASErr5 = new ASErr5();
    private static final SemanticAction ASCM = new ASCM();

    public static final SemanticAction[][] SemanticActionMatrix = {
          /*                 L         D         _         $         u         s         .         d         +         -         *         /         :         =         <         >         !         (         )         [         ]         ,         ;         '         {         }       tab        BL        SL   */
    /* Estado  0 */  {      AS1,      AS1,   ASErr1,   ASErr1,      AS1,      AS1,      AS1,      AS1,      AS3,      AS3,      AS3,      AS3,      AS1,      AS1,      AS1,      AS1,      AS1,      AS3,      AS3,      AS3,      AS3,      AS3,      AS3,  ASClean,     ASSL,   ASErr1,  ASClean,  ASClean,     ASSL },
    /* Estado  1 */  {      AS1,      AS1,      AS1,      AS2,      AS1,      AS1,      AS2,      AS1,      AS2,      AS2,      AS2,      AS2,      AS2,      AS2,      AS2,      AS2,      AS2,      AS2,      AS2,      AS2,      AS2,      AS2,      AS2,      AS2,      AS2,      AS2,      AS2,      AS2,      AS2 },
    /* Estado  2 */  { ASErr2_1,      AS1, ASErr2_1,      AS1, ASErr2_1, ASErr2_1,      AS1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1, ASErr2_1 },
    /* Estado  3 */  {   ASErr3,   ASErr3,   ASErr3,   ASErr3,      AS1,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3 },
    /* Estado  4 */  {   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,      AS4,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3,   ASErr3 },
    /* Estado  5 */  {   ASErr4,      AS1,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4,   ASErr4 },
    /* Estado  6 */  {      AS5,      AS1,      AS5,      AS5,      AS5,      AS5,      AS5,      AS1,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5 },
    /* Estado  7 */  { ASErr2_4,      AS1, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4,      AS1,      AS1, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4, ASErr2_4 },
    /* Estado  8 */  { ASErr2_3,      AS1, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3, ASErr2_3 },
    /* Estado  9 */  {      AS5,      AS1,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5,      AS5 },
    /* Estado 10 */  {      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS1,      AS6,      AS1,      AS1,      AS1,      AS1,   ASErr5 },
    /* Estado 11 */  {     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASCM,     ASSL,     ASCM,     ASCM,     ASCM,     ASCM },
    /* Estado 12 */  {     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL,     ASSL },
    /* Estado 13 */  { ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5, ASErr2_5,  ASClean, ASErr2_5, ASErr2_5, ASErr2_5 },
    /* Estado 14 */  {      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7 },
    /* Estado 15 */  {      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7,      AS7 },
    /* Estado 16 */  { ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2,      AS7, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2, ASErr2_2 }
    };

    public static SemanticAction getAction(int currentState, int column) {
        if (currentState >= 0 && currentState < ESTADOS && column >= 0 && column < COLUMNAS) {
            return SemanticActionMatrix[currentState][column];
        }
        return null;
    }
}

// Alias para compatibilidad con código que use SemanticActionMatrix
class SemanticActionMatrix extends SemanticActionsMatrix {
}
