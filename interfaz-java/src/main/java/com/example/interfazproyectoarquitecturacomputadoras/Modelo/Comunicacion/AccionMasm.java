package com.example.interfazproyectoarquitecturacomputadoras.Modelo.Comunicacion;

//Este enum sirve para definir las acciones que se envian al programa de ensamblador
//donde por ejemplo se puede utilizar Disparar y asi tener el protocolo de comunicacion
public enum AccionMasm {
    PING("PING"),
    ESTADO("ESTADO"),
    INICIAR("INICIAR"),
    COLOCAR_BARCO("COLOCAR_BARCO"),
    CONFIRMAR_FLOTA("CONFIRMAR_FLOTA"),
    DISPARAR("DISPARAR"),
    REINICIAR("REINICIAR");

    private final String codigo;

    AccionMasm(String codigo) {
        this.codigo = codigo;
    }

    public String codigo() {
        return codigo;
    }
}
