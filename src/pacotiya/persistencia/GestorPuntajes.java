package pacotiya.persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GestorPuntajes {

    private static final int MAXIMO = 5;

    private final Path archivo;
    private int lineasDanadas;

    public GestorPuntajes(Path archivo) {
        this.archivo = archivo;
    }

    public List<Puntaje> cargar() {
        lineasDanadas = 0;
        List<Puntaje> puntajes = new ArrayList<>();
        if (!Files.exists(archivo)) {
            return puntajes;
        }
        try {
            for (String linea : Files.readAllLines(archivo, StandardCharsets.UTF_8)) {
                agregarLinea(puntajes, linea);
            }
        } catch (IOException e) {
            lineasDanadas++;
        }
        return mejores(puntajes);
    }

    private void agregarLinea(List<Puntaje> puntajes, String linea) {
        if (linea.isBlank()) {
            return;
        }
        try {
            puntajes.add(Puntaje.desdeCsv(linea));
        } catch (IllegalArgumentException | DateTimeException e) {
            lineasDanadas++;
        }
    }

    public List<Puntaje> registrar(Puntaje nuevo) throws IOException {
        List<Puntaje> puntajes = new ArrayList<>(cargar());
        puntajes.add(nuevo);
        List<Puntaje> top = mejores(puntajes);
        guardar(top);
        return top;
    }

    private List<Puntaje> mejores(List<Puntaje> puntajes) {
        Collections.sort(puntajes);
        return new ArrayList<>(puntajes.subList(0, Math.min(MAXIMO, puntajes.size())));
    }

    private void guardar(List<Puntaje> puntajes) throws IOException {
        Files.createDirectories(archivo.toAbsolutePath().getParent());
        List<String> lineas = new ArrayList<>();
        for (Puntaje puntaje : puntajes) {
            lineas.add(puntaje.aCsv());
        }
        Files.write(archivo, lineas, StandardCharsets.UTF_8);
    }

    public int getLineasDanadas() {
        return lineasDanadas;
    }
}
