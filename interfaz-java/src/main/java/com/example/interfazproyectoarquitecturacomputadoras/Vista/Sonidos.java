package com.example.interfazproyectoarquitecturacomputadoras.Vista;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class Sonidos{
    private static final AudioClip AGUA=cargarEfecto("/Musica/Fallo.mp3");
    private static final AudioClip IMPACTO=cargarEfecto("/Musica/acierto2.mp3");
    private static MediaPlayer musica;

    public static void reproducirAgua(){
        AGUA.play();
    }

    public static void reproducirImpacto(){
        IMPACTO.play();
    }

    public static void iniciarMusica(){
        Media media=new Media(Sonidos.class.getResource("/Musica/CastleFunk.mp3").toString());
        musica=new MediaPlayer(media);
        musica.setCycleCount(MediaPlayer.INDEFINITE);
        musica.setVolume(0.4);
        musica.play();
    }

    //Silencia o reactiva la musica, regresa true si quedo silenciada
    public static boolean alternarMusica(){
        if (musica==null){
            return false;
        }
        musica.setMute(!musica.isMute());
        return musica.isMute();
    }

    private static AudioClip cargarEfecto(String ruta){
        return new AudioClip(Sonidos.class.getResource(ruta).toString());
    }
}