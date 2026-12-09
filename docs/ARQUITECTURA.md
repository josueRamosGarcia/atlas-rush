# Arquitectura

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
6. `scores/service.py` publica el evento `score.submitted` (ver "Eventos") y se responde con las
   estrellas, el total de puntos y el título.

## Eventos con RabbitMQ (`backend/app/events/`)
```
POST /scores ─┐                                         ┌─▶ logros (colección achievements)
POST /daily/submit ─▶ publisher ─▶ cola `atlas.events` ─▶ consumer ─▶ service ─┤
              (CloudAMQP, durable)   (hilo de la API)                           └─▶ actividad (colección activity)
```
- **publisher**: al guardar un puntaje o enviar el reto diario manda un JSON `score.submitted` /
  `daily.submitted` a la cola durable `atlas.events` (mensaje persistente).
- **consumer**: hilo en segundo plano que arranca con la API, lee la cola con *ack* manual (confirma
  solo después de procesar) y se reconecta solo cada 5 s si se cae la conexión.
- **service**: otorga logros de forma idempotente (índice único `(player_id, code)`, así un evento
  repetido no duplica nada) y escribe mensajes como "ana_23 consiguió 3★ en Europa".
- **Sin `CLOUDAMQP_URL`** (o si el broker falla al publicar) el evento se procesa en línea, sin cola,
  para que la partida nunca se pierda. Al arrancar, el log dice qué modo está activo.
- Endpoints: `GET /players/me/achievements` y `GET /events/activity` (tag "Eventos" en Swagger).
- En la app: logros en el Perfil y pestaña "Actividad" en el Ranking.

## La app por dentro
- `core/` es lo compartido: `di/AppContainer` (crea todo una sola vez, sin Hilt), `network/`,
  `database/` (Room), `session/` (DataStore), `connectivity/`, `navigation/` y `ui/`.
- La **ui** solo pinta un `UiState` y avisa eventos al **controller** (`ViewModel` con `StateFlow`).

### Flujo al abrir la app
1. El Splash revisa si hay internet; si hay, llama `/health` y copia `/countries` a Room.
2. Sin sesión va a Login. Con sesión y países guardados entra a Inicio, aunque no haya red.
3. Cada petición lleva el token (`AuthInterceptor`). Si la API responde 401, se borra la
   sesión y la app regresa a Login.

## El juego (`game/`)
- `service/` es Kotlin puro (sin Android) y tiene pruebas unitarias:
  - `QuestionGenerator`: arma 10 preguntas (+1 de reserva para "Saltar") desde los países de Room.
  - `GameEngine`: máquina de estados de la partida (vidas, racha, puntos, comodines, fin).
  - `ScoreCalculator`: puntos, multiplicador, estrellas y desbloqueo; **las mismas reglas que el servidor**.
  - `MistakeRules`: cuándo entra y sale una pregunta del repaso.
- El reloj vive en el ViewModel (Fase 3b); el motor solo recibe "respondió con X segundos" o "se acabó el tiempo".
- `repository/GameRepository`: guarda el historial y las estrellas en Room y envía el puntaje.
  Si no hay internet lo deja en `pending_scores` y lo reintenta en el Splash y al volver la red.
- Todas las tablas del juego tienen `owner` (usuario), para que dos cuentas no se mezclen en un mismo celular.

### Una partida, paso a paso
1. `LevelSelectScreen` → `GameScreen` con modo y nivel en la ruta (`game/{mode}/{level}`).
2. `GameViewModel` lee los países de Room, crea las preguntas y el `GameEngine`, y cuenta el tiempo.
3. Cada fallo se guarda en `mistakes` (repaso). Al terminar, el resultado pasa a `ResultScreen`.
4. `ResultViewModel` guarda historial y estrellas en Room y envía `POST /scores` (o lo deja en la cola).

## Atlas (`countries/`)
- `AtlasScreen` lista los países de Room (sin internet) con buscador y filtro por región (`CountrySearch`).
- `CountryDetailScreen` muestra los datos guardados y pide a Wikipedia (MediaWiki Action API,
  `es` o `en` según el idioma) el resumen y una imagen, con la leyenda "Fuente: Wikipedia".
- Wikipedia e imágenes usan un cliente HTTP aparte, sin token y con el User-Agent que pide Wikimedia.

## Seguridad
Contraseñas con bcrypt, sesiones con JWT, índices únicos (usuario y reto diario por día),
validación de datos y secretos solo en variables de entorno. El reto diario lo califica el servidor.


## Idiomas (es / en)
- Todos los textos están en `res/values/strings.xml` (español, por defecto) y
  `res/values-en/strings.xml` (inglés). Una prueba (`StringsParityTest`) falla si falta una clave en alguno.
- El selector del Perfil llama `AppCompatDelegate.setApplicationLocales`; por eso `MainActivity` es
  `AppCompatActivity` y el tema hereda de AppCompat. `locales_config.xml` y el servicio
  `AppLocalesMetadataHolderService` guardan la elección (también en Android < 13).
- Los nombres de países usan `name_es` o `name_en`, y Wikipedia se consulta en `es` o `en`.
- El título del jugador se calcula en la app desde los puntos (`PlayerTitle`) para poder traducirlo.

## CI/CD
```mermaid
flowchart LR
    PR[Pull Request] --> CI[ci.yml<br/>pytest + JUnit + APK]
    M[Merge a main] --> CI
    M --> REL[release.yml<br/>GitHub Release con AtlasRush.apk]
    M --> R[Render<br/>auto-deploy del backend]
```
