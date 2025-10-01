# Documentación Técnica - Modelo

## Clase: Arena

Representa el campo de batalla donde se desarrolla el juego.

### Atributos

- `ANCHO`: Número de columnas (18)
- `ALTO`: Número de filas (32)
- `grid`: Matriz de celdas que forma el campo
- `cartasActivas`: Lista de cartas en juego
- `unidades`: Lista de unidades activas
- `torres`: Lista de torres en el campo

### Métodos Principales

- `inicializar()`: Configura el campo inicial con ríos, puentes y torres
- `colocarCarta()`: Coloca una carta en el campo y crea su unidad
- `actualizarUnidades()`: Actualiza el estado de todas las unidades

## Clase: Carta

Representa una carta jugable del juego.

### Atributos

- `nombre`: Nombre de la carta
- `costoElixir`: Costo de elixir para jugar la carta
- `tipo`: Tipo de carta (Tropa, Estructura, Hechizo)
- `danio`: Daño que causa
- `vida`: Puntos de vida
- `rango`: Rango de ataque
- `velocidad`: Velocidad de movimiento
- `objetivo`: Tipo de objetivos que puede atacar
- `area`: Tipo de ataque (Individual/Área)

## Clase: Unidad

Representa una carta desplegada en el campo.

### Estados

- `BUSCANDO_OBJETIVO`
- `MOVIENDO_A_OBJETIVO`
- `ATACANDO`
- `MUERTO`

### Métodos Principales

- `actualizar()`: Actualiza el estado de la unidad
- `buscarObjetivo()`: Busca objetivos válidos
- `moverHaciaObjetivo()`: Mueve la unidad hacia su objetivo
- `atacar()`: Realiza ataques al objetivo

## Clase: Jugador

Representa a un jugador en la partida.

### Atributos

- `nombre`: Nombre del jugador
- `nivel`: Nivel del jugador
- `trofeos`: Trofeos del jugador
- `elixir`: Elixir actual
- `baraja`: Mazo de 8 cartas
- `mano`: Cartas disponibles actualmente

### Métodos Principales

- `jugarCarta()`: Intenta jugar una carta
- `ganarElixir()`: Incrementa el elixir
- `respawnearCarta()`: Coloca una carta en el campo
