# Pokémon TCG Pocket - Mini Proyecto 4

## Descripción del proyecto

Este proyecto consiste en una simulación del juego de cartas Pokémon TCG Pocket, desarrollada en Java 21.

El programa cuenta con dos modalidades de interacción: una mediante consola y otra mediante una interfaz gráfica. Para organizar el código se utiliza el patrón de arquitectura Modelo-Vista-Controlador (MVC).

## Tecnologías utilizadas

- Java 21.
- Swing para la interfaz gráfica.
- Git para el control de versiones.
- GitHub para el alojamiento del repositorio y el trabajo colaborativo.

## Instrucciones de ejecución

1. Abrir el proyecto en Visual Studio Code.
2. Abrir el archivo App.java.
3. Ejecutar el programa.
4. En el menú inicial, seleccionar la modalidad deseada:

   - *Opción 1:* ejecutar el juego por consola.
   - *Opción 2:* ejecutar el juego con interfaz gráfica.

   En consola también se puede elegir retomar una partida guardada desde el menú correspondiente.

5. Seguir las instrucciones que muestra el programa para iniciar la partida.

## Integrantes

- Andry Enriquez Rodriguez.
- Julián David Silva Álvarez.
- Vladimir Tello Rueda.

## Requisitos

- Tener instalado Java 21.
- Tener disponible la terminal de PowerShell o una terminal compatible.(Visual Studio Code)


## Archivos de ejemplo

En la carpeta `ejemplos/` se incluyen:

- `mazo_ejemplo.txt`: mazo de 20 cartas que respeta las reglas de validación: exactamente 20 cartas, al menos 6 Pokémon básicos y máximo 2 copias de una misma carta.
- `partida_ejemplo.txt`: estado de partida de ejemplo con dos jugadores, Pokémon activo y Pokémon en banca. Se puede seleccionar desde la opción de retomar partida, según el flujo de carga de la aplicación.

### Formato del archivo de mazo

Es un archivo de texto separado por comas. La primera línea contiene el nombre del mazo y las siguientes líneas contienen el tipo y el nombre de cada carta:

```text
MAZO,Nombre del mazo
POKEMON,Pikachu
EVOLUCION,Raichu
ENTRENADOR,Misty
```

Tipos admitidos:
- `POKEMON`: Pokémon básico.
- `EVOLUCION`: Pokémon evolución.
- `ENTRENADOR`: carta de entrenador.

El nombre de cada carta debe coincidir con uno de los nombres registrados en los catálogos del proyecto. Para cargar un mazo completo se validan las 20 cartas, un mínimo de 6 Pokémon básicos y un máximo de 2 copias por carta.

### Formato del archivo de partida

Es un archivo de texto separado por comas. La primera línea debe ser `PARTIDA`, seguida del número de turno y de los bloques de cada jugador.

Cada bloque comienza con `JUGADOR,ACTUAL,nombre` o `JUGADOR,RIVAL,nombre`. Después se registran sus puntos de premio, energía disponible, indicadores del turno, Pokémon activo, Pokémon en banca, cartas en mano y cartas restantes en el mazo.

Ejemplo de registros:

```text
PARTIDA
TURNO,1
JUGADOR,ACTUAL,Jugador de ejemplo
PREMIO,0
ENERGIA_ZONA,1
SOPORTE_USADO,false
ENERGIA_ADJUNTADA,false
TURBO,false
ACTIVO,Pikachu,60,1,0,0
BANCO,Squirtle,60,1,0,0
MANO,Misty
MAZO,Charmander
```

En los registros `ACTIVO` y `BANCO`, los campos del Pokémon son: nombre, puntos de salud actuales, turno en que entró en juego, cantidad de energías adjuntas, nombres de esas energías, cantidad de cartas que tiene debajo y nombres de esas cartas. Los nombres deben existir en los catálogos. Los valores booleanos se escriben como `true` o `false`.

## Excepciones personalizadas

El proyecto define las siguientes excepciones propias:

| Excepción | Uso |
|---|---|
| `AccionNoPermitidaException` | Se lanza cuando una acción del juego no cumple las condiciones permitidas. |
| `CartaNoEncontradaException` | Se utiliza cuando no se encuentra la carta solicitada. |
| `MazoInvalidoException` | Se lanza cuando un mazo no cumple las reglas de validación. |
| `PersistenciaException` | Se utiliza cuando ocurre un error al guardar, leer o reconstruir datos desde archivos. |

Todas se encuentran en `src/pokemontcg/modelo/excepciones/`.

## Estructuras de datos

| Estructura | Dónde se utiliza | Justificación |
|---|---|---|
| `ArrayDeque` (`Deque`) | `modelo/combate/Mazo.java` | Representa el mazo como una pila: se agregan y se roban cartas desde la cima (LIFO). |
| `ArrayList` (`List`) | `Mano.java`, `Banco.java`, `Pokemon.java` y clases de persistencia | Permite almacenar colecciones de cartas, Pokémon y datos que se recorren o modifican. |
| `HashMap` (`Map`) | `ValidacionMazo.java` y catálogos de cartas | Permite consultar y contar elementos por nombre de forma eficiente, por ejemplo, controlar las copias de cada carta. |
| `LinkedHashMap` | Catálogos de Pokémon, evoluciones y entrenadores | Conserva el orden de inserción de los elementos del catálogo. |
| `LinkedList` (`Queue`) | `ControladorJuego.java` | Mantiene el historial de acciones en una cola; permite registrar al final y consumir la siguiente acción desde el inicio (FIFO). |

## Arquitectura MVC

El proyecto utiliza el patrón Modelo-Vista-Controlador (MVC), que permite separar la lógica del juego de la interacción con el usuario.

Sus componentes son:

- **Modelo:** contiene las clases relacionadas con los datos y la lógica del juego.
- **Vista:** permite la interacción con el usuario mediante dos modalidades: consola e interfaz gráfica.
- **Controlador:** coordina la comunicación entre la vista y el modelo y gestiona las acciones de la partida.

La interfaz `VistaJuego` permite que el controlador trabaje con las dos modalidades de visualización.

## Digrama De Arquitectura
![Diagrama de arquitectura MVC](docs/imagenes/diagrama-mvc.png)

## Ejecución por consola
![Captura de la ejecución por consola](docs/imagenes/consola.png)
![Captura de la ejecución por consola](docs/imagenes/consola_.png)
![Captura de la ejecución por consola](docs/imagenes/consola__.png)

## Ejecución por interfaz gráfica
![Captura de la interfaz gráfica](docs/imagenes/grafica.png)
