package pacotiya.modelo;

import java.util.Comparator;
import java.util.List;

public abstract class Fantasma extends Entidad {

    private static final long serialVersionUID = 1L;

    private final String nombre;
    private final String colorHex;
    private Entidad objetivo;
    private boolean asustado;

    protected Fantasma(Posicion posicionInicial, String nombre, String colorHex) {
        super(posicionInicial);
        this.nombre = nombre;
        this.colorHex = colorHex;
    }

    protected abstract Direccion elegirDireccion(Laberinto laberinto, List<Direccion> opciones, Posicion destino);

    @Override
    protected final Direccion decidirDireccion(Laberinto laberinto) {
        List<Direccion> opciones = opcionesSinRetroceder(laberinto);
        if (opciones.isEmpty() || objetivo == null) {
            return Direccion.NINGUNA;
        }
        if (asustado) {
            return huir(laberinto, opciones);
        }
        return elegirDireccion(laberinto, opciones, objetivo.getPosicion());
    }

    protected List<Direccion> opcionesSinRetroceder(Laberinto laberinto) {
        List<Direccion> salidas = laberinto.salidas(getPosicion());
        if (salidas.size() > 1) {
            salidas.remove(getDireccion().opuesta());
        }
        return salidas;
    }

    protected Direccion masCercana(Laberinto laberinto, List<Direccion> opciones, Posicion destino) {
        return opciones.stream()
                .min(Comparator.comparingInt(d -> laberinto.siguiente(getPosicion(), d).distancia(destino)))
                .orElse(Direccion.NINGUNA);
    }

    private Direccion huir(Laberinto laberinto, List<Direccion> opciones) {
        Posicion peligro = objetivo.getPosicion();
        return opciones.stream()
                .max(Comparator.comparingInt(d -> laberinto.siguiente(getPosicion(), d).distancia(peligro)))
                .orElse(Direccion.NINGUNA);
    }

    public boolean debeMoverse(int tick, int numeroNivel) {
        if (asustado) {
            return tick % 2 == 0;
        }
        int pausaCada = 2 + numeroNivel;
        return tick % pausaCada != 0;
    }

    public void perseguir(Entidad objetivo) {
        this.objetivo = objetivo;
    }

    public void asustar() {
        asustado = true;
    }

    public void calmar() {
        asustado = false;
    }

    public boolean estaAsustado() {
        return asustado;
    }

    @Override
    public void reiniciar() {
        super.reiniciar();
        asustado = false;
    }

    public String getNombre() {
        return nombre;
    }

    public String getColorHex() {
        return colorHex;
    }
}
