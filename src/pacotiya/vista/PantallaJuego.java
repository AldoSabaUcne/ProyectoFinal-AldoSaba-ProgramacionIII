package pacotiya.vista;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import pacotiya.modelo.Juego;
import pacotiya.modelo.Laberinto;

public class PantallaJuego {

    private static final int DURACION_AVISO = 15;

    private final Juego juego;
    private final Renderizador renderizador = new Renderizador();
    private final BorderPane raiz = new BorderPane();
    private final Canvas lienzo;
    private final Label puntaje = Estilos.texto("", 18, Estilos.AMARILLO);
    private final Label vidas = Estilos.texto("", 18, Estilos.ROJO);
    private final Label nivel = Estilos.texto("", 18, Estilos.VERDE);
    private final Label aviso = Estilos.texto("WASD o flechas: mover   P: pausa   G: guardar   M: sonido   Esc: menu", 12, Estilos.GRIS);
    private int ticksAviso;

    public PantallaJuego(Juego juego) {
        this.juego = juego;
        Laberinto laberinto = juego.getNivel().getLaberinto();
        lienzo = new Canvas(laberinto.getColumnas() * Renderizador.TAM, laberinto.getFilas() * Renderizador.TAM);
        raiz.setStyle(Estilos.FONDO);
        raiz.setTop(crearMarcador());
        raiz.setCenter(lienzo);
        raiz.setBottom(aviso);
        BorderPane.setAlignment(aviso, Pos.CENTER);
        BorderPane.setMargin(aviso, new Insets(6));
    }

    private HBox crearMarcador() {
        Region espacio1 = new Region();
        Region espacio2 = new Region();
        HBox.setHgrow(espacio1, Priority.ALWAYS);
        HBox.setHgrow(espacio2, Priority.ALWAYS);
        HBox marcador = new HBox(puntaje, espacio1, nivel, espacio2, vidas);
        marcador.setPadding(new Insets(8, 14, 8, 14));
        marcador.setAlignment(Pos.CENTER);
        return marcador;
    }

    public void dibujar() {
        puntaje.setText("Puntaje: " + juego.getPuntaje());
        nivel.setText("Nivel " + juego.getNumeroNivel() + "/" + juego.getTotalNiveles());
        vidas.setText("Vidas: " + juego.getVidas());
        ajustarTamano();
        renderizador.dibujar(lienzo.getGraphicsContext2D(), juego);
        actualizarAviso();
    }

    private void ajustarTamano() {
        Laberinto laberinto = juego.getNivel().getLaberinto();
        double ancho = laberinto.getColumnas() * Renderizador.TAM;
        double alto = laberinto.getFilas() * Renderizador.TAM;
        if (lienzo.getWidth() == ancho && lienzo.getHeight() == alto) {
            return;
        }
        lienzo.setWidth(ancho);
        lienzo.setHeight(alto);
        if (raiz.getScene() != null) {
            raiz.getScene().getWindow().sizeToScene();
        }
    }

    public void mostrarAviso(String texto) {
        aviso.setText(texto);
        aviso.setStyle("-fx-text-fill: " + Estilos.AMARILLO + ";");
        ticksAviso = DURACION_AVISO;
    }

    private void actualizarAviso() {
        if (ticksAviso > 0 && --ticksAviso == 0) {
            aviso.setText("WASD o flechas: mover   P: pausa   G: guardar   M: sonido   Esc: menu");
            aviso.setStyle("-fx-text-fill: " + Estilos.GRIS + ";");
        }
    }

    public Parent getRaiz() {
        return raiz;
    }
}
