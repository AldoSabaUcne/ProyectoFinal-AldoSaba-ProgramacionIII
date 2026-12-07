package pacotiya.modelo;

import java.io.Serializable;

public class Celda implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Posicion posicion;
    private final boolean pared;

    public Celda(Posicion posicion, boolean pared) {
        this.posicion = posicion;
        this.pared = pared;
    }

    public Posicion getPosicion() {
        return posicion;
    }

    public boolean esPared() {
        return pared;
    }

    public boolean esTransitable() {
        return !pared;
    }
}
