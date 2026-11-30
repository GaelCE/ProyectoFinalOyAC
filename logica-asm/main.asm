.386
.model flat, stdcall
.stack 4096

includelib kernel32.lib

GetStdHandle PROTO :DWORD
ReadFile PROTO :DWORD, :DWORD, :DWORD, :DWORD, :DWORD
WriteFile PROTO :DWORD, :DWORD, :DWORD, :DWORD, :DWORD
ExitProcess PROTO :DWORD

TAM EQU 10
MAXLINEA EQU 64
VACIA EQU 0
BARCO EQU 1
FALLO EQU 2
IMPACTO EQU 3

;Estados del juego (los mismos numeros que EstadoJuego en Java)
EMENU EQU 0
ECOLOCAR1 EQU 1
ECOLOCAR2 EQU 2
ETURNO1 EQU 3
ETURNO2 EQU 4
EFIN EQU 5

.data
tablero1 BYTE TAM*TAM DUP(0)
ataques1 BYTE TAM*TAM DUP(0)
tablero2 BYTE TAM*TAM DUP(0)
ataques2 BYTE TAM*TAM DUP(0)
estado DWORD EMENU

entrada DWORD ?
salida DWORD ?
leidos DWORD ?
escritos DWORD ?
caracter BYTE ?
linea BYTE MAXLINEA DUP(?)
tamLinea DWORD 0

largosNaves BYTE 5, 4, 3, 3, 2
navesColocadas1 DWORD 0
navesColocadas2 DWORD 0

;Comandos que manda Java (los mismos que AccionMasm)
cmdPing BYTE "PING"
cmdEstado BYTE "ESTADO"
cmdIniciar BYTE "INICIAR"
cmdColocar BYTE "COLOCAR_BARCO"
cmdConfirmar BYTE "CONFIRMAR_FLOTA"
cmdDisparar BYTE "DISPARAR"
cmdReiniciar BYTE "REINICIAR"

;Respuestas
msgPong BYTE "PONG", 10
msgOk BYTE "OK", 10
msgAgua BYTE "AGUA", 10
msgTocado BYTE "TOCADO", 10
msgRepetido BYTE "REPETIDO", 10
msgError BYTE "ERROR", 10
msgEstado BYTE "0", 10

.code

; Regresa en eax la posicion de [fila][col] dentro del arreglo.
indice PROC fila:DWORD, col:DWORD
    mov eax, fila ;movemos la fila a eax
    imul eax, eax, TAM ;la multiplicamos por el tamaño del tablero en este caso 10
    add eax, col ;le sumamos el valor de la columna y con eso eax tiene la posicion
    ret
indice ENDP

;Usa indice para saber la posicion y la usa para ver que hay en esa celda
leerCelda PROC USES esi tablero:DWORD, fila:DWORD, col:DWORD
    INVOKE indice, fila, col
    mov esi, tablero ;le mandamos el inicio
    movzx eax, BYTE PTR [esi+eax] ;movemos lo que tenia la matriz en esa posicion a eax
    ret
leerCelda ENDP

;Usa indice para saber la posicion y la usa para escribir en esa celda
escribirCelda PROC USES esi tablero:DWORD, fila:DWORD, col:DWORD, valor:DWORD
    INVOKE indice, fila, col
    mov esi, tablero ;le mandamos el inicio
    mov edx, valor ; movemos a edx el valor que queremos escribir
    mov BYTE PTR [esi+eax], dl ;escribimos el valor de dl en la posicion
    ret
escribirCelda ENDP

limpiar PROC USES edi tablero:DWORD
    mov edi, tablero
    mov ecx, 100
ciclo:
    mov BYTE PTR [edi], VACIA ;celda = 0
    inc edi ;siguiente celda
    dec ecx ;una menos
    jnz ciclo ;repetir mientras falten
    ret
limpiar ENDP

