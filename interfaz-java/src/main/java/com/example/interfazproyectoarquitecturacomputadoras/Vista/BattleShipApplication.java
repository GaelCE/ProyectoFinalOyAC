package com.example.interfazproyectoarquitecturacomputadoras.Vista;

import java.io.IOException;
import java.io.InputStream;

import com.example.interfazproyectoarquitecturacomputadoras.Controlador.AccionTask;
import com.example.interfazproyectoarquitecturacomputadoras.Modelo.Comunicacion.AccionMasm;
import com.example.interfazproyectoarquitecturacomputadoras.Modelo.Comunicacion.ComunicacionMasm;
import com.example.interfazproyectoarquitecturacomputadoras.Modelo.EstadoJuego;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class BattleShipApplication extends Application{
    private static final int TAMANO_ICONO=28;
    private static final String[] NOMBRES_NAVES={"Portaaviones","Acorazado","Crucero","Submarino","Destructor"};
    private static final int[] TAMANOS_NAVES={5,4,3,3,2};
    private static final String[] RUTAS_NAVES={"/imagenes/naves/portaAvion","/imagenes/naves/acorazado","/imagenes/naves/crucero","/imagenes/naves/submarino","/imagenes/naves/destructor"};
    private ComunicacionMasm masm;
    private BorderPane contenedorPrincipal;
    private EstadoJuego estado;
    private Label lbMensaje;
    private boolean horizontal=true;
    private boolean esperandoRespuesta;
    private TableroView flota1;
    private TableroView ataques1;
    private TableroView flota2;
    private TableroView ataques2;
    private int ganador;
    private int naveActual;
    private EstadoJuego estadoPendiente;
    private String tituloTransicion;
    private String detalleTransicion;

    @Override
    public void start(Stage stage) throws IOException{
        masm=new ComunicacionMasm();
        contenedorPrincipal=new BorderPane();
        contenedorPrincipal.getStyleClass().add("fondo-principal");

        //Simula los estados mientras no esta lo de ensamblador
        lbMensaje=new Label();
        Button btnSiguiente=new Button("Siguiente estado");
        btnSiguiente.setOnAction(e->simularSiguiente());
        contenedorPrincipal.setLeft(new VBox(10,btnSiguiente,lbMensaje));

        Button btnMusica=new Button("Musica: si");
        btnMusica.getStyleClass().addAll("boton-menu","boton-musica");
        btnMusica.setOnAction(e->{
            if (Sonidos.alternarMusica()){
                btnMusica.setText("Musica: no");
            } else {
                btnMusica.setText("Musica: si");
            }
        });
        HBox barraSuperior=new HBox(btnMusica);
        barraSuperior.setAlignment(Pos.TOP_RIGHT);
        barraSuperior.setPadding(new Insets(16));
        contenedorPrincipal.setTop(barraSuperior);

        Scene scene=new Scene(contenedorPrincipal);
        scene.getStylesheets().add(getClass().getResource("/tablero.css").toString());
        stage.setScene(scene);
        stage.show();
        stage.setMaximized(true);

        cambiarEstado(EstadoJuego.MENU);
        Sonidos.iniciarMusica();
    }

    private void cambiarEstado(EstadoJuego nuevoEstado){
        estado=nuevoEstado;
        lbMensaje.setText(estado.toString());
        switch (estado){
            case MENU:
                nuevaPartida();
                contenedorPrincipal.setCenter(crearMenu());
                break;
            case COLOCAR_J1:
            case COLOCAR_J2:
                contenedorPrincipal.setCenter(crearSeleccion());
                break;
            case TURNO_J1:
            case TURNO_J2:
                contenedorPrincipal.setCenter(crearJuego());
                break;
            case FIN:
                contenedorPrincipal.setCenter(crearFin());
                break;
            case TRANSICION:
                contenedorPrincipal.setCenter(crearTransicion());
                break;
        }
    }

    private void simularSiguiente(){
        if (estado==EstadoJuego.TRANSICION){
            cambiarEstado(estadoPendiente);
        } else {
            cambiarEstado(estado.siguiente());
        }
    }

    private void nuevaPartida(){
        flota1=new TableroView();
        ataques1=new TableroView();
        flota2=new TableroView();
        ataques2=new TableroView();
        ataques1.activarMiras();
        ataques2.activarMiras();
    }

    private VBox crearMenu(){
        ImageView imgTitulo=new ImageView(new Image(getClass().getResourceAsStream("/imagenes/Menu.png")));
        imgTitulo.setFitWidth(600);
        imgTitulo.setPreserveRatio(true);
        Label lbSubtitulo=new Label("Jugador vs jugador");
        lbSubtitulo.getStyleClass().add("subtitulo-juego");

        Button btnJugar=new Button("Jugar");
        btnJugar.getStyleClass().addAll("boton-menu","boton-principal");
        //Cuando este lo de ensamblador aqui se manda INICIAR y se pide el ESTADO
        btnJugar.setOnAction(e->{iniciarDesdeMenu(btnJugar);});

        Button btnSalir=new Button("Salir");
        btnSalir.getStyleClass().add("boton-menu");
        btnSalir.setOnAction(e->Platform.exit());

        VBox botones=new VBox(14,btnJugar,btnSalir);
        botones.setAlignment(Pos.CENTER);
        VBox panel=new VBox(10,imgTitulo,lbSubtitulo,botones);
        panel.setAlignment(Pos.CENTER);
        VBox.setMargin(botones,new Insets(40,0,0,0));
        return panel;
    }

    private void iniciarDesdeMenu(Button btnJugar) {
        btnJugar.setDisable(true);
        AccionTask tarea = new AccionTask(masm, AccionMasm.INICIAR);
        tarea.setOnSucceeded(e -> {
            if("OK".equals(tarea.getValue())) consultarEstadoInicial();
        });
        ejecutarTarea(tarea);
    }

    private void consultarEstadoInicial() {
        AccionTask tarea = new AccionTask(masm, AccionMasm.ESTADO);
        tarea.setOnSucceeded(e -> {
            String respuesta = tarea.getValue();
            if ("1".equals(respuesta)) cambiarEstado(EstadoJuego.desdeCodigo(1));
        });
        ejecutarTarea(tarea);
    }

    private void ejecutarTarea(AccionTask tarea){
        tarea.setOnFailed(e->{
            esperandoRespuesta=false;
            tarea.getException().printStackTrace();
        });
        Thread hilo=new Thread(tarea);
        hilo.setDaemon(true);
        hilo.start();
    }


    private VBox crearSeleccion(){
        naveActual=0;
        TableroView flota=getFlota();
        flota.activarMiras();

        Label lbTitulo=new Label("Jugador "+getJugador()+": coloca tu flota");
        lbTitulo.getStyleClass().add("titulo-panel-tablero");
        Label lbInstrucciones=new Label();
        lbInstrucciones.getStyleClass().add("subtitulo-juego");
        mostrarNaveActual(lbInstrucciones);

        Button btnConfirmar=new Button("Confirmar flota");
        btnConfirmar.getStyleClass().addAll("boton-menu","boton-principal");
        btnConfirmar.setDisable(true);
        btnConfirmar.setOnAction(e->confirmarFlota());

        Button btnGirar=new Button("Orientacion: "+textoOrientacion());
        btnGirar.getStyleClass().add("boton-menu");
        btnGirar.setOnAction(e->girar(btnGirar));

        for (int fila=0;fila<TableroView.TAMANO;fila++){
            for (int col=0;col<TableroView.TAMANO;col++){
                int filaPulsada=fila;
                int colPulsada=col;
                CeldaView celda=flota.getCelda(fila,col);
                celda.setOnAction(e->colocarNave(flota,lbInstrucciones,btnConfirmar,filaPulsada,colPulsada));
                celda.setOnMouseEntered(e->mostrarPrevia(flota,filaPulsada,colPulsada));
                celda.setOnMouseExited(e->quitarPrevia(flota));
                celda.setOnMouseClicked(e->{
                    if (e.getButton()==MouseButton.SECONDARY){
                        girar(btnGirar);
                        mostrarPrevia(flota,filaPulsada,colPulsada);
                    }
                });
            }
        }

        HBox botones=new HBox(14,btnGirar,btnConfirmar);
        botones.setAlignment(Pos.CENTER);
        VBox panel=new VBox(16,lbTitulo,lbInstrucciones,new PanelTablero("Tu flota",flota),botones);
        panel.setAlignment(Pos.CENTER);
        return panel;
    }

    private void mostrarNaveActual(Label lbInstrucciones){
        lbInstrucciones.setText("Coloca: "+NOMBRES_NAVES[naveActual]+" ("+TAMANOS_NAVES[naveActual]+" casillas) - clic derecho para girar");
    }

    private void girar(Button btnGirar){
        horizontal=!horizontal;
        btnGirar.setText("Orientacion: "+textoOrientacion());
    }

    private void colocarNave(TableroView flota, Label lbInstrucciones, Button btnConfirmar, int fila, int col) {
        if (esperandoRespuesta || naveActual >= NOMBRES_NAVES.length) return;

        esperandoRespuesta = true;
        boolean horizontalEnviada = horizontal;
        int orientacion = horizontalEnviada ? 0 : 1;

        AccionTask tarea = new AccionTask(masm, AccionMasm.COLOCAR_BARCO, fila, col, orientacion);

        tarea.setOnSucceeded(e -> {
            esperandoRespuesta = false;
            if (!"OK".equals(tarea.getValue())) {
                lbInstrucciones.setText("No se pudo colocar en " + textoCasilla(fila, col)
                        + ". Intenta en otra casilla.");
                return;
            }

            dibujarNave(flota, fila, col, horizontalEnviada);
            quitarPrevia(flota);
            naveActual++;

            if (naveActual == NOMBRES_NAVES.length) {
                lbInstrucciones.setText("Flota completa, confirma para continuar.");
                flota.desactivarMiras();
                btnConfirmar.setDisable(false);
            } else mostrarNaveActual(lbInstrucciones);

        });

        ejecutarTarea(tarea);
    }


    private void dibujarNave(TableroView flota,int fila,int col,boolean horizontalEnviada){
        for (int pieza=0;pieza<TAMANOS_NAVES[naveActual];pieza++){
            Image imagen=cargarPieza(naveActual,pieza);
            if (horizontalEnviada){
                flota.getCelda(fila,col+pieza).mostrarBarco(imagen,false);
            } else {
                flota.getCelda(fila+pieza,col).mostrarBarco(imagen,true);
            }
        }
    }

    private void mostrarPrevia(TableroView flota,int fila,int col){
        quitarPrevia(flota);
        if (naveActual>=TAMANOS_NAVES.length){
            return;
        }
        boolean valida=cabeNave(flota,fila,col);
        for (int pieza=0;pieza<TAMANOS_NAVES[naveActual];pieza++){
            int f=fila;
            int c=col;
            if (horizontal){
                c=col+pieza;
            } else {
                f=fila+pieza;
            }
            if (f<TableroView.TAMANO&&c<TableroView.TAMANO){
                flota.getCelda(f,c).mostrarPrevia(cargarPieza(naveActual,pieza),!horizontal,valida);
            }
        }
    }

    private void quitarPrevia(TableroView flota){
        for (int fila=0;fila<TableroView.TAMANO;fila++){
            for (int col=0;col<TableroView.TAMANO;col++){
                flota.getCelda(fila,col).quitarPrevia();
            }
        }
    }

    //Solo para pintar la vista previa, la validacion real la hace ensamblador
    private boolean cabeNave(TableroView flota,int fila,int col){
        for (int pieza=0;pieza<TAMANOS_NAVES[naveActual];pieza++){
            int f=fila;
            int c=col;
            if (horizontal){
                c=col+pieza;
            } else {
                f=fila+pieza;
            }
            if (f>=TableroView.TAMANO||c>=TableroView.TAMANO){
                return false;
            }
            if (flota.getCelda(f,c).tieneBarco()){
                return false;
            }
        }
        return true;
    }

    //Imagenes de las naves
    private Image cargarPieza(int nave,int pieza){
        InputStream archivo=getClass().getResourceAsStream(RUTAS_NAVES[nave]+(pieza+1)+".png");
        if (archivo==null){
            return null;
        }
        return new Image(archivo);
    }

    private void confirmarFlota() {
        if (esperandoRespuesta) return;
        esperandoRespuesta = true;
        AccionTask tarea = new AccionTask(masm, AccionMasm.CONFIRMAR_FLOTA);
        tarea.setOnSucceeded(e -> {
            if ("OK".equals(tarea.getValue())) {
                consultarEstadoTrasConfirmar();
            }
        });
        ejecutarTarea(tarea);
    }

    private void consultarEstadoTrasConfirmar() {
        AccionTask tarea = new AccionTask(masm, AccionMasm.ESTADO);
        tarea.setOnSucceeded(e -> {
            esperandoRespuesta = false;
            switch (tarea.getValue()) {
                case "2" -> irATransicion(EstadoJuego.COLOCAR_J2, "Colocación del jugador 2", "Pásale la computadora al jugador 2."
                );
                case "3" -> irATransicion(EstadoJuego.TURNO_J1, "Comienza la batalla", "Pásale la computadora al jugador 1.");
            }
        });
        ejecutarTarea(tarea);
    }

    private VBox crearJuego(){
        TableroView flota=getFlota();
        TableroView ataques=getAtaques();
        flota.desactivarMiras();

        Label lbTurno=new Label("Turno del jugador "+getJugador());
        lbTurno.getStyleClass().add("subtitulo-juego");

        HBox tableros=new HBox(24,new PanelTablero("Tu flota",flota),new PanelTablero("Sector rival",ataques));
        tableros.setAlignment(Pos.CENTER);
        tableros.setFillHeight(false);

        Label lbAviso=new Label("Selecciona una casilla del sector rival");
        lbAviso.getStyleClass().add("barra-estado");
        for (int fila=0;fila<TableroView.TAMANO;fila++){
            for (int col=0;col<TableroView.TAMANO;col++){
                int filaPulsada=fila;
                int colPulsada=col;
                ataques.getCelda(fila,col).setOnAction(e->disparar(lbAviso,filaPulsada,colPulsada));
            }
        }

        Label lbImpacto=new Label("Impacto",crearIcono("/imagenes/impacto.png"));
        lbImpacto.getStyleClass().add("encabezado-tablero");
        Label lbFallo=new Label("Disparo fallido",crearIcono("/imagenes/fallo.png"));
        lbFallo.getStyleClass().add("encabezado-tablero");

        HBox inferior=new HBox(30,lbImpacto,lbFallo,lbAviso);
        inferior.setAlignment(Pos.CENTER);
        VBox panel=new VBox(20,lbTurno,tableros,inferior);
        panel.setAlignment(Pos.CENTER);
        return panel;
    }

    private VBox crearFin(){
        Label lbTitulo=new Label("Fin de la partida");
        lbTitulo.getStyleClass().add("titulo-juego");
        //Cuando este lo de ensamblador aqui se pone el jugador que gano
        Label lbGanador=new Label("Ganador: jugador "+ganador);
        lbGanador.getStyleClass().add("subtitulo-juego");

        Button btnMenu=new Button("Volver al menu");
        btnMenu.getStyleClass().addAll("boton-menu","boton-principal");
        //Cuando este lo de ensamblador aqui se manda REINICIAR y se pide el ESTADO
        btnMenu.setOnAction(e->reiniciarPartida(btnMenu));

        Button btnSalir=new Button("Salir");
        btnSalir.getStyleClass().add("boton-menu");
        btnSalir.setOnAction(e->Platform.exit());

        VBox botones=new VBox(14,btnMenu,btnSalir);
        botones.setAlignment(Pos.CENTER);
        VBox panel=new VBox(10,lbTitulo,lbGanador,botones);
        panel.setAlignment(Pos.CENTER);
        VBox.setMargin(botones,new Insets(40,0,0,0));
        return panel;
    }

    private void irATransicion(EstadoJuego siguienteEstado,String titulo,String detalle){
        estadoPendiente=siguienteEstado;
        tituloTransicion=titulo;
        detalleTransicion=detalle;
        cambiarEstado(EstadoJuego.TRANSICION);
    }

    private VBox crearTransicion(){
        Label lbTitulo=new Label(tituloTransicion);
        lbTitulo.getStyleClass().add("titulo-panel-tablero");
        Label lbDetalle=new Label(detalleTransicion);
        lbDetalle.getStyleClass().add("subtitulo-juego");

        Button btnContinuar=new Button("Continuar");
        btnContinuar.getStyleClass().addAll("boton-menu","boton-principal");
        btnContinuar.setOnAction(e->cambiarEstado(estadoPendiente));

        VBox caja=new VBox(20,lbTitulo,lbDetalle,btnContinuar);
        caja.setAlignment(Pos.CENTER);
        caja.getStyleClass().add("panel-tablero");
        caja.setMaxSize(800,320);
        return caja;
    }

    private ImageView crearIcono(String ruta){
        ImageView icono=new ImageView(new Image(getClass().getResourceAsStream(ruta)));
        icono.setFitWidth(TAMANO_ICONO);
        icono.setFitHeight(TAMANO_ICONO);
        icono.setPreserveRatio(true);
        return icono;
    }

    private void disparar(Label lbAviso, int fila, int col) {
        if (esperandoRespuesta) return;
        esperandoRespuesta = true;
        String casilla = textoCasilla(fila, col);
        lbAviso.setText("Disparando a " + casilla + "...");
        TableroView ataques = getAtaques();
        TableroView flotaRival = getFlotaRival();
        AccionTask tarea = new AccionTask(masm, AccionMasm.DISPARAR, fila, col);

        tarea.setOnSucceeded(e -> {
            switch (tarea.getValue()) {
                case "TOCADO" -> {
                    Sonidos.reproducirImpacto();
                    ataques.getCelda(fila, col).mostrarDisparo(true);
                    flotaRival.getCelda(fila, col).mostrarDisparo(true);
                    consultarEstadoTrasImpacto(lbAviso, casilla);
                }
                case "AGUA" -> {
                    Sonidos.reproducirAgua();
                    ataques.getCelda(fila, col).mostrarDisparo(false);
                    flotaRival.getCelda(fila, col).mostrarDisparo(false);
                    lbAviso.setText("Agua en " + casilla + ". Consultando el turno...");
                    consultarTurnoTrasFallo(lbAviso, casilla);
                }
                default -> {
                    lbAviso.setText("MASM rechazó el disparo: " + tarea.getValue());
                    esperandoRespuesta = false;
                }
            }
        });

        ejecutarTarea(tarea);
    }

    private void consultarTurnoTrasFallo(Label lbAviso, String casilla) {
        AccionTask tarea = new AccionTask(masm, AccionMasm.ESTADO);
        tarea.setOnSucceeded(e -> {
            String respuesta = tarea.getValue();
            EstadoJuego siguienteTurno = null;
            int jugador = 1;
            switch (respuesta) {
                case "3" -> {
                    siguienteTurno = EstadoJuego.TURNO_J1;
                    jugador = 1;
                }
                case "4" -> {
                    siguienteTurno = EstadoJuego.TURNO_J2;
                    jugador = 2;
                }
            }

            PauseTransition pausa = new PauseTransition(Duration.seconds(1));
            int finalJugador = jugador;
            EstadoJuego finalSiguienteTurno = siguienteTurno;
            pausa.setOnFinished(evento -> {
                esperandoRespuesta = false;
                irATransicion(finalSiguienteTurno, "Turno del jugador " + finalJugador, "Agua en " + casilla + ". Pásale la computadora al jugador " + finalJugador + ".");
            });

            pausa.play();
        });

        ejecutarTarea(tarea);
    }

    private void consultarEstadoTrasImpacto(Label lbAviso,String casilla){
        int jugador=getJugador();
        AccionTask tarea=new AccionTask(masm,AccionMasm.ESTADO);
        tarea.setOnSucceeded(e->{
            esperandoRespuesta=false;
            if (tarea.getValue().equals("5")){
                ganador=jugador;
                cambiarEstado(EstadoJuego.FIN);
            } else {
                lbAviso.setText("Impacto en "+casilla+". Vuelve a disparar.");
            }
        });
        ejecutarTarea(tarea);
    }

    private void reiniciarPartida(Button btnMenu){
        btnMenu.setDisable(true);
        AccionTask tarea=new AccionTask(masm,AccionMasm.REINICIAR);
        tarea.setOnSucceeded(e->cambiarEstado(EstadoJuego.MENU));
        ejecutarTarea(tarea);
    }

    private boolean esJugador1(){
        return estado==EstadoJuego.COLOCAR_J1||estado==EstadoJuego.TURNO_J1;
    }

    private int getJugador(){
        if (esJugador1()){
            return 1;
        }
        return 2;
    }

    private TableroView getFlota(){
        if (esJugador1()){
            return flota1;
        }
        return flota2;
    }

    private TableroView getAtaques(){
        if (esJugador1()){
            return ataques1;
        }
        return ataques2;
    }

    private TableroView getFlotaRival(){
        if (esJugador1()){
            return flota2;
        }
        return flota1;
    }

    private int getJugadorRival(){
        if (esJugador1()){
            return 2;
        }
        return 1;
    }

    private EstadoJuego getTurnoRival(){
        if (esJugador1()){
            return EstadoJuego.TURNO_J2;
        }
        return EstadoJuego.TURNO_J1;
    }

    private String textoCasilla(int fila,int col){
        return ""+(char)('A'+fila)+(col+1);
    }

    private String textoOrientacion(){
        if (horizontal){
            return "horizontal";
        }
        return "vertical";
    }

    @Override
    public void stop(){
        masm.close();
    }
}