package pacotiya.modelo;

import java.io.Serializable;
import java.util.Objects;

public final class Posicion implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int fila;
    private final int columna;

    public Posicion(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    public Posicion desplazar(Direccion direccion) {
        return new Posicion(fila + direccion.getDeltaFila(), columna + direccion.getDeltaColumna());
    }

    public int distancia(Posicion otra) {
        return Math.abs(fila - otra.fila) + Math.abs(columna - otra.columna);
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Posicion posicion)) {
            return false;
        }
        return fila == posicion.fila && columna == posicion.columna;
    }

    @Override
    public int hashCode() {
        return Objects.hash(fila, columna);
    }

    @Override
    public String toString() {
        return "(" + fila + ", " + columna + ")";
    }
}
