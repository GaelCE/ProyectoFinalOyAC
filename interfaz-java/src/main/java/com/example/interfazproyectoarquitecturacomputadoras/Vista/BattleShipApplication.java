package com.example.interfazproyectoarquitecturacomputadoras.Vista;

import java.io.IOException;

import com.example.interfazproyectoarquitecturacomputadoras.Controlador.AccionTask;
import com.example.interfazproyectoarquitecturacomputadoras.Modelo.Comunicacion.AccionMasm;
import com.example.interfazproyectoarquitecturacomputadoras.Modelo.Comunicacion.ComunicacionMasm;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class BattleShipApplication extends Application {
    private ComunicacionMasm masm;

    @Override
    public void start(Stage ventana) throws IOException {
        masm = new ComunicacionMasm();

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

        ventana.setScene(new Scene(new VBox(10, boton, respuesta), 240, 100));
        ventana.show();

    }
}