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
   _y_main REAL8 ?
    _25 DW 25
    _2 DW 2
    _10 DW 10
    @cadena1 DB "z desde expresion comptime (esperado 10):", 10, 0
    _x_main DW ?
    _20 DW 20
    _15 DW 15
    @cadena2 DB " VERIFICACION COMPTIME SIN CODIGO RUNTIME ", 10, 0
    @cadena3 DB "x desde comp_u3 (esperado 25):", 10, 0
    _test_asm_comptime DB 0 DUP(0)
    @cadena4 DB "y desde comp_d3 (esperado 10.5):", 10, 0
    _z_main DW ?
   _10_5 REAL8 10.5
   _2_0 REAL8 2.0
    _5 DW 5
   _4_0 REAL8 4.0
    _3 DW 3
   _8_5 REAL8 8.5

.CODE
start:
    MOV AX, 25
    MOV _x_main, AX
    MOV AX, 10
    MOV _z_main, AX
    FLD _10_5 
    FSTP _y_main
    invoke StdOut, addr @cadena2
    invoke StdOut, addr @cadena3
    MOV AX, _x_main
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
    invoke StdOut, addr @cadena1
    MOV AX, _z_main
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
    invoke StdOut, addr @cadena4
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
