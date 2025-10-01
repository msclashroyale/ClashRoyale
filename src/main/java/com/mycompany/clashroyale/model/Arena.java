package com.mycompany.clashroyale.model;

import java.util.ArrayList;
import java.util.List;

public class Arena {
    public static final int ANCHO = 18; // columnas (X)
    public static final int ALTO = 32; // filas (Y)

    private Celda[][] grid;
    private List<CartaEnMapa> cartasActivas;
    private List<Unidad> unidades;
    private List<Torre> torres;

    public Arena() {
        grid = new Celda[ALTO][ANCHO];
        cartasActivas = new ArrayList<>();
        unidades = new ArrayList<>();
        torres = new ArrayList<>();
        inicializar();
    }

    public void actualizarUnidades() {
        // Eliminar unidades muertas
        unidades.removeIf(u -> u.getEstado() == Unidad.Estado.MUERTO);

        // Actualizar cada unidad
        for (Unidad unidad : unidades) {
            unidad.actualizar(this);
        }
    }

    public List<Unidad> getUnidades() {
        return unidades;
    }

    public List<Torre> getTorres() {
        return torres;
    }

    private void inicializar() {
        for (int y = 0; y < ALTO; y++) {
            for (int x = 0; x < ANCHO; x++) {
                grid[y][x] = new Celda(x, y, TipoCelda.VACIA);
            }
        }

        // Río
        for (int x = 0; x < ANCHO; x++) {
            grid[15][x].setTipo(TipoCelda.RIO);
            grid[16][x].setTipo(TipoCelda.RIO);
        }

        // Puentes (X=3 y X=14 en Y=15 y 16)
        grid[15][3].setTipo(TipoCelda.PUENTE);
        grid[16][3].setTipo(TipoCelda.PUENTE);
        grid[15][14].setTipo(TipoCelda.PUENTE);
        grid[16][14].setTipo(TipoCelda.PUENTE);

        // === Torres Jugador 1 ===
        // Rey J1 (4x4 en torno a (8,0))
        colocarBloque(7, 1, 4, 4, TipoCelda.TORRE_REY);
        torres.add(new Torre(9, 3, TipoCelda.TORRE_REY, 1)); // Centro del bloque 4x4

        // Princesa Izquierda J1 (3x3 en torno a (3,2))
        colocarBloque(2, 5, 3, 3, TipoCelda.TORRE_PRINCESA);
        torres.add(new Torre(3, 6, TipoCelda.TORRE_PRINCESA, 1)); // Centro del bloque 3x3

        // Princesa Derecha J1 (3x3 en torno a (14,2))
        colocarBloque(13, 5, 3, 3, TipoCelda.TORRE_PRINCESA);
        torres.add(new Torre(14, 6, TipoCelda.TORRE_PRINCESA, 1)); // Centro del bloque 3x3

        // === Torres Jugador 2 ===
        // Rey J2 (4x4 en torno a (8,31))
        colocarBloque(7, 27, 4, 4, TipoCelda.TORRE_REY);
        torres.add(new Torre(9, 29, TipoCelda.TORRE_REY, 2)); // Centro del bloque 4x4

        // Princesa Izquierda J2 (3x3 en torno a (3,29))
        colocarBloque(2, 24, 3, 3, TipoCelda.TORRE_PRINCESA);
        torres.add(new Torre(3, 25, TipoCelda.TORRE_PRINCESA, 2)); // Centro del bloque 3x3

        // Princesa Derecha J2 (3x3 en torno a (14,29))
        colocarBloque(13, 24, 3, 3, TipoCelda.TORRE_PRINCESA);
        torres.add(new Torre(14, 25, TipoCelda.TORRE_PRINCESA, 2)); // Centro del bloque 3x3
    }

    /** Coloca un bloque rectangular de celdas de un tipo */
    private void colocarBloque(int xInicio, int yInicio, int ancho, int alto, TipoCelda tipo) {
        for (int y = yInicio; y < yInicio + alto && y < ALTO; y++) {
            for (int x = xInicio; x < xInicio + ancho && x < ANCHO; x++) {
                grid[y][x].setTipo(tipo);
            }
        }
    }

    public Celda[][] getGrid() {
        return grid;
    }

