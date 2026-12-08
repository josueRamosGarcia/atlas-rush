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

| Capa | Backend | App (desde Fase 2) |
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

## Seguridad
Contraseñas con bcrypt, sesiones con JWT, índices únicos (usuario y reto diario por día),
validación de datos y secretos solo en variables de entorno. El reto diario lo califica el servidor.
