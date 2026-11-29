
;Envia el estado actual y le agrega un LF
enviarEstado PROC
    MOV EAX, estado
    ADD AL, '0'
    MOV BYTE PTR msgEstado[0], al

    INVOKE responder, ADDR msgEstado, SIZEOF msgEstado
    RET
enviarEstado ENDP

iniciarPartida PROC
    CMP estado, EMENU
    JNE inicioInvalido

    INVOKE limpiarTodo
    MOV estado, ECOLOCAR1
    INVOKE responder, ADDR msgOk, SIZEOF msgOk
    RET

inicioInvalido:
    INVOKE responder, ADDR msgError, SIZEOF msgError
    RET
iniciarPartida ENDP





procesar PROC USES esi edi ebx
    MOV EBX, OFFSET linea ;EBX apunta justo despues del ultimo byte valido
    ADD EBX, tamLinea

    INVOKE esComando, ADDR cmdEstado, SIZEOF cmdEstado
    CMP EAX, 1
    JE procesarEstado

    INVOKE esComando, ADDR cmdIniciar, SIZEOF cmdIniciar
    CMP EAX, 1
    JE procesarInicio

     INVOKE esComando, ADDR cmdColocar, SIZEOF cmdColocar
    CMP EAX, 1
    JE procesarColocacion


    JMP comandoInvalido

    procesarColocacion:
    ;INVOKE recibirColocacion
    RET

    procesarEstado:
        CMP ESI,EBX ;Comprobar si llegamos al final
        JNE comandoInvalido
        INVOKE enviarEstado
        RET

    procesarInicio:
        CMP ESI, EBX
        JNE comandoInvalido
        INVOKE iniciarPartida
        RET

    comandoInvalido:
        INVOKE responder, ADDR msgError, SIZEOF msgError
        RET
procesar ENDP