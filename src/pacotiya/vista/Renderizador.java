package pacotiya.vista;

import java.util.Map;
import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import pacotiya.modelo.Consumible;
import pacotiya.modelo.Direccion;
import pacotiya.modelo.Fantasma;
import pacotiya.modelo.Juego;
import pacotiya.modelo.Laberinto;
import pacotiya.modelo.PacMan;
import pacotiya.modelo.Posicion;

public class Renderizador {

    public static final int TAM = 30;

    private static final Color FONDO = Color.web("#05051a");
    private static final Color RELLENO_PARED = Color.web("#0c1446");
    private static final Color BORDE_PARED = Color.web("#4a69ff");
    private static final Color PUNTO = Color.web("#ffe0b3");
    private static final Color AMARILLO = Color.web("#ffd32a");
    private static final Color ASUSTADO = Color.web("#3742fa");

    public void dibujar(GraphicsContext g, Juego juego) {
        Laberinto laberinto = juego.getNivel().getLaberinto();
        g.setFill(FONDO);
        g.fillRect(0, 0, laberinto.getColumnas() * TAM, laberinto.getFilas() * TAM);
        dibujarParedes(g, laberinto);
        dibujarConsumibles(g, juego);
        dibujarPacman(g, juego.getPacman(), juego.getTick());
        for (Fantasma fantasma : juego.getNivel().getFantasmas()) {
            dibujarFantasma(g, fantasma, juego);
        }
        dibujarMensaje(g, juego, laberinto);
    }

    private void dibujarParedes(GraphicsContext g, Laberinto laberinto) {
        g.setLineWidth(2);
        for (int fila = 0; fila < laberinto.getFilas(); fila++) {
            for (int columna = 0; columna < laberinto.getColumnas(); columna++) {
                if (laberinto.esPared(fila, columna)) {
                    dibujarPared(g, laberinto, fila, columna);
                }
            }
        }
    }

    private void dibujarPared(GraphicsContext g, Laberinto laberinto, int fila, int columna) {
        double x = columna * TAM;
        double y = fila * TAM;
        g.setFill(RELLENO_PARED);
        g.fillRect(x, y, TAM, TAM);
        g.setStroke(BORDE_PARED);
        if (!esParedVecina(laberinto, fila - 1, columna)) {
            g.strokeLine(x, y + 1, x + TAM, y + 1);
        }
        if (!esParedVecina(laberinto, fila + 1, columna)) {
            g.strokeLine(x, y + TAM - 1, x + TAM, y + TAM - 1);
        }
        if (!esParedVecina(laberinto, fila, columna - 1)) {
            g.strokeLine(x + 1, y, x + 1, y + TAM);
        }
        if (!esParedVecina(laberinto, fila, columna + 1)) {
            g.strokeLine(x + TAM - 1, y, x + TAM - 1, y + TAM);
        }
    }

    private boolean esParedVecina(Laberinto laberinto, int fila, int columna) {
        boolean fuera = fila < 0 || fila >= laberinto.getFilas() || columna < 0 || columna >= laberinto.getColumnas();
        return fuera || laberinto.esPared(fila, columna);
    }

    private void dibujarConsumibles(GraphicsContext g, Juego juego) {
        for (Map.Entry<Posicion, Consumible> entrada : juego.getNivel().getConsumibles().entrySet()) {
            double cx = entrada.getKey().getColumna() * TAM + TAM / 2.0;
            double cy = entrada.getKey().getFila() * TAM + TAM / 2.0;
            switch (entrada.getValue().getSimbolo()) {
                case 'o' -> dibujarPildora(g, cx, cy, juego.getTick());
                case 'F' -> dibujarMango(g, cx, cy);
                default -> dibujarPunto(g, cx, cy);
            }
        }
    }

    private void dibujarPunto(GraphicsContext g, double cx, double cy) {
        g.setFill(PUNTO);
        g.fillOval(cx - 3, cy - 3, 6, 6);
    }

    private void dibujarPildora(GraphicsContext g, double cx, double cy, int tick) {
        if ((tick / 3) % 2 == 0) {
            g.setFill(PUNTO);
            g.fillOval(cx - 7, cy - 7, 14, 14);
        }
    }

    public static void dibujarMango(GraphicsContext g, double cx, double cy) {
        g.setFill(Color.web("#ffa502"));
        g.fillOval(cx - 8, cy - 6, 16, 14);
        g.setFill(Color.web("#ff6348"));
        g.fillOval(cx - 6, cy - 4, 7, 6);
        g.setStroke(Color.web("#8b5a2b"));
        g.setLineWidth(2);
        g.strokeLine(cx, cy - 6, cx + 1, cy - 10);
        g.setFill(Color.web("#2ed573"));
        g.fillOval(cx + 1, cy - 12, 8, 5);
    }

