/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.clashroyale.model;

import java.util.List;
import java.util.ArrayList;
import javax.swing.Timer;

public class Partida {

    private Arena arena;
    private Jugador jugador1;
    private Jugador jugador2;
    private int tiempoRestante; // en segundos
    private boolean enCurso;
    private Timer timerTick; // Timer para ticks de 1 segundo
    private int TimeElixir = 1000;

    public Partida(Jugador jugador1, Jugador jugador2) {
        this.arena = new Arena();
        this.jugador1 = jugador1;
        this.jugador2 = jugador2;
        this.tiempoRestante = 180; // 3 minutos estándar
        this.enCurso = true;

        // Inicializar timer para ticks de 1 segundo
        this.timerTick = new Timer(1000, event -> procesarTick());
    }

    // Métodos de control de la partida
    public void iniciar() {
        enCurso = true;
        tiempoRestante = 180;
        timerTick.start(); // Iniciar el procesamiento de ticks
    }

    public void finalizar() {
        enCurso = false;
        tiempoRestante = 0;
        timerTick.stop(); // Detener el procesamiento de ticks
    }

    public void reducirTiempo(int segundos) {
        if (enCurso) {
            tiempoRestante -= segundos;
            if (tiempoRestante <= 0) {
                tiempoRestante = 0;
                finalizar();
            }
        }
    }

    /**
     * Método principal del algoritmo de ticks
     * Procesa todas las unidades cada segundo según el algoritmo especificado
     */
    private void procesarTick() {
        if (!enCurso)
            return;

        // Reducir tiempo restante
        reducirTiempo(1);

        // 1. Intentar respawn aleatorio para cada jugador
        intentarRespawnAleatorio(jugador1, true); // Jugador 1 (arriba)
        intentarRespawnAleatorio(jugador2, false); // Jugador 2 (abajo)

        // 2. Ganar elixir cada tick
        jugador1.ganarElixir(1);
        jugador2.ganarElixir(1);

        // Lista de unidades a eliminar
        List<Unidad> unidadesAEliminar = new ArrayList<>();

        // 3. Procesar todas las unidades existentes
        List<Unidad> unidades = new ArrayList<>(arena.getUnidades());
        for (Unidad u : unidades) {
            // Si la unidad está muerta, marcarla para eliminar
            if (u.getVida() <= 0) {
                unidadesAEliminar.add(u);
                continue;
            }

            // Buscar objetivo en rango
            Unidad enemigo = buscarObjetivoEnRango(u);

            if (enemigo != null) {
                // Verificar si ya cruzó el puente antes de atacar
                if (!arena.yaCruzastePuente(u)) {
                    // No ha cruzado el puente, ir hacia el puente más cercano
                    Punto puenteObjetivo = arena.encontrarPuenteMasCercano(u.getX(), u.getY());
                    if (puenteObjetivo != null) {
                        u.setObjetivoPuente(puenteObjetivo);
                        // Intentar moverse hacia el puente
                        if (u.getTicksHastaMover() > 0) {
                            u.setTicksHastaMover(u.getTicksHastaMover() - 1);
                        } else {
                            Punto siguiente = tileAdyacenteHacia(u.getX(), u.getY(), puenteObjetivo, u);
                            if (puedeMoverse(u, siguiente)) {
                                mover(u, siguiente);
                                u.setTicksHastaMover(Math.max(u.getVelocidadTiles() - 1, 0));
                            }
                        }
                    }
                } else {
                    // Ya cruzó el puente, puede atacar
                    if (u.getCooldown() == 0) {
                        // Atacar
                        atacar(u, enemigo);
                        u.setCooldown(u.getAtaqueCooldown());
                        // Reset de movimiento
                        u.setTicksHastaMover(Math.max(u.getVelocidadTiles() - 1, 0));
                    } else {
                        // Reducir cooldown
                        u.setCooldown(u.getCooldown() - 1);
                    }
                }
            } else {
                // No hay objetivo en rango: calcular destino (unidad enemiga si cercana, sino
                // torre enemiga)
                Punto puenteObjetivo = arena.encontrarPuenteMasCercano(u.getX(), u.getY());
                if (puenteObjetivo != null) {
                    u.setObjetivoPuente(puenteObjetivo);
                }

                if (u.getTicksHastaMover() > 0) {
                    u.setTicksHastaMover(u.getTicksHastaMover() - 1);
                } else {
                    Unidad enemigoCercano = buscarObjetivoEnRango(u);
                    Punto destino = (enemigoCercano != null) ? new Punto(enemigoCercano.getX(), enemigoCercano.getY())
                            : ((u.getObjetivoPuente() != null) ? u.getObjetivoPuente() : destinoGeneral(u));

                    List<Punto> ruta = AStar.buscarRuta(arena, new Punto(u.getX(), u.getY()), destino);
                    if (ruta != null && ruta.size() > 1) {
                        Punto siguiente = ruta.get(1); // ruta[0] es la posición actual
                        if (puedeMoverse(u, siguiente)) {
                            mover(u, siguiente);
                            u.setTicksHastaMover(Math.max(u.getVelocidadTiles() - 1, 0));
                        } else {
                            // No se puede mover al siguiente tile: intentar esperar un tick
                            u.setTicksHastaMover(0);
                        }
                    } else {
                        // No hay ruta: no moverse
                        u.setTicksHastaMover(0);
                    }
                }
            }
        }

        // Eliminar unidades marcadas
        for (Unidad unidad : unidadesAEliminar) {
            arena.eliminarUnidad(unidad);
        }

        // Procesar ataques de torres
        procesarAtaquesTorres();

        // Verificar condiciones de fin de partida
        verificarFinPartida();
    }

