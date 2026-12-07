package pacotiya.controlador;

import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.scene.Parent;
import javafx.scene.input.KeyCode;
import javafx.util.Duration;
import pacotiya.excepciones.NivelInvalidoException;
import pacotiya.excepciones.PartidaException;
import pacotiya.modelo.Direccion;
import pacotiya.modelo.Juego;
import pacotiya.persistencia.GestorPartida;
import pacotiya.vista.Navegador;
import pacotiya.vista.PantallaJuego;
import pacotiya.vista.Sonidos;

public class ControladorJuego {

    private static final Duration INTERVALO = Duration.millis(140);

    private final Juego juego;
    private final Navegador navegador;
    private final GestorPartida gestorPartida;
    private final Sonidos sonidos;
    private final PantallaJuego vista;
    private final Timeline bucle;
    private final PauseTransition esperaFinal = new PauseTransition(Duration.seconds(1.5));

    public ControladorJuego(Juego juego, Navegador navegador, GestorPartida gestorPartida, Sonidos sonidos) {
        this.juego = juego;
        this.navegador = navegador;
        this.gestorPartida = gestorPartida;
        this.sonidos = sonidos;
        this.vista = new PantallaJuego(juego);
        this.bucle = new Timeline(new KeyFrame(INTERVALO, evento -> avanzar()));
        bucle.setCycleCount(Timeline.INDEFINITE);
    }

    public void iniciar() {
        vista.dibujar();
        bucle.play();
    }

    private void avanzar() {
        try {
            juego.actualizar();
        } catch (NivelInvalidoException e) {
            bucle.stop();
            navegador.mostrarMenu("No se pudo cargar el siguiente nivel: " + e.getMessage());
            return;
        }
        sonidos.reproducir(juego.tomarEventos());
        vista.dibujar();
        if (juego.estaTerminado()) {
            terminar();
        }
    }

    private void terminar() {
        bucle.stop();
        esperaFinal.setOnFinished(evento -> navegador.mostrarFin(juego));
        esperaFinal.play();
    }

    public void procesarTecla(KeyCode tecla) {
        switch (tecla) {
            case W, UP -> juego.cambiarDireccion(Direccion.ARRIBA);
            case S, DOWN -> juego.cambiarDireccion(Direccion.ABAJO);
            case A, LEFT -> juego.cambiarDireccion(Direccion.IZQUIERDA);
            case D, RIGHT -> juego.cambiarDireccion(Direccion.DERECHA);
            case P -> juego.alternarPausa();
            case G -> guardarPartida();
            case M -> alternarSonido();
            case ESCAPE -> salirAlMenu();
            default -> { }
        }
    }

    private void guardarPartida() {
        if (juego.estaTerminado()) {
            return;
        }
        juego.setPausado(true);
        try {
            gestorPartida.guardar(juego);
            vista.mostrarAviso("Partida guardada. Presiona P para seguir jugando");
        } catch (PartidaException e) {
            vista.mostrarAviso(e.getMessage());
        }
        vista.dibujar();
    }

    private void alternarSonido() {
        boolean silenciado = sonidos.alternarSilencio();
        vista.mostrarAviso(silenciado ? "Sonido apagado" : "Sonido encendido");
    }

    private void salirAlMenu() {
        bucle.stop();
        esperaFinal.stop();
        navegador.mostrarMenu(null);
    }

    public Parent getVista() {
        return vista.getRaiz();
    }
}
