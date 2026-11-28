package com.example.interfazproyectoarquitecturacomputadoras.Vista;

import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class CeldaView extends Button {
    private final ImageView marca = new ImageView();
    private final ImageView mira = new ImageView();
    public static final int TAMANO_CELDA = 50;
    private static final Image imagenMira = new Image(CeldaView.class.getResourceAsStream("/imagenes/mira.png"), 50, 50, true, true);
    public CeldaView(int fila, int columna) {
        setAccessibleText("" + (char) ('A' + fila) + (columna + 1));
        //getStyleClass().add("celda-tablero");
        setPadding(javafx.geometry.Insets.EMPTY);
        getStyleClass().add("celda-tablero");
        setTamanos();
        StackPane capas = new StackPane(marca, mira);
        capas.setMouseTransparent(true);
        setGraphic(capas);
    }

    private void setTamanos(){
        marca.setFitWidth(TAMANO_CELDA);
        marca.setFitHeight(TAMANO_CELDA);
        marca.setPreserveRatio(true);

        mira.setFitWidth(TAMANO_CELDA);
        mira.setFitHeight(TAMANO_CELDA);
        mira.setPreserveRatio(true);
        mira.setVisible(false);
        setMinSize(TAMANO_CELDA, TAMANO_CELDA);
        setPrefSize(TAMANO_CELDA, TAMANO_CELDA);
        setMaxSize(TAMANO_CELDA, TAMANO_CELDA);
    }

    public void mostrarMarca(Image imagen) {
        marca.setImage(imagen);
    }

    public void activarMira() {
        mira.setImage(imagenMira);
        setOnMouseEntered(evento -> mira.setVisible(true));
        setOnMouseExited(evento -> mira.setVisible(false));
    }


}
