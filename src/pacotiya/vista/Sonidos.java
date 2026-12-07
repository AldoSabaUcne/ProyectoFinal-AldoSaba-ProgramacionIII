package pacotiya.vista;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import pacotiya.modelo.EventoJuego;

public class Sonidos {

    private static final float MUESTRAS_POR_SEGUNDO = 22050f;
    private static final byte VOLUMEN = 28;

    private final Map<EventoJuego, int[]> melodias = new EnumMap<>(EventoJuego.class);
    private final ExecutorService hilo = Executors.newSingleThreadExecutor(tarea -> {
        Thread hiloSonido = new Thread(tarea);
        hiloSonido.setDaemon(true);
        return hiloSonido;
    });
    private SourceDataLine linea;
    private volatile boolean disponible = true;
    private volatile boolean silenciado;

    public Sonidos() {
        melodias.put(EventoJuego.PUNTO, new int[] { 900, 25 });
        melodias.put(EventoJuego.PODER, new int[] { 440, 60, 660, 60, 880, 90 });
        melodias.put(EventoJuego.FRUTA, new int[] { 1046, 60, 1318, 100 });
        melodias.put(EventoJuego.FANTASMA_COMIDO, new int[] { 1200, 40, 900, 40, 600, 70 });
        melodias.put(EventoJuego.VIDA_PERDIDA, new int[] { 600, 120, 500, 120, 400, 120, 300, 250 });
        melodias.put(EventoJuego.NIVEL_SUPERADO, new int[] { 523, 100, 659, 100, 784, 100, 1046, 220 });
        melodias.put(EventoJuego.GAME_OVER, new int[] { 392, 220, 330, 220, 262, 450 });
        melodias.put(EventoJuego.VICTORIA, new int[] { 523, 120, 659, 120, 784, 120, 1046, 350 });
    }

    public void reproducir(List<EventoJuego> eventos) {
        if (silenciado || !disponible) {
            return;
        }
        for (EventoJuego evento : eventos) {
            int[] notas = melodias.get(evento);
            if (notas != null) {
                hilo.submit(() -> tocar(notas));
            }
        }
    }

    public boolean alternarSilencio() {
        silenciado = !silenciado;
        return silenciado;
    }

    private void tocar(int[] notas) {
        try {
            abrirLinea();
            for (int i = 0; i + 1 < notas.length; i += 2) {
                byte[] onda = onda(notas[i], notas[i + 1]);
                linea.write(onda, 0, onda.length);
            }
        } catch (LineUnavailableException | IllegalArgumentException | SecurityException e) {
            disponible = false;
        }
    }

    private void abrirLinea() throws LineUnavailableException {
        if (linea == null) {
            AudioFormat formato = new AudioFormat(MUESTRAS_POR_SEGUNDO, 8, 1, true, false);
            linea = AudioSystem.getSourceDataLine(formato);
            linea.open(formato);
            linea.start();
        }
    }

    private byte[] onda(int frecuencia, int milisegundos) {
        byte[] muestras = new byte[(int) (MUESTRAS_POR_SEGUNDO * milisegundos / 1000)];
        for (int i = 0; i < muestras.length; i++) {
            double fase = 2 * Math.PI * i * frecuencia / MUESTRAS_POR_SEGUNDO;
            muestras[i] = Math.sin(fase) >= 0 ? VOLUMEN : (byte) -VOLUMEN;
        }
        return muestras;
    }
}
