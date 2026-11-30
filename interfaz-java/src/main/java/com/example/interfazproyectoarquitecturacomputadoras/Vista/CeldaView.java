package com.example.interfazproyectoarquitecturacomputadoras.Vista;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class CeldaView extends Button{
    public static final int TAMANO_CELDA=50;
    private static final Image IMAGEN_MIRA=cargarImagen("/imagenes/mira.png");
    private static final Image IMAGEN_IMPACTO=cargarImagen("/imagenes/impacto.png");
    private static final Image IMAGEN_FALLO=cargarImagen("/imagenes/fallo.png");
    private final ImageView marca=new ImageView();
    private final ImageView disparo=new ImageView();
    private final ImageView mira=new ImageView();
    private final ImageView previa=new ImageView();
    private boolean disparada;
    private boolean tieneBarco;

    public CeldaView(int fila,int columna){
        configurarBoton(fila,columna);
        configurarCapas();
    }

    private void configurarBoton(int fila,int columna){
        setAccessibleText(""+(char)('A'+fila)+(columna+1));
        getStyleClass().add("celda-tablero");

        setPadding(Insets.EMPTY);
        setMinSize(TAMANO_CELDA,TAMANO_CELDA);
        setPrefSize(TAMANO_CELDA,TAMANO_CELDA);
        setMaxSize(TAMANO_CELDA,TAMANO_CELDA);

        setMouseTransparent(true);
        setFocusTraversable(false);
    }

    //Capas de abajo hacia arriba: nave, disparo y mira
    private void configurarCapas(){
        ajustarImagen(marca);
        ajustarImagen(previa);
        ajustarImagen(disparo);
        ajustarImagen(mira);
        previa.setOpacity(0.5);
        mira.setVisible(false);

        StackPane capas=new StackPane(marca,previa,disparo,mira);
        capas.setMouseTransparent(true);
        setGraphic(capas);
    }

    private void ajustarImagen(ImageView imagen){
        imagen.setFitWidth(TAMANO_CELDA);
        imagen.setFitHeight(TAMANO_CELDA);
        imagen.setPreserveRatio(true);
    }

    public void mostrarMarca(Image imagen){
        marca.setImage(imagen);
    }

    public void mostrarBarco(Image imagen,boolean vertical){
        tieneBarco=true;
        marca.setImage(imagen);
        if (vertical){
            marca.setRotate(90);
        } else {
            marca.setRotate(0);
        }
        getStyleClass().add("celda-barco");
    }

    public boolean tieneBarco(){
        return tieneBarco;
    }

    public boolean estaDisparada(){
        return disparada;
    }

    private void activarMira(){
        mira.setImage(IMAGEN_MIRA);
        setOnMouseEntered(e->mira.setVisible(true));
        setOnMouseExited(e->mira.setVisible(false));
    }

    public void activarAcciones(){
        setMouseTransparent(false);
        setFocusTraversable(true);
        getStyleClass().add("celda-activa");
        activarMira();
    }

    public void desactivarAcciones(){
        setMouseTransparent(true);
        setFocusTraversable(false);
        getStyleClass().remove("celda-activa");
        mira.setVisible(false);
        setOnMouseEntered(null);
        setOnMouseExited(null);
    }

    //El disparo va en su propia capa para no tapar la imagen de la nave
    public void mostrarDisparo(boolean impacto){
        disparada=true;
        if (impacto){
            disparo.setImage(IMAGEN_IMPACTO);
        } else {
            disparo.setImage(IMAGEN_FALLO);
        }
        desactivarAcciones();
    }

    public void mostrarPrevia(Image imagen,boolean vertical,boolean valida){
        previa.setImage(imagen);
        if (vertical){
            previa.setRotate(90);
        } else {
            previa.setRotate(0);
        }
        if (valida){
            getStyleClass().add("celda-previa");
        } else {
            getStyleClass().add("celda-previa-invalida");
        }
    }

    public void quitarPrevia(){
        previa.setImage(null);
        getStyleClass().removeAll("celda-previa","celda-previa-invalida");
    }

    private static Image cargarImagen(String ruta){
        return new Image(CeldaView.class.getResourceAsStream(ruta),TAMANO_CELDA*1.3,TAMANO_CELDA*1.3,true,true);
    }
}