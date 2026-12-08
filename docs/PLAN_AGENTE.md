# PLAN_AGENTE.md — Atlas Rush 🌍⚡
> Documento maestro para el agente **Claude Code**. Contiene TODO lo necesario para construir la app por fases.
> El usuario te pedirá: *"Lee docs/PLAN_AGENTE.md y ejecuta la FASE N"*. Ejecuta **solo esa fase**, completa su "Definición de terminado" y entrega el PR.

---

## 0. Contexto y reglas obligatorias para el agente

### 0.1 Contexto
- Proyecto integrador de la materia **Desarrollo Móvil con Android**. Se evalúa con una rúbrica (ver §9). Cada decisión de este plan existe para cumplir un punto de la rúbrica: **no cambies el stack**.
- El usuario es **un solo desarrollador**, **principiante** (no conoce Android Studio, Kotlin, FastAPI ni Git avanzado). Explícale al final de cada fase, en español y en lenguaje simple, qué hiciste y qué debe probar.
- Sistema operativo: **Windows**. Tu shell es **Git Bash** (usa rutas con `/` y comandos bash). Android Studio ya está instalado; `JAVA_HOME` apunta al JBR de Android Studio.
- Plan del usuario: **Claude Pro** (límite de uso por ventanas de 5 h). Por eso:
  - Trabaja en **pasos pequeños** y haz **commit después de cada paso** que compile.
  - Mantén `docs/PROGRESO.md` actualizado (qué pasos de la fase están hechos y cuál sigue). Si la sesión se corta, al retomar lee ese archivo y continúa donde quedó.
  - No leas archivos enormes innecesariamente; no vuelvas a leer este plan completo si ya lo tienes en contexto.
- Fecha límite: 3 días. Prioriza que **funcione** sobre que sea perfecto.

### 0.2 Reglas no negociables
1. **Nunca** hagas commit ni push directo a `main`. Todo va en ramas `feature/...` + Pull Request (la rama `main` está protegida).
2. **Nunca** subas secretos: `backend/.env`, `local.properties`, keystores, tokens. Verifica con `git status` antes de cada commit. El archivo `backend/.env` ya existe y lo creó el usuario; **no lo imprimas en pantalla ni lo modifiques** (solo léelo si necesitas saber qué variables existen).
3. Todo el código de la app es **100 % Kotlin + Jetpack Compose** (cero XML de layouts, cero Java).
4. Respeta la **Screaming Architecture** descrita en §4 y §5 (carpetas por funcionalidad, y dentro: `ui`, `controller`, `service`, `repository`, `entity`).
5. Después de cada cambio en Android ejecuta `cd android && ./gradlew assembleDebug` y no avances si no compila. En backend ejecuta `pytest`.
6. Usa las versiones que ya trae el proyecto generado por Android Studio (`android/gradle/libs.versions.toml`). Al agregar librerías, agrégalas al version catalog. Si una versión no existe o choca, busca la versión estable más reciente compatible (Maven Central / Google Maven) y verifica compilando. **Ojo con KSP:** su versión debe ser compatible con la versión de Kotlin/AGP del proyecto; si falla, revisa https://github.com/google/ksp/releases.
7. Al final de cada fase: actualiza `docs/VIBECODING.md` (§8) con el prompt usado y un resumen; crea el PR con `gh` y muestra el link. **No hagas merge del PR**, lo hace el usuario desde GitHub.
8. Si necesitas algo que solo el usuario puede hacer (crear cuenta, pegar una URL, una contraseña), **detente y pídeselo** con instrucciones exactas.
9. Mensajes de commit en español, estilo Conventional Commits: `feat(game): agrega temporizador por pregunta`.

### 0.3 Flujo de Git por fase (sigue esto exactamente)
```bash
# Inicio de fase
git checkout main
git pull origin main
git checkout -b feature/fase-N-nombre-corto

# Durante la fase: commits pequeños y frecuentes
git add -A
git status            # revisa que NO haya .env ni secretos
git commit -m "feat(modulo): descripción"
git push -u origin feature/fase-N-nombre-corto   # empuja varias veces durante la fase

# Fin de fase
gh pr create --base main --head feature/fase-N-nombre-corto \
  --title "Fase N: <título>" \
  --body "<resumen de cambios, cómo probar, checklist de rúbrica cubierta>"
gh pr view --web   # opcional: abre el PR en el navegador
```
Si una fase es grande, puedes partirla en 2 PRs (p. ej. `feature/fase-3a-motor-juego` y `feature/fase-3b-pantallas`), pero cada uno debe compilar.

---

## 1. Producto

### 1.1 Nombre y concepto
**Atlas Rush** — juego de preguntas de geografía (banderas, países y capitales) con campaña por niveles, contrarreloj, vidas, combos, comodines, reto diario y ranking global.

### 1.2 Problema real que resuelve
Estudiantes de secundaria y preparatoria (y viajeros) deben memorizar países, capitales y banderas para exámenes y cultura general. Estudiar con listas es aburrido, no da retroalimentación inmediata y no detecta en qué fallas. **Atlas Rush** convierte el estudio en **práctica activa** (*active recall*):
- Retroalimentación inmediata en cada respuesta.
- **Repaso de errores**: la app guarda las preguntas que fallaste y te las vuelve a preguntar hasta que las domines (repetición espaciada simplificada).
- **Atlas** de consulta con información real de cada país (Wikipedia) para aprender, no solo adivinar.
- Motivación con ranking, reto diario y progreso por niveles.
- Funciona **offline** (caché local) para estudiar sin datos móviles.

