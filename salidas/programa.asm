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
    @cadena1 DB "Valor de obj[0$us] (esperado 20.0):", 10, 0
   _y_main REAL8 ?
    _0 DW 0
   _attr_hija_main_clase_hija REAL8 ?
    _2 DW 2
    _10 DW 10
    _p_main_func_global DW ?
    _x_main DW ?
    _obj_main DB 10 DUP(0)
   _20_0 REAL8 20.0
    @cadena2 DB "Resultado invocacion anidada (esperado 4.5):", 10, 0
    _attr_padre_main_clase_padre DW ?
   _a_main_clase_hija_sumar REAL8 ?
    @cadena3 DB "b es menor a 10", 10, 0
    _1 DW 1
    @cadena4 DB "Metodo sumar de clase_hija ejecutado", 10, 0
    @cadena5 DB "Funcion global ejecutada", 10, 0
   _1_0 REAL8 1.0
    @cadena6 DB "Resultado metodo_padre (esperado 4):", 10, 0
   _2_0 REAL8 2.0
    _test_clases DB 0 DUP(0)
   _10_0 REAL8 10.0
   _5_0 REAL8 5.0
    _3 DW 3
    _b_main_clase_hija_sumar DW ?
   _2_5 REAL8 2.5
    _v_main_clase_padre_metodo_padre DW ?
    @cadena7 DB "Metodo heredado de clase_padre ejecutado", 10, 0
    @cadena8 DB "Resultado obj.sumar(1.0, 4) + 5.0 (esperado 8.5):", 10, 0
    @aux_arg_int_1 DW ?
    @aux_arg_int_2 DW ?
    @aux_arg_int_3 DW ?
    @aux_arg_int_4 DW ?
    @aux_arg_int_5 DW ?
    @aux_arg_double_1 REAL8 ?
    @aux_arg_double_2 REAL8 ?

.CODE
_metodo_padre_main_clase_padre:
    invoke StdOut, addr @cadena7
    MOV AX, _v_main_clase_padre_metodo_padre
    PUSH AX
    MOV AX, 2
    MOV BX, AX
    POP AX
    MUL BX
    MOV _v_main_clase_padre_metodo_padre, AX
    MOV AX, _v_main_clase_padre_metodo_padre
    RET

    MOV AX, 0
    RET

_sumar_main_clase_hija:
    invoke StdOut, addr @cadena4
    FLD _a_main_clase_hija_sumar 
    FLD _2_5 
    FADDP ST(1), ST(0)
    FSTP _a_main_clase_hija_sumar
    FLD _10_0 
    MOV ESI, @this
    FSTP qword ptr [ESI + 0]
    MOV ESI, @this
    FLD qword ptr [ESI + 0]
    FLD _a_main_clase_hija_sumar 
    FADDP ST(1), ST(0)
    MOV ESI, @this
    FSTP qword ptr [ESI + 0]
    MOV AX, _b_main_clase_hija_sumar
    PUSH AX
    MOV AX, 10
    MOV BX, AX
    POP AX
    CMP AX, BX
    JAE Label_1
    invoke StdOut, addr @cadena3
    JMP Label_2
Label_1:
Label_2:
    FLD _a_main_clase_hija_sumar 
    RET

    FLDZ
    RET

_func_global_main:
    invoke StdOut, addr @cadena5
    MOV AX, 2
    MOV _p_main_func_global, AX
    MOV AX, _p_main_func_global
    RET

    MOV AX, 0
    RET

start:
    MOV AX, 1
    MOV _x_main, AX
    MOV AX, _x_main
    MOV @aux_arg_int_1, AX
    MOV AX, @aux_arg_int_1
    MOV _p_main_func_global, AX
    CALL _func_global_main
    MOV _x_main, AX
    MOV AX, 1
    PUSH AX
    MOV AX, 3
    MOV BX, AX
    POP AX
    ADD AX, BX
    CMP AX, 255
    JA _error_overflow_int
    MOV _x_main, AX
    MOV AX, _x_main
    PUSH AX
    MOV AX, 2
    MOV BX, AX
    POP AX
    CMP AX, BX
    JBE Label_3
    FLD _1_0 
    FSTP _y_main
    JMP Label_4
Label_3:
Label_4:
    MOV AX, _x_main
    PUSH AX
    MOV AX, 2
    MOV BX, AX
    POP AX
    SUB AX, BX
    MOV _x_main, AX
    MOV AX, _x_main
    MOV @aux_arg_int_2, AX
    MOV AX, @aux_arg_int_2
    MOV _v_main_clase_padre_metodo_padre, AX
    PUSH @this
    LEA EAX, [_obj_main + 8]
    MOV @this, EAX
    CALL _metodo_padre_main_clase_padre
    POP @this
    MOV _x_main, AX
    invoke StdOut, addr @cadena6
    MOV AX, _x_main
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
    FLD _1_0 
    FSTP @aux_arg_double_1
    MOV AX, _x_main
    MOV @aux_arg_int_3, AX
    FLD @aux_arg_double_1
    FSTP _a_main_clase_hija_sumar
    MOV AX, @aux_arg_int_3
    MOV _b_main_clase_hija_sumar, AX
    PUSH @this
    LEA EAX, [_obj_main + 0]
    MOV @this, EAX
    CALL _sumar_main_clase_hija
    POP @this
    FLD _5_0 
    FADDP ST(1), ST(0)
    FSTP _y_main
    invoke StdOut, addr @cadena8
    FLD _y_main 
    FSTP @aux_double
    invoke printf, addr @fmt_f, dword ptr [@aux_double], dword ptr [@aux_double + 4]
    FLD _2_0 
    FSTP @aux_arg_double_2
    MOV AX, _x_main
    MOV @aux_arg_int_4, AX
    MOV AX, @aux_arg_int_4
    MOV _v_main_clase_padre_metodo_padre, AX
    PUSH @this
    LEA EAX, [_obj_main + 8]
    MOV @this, EAX
    CALL _metodo_padre_main_clase_padre
    POP @this
    MOV @aux_arg_int_5, AX
    FLD @aux_arg_double_2
    FSTP _a_main_clase_hija_sumar
    MOV AX, @aux_arg_int_5
    MOV _b_main_clase_hija_sumar, AX
    PUSH @this
    LEA EAX, [_obj_main + 0]
    MOV @this, EAX
    CALL _sumar_main_clase_hija
    POP @this
    FSTP _y_main
    invoke StdOut, addr @cadena2
    FLD _y_main 
    FSTP @aux_double
    invoke printf, addr @fmt_f, dword ptr [@aux_double], dword ptr [@aux_double + 4]
    FLD _20_0 
    FST qword ptr [_obj_main + 0]
    FLD qword ptr [_obj_main + 0]
    FSTP _y_main
    invoke StdOut, addr @cadena1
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
