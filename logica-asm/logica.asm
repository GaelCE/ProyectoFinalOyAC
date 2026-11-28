; logica.asm - Battleship (borrador)
; R8D = fila, R9D = col, resultado en EAX

.data

.code

; int indiceCelda(int fila, int col)  ->  fila*10 + col
Java_juego_Logica_indiceCelda PROC
    imul eax, r8d, 10
    add  eax, r9d
    ret
Java_juego_Logica_indiceCelda ENDP

END