    /**
     * Busca un objetivo en rango para la unidad dada
     * Mejorado: Prioriza objetivos según tipo y distancia
     */
    private Unidad buscarObjetivoEnRango(Unidad unidad) {
        double rango = obtenerRangoAtaque(unidad);
        Unidad mejorObjetivo = null;
        double mejorPrioridad = Double.MAX_VALUE;

        for (Unidad otra : arena.getUnidades()) {
            if (otra == unidad || otra.getJugador() == unidad.getJugador() || otra.getVida() <= 0) {
                continue;
            }

            if (!esObjetivoValido(unidad, otra)) {
                continue;
            }

            double distancia = calcularDistancia(unidad.getX(), unidad.getY(), otra.getX(), otra.getY());
            if (distancia <= rango) {
                // Calcular prioridad: distancia + bonus por tipo de objetivo
                double prioridad = distancia;

                // Priorizar torres del rey sobre princesas
                if (otra.getCarta().getNombre().contains("Rey")) {
                    prioridad -= 2.0; // Mayor prioridad (menor valor)
                } else if (otra.getCarta().getNombre().contains("Princesa")) {
                    prioridad -= 1.0;
                }

                // Priorizar unidades con menos vida
                prioridad += otra.getVida() / 1000.0;

                if (prioridad < mejorPrioridad) {
                    mejorPrioridad = prioridad;
                    mejorObjetivo = otra;
                }
            }
        }

        return mejorObjetivo;
    }

    /**
     * Ataca a un enemigo
     * Mejorado: Manejo de daño de área y efectos especiales
     */
    private void atacar(Unidad atacante, Unidad objetivo) {
        int daño = atacante.getCarta().getDanio();

        // Verificar si es ataque de área
        if (atacante.getCarta().getArea().equals("Área")) {
            // Daño a todas las unidades en un radio de 2 tiles
            for (Unidad unidad : arena.getUnidades()) {
                if (unidad.getJugador() != atacante.getJugador() && unidad.getVida() > 0) {
                    double distancia = calcularDistancia(objetivo.getX(), objetivo.getY(),
                            unidad.getX(), unidad.getY());
                    if (distancia <= 2.0) {
                        unidad.recibirDaño(daño);
                        System.out.println(atacante.getCarta().getNombre() +
                                " ataca a " + unidad.getCarta().getNombre() +
                                " (área) por " + daño + " de daño");
                    }
                }
            }
        } else {
            // Ataque individual
            objetivo.recibirDaño(daño);
            System.out.println("[" + (180 - tiempoRestante) + "s] " +
                    atacante.getCarta().getNombre() + " (J" + atacante.getJugador() +
                    ") ataca a " + objetivo.getCarta().getNombre() + " por " + daño + " de daño");
        }
    }

