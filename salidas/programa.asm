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
    @cadena1 DB "TOUS negativo (-5.0d0) ERROR ", 10, 0
   _3_0d0 REAL8 3.0e0
    @cadena2 DB "Valor convertido de a:", 10, 0
    _a_main DW ?
    @cadena3 DB "Prueba TOUS valido (3.0d0)", 10, 0
   _neg_5_0d0 REAL8 -5.0e0
    _pruebas_assembler DB 0 DUP(0)

.CODE
start:
    invoke StdOut, addr @cadena3
    FLD _3_0d0 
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
    MOV _a_main, AX
    invoke StdOut, addr @cadena2
    MOV AX, _a_main
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
    invoke StdOut, addr @cadena1
    FLD _neg_5_0d0 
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
