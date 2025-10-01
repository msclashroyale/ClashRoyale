# Clash Royale - Simulador

## Descripción General

Este proyecto es una implementación simplificada del juego Clash Royale, desarrollado en Java utilizando Swing para la interfaz gráfica. El juego simula las mecánicas básicas del Clash Royale original, incluyendo el sistema de cartas, elixir y combate.

## Estructura del Proyecto

```
ClashRoyale/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── mycompany/
│                   └── clashroyale/
│                       ├── model/
│                       │   ├── Arena.java
│                       │   ├── Baraja.java
│                       │   ├── Carta.java
│                       │   ├── Celda.java
│                       │   ├── Jugador.java
│                       │   ├── Partida.java
│                       │   ├── Puente.java
│                       │   ├── TipoCelda.java
│                       │   ├── Torre.java
│                       │   └── Unidad.java
│                       └── ui/
│                           └── ClashRoyaleFrame.java
└── imagenes/
    ├── arena.png
    ├── Arqueras.png
    ├── BabyD.png
    └── [otras imágenes...]
```

## Características Principales

1. Sistema de combate en tiempo real
2. Gestión de elixir y cartas
3. Movimiento y ataque de unidades
4. Sistema de torres y objetivos
5. Interfaz gráfica interactiva

## Requisitos del Sistema

- Java JDK 24 o superior
- IDE compatible con Java (NetBeans recomendado)
- Resolución de pantalla mínima: 720x1280

## Instalación y Ejecución

1. Clonar el repositorio
2. Abrir el proyecto en NetBeans
3. Compilar y ejecutar `ClashRoyale.java`

## Guía de Uso

1. Al iniciar, se crea una partida con dos jugadores
2. Cada jugador comienza con 5 de elixir
3. El elixir se regenera automáticamente
4. Las cartas se despliegan automáticamente en el campo
5. Las unidades buscan y atacan objetivos automáticamente
