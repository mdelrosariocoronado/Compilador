package lexer;
public class TransitionMatrix{
    public static int E=19;
    public static int F=20;

    public static final int[][] TransitionMatrix = {
        /*                  L   D   _   $   u   s   .   d   +   -  *   /   :   =   <   >   !   (   )   [    ]   ,   ;   '   {   }  tab  BL  SL   total 29*/
        /* Estado 0 */  {   1,  2,  E,  E,  1,  1,  5 , 1 , F,  F,  F,  F, 16, 15, 14, 14, 16,  F,  F,  F,  F,  F,  F,  10, 11, E,  0,  0,  0},
        /* Estado 1 */  {   1,  1,  1,  E,  1,  1,  F,  1,  F,  F,  F , F , F , F , F , F , F , F , F , F,  F,  F,  F,  F,  F,  F,  F,  F,  F},
        /* Estado 2 */  {   E,  2,  E,  3,  E,  E,  5,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E},
        /* Estado 3 */  {   E,  E,  E,  E,  4,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E},
        /* Estado 4 */  {   E,  E,  E,  E,  E,  F,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E},
        /* Estado 5 */  {   E,  6,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E},
        /* Estado 6 */  {   F,  6,  F,  F,  F,  F,  F,  7,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F},
        /* Estado 7 */  {   E,  9,  E,  E,  E,  E,  E,  E,  8,  8,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E},
        /* Estado 8 */  {   E,  9,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E},
        /* Estado 9 */  {   F,  9,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F},
        /* Estado 10 */ {   10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, F, 10, 10, 10, 10,  E},
        /* Estado 11 */ {   E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E, 12,  E,  E,  E,  E},
        /* Estado 12 */ {   12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 13, 12, 12, 12},
        /* Estado 13 */ {   12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12,  0, 12, 12, 12},
        /* Estado 14 */ {   F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F},
        /* Estado 15 */ {   F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F,  F},
        /* Estado 16 */ {   E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  F,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E,  E}
    };

    public static int getNextState(int currentState, int column){
        return TransitionMatrix[currentState][column];
    }

    public static int getEState(){
        return 0;
    }
    
    public static boolean isFinalState(int state) {
        return state == F; 
    }

    public static boolean isErrorState(int state) {
        return state == E;
    }
}