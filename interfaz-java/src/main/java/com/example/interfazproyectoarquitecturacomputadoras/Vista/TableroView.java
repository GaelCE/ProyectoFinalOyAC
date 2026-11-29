package com.example.interfazproyectoarquitecturacomputadoras.Vista;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

public class TableroView extends GridPane {
    public static final int TAMANO = 10;
    private final CeldaView[][] celdas = new CeldaView[TAMANO][TAMANO];

    public TableroView() {
        setHgap(0);
        setVgap(0);
        for (int i = 0; i < TAMANO; i++) {
            agregarEncabezado("" + (i + 1), i + 1, 0);
            agregarEncabezado(""  + ((char) ('A' + i)), 0, i + 1);
        }

        for (int fila = 0; fila < TAMANO; fila++) {
            for (int columna = 0; columna < TAMANO; columna++) {
                CeldaView celda = new CeldaView(fila,columna);
                celda.setPrefSize(32, 32);
                celda.setAccessibleText("" + (char) ('A' + fila) + (columna + 1));

                celdas[fila][columna] = celda;
                add(celda, columna + 1, fila + 1);
            }
        }
    }

    public CeldaView getCelda(int fila, int columna) {
        return celdas[fila][columna];
    }

    private void agregarEncabezado(String texto, int columna, int fila) {
        Label encabezado = new Label(texto);
        encabezado.getStyleClass().add("encabezado-tablero");
        encabezado.setPrefSize(32, 32);
        encabezado.setAlignment(Pos.CENTER);
        add(encabezado, columna, fila);
    }

    public void activarMiras() {
        for (int fila = 0; fila < TAMANO; fila++) {
            for (int columna = 0; columna < TAMANO; columna++) {
                celdas[fila][columna].activarAcciones();
            }
        }
    }

    public void desactivarMiras(){
        for (int fila=0;fila<TAMANO;fila++){
            for (int col=0;col<TAMANO;col++){
                celdas[fila][col].desactivarAcciones();
            }
        }
    }
}