package pacotiya.modelo;

import java.util.List;

public class FantasmaBfs extends Fantasma {

    private static final long serialVersionUID = 1L;

    public FantasmaBfs(Posicion posicionInicial) {
        super(posicionInicial, "Sabelotodo", "#48dbfb");
    }

    @Override
    protected Direccion elegirDireccion(Laberinto laberinto, List<Direccion> opciones, Posicion destino) {
        Direccion paso = laberinto.primerPasoHacia(getPosicion(), destino);
        if (paso == Direccion.NINGUNA) {
            return opciones.get(0);
        }
        return paso;
    }
}
