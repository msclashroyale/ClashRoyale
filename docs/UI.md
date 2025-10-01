# Documentación de la Interfaz de Usuario

## ClashRoyaleFrame

Principal componente de la interfaz gráfica que hereda de JFrame.

### Componentes Principales

1. **Panel de Arena**

   - Muestra el campo de batalla
   - Visualiza las unidades y torres
   - Renderiza el río y los puentes
   - Muestra las cartas en juego

2. **Sistema de Renderizado**
   - Las celdas se dibujan según su tipo
   - Las unidades se muestran con sus imágenes
   - Incluye barras de vida para las unidades
   - Actualización en tiempo real

### Ciclo de Juego

1. **Timer de Actualización**

   - Frecuencia: cada 500ms
   - Actualiza posiciones de unidades
   - Regenera elixir
   - Refresca la interfaz

2. **Renderizado de Unidades**
   - Carga imágenes desde el directorio
   - Escala imágenes al tamaño de celda
   - Muestra indicadores de estado
   - Maneja animaciones básicas

### Manejo de Recursos

1. **Sistema de Imágenes**

   - Carga flexible de imágenes
   - Búsqueda en múltiples ubicaciones
   - Caché de imágenes para rendimiento
   - Manejo de errores de carga

2. **Gestión de Memoria**
   - Limpieza de recursos no utilizados
   - Optimización de rendimiento
   - Control de memoria para imágenes

## Interacción con el Usuario

- Visualización de estado del juego
- Información de elixir disponible
- Estado de las torres
- Feedback visual de acciones