### 1.3 Funcionalidades (alcance cerrado)
| # | Funcionalidad | Fase |
|---|---|---|
| F1 | Registro / inicio de sesión (usuario + contraseña, JWT) | 2 |
| F2 | 4 modos de juego: Bandera→País, País→Capital, País→Bandera, Mixto | 3 |
| F3 | Campaña de 6 niveles por región con estrellas y desbloqueo | 3 |
| F4 | Temporizador, 3 vidas, combos multiplicadores, 3 comodines | 3 |
| F5 | Pantalla de resultados + guardado de puntaje en la nube (con cola offline) | 3 |
| F6 | Repaso de errores (Room) | 3 |
| F7 | Atlas: explorar países + ficha con extracto de Wikipedia | 3 |
| F8 | Reto diario (mismas 10 preguntas para todos, calificado en servidor, 1 intento/día) | 4 |
| F9 | Ranking: global, por nivel y diario (con mi posición) | 4 |
| F10 | Perfil: título, estadísticas, progreso, historial, cerrar sesión | 4 |
| F11 | Multilenguaje español / inglés con selector dentro de la app | 5 |
| F12 | CI/CD con GitHub Actions (tests + APK + Release) | 5 |
| F13 | (Opcional) Eventos con RabbitMQ: logros + actividad global | 6 |

### 1.4 Reglas del juego (exactas — impleméntalas tal cual)
- **Partida de campaña:** 10 preguntas, 4 opciones cada una, distractores **de la misma región** (más difícil).
- **Niveles (por modo):**

| Nivel | Región (campo `region`) | Segundos por pregunta |
|---|---|---|
| 1 | Americas | 15 |
| 2 | Europe | 13 |
| 3 | Asia | 12 |
| 4 | Africa | 11 |
| 5 | Oceania | 10 |
| 6 | Mundo (todas) | 8 |

  En el nivel 5 (Oceania, ~14 países) si no alcanzan los distractores de la misma región, completa con países de cualquier región.
- **Vidas:** 3. Respuesta incorrecta o tiempo agotado = −1 vida. Con 0 vidas la partida termina ("Game Over"), y el puntaje obtenido **sí** se guarda.
- **Puntos por acierto:** `(100 + 10 × segundosRestantes) × multiplicador`.
  - Multiplicador por racha (aciertos seguidos): racha 0–2 → ×1, racha 3–5 → ×2, racha ≥6 → ×3. Un error reinicia la racha.
  - Máximo teórico por pregunta: `(100 + 10×15) × 3 = 750`.
- **Comodines** (1 uso de cada uno por partida):
  - **50/50:** elimina 2 opciones incorrectas.
  - **+5 s:** suma 5 segundos a la pregunta actual.
  - **Saltar:** cambia la pregunta por otra sin perder vida (no suma puntos).
- **Estrellas al terminar un nivel:** terminar sin perder las 3 vidas = 1★; con ≤1 error = 2★; con 0 errores = 3★. Game Over = 0★.
- **Desbloqueo:** el nivel N+1 de un modo se desbloquea con ≥1★ en el nivel N del mismo modo. El nivel 1 siempre está desbloqueado.
- **Modo Mixto:** cada pregunta toma un tipo aleatorio de los 3.
- **Repaso de errores:** usa las preguntas falladas (país + tipo). No tiene vidas ni temporizador, no suma al ranking. Una pregunta sale de la lista tras **2 aciertos seguidos** en repaso.
- **Reto diario:** 10 preguntas mixtas de todo el mundo, generadas en el servidor con semilla = fecha UTC (`YYYY-MM-DD`). 12 s por pregunta, sin vidas (se contestan las 10), mismos puntos y combos. **El servidor califica** (anti-trampa). 1 intento por jugador por día.
- **Títulos por puntos totales:** 0 Turista · 5 000 Explorador · 20 000 Cartógrafo · 50 000 Embajador · 100 000 Maestro del Atlas.

---

## 2. Arquitectura general

```
┌─────────────────────────┐        HTTPS/JSON         ┌──────────────────────────────┐
│  App Android (Kotlin +  │ ───────────────────────▶ │  API REST propia (FastAPI)   │
│  Jetpack Compose)       │ ◀─────────────────────── │  Render (nube) + Swagger     │
│  Screaming Architecture │                           │  /docs                       │
│  Room (caché/offline)   │                           └──────────────┬───────────────┘
│  DataStore (sesión)     │                                          │ pymongo
└───────┬─────────┬───────┘                                          ▼
        │         │                                    ┌──────────────────────────────┐
        │         └── Coil ──▶ FlagCDN (imágenes)      │ MongoDB Atlas (NoSQL, nube)  │
        └── Retrofit ──▶ Wikipedia API (3rd party)     └──────────────────────────────┘
                                                         (Fase 6 opcional: CloudAMQP/RabbitMQ)
```

### 2.1 Stack (decidido — no cambiar)
| Capa | Tecnología |
|---|---|
| App | Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel + StateFlow, Coroutines |
| Red (app) | Retrofit + OkHttp + kotlinx.serialization (converter oficial de Retrofit) |
| Imágenes | Coil 3 (`coil-compose` + `coil-network-okhttp`) |
| Persistencia local | Room (KSP) + DataStore Preferences |
| Inyección de dependencias | **Manual** (`AppContainer`), sin Hilt |
| Backend | Python 3.12, FastAPI, Uvicorn, pymongo, pydantic-settings, PyJWT, bcrypt |
| Documentación API | Swagger UI automático de FastAPI en `/docs` (+ ReDoc en `/redoc`) |
| BD nube | MongoDB Atlas (cluster gratuito) |
| Hosting API | Render (Web Service gratuito, auto-deploy desde `main`) |
| 3rd party | **Wikipedia (MediaWiki Action API)** para fichas de países + **FlagCDN** para banderas |
| Datos semilla | Dataset abierto `mledoze/countries` (GitHub) convertido a JSON en el repo |
| CI/CD | GitHub Actions |
| Colas (opcional) | RabbitMQ en CloudAMQP (plan gratis) con `pika` |

