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
    _2 DW 2
    _prog_met_sin_fn DB 0 DUP(0)
   _255_0 REAL8 255.0
    _escala_main_hija_c_sumar_df DW ?
    _r2_main DW ?
   _rd_main REAL8 ?
   _x_main_hija_c_sumar_df REAL8 ?
    _r_div_main DW ?
    _6 DW 6
    _obj_main DB 10 DUP(0)
    _r1_main DW ?
    _200 DW 200
    _a_main_base_c DW ?
    _1 DW 1
    @cadena1 DB 'Prueba "metodos sin FUNCTION" y bordes Assembler:', 10, 0
   _b_main_hija_c REAL8 ?
    _v_main_hija_c_triplicar DW ?
   _1_0 REAL8 1.0
    _r_tous_main DW ?
    _5 DW 5
    _p_main_base_c_duplicar DW ?
   _10_0 REAL8 10.0
    _3 DW 3
   _2_5 REAL8 2.5
    @aux_arg_int_1 DW ?
    @aux_arg_int_2 DW ?
    @aux_arg_int_3 DW ?
    @aux_arg_double_1 REAL8 ?

.CODE
_duplicar_main_base_c:
    MOV AX, _p_main_base_c_duplicar
    PUSH AX
    MOV AX, 2
    MOV BX, AX
    POP AX
    MUL BX
    RET

    MOV AX, 0
    RET

_sumar_df_main_hija_c:
    MOV AX, _escala_main_hija_c_sumar_df
    PUSH AX
    MOV AX, 1
    MOV BX, AX
    POP AX
    CMP AX, BX
    JBE Label_1
    FLD _x_main_hija_c_sumar_df 
    FLD _10_0 
    FADDP ST(1), ST(0)
    RET

    JMP Label_2
Label_1:
    FLD _x_main_hija_c_sumar_df 
    FLD _1_0 
    FADDP ST(1), ST(0)
    RET

Label_2:
    FLDZ
    RET

_triplicar_main_hija_c:
    MOV AX, _v_main_hija_c_triplicar
    PUSH AX
    MOV AX, 3
    MOV BX, AX
    POP AX
    MUL BX
    RET

    MOV AX, 0
    RET

start:
    invoke StdOut, addr @cadena1
    MOV AX, 6
    MOV @aux_arg_int_1, AX
    MOV AX, @aux_arg_int_1
    MOV _p_main_base_c_duplicar, AX
    PUSH @this
    LEA EAX, [_obj_main + 8]
    MOV @this, EAX
    CALL _duplicar_main_base_c
    POP @this
    MOV _r1_main, AX
    MOV AX, _r1_main
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
    MOV AX, 2
    MOV @aux_arg_int_2, AX
    FLD _2_5 
    FSTP @aux_arg_double_1
    MOV AX, @aux_arg_int_2
    MOV _escala_main_hija_c_sumar_df, AX
    FLD @aux_arg_double_1
    FSTP _x_main_hija_c_sumar_df
    PUSH @this
    LEA EAX, [_obj_main + 0]
    MOV @this, EAX
    CALL _sumar_df_main_hija_c
    POP @this
    FSTP _rd_main
    FLD _rd_main 
    FSTP @aux_double
    invoke printf, addr @fmt_f, dword ptr [@aux_double], dword ptr [@aux_double + 4]
    MOV AX, 5
    MOV @aux_arg_int_3, AX
    MOV AX, @aux_arg_int_3
    MOV _v_main_hija_c_triplicar, AX
    PUSH @this
    LEA EAX, [_obj_main + 0]
    MOV @this, EAX
    CALL _triplicar_main_hija_c
    POP @this
    MOV _r2_main, AX
    MOV AX, _r2_main
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
    MOV AX, 200
    MOV _r1_main, AX
    MOV AX, _r1_main
    PUSH AX
    MOV AX, 200
    MOV BX, AX
    POP AX
    MUL BX
    PUSH AX
    MOV AX, 200
    MOV BX, AX
    POP AX
    CMP BX, 0
    JE _error_div_zero
    XOR DX, DX
    DIV BX
    MOV _r_div_main, AX
    MOV AX, _r_div_main
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX
    FLD _255_0 
    FLD ST(0)
    FISTP @aux_int
    FILD @aux_int
    FCOMPP
    FSTSW AX
    SAHF
    JNE _error_tous_decimal
    MOV EAX, @aux_int
    CMP EAX, 0
    JL _error_tous_negative
    CMP EAX, 255
    JA _error_tous_overflow
    MOV _r_tous_main, AX
    MOV AX, _r_tous_main
    MOVZX EAX, AX
    invoke printf, addr @fmt_u, EAX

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
