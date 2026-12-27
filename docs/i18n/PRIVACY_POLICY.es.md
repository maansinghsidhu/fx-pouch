# Política de Privacidad — FXPouch

**Última actualización:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Dirección registrada:** 89 Queens Head Road, Birmingham, Reino Unido  
**ID de Paquete:** `com.northfield.fxpouch`

## 1. Almacenamiento Local Fuera de Línea
FXPouch está diseñado para funcionar completamente sin conexión. Todos los viajes, sobres de divisas, tipos de cambio personalizados, cálculos de cajeros y registros de gastos se almacenan localmente en su dispositivo dentro de una base de datos Room cifrada en reposo y preferencias DataStore.

## 2. Permisos Utilizados
- **Cámara (`android.permission.CAMERA`):** Se utiliza estrictamente cuando abre el escáner opcional Pro de recibos para fotografiar tickets de papel o recibos ATM. Las imágenes se procesan al momento y no se suben a menos que active la extracción por IA Gemini.
- **Internet (`android.permission.INTERNET`):** Se utiliza estrictamente para verificación opcional de Google Play Billing, extracción opcional con Gemini 2.5 Flash e inicio de sesión opcional con Google / Cloud Firestore.

## 3. Cuenta Opcional y Sincronización en la Nube
No necesita una cuenta para usar FXPouch. Si decide iniciar sesión con Google en **Ajustes y Bóveda en la Nube**, FXPouch utiliza Google Credential Manager y Firebase Authentication (inquilino aislado `fx-pouch-gikgq`) para autenticar su cuenta y almacenar su copia de seguridad en `/users/{uid}` en Cloud Firestore (`fx-pouch`). Ningún otro usuario puede leer ni escribir sus registros.

## 4. Extracción de Recibos por IA
Cuando pulsa explícitamente **Capturar y Escanear Recibo** o **Extraer Campos Estructurados** como usuario Pro, la imagen o texto del recibo se envía a Firebase AI Logic (`gemini-2.5-flash`) únicamente para extraer el comercio, divisa, total, impuestos/propina y comisiones de cajero. FXPouch no utiliza sus recibos para publicidad dirigida.

## 5. Exportación, Retención y Eliminación de Datos
Puede exportar sus datos como CSV, JSON o PDF en cualquier momento, eliminar viajes o gastos individualmente de forma local, o cerrar sesión y solicitar la eliminación de su copia en la nube contactando a `maanindersinghsidhu@gmail.com`.

## 6. Contacto
Para consultas de privacidad o solicitudes de eliminación de datos, contacte a **Northfield Software LTD** en `maanindersinghsidhu@gmail.com`.