### 2.2 Estructura del repositorio (monorepo)
```
atlas-rush/
├── android/                 # Proyecto creado por Android Studio (ya existe)
├── backend/                 # API FastAPI (lo creas en Fase 1)
├── docs/
│   ├── PLAN_AGENTE.md       # este archivo
│   ├── PROGRESO.md          # bitácora de avance (tú lo mantienes)
│   ├── VIBECODING.md        # evidencia de uso de IA (puntos extra)
│   ├── ARQUITECTURA.md      # diagrama + explicación de capas
│   └── PRESENTACION.md      # guion de diapositivas y demo (Fase 7)
├── .github/workflows/       # CI/CD (Fase 5)
├── CLAUDE.md                # reglas cortas para ti (Fase 1)
├── .gitignore
└── README.md
```

---

## 3. Datos

### 3.1 Dataset de países
- Fuente: `https://raw.githubusercontent.com/mledoze/countries/master/countries.json`.
- Script `backend/scripts/build_countries_seed.py` (lo ejecutas tú una vez) que descarga ese JSON, **filtra `unMember == true`** (193 países) y genera `backend/app/countries/data/countries.json` con esta forma:
```json
{
  "code": "MX",                 // cca2
  "name_en": "Mexico",          // name.common
  "name_es": "México",          // translations.spa.common
  "capital": "Mexico City",     // capital[0] (si no hay, omitir el país)
  "region": "Americas",
  "subregion": "North America",
  "lat": 23.0, "lng": -102.0,   // latlng
  "area": 1964375.0,
  "flag_emoji": "🇲🇽"
}
```
- El JSON generado **se versiona en el repo** (la API no depende de servicios externos para arrancar).
- URL de bandera (no se guarda, se calcula): `https://flagcdn.com/w320/{code_en_minúsculas}.png`.
- Nota: las capitales vienen en su nombre internacional/inglés. Es aceptable; no inventes traducciones.

### 3.2 Colecciones MongoDB (base `atlasrush`)
| Colección | Documento | Índices |
|---|---|---|
| `players` | `{_id, username (minúsculas), password_hash, created_at, total_points, games_played, correct_answers, total_answers, best_combo}` | `username` único, `total_points` desc |
| `countries` | igual que §3.1 + `_id` = `code` | `region` |
| `scores` | `{_id, player_id, username, mode, level, correct, total, points, max_combo, stars, game_over, duration_sec, created_at}` | `(player_id, created_at)`, `(mode, level, points)` |
| `daily_results` | `{_id, player_id, username, date, points, correct, answers[], created_at}` | `(player_id, date)` único, `(date, points)` |
| `achievements` | (Fase 6) `{player_id, code, title, unlocked_at}` | `(player_id, code)` único |
| `activity` | (Fase 6) `{username, message, created_at}` | `created_at` desc |

Al arrancar la API: crear índices y, si `countries` está vacía, insertar el JSON semilla.

---

## 4. Backend (FastAPI) — especificación

### 4.1 Estructura (Screaming Architecture)
```
backend/
├── app/
│   ├── main.py                 # crea FastAPI, metadata Swagger, routers, startup (índices + seed)
│   ├── core/
│   │   ├── config.py           # Settings (pydantic-settings): MONGODB_URI, MONGODB_DB, JWT_SECRET, JWT_EXPIRE_DAYS=30, CLOUDAMQP_URL (opcional)
│   │   ├── database.py         # MongoClient singleton, get_db(), ensure_indexes()
│   │   ├── security.py         # hash/verify bcrypt, create/decode JWT, dependencia get_current_player (HTTPBearer)
│   │   └── errors.py           # formato de error uniforme {"detail": "..."}
│   ├── auth/        controller.py · service.py · entity.py
│   ├── players/     controller.py · service.py · repository.py · entity.py
│   ├── countries/   controller.py · service.py · repository.py · entity.py · data/countries.json
│   ├── scores/      controller.py · service.py · repository.py · entity.py
│   ├── ranking/     controller.py · service.py · repository.py · entity.py
│   ├── daily/       controller.py · service.py · repository.py · entity.py
│   └── events/      (Fase 6) publisher.py · consumer.py · service.py · controller.py · entity.py
├── scripts/build_countries_seed.py
├── tests/                      # pytest + mongomock (sin red)
├── requirements.txt
├── .python-version             # 3.12.8
├── .env.example
└── README.md                   # cómo correr local y desplegar
```
- **controller** = routers FastAPI (HTTP). **service** = lógica de negocio. **repository** = acceso a MongoDB. **entity** = modelos Pydantic (request/response) y documentos.
- Endpoints **síncronos** (`def`) con pymongo (más simple que async).
- `get_db()` debe permitir inyectar `mongomock` en tests (dependency override).

### 4.2 requirements.txt (mínimo)
```
fastapi
uvicorn[standard]
pymongo
pydantic-settings
PyJWT
bcrypt
python-dotenv
pytest
httpx
mongomock
```
(Fase 6 agrega `pika`). Fija versiones estables actuales con `==` tras verificar que instalan.

