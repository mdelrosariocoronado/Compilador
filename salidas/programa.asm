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
   @aux_int DD ?        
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
   @msg_index_bounds DB "Error en tiempo de ejecucion: Indice posicional fuera de rango.", 10, 0
    @cadena1 DB 'idx 4 base2 USHORTINT (esperado 33):', 10, 0
    _0 DW 0
    _33 DW 33
    _2 DW 2
    @cadena2 DB ' OFFSETS CON HERENCIA MULTIPLE ', 10, 0
   _99_75 REAL8 99.75
   _b2_df_main_c_base2 REAL8 ?
    _22 DW 22
    _4 DW 4
    _obj_main DB 30 DUP(0)
    @cadena3 DB 'idx 5 base2 DOUBLEF (esperado 99.75):', 10, 0
    _b2_us_main_c_base2 DW ?
    _h_us_main_c_hija DW ?
   _b1_df_main_c_base1 REAL8 ?
   _h_df_main_c_hija REAL8 ?
    _1 DW 1
    @cadena4 DB 'idx 2 base1 DOUBLEF (esperado 100.25):', 10, 0
    _b1_us_main_c_base1 DW ?
    _11 DW 11
    @cadena5 DB 'idx 0 propio USHORTINT (esperado 11):', 10, 0
    _5 DW 5
   _100_25 REAL8 100.25
    _3 DW 3
   _2_5 REAL8 2.5
    @cadena6 DB 'idx 1 propio DOUBLEF (esperado 2.5):', 10, 0
    @cadena7 DB 'idx 3 base1 USHORTINT (esperado 22):', 10, 0

.CODE
start:
    FLD _99_75 
    FSTP qword ptr [_obj_main + 22]
    FLD _100_25 
    FSTP qword ptr [_obj_main + 10]
    MOV AX, 11
    MOV word ptr [_obj_main + 0], AX
    MOV AX, 33
    MOV word ptr [_obj_main + 20], AX
    FLD _2_5 
    FSTP qword ptr [_obj_main + 2]
    MOV AX, 22
    MOV word ptr [_obj_main + 18], AX
    invoke StdOut, addr @cadena2
    invoke StdOut, addr @cadena5
    MOV AX, word ptr [_obj_main + 0]
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
    invoke StdOut, addr @cadena6
    FLD qword ptr [_obj_main + 2]
    FSTP @aux_double
    invoke printf, addr @fmt_f, dword ptr [@aux_double], dword ptr [@aux_double + 4]
    invoke StdOut, addr @cadena4
    FLD qword ptr [_obj_main + 10]
    FSTP @aux_double
    invoke printf, addr @fmt_f, dword ptr [@aux_double], dword ptr [@aux_double + 4]
    invoke StdOut, addr @cadena7
    MOV AX, word ptr [_obj_main + 18]
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
    invoke StdOut, addr @cadena1
    MOV AX, word ptr [_obj_main + 20]
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
    invoke StdOut, addr @cadena3
    FLD qword ptr [_obj_main + 22]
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

_error_index_bounds:
    invoke StdOut, addr @msg_index_bounds
    invoke ExitProcess, 1

END start
