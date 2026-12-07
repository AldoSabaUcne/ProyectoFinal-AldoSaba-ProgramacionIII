package pacotiya.persistencia;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import pacotiya.excepciones.PartidaException;
import pacotiya.modelo.Juego;

public class GestorPartida {

    private final Path archivo;

    public GestorPartida(Path archivo) {
        this.archivo = archivo;
    }

    public boolean existePartida() {
        return Files.exists(archivo);
    }

    public void guardar(Juego juego) throws PartidaException {
        try {
            Files.createDirectories(archivo.toAbsolutePath().getParent());
            try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivo))) {
                salida.writeObject(juego);
            }
        } catch (IOException e) {
            throw new PartidaException("No se pudo guardar la partida", e);
        }
    }

    public Juego cargar() throws PartidaException {
        if (!existePartida()) {
            throw new PartidaException("No hay ninguna partida guardada");
        }
        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivo))) {
            Object leido = entrada.readObject();
            if (!(leido instanceof Juego juego)) {
                throw new PartidaException("El archivo no contiene una partida de Pacotiya");
            }
            return juego;
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new PartidaException("La partida guardada esta danada y no se pudo cargar", e);
        }
    }
}
