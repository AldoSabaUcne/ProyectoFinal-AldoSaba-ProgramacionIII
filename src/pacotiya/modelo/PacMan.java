package pacotiya.modelo;

public class PacMan extends Entidad {

    private static final long serialVersionUID = 1L;

    private Direccion direccionDeseada = Direccion.NINGUNA;

    public PacMan(Posicion posicionInicial) {
        super(posicionInicial);
    }

    public void setDireccionDeseada(Direccion direccionDeseada) {
        this.direccionDeseada = direccionDeseada;
    }

    @Override
    protected Direccion decidirDireccion(Laberinto laberinto) {
        if (laberinto.puedeAvanzar(getPosicion(), direccionDeseada)) {
            return direccionDeseada;
        }
        return getDireccion();
    }

    @Override
    public void reiniciar() {
        super.reiniciar();
        direccionDeseada = Direccion.NINGUNA;
    }
}
