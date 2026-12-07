# Pacotiya

Juego estilo Pac-Man hecho en **Java + JavaFX** (sin motores ni librerias externas) como proyecto final de Programacion 3.

**Autor:** Aldo Saba

## El juego

Pacotiya recorre un laberinto comiendose todos los puntos mientras lo persiguen tres tipos de fantasmas. Si se come una **pildora de poder**, los fantasmas se asustan (se ponen azules), huyen y Pacotiya puede comerselos; al ser comidos reaparecen en su casilla inicial. A mitad de cada nivel aparece un **mango** de bonus por unos segundos.

Al comerte todos los puntos pasas al siguiente nivel. Si un fantasma te atrapa pierdes una vida; con 0 vidas es **Game Over**. Si completas los 3 niveles, ganas.

### Los fantasmas

| Fantasma | Color | Comportamiento |
|---|---|---|
| Despistao (`FantasmaAleatorio`) | Naranja | Elige un camino al azar en cada cruce |
| Tiguere (`FantasmaPerseguidor`) | Rojo | Persecucion directa: va a la casilla que mas lo acerca a Pacotiya |
| Sabelotodo (`FantasmaBfs`) | Celeste | Calcula el camino mas corto con BFS |

Cuando estan asustados, todos huyen hacia la casilla que mas los aleja de Pacotiya y se mueven a mitad de velocidad. En cada nivel los fantasmas son un poco mas rapidos y el poder dura menos.

### Puntaje

| Elemento | Puntos |
|---|---|
| Punto | 10 |
| Pildora de poder | 50 |
| Mango | 100 × nivel |
| Fantasma | 200, 400, 800, 1600 (se duplica por cada fantasma comido en el mismo poder) |

## Controles

| Tecla | Accion |
|---|---|
| W / ↑ | Arriba |
| A / ← | Izquierda |
| S / ↓ | Abajo |
| D / → | Derecha |
| P | Pausar / continuar |
| G | Guardar partida |
| M | Activar / desactivar sonido |
| Esc | Volver al menu |

## Como ejecutarlo

### Requisitos

