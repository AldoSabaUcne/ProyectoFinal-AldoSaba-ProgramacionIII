package pacotiya.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import pacotiya.excepciones.NivelInvalidoException;
import pacotiya.persistencia.CargadorNivel;

public class Juego implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final int VIDAS_INICIALES = 3;
    private static final int PUNTOS_FANTASMA = 200;
    private static final int DURACION_FRUTA = 70;
    private static final int DURACION_MENSAJE = 12;

    private final CargadorNivel cargador;
    private final int totalNiveles;
    private final List<EventoJuego> eventos = new ArrayList<>();
    private Nivel nivel;
    private PacMan pacman;
    private EstadoJuego estado = EstadoJuego.JUGANDO;
    private int puntaje;
    private int vidas = VIDAS_INICIALES;
    private int tick;
    private int ticksPoder;
    private int fantasmasComidos;
    private int ticksFruta;
    private int ticksMensaje;
    private int obligatoriosIniciales;
    private boolean frutaMostrada;
    private boolean nivelPendiente;
    private boolean pausado;
    private String mensaje;

    public Juego(CargadorNivel cargador) throws NivelInvalidoException {
        this.cargador = cargador;
        this.totalNiveles = cargador.totalNiveles();
        iniciarNivel(1);
    }

    private void iniciarNivel(int numero) throws NivelInvalidoException {
        nivel = cargador.cargar(numero);
        pacman = new PacMan(nivel.getInicioPacman());
        for (Fantasma fantasma : nivel.getFantasmas()) {
            fantasma.perseguir(pacman);
        }
        obligatoriosIniciales = nivel.obligatoriosRestantes();
        ticksPoder = 0;
        ticksFruta = 0;
        frutaMostrada = false;
        mostrarMensaje("Nivel " + numero);
    }

    public void actualizar() throws NivelInvalidoException {
        if (pausado || estaTerminado()) {
            return;
        }
        tick++;
        if (ticksMensaje > 0) {
            avanzarMensaje();
            return;
        }
        moverPacman();
        revisarColisiones();
        moverFantasmas();
        revisarColisiones();
        actualizarPoder();
        actualizarFruta();
        revisarNivelCompleto();
    }

    private void avanzarMensaje() throws NivelInvalidoException {
        ticksMensaje--;
        if (ticksMensaje == 0 && nivelPendiente) {
            nivelPendiente = false;
            iniciarNivel(nivel.getNumero() + 1);
        }
    }

    private void moverPacman() {
        pacman.mover(nivel.getLaberinto());
        Consumible consumible = nivel.retirarConsumible(pacman.getPosicion());
        if (consumible != null) {
            puntaje += consumible.getPuntos();
            consumible.aplicarEfecto(this);
        }
    }

    private void moverFantasmas() {
        for (Fantasma fantasma : nivel.getFantasmas()) {
            if (fantasma.debeMoverse(tick, nivel.getNumero())) {
                fantasma.mover(nivel.getLaberinto());
            } else {
                fantasma.esperar();
            }
        }
    }

    private void revisarColisiones() {
        for (Fantasma fantasma : nivel.getFantasmas()) {
            if (pacman.chocaCon(fantasma) && ticksMensaje == 0 && !estaTerminado()) {
                resolverChoque(fantasma);
            }
        }
    }

    private void resolverChoque(Fantasma fantasma) {
        if (fantasma.estaAsustado()) {
            comerFantasma(fantasma);
        } else {
            perderVida();
        }
    }

    private void comerFantasma(Fantasma fantasma) {
        puntaje += PUNTOS_FANTASMA << fantasmasComidos;
        fantasmasComidos++;
        fantasma.reiniciar();
        notificar(EventoJuego.FANTASMA_COMIDO);
    }

    private void perderVida() {
        vidas--;
        if (vidas <= 0) {
            estado = EstadoJuego.GAME_OVER;
            notificar(EventoJuego.GAME_OVER);
            return;
        }
        reiniciarPosiciones();
        notificar(EventoJuego.VIDA_PERDIDA);
        mostrarMensaje("Te atraparon!");
    }

    private void reiniciarPosiciones() {
        pacman.reiniciar();
        for (Fantasma fantasma : nivel.getFantasmas()) {
            fantasma.reiniciar();
        }
        ticksPoder = 0;
    }

    void activarPoder() {
        ticksPoder = Math.max(25, 60 - 10 * (nivel.getNumero() - 1));
        fantasmasComidos = 0;
        for (Fantasma fantasma : nivel.getFantasmas()) {
            fantasma.asustar();
        }
    }

    private void actualizarPoder() {
        if (ticksPoder == 0) {
            return;
        }
        ticksPoder--;
        if (ticksPoder == 0) {
            for (Fantasma fantasma : nivel.getFantasmas()) {
                fantasma.calmar();
            }
        }
    }

    private void actualizarFruta() {
        Posicion lugar = nivel.getPosicionFruta();
        if (lugar == null) {
            return;
        }
        if (!frutaMostrada && nivel.obligatoriosRestantes() <= obligatoriosIniciales / 2) {
            frutaMostrada = true;
            ticksFruta = DURACION_FRUTA;
            nivel.colocarConsumible(lugar, new Fruta(nivel.getNumero()));
        } else if (ticksFruta > 0 && --ticksFruta == 0) {
            nivel.retirarConsumible(lugar);
        }
    }

    private void revisarNivelCompleto() {
        if (nivel.obligatoriosRestantes() > 0) {
            return;
        }
        if (nivel.getNumero() >= totalNiveles) {
            estado = EstadoJuego.VICTORIA;
            notificar(EventoJuego.VICTORIA);
            return;
        }
        nivelPendiente = true;
        notificar(EventoJuego.NIVEL_SUPERADO);
        mostrarMensaje("Nivel superado!");
    }

    private void mostrarMensaje(String texto) {
        mensaje = texto;
        ticksMensaje = DURACION_MENSAJE;
    }

    void notificar(EventoJuego evento) {
        eventos.add(evento);
    }

    public List<EventoJuego> tomarEventos() {
        List<EventoJuego> copia = new ArrayList<>(eventos);
        eventos.clear();
        return copia;
    }

    public void cambiarDireccion(Direccion direccion) {
        pacman.setDireccionDeseada(direccion);
    }

    public void alternarPausa() {
        pausado = !pausado;
    }

    public void setPausado(boolean pausado) {
        this.pausado = pausado;
    }

    public boolean estaPausado() {
        return pausado;
    }

    public boolean estaTerminado() {
        return estado != EstadoJuego.JUGANDO;
    }

    public String getMensaje() {
        return ticksMensaje > 0 ? mensaje : null;
    }

    public EstadoJuego getEstado() {
        return estado;
    }

    public Nivel getNivel() {
        return nivel;
    }

    public PacMan getPacman() {
        return pacman;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public int getVidas() {
        return vidas;
    }

    public int getNumeroNivel() {
        return nivel.getNumero();
    }

    public int getTotalNiveles() {
        return totalNiveles;
    }

    public int getTick() {
        return tick;
    }

    public int getTicksPoder() {
        return ticksPoder;
    }
}