    public boolean colocarCarta(Carta carta, int x, int y) {
        if (x < 0 || x >= ANCHO || y < 0 || y >= ALTO)
            return false;
        Celda celda = grid[y][x];

        // No permitir sobre río ni torres
        if (celda.getTipo() == TipoCelda.RIO ||
                celda.getTipo() == TipoCelda.TORRE_REY ||
                celda.getTipo() == TipoCelda.TORRE_PRINCESA) {
            return false;
        }

        // Si la celda está libre
        if (celda.getCarta() == null) {
            celda.setCarta(carta);
            // Determinar el jugador basado en la posición Y
            int jugador = y < ALTO / 2 ? 1 : 2;
            cartasActivas.add(new CartaEnMapa(carta, x, y, jugador));

            // Crear una nueva unidad si es una tropa o estructura
            if (!carta.getTipo().equals("Hechizo")) {
                Unidad unidad = new Unidad(carta, x, y);
                unidad.setJugador(jugador); // Establecer el jugador en la unidad
                unidades.add(unidad);
                System.out.println("Nueva unidad creada: " + carta.getNombre() + " en [" + x + "," + y
                        + "] para jugador " + jugador);
            }

            return true;
        }

        return false;
    }

    public List<CartaEnMapa> getCartasActivas() {
        return cartasActivas;
    }

    public static class CartaEnMapa {
        public Carta carta;
        public int x, y;
        private int jugador; // 1 o 2

        public CartaEnMapa(Carta carta, int x, int y, int jugador) {
            this.carta = carta;
            this.x = x;
            this.y = y;
            this.jugador = jugador;
        }

        public Carta getCarta() {
            return carta;
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        public int getJugador() {
            return jugador;
        }
    }

    public void MoverTropa() {
        for (CartaEnMapa cem : cartasActivas) {
            List<CartaEnMapa> objetivos = obtenerObjetivos(cem);

            if (!objetivos.isEmpty()) {
                System.out.println(cem.getCarta().getNombre() + " tiene objetivos en rango:");
                for (CartaEnMapa obj : objetivos) {
                    System.out.println(
                            " -> " + obj.getCarta().getNombre() + " en [" + obj.getX() + "," + obj.getY() + "]");
                }
            }
        }
    }

    public List<Arena.CartaEnMapa> obtenerObjetivos(CartaEnMapa atacante) {
        List<Arena.CartaEnMapa> objetivos = new ArrayList<>();
        int rango = atacante.getCarta().getRangoNumerico();
        int ax = atacante.getX();
        int ay = atacante.getY();
        int jugadorActual = atacante.getJugador();
        int jugadorEnemigo = (jugadorActual == 1) ? 2 : 1;

        // Primero buscar unidades enemigas en rango
        for (Unidad unidad : unidades) {
            // Si la unidad está muerta, es el atacante o es del mismo jugador, ignorar
            if (unidad.getEstado() == Unidad.Estado.MUERTO ||
                    (unidad.getX() == ax && unidad.getY() == ay) ||
                    unidad.getJugador() == jugadorActual)
                continue;

            int dx = Math.abs(ax - unidad.getX());
            int dy = Math.abs(ay - unidad.getY());

            // Distancia Chebyshev: dentro del cuadrado centrado
            if (Math.max(dx, dy) <= rango) {
                objetivos.add(new CartaEnMapa(unidad.getCarta(), unidad.getX(), unidad.getY(), jugadorEnemigo));
            }
        }

        // Si no hay unidades, buscar torres enemigas
        if (objetivos.isEmpty()) {
            int mitadArena = ANCHO / 2;
            boolean isIzquierda = ax < mitadArena;

            // Primero intentar encontrar la torre princesa más cercana
            Torre torreObjetivo = null;
            double distanciaMinima = Double.MAX_VALUE;

            for (Torre t : torres) {
                // Solo considerar torres del enemigo
                if (t.getJugador() != jugadorEnemigo)
                    continue;

                // Si es princesa y está en el lado correcto
                if (t.getTipo() == TipoCelda.TORRE_PRINCESA &&
                        (isIzquierda == (t.getX() < mitadArena))) {
                    double dist = Math.sqrt(Math.pow(ax - t.getX(), 2) + Math.pow(ay - t.getY(), 2));
                    if (dist < distanciaMinima) {
                        distanciaMinima = dist;
                        torreObjetivo = t;
                    }
                }
            }

            // Si no encontramos torre princesa, ir por la torre del rey
            if (torreObjetivo == null) {
                for (Torre t : torres) {
                    if (t.getJugador() == jugadorEnemigo && t.getTipo() == TipoCelda.TORRE_REY) {
                        torreObjetivo = t;
                        break;
                    }
                }
            }

            if (torreObjetivo != null) {
                objetivos.add(new CartaEnMapa(torreObjetivo.getCarta(),
                        torreObjetivo.getX(), torreObjetivo.getY(), jugadorEnemigo));
            }
        }

        return objetivos;
    }

