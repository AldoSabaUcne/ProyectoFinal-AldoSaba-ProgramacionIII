package pacotiya.modelo;

import java.io.Serializable;

public abstract class Entidad implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Posicion posicionInicial;
    private Posicion posicion;
    private Posicion posicionAnterior;
    private Direccion direccion;

    protected Entidad(Posicion posicionInicial) {
        this.posicionInicial = posicionInicial;
        this.posicion = posicionInicial;
        this.posicionAnterior = posicionInicial;
        this.direccion = Direccion.NINGUNA;
    }

    protected abstract Direccion decidirDireccion(Laberinto laberinto);

    public void mover(Laberinto laberinto) {
        posicionAnterior = posicion;
        Direccion nueva = decidirDireccion(laberinto);
        if (laberinto.puedeAvanzar(posicion, nueva)) {
            direccion = nueva;
            posicion = laberinto.siguiente(posicion, nueva);
        }
    }

    public void esperar() {
        posicionAnterior = posicion;
    }

    public void reiniciar() {
        posicion = posicionInicial;
        posicionAnterior = posicionInicial;
        direccion = Direccion.NINGUNA;
    }

    public boolean chocaCon(Entidad otra) {
        boolean mismaCelda = posicion.equals(otra.posicion);
        boolean seCruzaron = posicion.equals(otra.posicionAnterior) && posicionAnterior.equals(otra.posicion);
        return mismaCelda || seCruzaron;
    }

    public boolean seMovio() {
        return !posicion.equals(posicionAnterior);
    }

    public Posicion getPosicion() {
        return posicion;
    }

    public Direccion getDireccion() {
        return direccion;
    }
}
