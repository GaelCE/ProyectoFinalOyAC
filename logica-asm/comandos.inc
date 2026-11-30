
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


; Recibe COLOCAR_BARCO fila columna orientacion
; Orientacion: 0 = horizontal  1 = vertical
;Lo recibe por la linea que envia java
; se recibe como COLOCAR_BARCO 1 4 0 (fila,columna,orientacion)
recibirColocacion PROC USES EDI
    LOCAL fila:DWORD, columna:DWORD, orientacion:DWORD

    ;Solo se puede colocar durante la fase de colocacion
    CMP estado, ECOLOCAR1
    JE leerDatosColocacion
    CMP estado, ECOLOCAR2
    JNE colocacionInvalida

    leerDatosColocacion:
        INVOKE leerNumero
        CMP EAX, -1
        JE colocacionInvalida
        MOV fila, EAX

        INVOKE leerNumero
        CMP EAX, -1
        JE colocacionInvalida
        MOV columna, EAX

        INVOKE leerNumero
        CMP EAX, 1
        JA colocacionInvalida ; Rechaza valores mayores a 1 
        MOV orientacion, EAX

        CMP ESI, EBX
        JNE colocacionInvalida ; Sobran argumentos (esta mal)

    ;guardar dependiendo de que jugador es
    MOV EDX, OFFSET tablero1
    MOV EDI, OFFSET navesColocadas1
    CMP estado, ECOLOCAR1
    JE intentarColocacion

    MOV EDX, OFFSET tablero2
    MOV EDI, OFFSET navesColocadas2

    intentarColocacion:
        MOV ECX, DWORD PTR [EDI]
        CMP ECX, LENGTHOF largosNaves
        JAE colocacionInvalida ;Ya se pusieron todas las naves

        MOVZX EAX, BYTE PTR largosNaves[ECX]
        INVOKE colocarBarco, EDX, fila, columna, EAX, orientacion
        CMP EAX, 1
        JNE colocacionInvalida

        INC DWORD PTR [EDI] ; Avanza solo si la nave se coloco
        INVOKE responder, ADDR msgOk, SIZEOF msgOk
        RET

    colocacionInvalida:
        INVOKE responder, ADDR msgError, SIZEOF msgError
        RET

recibirColocacion ENDP


confirmarFlota PROC
    CMP estado, ECOLOCAR1
    JE confirmarJugador1

    CMP estado, ECOLOCAR2
    JNE confirmacionInvalida

    CMP navesColocadas2, LENGTHOF largosNaves
    JNE confirmacionInvalida

    MOV estado, ETURNO1
    JMP confirmacionCorrecta

    confirmarJugador1:
        CMP navesColocadas1, LENGTHOF largosNaves
        JNE confirmacionInvalida

        MOV estado, ECOLOCAR2

    confirmacionCorrecta:
        INVOKE responder, ADDR msgOk, SIZEOF msgOk
        RET

    confirmacionInvalida:
        INVOKE responder, ADDR msgError, SIZEOF msgError
        RET
confirmarFlota ENDP

;Recibe DISPARAR su fila y su columna por ejemplo DISPARAR 4 2
procesarDisparo PROC
    LOCAL fila:DWORD, columna:DWORD

    CMP estado, ETURNO1
    JE leerCoordenadasDisparo
    CMP estado, ETURNO2
    JNE disparoInvalido

    leerCoordenadasDisparo:
        INVOKE leerNumero
        CMP EAX, -1
        JE disparoInvalido
        MOV fila, EAX

        INVOKE leerNumero
        CMP EAX, -1
        JE disparoInvalido
        MOV columna, EAX

        CMP ESI, EBX ;verificar si termino la linea
        JNE disparoInvalido

        CMP estado, ETURNO1
        JE dispararJugador1

        INVOKE atacar, ADDR ataques2, ADDR tablero1, fila, columna
        JMP revisarResultadoDisparo

    dispararJugador1:
        INVOKE atacar, ADDR ataques1, ADDR tablero2, fila, columna

        revisarResultadoDisparo:
    CMP EAX, IMPACTO
    JE responderImpacto

    CMP EAX, -1
    JE responderRepetido

    CMP EAX, FALLO
    JNE disparoInvalido

    ; Caso de AGUA cambia el turno antes de responder.
    CMP estado, ETURNO1
    JE turnoJugador2

    MOV estado, ETURNO1
    JMP responderAgua

    turnoJugador2:
        MOV estado, ETURNO2

    responderAgua:
        INVOKE responder, ADDR msgAgua, SIZEOF msgAgua
        RET

    responderImpacto:
        ; Revisa si al rival todavia le quedan naves
        CMP estado, ETURNO1
        JE revisarTablero2
        INVOKE quedanBarcos, ADDR tablero1
        JMP revisarFin

    revisarTablero2:
        INVOKE quedanBarcos, ADDR tablero2

    revisarFin:
        CMP EAX, 0
        JNE enviarTocado
        MOV estado, EFIN ; Ya no le quedan naves, se acabo la partida

    enviarTocado:
        INVOKE responder, ADDR msgTocado, SIZEOF msgTocado
        RET

    responderRepetido:
        INVOKE responder, ADDR msgRepetido, SIZEOF msgRepetido
        RET

    disparoInvalido:
        INVOKE responder, ADDR msgError, SIZEOF msgError
        RET
procesarDisparo ENDP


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

    INVOKE esComando, ADDR cmdConfirmar, SIZEOF cmdConfirmar
    CMP EAX, 1
    JE procesarConfirmacion

    INVOKE esComando, ADDR cmdDisparar, SIZEOF cmdDisparar
    CMP EAX, 1
    JE comandoDisparo

    INVOKE esComando, ADDR cmdReiniciar, SIZEOF cmdReiniciar
    CMP EAX, 1
    JE procesarReinicio

    JMP comandoInvalido

    procesarColocacion:
        INVOKE recibirColocacion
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
    procesarConfirmacion:
        CMP ESI, EBX
        JNE comandoInvalido
        INVOKE confirmarFlota
        RET
       
    procesarReinicio:
        CMP ESI, EBX
        JNE comandoInvalido
        INVOKE limpiarTodo
        MOV estado, EMENU
        INVOKE responder, ADDR msgOk, SIZEOF msgOk
        RET

    comandoDisparo:
    INVOKE procesarDisparo
    RET



    comandoInvalido:
        INVOKE responder, ADDR msgError, SIZEOF msgError
        RET
procesar ENDP