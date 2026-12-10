# Vibecoding: uso de IA en Atlas Rush

## 1. Herramienta
Claude Code (agente de IA en terminal, equivalente a Cursor/Copilot pero agéntico).

## 2. Metodología
Plan maestro por fases (`docs/PLAN_AGENTE.md`) → `CLAUDE.md` como contexto persistente →
un prompt por fase → el agente trabaja en una rama `feature/*` → Pull Request →
revisión humana y prueba → merge. Control de calidad: build + tests (y CI desde la Fase 5).

## 3. Prompts usados

### Fase 1 — Base del repo + Backend
**Prompt exacto:**
> Lee docs/PLAN_AGENTE.md completo y ejecuta la FASE 1. El archivo backend/.env ya existe con mis credenciales de MongoDB Atlas (no lo muestres ni lo subas). Sigue las reglas y el flujo de Git del plan, mantén docs/PROGRESO.md al día y registra este prompt en docs/VIBECODING.md. Al terminar crea el PR y dame el resumen con lo que debo probar.

**Objetivo:** dejar el repositorio ordenado y la API completa, probada y documentada.

**Técnicas aplicadas:** contexto estructurado en un archivo (en vez de un prompt enorme),
restricciones explícitas (secretos, flujo de Git), definición de terminado, descomposición en
pasos y verificación automática (pytest y prueba real contra la base en la nube).

**Resultado:** API FastAPI con Swagger, 34 pruebas en verde y flujo completo verificado en MongoDB Atlas.

### Fase 2 — App: arquitectura, autenticación y caché de países
**Prompt exacto:**
> Lee docs/PLAN_AGENTE.md (y docs/PROGRESO.md) y ejecuta la FASE 2. La URL de mi API en Render es: https://atlas-rush-api.onrender.com/ . Sigue las reglas y el flujo de Git del plan, compila con gradlew en cada paso y registra este prompt en docs/VIBECODING.md. Al terminar crea el PR y dime qué probar.

**Objetivo:** una app instalable con registro, inicio de sesión y países guardados para usar sin internet.

**Técnicas aplicadas:** retomar contexto desde `PROGRESO.md`, dato concreto en el prompt (URL de
la API), verificación en cada paso (compilar con Gradle) y commits pequeños.

**Resultado:** app en Kotlin + Compose con Screaming Architecture, Retrofit, Room y DataStore;
compila y pasan 11 pruebas unitarias. Falta la prueba manual en un dispositivo.

### Fase 3 — Juego completo (3a motor · 3b pantallas)
**Prompt exacto:**
> Lee docs/PLAN_AGENTE.md (y docs/PROGRESO.md) y ejecuta la FASE 3. Si es muy grande, divídela en dos PRs (3a y 3b) como permite el plan. Implementa las reglas del juego exactamente como en la sección 1.4, con tests unitarios del motor. Registra este prompt en docs/VIBECODING.md y al terminar dime qué probar.

**Objetivo:** el juego completo: motor con las reglas exactas, pantallas, repaso de errores,
cola offline de puntajes y Atlas con Wikipedia.

**Técnicas aplicadas:** referencia a una sección concreta como especificación (§1.4), permiso
explícito para dividir el trabajo en dos PR, exigencia de pruebas unitarias del motor y reglas
compartidas con el backend (la app calcula puntos y estrellas igual que `scores/service.py`).

**Resultado (3a):** motor puro en Kotlin (`GameEngine`, `QuestionGenerator`, `ScoreCalculator`,
`MistakeRules`) con 38 pruebas nuevas (49 en total, todas en verde) y repositorios con Room.

**Resultado (3b):** pantallas de modos, niveles, partida (temporizador, comodines, colores,
vibración, diálogo de salida), resultados, repaso y Atlas con ficha de Wikipedia; 59 pruebas en verde.

### Fase 4 — Reto diario, Ranking y Perfil
**Prompt exacto:**
> Lee docs/PLAN_AGENTE.md (y docs/PROGRESO.md) y ejecuta la FASE 4. Registra este prompt en docs/VIBECODING.md y al terminar dime qué probar.

**Objetivo:** reto diario calificado por el servidor, tres rankings con tu posición y un perfil con
estadísticas, progreso e historial.

**Técnicas aplicadas:** plan por fases como contexto, bitácora `PROGRESO.md` para retomar y respetar
decisiones anteriores (combo, puerto, cola offline), reutilización de componentes ya probados
(`QuestionContent`, reglas de `ScoreCalculator`) y lógica pura separada (`DailyRun`) para probarla.

**Resultado:** pantallas de reto, ranking y perfil conectadas a la API existente (el backend no
necesitó cambios); 9 pruebas nuevas (68 en total) y 34 del backend en verde.

### Fase 5 — Multilenguaje, CI/CD y documentación
**Prompt exacto:**
> Lee docs/PLAN_AGENTE.md (y docs/PROGRESO.md) y ejecuta la FASE 5 (multilenguaje es/en con selector, workflows de GitHub Actions ci.yml y release.yml, pulido y documentación final). Registra este prompt en docs/VIBECODING.md y al terminar dime qué probar.