### 4.3 Endpoints (todos con `tags`, `summary`, `description`, `response_model` y ejemplos para que Swagger quede **completo**)
| Método | Ruta | Auth | Descripción |
|---|---|---|---|
| GET | `/health` | No | `{"status":"ok","time":...}` (la app lo usa para "despertar" Render) |
| POST | `/auth/register` | No | Body `{username, password}`. Username 3–20 `[a-zA-Z0-9_]`, se guarda en minúsculas; password ≥ 6. 409 si existe. Respuesta `{access_token, token_type:"bearer", player}` |
| POST | `/auth/login` | No | Igual que arriba; 401 si credenciales inválidas |
| GET | `/players/me` | Sí | Perfil + estadísticas + `title` + `accuracy` |
| GET | `/players/me/progress` | Sí | Mejores estrellas por `mode` y `level`: `{ "FLAG_TO_COUNTRY": {"1":3,"2":1}, ... }` |
| GET | `/countries` | No | Lista; query opcional `region` |
| GET | `/countries/{code}` | No | Un país; 404 si no existe |
| POST | `/scores` | Sí | Body `{mode, level, correct, total, points, max_combo, game_over, duration_sec}`. Validar: `mode` ∈ enum, `level` 1–6, `0 ≤ correct ≤ total ≤ 15`, `points ≤ total × 750`. Calcula `stars` en servidor con las reglas de §1.4 (necesita `wrong = total - correct`, considerar `game_over`). Actualiza totales del jugador con `$inc` y `best_combo` con `$max`. Responde `{score, stars, new_total_points, title}` |
| GET | `/scores/me` | Sí | Historial (últimas 50, desc) |
| GET | `/ranking/global` | Opcional | Top 50 por `total_points`. Si viene token, incluye `me: {position, points}` |
| GET | `/ranking/level` | Opcional | Query `mode`, `level`: mejor puntaje por jugador en ese nivel (aggregation `$group` + `$sort`), top 50 + `me` |
| GET | `/daily` | Sí | `{date, seconds_per_question:12, already_played, questions:[{id, type, country_code, options:[codes]}]}` |
| POST | `/daily/submit` | Sí | Body `{answers:[{question_id, answer_code, time_left_sec}]}`. El servidor recalcula aciertos y puntos (clamp `time_left_sec` a 0..12, combos igual que §1.4). 409 si ya jugó hoy. Guarda en `daily_results` y suma a `total_points`. Responde `{correct, points, position}` |
| GET | `/ranking/daily` | Opcional | Query `date` (default hoy UTC). Top 50 por puntos + `me` |
| GET | `/events/activity` | No | (Fase 6) últimas 20 actividades |
| GET | `/players/me/achievements` | Sí | (Fase 6) logros del jugador |

- Tipos de pregunta (enum compartido con la app): `FLAG_TO_COUNTRY`, `COUNTRY_TO_CAPITAL`, `COUNTRY_TO_FLAG`. Modos: los 3 anteriores + `MIXED`.
- **Formato de pregunta universal:** la respuesta correcta siempre es un `country_code`; las `options` son 4 `country_code` (la app pinta nombre, capital o bandera según el tipo). En `COUNTRY_TO_CAPITAL` las opciones son países cuyas capitales se muestran.
- Generación del reto diario: `random.Random(date_str)` para elegir 10 países (todo el mundo), tipo de cada pregunta y 3 distractores (preferentemente de la misma región). Determinista: misma fecha ⇒ mismas preguntas. `question_id` = `f"{date}-{i}"`.
- Swagger: `FastAPI(title="Atlas Rush API", version="1.0.0", description=<markdown con descripción, autenticación y cómo usar Authorize>)`, `openapi_tags` con descripción de cada tag, esquema de seguridad `HTTPBearer` para que aparezca el botón **Authorize**.
- Errores: siempre JSON `{"detail": "mensaje"}` con códigos 400/401/404/409/422.
- Logging básico a stdout.

### 4.4 Variables de entorno (`.env.example`)
```
MONGODB_URI=mongodb+srv://USUARIO:PASSWORD@cluster0.xxxxx.mongodb.net/?retryWrites=true&w=majority&appName=Cluster0
MONGODB_DB=atlasrush
JWT_SECRET=cambia-esto-por-un-texto-largo-aleatorio
JWT_EXPIRE_DAYS=30
# Fase 6 (opcional)
CLOUDAMQP_URL=
```

### 4.5 Tests (pytest + mongomock, sin red)
Mínimo: registro/login (éxito, duplicado, contraseña mala), `POST /scores` (validaciones y cálculo de estrellas), cálculo de puntos con combos, determinismo del reto diario, 409 en segundo envío del reto, ranking ordenado.

### 4.6 Correr local (para ti y para documentar en backend/README.md)
```bash
cd backend
python -m venv .venv
.venv/Scripts/python.exe -m pip install -r requirements.txt
.venv/Scripts/python.exe -m pytest
.venv/Scripts/python.exe -m uvicorn app.main:app --reload --port 8000
# Swagger: http://localhost:8000/docs
```

### 4.7 Configuración de Render (la hace el usuario, documéntala en README)
- Root Directory: `backend`
- Build Command: `pip install -r requirements.txt`
- Start Command: `uvicorn app.main:app --host 0.0.0.0 --port $PORT`
- Health Check Path: `/health`
- Env vars: `MONGODB_URI`, `MONGODB_DB`, `JWT_SECRET`, `JWT_EXPIRE_DAYS`, `PYTHON_VERSION=3.12.8`

---

## 5. App Android — especificación

### 5.1 Datos del proyecto (ya creado por el usuario en Android Studio)
- Carpeta `android/`, plantilla **Empty Activity** (Compose), nombre **Atlas Rush**, paquete `com.atlasrush.app`, minSdk 26, Gradle Kotlin DSL.
- Agrega `<uses-permission android:name="android.permission.INTERNET"/>` y `ACCESS_NETWORK_STATE`.
- URL de la API: en `android/gradle.properties` agrega `ATLAS_API_BASE_URL=https://<url-render>/` (el usuario te dará la URL en el prompt de la Fase 2) y expónla con `buildConfigField("String", "API_BASE_URL", ...)` (activa `buildFeatures { buildConfig = true }`). Termina siempre en `/`.

