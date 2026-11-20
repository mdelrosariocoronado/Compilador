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
    _p2_main_sumar_orden DW ?
    _204 DW 204
   _y_main REAL8 ?
    _0 DW 0
    _2 DW 2
    _10 DW 10
    _b_main DW ?
    _val_main_caja DW ?
   _x_main REAL8 ?
    _k_main DW ?
    @cadena1 DB "eSTO ES Un mensaje", 10, 0
    _20 DW 20
    _15 DW 15
    _4 DW 4
    _obj_main DB 2 DUP(0)
    _a_main DW ?
   _2_50d5 REAL8 2.50e5
    _c_main DW ?
    _suma_main DW ?
    _1 DW 1
    _res_main_sumar_orden DW ?
   _neg_300_0d_10 REAL8 -300.0e-10
    _p1_main_sumar_orden DW ?
    @cadena2 DB "funcion ejecutable funciona con ast", 10, 0
   _1_0 REAL8 1.0
   _neg_1_0 REAL8 -1.0
   _2_0 REAL8 2.0
    _5 DW 5
    _3 DW 3
    @cadena3 DB "Hola", 10, 0
    _test_ast DB 0 DUP(0)

.CODE
_sumar_orden_main:
    invoke StdOut, addr @cadena2
    MOV AX, _p1_main_sumar_orden
    PUSH AX
    MOV AX, _p2_main_sumar_orden
    PUSH AX
    MOV AX, 2
    MOV BX, AX
    POP AX
    MUL BX
    MOV BX, AX
    POP AX
    ADD AX, BX
    CMP AX, 255
    JA _error_overflow_int
    MOV _res_main_sumar_orden, AX
    MOV AX, _res_main_sumar_orden
    MOV AX, _res_main_sumar_orden
    RET

    MOV AX, 0
    RET

start:
    MOV AX, _1
    MOV _a_main, AX
    MOV AX, _a_main
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
    MOV AX, _a_main
    PUSH AX
    MOV AX, _b_main
    MOV BX, AX
    POP AX
    SUB AX, BX
    PUSH AX
    MOV AX, _c_main
    PUSH AX
    MOV AX, 1
    MOV BX, AX
    POP AX
    ADD AX, BX
    CMP AX, 255
    JA _error_overflow_int
    MOV BX, AX
    POP AX
    CMP AX, BX
    JBE Label_1
    MOV AX, _b_main
    PUSH AX
    MOV AX, _c_main
    MOV BX, AX
    POP AX
    ADD AX, BX
    CMP AX, 255
    JA _error_overflow_int
    MOV _a_main, AX
    JMP Label_2
Label_1:
    MOV AX, _b_main
    PUSH AX
    MOV AX, _c_main
    MOV BX, AX
    POP AX
    SUB AX, BX
    MOV _a_main, AX
Label_2:
    FLD _1_0
    FSTP _x_main
    FLD _2_50d5
    FSTP _y_main
    invoke StdOut, addr @cadena3
    FLD _x_main 
    FLD _1_0 
    FXCH
    FCOMPP
    FSTSW AX
    SAHF
    JNE Label_3
    FLD _neg_1_0
    FSTP _y_main
    JMP Label_4
Label_3:
Label_4:
Label_5:
    invoke StdOut, addr @cadena1
    MOV AX, _204
    MOV _b_main, AX
    MOV _a_main, AX
    MOV _suma_main, AX
    MOV AX, _a_main
    PUSH AX
    MOV AX, _b_main
    MOV BX, AX
    POP AX
    CMP AX, BX
    JB Label_5
Label_6:
    FLD _x_main 
    FLD _neg_300_0d_10 
    FXCH
    FCOMPP
    FSTSW AX
    SAHF
    JE Label_7
    MOV AX, _10
    MOV _a_main, AX
    MOV AX, _a_main
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
    JMP Label_8
Label_7:
    MOV AX, _20
    MOV _a_main, AX
    MOV AX, _a_main
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
Label_8:
    FLD _2_0
    FSTP _y_main
    MOV AX, 2
    PUSH AX
    MOV AX, 3
    MOV BX, AX
    POP AX
    ADD AX, BX
    CMP AX, 255
    JA _error_overflow_int
    MOV _k_main, AX
    MOV AX, 5
    PUSH AX
    MOV AX, 4
    MOV BX, AX
    POP AX
    MUL BX
    PUSH AX
    MOV AX, 2
    MOV BX, AX
    POP AX
    CMP BX, 0
    JE _error_div_zero
    MOV CX, AX 
    XOR DX, DX
    CWD
    DIV BX
    MOV _a_main, AX
    FLD _x_main 
    FLD _2_0 
    FMULP ST(1), ST(0)
    FST @aux_double
    FSTSW AX
    TEST AL, 08h
    JNZ _error_overflow_float
    FLD _y_main 
    FLDZ
    FCOMP
    FSTSW AX
    SAHF
    JE _error_div_zero
    FDIVP ST(1), ST(0)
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
    MOV _c_main, AX
    MOV AX, _b_main
    MOV _p2_main_sumar_orden, AX
    MOV AX, _a_main
    MOV _p1_main_sumar_orden, AX
    CALL _sumar_orden_main
    MOV _c_main, AX
    MOV AX, _15
    MOV word ptr [_obj_main + 0], AX
    MOV AX, word ptr [_obj_main + 0]
    MOV _a_main, AX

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