    private void dibujarPacman(GraphicsContext g, PacMan pacman, int tick) {
        double x = pacman.getPosicion().getColumna() * TAM;
        double y = pacman.getPosicion().getFila() * TAM;
        boolean bocaAbierta = !pacman.seMovio() || tick % 2 == 0;
        dibujarPacotiya(g, x + 3, y + 3, TAM - 6, pacman.getDireccion(), bocaAbierta);
    }

    public static void dibujarPacotiya(GraphicsContext g, double x, double y, double tamano, Direccion direccion, boolean bocaAbierta) {
        double boca = bocaAbierta ? 70 : 10;
        double inicio = anguloDe(direccion) + boca / 2;
        g.setFill(AMARILLO);
        g.fillArc(x, y, tamano, tamano, inicio, 360 - boca, ArcType.ROUND);
        dibujarOjoPacotiya(g, x + tamano / 2, y + tamano / 2, tamano / 2, direccion);
    }

    private static void dibujarOjoPacotiya(GraphicsContext g, double cx, double cy, double radio, Direccion direccion) {
        double horizontal = direccion == Direccion.ARRIBA || direccion == Direccion.ABAJO ? -0.5 : 0.1;
        double vertical = direccion == Direccion.ARRIBA || direccion == Direccion.ABAJO ? 0.1 : -0.5;
        if (direccion == Direccion.IZQUIERDA) {
            horizontal = -0.1;
        }
        double tamanoOjo = radio * 0.3;
        g.setFill(Color.web("#1e272e"));
        g.fillOval(cx + horizontal * radio - tamanoOjo / 2, cy + vertical * radio - tamanoOjo / 2, tamanoOjo, tamanoOjo);
    }

    private static double anguloDe(Direccion direccion) {
        return switch (direccion) {
            case ARRIBA -> 90;
            case IZQUIERDA -> 180;
            case ABAJO -> 270;
            default -> 0;
        };
    }

    private void dibujarFantasma(GraphicsContext g, Fantasma fantasma, Juego juego) {
        double x = fantasma.getPosicion().getColumna() * TAM + 3;
        double y = fantasma.getPosicion().getFila() * TAM + 3;
        Color color = colorDe(fantasma, juego);
        dibujarCuerpoFantasma(g, x, y, TAM - 6, color, fantasma.getDireccion(), fantasma.estaAsustado());
    }

    private Color colorDe(Fantasma fantasma, Juego juego) {
        if (!fantasma.estaAsustado()) {
            return Color.web(fantasma.getColorHex());
        }
        boolean parpadea = juego.getTicksPoder() < 15 && juego.getTick() % 2 == 0;
        return parpadea ? Color.WHITE : ASUSTADO;
    }

    public static void dibujarCuerpoFantasma(GraphicsContext g, double x, double y, double tamano, Color color, Direccion mirada, boolean asustado) {
        g.setFill(color);
        g.fillArc(x, y, tamano, tamano, 0, 180, ArcType.ROUND);
        g.fillRect(x, y + tamano / 2, tamano, tamano / 2 - 3);
        double pie = tamano / 3;
        for (int i = 0; i < 3; i++) {
            g.fillOval(x + i * pie, y + tamano - 7, pie, 7);
        }
        dibujarOjos(g, x, y, tamano, mirada, asustado);
    }

    private static void dibujarOjos(GraphicsContext g, double x, double y, double tamano, Direccion mirada, boolean asustado) {
        double ojo = tamano * 0.28;
        double ojoY = y + tamano * 0.25;
        double izquierdo = x + tamano * 0.18;
        double derecho = x + tamano * 0.54;
        g.setFill(asustado ? Color.web("#ffeaa7") : Color.WHITE);
        g.fillOval(izquierdo, ojoY, ojo, ojo * 1.2);
        g.fillOval(derecho, ojoY, ojo, ojo * 1.2);
        if (asustado) {
            return;
        }
        double dx = mirada.getDeltaColumna() * 2;
        double dy = mirada.getDeltaFila() * 2;
        g.setFill(Color.web("#1e272e"));
        g.fillOval(izquierdo + ojo * 0.25 + dx, ojoY + ojo * 0.35 + dy, ojo * 0.5, ojo * 0.5);
        g.fillOval(derecho + ojo * 0.25 + dx, ojoY + ojo * 0.35 + dy, ojo * 0.5, ojo * 0.5);
    }

    private void dibujarMensaje(GraphicsContext g, Juego juego, Laberinto laberinto) {
        String mensaje = juego.estaPausado() ? "PAUSA\nP para seguir" : juego.getMensaje();
        if (mensaje == null) {
            return;
        }
        double ancho = laberinto.getColumnas() * TAM;
        double alto = laberinto.getFilas() * TAM;
        g.setFill(Color.rgb(0, 0, 0, 0.65));
        g.fillRect(0, alto / 2 - 45, ancho, 90);
        g.setFill(AMARILLO);
        g.setFont(Font.font("Consolas", FontWeight.BOLD, 28));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(mensaje, ancho / 2, alto / 2);
    }
}