**Objetivo:** app en español e inglés con selector, integración y entrega continuas con GitHub
Actions, ícono propio y documentación final.

**Técnicas aplicadas:** prompt que enumera los entregables de la fase, textos externalizados desde
la Fase 2 (la traducción fue solo agregar un archivo), prueba automática de paridad de claves
es/en y automatización de la entrega (APK en Releases).

**Resultado:** `values-en`, selector en el Perfil, `ci.yml` y `release.yml`, ícono de globo con rayo;
69 pruebas de la app y 34 del backend en verde.

### Fase 6 — Cola de mensajes con RabbitMQ (opcional)
**Prompt exacto:**
> Lee docs/PLAN_AGENTE.md (y docs/PROGRESO.md) y ejecuta la FASE 6. CLOUDAMQP_URL ya está en backend/.env y en Render. Registra este prompt en docs/VIBECODING.md y al terminar dime qué probar.

**Objetivo:** eventos reales con RabbitMQ (CloudAMQP): publicador, consumidor en segundo plano, logros,
actividad global y su pantalla en la app.

**Técnicas aplicadas:** definición de terminado del plan como lista de verificación, degradación
elegante (sin broker o con broker caído se procesa en línea), idempotencia con índice único,
pruebas con el broker simulado (`unittest.mock`) y una prueba de extremo a extremo contra la cola real.

**Resultado:** módulo `events` (publisher, consumer, service, controller), 9 pruebas nuevas
(43 en el backend), logros en el Perfil y pestaña "Actividad" en el Ranking en es/en.

### Fase 7 — Presentación y verificación final
**Prompt exacto:**
> Lee docs/PLAN_AGENTE.md (y docs/PROGRESO.md) y ejecuta la FASE 7: guion de diapositivas, guion de demo y verificación de la checklist de rúbrica con evidencia. Registra este prompt en docs/VIBECODING.md.

**Objetivo:** material para exponer (5 diapositivas y demo de 15 min) y comprobar cada punto de la rúbrica con evidencia real.

**Técnicas aplicadas:** verificación contra la realidad en lugar de afirmar (búsquedas en el código, `openapi.json` de producción, estado de la protección de `main`, ejecuciones de Actions, pruebas completas) y guion con plan B para cada paso de la demo.

**Resultado:** `docs/PRESENTACION.md`; la verificación encontró una prueba intermitente y se corrigió.

### Extra — Revisión del mapa de un compañero y arreglo
**Prompt exacto:**
> un compañero hizo un merge, lo puedes comprobar
>
> arregla todo, ademas me habia comentado que El mapa no carga en la página de información de atlas. (+ lista de causas probables que escribió el compañero)
>
> lo que pasa ahora es que segun el pais se muestran los nombres en el mapa con el idioma de ese pais, no se puede mostrar todo en español o ingles segun la configuracion, y añadido a eso, en los juegos por ejemplo pais capital sale mexico y la correcta mexico city, porque la capital sale en ingles teniendo la aplicacion configurada en español
>
> si tambien corrige la subregion

**Objetivo:** revisar el PR #10 (mapa con Leaflet) ya fusionado y corregir que el mapa no cargaba.

**Técnicas aplicadas:** revisar el diff y el CI antes de opinar; comparar las causas que propuso el compañero con el código real (hablaba de un iframe que ya no existía); separar el mapa en su propio archivo; avisar a la app de carga/error con un puente JavaScript.

**Resultado:** mapa servido por https con `WebViewAssetLoader`, estados de carga y error con "Reintentar", mapa vectorial (MapLibre + OpenFreeMap) en el idioma de la app y capitales en español y archivos personales de `.idea` fuera del repo.

