Markdown
# Avengers: Doomsday — Base Táctica de Reclutas (CRUD Android)

Aplicación nativa de Android desarrollada en **Kotlin** y **Jetpack Compose** para la gestión táctica de héroes y variantes del multiverso, con almacenamiento local persistente y soporte completo sin conexión a internet (*offline-first*).

## Funcionalidades principales
* **Operaciones CRUD completas:** Registro, listado reactivo, edición y eliminación de reclutas con diálogo de confirmación.
* **Persistencia local con Room Database:** Almacenamiento estructurado mediante `HeroeEntity`, `HeroeDao`, `HeroeRepository` y `DoomsdayDatabase`.
* **Avatares locales persistentes:** Selección de fotografías desde el dispositivo copiadas al almacenamiento interno de la app (`filesDir`) mediante `AvatarHeroe`, garantizando disponibilidad sin conexión y con respaldo automático de iniciales.
* **Validaciones de formulario:** Control de campos obligatorios, validación de rango numérico (1–100) y alertas visuales inmediatas.
* **Interfaz temática personalizada:** Diseño oscuro inspirado en *Latveria / Doctor Doom* con indicadores dinámicos de estado operativo y nivel de poder.

## Arquitectura y tecnologías
* **Lenguaje:** Kotlin
* **Interfaz de usuario:** Jetpack Compose + Material Design 3
* **Arquitectura:** MVVM (`StateFlow`, `ViewModel`, `Repository`)
* **Base de datos local:** Room (SQLite) + KSP
* **Navegación:** Navigation Compose
