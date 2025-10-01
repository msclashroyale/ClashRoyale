package com.mycompany.clashroyale.model;

public class Unidad {
    private Carta carta;
    private int x, y;
    private int vida;
    private int velocidadTiles; // Velocidad en tiles por movimiento
    private int ataqueCooldown; // Tiempo entre ataques en ticks
    private int cooldown; // Cooldown actual
    private int ticksHastaMover; // Ticks restantes hasta próximo movimiento
    private int espacio; // Espacio que ocupa (1 para 1x1, 2 para 2x2)
    private Unidad objetivo;
    private Torre objetivoTorre; // Para cuando ataca a una torre
    private Punto objetivoPuente; // Objetivo de puente cuando no hay enemigos
    private Estado estado;
    private int jugador; // 1 o 2

    public enum Estado {
        BUSCANDO_OBJETIVO,
        ATACANDO,
        MUERTO
    }

    public Unidad(Carta carta, int x, int y) {
        this.carta = carta;
        this.x = x;
        this.y = y;
        this.vida = carta.getVida();
        this.velocidadTiles = convertirVelocidad(carta.getVelocidad());
        this.ataqueCooldown = calcularCooldownAtaque(carta);
        this.cooldown = 0;
        this.ticksHastaMover = 0;
        this.espacio = 1; // Por defecto 1x1
        this.estado = Estado.BUSCANDO_OBJETIVO;
    }

    private int convertirVelocidad(String velocidad) {
        return switch (velocidad.toLowerCase()) {
            case "muy lenta" -> 1;
            case "lenta" -> 2;
            case "media" -> 3;
            case "rápida" -> 4;
            case "muy rápida" -> 5;
            default -> 2;
        };
    }

    private int calcularCooldownAtaque(Carta carta) {
        // Si tenemos DPS definido, usarlo para calcular el cooldown exacto
        if (carta.getDañoPorSegundo() > 0) {
            return Math.max(1, (int) (10 * carta.getDanio() / carta.getDañoPorSegundo()));
        }

        // Si no, usar valores por defecto según tipo y velocidad
        return switch (carta.getTipo().toLowerCase()) {
            case "tropa" -> {
                if (carta.getRango().toLowerCase().contains("cuerpo a cuerpo")) {
                    // Unidades cuerpo a cuerpo
                    yield switch (carta.getVelocidad().toLowerCase()) {
                        case "muy rápida" -> 8; // 0.8 segundos
                        case "rápida" -> 10; // 1.0 segundos
                        case "media" -> 12; // 1.2 segundos
                        case "lenta" -> 15; // 1.5 segundos
                        case "muy lenta" -> 18; // 1.8 segundos
                        default -> 12; // Default: media
                    };
                } else {
                    // Unidades a distancia
                    yield switch (carta.getVelocidad().toLowerCase()) {
                        case "muy rápida" -> 12; // 1.2 segundos
                        case "rápida" -> 15; // 1.5 segundos
                        case "media" -> 18; // 1.8 segundos
                        case "lenta" -> 20; // 2.0 segundos
                        case "muy lenta" -> 25; // 2.5 segundos
                        default -> 18; // Default: media
                    };
                }
            }
            case "estructura" -> {
                if (carta.getNombre().toLowerCase().contains("torre")) {
                    yield 10; // Torres: 1 segundo
                } else {
                    yield 15; // Otras estructuras: 1.5 segundos
                }
            }
            case "hechizo" -> 5; // Hechizos: 0.5 segundos entre ticks de daño
            default -> 10; // Por defecto: 1 segundo
        };
    }

    public void actualizar(Arena arena) {
        if (estado == Estado.MUERTO)
            return;

        switch (estado) {
            case BUSCANDO_OBJETIVO -> buscarObjetivo(arena);
            case ATACANDO -> atacar();
            case MUERTO -> {
                // No hacer nada si está muerto
            }
        }
    }

    private void buscarObjetivo(Arena arena) {
        // Resetear objetivos actuales
        objetivo = null;
        objetivoTorre = null;
        double distanciaMinima = Double.MAX_VALUE;
        double rangoAtaque = obtenerRangoAtaque();

        // Buscar unidades enemigas en rango de ataque
        for (Unidad unidad : arena.getUnidades()) {
            if (unidad == this || unidad.getJugador() == this.jugador ||
                    unidad.getVida() <= 0 || !esObjetivoValido(unidad))
                continue;

            double distancia = calcularDistancia(unidad);
            if (distancia <= rangoAtaque && distancia < distanciaMinima) {
                distanciaMinima = distancia;
                objetivo = unidad;
            }
        }

        // Si encontramos objetivo en rango, atacar inmediatamente
        if (objetivo != null) {
            estado = Estado.ATACANDO;
            return;
        }

        // Buscar torres en rango de ataque
        distanciaMinima = Double.MAX_VALUE;
        int mitadArena = Arena.ANCHO / 2;
        boolean isIzquierda = x < mitadArena;

        for (Torre torre : arena.getTorres()) {
            if (torre.getJugador() == this.jugador || torre.getVida() <= 0)
                continue;

            double distancia = calcularDistancia(torre);
            if (distancia <= rangoAtaque) {
                // Priorizar torres princesa sobre torre del rey
                double prioridad = distancia;
                if (torre.getTipo() == TipoCelda.TORRE_PRINCESA) {
                    // Bonus para torres princesa en el mismo carril
                    if (isIzquierda == (torre.getX() < mitadArena)) {
                        prioridad -= 2;
                    }
                }

                if (prioridad < distanciaMinima) {
                    distanciaMinima = prioridad;
                    objetivoTorre = torre;
                    objetivo = null;
                }
            }
        }

        // Si encontramos torre en rango, atacar
        if (objetivoTorre != null) {
            estado = Estado.ATACANDO;
        } else {
            estado = Estado.BUSCANDO_OBJETIVO;
        }
    }

