# HOGAR — proyecto Android

Proyecto Android nativo para conectarse a una cámara IP compatible con ONVIF/PTZ y reproducir una URL RTSP.

## Contenido
- Inicio local con usuario `@familia` y contraseña creada en el primer acceso.
- Configuración de IP/host, puerto ONVIF y credenciales de la cámara.
- Consulta ONVIF `GetProfiles`.
- Controles PTZ: arriba, abajo, izquierda, derecha, detener y zoom.
- Reproductor RTSP basado en AndroidX Media3.
- GitHub Actions para generar un APK de depuración.

## Compilar en GitHub
1. Descomprime este ZIP.
2. Sube el contenido de la carpeta `HOGAR_Android_CORREGIDO` al nivel raíz del repositorio (no subas el ZIP dentro del repositorio).
3. Confirma los cambios en la rama `main`.
4. Abre **Actions** → **Build HOGAR APK**.
5. Espera a que el trabajo termine en verde.
6. Abre la ejecución y descarga el artefacto **HOGAR-apk**.

## Configuración
- El teléfono y la cámara normalmente deben estar conectados a la misma red Wi-Fi.
- Introduce la dirección IP, puerto, usuario y contraseña ONVIF reales de la cámara.
- La URL RTSP depende del fabricante y del modelo.
- Los endpoints `/onvif/media_service` y `/onvif/ptz_service` son rutas comunes, pero no universales.
- La compatibilidad de ONVIF/PTZ depende del firmware y de los servicios habilitados en la cámara.

## Requisitos
- JDK 17, Gradle 8.9 y Android SDK con plataforma 35.

## Seguridad y límites
La contraseña de acceso local se guarda en preferencias privadas de la aplicación; esta pantalla no sustituye la seguridad del dispositivo. No publiques credenciales de la cámara ni contraseñas en el repositorio. La comunicación HTTP sin TLS está habilitada para permitir cámaras locales que exponen ONVIF por HTTP. Esta versión aún debe probarse con el modelo real de cámara; no se afirma que ONVIF/PTZ funcione con todos los fabricantes.
