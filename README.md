# Doble Toque Pantalla (simulado)

App Android (Kotlin) que **simula visualmente** apagar y encender la pantalla con doble toque, sin necesitar permisos de administrador de dispositivo.

## Cómo funciona

- Al iniciar el simulador aparece un pequeño cuadrito azul flotante (arrastrable) sobre cualquier app.
- **Doble toque sobre el cuadrito** → toda la pantalla se pone **negra** (tapa cualquier otra app, simulando "apagado").
- **Doble toque en cualquier parte de la pantalla negra** → vuelve a aparecer el cuadrito (simulando "encendido").

Es una simulación puramente visual mediante una ventana flotante en primer plano (`SYSTEM_ALERT_WINDOW`). La pantalla física del teléfono sigue encendida en todo momento; simplemente se cubre con un rectángulo negro que bloquea la vista y el toque de lo que hay debajo, imitando el efecto de apagar/encender.

## Por qué no se apaga la pantalla de verdad

Apagar la pantalla real requiere permisos de administrador de dispositivo y solo permite *bloquear* (lo que suele apagar el display), pero **nunca se puede volver a encender con un toque desde una app**, porque Android no entrega eventos táctiles a ninguna aplicación mientras la pantalla está realmente apagada. Por eso esta versión usa la simulación visual: así el doble toque funciona en los dos sentidos.

## Cómo compilar

### Opción A — Android Studio
1. Instala [Android Studio](https://developer.android.com/studio).
2. Abre esta carpeta (`DoubleTapScreen`) como proyecto existente.
3. Deja que Gradle sincronice (descargará dependencias automáticamente).
4. Conecta tu teléfono (con depuración USB activada) o usa un emulador.
5. Pulsa "Run" ▶️.

### Opción B — Compilar el APK en la nube con GitHub Actions (sin instalar nada)

Este proyecto ya incluye el workflow `.github/workflows/build.yml`, que compila el APK automáticamente en los servidores de GitHub cada vez que subes cambios.

1. Crea un repositorio nuevo y **vacío** en GitHub (por ejemplo `DoubleTapScreen`), sin añadir README ni licencia al crearlo.
2. En tu computadora, dentro de la carpeta descomprimida `DoubleTapScreen`, ejecuta:
   ```bash
   git init
   git add .
   git commit -m "Primer commit"
   git branch -M main
   git remote add origin https://github.com/TU_USUARIO/DoubleTapScreen.git
   git push -u origin main
   ```
3. Entra a tu repositorio en GitHub → pestaña **"Actions"**. Verás que el workflow "Build APK" se ejecuta solo (tarda 1-3 minutos).
4. Cuando termine (marca verde ✅), entra a esa ejecución y baja hasta **"Artifacts"**.
5. Descarga el archivo **`DoubleTapScreen-debug-apk`** (es un .zip que contiene el `app-debug.apk`).
6. Pasa ese `app-debug.apk` a tu teléfono (por USB, Drive, etc.) y ábrelo para instalarlo. Android puede pedirte permitir "instalar apps de orígenes desconocidos" la primera vez — es normal, actívalo solo para ese archivo.

También puedes lanzarlo manualmente sin hacer push: en la pestaña "Actions" → "Build APK" → botón **"Run workflow"**.

## Cómo usar la app

1. Abre la app.
2. Pulsa **"1. Conceder permiso de superposición"** y actívalo en los ajustes que se abren.
3. Pulsa **"2. Iniciar simulador"**. Aparecerá el cuadrito azul flotante.
4. Doble toque sobre el cuadrito → pantalla negra (simulando apagado).
5. Doble toque en la pantalla negra → vuelve el cuadrito (simulando encendido).
6. Para detener el simulador, usa el botón "Detener" en la notificación permanente.

## Estructura del proyecto

- `MainActivity.kt` — pantalla de configuración y permisos.
- `OverlayService.kt` — servicio en primer plano que dibuja el cuadrito flotante y la pantalla negra a pantalla completa, y alterna entre ambos con `GestureDetector` al detectar doble toque.

## Notas

- No se compiló aquí ningún `.apk` porque este entorno no tiene el SDK de Android; el proyecto está listo para compilar tal cual en Android Studio.
- Puedes cambiar el color/tamaño del cuadrito flotante en `OverlayService.kt` (variable `size` y `setBackgroundColor`).
- Si quieres que además apague/bloquee la pantalla real al mismo tiempo, se puede volver a añadir el uso de `DevicePolicyManager.lockNow()` (administrador de dispositivo) solo para el sentido "apagar" — el "encender" seguiría dependiendo del "Doble toque para activar" nativo del teléfono si lo tiene.
