package pacotiya.modelo;

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Laberinto implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Celda[][] celdas;

    public Laberinto(Celda[][] celdas) {
        this.celdas = celdas;
    }

    public int getFilas() {
        return celdas.length;
    }

    public int getColumnas() {
        return celdas[0].length;
    }

    public boolean esPared(int fila, int columna) {
        if (fila < 0 || fila >= getFilas() || columna < 0 || columna >= getColumnas()) {
            return true;
        }
        return celdas[fila][columna].esPared();
    }

    public boolean esPared(Posicion posicion) {
        return esPared(posicion.getFila(), posicion.getColumna());
    }

    public Posicion siguiente(Posicion origen, Direccion direccion) {
        Posicion destino = origen.desplazar(direccion);
        int fila = Math.floorMod(destino.getFila(), getFilas());
        int columna = Math.floorMod(destino.getColumna(), getColumnas());
        return new Posicion(fila, columna);
    }

    public boolean puedeAvanzar(Posicion origen, Direccion direccion) {
        return direccion != Direccion.NINGUNA && !esPared(siguiente(origen, direccion));
    }

    public List<Direccion> salidas(Posicion posicion) {
        List<Direccion> salidas = new ArrayList<>();
        for (Direccion direccion : Direccion.movimientos()) {
            if (puedeAvanzar(posicion, direccion)) {
                salidas.add(direccion);
            }
        }
        return salidas;
    }

    public Direccion primerPasoHacia(Posicion origen, Posicion destino) {
        Map<Posicion, Direccion> primerPaso = new HashMap<>();
        Deque<Posicion> cola = new ArrayDeque<>();
        primerPaso.put(origen, Direccion.NINGUNA);
        cola.add(origen);
        while (!cola.isEmpty()) {
            Posicion actual = cola.poll();
            if (actual.equals(destino)) {
                return primerPaso.get(actual);
            }
            explorarVecinos(actual, origen, primerPaso, cola);
        }
        return Direccion.NINGUNA;
    }

    private void explorarVecinos(Posicion actual, Posicion origen, Map<Posicion, Direccion> primerPaso, Deque<Posicion> cola) {
        for (Direccion direccion : salidas(actual)) {
            Posicion vecino = siguiente(actual, direccion);
            if (!primerPaso.containsKey(vecino)) {
                Direccion paso = actual.equals(origen) ? direccion : primerPaso.get(actual);
                primerPaso.put(vecino, paso);
                cola.add(vecino);
            }
        }
    }

    public Set<Posicion> alcanzablesDesde(Posicion origen) {
        Set<Posicion> visitadas = new HashSet<>();
        Deque<Posicion> cola = new ArrayDeque<>();
        visitadas.add(origen);
        cola.add(origen);
        while (!cola.isEmpty()) {
            Posicion actual = cola.poll();
            for (Direccion direccion : salidas(actual)) {
                Posicion vecino = siguiente(actual, direccion);
                if (visitadas.add(vecino)) {
                    cola.add(vecino);
                }
            }
        }
        return visitadas;
    }
}