    /**
     * Calcula el destino general hacia donde debe moverse la unidad
     * Mejorado: Busca la torre del rey enemiga más cercana
     */
    private Punto destinoGeneral(Unidad unidad) {
        // Buscar torre del rey enemiga más cercana
        Torre torreReyEnemiga = null;
        double distanciaMinima = Double.MAX_VALUE;

        for (Torre torre : arena.getTorres()) {
            if (torre.getJugador() != unidad.getJugador() &&
                    torre.getTipo() == TipoCelda.TORRE_REY &&
                    torre.getVida() > 0) {

                double distancia = calcularDistancia(unidad.getX(), unidad.getY(),
                        torre.getX(), torre.getY());
                if (distancia < distanciaMinima) {
                    distanciaMinima = distancia;
                    torreReyEnemiga = torre;
                }
            }
        }

        if (torreReyEnemiga != null) {
            return new Punto(torreReyEnemiga.getX(), torreReyEnemiga.getY());
        }

        // Fallback: lógica simple según jugador
        if (unidad.getJugador() == 1) {
            return new Punto(unidad.getX(), Arena.ALTO - 1);
        } else {
            return new Punto(unidad.getX(), 0);
        }
    }

    /**
     * Calcula el tile adyacente hacia el destino
     * Mejorado: Intenta evitar obstáculos con pathfinding básico
     */
    private Punto tileAdyacenteHacia(int x, int y, Punto destino, Unidad unidad) {
        int dx = Integer.compare(destino.x - x, 0);
        int dy = Integer.compare(destino.y - y, 0);
        Punto siguiente = new Punto(x + dx, y + dy);

        // Si el movimiento directo es posible, usarlo
        if (puedeMoverse(unidad, siguiente)) {
            return siguiente;
        }

        // Intentar movimientos alternativos (pathfinding básico)
        Punto[] alternativas = {
                new Punto(x + dx, y), // Solo horizontal
                new Punto(x, y + dy), // Solo vertical
                new Punto(x + dx, y - dy), // Diagonal alternativa
                new Punto(x - dx, y + dy) // Diagonal contraria
        };

        for (Punto alt : alternativas) {
            if (puedeMoverse(unidad, alt)) {
                return alt;
            }
        }

        // Si nada funciona, intentar movimiento aleatorio válido
        Punto[] direcciones = {
                new Punto(x + 1, y), new Punto(x - 1, y),
                new Punto(x, y + 1), new Punto(x, y - 1)
        };

        for (Punto dir : direcciones) {
            if (puedeMoverse(unidad, dir)) {
                return dir;
            }
        }

        // Último recurso: no moverse
        return new Punto(x, y);
    }

    /**
     * Verifica si un punto está fuera del mapa
     */
    private boolean fueraMapa(Punto punto) {
        return punto.x < 0 || punto.x >= Arena.ANCHO || punto.y < 0 || punto.y >= Arena.ALTO;
    }

    public int getTimeElixir() {
        return TimeElixir;
    }

    /**
     * Verifica si un punto es río
     */
    private boolean esRio(Punto punto) {
        if (fueraMapa(punto))
            return false;
        return arena.getGrid()[punto.y][punto.x].getTipo() == TipoCelda.RIO;
    }

    /**
     * Verifica si un punto es puente
     */
    private boolean esPuente(Punto punto) {
        if (fueraMapa(punto))
            return false;
        return arena.getGrid()[punto.y][punto.x].getTipo() == TipoCelda.PUENTE;
    }