    private double calcularDistancia(Torre torre) {
        int dx = torre.getX() - x;
        int dy = torre.getY() - y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    private boolean esObjetivoValido(Unidad unidad) {
        String tipoObjetivo = carta.getObjetivo().toLowerCase();
        if (unidad.getVida() <= 0)
            return false;

        return switch (tipoObjetivo) {
            case "t" -> true; // Ataca cualquier tropa
            case "t+a" -> true; // Ataca tropas y aire
            case "estructuras" -> unidad.getCarta().getTipo().equals("Estructura");
            default -> false;
        };
    }

    private void atacar() {
        // Si no hay ningún objetivo, buscar nuevo
        if (objetivo == null && objetivoTorre == null) {
            estado = Estado.BUSCANDO_OBJETIVO;
            return;
        }

        // Verificar rango de ataque y calcular distancia
        double rangoAtaque = obtenerRangoAtaque();
        double distancia;
        boolean puedeAtacar = false;
        String nombreObjetivo = "";
        int vidaRestante = 0;

        if (objetivoTorre != null) {
            // Atacando a una torre
            distancia = calcularDistancia(objetivoTorre);
            if (distancia <= rangoAtaque) {
                puedeAtacar = true;
                nombreObjetivo = objetivoTorre.getCarta().getNombre();
                vidaRestante = objetivoTorre.getVida();
            }
        } else if (objetivo != null && objetivo.getVida() > 0) {
            // Atacando a una unidad
            distancia = calcularDistancia(objetivo);
            if (distancia <= rangoAtaque) {
                puedeAtacar = true;
                nombreObjetivo = objetivo.getCarta().getNombre();
                vidaRestante = objetivo.getVida();
            }
        }

        // Si está fuera de rango, volver a moverse
        if (!puedeAtacar) {
            estado = Estado.BUSCANDO_OBJETIVO;
            return;
        }

        // Realizar ataque si no está en cooldown
        if (cooldown == 0) {
            int dañoBase = carta.getDanio();
            int dañoFinal = dañoBase;

            // Calcular daño con modificadores (área, tipo, etc)
            if (carta.getArea().equalsIgnoreCase("Área")) {
                dañoFinal = (int) (dañoBase * 0.8); // 80% del daño para ataques de área
            }

            // Aplicar el daño
            if (objetivoTorre != null) {
                objetivoTorre.recibirDaño(dañoFinal);
                if (objetivoTorre.getVida() <= 0) {
                    estado = Estado.BUSCANDO_OBJETIVO;
                    objetivoTorre = null;
                }
            } else {
                objetivo.recibirDaño(dañoFinal);
                if (objetivo.getVida() <= 0) {
                    estado = Estado.BUSCANDO_OBJETIVO;
                    objetivo = null;
                }
            }

            // Resetear cooldown y mostrar mensaje
            cooldown = ataqueCooldown;
            System.out.println("[Ataque] " + carta.getNombre() + "(J" + jugador + ") → " +
                    nombreObjetivo + ": " + dañoFinal + " daño" +
                    (carta.getArea().equalsIgnoreCase("Área") ? " (área)" : "") +
                    " | Vida restante: " + Math.max(0, vidaRestante - dañoFinal));
        } else {
            cooldown--;
        }
    }

    public void recibirDaño(int cantidad) {
        vida -= cantidad;
        if (vida <= 0) {
            estado = Estado.MUERTO;
            vida = 0;
        }
    }

    private double calcularDistancia(Unidad otra) {
        int dx = otra.getX() - x;
        int dy = otra.getY() - y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    private double obtenerRangoAtaque() {
        try {
            return Double.parseDouble(carta.getRango().replace(",", "."));
        } catch (NumberFormatException e) {
            return carta.getRango().toLowerCase().equals("cuerpo a cuerpo") ? 1.0 : 5.0;
        }
    }

    // Getters
    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getVida() {
        return vida;
    }

    public Carta getCarta() {
        return carta;
    }

    public Estado getEstado() {
        return estado;
    }

    public int getJugador() {
        return jugador;
    }

    public void setJugador(int jugador) {
        this.jugador = jugador;
    }

    // Getters y setters adicionales necesarios para el algoritmo
    public int getCooldown() {
        return cooldown;
    }

    public void setCooldown(int cooldown) {
        this.cooldown = cooldown;
    }

    public int getAtaqueCooldown() {
        return ataqueCooldown;
    }

    public void setAtaqueCooldown(int ataqueCooldown) {
        this.ataqueCooldown = ataqueCooldown;
    }

    public int getTicksHastaMover() {
        return ticksHastaMover;
    }

    public void setTicksHastaMover(int ticksHastaMover) {
        this.ticksHastaMover = ticksHastaMover;
    }

    public int getVelocidadTiles() {
        return velocidadTiles;
    }

    public void setVelocidadTiles(int velocidadTiles) {
        this.velocidadTiles = velocidadTiles;
    }

    public int getEspacio() {
        return espacio;
    }

    public void setEspacio(int espacio) {
        this.espacio = espacio;
    }

    public void setPosicion(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Unidad getObjetivo() {
        return objetivo;
    }

    public void setObjetivo(Unidad objetivo) {
        this.objetivo = objetivo;
    }

    public Punto getObjetivoPuente() {
        return objetivoPuente;
    }

    public void setObjetivoPuente(Punto objetivoPuente) {
        this.objetivoPuente = objetivoPuente;
    }
}