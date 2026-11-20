.386
.model flat, stdcall
option casemap : none

include C:\masm32\include\windows.inc
include C:\masm32\include\kernel32.inc
include C:\masm32\include\masm32.inc

includelib C:\masm32\lib\kernel32.lib
includelib C:\masm32\lib\masm32.lib
includelib C:\masm32\lib\msvcrt.lib

printf PROTO C : VARARG

.DATA
   @aux_int DW ?        
   @aux_double REAL8 ?    
   @fmt_u DB "%u", 10, 0
   @fmt_f DB "%f", 10, 0
   @msg_overflow_float DB "Error en tiempo de ejecucion: Se produjo un Overflow en el producto de puntos flotantes.", 10, 0
   @msg_div_zero DB "Error en tiempo de ejecucion: Division por cero.", 10, 0
   @msg_overflow_int DB "Error en tiempo de ejecucion: Overflow en enteros USHORTINT.", 10, 0
   @msg_loss_info DB "Error en tiempo de ejecucion: Perdida de informacion en conversion de punto flotante a entero.", 10, 0
   @msg_tous_decimal DB "Error en tiempo de ejecucion: TOUS fallo por perdida de parte decimal.", 10, 0
   @msg_tous_negative DB "Error en tiempo de ejecucion: TOUS fallo por valor negativo en USHORTINT.", 10, 0
   @msg_tous_overflow DB "Error en tiempo de ejecucion: TOUS fallo por superar el rango maximo (255).", 10, 0
   _negativa_main REAL8 ?
   _positiva_main REAL8 ?
    _y_main DW ?
    _0 DW 0
    _25 DW 25
    _50 DW 50
    _2 DW 2
   _atributo2_main_mi_clase REAL8 ?
    _10 DW 10
    @cadena1 DB " Hola mundo desde el compilador ", 10, 0
   _p1_main_mi_clase_calc_promedio REAL8 ?
    _a2_main DB 12 DUP(0)
   _neg_0_1d_10 REAL8 -0.1e-10
   _0_1d_10 REAL8 0.1e-10
    _x_main DW ?
   _acumulador_main_mi_clase_calc_promedio REAL8 ?
    _20 DW 20
   _3_0d_0 REAL8 3.0e+0
   _f2_main REAL8 ?
    _4 DW 4
    _base_attr_main_clase_base DW ?
   _p2_main_mi_clase_calc_promedio REAL8 ?
    _atributo1_main_mi_clase DW ?
   _3_14d_0 REAL8 3.14e+0
   _2_0d_0 REAL8 2.0e+0
    _1 DW 1
    _z_main DW ?
    _max_iter_main DW ?
    @cadena2 DB " x es mayor a 20 ", 10, 0
   _f1_main REAL8 ?
    _temp_main_mi_clase_calc_promedio DW ?
    _5 DW 5
    _3 DW 3
    _paso_main DW ?
    _a1_main DB 12 DUP(0)
    _programa_1 DB 0 DUP(0)

.CODE
_calc_promedio_main_mi_clase:
    MOV AX, _10
    MOV _temp_main_mi_clase_calc_promedio, AX
    FLD _p1_main_mi_clase_calc_promedio 
    FLD _p2_main_mi_clase_calc_promedio 
    FADDP ST(1), ST(0)
    FSTP _acumulador_main_mi_clase_calc_promedio
    FLD _acumulador_main_mi_clase_calc_promedio 
    FLD _acumulador_main_mi_clase_calc_promedio
    RET

    FLDZ
    RET