    /**
     * Verifica si un punto está ocupado por un aliado u obstáculo
     */
    private boolean ocupadoPorAliadoOObstaculo(Punto punto, int espacio) {
        if (fueraMapa(punto))
            return true;

        // Verificar si hay una torre o estructura
        TipoCelda tipo = arena.getGrid()[punto.y][punto.x].getTipo();
        if (tipo == TipoCelda.TORRE_REY || tipo == TipoCelda.TORRE_PRINCESA) {
            return true;
        }

        // Verificar si hay una unidad aliada en esa posición
        for (Unidad unidad : arena.getUnidades()) {
            if (unidad.getX() == punto.x && unidad.getY() == punto.y && unidad.getVida() > 0) {
                return true; // Simplificado: asumimos que todas las unidades son del mismo equipo en esa
                             // posición
            }
        }

        return false;
    }

    /**
     * Verifica si una unidad puede moverse a una posición
     */
    private boolean puedeMoverse(Unidad unidad, Punto punto) {
        if (fueraMapa(punto))
            return false;
        if (esRio(punto) && !esPuente(punto))
            return false;
        int espacio = (unidad != null) ? unidad.getEspacio() : 1; // Default a 1 si unidad es null
        if (ocupadoPorAliadoOObstaculo(punto, espacio))
            return false;
        return true;
    }

    /**
     * Mueve una unidad a una nueva posición
     */
    private void mover(Unidad unidad, Punto nuevaPosicion) {
        // Actualizar posición de la unidad
        unidad.setPosicion(nuevaPosicion.x, nuevaPosicion.y);

        // Actualizar matriz de ocupación en la arena
        arena.actualizarOcupacion(unidad, nuevaPosicion.x, nuevaPosicion.y);

        System.out.println("[" + (180 - tiempoRestante) + "s] " +
                unidad.getCarta().getNombre() + " (J" + unidad.getJugador() +
                ") se mueve a [" + nuevaPosicion.x + "," + nuevaPosicion.y + "]");
    }

    /**
     * Procesa los ataques de las torres
     */
    private void procesarAtaquesTorres() {
        for (Torre torre : arena.getTorres()) {
            if (torre.getVida() <= 0)
                continue;

            // Buscar objetivo para la torre
            Unidad objetivo = buscarObjetivoParaTorre(torre);
            if (objetivo != null) {
                // Torre ataca
                objetivo.recibirDaño(torre.getCarta().getDanio());
                System.out.println("Torre ataca a " + objetivo.getCarta().getNombre());
            }
        }
    }

    /**
     * Busca objetivo para una torre
     */
    private Unidad buscarObjetivoParaTorre(Torre torre) {
        double rango = obtenerRangoAtaqueTorre(torre);
        Unidad mejorObjetivo = null;
        double distanciaMinima = Double.MAX_VALUE;

        for (Unidad unidad : arena.getUnidades()) {
            if (unidad.getJugador() == torre.getJugador() || unidad.getVida() <= 0) {
                continue;
            }

            double distancia = calcularDistancia(torre.getX(), torre.getY(), unidad.getX(), unidad.getY());
            if (distancia <= rango && distancia < distanciaMinima) {
                distanciaMinima = distancia;
                mejorObjetivo = unidad;
            }
        }

        return mejorObjetivo;
    }

    /**
     * Verifica las condiciones de fin de partida
     */
    private void verificarFinPartida() {
        // Verificar si alguna torre del rey está destruida
        boolean torreRey1Viva = false;
        boolean torreRey2Viva = false;

        for (Torre torre : arena.getTorres()) {
            if (torre.getTipo() == TipoCelda.TORRE_REY && torre.getVida() > 0) {
                if (torre.getJugador() == 1) {
                    torreRey1Viva = true;
                } else {
                    torreRey2Viva = true;
                }
            }
        }

        if (!torreRey1Viva || !torreRey2Viva) {
            finalizar();
            mostrarEstadisticasPartida();
            System.out.println("¡Partida terminada! Torre del rey destruida.");
        } else if (tiempoRestante <= 0) {
            finalizar();
            mostrarEstadisticasPartida();
            System.out.println("¡Tiempo agotado!");
        }
    }

