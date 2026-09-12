package lexer;

import lexer.actions.*;

public class SemanticActionsMatrix {

    public static final int ESTADOS = 17;
    public static final int COLUMNAS = 29;

    // Instancias de acciones semánticas
    private static final SemanticAction AS1 = new AS1();
    private static final SemanticAction AS2 = new AS2();
    private static final SemanticAction AS3 = new AS3();
    private static final SemanticAction AS4 = new AS4();
    private static final SemanticAction AS5 = new AS5();
    private static final SemanticAction AS6 = new AS6();
    private static final SemanticAction AS7 = new AS7();
    private static final SemanticAction AS8 = new AS8();
    private static final SemanticAction AS9 = new AS9();
    private static final SemanticAction AS10 = new AS10();
    private static final SemanticAction ASX = new ASX();

    public static final SemanticAction[][] SemanticActionMatrix = {
        /*                  L     D     _     $     u     s     .     d     +     -     *     /     :     =     <     >     !     (     )     [     ]     ,     ;     '     {     }    tab    BL    SL   total 29*/
        /* Estado 0 */  {  AS1,  AS1, null, null,  AS1,  AS1,  AS1,  AS1,  AS4,  AS4,  AS4,  AS4,  AS1,  AS1,  AS1,  AS1,  AS1,  AS4,  AS4,  AS4,  AS4,  AS4,  AS4,  AS9, null, null, null, null,  ASX },
        /* Estado 1 */  {  AS2,  AS2,  AS2,  AS3,  AS2,  AS2,  AS3,  AS2,  AS3,  AS3,  AS3,  AS3,  AS3,  AS3,  AS3,  AS3,  AS3,  AS3,  AS3,  AS3,  AS3,  AS3,  AS3,  AS3,  AS3,  AS3,  AS3,  AS3,  AS3 },
        /* Estado 2 */  { null,  AS2, null,  AS2, null, null,  AS2, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null },
        /* Estado 3 */  { null, null, null, null,  AS2, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null },
        /* Estado 4 */  { null, null, null, null, null,  AS5, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null },
        /* Estado 5 */  { null,  AS2, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null },
        /* Estado 6 */  {  AS6,  AS2,  AS6,  AS6,  AS6,  AS6,  AS6,  AS2,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6 },
        /* Estado 7 */  { null,  AS2, null, null, null, null, null, null,  AS2,  AS2, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null },
        /* Estado 8 */  { null,  AS2, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null },
        /* Estado 9 */  {  AS6,  AS2,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6,  AS6 },
        /* Estado 10 */ {  AS2,  AS2,  AS2,  AS2,  AS2,  AS2,  AS2,  AS2,  AS2,  AS2,  AS2,  AS2,  AS2,  AS2,  AS2,  AS2,  AS2,  AS2,  AS2,  AS2,  AS2,  AS2,  AS2, AS10,  AS2,  AS2,  AS2,  AS2, null },
        /* Estado 11 */ { null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null },
        /* Estado 12 */ { null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,  ASX },
        /* Estado 13 */ { null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null },
        /* Estado 14 */ {  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8 },
        /* Estado 15 */ {  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8,  AS8 },
        /* Estado 16 */ { null, null, null, null, null, null, null, null, null, null, null, null, null,  AS8, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null }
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
