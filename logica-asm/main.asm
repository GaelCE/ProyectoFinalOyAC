.386
.model flat, stdcall
.stack 4096

includelib kernel32.lib

GetStdHandle PROTO STDCALL :DWORD
ReadFile     PROTO STDCALL :DWORD, :DWORD, :DWORD, :DWORD, :DWORD
WriteFile    PROTO STDCALL :DWORD, :DWORD, :DWORD, :DWORD, :DWORD
ExitProcess  PROTO STDCALL :DWORD

.data
    entrada     DWORD ?
    salida      DWORD ?
    leidos      DWORD ?
    escritos    DWORD ?
    caracter    BYTE ?
    respuesta   BYTE "Recibido", 10

.code
main PROC
    ; Obtiene la entrada y salida estándar que Java conecta al proceso.
    INVOKE GetStdHandle, -10
    mov entrada, eax

    INVOKE GetStdHandle, -11
    mov salida, eax

leer:
    ; Lee un byte a la vez hasta encontrar el salto de línea.
    INVOKE ReadFile, entrada, ADDR caracter, 1, ADDR leidos, 0
    test eax, eax
    jz terminar
    cmp leidos, 1
    jne terminar

    cmp caracter, 10
    jne leer

    ; Devuelve PONG con un salto de línea para que Java pueda leerlo.
    INVOKE WriteFile, salida, ADDR respuesta, SIZEOF respuesta, ADDR escritos, 0
    test eax, eax
    jnz leer

terminar:
    INVOKE ExitProcess, 0
main ENDP

END main