    /**
     * Muestra estadísticas de la partida al finalizar
     */
    private void mostrarEstadisticasPartida() {
        System.out.println("\n=== ESTADÍSTICAS DE LA PARTIDA ===");
        System.out.println("Tiempo transcurrido: " + (180 - tiempoRestante) + " segundos");

        // Contar unidades vivas por jugador
        int unidadesJ1 = 0, unidadesJ2 = 0;
        for (Unidad unidad : arena.getUnidades()) {
            if (unidad.getVida() > 0) {
                if (unidad.getJugador() == 1)
                    unidadesJ1++;
                else
                    unidadesJ2++;
            }
        }

        System.out.println("Unidades vivas - Jugador 1: " + unidadesJ1 + " | Jugador 2: " + unidadesJ2);

        // Mostrar estado de las torres
        for (Torre torre : arena.getTorres()) {
            System.out.println("Torre " + torre.getTipo() + " (J" + torre.getJugador() +
                    "): " + torre.getVida() + " HP");
        }
        System.out.println("================================\n");
    }

    // Métodos auxiliares
    private boolean esObjetivoValido(Unidad atacante, Unidad objetivo) {
        String tipoObjetivo = atacante.getCarta().getObjetivo().toLowerCase();
        return switch (tipoObjetivo) {
            case "t" -> true; // Ataca cualquier tropa
            case "t+a" -> true; // Ataca tropas y aire
            case "estructuras" -> objetivo.getCarta().getTipo().equals("Estructura");
            default -> false;
        };
    }

    private double calcularDistancia(int x1, int y1, int x2, int y2) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        return Math.sqrt(dx * dx + dy * dy);
    }

    private double obtenerRangoAtaque(Unidad unidad) {
        try {
            return Double.parseDouble(unidad.getCarta().getRango().replace(",", "."));
        } catch (NumberFormatException e) {
            return unidad.getCarta().getRango().toLowerCase().contains("cuerpo a cuerpo") ? 1.0 : 5.0;
        }
    }

    private double obtenerRangoAtaqueTorre(Torre torre) {
        try {
            return Double.parseDouble(torre.getCarta().getRango().replace(",", "."));
        } catch (NumberFormatException e) {
            return torre.getTipo() == TipoCelda.TORRE_REY ? 4.0 : 7.5;
        }
    }

    /**
     * Intenta hacer respawn aleatorio de una carta para un jugador
     * 
     * @param jugador    El jugador que intentará hacer respawn
     * @param esJugador1 true si es el jugador 1 (arriba), false si es jugador 2
     *                   (abajo)
     */
    private void intentarRespawnAleatorio(Jugador jugador, boolean esJugador1) {
        // 20% de probabilidad de respawn por tick
        if (Math.random() < 0.2) {
            // Calcular rango de Y según el jugador
            int minY = esJugador1 ? 0 : (Arena.ALTO / 2);
            int maxY = esJugador1 ? (Arena.ALTO / 2 - 1) : (Arena.ALTO - 1);

            // Elegir posición aleatoria válida
            int intentos = 0;
            int maxIntentos = 10;

            while (intentos < maxIntentos) {
                int x = (int) (Math.random() * Arena.ANCHO);
                int y = minY + (int) (Math.random() * (maxY - minY + 1));

                // Verificar que la celda sea válida para colocar
                Celda celda = arena.getGrid()[y][x];
                if (celda.getTipo() != TipoCelda.RIO &&
                        celda.getTipo() != TipoCelda.TORRE_REY &&
                        celda.getTipo() != TipoCelda.TORRE_PRINCESA &&
                        celda.getCarta() == null) {

                    // Intentar respawnear
                    if (jugador.respawnearCarta(arena, x, y)) {
                        break; // Éxito, salir del bucle
                    }
                }
                intentos++;
            }
        }
    }

    // Getters
    public Arena getArena() {
        return arena;
    }

    public Jugador getJugador1() {
        return jugador1;
    }

    public Jugador getJugador2() {
        return jugador2;
    }

    public int getTiempoRestante() {
        return tiempoRestante;
    }

    public boolean isEnCurso() {
        return enCurso;
    }
}