### 5.2 Estructura de paquetes (Screaming Architecture)
```
com.atlasrush.app
├── AtlasRushApp.kt            # Application: crea AppContainer
├── MainActivity.kt            # AppCompatActivity + setContent { AtlasRushTheme { AppNavHost() } }
├── core/
│   ├── di/AppContainer.kt     # crea Retrofit, OkHttp, Room, DataStore, repos y services (singletons)
│   ├── network/               # ApiService (Retrofit de la API propia), AuthInterceptor, UserAgentInterceptor, safeApiCall/Result
│   ├── database/              # AtlasDatabase (Room) con todos los DAO
│   ├── session/SessionStore.kt # DataStore: token, username, idioma
│   ├── navigation/            # Routes + AppNavHost + BottomBar
│   ├── connectivity/          # NetworkMonitor (ConnectivityManager → Flow<Boolean>)
│   └── ui/                    # theme/ (colores, tipografía), components/ (FlagImage, PrimaryButton, LoadingView, ErrorView, OfflineBanner)
├── auth/      ui/ controller/ service/ repository/ entity/
├── home/      ui/ controller/
├── countries/ ui/ controller/ service/ repository/ entity/     # "Atlas" + Wikipedia
├── game/      ui/ controller/ service/ repository/ entity/     # campaña, partida, resultados, repaso
├── daily/     ui/ controller/ service/ repository/ entity/
├── ranking/   ui/ controller/ repository/ entity/
└── profile/   ui/ controller/ repository/ entity/
```
Responsabilidades (documéntalas en `docs/ARQUITECTURA.md`):
- **ui**: Composables. Solo pintan `UiState` y mandan eventos al controller. Sin lógica.
- **controller**: `ViewModel` con `StateFlow<UiState>`; orquesta services/repositories. Factory con `viewModelFactory { initializer { ... } }` leyendo `AppContainer`.
- **service**: lógica de negocio pura (motor del juego, cálculo de puntos, generador de preguntas, validaciones, Wikipedia). Lo más posible **sin dependencias de Android** para poder testearlo.
- **repository**: acceso a datos (Retrofit + Room + DataStore). Decide caché vs red.
- **entity**: data classes de dominio, DTOs `@Serializable` y entidades `@Entity` de Room (sufijos `Dto`, `Entity`).

### 5.3 Red
- OkHttp con timeouts de **60 s** (Render gratis tarda en despertar).
- `AuthInterceptor` agrega `Authorization: Bearer <token>` si hay sesión. Ante **401**, limpia la sesión y navega a Login.
- Cliente separado para Wikipedia con `User-Agent: AtlasRush/1.0 (proyecto escolar; contacto: atlasrush@example.com)` (Wikimedia lo exige).
- Wikipedia (MediaWiki Action API):
  `GET https://{lang}.wikipedia.org/w/api.php?action=query&format=json&formatversion=2&prop=extracts|pageimages&exintro=1&explaintext=1&exsentences=4&redirects=1&piprop=thumbnail&pithumbsize=400&titles={nombre}`
  `lang` = `es` o `en` según idioma de la app; `titles` = nombre del país en ese idioma. Respuesta: `query.pages[0].extract` y `query.pages[0].thumbnail.source`. Maneja "missing" mostrando un mensaje amable. Usa `@Url` dinámico o un Retrofit con baseUrl por idioma.

### 5.4 Room (`AtlasDatabase`, `fallbackToDestructiveMigration` durante desarrollo)
| Entidad | Uso |
|---|---|
| `CountryEntity` | Caché de `/countries`. Al abrir la app: si hay red, refresca; si no, usa caché. **El juego genera preguntas desde aquí (funciona offline).** |
| `PendingScoreEntity` | Puntajes que no se pudieron enviar (sin red). Se reintentan al iniciar la app, al recuperar red y al abrir Ranking/Perfil. |
| `MistakeEntity` | `(countryCode, type)` PK compuesta, `timesWrong`, `correctStreak`, `lastWrongAt`. Alimenta "Repasar errores". |
| `GameHistoryEntity` | Historial local de partidas (se muestra en Perfil aunque no haya red). |
| `ProgressEntity` | `(mode, level)` → mejores estrellas, para desbloqueo offline. Se sincroniza con `/players/me/progress` (toma el máximo). |

