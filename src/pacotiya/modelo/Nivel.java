package pacotiya.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Nivel implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int numero;
    private final Laberinto laberinto;
    private final Map<Posicion, Consumible> consumibles = new HashMap<>();
    private final List<Fantasma> fantasmas = new ArrayList<>();
    private Posicion inicioPacman;
    private Posicion posicionFruta;

    public Nivel(int numero, Laberinto laberinto) {
        this.numero = numero;
        this.laberinto = laberinto;
    }

    public void colocarConsumible(Posicion posicion, Consumible consumible) {
        consumibles.put(posicion, consumible);
    }

    public Consumible retirarConsumible(Posicion posicion) {
        return consumibles.remove(posicion);
    }

    public void agregarFantasma(Fantasma fantasma) {
        fantasmas.add(fantasma);
    }

    public int obligatoriosRestantes() {
        int restantes = 0;
        for (Consumible consumible : consumibles.values()) {
            if (consumible.esObligatorio()) {
                restantes++;
            }
        }
        return restantes;
    }

    public Map<Posicion, Consumible> getConsumibles() {
        return Collections.unmodifiableMap(consumibles);
    }

    public List<Fantasma> getFantasmas() {
        return Collections.unmodifiableList(fantasmas);
    }

    public int getNumero() {
        return numero;
    }

    public Laberinto getLaberinto() {
        return laberinto;
    }

    public Posicion getInicioPacman() {
        return inicioPacman;
    }

    public void setInicioPacman(Posicion inicioPacman) {
        this.inicioPacman = inicioPacman;
    }

    public Posicion getPosicionFruta() {
        return posicionFruta;
    }

    public void setPosicionFruta(Posicion posicionFruta) {
        this.posicionFruta = posicionFruta;
    }
}
