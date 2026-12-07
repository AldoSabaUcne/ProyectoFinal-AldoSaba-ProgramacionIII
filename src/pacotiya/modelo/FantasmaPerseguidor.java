package pacotiya.modelo;

import java.util.List;

public class FantasmaPerseguidor extends Fantasma {

    private static final long serialVersionUID = 1L;

    public FantasmaPerseguidor(Posicion posicionInicial) {
        super(posicionInicial, "Tiguere", "#ff4757");
    }

    @Override
    protected Direccion elegirDireccion(Laberinto laberinto, List<Direccion> opciones, Posicion destino) {
        return masCercana(laberinto, opciones, destino);
    }
}