start:
    MOV AX, _0
    MOV _paso_main, AX
    invoke StdOut, addr @cadena1
    FLD _neg_0_1d_10
    FSTP _negativa_main
    FLD _0_1d_10
    FSTP _positiva_main
    MOV AX, 10
    PUSH AX
    MOV AX, 20
    PUSH AX
    MOV AX, 3
    MOV BX, AX
    POP AX
    MUL BX
    MOV BX, AX
    POP AX
    ADD AX, BX
    CMP AX, 255
    JA _error_overflow_int
    MOV _x_main, AX
    FLD _3_14d_0
    FSTP _f1_main
    MOV AX, _25
    MOV word ptr [_a1_main + 0], AX
    MOV AX, _50
    MOV word ptr [_a1_main + 0], AX
    MOV AX, word ptr [_a1_main + 0]
    PUSH AX
    MOV AX, word ptr [_a1_main + 0]
    MOV BX, AX
    POP AX
    ADD AX, BX
    CMP AX, 255
    JA _error_overflow_int
    MOV _z_main, AX
    MOV AX, _2
    MOV _y_main, AX
    MOV _x_main, AX
    FLD _positiva_main
    FSTP _p2_main_mi_clase_calc_promedio
    FLD _3_0d_0
    FST _f1_main
    FSTP _p1_main_mi_clase_calc_promedio
    CALL _calc_promedio_main_mi_clase
    FSTP _f2_main
    MOV AX, _x_main
    PUSH AX
    MOV AX, _4
    MOV _y_main, AX
    MOV BX, AX
    POP AX
    ADD AX, BX
    CMP AX, 255
    JA _error_overflow_int
    MOV _z_main, AX
    FLD _f1_main 
    FLD ST(0)
    FISTP @aux_int
    FILD @aux_int
    FCOMPP
    FSTSW AX
    SAHF
    JNE _error_tous_decimal
    MOV AX, @aux_int
    CMP AX, 0
    JL _error_tous_negative
    CMP AX, 255
    JA _error_tous_overflow
    MOV _x_main, AX
    FLD _f1_main 
    FLD _2_0d_0 
    FMULP ST(1), ST(0)
    FST @aux_double
    FSTSW AX
    TEST AL, 08h
    JNZ _error_overflow_float
    FLD ST(0)
    FISTP @aux_int
    FILD @aux_int
    FCOMPP
    FSTSW AX
    SAHF
    JNE _error_tous_decimal
    MOV AX, @aux_int
    CMP AX, 0
    JL _error_tous_negative
    CMP AX, 255
    JA _error_tous_overflow
    PUSH AX
    MOV AX, 5
    MOV BX, AX
    POP AX
    ADD AX, BX
    CMP AX, 255
    JA _error_overflow_int
    MOV _z_main, AX
    MOV AX, _x_main
    PUSH AX
    MOV AX, 20
    MOV BX, AX
    POP AX
    CMP AX, BX
    JBE Label_1
    invoke StdOut, addr @cadena2
    JMP Label_2
Label_1:
Label_2:
Label_3:
    MOV AX, _x_main
    PUSH AX
    MOV AX, 1
    MOV BX, AX
    POP AX
    SUB AX, BX
    MOV _x_main, AX
    MOV AX, _x_main
    PUSH AX
    MOV AX, 0
    MOV BX, AX
    POP AX
    CMP AX, BX
    JA Label_3
Label_4:

    invoke ExitProcess, 0
_error_overflow_float:
    invoke StdOut, addr @msg_overflow_float
    invoke ExitProcess, 1

_error_div_zero:
    invoke StdOut, addr @msg_div_zero
    invoke ExitProcess, 1

_error_overflow_int:
    invoke StdOut, addr @msg_overflow_int
    invoke ExitProcess, 1

_error_loss_info:
    invoke StdOut, addr @msg_loss_info
    invoke ExitProcess, 1

_error_tous_decimal:
    invoke StdOut, addr @msg_tous_decimal
    invoke ExitProcess, 1

_error_tous_negative:
    invoke StdOut, addr @msg_tous_negative
    invoke ExitProcess, 1

_error_tous_overflow:
    invoke StdOut, addr @msg_tous_overflow
    invoke ExitProcess, 1

END start
