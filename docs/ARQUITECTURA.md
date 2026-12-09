# Arquitectura (borrador)

```mermaid
flowchart LR
    A[App Android<br/>Kotlin + Compose<br/>Room · DataStore] -- HTTPS/JSON --> B[API FastAPI<br/>Render]
    B -- pymongo --> C[(MongoDB Atlas)]
    A -- Retrofit --> D[Wikipedia API]
    A -- Coil --> E[FlagCDN]
```

## Screaming Architecture
Las carpetas dicen **qué hace** la app (`auth`, `scores`, `ranking`, `daily`...), no qué
tecnología usa. Dentro de cada funcionalidad hay capas:

| Capa | Backend | App |
|---|---|---|
| ui | — | Composables que pintan el estado |
| controller | Rutas HTTP (FastAPI) | ViewModel |
| service | Reglas de negocio | Reglas de negocio |
| repository | Acceso a MongoDB | Retrofit, Room y DataStore |
| entity | Modelos Pydantic | Data classes, DTOs y entidades Room |

## Flujo de una petición (ejemplo: guardar un puntaje)
1. `POST /scores` llega a `scores/controller.py`.
2. `core/security.py` valida el token JWT e identifica al jugador.
3. `scores/entity.py` valida los datos.
4. `scores/service.py` calcula las estrellas.
5. `scores/repository.py` guarda la partida y `players/repository.py` actualiza los totales.
6. Se responde con las estrellas, el total de puntos y el título.

## La app por dentro
- `core/` es lo compartido: `di/AppContainer` (crea todo una sola vez, sin Hilt), `network/`,
  `database/` (Room), `session/` (DataStore), `connectivity/`, `navigation/` y `ui/`.
- La **ui** solo pinta un `UiState` y avisa eventos al **controller** (`ViewModel` con `StateFlow`).

### Flujo al abrir la app
1. El Splash revisa si hay internet; si hay, llama `/health` y copia `/countries` a Room.
2. Sin sesión va a Login. Con sesión y países guardados entra a Inicio, aunque no haya red.
3. Cada petición lleva el token (`AuthInterceptor`). Si la API responde 401, se borra la
   sesión y la app regresa a Login.

## Seguridad
Contraseñas con bcrypt, sesiones con JWT, índices únicos (usuario y reto diario por día),
validación de datos y secretos solo en variables de entorno. El reto diario lo califica el servidor.