## 4. Iteraciones y correcciones
| Fase | Problema | Cómo se corrigió |
|---|---|---|
| 1 | `backend/.env` aún no estaba ignorado por Git | `.gitignore` fue lo primero que se creó, antes de cualquier commit |
| 1 | Un comando para crear muchos archivos era demasiado largo para Windows | El agente lo dividió en partes |
| 1 | El puerto 8000 estaba ocupado por una redirección de Windows | El agente identificó la causa y usó el 8001 sin tocar la configuración |
| 1 | El plan no precisaba si el combo cuenta la pregunta actual | El agente eligió una interpretación y la anotó en `PROGRESO.md` |
| 2 | Un reemplazo automático dejó mal un `import` en `MainActivity` | La compilación lo detectó y el agente lo corrigió antes del commit |
| 2 | La API gratuita tardó 37 s en despertar | Tiempos de espera de 60 s y aviso "Despertando servidor…" |
| 3a | Las tablas locales no sabían de qué usuario eran (pendiente de la Fase 2) | Columna `owner` en errores, progreso, historial y puntajes pendientes |
| 3b | Un `\p` de una expresión regular perdió una barra al escribir el archivo desde la terminal | La compilación lo detectó y se corrigió |
| 3b | En Wikipedia, "Georgia" (inglés) y "Congo" llevaban a páginas de desambiguación y "Micronesia" a la región | El agente consultó los 194 países en la API real y agregó títulos especiales para esos casos |
| 3b | El celular conectado estaba bloqueado: no se pudo ver la app | Se instaló y se revisó el registro (sin errores); la prueba visual queda para el humano |
| 3a | El plan no decía si "Saltar" corta la racha ni cómo se combina +5 s con el máximo de 750 | El agente decidió (no la corta; los segundos se limitan al tiempo del nivel), lo probó y lo anotó en `PROGRESO.md` |
| 4 | El plan pide "historial con API y respaldo en Room" pero el perfil completo solo existe en la API | Se guarda la última copia del perfil en DataStore y el historial local sale de Room |
| 5 | El ícono seguía siendo el robot de Android | Se dibujó un globo con rayo como vector adaptable y se borraron los `.webp` |
| 6 | `backend/.env` ya trae `CLOUDAMQP_URL`: las pruebas habrían usado la cola real | `conftest.py` fuerza `CLOUDAMQP_URL=""` en los tests |
| 6 | Un script de edición falló a medias (un argumento mal escrito) y dejó un archivo vacío | La compilación lo habría detectado; el agente revisó el estado, reescribió el archivo y repitió el resto |
| 6 | Probar con la cola real escribe en la base de producción | Se usó un usuario `zz_fase6_test` y se borraron sus datos al terminar |
| 5 | Los workflows no se pueden probar en la PC (corren en GitHub) | Se ejecutaron en local los mismos comandos (`gradlew`, `pytest` con las variables del CI) y se revisan en el PR |
| 7 | Una prueba del backend falló una vez de 8 corridas: dos puntajes en el mismo milisegundo empataban en el orden del historial | `/scores/me` desempata por `_id`; 4 corridas seguidas en verde |
| 7 | La rama `main` parecía sin protección (la API clásica devolvió 404) | Se revisaron los *rulesets* de GitHub: `proteger-main` está activo (exige PR, bloquea borrado y force push) |
| Extra | Las causas que anotó el compañero hablaban de un iframe, pero el código fusionado ya usaba Leaflet | Se revisaron sobre el código real: aplicaban el origen `file://` (sin Referer), la falta de manejo de errores y el plan B que apilaba capas |
| Extra | En esta PC no hay emulador ni `adb` | Se compiló y probó en local; la prueba visual del mapa queda para el humano |
| Extra | Tras el primer arreglo el mapa seguía como un cuadro oscuro | Con la depuración remota del WebView en el celular se vio que el `div` del mapa medía 0 px: `AndroidView` crea el WebView con `WRAP_CONTENT`. Se cambió a `MATCH_PARENT` |
| Extra | Con el mapa ya visible, los mosaicos de CARTO decían "API key required" (respondían 200, así que el plan B no saltaba) | Se cambió a mosaicos de OpenStreetMap (sin clave); en modo oscuro se invierten con CSS. Probado en el celular por depuración remota: 4 de 4 mosaicos cargados |
| Extra | Los nombres del mapa salían en el idioma de cada país, y en el juego la capital salía en inglés ("Mexico City") | Mapa vectorial MapLibre + OpenFreeMap con `name:es`/`name:en`; campo `capital_es` (Wikidata) en backend y app |
| Extra | Se probaron antes Wikimedia (bloquea uso externo, 403) y el fondo gris de Esri (trae nombres en inglés) | Se compararon mosaicos reales antes de decidir; MapLibre 6 viene en módulos separados, así que se usó la 5.24.1 (un solo archivo) |
| Extra | Subir la versión de Room con migración destructiva habría borrado historial y puntajes pendientes | Migración 2 → 3 con `ALTER TABLE`; probado en el celular: siguió la sesión y los 2 errores guardados |
| Extra | La semilla de MongoDB solo se cargaba si la colección estaba vacía: `capital_es` nunca llegaría a producción | `sync_seed()` reemplaza solo los países que cambiaron; `mongomock` no soporta `bulk_write`, por eso se usa `replace_one` |
| Extra | La subregión también salía en inglés ("North America") | Son 24 valores fijos: se tradujeron con recursos es/en, igual que las regiones, y una prueba revisa que las 24 tengan texto |
| Extra | El ranking no mostraba la partida recién jugada hasta deslizar para recargar | La pestaña guarda su ViewModel (`saveState`/`restoreState`) y la carga estaba solo en `init`. Ahora recarga al volver a la pantalla, y envía los pendientes antes de descargar (antes iban en paralelo) |

## 5. Reflexión
**Lo que hizo bien la IA:** generar la estructura por capas, las pruebas y la documentación,
y detectar problemas del entorno.

**Lo que debe revisar el humano:** probar en Swagger, revisar el Pull Request y confirmar las
decisiones anotadas en `PROGRESO.md`.
