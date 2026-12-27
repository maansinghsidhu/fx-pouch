# FXPouch — Cartera de Viaje Multidivisa y Libro de Caja con Sobres de Efectivo y Tarjeta

**FXPouch** (`com.northfield.fxpouch`) es una aplicación de presupuesto de viaje y libro de cambio extranjero fuera de línea desarrollada con Kotlin y Jetpack Compose. Permite separar sobres de efectivo físico frente a tarjetas, amortiza comisiones fijas y porcentuales de cajero (ATM) en tu tipo de cambio real, y expone recargos ocultos de Conversión Dinámica de Divisas (DCC) en terminales de aeropuertos y cajeros.

## Características Principales

### Gratis para Siempre (100% Sin Conexión, Sin Anuncios, Sin Registro Forzoso)
- **Viajes y Sobres Multidivisa Ilimitados:** Rastrea sobres de efectivo físico junto a tarjetas de débito/crédito en más de 20 divisas.
- **Amortización de Comisiones ATM:** Integra tarifas fijas de cajeros y porcentajes de bancos directamente en el tipo de cambio efectivo de tu sobre.
- **Selector DCC en Vivo:** Compara la oferta de un terminal en tu moneda frente al tipo interbancario para detectar márgenes ocultos antes de pulsar **Pagar en Moneda Local**.
- **Autonomía Diaria en Zona Horaria:** Calcula asignaciones locales diarias y días de margen restantes en la zona horaria de tu destino.
- **Superpoderes Nativos Android:** Widget de pantalla de inicio para asignación diaria + Botón de Ajustes Rápidos (**Registro FX**) + Accesos directos.
- **Portabilidad CSV y JSON:** Exporta libros CSV seguros y copias JSON cuando lo necesites.

### FXPouch Pro (Actualización Opcional)
- **OCR Multilingüe con Gemini 2.5 Flash:** Escanea recibos en papel y tickets ATM mediante CameraX extrayendo divisa, comercio, impuestos/propina y comisiones.
- **Sincronización en la Nube Cifrada:** Inicio de sesión opcional con Google y copia de seguridad en Cloud Firestore.
- **Informes PDF de Auditoría y Reembolso:** Genera informes PDF multipágina para gastos de empresa o reembolsos corporativos.

## Garantía de Privacidad

| Garantía | Detalles |
| :--- | :--- |
| Núcleo 100% Offline | Funciona en aviones y sin roaming de datos |
| Sin Anuncios ni Rastreadores | Cero redes publicitarias ni elaboración de perfiles |
| Sincronización en la Nube Opcional | El inicio de sesión es estrictamente opcional; los datos permanecen locales por defecto |
| Seguridad en Fórmulas CSV | Protege las celdas contra inyecciones ante celdas que comiencen por `=`, `+`, `-`, `@` |

## Compilar desde el Código Fuente

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Licenciado bajo la [Licencia Apache 2.0](LICENSE).
