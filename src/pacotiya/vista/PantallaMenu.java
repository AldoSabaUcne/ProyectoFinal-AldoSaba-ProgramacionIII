package pacotiya.vista;

import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import pacotiya.modelo.Direccion;
import pacotiya.persistencia.GestorPuntajes;
import pacotiya.persistencia.Puntaje;

public class PantallaMenu {

    private final Navegador navegador;
    private final VBox raiz = new VBox(12);

    public PantallaMenu(Navegador navegador, String aviso) {
        this.navegador = navegador;
        raiz.setAlignment(Pos.CENTER);
        raiz.setPadding(new Insets(30));
        raiz.setPrefSize(570, 560);
        raiz.setStyle(Estilos.FONDO);
        raiz.getChildren().addAll(
                Estilos.texto("PACOTIYA", 52, Estilos.AMARILLO),
                Estilos.texto("Come, corre y que no te agarren", 14, Estilos.GRIS),
                crearDecoracion(),
                crearBotones(),
                crearTablaPuntajes(navegador.getPuntajes()));
        if (aviso != null) {
            Label etiqueta = Estilos.texto(aviso, 13, Estilos.ROJO);
            etiqueta.setWrapText(true);
            raiz.getChildren().add(etiqueta);
        }
    }

    private Canvas crearDecoracion() {
        Canvas lienzo = new Canvas(300, 50);
        GraphicsContext g = lienzo.getGraphicsContext2D();
        Renderizador.dibujarPacotiya(g, 10, 6, 38, Direccion.DERECHA, true);
        g.setFill(Color.web("#ffe0b3"));
        for (int i = 0; i < 4; i++) {
            g.fillOval(62 + i * 18, 22, 6, 6);
        }
        Renderizador.dibujarMango(g, 145, 26);
        String[] colores = { "#ff4757", "#ff9f43", "#48dbfb" };
        for (int i = 0; i < colores.length; i++) {
            Renderizador.dibujarCuerpoFantasma(g, 170 + i * 42, 6, 36, Color.web(colores[i]), Direccion.IZQUIERDA, false);
        }
        return lienzo;
    }

    private VBox crearBotones() {
        Button nueva = Estilos.boton("Nueva partida");
        Button continuar = Estilos.boton("Continuar partida");
        Button salir = Estilos.boton("Salir");
        nueva.setOnAction(evento -> navegador.nuevaPartida());
        continuar.setOnAction(evento -> navegador.continuarPartida());
        continuar.setDisable(!navegador.hayPartidaGuardada());
        salir.setOnAction(evento -> navegador.salir());
        VBox botones = new VBox(10, nueva, continuar, salir);
        botones.setAlignment(Pos.CENTER);
        return botones;
    }

    private VBox crearTablaPuntajes(GestorPuntajes gestor) {
        VBox tabla = new VBox(4);
        tabla.setAlignment(Pos.CENTER);
        tabla.getChildren().add(Estilos.texto("MEJORES PUNTAJES", 16, Estilos.VERDE));
        List<Puntaje> puntajes = gestor.cargar();
        if (puntajes.isEmpty()) {
            tabla.getChildren().add(Estilos.texto("Todavia no hay puntajes", 13, Estilos.GRIS));
        }
        for (int i = 0; i < puntajes.size(); i++) {
            tabla.getChildren().add(Estilos.texto(formatear(i + 1, puntajes.get(i)), 14, "white"));
        }
        if (gestor.getLineasDanadas() > 0) {
            String nota = "Se ignoraron " + gestor.getLineasDanadas() + " lineas danadas del archivo de puntajes";
            tabla.getChildren().add(Estilos.texto(nota, 12, Estilos.ROJO));
        }
        return tabla;
    }

    public static String formatear(int lugar, Puntaje puntaje) {
        return String.format("%d. %-12s %6d  (nivel %d)", lugar, puntaje.getNombre(), puntaje.getPuntos(), puntaje.getNivel());
    }

    public Parent getRaiz() {
        return raiz;
    }
}