### 5.5 Pantallas y navegación
Bottom bar con 4 pestañas: **Jugar · Ranking · Atlas · Perfil**.
1. **SplashScreen**: llama `/health` (muestra "Despertando servidor…" si tarda), sincroniza países a Room, envía puntajes pendientes, decide Login o Home. Si no hay red pero hay sesión y caché, entra a Home con banner "Modo offline".
2. **LoginScreen / RegisterScreen**: validación en el cliente, errores visibles, loading.
3. **HomeScreen (Jugar)**: saludo + título del jugador; tarjetas: *Campaña* (elige modo), *Reto diario* (estado: disponible / ya jugado / requiere red), *Repasar errores* (badge con cantidad), *Atlas*.
4. **ModeSelectScreen** → **LevelSelectScreen**: 6 niveles con región, segundos, estrellas y candado.
5. **GameScreen**: barra superior con vidas (❤️), puntos, racha/multiplicador, número de pregunta; **barra de tiempo animada**; enunciado (bandera grande o nombre del país); 4 opciones (texto o grid 2×2 de banderas); botones de comodines. Al responder: colorea verde/rojo ~1 s, vibración corta en error (opcional) y pasa a la siguiente. Al salir a mitad de partida: diálogo de confirmación.
6. **ResultScreen**: estrellas animadas, puntos, aciertos, mejor combo, "Nuevo récord" si aplica, lista de países fallados con botón **"Aprender más"** (abre ficha Atlas con Wikipedia), botones *Reintentar* / *Siguiente nivel* / *Inicio*. Aquí se envía el puntaje (si falla, a `PendingScoreEntity` y mensaje "Se enviará cuando tengas conexión").
7. **ReviewScreen** (repasar errores): mismo componente de pregunta sin vidas ni tiempo.
8. **DailyScreen**: carga `/daily`, juega las 10 preguntas (12 s, sin vidas), envía a `/daily/submit`, muestra resultado y posición. Requiere red.
9. **RankingScreen**: tabs *Global / Por nivel / Diario*; en "Por nivel" selectores de modo y nivel; resalta "Tu posición"; pull-to-refresh.
10. **AtlasScreen**: buscador + filtro por región; lista con bandera y nombre. **CountryDetailScreen**: bandera grande, capital, región, subregión, área, **extracto e imagen de Wikipedia** con la leyenda "Fuente: Wikipedia".
11. **ProfileScreen**: usuario, título y barra al siguiente título, puntos totales, partidas, precisión %, mejor combo, progreso (estrellas por modo), historial reciente, **selector de idioma (Español/English)**, cerrar sesión. (Fase 6: logros.)

### 5.6 Motor del juego (`game/service`)
- `QuestionGenerator(countries, random)`: genera N preguntas para (modo, nivel) según §1.4 sin repetir país en la misma partida.
- `GameEngine`: máquina de estados pura (sin Android): `answer(code, secondsLeft)`, `timeout()`, `useFiftyFifty()`, `useExtraTime()`, `skip()`, cálculo de puntos, racha, vidas, estrellas, `isFinished`. **Tests unitarios obligatorios** (JUnit) en `app/src/test`.
- El temporizador vive en el `GameViewModel` (coroutine con `delay(100)`), no en el engine.

### 5.7 Diseño visual
- Material 3, tema propio "aventura/mapa": primario azul océano (`#1565C0`), secundario ámbar (`#FFB300`), fondo claro; soporta modo oscuro.
- Tarjetas redondeadas, iconos de Material Icons (agrega `material-icons-extended` si hace falta), animaciones simples (`animateFloatAsState`, `AnimatedVisibility`).
- Ícono de la app: adaptive icon vectorial sencillo (globo/rayo) hecho con un vector drawable.

### 5.8 Multilenguaje (Fase 5)
- **Todos** los textos en `res/values/strings.xml` (español, idioma por defecto) y `res/values-en/strings.xml` (inglés). Cero textos hardcodeados en Composables.
- Nombres de países según idioma (`name_es` / `name_en`).
- Selector en Perfil con `AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("es"|"en"))`.
  Requisitos para que no truene: dependencia `androidx.appcompat:appcompat`, `MainActivity` extiende `AppCompatActivity`, el tema del `<application>` en el Manifest debe heredar de `Theme.AppCompat` (p. ej. crear `res/values/themes.xml` con `Theme.AtlasRush` que herede de `Theme.AppCompat.DayNight.NoActionBar`), y en el Manifest declarar el servicio `androidx.appcompat.app.AppLocalesMetadataHolderService` con `autoStoreLocales=true` para Android < 13. Además `res/xml/locales_config.xml` (es, en) referenciado con `android:localeConfig`.
- Prueba ambos idiomas antes de cerrar la fase.

---

## 6. FASES

> Cada fase termina con: compila ✅, tests ✅, `docs/PROGRESO.md` y `docs/VIBECODING.md` actualizados ✅, PR creado ✅, resumen al usuario con **"Qué debes probar"** ✅.

### FASE 1 — Base del repo + Backend completo
**Rama:** `feature/fase-1-backend`
1. Raíz: crea `.gitignore` (Python: `.venv/`, `__pycache__/`, `.env`, `.pytest_cache/`; IDE; `*.keystore`, `*.jks`) **antes del primer commit** y verifica que `backend/.env` NO aparezca en `git status`.
2. Crea `CLAUDE.md` en la raíz (máx. ~40 líneas) con: resumen del proyecto, reglas 0.2, flujo git 0.3, comandos de build/test, y "el plan completo está en docs/PLAN_AGENTE.md".
3. Crea `docs/PROGRESO.md`, `docs/VIBECODING.md` (estructura §8), `docs/ARQUITECTURA.md` (borrador), `README.md` (descripción, problema, stack, estructura, cómo correr).
4. Script de semilla §3.1 → ejecútalo → versiona `countries.json` (verifica ~190 países con capital).
5. Implementa el backend completo §4 (todos los endpoints excepto los de Fase 6).
6. Tests §4.5 → `pytest` en verde.
7. Arranca el servidor local con el `.env` del usuario y prueba con `curl` (o httpx) `health`, `register`, `login`, `countries`, `scores`, `ranking/global`, `daily`. Confirma que en MongoDB Atlas se crean las colecciones. Detén el servidor.
8. `backend/README.md` con pasos local + Render (§4.7).
9. PR.
**Qué debe probar el usuario:** abrir Swagger local y registrar un usuario con *Try it out*; ver la base en Atlas.

