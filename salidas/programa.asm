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
    _2 DW 2
    @cadena1 DB "fd(1.0, fd(2.0, 3.0)) (esperado 33.0):", 10, 0
    _10 DW 10
    _r2_main DW ?
   _rd_main REAL8 ?
    _4 DW 4
   _q_main_fd REAL8 ?
    _q_main_f DW ?
    _p_main_f DW ?
    _r1_main DW ?
    _test_llamadas_anidadas DB 0 DUP(0)
    _r3_main DW ?
    _1 DW 1
   _p_main_fd REAL8 ?
    @cadena2 DB "f(1, f(2, 3))[2, 1] (esperado 33):", 10, 0
   _1_0 REAL8 1.0
   _2_0 REAL8 2.0
   _3_0 REAL8 3.0
   _10_0 REAL8 10.0
    @cadena3 DB "f(1, f(2, 3)) (esperado 33):", 10, 0
    _3 DW 3
    @cadena4 DB "f(f(1, 2), f(3, 4)) (esperado 154):", 10, 0
    @aux_arg_int_1 DW ?
    @aux_arg_int_2 DW ?
    @aux_arg_int_3 DW ?
    @aux_arg_int_4 DW ?
    @aux_arg_int_5 DW ?
    @aux_arg_int_6 DW ?
    @aux_arg_int_7 DW ?
    @aux_arg_int_8 DW ?
    @aux_arg_int_9 DW ?
    @aux_arg_int_10 DW ?
    @aux_arg_int_11 DW ?
    @aux_arg_int_12 DW ?
    @aux_arg_int_13 DW ?
    @aux_arg_int_14 DW ?
    @aux_arg_double_1 REAL8 ?
    @aux_arg_double_2 REAL8 ?
    @aux_arg_double_3 REAL8 ?
    @aux_arg_double_4 REAL8 ?

.CODE
_f_main:
    MOV AX, 10
    PUSH AX
    MOV AX, _p_main_f
    MOV BX, AX
    POP AX
    MUL BX
    PUSH AX
    MOV AX, _q_main_f
    MOV BX, AX
    POP AX
    ADD AX, BX
    CMP AX, 255
    JA _error_overflow_int
    RET

    MOV AX, 0
    RET

_fd_main:
    FLD _10_0 
    FLD _p_main_fd 
    FMULP ST(1), ST(0)
    FST @aux_double
    FSTSW AX
    TEST AL, 08h
    JNZ _error_overflow_float
    FLD _q_main_fd 
    FADDP ST(1), ST(0)
    RET

    FLDZ
    RET

start:
    MOV AX, 1
    MOV @aux_arg_int_1, AX
    MOV AX, 2
    MOV @aux_arg_int_2, AX
    MOV AX, 3
    MOV @aux_arg_int_3, AX
    MOV AX, @aux_arg_int_2
    MOV _p_main_f, AX
    MOV AX, @aux_arg_int_3
    MOV _q_main_f, AX
    CALL _f_main
    MOV @aux_arg_int_4, AX
    MOV AX, @aux_arg_int_1
    MOV _p_main_f, AX
    MOV AX, @aux_arg_int_4
    MOV _q_main_f, AX
    CALL _f_main
    MOV _r1_main, AX
    invoke StdOut, addr @cadena3
    MOV AX, _r1_main
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
    MOV AX, 1
    MOV @aux_arg_int_5, AX
    MOV AX, 2
    MOV @aux_arg_int_6, AX
    MOV AX, @aux_arg_int_5
    MOV _p_main_f, AX
    MOV AX, @aux_arg_int_6
    MOV _q_main_f, AX
    CALL _f_main
    MOV @aux_arg_int_7, AX
    MOV AX, 3
    MOV @aux_arg_int_8, AX
    MOV AX, 4
    MOV @aux_arg_int_9, AX
    MOV AX, @aux_arg_int_8
    MOV _p_main_f, AX
    MOV AX, @aux_arg_int_9
    MOV _q_main_f, AX
    CALL _f_main
    MOV @aux_arg_int_10, AX
    MOV AX, @aux_arg_int_7
    MOV _p_main_f, AX
    MOV AX, @aux_arg_int_10
    MOV _q_main_f, AX
    CALL _f_main
    MOV _r2_main, AX
    invoke StdOut, addr @cadena4
    MOV AX, _r2_main
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
    MOV AX, 2
    MOV @aux_arg_int_11, AX
    MOV AX, 3
    MOV @aux_arg_int_12, AX
    MOV AX, @aux_arg_int_11
    MOV _p_main_f, AX
    MOV AX, @aux_arg_int_12
    MOV _q_main_f, AX
    CALL _f_main
    MOV @aux_arg_int_13, AX
    MOV AX, 1
    MOV @aux_arg_int_14, AX
    MOV AX, @aux_arg_int_13
    MOV _q_main_f, AX
    MOV AX, @aux_arg_int_14
    MOV _p_main_f, AX
    CALL _f_main
    MOV _r3_main, AX
    invoke StdOut, addr @cadena2
    MOV AX, _r3_main
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
    FLD _1_0 
    FSTP @aux_arg_double_1
    FLD _2_0 
    FSTP @aux_arg_double_2
    FLD _3_0 
    FSTP @aux_arg_double_3
    FLD @aux_arg_double_2
    FSTP _p_main_fd
    FLD @aux_arg_double_3
    FSTP _q_main_fd
    CALL _fd_main
    FSTP @aux_arg_double_4
    FLD @aux_arg_double_1
    FSTP _p_main_fd
    FLD @aux_arg_double_4
    FSTP _q_main_fd
    CALL _fd_main
    FSTP _rd_main
    invoke StdOut, addr @cadena1
    FLD _rd_main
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