- JDK 21 o superior (si usas JavaFX 25, JDK 23 o superior)
- [JavaFX SDK](https://gluonhq.com/products/javafx/) descomprimido en tu PC
- Visual Studio Code con el *Extension Pack for Java*

### En Visual Studio Code

1. Abre la carpeta del proyecto (la que contiene `src`, `niveles` y `.vscode`).
2. En `.vscode/settings.json` y `.vscode/launch.json` cambia `C:/javafx-sdk-25.0.3/lib` por la ruta de la carpeta `lib` de tu JavaFX.
3. Abre `src/pacotiya/App.java` y presiona **F5** (o *Run*).

> El programa debe ejecutarse desde la carpeta raiz del proyecto, porque ahi busca `niveles/` y crea `datos/`. La configuracion de `launch.json` ya lo hace con `"cwd": "${workspaceFolder}"`.

### Desde la terminal (Windows)

```bat
dir /s /b src\*.java > fuentes.txt
javac --module-path "C:\javafx-sdk-25.0.3\lib" --add-modules javafx.controls -d bin @fuentes.txt
java --module-path "C:\javafx-sdk-25.0.3\lib" --add-modules javafx.controls -cp bin pacotiya.App
```

## Archivos del juego

| Archivo | Para que |
|---|---|
| `niveles/nivel1.txt`, `nivel2.txt`, `nivel3.txt` | Laberintos. Se cargan en orden; para agregar un nivel basta crear `nivel4.txt` |
| `datos/puntajes.csv` | Top 5 de puntajes (`nombre,puntos,nivel,fecha`) |
| `datos/partida.dat` | Partida guardada con serializacion |

La carpeta `datos/` se crea sola la primera vez que guardas.

### Formato de los niveles

Cada nivel es una matriz de caracteres. Todas las filas deben tener el mismo largo.

| Simbolo | Significado |
|---|---|
| `#` | Pared |
| `.` | Punto |
| `o` | Pildora de poder |
| `-` | Camino vacio (sin punto) |
| `P` | Inicio de Pacotiya (exactamente uno) |
| `A` | Fantasma aleatorio |
| `R` | Fantasma perseguidor |
| `B` | Fantasma BFS |
| `F` | Lugar donde aparece el mango |

Si una fila empieza y termina en camino (`-`), funciona como **tunel lateral**: sales por un lado y entras por el otro.

### Manejo de errores

El juego nunca se cierra por un archivo malo; muestra el problema en pantalla:

- **Nivel inexistente, vacio o mal formado** (filas de distinto largo, simbolos invalidos, sin `P`, con dos `P`, sin fantasmas, sin puntos o con puntos encerrados): se lanza `NivelInvalidoException` y se vuelve al menu con el mensaje.
- **Puntajes:** si el archivo no existe se empieza vacio; las lineas danadas se ignoran y el menu avisa cuantas se saltaron.
- **Partida guardada inexistente o danada:** se lanza `PartidaException` y el menu muestra el motivo.

## Estructura del codigo

```
src/pacotiya
├── App.java                  Punto de entrada
├── modelo/                   Logica del juego (no usa JavaFX)
│   ├── Juego.java            Reglas: movimiento, colisiones, vidas, poder, niveles
│   ├── Nivel.java            Laberinto + consumibles (HashMap) + fantasmas (ArrayList)
│   ├── Laberinto.java        Matriz de Celda, tuneles y BFS
│   ├── Celda.java, Posicion.java, Direccion.java
│   ├── Entidad.java          Clase abstracta: posicion, movimiento y choques
│   ├── PacMan.java           Pacotiya (hereda de Entidad)
│   ├── Fantasma.java         Clase abstracta (hereda de Entidad)
│   ├── FantasmaAleatorio.java, FantasmaPerseguidor.java, FantasmaBfs.java
│   ├── Consumible.java       Interfaz
│   ├── Punto.java, PildoraPoder.java, Fruta.java
│   └── EstadoJuego.java, EventoJuego.java
├── persistencia/             Archivos
│   ├── CargadorNivel.java    Lee y valida los TXT
│   ├── GestorPuntajes.java   Top 5 en CSV
│   ├── Puntaje.java
│   └── GestorPartida.java    Guardar / cargar con serializacion
├── excepciones/
│   ├── NivelInvalidoException.java
│   └── PartidaException.java
├── controlador/
│   └── ControladorJuego.java Bucle del juego (Timeline) y teclado
└── vista/                    Interfaz JavaFX
    ├── Navegador.java        Cambia entre pantallas
    ├── PantallaMenu.java, PantallaJuego.java, PantallaFin.java
    ├── Renderizador.java     Dibuja todo con figuras en un Canvas
    ├── Sonidos.java          Sonidos generados con javax.sound (JDK)
    └── Estilos.java
```

### Programacion orientada a objetos

- **Herencia y clase abstracta:** `Entidad` → `PacMan` y `Fantasma`; `Fantasma` → `FantasmaAleatorio`, `FantasmaPerseguidor`, `FantasmaBfs`.
- **Polimorfismo:** `Juego` mueve todos los fantasmas con el mismo `fantasma.mover(laberinto)`, pero cada subclase decide su camino en `elegirDireccion(...)`. Lo mismo con `Consumible`: `Juego` llama `consumible.aplicarEfecto(this)` sin saber si es un punto, una pildora o un mango.
- **Patron plantilla:** `Entidad.mover()` define los pasos y deja `decidirDireccion()` a cada subclase.
- **Encapsulamiento:** todos los atributos son privados; `Nivel` devuelve sus colecciones como solo lectura y `Juego.activarPoder()` / `notificar()` solo son visibles dentro del paquete `modelo`.
- **Colecciones:** `HashMap<Posicion, Consumible>`, `ArrayList<Fantasma>`, `ArrayDeque` para BFS, `EnumMap` para los sonidos, `List<Puntaje>` ordenada para el Top 5.
- **Separacion logica / vista:** el paquete `modelo` no importa nada de JavaFX. La vista solo dibuja lo que el modelo le dice y el controlador traduce teclas a llamadas como `juego.cambiarDireccion(...)`.

## Bonus incluidos

- Tunel lateral
- Fruta de bonus (mango)
- Fantasma con busqueda de camino (BFS)
- Animacion de Pacotiya abriendo y cerrando la boca, pildoras que parpadean y fantasmas que parpadean cuando se acaba el poder
- Sonidos generados por codigo, sin archivos de audio
