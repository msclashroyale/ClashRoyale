# Sistema de Combate

## Mecánicas de Juego

### 1. Sistema de Elixir

- Cada jugador comienza con 5 de elixir
- Regeneración automática (1 elixir cada 2.8 segundos)
- Máximo de 10 de elixir
- Regeneración acelerada en tiempo extra

### 2. Sistema de Objetivos

Las unidades siguen una jerarquía de objetivos:

1. **Tropas Terrestres**

   - Atacan unidades terrestres
   - Prioridad: tropas > edificios > torres

2. **Tropas Aéreas**

   - Pueden atacar objetivos terrestres y aéreos
   - Mayor rango de ataque

3. **Estructuras**
   - Objetivo fijo
   - Rango de ataque definido
   - Prioridad según tipo

### 3. Movimiento

- Basado en la velocidad de la unidad
- Pathfinding básico hacia objetivos
- Evita obstáculos (río)
- Usa puentes para cruzar

### 4. Combate

1. **Detección de Objetivos**

   - Busca objetivos en rango
   - Verifica línea de visión
   - Prioriza según tipo de unidad

2. **Sistema de Daño**

   - Daño por golpe
   - Intervalo entre ataques
   - Daño de área vs individual

3. **Sistema de Vida**
   - Puntos de vida de unidades
   - Regeneración (si aplica)
   - Muerte al llegar a 0

## Torres

### Torre del Rey

- Mayor vida
- Daño moderado
- Victoria instantánea al destruirse

### Torres de Princesas

- Vida media
- Daño bajo pero constante
- Protegen los laterales
