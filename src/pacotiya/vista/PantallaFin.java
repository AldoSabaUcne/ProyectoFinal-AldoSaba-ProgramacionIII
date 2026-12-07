package pacotiya.vista;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import pacotiya.modelo.EstadoJuego;
import pacotiya.modelo.Juego;
import pacotiya.persistencia.GestorPuntajes;
import pacotiya.persistencia.Puntaje;

public class PantallaFin {

    private final Juego juego;
    private final GestorPuntajes gestor;
    private final VBox raiz = new VBox(14);
    private final VBox tabla = new VBox(4);
    private final TextField nombre = new TextField();
    private final Button guardar = Estilos.boton("Guardar puntaje");
    private final Label estado = Estilos.texto("", 13, Estilos.GRIS);

    public PantallaFin(Navegador navegador, Juego juego, GestorPuntajes gestor) {
        this.juego = juego;
        this.gestor = gestor;
        raiz.setAlignment(Pos.CENTER);
        raiz.setPadding(new Insets(30));
        raiz.setPrefSize(570, 560);
        raiz.setStyle(Estilos.FONDO);
        tabla.setAlignment(Pos.CENTER);
        raiz.getChildren().addAll(crearTitulo(), crearResumen(), crearFormulario(), estado, tabla, crearBotones(navegador));
        mostrarPuntajes(gestor.cargar());
    }

    private Label crearTitulo() {
        boolean gano = juego.getEstado() == EstadoJuego.VICTORIA;
        return Estilos.texto(gano ? "GANASTE!" : "GAME OVER", 48, gano ? Estilos.VERDE : Estilos.ROJO);
    }

    private Label crearResumen() {
        String texto = "Puntaje: " + juego.getPuntaje() + "     Nivel alcanzado: " + juego.getNumeroNivel();
        return Estilos.texto(texto, 18, Estilos.AMARILLO);
    }

    private HBox crearFormulario() {
        nombre.setPromptText("Tu nombre");
        nombre.setPrefWidth(180);
        guardar.setOnAction(evento -> guardarPuntaje());
        HBox formulario = new HBox(10, nombre, guardar);
        formulario.setAlignment(Pos.CENTER);
        return formulario;
    }

    private HBox crearBotones(Navegador navegador) {
        Button reiniciar = Estilos.boton("Jugar de nuevo");
        Button menu = Estilos.boton("Menu principal");
        reiniciar.setOnAction(evento -> navegador.nuevaPartida());
        menu.setOnAction(evento -> navegador.mostrarMenu(null));
        HBox botones = new HBox(12, reiniciar, menu);
        botones.setAlignment(Pos.CENTER);
        return botones;
    }

    private void guardarPuntaje() {
        Puntaje nuevo = new Puntaje(nombre.getText(), juego.getPuntaje(), juego.getNumeroNivel(), LocalDate.now());
        try {
            mostrarPuntajes(gestor.registrar(nuevo));
            estado.setText("Puntaje guardado");
            guardar.setDisable(true);
            nombre.setDisable(true);
        } catch (IOException e) {
            estado.setText("No se pudo guardar el puntaje: " + e.getMessage());
        }
    }

    private void mostrarPuntajes(List<Puntaje> puntajes) {
        tabla.getChildren().setAll(Estilos.texto("TOP 5", 16, Estilos.VERDE));
        for (int i = 0; i < puntajes.size(); i++) {
            tabla.getChildren().add(Estilos.texto(PantallaMenu.formatear(i + 1, puntajes.get(i)), 14, "white"));
        }
    }

    public Parent getRaiz() {
        return raiz;
    }
}
