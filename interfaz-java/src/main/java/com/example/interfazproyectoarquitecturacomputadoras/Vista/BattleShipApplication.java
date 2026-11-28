package com.example.interfazproyectoarquitecturacomputadoras.Vista;

import java.io.IOException;

import com.example.interfazproyectoarquitecturacomputadoras.Controlador.AccionTask;
import com.example.interfazproyectoarquitecturacomputadoras.Modelo.Comunicacion.AccionMasm;
import com.example.interfazproyectoarquitecturacomputadoras.Modelo.Comunicacion.ComunicacionMasm;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class BattleShipApplication extends Application {
    private ComunicacionMasm masm;

    @Override
    public void start(Stage stage) throws IOException {
        masm = new ComunicacionMasm();
        BorderPane contenedorPrincipal = new BorderPane();

        Button boton = new Button("Enviar DISPARAR");
        Label respuesta = new Label();
        boton.setOnAction(evento -> {
            boton.setDisable(true);
            AccionTask tarea = new AccionTask(masm, AccionMasm.DISPARAR);

            tarea.setOnSucceeded(e -> {
                respuesta.setText(tarea.getValue());
                boton.setDisable(false);
            });

            tarea.setOnFailed(e -> {
                respuesta.setText("Error de comunicación.");
                boton.setDisable(false);
            });

            Thread hilo = new Thread(tarea);
            hilo.setDaemon(true);
            hilo.start();
        });
        contenedorPrincipal.setLeft(new VBox(10, boton, respuesta));
        contenedorPrincipal.getStyleClass().add("fondo-principal");
        Scene scene = new Scene(contenedorPrincipal);
        scene.getStylesheets().add(getClass().getResource("/tablero.css").toString());
        stage.setScene(scene);
        stage.show();
        stage.setMaximized(true);

        TableroView flota = new TableroView();
        TableroView rival = new TableroView();
        rival.activarMiras();
        PanelTablero panelFlota = new PanelTablero("Tu flota", flota);
        PanelTablero panelRival = new PanelTablero("Sector rival", rival);

        HBox tableros = new HBox(24, panelFlota, panelRival);
        tableros.setAlignment(Pos.CENTER);
        tableros.setFillHeight(false);
        contenedorPrincipal.setCenter(tableros);

        //Pruebas de mostrar nave
        for (int pieza = 0; pieza < 5; pieza++) {
            String ruta = "/imagenes/naves/portaAvion" + (pieza + 1) + ".png";
            Image imagen = new Image(BattleShipApplication.class.getResourceAsStream(ruta));

            flota.getCelda(1, 1 + pieza).mostrarMarca(imagen);
        }

        //Pruebas de impactos
        rival.getCelda(3, 5).mostrarDisparo(false);
        rival.getCelda(3, 2).mostrarDisparo(true);

        for (int fila = 0; fila < TableroView.TAMANO; fila++) {
            for (int columna = 0; columna < TableroView.TAMANO; columna++) {
                int filaPulsada = fila;
                int columnaPulsada = columna;
            }
        }

    }
}