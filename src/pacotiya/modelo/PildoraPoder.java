package pacotiya.modelo;

public class PildoraPoder implements Consumible {

    private static final long serialVersionUID = 1L;

    @Override
    public int getPuntos() {
        return 50;
    }

    @Override
    public boolean esObligatorio() {
        return true;
    }

    @Override
    public char getSimbolo() {
        return 'o';
    }

    @Override
    public void aplicarEfecto(Juego juego) {
        juego.activarPoder();
        juego.notificar(EventoJuego.PODER);
    }
}
