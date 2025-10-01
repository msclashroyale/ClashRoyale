# Guía de Desarrollo

## Configuración del Entorno

1. **Requisitos**

   - JDK 24+
   - NetBeans IDE
   - Git (opcional)

2. **Configuración del Proyecto**
   ```bash
   git clone <repositorio>
   cd ClashRoyale
   ```

## Estructura de Paquetes

```
com.mycompany.clashroyale
├── model/         # Lógica de negocio
├── ui/           # Interfaz de usuario
└── ClashRoyale   # Clase principal
```

## Guías de Desarrollo

### 1. Añadir Nueva Carta

1. Crear constantes en `Carta.java`
2. Añadir imagen en `/imagenes`
3. Configurar estadísticas
4. Actualizar `ClashRoyale.java`

### 2. Modificar Comportamiento de Unidades

1. Editar `Unidad.java`
2. Ajustar lógica de movimiento/ataque
3. Actualizar visualización

### 3. Añadir Nuevo Tipo de Celda

1. Agregar tipo en `TipoCelda.java`
2. Actualizar lógica en `Arena.java`
3. Modificar renderizado

## Convenciones de Código

1. **Nombrado**

   - Clases: PascalCase
   - Métodos/Variables: camelCase
   - Constantes: SNAKE_CASE

2. **Documentación**

   - JavaDoc en clases públicas
   - Comentarios en métodos complejos
   - Explicar algoritmos importantes

3. **Organización**
   - Un archivo por clase
   - Paquetes por funcionalidad
   - Separación modelo/vista

## Pruebas

1. **Unitarias**

   - JUnit para lógica de negocio
   - Mockito para dependencias

2. **Integración**
   - Probar flujos completos
   - Verificar interacciones

## Depuración

1. **Logs**

   - Usar System.out para desarrollo
   - Información relevante
   - Nivel de detalle apropiado

2. **Herramientas**
   - Depurador de NetBeans
   - Inspección de variables
   - Puntos de interrupción
