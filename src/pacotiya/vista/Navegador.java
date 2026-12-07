package pacotiya.vista;

import java.nio.file.Path;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import pacotiya.controlador.ControladorJuego;
import pacotiya.excepciones.NivelInvalidoException;
import pacotiya.excepciones.PartidaException;
import pacotiya.modelo.Juego;
import pacotiya.persistencia.CargadorNivel;
import pacotiya.persistencia.GestorPartida;
import pacotiya.persistencia.GestorPuntajes;

public class Navegador {

    private final Stage ventana;
    private final CargadorNivel cargador = new CargadorNivel("niveles");
    private final GestorPuntajes puntajes = new GestorPuntajes(Path.of("datos", "puntajes.csv"));
    private final GestorPartida partidas = new GestorPartida(Path.of("datos", "partida.dat"));
    private final Sonidos sonidos = new Sonidos();

    public Navegador(Stage ventana) {
        this.ventana = ventana;
    }

    public void mostrarMenu(String aviso) {
        cambiarPantalla(new PantallaMenu(this, aviso).getRaiz());
    }

    public void nuevaPartida() {
        try {
            iniciarJuego(new Juego(cargador));
        } catch (NivelInvalidoException e) {
            mostrarMenu("No se pudo iniciar: " + e.getMessage());
        }
    }

    public void continuarPartida() {
        try {
            Juego juego = partidas.cargar();
            juego.setPausado(true);
            iniciarJuego(juego);
        } catch (PartidaException e) {
            mostrarMenu(e.getMessage());
        }
    }

    private void iniciarJuego(Juego juego) {
        ControladorJuego controlador = new ControladorJuego(juego, this, partidas, sonidos);
        Scene escena = cambiarPantalla(controlador.getVista());
        escena.setOnKeyPressed(evento -> controlador.procesarTecla(evento.getCode()));
        controlador.iniciar();
    }

    public void mostrarFin(Juego juego) {
        cambiarPantalla(new PantallaFin(this, juego, puntajes).getRaiz());
    }

    public void salir() {
        Platform.exit();
    }

    public boolean hayPartidaGuardada() {
        return partidas.existePartida();
    }

    public GestorPuntajes getPuntajes() {
        return puntajes;
    }

    private Scene cambiarPantalla(Parent raiz) {
        Scene escena = new Scene(raiz);
        ventana.setScene(escena);
        ventana.sizeToScene();
        ventana.centerOnScreen();
        return escena;
    }
}
