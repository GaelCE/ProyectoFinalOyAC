package com.example.interfazproyectoarquitecturacomputadoras.Vista;

import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class CeldaView extends Button {
    private final ImageView marca = new ImageView();
    private final ImageView mira = new ImageView();
    public static final int TAMANO_CELDA = 50;
    private static final Image IMAGEN_MIRA = cargarMira();
    public CeldaView(int fila, int columna) {
        configurarBoton(fila,columna);
        configurarCapas();
    }

    private void configurarBoton(int fila, int columna){
        setAccessibleText("" + (char) ('A' + fila) + (columna + 1));
        getStyleClass().add("celda-tablero");

        setPadding(javafx.geometry.Insets.EMPTY);
        setMinSize(TAMANO_CELDA, TAMANO_CELDA);
        setPrefSize(TAMANO_CELDA, TAMANO_CELDA);
        setMaxSize(TAMANO_CELDA, TAMANO_CELDA);

        setMouseTransparent(true);
        setFocusTraversable(false);
    }

    private void configurarCapas(){
        ajustarImagen(marca);
        ajustarImagen(mira);
        mira.setVisible(false);

        StackPane capas = new StackPane(marca, mira);
        capas.setMouseTransparent(true);
        setGraphic(capas);
    }

    private void ajustarImagen(ImageView imagen){
        imagen.setFitWidth(TAMANO_CELDA);
        imagen.setFitHeight(TAMANO_CELDA);
        imagen.setPreserveRatio(true);
    }

    public void mostrarMarca(Image imagen) {
        marca.setImage(imagen);
    }

    private void activarMira() {
        mira.setImage(IMAGEN_MIRA);
        setOnMouseEntered(evento -> mira.setVisible(true));
        setOnMouseExited(evento -> mira.setVisible(false));
    }

    public void activarAcciones() {
        setMouseTransparent(false);
        setFocusTraversable(true);
        getStyleClass().add("celda-activa");
        activarMira();
    }

    private static Image cargarMira(){
        return new Image(CeldaView.class.getResourceAsStream("/imagenes/mira.png"), 50, 50, true, true);
    }




}
