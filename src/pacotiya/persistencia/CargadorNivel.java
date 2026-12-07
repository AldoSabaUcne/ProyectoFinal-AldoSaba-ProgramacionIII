package pacotiya.persistencia;

import java.io.IOException;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import pacotiya.excepciones.NivelInvalidoException;
import pacotiya.modelo.Celda;
import pacotiya.modelo.Fantasma;
import pacotiya.modelo.FantasmaAleatorio;
import pacotiya.modelo.FantasmaBfs;
import pacotiya.modelo.FantasmaPerseguidor;
import pacotiya.modelo.Laberinto;
import pacotiya.modelo.Nivel;
import pacotiya.modelo.PildoraPoder;
import pacotiya.modelo.Posicion;
import pacotiya.modelo.Punto;

public class CargadorNivel implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final int TAMANO_MINIMO = 3;

    private final String carpeta;

    public CargadorNivel(String carpeta) {
        this.carpeta = carpeta;
    }

    public int totalNiveles() {
        int total = 0;
        while (Files.exists(ruta(total + 1))) {
            total++;
        }
        return total;
    }

    public Nivel cargar(int numero) throws NivelInvalidoException {
        List<String> lineas = leerLineas(ruta(numero));
        validarForma(lineas, numero);
        Nivel nivel = new Nivel(numero, crearLaberinto(lineas));
        for (int fila = 0; fila < lineas.size(); fila++) {
            for (int columna = 0; columna < lineas.get(fila).length(); columna++) {
                colocar(nivel, lineas.get(fila).charAt(columna), new Posicion(fila, columna));
            }
        }
        validarContenido(nivel);
        return nivel;
    }

    private Path ruta(int numero) {
        return Path.of(carpeta, "nivel" + numero + ".txt");
    }

    private List<String> leerLineas(Path ruta) throws NivelInvalidoException {
        if (!Files.exists(ruta)) {
            throw new NivelInvalidoException("No existe el archivo " + ruta);
        }
        try {
            List<String> lineas = new ArrayList<>(Files.readAllLines(ruta, StandardCharsets.UTF_8));
            lineas.removeIf(String::isBlank);
            return lineas;
        } catch (IOException e) {
            throw new NivelInvalidoException("No se pudo leer el archivo " + ruta, e);
        }
    }

    private void validarForma(List<String> lineas, int numero) throws NivelInvalidoException {
        if (lineas.isEmpty()) {
            throw new NivelInvalidoException("El nivel " + numero + " esta vacio");
        }
        int ancho = lineas.get(0).length();
        if (lineas.size() < TAMANO_MINIMO || ancho < TAMANO_MINIMO) {
            throw new NivelInvalidoException("El nivel " + numero + " es demasiado pequeno");
        }
        for (int fila = 0; fila < lineas.size(); fila++) {
            if (lineas.get(fila).length() != ancho) {
                throw new NivelInvalidoException("El nivel " + numero + " tiene la fila " + (fila + 1) + " con un largo distinto");
            }
        }
    }

    private Laberinto crearLaberinto(List<String> lineas) {
        Celda[][] celdas = new Celda[lineas.size()][lineas.get(0).length()];
        for (int fila = 0; fila < celdas.length; fila++) {
            for (int columna = 0; columna < celdas[fila].length; columna++) {
                boolean pared = lineas.get(fila).charAt(columna) == '#';
                celdas[fila][columna] = new Celda(new Posicion(fila, columna), pared);
            }
        }
        return new Laberinto(celdas);
    }

    private void colocar(Nivel nivel, char simbolo, Posicion posicion) throws NivelInvalidoException {
        switch (simbolo) {
            case '#', '-' -> { }
            case '.' -> nivel.colocarConsumible(posicion, new Punto());
            case 'o' -> nivel.colocarConsumible(posicion, new PildoraPoder());
            case 'F' -> nivel.setPosicionFruta(posicion);
            case 'P' -> definirInicio(nivel, posicion);
            case 'A', 'R', 'B' -> nivel.agregarFantasma(crearFantasma(simbolo, posicion));
            default -> throw new NivelInvalidoException("Simbolo '" + simbolo + "' no valido en la fila "
                    + (posicion.getFila() + 1) + ", columna " + (posicion.getColumna() + 1));
        }
    }

    private void definirInicio(Nivel nivel, Posicion posicion) throws NivelInvalidoException {
        if (nivel.getInicioPacman() != null) {
            throw new NivelInvalidoException("El nivel " + nivel.getNumero() + " tiene mas de un inicio (P)");
        }
        nivel.setInicioPacman(posicion);
    }

    private Fantasma crearFantasma(char simbolo, Posicion posicion) {
        return switch (simbolo) {
            case 'R' -> new FantasmaPerseguidor(posicion);
            case 'B' -> new FantasmaBfs(posicion);
            default -> new FantasmaAleatorio(posicion);
        };
    }

    private void validarContenido(Nivel nivel) throws NivelInvalidoException {
        if (nivel.getInicioPacman() == null) {
            throw new NivelInvalidoException("El nivel " + nivel.getNumero() + " no tiene inicio (P)");
        }
        if (nivel.getFantasmas().isEmpty()) {
            throw new NivelInvalidoException("El nivel " + nivel.getNumero() + " no tiene fantasmas");
        }
        if (nivel.obligatoriosRestantes() == 0) {
            throw new NivelInvalidoException("El nivel " + nivel.getNumero() + " no tiene puntos");
        }
        validarAlcance(nivel);
    }

    private void validarAlcance(Nivel nivel) throws NivelInvalidoException {
        Set<Posicion> alcanzables = nivel.getLaberinto().alcanzablesDesde(nivel.getInicioPacman());
        if (!alcanzables.containsAll(nivel.getConsumibles().keySet())) {
            throw new NivelInvalidoException("El nivel " + nivel.getNumero() + " tiene puntos encerrados que no se pueden comer");
        }
    }
}
