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
   @this DD ?
   @fmt_u DB "%u", 10, 0
   @fmt_f DB "%f", 10, 0
   @msg_overflow_float DB "Error en tiempo de ejecucion: Se produjo un Overflow en el producto de puntos flotantes.", 10, 0
   @msg_div_zero DB "Error en tiempo de ejecucion: Division por cero.", 10, 0
   @msg_overflow_int DB "Error en tiempo de ejecucion: Overflow en enteros USHORTINT.", 10, 0
   @msg_loss_info DB "Error en tiempo de ejecucion: Perdida de informacion en conversion de punto flotante a entero.", 10, 0
   @msg_tous_decimal DB "Error en tiempo de ejecucion: TOUS fallo por perdida de parte decimal.", 10, 0
   @msg_tous_negative DB "Error en tiempo de ejecucion: TOUS fallo por valor negativo en USHORTINT.", 10, 0
   @msg_tous_overflow DB "Error en tiempo de ejecucion: TOUS fallo por superar el rango maximo (255).", 10, 0
    @cadena1 DB "Lectura tras 12 escrituras en bucle (esperado 2.5):", 10, 0
   _y_main REAL8 ?
    _0 DW 0
    _1 DW 1
    _12 DW 12
    @cadena2 DB "Asignacion en linea x := y = 3.5 (esperado 3.5 y 3.5):", 10, 0
    @cadena3 DB "Lectura tras 12 escrituras directas (esperado 2.5):", 10, 0
   _valor_main_caja REAL8 ?
   _x_main REAL8 ?
    _obj_main DB 8 DUP(0)
    _test_pila_fpu DB 0 DUP(0)
   _2_5 REAL8 2.5
   _3_5 REAL8 3.5
    _i_main DW ?

.CODE
start:
    FLD _2_5 
    FSTP qword ptr [_obj_main + 0]
    FLD _2_5 
    FSTP qword ptr [_obj_main + 0]
    FLD _2_5 
    FSTP qword ptr [_obj_main + 0]
    FLD _2_5 
    FSTP qword ptr [_obj_main + 0]
    FLD _2_5 
    FSTP qword ptr [_obj_main + 0]
    FLD _2_5 
    FSTP qword ptr [_obj_main + 0]
    FLD _2_5 
    FSTP qword ptr [_obj_main + 0]
    FLD _2_5 
    FSTP qword ptr [_obj_main + 0]
    FLD _2_5 
    FSTP qword ptr [_obj_main + 0]
    FLD _2_5 
    FSTP qword ptr [_obj_main + 0]
    FLD _2_5 
    FSTP qword ptr [_obj_main + 0]
    FLD _2_5 
    FSTP qword ptr [_obj_main + 0]
    invoke StdOut, addr @cadena3
    FLD qword ptr [_obj_main + 0]
    FSTP @aux_double
    invoke printf, addr @fmt_f, dword ptr [@aux_double], dword ptr [@aux_double + 4]
    MOV AX, 0
    MOV _i_main, AX
Label_1:
    FLD _2_5 
    FSTP qword ptr [_obj_main + 0]
    MOV AX, _i_main
    PUSH AX
    MOV AX, 1
    MOV BX, AX
    POP AX
    ADD AX, BX
    CMP AX, 255
    JA _error_overflow_int
    MOV _i_main, AX
    MOV AX, _i_main
    PUSH AX
    MOV AX, 12
    MOV BX, AX
    POP AX
    CMP AX, BX
    JB Label_1
Label_2:
    invoke StdOut, addr @cadena1
    FLD qword ptr [_obj_main + 0]
    FSTP @aux_double
    invoke printf, addr @fmt_f, dword ptr [@aux_double], dword ptr [@aux_double + 4]
    FLD _3_5 
    FST _y_main
    FSTP _x_main
    invoke StdOut, addr @cadena2
    FLD _x_main 
    FSTP @aux_double
    invoke printf, addr @fmt_f, dword ptr [@aux_double], dword ptr [@aux_double + 4]
    FLD _y_main 
    FSTP @aux_double
    invoke printf, addr @fmt_f, dword ptr [@aux_double], dword ptr [@aux_double + 4]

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
