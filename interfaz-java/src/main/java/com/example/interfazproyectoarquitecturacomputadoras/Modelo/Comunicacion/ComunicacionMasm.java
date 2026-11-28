package com.example.interfazproyectoarquitecturacomputadoras.Modelo.Comunicacion;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.EOFException;
import java.io.IOException;

import static java.nio.charset.StandardCharsets.US_ASCII;

    //Esta clase sirve para abrir el programa de ensamblador el exe,
    // se le envia un texto y el programa devuelve algo
public final class ComunicacionMasm implements AutoCloseable {
    private static final String RUTA_EXE = "bin/BattleShip.exe";

    private final Process proceso;
    private final BufferedWriter salida;
    private final BufferedReader entrada;

    public ComunicacionMasm() throws IOException {
        proceso = new ProcessBuilder(RUTA_EXE)
                .redirectError(ProcessBuilder.Redirect.INHERIT)
                .start();

        salida = proceso.outputWriter(US_ASCII);
        entrada = proceso.inputReader(US_ASCII);
    }

    public String enviarYRecibir(String mensaje) throws IOException {
        salida.write(mensaje + "\n");
        salida.flush();

        String respuesta = entrada.readLine();
        if (respuesta == null) {
            throw new EOFException("MASM terminó antes de responder.");
        }
        return respuesta;
    }

    @Override
    public void close() {
        proceso.destroy();
    }
}