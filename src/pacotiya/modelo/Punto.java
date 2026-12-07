package pacotiya.modelo;

public class Punto implements Consumible {

    private static final long serialVersionUID = 1L;

    @Override
    public int getPuntos() {
        return 10;
    }

    @Override
    public boolean esObligatorio() {
        return true;
    }

    @Override
    public char getSimbolo() {
        return '.';
    }

    @Override
    public void aplicarEfecto(Juego juego) {
        juego.notificar(EventoJuego.PUNTO);
    }
}
