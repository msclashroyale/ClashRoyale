package com.mycompany.clashroyale.model;

import java.util.*;

public class AStar {

    private static class Node {
        final int x, y;
        double g; // cost from start
        double f; // g + h
        Node parent;

        Node(int x, int y, double g, double f, Node parent) {
            this.x = x;
            this.y = y;
            this.g = g;
            this.f = f;
            this.parent = parent;
        }

        Punto toPunto() {
            return new Punto(x, y);
        }
    }

    /**
     * Busca ruta usando A* sobre la malla de la arena.
     * Devuelve lista de puntos desde inicio hasta destino inclusive, o null si no
     * hay ruta.
     */
    public static List<Punto> buscarRuta(Arena arena, Punto inicio, Punto destino) {
        if (inicio == null || destino == null)
            return null;

        // Si inicio == destino, devolver lista con el punto
        if (inicio.x == destino.x && inicio.y == destino.y) {
            return Collections.singletonList(new Punto(inicio.x, inicio.y));
        }

        Celda[][] grid = arena.getGrid();
        int ancho = Arena.ANCHO;
        int alto = Arena.ALTO;

        // Verificar puntos dentro de mapa
        if (inicio.x < 0 || inicio.x >= ancho || inicio.y < 0 || inicio.y >= alto)
            return null;
        if (destino.x < 0 || destino.x >= ancho || destino.y < 0 || destino.y >= alto)
            return null;

        // Bloquear celdas de tipo RIO (a menos que sean PUENTE) y torres
        if (!esCeldawalkable(grid, destino.x, destino.y)) {
            return null;
        }

        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingDouble(n -> n.f));
        Map<String, Double> gScore = new HashMap<>();
        Map<String, Node> allNodes = new HashMap<>();

        Node start = new Node(inicio.x, inicio.y, 0, heuristica(inicio, destino), null);
        open.add(start);
        gScore.put(key(inicio.x, inicio.y), 0.0);
        allNodes.put(key(inicio.x, inicio.y), start);

        int[][] dirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };

        while (!open.isEmpty()) {
            Node current = open.poll();

            if (current.x == destino.x && current.y == destino.y) {
                // Reconstruir camino
                List<Punto> path = new ArrayList<>();
                Node it = current;
                while (it != null) {
                    path.add(new Punto(it.x, it.y));
                    it = it.parent;
                }
                Collections.reverse(path);
                return path;
            }

            for (int[] d : dirs) {
                int nx = current.x + d[0];
                int ny = current.y + d[1];

                if (nx < 0 || nx >= ancho || ny < 0 || ny >= alto)
                    continue;
                if (!esCeldawalkable(grid, nx, ny))
                    continue;

                double tentativeG = current.g + 1.0; // costo uniforme por tile
                String k = key(nx, ny);
                double bestG = gScore.getOrDefault(k, Double.POSITIVE_INFINITY);
                if (tentativeG < bestG) {
                    double f = tentativeG + heuristica(new Punto(nx, ny), destino);
                    Node neighbor = new Node(nx, ny, tentativeG, f, current);
                    gScore.put(k, tentativeG);
                    open.add(neighbor);
                    allNodes.put(k, neighbor);
                }
            }
        }

        // No se encontró ruta
        return null;
    }

    private static double heuristica(Punto a, Punto b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y); // Manhattan
    }

    private static String key(int x, int y) {
        return x + "," + y;
    }

    private static boolean esCeldawalkable(Celda[][] grid, int x, int y) {
        Celda c = grid[y][x];
        if (c == null)
            return false;
        TipoCelda tipo = c.getTipo();
        // Bloquear ríos
        if (tipo == TipoCelda.RIO)
            return false;
        // PUENTE es walkable
        // Bloquear torres (no se camina sobre torres)
        if (tipo == TipoCelda.TORRE_PRINCESA || tipo == TipoCelda.TORRE_REY)
            return false;
        // Dejar el resto caminable
        return true;
    }
}
