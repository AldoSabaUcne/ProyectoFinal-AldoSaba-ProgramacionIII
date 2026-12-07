package pacotiya.modelo;

import java.util.List;
import java.util.Random;

public class FantasmaAleatorio extends Fantasma {

    private static final long serialVersionUID = 1L;

    private final Random azar = new Random();

    public FantasmaAleatorio(Posicion posicionInicial) {
        super(posicionInicial, "Despistao", "#ff9f43");
    }

    @Override
    protected Direccion elegirDireccion(Laberinto laberinto, List<Direccion> opciones, Posicion destino) {
        return opciones.get(azar.nextInt(opciones.size()));
    }
}
