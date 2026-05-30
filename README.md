# Panini Support

PoC movil para la gestion interna de tickets de soporte de Panini, enfocada en proveedores, inventario, distribucion y errores logisticos del album oficial de la Copa Mundial FIFA 2026.

## Alcance

- Login simulado.
- Listado de tickets con `LazyColumn`.
- Detalle completo de ticket.
- Creacion de tickets con datos empresariales.
- Actualizacion de estado.
- Actualizacion de prioridad con reordenamiento automatico.
- Feature Flags modificables desde la UI.
- Networking layer preparado con Retrofit, DTOs y contratos YAML.

## Arquitectura

El proyecto usa MVVM con flujo unidireccional de datos:

- `data`: Retrofit, DTOs, repositorios, mock integration y `ApiResult`.
- `domain`: modelos de negocio y mapeo DTO a dominio.
- `ui`: pantallas Compose, ViewModels y `UiState`.
- `navigation`: rutas con Navigation Compose.
- `core`: constantes y mensajes.
- `contracts`: API Contracts en YAML.
- `docs`: notas tecnicas para handoff.

## Tecnologias

- Kotlin
- Jetpack Compose + Material 3
- Navigation Compose
- ViewModel + StateFlow
- Retrofit + Gson
- Mock data local

## Capturas

Las capturas principales del flujo estan disponibles en `docs/img`:

![Tickets screen](docs/img/Tickets.jpeg)
![Ticket detail](docs/img/Tickets2.jpeg)
![Create ticket](docs/img/Tickets3.jpeg)
![Feature flags](docs/img/Tickets4.jpeg)
![Priority update](docs/img/Tickets5.jpeg)
![Ticket flow 7](docs/img/tickets7.jpeg)
![Ticket flow 8](docs/img/tickets8.jpeg)
![Ticket flow 9](docs/img/tickets9.jpeg)
![Ticket flow 10](docs/img/tickets10.jpeg)

## Video demo

El enlace del video demo esta disponible en `video/README.md`.

## Ejecucion

1. Abrir el repositorio en Android Studio.
2. Esperar la sincronizacion de Gradle.
3. Ejecutar la configuracion `app` en un emulador o dispositivo.

Credenciales de prueba sugeridas:

- Correo: `soporte@panini.com`
- Contrasena: `demo123`

## Consideraciones tecnicas

No hay backend real. La app trabaja con datos mock realistas y mantiene preparada la capa de red para una integracion futura. Los cambios de creacion y prioridad se propagan con Flow desde el repositorio hacia el ViewModel y la UI, por lo que el listado se actualiza automaticamente.