### FASE 2 — App: arquitectura, core, autenticación y caché de países
**Rama:** `feature/fase-2-app-base` · **Requiere:** URL de Render (el usuario la pasa en el prompt).
1. Dependencias (§2.1) en el version catalog; plugins de kotlinx-serialization y KSP; `buildConfig`; permisos.
2. Estructura de paquetes §5.2 completa (aunque algunas carpetas queden con un archivo mínimo).
3. `core`: AppContainer, Application, Retrofit/OkHttp/interceptores, Room con `CountryEntity` (y las demás entidades de §5.4 ya declaradas), SessionStore, NetworkMonitor, tema, componentes, navegación con bottom bar.
4. `auth`: Login/Register completos contra la API.
5. `countries`: repositorio con sincronización API → Room.
6. Splash (§5.5.1) y Home con tarjetas (las que lleven a pantallas futuras muestran "Próximamente" de momento). Perfil mínimo con "Cerrar sesión".
7. Ninguna pantalla con textos hardcodeados: desde ya usa `stringResource` (en español; el inglés se agrega en Fase 5).
8. `./gradlew assembleDebug` ✅ y `./gradlew testDebugUnitTest` ✅. PR.
**Qué debe probar el usuario:** instalar en su celular desde Android Studio, registrarse, cerrar sesión, volver a entrar; activar modo avión y ver que entra con caché.

### FASE 3 — Juego completo (campaña, motor, resultados, repaso, Atlas + Wikipedia)
**Rama:** `feature/fase-3-juego` (puedes partir en 3a/3b).
1. `game/entity`: `GameMode`, `QuestionType`, `Question`, `Level` (tabla §1.4), `GameState`, `GameResult`.
2. `game/service`: `QuestionGenerator`, `GameEngine`, `ScoreCalculator` + **tests unitarios** (puntos, combos, vidas, estrellas, comodines, distractores misma región, sin repetidos).
3. `game/repository`: envío de puntajes con fallback a `PendingScoreEntity`, sincronización de pendientes, progreso (Room + `/players/me/progress`), errores (`MistakeEntity`), historial local.
4. Pantallas: ModeSelect, LevelSelect, Game, Result, Review (§5.5). Temporizador visual, comodines, feedback de colores, diálogo de salida.
5. `countries`: AtlasScreen + CountryDetailScreen con Wikipedia (§5.3); botón "Aprender más" desde resultados.
6. Home: conectar tarjetas de Campaña, Repasar errores y Atlas.
7. Build + tests ✅. PR.
**Qué debe probar el usuario:** jugar los 4 modos, perder vidas, usar los 3 comodines, ganar estrellas y desbloquear nivel 2, revisar "Repasar errores", abrir la ficha de Wikipedia; jugar en modo avión y comprobar que el puntaje se envía al volver la red.

### FASE 4 — Reto diario, Ranking y Perfil
**Rama:** `feature/fase-4-ranking-perfil`
1. `daily`: pantalla y flujo completos contra `/daily` y `/daily/submit`; estado en Home.
2. `ranking`: tabs Global / Por nivel / Diario con "Tu posición" y pull-to-refresh.
3. `profile`: estadísticas, título con barra de progreso, progreso por modo, historial (API con respaldo en Room).
4. Sincronizar pendientes al abrir Ranking/Perfil.
5. Si es necesario, ajusta el backend en esta misma rama (los cambios se despliegan solos en Render al hacer merge).
6. Build + tests ✅. PR.
**Qué debe probar el usuario:** jugar el reto diario, intentar jugarlo de nuevo (debe bloquearse), ver los 3 rankings, ver su perfil. Crear una 2.ª cuenta para ver varias personas en el ranking.

### FASE 5 — Multilenguaje, CI/CD, calidad y documentación
**Rama:** `feature/fase-5-i18n-cicd`
1. i18n completo (§5.8) con selector en Perfil. Revisa que no quede ningún texto hardcodeado (`grep` de `Text("`).
2. `.github/workflows/ci.yml` — en `pull_request` y `push` a `main`:
   - Job **backend**: Python 3.12, `pip install -r backend/requirements.txt`, `pytest` (con `JWT_SECRET=test` y `MONGODB_URI=mongodb://localhost` dummy; los tests usan mongomock).
   - Job **android**: `actions/checkout`, `actions/setup-java` (temurin **21**), `gradle/actions/setup-gradle`, `chmod +x android/gradlew` (el repo viene de Windows), `./gradlew testDebugUnitTest assembleDebug` en `android/`, `actions/upload-artifact` del APK.
3. `.github/workflows/release.yml` (CD) — en `push` a `main`: compila `assembleDebug`, renombra a `AtlasRush.apk` y publica un **GitHub Release** `build-${{ github.run_number }}` con el APK adjunto (`softprops/action-gh-release`, `permissions: contents: write`). Render ya hace el deploy continuo del backend al hacer merge en `main`; documéntalo como parte del CD.
4. Pulido: ícono de la app, nombre visible "Atlas Rush", estados vacíos/errores amables, accesibilidad básica (`contentDescription`).
5. Documentación final: `README.md` (badges de CI, capturas si el usuario las agrega, cómo instalar el APK desde Releases, link a Swagger), `docs/ARQUITECTURA.md` (diagrama §2 + capas + flujo de una petición), `docs/VIBECODING.md` completo.
6. Build + tests ✅. PR. Indica al usuario que en la pestaña **Actions** debe ver los checks en verde dentro del PR.
**Qué debe probar el usuario:** cambiar idioma en Perfil; ver checks verdes en el PR; tras el merge, descargar el APK desde *Releases*.

