package com.mycompany.clashroyale;

import com.mycompany.clashroyale.model.*;
import com.mycompany.clashroyale.ui.ClashRoyaleFrame;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class ClashRoyale {
        public static void main(String[] args) {
                List<Carta> todasLasCartas = new ArrayList<>();

                todasLasCartas.add(new Carta("Gigante", 5, "Tropa", 120, 2000, "1", "Lenta", "Estructuras",
                                "Individual", 80,
                                "imagenes/Giant.png"));
                todasLasCartas.add(new Carta("Caballero", 3, "Tropa", 75, 660, "1", "Media", "T", "Individual", 75,
                                "imagenes/Knight.png"));
                todasLasCartas
                                .add(new Carta("Valquiria", 4, "Tropa", 120, 880, "1", "Media", "T", "Área", 120,
                                                "imagenes/Valk.png"));
                todasLasCartas.add(
                                new Carta("Mini P.E.K.K.A", 4, "Tropa", 340, 600, "1", "Lenta", "T", "Individual", 226,
                                                "imagenes/MP.png"));
                todasLasCartas.add(new Carta("Príncipe", 5, "Tropa", 220, 1100, "1", "Media", "T", "Individual", 146,
                                "imagenes/Prince.png"));
                todasLasCartas.add(new Carta("P.E.K.K.A", 7, "Tropa", 510, 2600, "1", "Lenta", "T", "Individual", 255,
                                "imagenes/PEKKA.png"));
                todasLasCartas.add(new Carta("Mosquetera", 4, "Tropa", 100, 340, "6", "Media", "T+A", "Individual", 91,
                                "imagenes/Musk.png"));
                todasLasCartas
                                .add(new Carta("Mago", 5, "Tropa", 130, 340, "5", "Media", "T+A", "Área", 65,
                                                "imagenes/Wiz.png"));
                todasLasCartas.add(new Carta("Mago de Hielo", 3, "Tropa", 63, 590, "5", "Media", "T+A", "Área", 42,
                                "imagenes/Mago_de_hielo.png"));
                todasLasCartas.add(new Carta("Arqueras", 3, "Tropa", 33, 125, "5", "Media", "T+A", "Individual", 41,
                                "imagenes/Arqueras.png"));
                todasLasCartas.add(
                                new Carta("Bárbaros", 5, "Tropa", 75, 300, "1", "Media", "T", "Individual", 62,
                                                "imagenes/Barbs.png"));
                todasLasCartas.add(new Carta("Ejército de Esqueletos", 3, "Tropa", 51, 51, "1", "Rápida", "T",
                                "Individual", 51,
                                "imagenes/Skarmy.png"));
                todasLasCartas.add(
                                new Carta("Bebé Dragón", 4, "Tropa", 100, 800, "4", "Media", "T+A", "Área", 62,
                                                "imagenes/BabyD.png"));
                todasLasCartas.add(new Carta("Globo Bombástico", 5, "Tropa", 600, 1050, "1", "Lenta", "Estructuras",
                                "Individual", 200, "imagenes/Balloon.png"));
                todasLasCartas.add(new Carta("Cañón", 3, "Estructura", 75, 740, "5", "Estático", "T", "Individual", 75,
                                "imagenes/Cannon.png"));
                todasLasCartas.add(
                                new Carta("Tesla", 4, "Estructura", 80, 800, "5", "Estático", "T+A", "Individual", 80,
                                                "imagenes/Tesla.png"));
                todasLasCartas.add(new Carta("Mortero", 4, "Estructura", 120, 600, "11", "Estático", "T", "Área", 40,
                                "imagenes/Mortar.png"));
                todasLasCartas.add(new Carta("Torre Infernal", 5, "Estructura", -1, 950, "6", "Estático", "T+A",
                                "Individual",
                                -1, "imagenes/torreinfernal.png"));
                todasLasCartas.add(
                                new Carta("Ballesta", 6, "Estructura", 26, 850, "11", "Estático", "T", "Individual", 60,
                                                "imagenes/ballesta.png"));
                todasLasCartas.add(new Carta("Choza de Duendes", 5, "Estructura", -1, 1100, "1", "Estático", "Área",
                                "Invocación", -1, "imagenes/chozaduendes.png"));
                todasLasCartas
                                .add(new Carta("Flechas", 3, "Hechizo", 144, -1, "18", "-", "T+A", "Área", -1,
                                                "imagenes/flechas.png")); // cubre
                                                                          // toda
                                                                          // columna
                todasLasCartas.add(new Carta("Bola de Fuego", 4, "Hechizo", 325, -1, "3", "-", "T+A", "Área", -1,
                                "imagenes/boladefuego.png"));
                todasLasCartas
                                .add(new Carta("Cohete", 6, "Hechizo", 700, -1, "2", "-", "T+A", "Área", -1,
                                                "imagenes/cohete.png"));
                todasLasCartas.add(
                                new Carta("Descarga (Zap)", 2, "Hechizo", 75, -1, "2", "-", "T+A", "Área", -1,
                                                "imagenes/Zap.png"));
                // 🔹 Mazo del jugador 1 (ejemplo: primeras 8 cartas)

                // Crear jugadores
                Jugador jugador1 = new Jugador("Jugador 1", 10, 2500, new Baraja(todasLasCartas));
                Jugador jugador2 = new Jugador("Jugador 2", 12, 3200, new Baraja(todasLasCartas));

                // Crear partida con la arena incluida
                Partida partida = new Partida(jugador1, jugador2);

                // Agregar algunas cartas iniciales para testing
                Arena arena = partida.getArena();

                // Jugador 1 - algunas tropas en la parte inferior
                arena.colocarCarta(todasLasCartas.get(1), 5, 10); // Caballero
                arena.colocarCarta(todasLasCartas.get(4), 12, 8); // Príncipe

                // Jugador 2 - algunas tropas en la parte superior
                arena.colocarCarta(todasLasCartas.get(0), 5, 25); // Gigante
                arena.colocarCarta(todasLasCartas.get(2), 12, 22); // Valquiria

                // Lanzar la UI
                SwingUtilities.invokeLater(() -> {
                        ClashRoyaleFrame frame = new ClashRoyaleFrame(partida);
                        frame.setVisible(true);

                        // Iniciar la partida automáticamente después de un breve delay
                        Timer timer = new Timer(2000, e -> {
                                partida.iniciar();
                                System.out.println(
                                                "¡Partida iniciada! El algoritmo de movimiento y combate está activo.");
                                System.out.println("Cartas iniciales colocadas para testing.");
                        });
                        timer.setRepeats(false);
                        timer.start();
                });
        }
}
