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
    @cadena1 DB "Propio [2, 1] con u2=8 (esperado 110.5):", 10, 0
    @cadena2 DB "Resultado p1*10 + p2 (esperado 37):", 10, 0
    _p1_main_c_padre_calc_heredado DW ?
    @cadena3 DB "-> Evaluando argumento 2 (valor 7)", 10, 0
    _2 DW 2
    _10 DW 10
    _res_u_main DW ?
    _8 DW 8
    @cadena4 DB "Resultado p1*10 + p2 (esperado 37 - no permuta correspondencia):", 10, 0
    _attr_base_main_c_padre DW ?
    _obj_main DB 2 DUP(0)
   _d1_main_c_hija_calc_propio REAL8 ?
    @cadena5 DB "Llamada con orden [1, 2]:", 10, 0
   _res_d_main REAL8 ?
    _v_main_get_arg2 DW ?
    _v_main_get_arg1 DW ?
    _u2_main_c_hija_calc_propio DW ?
    _1 DW 1
    @cadena6 DB "-> Evaluando argumento 1 (valor 3)", 10, 0
    @cadena7 DB "Llamada con orden [2, 1]:", 10, 0
   _10_5 REAL8 10.5
    _7 DW 7
    _test_asm_orden DB 0 DUP(0)
    _p2_main_c_padre_calc_heredado DW ?
   _1_0 REAL8 1.0
    @cadena8 DB " DEMOSTRACION TEMA 20: ORDEN DE EVALUACION DE PARAMETROS ", 10, 0
    @cadena9 DB "Propio [2, 1] con u2=2 (esperado 9.5):", 10, 0
    _5 DW 5
    _3 DW 3
   _100_0 REAL8 100.0

.CODE
_get_arg1_main:
    invoke StdOut, addr @cadena6
    MOV AX, _v_main_get_arg1
    MOV AX, _v_main_get_arg1
    RET

    MOV AX, 0
    RET

_get_arg2_main:
    invoke StdOut, addr @cadena3
    MOV AX, _v_main_get_arg2
    MOV AX, _v_main_get_arg2
    RET

    MOV AX, 0
    RET

_calc_heredado_main_c_padre:
    MOV AX, _p1_main_c_padre_calc_heredado
    PUSH AX
    MOV AX, 10
    MOV BX, AX
    POP AX
    MUL BX
    PUSH AX
    MOV AX, _p2_main_c_padre_calc_heredado
    MOV BX, AX
    POP AX
    ADD AX, BX
    CMP AX, 255
    JA _error_overflow_int
    RET

    MOV AX, 0
    RET

_calc_propio_main_c_hija:
    MOV AX, _u2_main_c_hija_calc_propio
    PUSH AX
    MOV AX, 5
    MOV BX, AX
    POP AX
    CMP AX, BX
    JBE Label_1
    FLD _d1_main_c_hija_calc_propio 
    FLD _100_0 
    FADDP ST(1), ST(0)
    RET

    JMP Label_2
Label_1:
    FLD _d1_main_c_hija_calc_propio 
    FLD _1_0 
    FSUBP ST(1), ST(0)
    RET

Label_2:
    FLDZ
    RET

start:
    invoke StdOut, addr @cadena8
    invoke StdOut, addr @cadena5
    MOV AX, _3
    MOV _v_main_get_arg1, AX
    CALL _get_arg1_main
    MOV _p1_main_c_padre_calc_heredado, AX
    MOV AX, _7
    MOV _v_main_get_arg2, AX
    CALL _get_arg2_main
    MOV _p2_main_c_padre_calc_heredado, AX
    CALL _calc_heredado_main_c_padre
    MOV _res_u_main, AX
    invoke StdOut, addr @cadena2
    MOV AX, _res_u_main
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
    invoke StdOut, addr @cadena7
    MOV AX, _7
    MOV _v_main_get_arg2, AX
    CALL _get_arg2_main
    MOV _p2_main_c_padre_calc_heredado, AX
    MOV AX, _3
    MOV _v_main_get_arg1, AX
    CALL _get_arg1_main
    MOV _p1_main_c_padre_calc_heredado, AX
    CALL _calc_heredado_main_c_padre
    MOV _res_u_main, AX
    invoke StdOut, addr @cadena4
    MOV AX, _res_u_main
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
    MOV AX, _8
    MOV _u2_main_c_hija_calc_propio, AX
    FLD _10_5
    FSTP _d1_main_c_hija_calc_propio
    CALL _calc_propio_main_c_hija
    FSTP _res_d_main
    invoke StdOut, addr @cadena1
    FLD _res_d_main
    FSTP @aux_double
    invoke printf, addr @fmt_f, dword ptr [@aux_double], dword ptr [@aux_double + 4]
    MOV AX, _2
    MOV _u2_main_c_hija_calc_propio, AX
    FLD _10_5
    FSTP _d1_main_c_hija_calc_propio
    CALL _calc_propio_main_c_hija
    FSTP _res_d_main
    invoke StdOut, addr @cadena9
    FLD _res_d_main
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