### FASE 6 (OPCIONAL, +3 pts) — Cola de mensajes con RabbitMQ (CloudAMQP)
**Rama:** `feature/fase-6-eventos` · **Requiere:** `CLOUDAMQP_URL` en `backend/.env` y en Render.
1. `events/publisher.py`: al guardar un puntaje (`POST /scores`) y al enviar el reto diario, publica eventos JSON `score.submitted` / `daily.submitted` en la cola durable `atlas.events` (con `pika`, conexión por publicación o reconexión robusta).
2. `events/consumer.py`: hilo en segundo plano que arranca en el `startup` de FastAPI, consume `atlas.events` y ejecuta `events/service.py`:
   - Otorga logros (idempotentes): *Primera partida*, *Nivel perfecto (3★)*, *Combo x10*, *Reto diario completado*, *1 000 puntos*, *Explorador del mundo (nivel 6 superado)*.
   - Inserta en `activity` mensajes como "ana_23 consiguió 3★ en Europa".
   - Reintenta conexión si se cae; `ack` manual tras procesar.
3. Si `CLOUDAMQP_URL` está vacío, el servicio procesa el evento **en línea** (sin cola) para que nada se rompa. Loguea qué modo está activo.
4. Endpoints `/players/me/achievements` y `/events/activity` (documentados en Swagger, tag "Eventos").
5. App: sección **Logros** en Perfil y pestaña/tarjeta **Actividad global** en Ranking.
6. Tests del service de logros (sin broker). Documenta el flujo en `docs/ARQUITECTURA.md`. PR.

### FASE 7 — Material de presentación y verificación final
**Rama:** `feature/fase-7-presentacion`
1. `docs/PRESENTACION.md`: guion de **5 diapositivas máx. (5 min)** — (1) Problema, (2) Solución/Atlas Rush, (3) Arquitectura (diagrama), (4) Tecnologías y cómo cumple la rúbrica, (5) Resultados/aprendizajes. Con el texto exacto de cada diapositiva y notas del orador (~1 min c/u).
2. Guion de **demo en vivo (≤ 15 min)** paso a paso con tiempos: Swagger en la nube → registro → campaña con comodines → resultados + Wikipedia → offline → reto diario → rankings → perfil + cambio de idioma → GitHub (PRs, Actions, Release) → MongoDB Atlas con datos.
3. Checklist de rúbrica (§9) verificada contra el código real, marcando evidencia (archivo/URL) de cada punto.
4. Revisa que README tenga la URL de Swagger en producción.
5. PR.

### FASE OPCIONAL B — Solo si el profesor exige un 3rd party "de marca" (Google/YouTube)
YouTube Data API v3 consumida **desde el backend** (la API key vive en Render, no en la app): endpoint `GET /countries/{code}/videos` que busca 3 videos "`<país>` travel" y devuelve título, miniatura y videoId; en CountryDetailScreen mostrar las miniaturas y abrir el video en la app de YouTube con un `Intent` a `https://www.youtube.com/watch?v=<id>`. Requiere que el usuario cree una API key en Google Cloud Console y la ponga como `YOUTUBE_API_KEY` en `.env` y Render.

---

## 7. Plantilla de resumen al terminar cada fase (muéstrala al usuario)
```
✅ FASE N terminada — <título>
Qué hice: (3–6 viñetas en lenguaje simple)
PR: <link>
Qué debes probar: (pasos numerados)
Qué necesito de ti para la siguiente fase: (o "nada")
Puntos de la rúbrica que cubre esta fase: ...
```

## 8. docs/VIBECODING.md (evidencia para puntos extra de IA)
Estructura:
1. **Herramienta:** Claude Code (agente de IA en terminal, equivalente a Cursor/Copilot pero agéntico).
2. **Metodología:** plan maestro por fases (`docs/PLAN_AGENTE.md`) → `CLAUDE.md` como contexto persistente → un prompt por fase → el agente trabaja en rama `feature/*` → PR → revisión humana y prueba en dispositivo → merge. Control de calidad: build + tests + CI en cada PR.
3. **Prompts avanzados usados:** por cada fase, el prompt exacto, el objetivo, técnicas aplicadas (contexto estructurado, restricciones explícitas, criterios de aceptación/"definición de terminado", descomposición en pasos, verificación automática) y resultado.
4. **Iteraciones y correcciones:** errores que surgieron y cómo se corrigieron con la IA.
5. **Reflexión:** qué hizo bien la IA, qué tuvo que revisar el humano.

## 9. Checklist de rúbrica (verifícala en Fase 7)
| Criterio | Evidencia esperada |
|---|---|
| Arquitectura & Lenguaje (15) | 100 % Kotlin + Compose; paquetes por feature con `ui/controller/service/repository/entity`; `docs/ARQUITECTURA.md` |
| Problema real (15) | §1.2 en README y diapositiva 1; repaso de errores + Atlas + offline |
| API Cloud & Swagger (15) | FastAPI en Render; `/docs` con todos los endpoints descritos, ejemplos y Authorize |
| BD Cloud (10) | MongoDB Atlas; usuarios con contraseña hasheada (bcrypt), JWT, índices únicos, validaciones |
| 3rd Party (15) | Wikipedia API (fichas) + FlagCDN (banderas) consumidas por la app |
| Git (15) | Ramas `feature/*`, PRs, `main` protegida, commits continuos |
| Exposición (5) / Demo (5) / Vestimenta (5) | `docs/PRESENTACION.md` + guion de demo (lo ejecuta el usuario) |
| Extra NoSQL (+3) | MongoDB Atlas |
| Extra Colas (+3) | Fase 6: RabbitMQ CloudAMQP con eventos reales y consumidor |
| Extra Vibecoding (+3) | `docs/VIBECODING.md` + `CLAUDE.md` + este plan |
| Extra Room (+3) | Caché de países, juego offline, cola de puntajes, repaso de errores, historial |
| Extra CI/CD + i18n (+3) | `ci.yml` + `release.yml` en GitHub Actions; `values/` + `values-en/` con selector |
