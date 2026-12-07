package pacotiya;

import javafx.application.Application;
import javafx.stage.Stage;
import pacotiya.vista.Navegador;

public class App extends Application {

    @Override
    public void start(Stage ventana) {
        ventana.setTitle("Pacotiya");
        ventana.setResizable(false);
        new Navegador(ventana).mostrarMenu(null);
        ventana.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
