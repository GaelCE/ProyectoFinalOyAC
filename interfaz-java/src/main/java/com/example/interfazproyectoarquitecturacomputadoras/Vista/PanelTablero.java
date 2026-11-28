package com.example.interfazproyectoarquitecturacomputadoras.Vista;


import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class PanelTablero extends VBox {

    public PanelTablero(String titulo, TableroView tablero) {
        Label encabezado = new Label(titulo);
        encabezado.getStyleClass().add("titulo-panel-tablero");

        getStyleClass().add("panel-tablero");
        setAlignment(Pos.TOP_CENTER);
        setSpacing(8);
        getChildren().addAll(encabezado, tablero);
    }
}