;Deja los cuatro tableros vacios
limpiarTodo PROC
    INVOKE limpiar, ADDR tablero1
    INVOKE limpiar, ADDR ataques1
    INVOKE limpiar, ADDR tablero2
    INVOKE limpiar, ADDR ataques2
    MOV navesColocadas1, 0
    MOV navesColocadas2, 0
    RET
limpiarTodo ENDP

;Regresa FALLO, IMPACTO o -1 si ya se habia disparado ahi.
atacar PROC USES ebx misAtaques:DWORD, rival:DWORD, fila:DWORD, col:DWORD
    INVOKE leerCelda,misAtaques,fila,col ;Lee lo que hay en la celda de la matriz de referencias de ataque del jugador
    cmp eax,VACIA ;Checa si esta vacia
    jne repetido
    INVOKE leerCelda,rival,fila,col ;Lee lo que hay en la celda de la matriz del rival
    mov ebx,FALLO
    cmp eax,BARCO ;Verifica si la celda tenia un barco
    jne marcar
    mov ebx,IMPACTO ;se prepara ebx para marcar como impacto
marcar:
    ;Se marcan las celdas con el resultado
    INVOKE escribirCelda, rival, fila, col, ebx
    INVOKE escribirCelda, misAtaques, fila, col, ebx
    mov eax, ebx ;Se guarda eax con el resultado que va a devolver
    ret
repetido:
    mov eax, -1 ;Repetido
    ret
atacar ENDP

responder PROC texto:DWORD, n:DWORD
    INVOKE WriteFile, salida, texto, n, ADDR escritos, 0
    ret
responder ENDP

; Lee hasta el salto de linea y lo guarda en linea, el largo en tamLinea.
; Regresa 0 si Java cerro la conexion.
leerLinea PROC USES edi
    MOV tamLinea,0

    leerSiguienteCaracter:
    INVOKE ReadFile, entrada, ADDR caracter, 1, ADDR leidos, 0
    CMP EAX,0
    JZ finDatosEntrada
    CMP leidos,1
    JNE finDatosEntrada


    MOV AL,caracter

    CMP AL,10
    JE lineaCompleta

    CMP tamLinea,MAXLINEA
    JAE lineaMuyLarga

    MOV EDI, tamLinea
    MOV BYTE PTR linea[EDI],AL
    INC tamLinea 
    JMP leerSiguienteCaracter


    lineaMuyLarga:
        MOV tamLinea,MAXLINEA + 1
        JMP leerSiguienteCaracter

    lineaCompleta:
        CMP tamLinea, MAXLINEA
        JA devolverLineaLarga
        MOV EAX, 1
        RET

    devolverLineaLarga:
        MOV EAX, -1
        RET

    finDatosEntrada:
        MOV EAX,0
        RET

leerLinea ENDP

; Revisa si la linea empieza con el comando texto (de n letras).
; Regresa 1 si si es el comando y deja esi justo despues de el, 0 si no.
esComando PROC USES ebx edi,texto:DWORD, n:DWORD
    MOV ECX,n
    CMP ECX,tamLinea
    JA sonDiferentes


    MOV ESI, OFFSET linea
    MOV EDI, texto

    MOV EBX,0
    compararBytePorByte:
    CMP EBX,ECX
    JE revisarSeparador ;porque podrian llegar DISPARO 4 6 y solo queremos DISPARO

    MOV AL, BYTE PTR[ESI]
    CMP AL, BYTE PTR[EDI]
    JNE sonDiferentes
    INC EBX
    INC ESI
    INC EDI
    JMP compararBytePorByte


    revisarSeparador:
        CMP ECX,tamLinea
        JE sonIguales

        CMP BYTE PTR[ESI], " "  ;Porque se espera algo como DISPARO 4 5
        JNE sonDiferentes

    sonIguales:
        MOV EAX,1
        RET

    sonDiferentes:
        MOV EAX,0
        RET
esComando ENDP

