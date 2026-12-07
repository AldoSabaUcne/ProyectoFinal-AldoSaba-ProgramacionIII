package pacotiya.modelo;

import java.io.Serializable;

public interface Consumible extends Serializable {

    int getPuntos();

    boolean esObligatorio();

    char getSimbolo();

    void aplicarEfecto(Juego juego);
}
