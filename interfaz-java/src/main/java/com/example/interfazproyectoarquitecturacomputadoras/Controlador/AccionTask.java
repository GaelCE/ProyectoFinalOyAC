package com.example.interfazproyectoarquitecturacomputadoras.Controlador;

import java.io.IOException;

import com.example.interfazproyectoarquitecturacomputadoras.Modelo.Comunicacion.AccionMasm;
import com.example.interfazproyectoarquitecturacomputadoras.Modelo.Comunicacion.ComunicacionMasm;
import javafx.concurrent.Task;

//Esta clase sirve para crear uan tarea donde se realiza la accion para que no se congele la ventana
// por ejemplo cuando se quiere pasar lo de una casilla al pulsar se crea una tarea con la accion de
// DISPARAR y se envian sus coordenadas
public final class AccionTask extends Task<String> {
    private final ComunicacionMasm masm;
    private final String mensaje;

    // int... parametros permite pasar cero o más enteros según la acciom
    // Por ejemplo, en "DISPARAR 3 5", el 3 indica la fila y el 5 la columna
    public AccionTask(ComunicacionMasm masm, AccionMasm accion, int... parametros) {
        this.masm = masm;

        StringBuilder linea = new StringBuilder(accion.codigo());
        for (int parametro : parametros) {
            linea.append(' ').append(parametro);
        }
        mensaje = linea.toString();
    }

    @Override
    protected String call() throws IOException {
        return masm.enviarYRecibir(mensaje);
    }
}