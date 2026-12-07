# HOGAR 2.0 — Android

Proyecto Android nativo para una cámara IP. Esta entrega remodela la interfaz de inicio y la pantalla de conexión/cámara, conservando la base existente de ONVIF/PTZ y reproducción RTSP.

## Interfaz remodelada
- Panel oscuro con acentos verde menta.
- Estado visual del modo de vigilancia.
- Tarjeta de cámara V380 y acceso a la vista de conexión.
- Panel independiente de controles PTZ.
- Secciones de alertas y grabaciones.
- Pantalla de conexión con campos y botones adaptados al nuevo diseño.

## Funciones que siguen dependiendo de la cámara
- Conexión ONVIF y consulta de perfiles.
- Movimiento PTZ y zoom.
- Reproducción RTSP con la URL real de la cámara.

## Pendiente de integrar y probar
El interruptor de vigilancia actual solo guarda el estado visual local; no activa por sí mismo un sensor físico. La detección de movimiento, notificaciones automáticas, grabación por evento e historial real todavía no están implementados. La compatibilidad de ONVIF/PTZ y RTSP debe probarse con el modelo y firmware concretos de la V380.

## Red
El teléfono y la cámara deben estar normalmente en la misma red Wi-Fi. `192.168.123.1` es la dirección del router indicada durante la configuración, no debe introducirse como IP de la cámara salvo que la cámara tenga realmente esa dirección. Hay que consultar la IP asignada a la cámara.

## Compilación
Requisitos: Android SDK con plataforma 35, JDK compatible con Android Gradle Plugin y Gradle compatible con la versión del plugin declarada en `build.gradle`.

No se incluye una APK compilada en esta entrega. Primero hay que configurar la ruta del Android SDK en Termux o compilar mediante GitHub Actions.

## Seguridad
No publiques credenciales de la cámara ni contraseñas personales. La contraseña de acceso local se guarda en preferencias privadas de la aplicación.
