package com.mycompany.clashroyale.model;

public class Punto {
    public final int x;
    public final int y;

    public Punto(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public double distanciaA(Punto otro) {
        int dx = otro.x - x;
        int dy = otro.y - y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public boolean equals(Object obj) {
        if (!(obj instanceof Punto))
            return false;
        Punto otro = (Punto) obj;
        return x == otro.x && y == otro.y;
    }

    public int hashCode() {
        return 31 * x + y;
    }

    public String toString() {
        return "(" + x + "," + y + ")";
    }
}