# Módulo Android: Consulta de Clima con Kotlin Coroutines

## 1. Breve análisis sobre threads y evolución en Android

En Android, los threads permiten ejecutar tareas en paralelo al hilo principal (Main Thread), evitando que la interfaz gráfica (UI) se congele. Tradicionalmente, se usaban mecanismos como:
- **AsyncTask**: Permitía ejecutar tareas en background y actualizar la UI al terminar, pero era propenso a fugas de memoria y difícil de manejar en ciclos de vida complejos.
- **Services**: Ejecutan tareas en segundo plano, pero son más adecuados para operaciones prolongadas o independientes de la UI.

Hoy, la solución recomendada es **Kotlin Coroutines**, que simplifica la concurrencia, es más segura respecto al ciclo de vida y permite un código más legible y eficiente.

## 2. Descripción del módulo desarrollado

Este módulo de app Android:
- Consulta datos de clima simulados (y reales si hay ubicación disponible).
- Utiliza **Kotlin Coroutines** para separar correctamente las tareas de UI y de background.
- Demuestra el uso de las palabras clave:
  - `launch`: Para iniciar una coroutine desde el ViewModel.
  - `async` y `await`: (Puedes agregar una consulta paralela si deseas demostrarlo explícitamente).
  - `withContext`: Para cambiar entre el Main Thread y el IO Thread.
- Maneja un **Job** asociado al ciclo de vida de la actividad (o ViewModel), cancelando tareas automáticamente al destruirse.
- Refleja el inicio y fin de la carga con una **ProgressBar** porcentual y animación GIF.

## 3. Prevención de bloqueo de la interfaz y eficiencia

La solución evita el bloqueo de la UI porque:
- Todas las operaciones pesadas (como obtener la ubicación o simular la consulta de clima) se ejecutan en hilos de background usando `withContext(Dispatchers.IO)`.
- Solo las actualizaciones de la interfaz se hacen en el Main Thread.
- El uso de coroutines y LiveData garantiza que la UI se actualice de forma reactiva y eficiente.
- El Job del ViewModel o Activity se cancela automáticamente, evitando fugas de memoria.

## Ejemplo de uso de coroutines en el módulo

```kotlin
viewModelScope.launch {
    val resultado = withContext(Dispatchers.IO) {
        // Consulta de clima simulada o real
    }
    // Actualización de la UI
}
```

## Requisitos cumplidos
- Consulta de datos de clima (simulado y real)
- Uso de coroutines (`launch`, `withContext`)
- Manejo correcto de Main y Background Thread
- Job asociado al ciclo de vida
- Barra de progreso porcentual en la UI
- Prevención de bloqueo de la interfaz

