# Presentación — Atlas Rush 🌍⚡

Tres partes: **A)** 5 diapositivas (5 min), **B)** demo en vivo (≤ 15 min) y **C)** checklist de rúbrica
verificada con evidencia. Verificado el 2026-12-09 contra `main` (PR #8 ya mergeado).

---

## A) Diapositivas (5 máx., ~1 min cada una)

### Diapositiva 1 — El problema
**Título:** Estudiar geografía con listas no funciona

**Texto en pantalla:**
- Estudiantes de secundaria y preparatoria (y viajeros) deben memorizar países, capitales y banderas.
- Las listas son aburridas.
- No dan retroalimentación inmediata.
- No te dicen **en qué fallas**.

**Notas del orador (~1 min):**
"Todos hemos tenido que memorizar países y capitales para un examen. Estudiar leyendo una lista es
pasivo: no sabes si realmente aprendiste hasta que te equivocas en el examen. Y si te equivocas, nadie
te dice qué repasar. Quise resolver eso con una app que convierte el estudio en práctica activa."

### Diapositiva 2 — La solución: Atlas Rush
**Título:** Atlas Rush: aprende geografía jugando

**Texto en pantalla:**
- 4 modos: Bandera→País, País→Capital, País→Bandera y Mixto.
- Campaña de 6 niveles (Américas → Mundo), con tiempo, 3 vidas, combos y 3 comodines.
- **Repasar errores:** la app guarda lo que fallas y te lo vuelve a preguntar.
- **Atlas:** ficha de cada país con información de Wikipedia.
- Reto diario, ranking global y logros.
- Funciona **sin internet** y en **español / English**.

**Notas del orador (~1 min):**
"Atlas Rush es un juego de preguntas. Cada respuesta te da retroalimentación al instante. Lo que lo
hace útil para estudiar es el repaso de errores: lo que fallas vuelve hasta que lo aciertas dos veces
seguidas. Si quieres saber más de un país, abres su ficha con datos de Wikipedia. Y para que dé
ganas de volver: reto diario, ranking y logros."

### Diapositiva 3 — Arquitectura
**Título:** Arquitectura

**Diagrama (pegar en la diapositiva; el mismo de `docs/ARQUITECTURA.md`):**
```
App Android (Kotlin + Compose · Room · DataStore)
   │  HTTPS / JSON                         │ Retrofit                 │ Coil
   ▼                                       ▼                          ▼
API REST FastAPI (Render) ── pymongo ──▶ MongoDB Atlas      Wikipedia API     FlagCDN
   │                                       (NoSQL, nube)      (3rd party)      (banderas)
   └── pika ──▶ RabbitMQ (CloudAMQP) ──▶ consumidor ──▶ logros + actividad global
```

**Texto en pantalla:**
- Screaming Architecture: carpetas por funcionalidad, y dentro `ui · controller · service · repository · entity`.
- Swagger en `/docs`.

**Notas del orador (~1 min):**
"La app habla con mi propia API en FastAPI, desplegada en Render, que guarda todo en MongoDB Atlas.
La app además consume dos servicios de terceros: Wikipedia para las fichas y FlagCDN para las banderas.
Cuando guardas un puntaje, la API publica un evento en RabbitMQ y un consumidor en segundo plano
otorga logros y registra la actividad global. Tanto la app como la API están organizadas por
funcionalidad, no por tipo de archivo."

### Diapositiva 4 — Tecnologías y rúbrica
**Título:** Tecnologías y cómo cumplen la rúbrica

| Rúbrica | Qué usé |
|---|---|
| Arquitectura y lenguaje | 100 % Kotlin + Jetpack Compose, Screaming Architecture |
| Problema real | Repaso de errores, Atlas, modo sin conexión |
| API en la nube y Swagger | FastAPI en Render, 16 endpoints documentados en `/docs` |
| BD en la nube | MongoDB Atlas, contraseñas con bcrypt, JWT, índices únicos |
| 3rd party | Wikipedia API + FlagCDN |
| Git | Ramas `feature/*`, 8+ Pull Requests, `main` protegida |
| Extras | Room · RabbitMQ · CI/CD con GitHub Actions · español/inglés · vibecoding con Claude Code |

**Notas del orador (~1 min):**
"Cada decisión técnica responde a un punto de la rúbrica. Lo más importante: todo el código de la app
es Kotlin con Compose, la API está en la nube con Swagger completo, la base es NoSQL en Atlas, y el
trabajo en Git fue siempre por ramas y Pull Requests con una rama principal protegida. Como extras:
Room para el modo sin conexión, RabbitMQ para eventos, GitHub Actions para CI/CD y dos idiomas."

### Diapositiva 5 — Resultados y aprendizajes
**Título:** Resultados y aprendizajes

**Texto en pantalla:**
- App + API funcionando en producción.
- **112 pruebas automáticas** (69 de la app + 43 del backend), todas en verde.
- Cada Pull Request pasa por CI; cada merge publica un APK en Releases.
- Desarrollado en 7 fases con IA (Claude Code), con revisión y pruebas humanas.
- Aprendí: Kotlin/Compose, FastAPI, MongoDB, Git con PRs, CI/CD y a trabajar con un agente de IA.
- Siguiente paso: más modos de juego y publicar en Play Store.

**Notas del orador (~1 min):**
"El resultado es una app completa que ya funciona en la nube. Lo que más me enseñó fue dividir un
proyecto grande en fases pequeñas y verificar cada una con pruebas automáticas. La IA escribió mucho
código, pero yo tuve que decidir, probar en el celular y revisar cada Pull Request. Gracias."

---

## B) Guion de demo en vivo (≤ 15 min)

### Antes de empezar (haz esto 10 min antes)
- [ ] Abre https://atlas-rush-api.onrender.com/health para **despertar Render** (el plan gratis duerme).
- [ ] Celular con la APK instalada (última de Releases), con datos o Wi-Fi, volumen bajo y notificaciones apagadas.
- [ ] Pantalla del celular proyectada (scrcpy o Android Studio *Running Devices*).
- [ ] Pestañas listas en el navegador: Swagger, GitHub (PRs, Actions, Releases) y MongoDB Atlas (*Browse Collections*), con sesión iniciada.
- [ ] Una cuenta de respaldo ya creada, por si falla el registro en vivo.
- [ ] Prueba la demo completa una vez el día anterior.

| Min | Paso | Qué hacer / decir | Si falla |
|---|---|---|---|
| 0:00 | **1. Swagger en la nube** | Abre `https://atlas-rush-api.onrender.com/docs`. Muestra los tags (Autenticación, Jugadores, Países, Puntajes, Ranking, Reto diario, Eventos, Sistema) y el botón **Authorize**. Ejecuta `GET /countries` con *Try it out*: 194 países. | Muestra capturas |
| 1:30 | **2. Registro** | En el celular: *Registrarse* con un usuario nuevo (p. ej. `demo_01`). Di: "la contraseña se guarda con bcrypt y el servidor devuelve un JWT". | Entra con la cuenta de respaldo |
| 3:00 | **3. Campaña con comodines** | Jugar → un modo → Nivel 1. Responde 2–3 aciertos para mostrar **racha/multiplicador**; usa **50/50**, **+5 s** y **Saltar**; falla una a propósito (se pierde una vida). | Continúa; no hace falta terminar con 3★ |
| 6:00 | **4. Resultados + Wikipedia** | Termina la partida: estrellas, puntos, nuevo récord. En un país fallado toca **Aprender más** → ficha con extracto de Wikipedia y "Fuente: Wikipedia". | Abre el Atlas y elige otro país |
| 7:30 | **5. Modo sin conexión** | Activa **modo avión**. Muestra el banner "Modo offline", juega una partida corta y llega a resultados: "se enviará cuando tengas conexión". Desactiva el modo avión y espera: el puntaje se envía solo. | Solo explica con la diapositiva 3 |
| 9:00 | **6. Reto diario** | Inicio → Reto diario (10 preguntas, 12 s, sin vidas; el **servidor califica**). Termina y muestra tu posición. Intenta entrar otra vez: queda bloqueado ("ya jugado"). | Muestra `/daily` en Swagger |
| 10:30 | **7. Rankings** | Ranking → *Global*, *Por nivel*, *Diario* y **Actividad** (logros y mensajes generados por RabbitMQ). Señala "Tu posición". | — |
| 11:30 | **8. Perfil + idioma** | Perfil: título y barra al siguiente título, estadísticas, progreso por modo, historial, **logros**. Cambia a **English** y vuelve a Español. | — |
| 12:30 | **9. GitHub** | Pestaña *Pull Requests* (8 PR mergeados, cada fase en su rama `feature/*`), *Actions* (CI en verde) y *Releases* (`AtlasRush.apk`). Menciona la regla que protege `main`. | Muestra capturas |
| 14:00 | **10. MongoDB Atlas** | *Browse Collections* → `players` (campo `password_hash`, no la contraseña), `scores`, `daily_results`, `achievements`, `activity`. Aparece el usuario creado en el paso 2. | Muestra capturas |
| 15:00 | Cierre | "Gracias, ¿preguntas?" | — |

### Preguntas probables
- **¿Cómo evitas trampas?** Las estrellas se calculan en el servidor y el reto diario lo califica el servidor.
- **¿Por qué tarda la primera vez?** Render gratis duerme el servicio; la app muestra "Despertando servidor…".
- **¿Qué hace RabbitMQ?** Desacopla el guardado del puntaje de los logros; si no hay broker, se procesa en línea.
- **¿Qué hizo la IA y qué hiciste tú?** Ver `docs/VIBECODING.md`.

---

## C) Checklist de rúbrica con evidencia

Verificada el 2026-12-09. ✅ = comprobado en el código o en producción. 🧑 = lo hace el humano el día de la exposición.

| Criterio (pts) | Estado | Evidencia |
|---|---|---|
| **Arquitectura y lenguaje (15)** | ✅ | Cero archivos `.java` y cero layouts XML en `android/` (búsqueda hecha). Paquetes por funcionalidad en `android/app/src/main/java/com/atlasrush/app/`: `auth`, `home`, `countries`, `game`, `daily`, `ranking`, `profile` con `ui/controller/service/repository/entity` donde aplica (`home` solo tiene `ui` y `controller`; `ranking` y `profile` no tienen `service` porque no tienen lógica de negocio propia). Documentado en `docs/ARQUITECTURA.md`. |
| **Problema real (15)** | ✅ | README (secciones "El problema" y "La solución"); diapositiva 1; repaso de errores (`game/`), Atlas con Wikipedia (`countries/`), modo sin conexión (Room). |
| **API Cloud y Swagger (15)** | ✅ | https://atlas-rush-api.onrender.com/docs responde. `openapi.json` en producción: 16 endpoints, todos con tag (8 tags en español), esquema `HTTPBearer` (botón **Authorize**), descripción general y 13 ejemplos en los esquemas. `GET /health` → `ok`. |
| **BD Cloud (10)** | ✅ | MongoDB Atlas: la API en producción devuelve 194 países desde Atlas. Contraseñas con bcrypt (`backend/app/core/security.py`), JWT, índices únicos en `players.username`, `daily_results (player_id, date)` y `achievements (player_id, code)` (`backend/app/core/database.py`), validaciones con Pydantic. |
| **3rd Party (15)** | ✅ | Wikipedia (MediaWiki API): `countries/repository/WikipediaApi.kt`. FlagCDN: `core/ui/components/FlagImage.kt`. Ambos consumidos por la app. |
| **Git (15)** | ✅ | 8 Pull Requests ya mergeados (#1–#8, uno por fase y un fix) desde ramas `feature/*` y `fix/*`; commits en español con Conventional Commits. `main` protegida con un *ruleset* activo (`proteger-main`: exige Pull Request, bloquea borrado y *force push*). |
| **Exposición (5) / Demo (5) / Vestimenta (5)** | 🧑 | Guion en las secciones A y B de este archivo; lo ejecuta el usuario. |
| **Extra NoSQL (+3)** | ✅ | MongoDB Atlas (6 colecciones: `players`, `countries`, `scores`, `daily_results`, `achievements`, `activity`). |
| **Extra Colas (+3)** | ✅ | `backend/app/events/` (publisher, consumer, service); cola durable `atlas.events` en CloudAMQP. En producción `/events/activity` ya devuelve mensajes de logros generados por el consumidor. 9 pruebas en `backend/tests/test_events.py`. |
| **Extra Vibecoding (+3)** | ✅ | `docs/VIBECODING.md` (prompt exacto de cada fase), `CLAUDE.md`, `docs/PLAN_AGENTE.md`. |
| **Extra Room (+3)** | ✅ | `core/database/` (`AtlasDatabase`, DAO) con 5 entidades: países, puntajes pendientes, errores, historial y progreso. |
| **Extra CI/CD + i18n (+3)** | ✅ | `.github/workflows/ci.yml` y `release.yml`; última ejecución en `main` en verde y Release `build-3` publicado. `values/strings.xml` y `values-en/strings.xml` (con prueba de que ambos tengan las mismas claves) y selector en el Perfil. |

### Resultado de las verificaciones automáticas
- Backend: `pytest` → 43 pruebas en verde.
- App: `./gradlew testDebugUnitTest assembleDebug` → 69 pruebas en verde, APK compila.
- GitHub Actions: `CI` y `Release` en verde en el último push a `main`.

### Detalles honestos para no llevarse sorpresas
- El APK de Releases es de **debug** (sin keystore, para no manejar secretos).
- Si la API estaba dormida, la primera petición tarda ~30–40 s: despiértala antes (`/health`).
- Las capitales se muestran con el nombre internacional/inglés del dataset.
- La búsqueda de `Text("` en la app solo encuentra `RankingScreen.kt`, y ahí el texto del nivel
  se arma con un número y un `stringResource`: no hay frases fijas en español o inglés.
- Se corrigió en esta fase una prueba intermitente del backend (ver `docs/VIBECODING.md`).
