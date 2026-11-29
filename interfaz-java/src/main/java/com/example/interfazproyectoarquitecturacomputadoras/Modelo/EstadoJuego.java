package com.example.interfazproyectoarquitecturacomputadoras.Modelo;

public enum EstadoJuego{
    MENU(0),
    COLOCAR_J1(1),
    COLOCAR_J2(2),
    TURNO_J1(3),
    TURNO_J2(4),
    FIN(5),
    //Solo existe en la GUI, ensamblador nunca lo manda
    TRANSICION(6);

    private final int codigo;

    EstadoJuego(int codigo){
        this.codigo=codigo;
    }

    public int codigo(){
        return codigo;
    }

    //Convierte el numero que manda ensamblador al estado
    public static EstadoJuego desdeCodigo(int codigo){
        for (EstadoJuego estado:values()){
            if (estado.codigo==codigo){
                return estado;
            }
        }
        return MENU;
    }

    //Solo para simular mientras no esta lo de ensamblador
    public EstadoJuego siguiente(){
        if (codigo>=FIN.codigo){
            return MENU;
        }
        return desdeCodigo(codigo+1);
    }
}