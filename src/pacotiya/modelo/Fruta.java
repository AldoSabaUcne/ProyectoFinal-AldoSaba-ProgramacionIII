package pacotiya.modelo;

public class Fruta implements Consumible {

    private static final long serialVersionUID = 1L;

    private final int puntos;

    public Fruta(int numeroNivel) {
        this.puntos = 100 * numeroNivel;
    }

    @Override
    public int getPuntos() {
        return puntos;
    }

    @Override
    public boolean esObligatorio() {
        return false;
    }

    @Override
    public char getSimbolo() {
        return 'F';
    }

    @Override
    public void aplicarEfecto(Juego juego) {
        juego.notificar(EventoJuego.FRUTA);
    }
}
