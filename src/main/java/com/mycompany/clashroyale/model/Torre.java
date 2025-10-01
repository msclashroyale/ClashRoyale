/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.clashroyale.model;

public class Torre {
    private int x, y;
    private TipoCelda tipo;
    private int jugador; // 1 o 2
    private int vida;
    private Carta carta;

    public Torre(int x, int y, TipoCelda tipo, int jugador) {
        this.x = x;
        this.y = y;
        this.tipo = tipo;
        this.jugador = jugador;

        // Inicializar stats según el tipo
        if (tipo == TipoCelda.TORRE_REY) {
            vida = 2400;
            carta = new Carta("Torre del Rey", 0, "Estructura", 50, 2400,
                    "4.0", "Inmóvil", "T", "Individual", 50, "torre_rey.png");
        } else {
            vida = 1400;
            carta = new Carta("Torre Princesa", 0, "Estructura", 45, 1400,
                    "7.5", "Inmóvil", "T", "Individual", 45, "torre_princesa.png");
        }
    }

    // Getters
    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public TipoCelda getTipo() {
        return tipo;
    }

    public int getJugador() {
        return jugador;
    }

    public int getVida() {
        return vida;
    }

    public Carta getCarta() {
        return carta;
    }

    public void recibirDaño(int cantidad) {
        vida = Math.max(0, vida - cantidad);
    }
}
