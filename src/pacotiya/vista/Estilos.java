package pacotiya.vista;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public final class Estilos {

    public static final String FONDO = "-fx-background-color: #05051a;";
    public static final String AMARILLO = "#ffd32a";
    public static final String GRIS = "#a4b0be";
    public static final String ROJO = "#ff6b6b";
    public static final String VERDE = "#2ed573";

    private static final String BOTON = "-fx-background-color: #1e3799; -fx-text-fill: white; -fx-font-size: 15px;"
            + "-fx-font-weight: bold; -fx-background-radius: 18; -fx-padding: 8 22 8 22; -fx-cursor: hand;";

    private Estilos() {
    }

    public static Button boton(String texto) {
        Button boton = new Button(texto);
        boton.setStyle(BOTON);
        boton.setPrefWidth(220);
        boton.setFocusTraversable(false);
        return boton;
    }

    public static Label texto(String contenido, int tamano, String color) {
        Label etiqueta = new Label(contenido);
        etiqueta.setFont(Font.font("Consolas", FontWeight.BOLD, tamano));
        etiqueta.setStyle("-fx-text-fill: " + color + ";");
        return etiqueta;
    }
}