    /**
     * Obtiene la lista de puentes en el mapa
     */
    public List<Punto> getPuentes() {
        List<Punto> puentes = new ArrayList<>();
        for (int y = 0; y < ALTO; y++) {
            for (int x = 0; x < ANCHO; x++) {
                if (grid[y][x].getTipo() == TipoCelda.PUENTE) {
                    puentes.add(new Punto(x, y));
                }
            }
        }
        return puentes;
    }

    /**
     * Encuentra el puente más cercano a una posición
     */
    public Punto encontrarPuenteMasCercano(int x, int y) {
        List<Punto> puentes = getPuentes();
        Punto puenteMasCercano = null;
        double distanciaMinima = Double.MAX_VALUE;

        for (Punto puente : puentes) {
            double distancia = Math.sqrt(Math.pow(x - puente.x, 2) + Math.pow(y - puente.y, 2));
            if (distancia < distanciaMinima) {
                distanciaMinima = distancia;
                puenteMasCercano = puente;
            }
        }

        return puenteMasCercano;
    }

    /**
     * Verifica si una unidad ya cruzó el puente (está en el lado enemigo)
     */
    public boolean yaCruzastePuente(Unidad unidad) {
        if (unidad.getJugador() == 1) {
            // Jugador 1 cruza el puente si está en Y >= 17 (después del río)
            return unidad.getY() >= 17;
        } else {
            // Jugador 2 cruza el puente si está en Y <= 14 (antes del río)
            return unidad.getY() <= 14;
        }
    }

    /**
     * Elimina una unidad de la arena
     */
    public void eliminarUnidad(Unidad unidad) {
        unidades.remove(unidad);
        // También eliminar de cartasActivas si existe
        cartasActivas.removeIf(cem -> cem.getX() == unidad.getX() &&
                cem.getY() == unidad.getY() &&
                cem.getCarta().equals(unidad.getCarta()));

        // Liberar la celda del grid
        if (unidad.getX() >= 0 && unidad.getX() < ANCHO &&
                unidad.getY() >= 0 && unidad.getY() < ALTO) {
            grid[unidad.getY()][unidad.getX()].setCarta(null);
        }

        System.out.println("Unidad " + unidad.getCarta().getNombre() + " eliminada de [" +
                unidad.getX() + "," + unidad.getY() + "]");
    }

    /**
     * Actualiza la ocupación de una unidad en el grid
     */
    public void actualizarOcupacion(Unidad unidad, int nuevaX, int nuevaY) {
        int xAnterior = unidad.getX();
        int yAnterior = unidad.getY();

        // Limpiar posición anterior del grid COMPLETAMENTE
        if (xAnterior >= 0 && xAnterior < ANCHO &&
                yAnterior >= 0 && yAnterior < ALTO) {
            grid[yAnterior][xAnterior].setCarta(null);
        }

        // Actualizar carta en mapa si existe
        for (CartaEnMapa cem : cartasActivas) {
            if (cem.getCarta().equals(unidad.getCarta()) &&
                    cem.getX() == xAnterior && cem.getY() == yAnterior) {
                cem.x = nuevaX;
                cem.y = nuevaY;
                break;
            }
        }

        // Marcar nueva posición (solo si no es río o torre)
        if (nuevaX >= 0 && nuevaX < ANCHO && nuevaY >= 0 && nuevaY < ALTO) {
            Celda celda = grid[nuevaY][nuevaX];
            if (celda.getTipo() == TipoCelda.VACIA || celda.getTipo() == TipoCelda.PUENTE) {
                celda.setCarta(unidad.getCarta());
            }
        }

        // Forzar limpieza de cualquier rastro en la posición anterior
        if (xAnterior != nuevaX || yAnterior != nuevaY) {
            // Asegurar que no quede nada en la posición anterior
            if (xAnterior >= 0 && xAnterior < ANCHO && yAnterior >= 0 && yAnterior < ALTO) {
                grid[yAnterior][xAnterior].setCarta(null);
            }
        }
    }
}
