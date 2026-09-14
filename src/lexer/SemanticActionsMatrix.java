package lexer;

import lexer.actions.*;

public class SemanticActionsMatrix {

    public static final int ESTADOS = 17;
    public static final int COLUMNAS = 29;

    // Instancias de acciones semánticas
    private static final SemanticAction AS_ADD_LEX = new AS_ADD_LEX();
    private static final SemanticAction AS_ID_OR_TPR = new AS_ID_OR_TPR();
    private static final SemanticAction AS_OP_TOKEN = new AS_OP_TOKEN();
    private static final SemanticAction AS_CHECK_US = new AS_CHECK_US();
    private static final SemanticAction AS_CHECK_DF = new AS_CHECK_DF();
    private static final SemanticAction AS_OP_OR_ASSIG = new AS_OP_OR_ASSIG();
    private static final SemanticAction AS_CL_LEX = new AS_CL_LEX();
    private static final SemanticAction AS_TS_CHAIN = new AS_TS_CHAIN();
    private static final SemanticAction AS_PLUS_LINE = new AS_PLUS_LINE();

    public static final SemanticAction[][] SemanticActionMatrix = {
        /*                 L               D               _               $               u               s               .               d               +               -               *               /               :               =               <               >               !               (               )               [               ]               ,               ;               '               {               }               tab             BL              SL              */
        /* Estado  0 */  { AS_ADD_LEX    , AS_ADD_LEX    , null          , null          , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_OP_TOKEN   , AS_OP_TOKEN   , AS_OP_TOKEN   , AS_OP_TOKEN   , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_OP_TOKEN   , AS_OP_TOKEN   , AS_OP_TOKEN   , AS_OP_TOKEN   , AS_OP_TOKEN   , AS_OP_TOKEN   , AS_CL_LEX     , null          , null          , null          , null          , AS_PLUS_LINE   },
        /* Estado  1 */  { AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ID_OR_TPR  , AS_ADD_LEX    , AS_ADD_LEX    , AS_ID_OR_TPR  , AS_ADD_LEX    , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR  , AS_ID_OR_TPR   },
        /* Estado  2 */  { null          , AS_ADD_LEX    , null          , AS_ADD_LEX    , null          , null          , AS_ADD_LEX    , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null             },
        /* Estado  3 */  { null          , null          , null          , null          , AS_ADD_LEX    , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null             },
        /* Estado  4 */  { null          , null          , null          , null          , null          , AS_CHECK_US   , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null             },
        /* Estado  5 */  { null          , AS_ADD_LEX    , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null             },
        /* Estado  6 */  { AS_CHECK_DF   , AS_ADD_LEX    , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_ADD_LEX    , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF    },
        /* Estado  7 */  { null          , AS_ADD_LEX    , null          , null          , null          , null          , null          , null          , AS_ADD_LEX    , AS_ADD_LEX    , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null             },
        /* Estado  8 */  { null          , AS_ADD_LEX    , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null             },
        /* Estado  9 */  { AS_CHECK_DF   , AS_ADD_LEX    , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF   , AS_CHECK_DF    },
        /* Estado 10 */  { AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_TS_CHAIN   , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , AS_ADD_LEX    , null             },
        /* Estado 11 */  { null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null             },
        /* Estado 12 */  { null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , AS_PLUS_LINE   },
        /* Estado 13 */  { null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null             },
        /* Estado 14 */  { AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG },
        /* Estado 15 */  { AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG, AS_OP_OR_ASSIG },
        /* Estado 16 */  { null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , AS_OP_OR_ASSIG, null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null          , null             }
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
