# Catálogo UV

Aplicación Android nativa inspirada en el OPAC Koha de la Universidad Veracruzana, desarrollada 100 % offline con Kotlin, Jetpack Compose, Material 3, Room (KSP), Navigation Compose y arquitectura MVVM.

## Funcionalidades principales

- **Splash y Login**: pantalla de bienvenida e inicio de sesión local.
- **Inicio**: barra de búsqueda con selector de índice y biblioteca, carrusel de nuevas adquisiciones y accesos rápidos.
- **Búsqueda avanzada**: constructor booleano (`y`, `o`, `no`), filtro por tipo de ítem, biblioteca, disponibilidad, rango de años y ordenamiento.
- **Resultados y facetas**: filtrado dinámico mediante panel de facetas, chips removibles y resaltado de términos.
- **Detalle del registro**: ficha bibliográfica con enlaces tocables, existencias por biblioteca y exportación/compartición en BibTeX.
- **Recursos**: exploración por tipo de material, directorio de bibliotecas y guía de uso del catálogo.
- **Historial**: registro persistido en Room para repetir búsquedas o limpiar el historial.
- **Contacto**: formulario de envío por correo y calificación con estrellas.

## Usuario de prueba

- **Correo**: `demo@uv.mx`
- **Contraseña**: `Demo1234`

## Cómo compilar y probar

```bash
# Compilar el APK de depuración
./gradlew assembleDebug

# Ejecutar pruebas unitarias
./gradlew testDebugUnitTest
```

El APK generado se ubica en:

`app/build/outputs/apk/debug/app-debug.apk`
