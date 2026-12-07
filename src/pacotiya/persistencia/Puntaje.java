package pacotiya.persistencia;

import java.time.LocalDate;

public class Puntaje implements Comparable<Puntaje> {

    private static final int LARGO_MAXIMO_NOMBRE = 12;

    private final String nombre;
    private final int puntos;
    private final int nivel;
    private final LocalDate fecha;

    public Puntaje(String nombre, int puntos, int nivel, LocalDate fecha) {
        this.nombre = limpiarNombre(nombre);
        this.puntos = puntos;
        this.nivel = nivel;
        this.fecha = fecha;
    }

    public static Puntaje desdeCsv(String linea) {
        String[] partes = linea.split(",");
        if (partes.length != 4) {
            throw new IllegalArgumentException("Linea con formato incorrecto: " + linea);
        }
        int puntos = Integer.parseInt(partes[1].trim());
        int nivel = Integer.parseInt(partes[2].trim());
        LocalDate fecha = LocalDate.parse(partes[3].trim());
        return new Puntaje(partes[0], puntos, nivel, fecha);
    }

    public String aCsv() {
        return nombre + "," + puntos + "," + nivel + "," + fecha;
    }

    private static String limpiarNombre(String nombre) {
        String limpio = nombre == null ? "" : nombre.replace(",", " ").trim();
        if (limpio.isEmpty()) {
            return "Jugador";
        }
        return limpio.length() > LARGO_MAXIMO_NOMBRE ? limpio.substring(0, LARGO_MAXIMO_NOMBRE) : limpio;
    }

    @Override
    public int compareTo(Puntaje otro) {
        return Integer.compare(otro.puntos, puntos);
    }

    public String getNombre() {
        return nombre;
    }

    public int getPuntos() {
        return puntos;
    }

    public int getNivel() {
        return nivel;
    }

    public LocalDate getFecha() {
        return fecha;
    }
}