; Convierte a numero el texto en esi (ebx marca el final de la linea).
; Regresa -1 si no encontro un numero. ;ESI apunta al espacio antes de la coordenada
;EBX apunta justo despues del ultimo byte valido de la linea
;Devuelve coordenada en EAX, o -1 si es invalido
leerNumero PROC
    CMP ESI, EBX
    JAE sinNumero

    CMP BYTE PTR[ESI]," "
    JNE sinNumero
    INC ESI ;Para que pase de espacio al numero
    CMP ESI, EBX
    JAE sinNumero

    MOVZX EAX, BYTE PTR[ESI]
    CMP EAX, "0"
    JB sinNumero
    CMP EAX, "9"
    JA sinNumero

    SUB EAX, "0"
    INC ESI


    ;Que viene despues
    CMP ESI, EBX
    JE devolverNumero

    CMP BYTE PTR[ESI], " "
    JE devolverNumero


    sinNumero:
        MOV EAX, -1
        RET
    devolverNumero:
        RET

leerNumero ENDP

; Devuelve 1 si coloco la nave, o 0 si no cabe o se encima
colocarBarco PROC USES ESI EDI, tablero:DWORD, fila:DWORD, columna:DWORD, largo:DWORD, orientacion:DWORD
    CMP fila, TAM
    JAE barcoInvalido

    CMP columna, TAM
    JAE barcoInvalido

    CMP largo, 1
    JB barcoInvalido
    CMP largo, TAM
    JA barcoInvalido

    CMP orientacion, 0 ;horizontal
    JE revisarHorizontal
    CMP orientacion, 1 ;vertical
    JNE barcoInvalido

    MOV EAX, fila
    ADD EAX, largo
    MOV EDI, TAM ;Vertical avanza una fila
    JMP revisarLimite

    revisarHorizontal:
        MOV EAX, columna
        ADD EAX, largo
        MOV EDI, 1 ; Horizontal avanza una columna

    revisarLimite:
        CMP EAX, TAM
        JA barcoInvalido

    INVOKE indice, fila, columna
    MOV ESI, tablero
    ADD ESI, EAX ;ESI apunta a la primera casilla

    MOV EDX, ESI
    MOV ECX, largo
    revisarCasillas:
        CMP BYTE PTR [EDX], VACIA
        JNE barcoInvalido
        ADD EDX, EDI
    LOOP revisarCasillas

    MOV ECX, largo
    escribirBarco:
        MOV BYTE PTR [ESI], BARCO
        ADD ESI, EDI
    LOOP escribirBarco
    MOV EAX, 1
    RET

    barcoInvalido:
        MOV EAX, 0
        RET
colocarBarco ENDP

; Regresa 1 si todavia queda alguna casilla con BARCO, 0 si ya no
quedanBarcos PROC USES ESI, tablero:DWORD
    MOV ESI, tablero
    MOV ECX, TAM*TAM
    buscarBarco:
        CMP BYTE PTR [ESI], BARCO
        JE siQuedan
        INC ESI
    LOOP buscarBarco
    MOV EAX, 0
    RET

    siQuedan:
        MOV EAX, 1
        RET
quedanBarcos ENDP




INCLUDE comandos.inc


main PROC
    INVOKE GetStdHandle, -10
    MOV entrada,EAX

    INVOKE GetStdHandle, -11
    MOV salida,EAX

    esperarComando:
        INVOKE leerLinea
        CMP EAX,0 ;Error en lectura
        JE salir

        CMP EAX,-1 ;No se pudo realizar la accion / linea larga
        JE lineaInvalida

        MOV ECX, tamLinea
        CMP ECX,0
        JE procesarLinea

        CMP BYTE PTR linea[ECX -1],13 ; CR
        JNE procesarLinea
        DEC tamLinea ;que no inlcuya el CR

    procesarLinea:
        INVOKE procesar
        JMP esperarComando
    

    lineaInvalida:
        INVOKE responder, ADDR msgError, SIZEOF msgError
        JMP esperarComando


    salir:
        INVOKE ExitProcess,0

main ENDP

END main

