# Progreso

## Fase 1 — Base del repo + Backend (rama `feature/fase-1-backend`)
- [x] 1. `.gitignore` (verificado: `backend/.env` ignorado)
- [x] 2. `CLAUDE.md`
- [x] 3. Documentos base y `README.md`
- [x] 4. Semilla de países (194 con capital)
- [x] 5. Backend completo (sin eventos de Fase 6)
- [x] 6. Tests: 34 en verde
- [x] 7. Prueba real contra MongoDB Atlas (usuario de prueba borrado al terminar)
- [x] 8. `backend/README.md` (local + Render)
- [x] 9. Pull Request

Merge hecho y API desplegada en https://atlas-rush-api.onrender.com/

## Fase 2 — App base (rama `feature/fase-2-app-base`)
- [x] 1. Dependencias, KSP, `buildConfig`, URL de la API y permisos
- [x] 2. Estructura de paquetes (las carpetas de fases futuras tienen un archivo mínimo)
- [x] 3. `core`: contenedor, red, Room, sesión, conectividad, tema, componentes y navegación
- [x] 4. Login y registro
- [x] 5. Sincronización de países a Room
- [x] 6. Splash, Inicio y Perfil mínimo con "Cerrar sesión"
- [x] 7. Todos los textos en `strings.xml`
- [x] 8. `assembleDebug` y 11 pruebas unitarias en verde; Pull Request

**Pendiente del usuario:** probar en el celular (la app no se ha ejecutado en ningún
dispositivo: no había emulador ni celular conectado) y hacer merge del PR.

Merge hecho (PR #2).

## Fase 3 — Juego completo (dividida en dos PR)
### 3a — Motor del juego (rama `feature/fase-3a-motor-juego`)
- [x] 1. `game/entity`: `GameMode`, `QuestionType`, `Question`, `Level`, `GameState`, `GameResult` y DTOs de puntajes
- [x] 2. `game/service`: `QuestionGenerator`, `GameEngine`, `ScoreCalculator`, `MistakeRules` + 38 pruebas nuevas
- [x] 3. `game/repository`: puntajes con cola offline, progreso (Room + `/players/me/progress`), errores e historial
- [x] 4. Pendientes de la Fase 2 resueltos: los puntajes pendientes se envían en el Splash y al volver la red;
  las tablas del juego guardan su dueño (`owner`), así dos cuentas en el mismo celular no se mezclan
- [x] 5. `assembleDebug` y 49 pruebas en verde; Pull Request

### 3b — Pantallas (rama `feature/fase-3b-pantallas`, sale de la 3a)
- [x] 1. ModeSelect y LevelSelect (estrellas y candados)
- [x] 2. GameScreen (temporizador, comodines, colores, diálogo de salida)
- [x] 3. ResultScreen (envío del puntaje, nuevo récord, países fallados)
- [x] 4. ReviewScreen (repaso sin vidas ni tiempo)
- [x] 5. Atlas + ficha con Wikipedia y botón "Aprender más"
- [x] 6. Conectar tarjetas del Inicio; `assembleDebug` y 59 pruebas en verde; Pull Request

**Pendiente del usuario:** hacer merge primero del PR de la 3a y luego del de la 3b, y probar en el
celular (se instaló por USB, pero estaba bloqueado y no se pudo revisar la pantalla).
El Reto diario sigue como "Próximamente" (Fase 4).

## Fase 4 — Reto diario, Ranking y Perfil (rama `feature/fase-4-ranking-perfil`)
- [x] 1. Reto diario: carga `/daily`, 10 preguntas de 12 s sin vidas, envío a `/daily/submit`, resultado y posición
- [x] 2. Tarjeta del Inicio con el estado del reto (disponible / ya jugado / necesita internet)
- [x] 3. Ranking: pestañas Global / Por nivel / Diario, "Tu posición" y pull-to-refresh
- [x] 4. Perfil: estadísticas, barra al siguiente título, progreso por modo e historial (API con respaldo en Room)
- [x] 5. Los puntajes pendientes se envían al abrir Ranking y Perfil
- [x] 6. Backend sin cambios (34 pruebas en verde); `assembleDebug` y 68 pruebas de la app en verde; Pull Request

**Pendiente del usuario:** hacer merge del PR y probar en el celular (ver "Qué probar" en el PR).

## Fase 5 — Multilenguaje, CI/CD y documentación (rama `feature/fase-5-i18n-cicd`)
- [x] 1. Inglés completo (`values-en/strings.xml`) y selector Español/English en el Perfil
- [x] 2. Manifest: `localeConfig` y `AppLocalesMetadataHolderService`; prueba de que es/en tengan las mismas claves
- [x] 3. `ci.yml` (pytest + JUnit + APK) y `release.yml` (Release con `AtlasRush.apk`)
- [x] 4. Ícono propio (globo con rayo) en lugar del robot de Android
- [x] 5. README (badges, instalar APK, CI/CD), ARQUITECTURA y VIBECODING
- [x] 6. `assembleDebug` y 69 pruebas de la app + 34 del backend en verde; Pull Request

**Pendiente del usuario:** probar el cambio de idioma en el celular, ver los checks en el PR y,
tras el merge, descargar el APK desde Releases. Quedan las Fases 6 (opcional) y 7.

## Fase 6 — Eventos con RabbitMQ (rama `feature/fase-6-eventos`)
- [x] 1. `events/publisher.py`: publica `score.submitted` y `daily.submitted` en la cola durable `atlas.events`
- [x] 2. `events/consumer.py`: hilo con reconexión y *ack* manual; `events/service.py`: 6 logros idempotentes y actividad
- [x] 3. Sin `CLOUDAMQP_URL` (o si el broker falla) los eventos se procesan en línea; el log indica el modo
- [x] 4. Endpoints `/players/me/achievements` y `/events/activity` (tag "Eventos")
- [x] 5. App: logros en el Perfil y pestaña "Actividad" en el Ranking (es/en)
- [x] 6. Prueba real con CloudAMQP (publicó, consumió y otorgó logros; datos de prueba borrados);
  43 pruebas del backend y las de la app en verde; Pull Request

**Pendiente del usuario:** hacer merge del PR y probar (ver "Qué probar" en el PR). Queda la Fase 7.

## Fase 7 — Presentación y verificación final (rama `feature/fase-7-presentacion`)
- [x] 1. `docs/PRESENTACION.md`: 5 diapositivas con texto exacto y notas del orador
- [x] 2. Guion de demo de 15 min con tiempos, preparación previa y plan B
- [x] 3. Checklist de rúbrica verificada contra el código y la API en producción (con evidencia)
- [x] 4. README con la URL de Swagger en producción y enlace a la presentación
- [x] 5. Arreglo de una prueba intermitente (`/scores/me` empataba por milisegundo); 43 + 69 pruebas en verde; Pull Request

**Pendiente del usuario:** hacer merge del PR, ensayar la demo una vez y llevar el celular con la APK.

## Extra — Mapa del país en el Atlas (PR #10 de Eduardo + arreglo en `feature/fix-mapa-atlas`)
- [x] 1. Revisión del merge del PR #10 (mapa con Leaflet en la ficha del país): compila y pasa CI
- [x] 2. Arreglo "el mapa no carga": la página ya no se abre desde `file://`, sino por https con
      `WebViewAssetLoader` (los servidores de mapas reciben origen y Referer válidos); sin contenido mixto ni acceso a archivos
- [x] 3. Indicador de carga y mensaje de error con "Reintentar" (usa `country_map_error`); espera máxima 15 s
- [x] 4. Mosaicos solo de OpenStreetMap: CARTO ahora exige API key (mostraba "apikey required"); modo oscuro con filtro CSS
- [x] 5. Código del mapa movido a `countries/ui/CountryMap.kt` y HTML a `assets/leaflet/map.html`; prueba de coordenadas
- [x] 7. El mapa salía como un cuadro oscuro: el WebView medía 0 px de alto por `WRAP_CONTENT`; ahora usa `MATCH_PARENT`
- [x] 8. Mapa con MapLibre + OpenFreeMap (vectorial, sin API key): los nombres salen en el idioma de la app (`name:es` / `name:en`)
- [x] 9. Capitales en español: campo `capital_es` en backend (194, de Wikidata + 6 a mano) y en la app (`displayCapital`), migración de Room 2 → 3 sin borrar datos
- [x] 10. El backend sincroniza la semilla en cada arranque (antes solo si la colección estaba vacía)
- [x] 11. Subregiones traducidas en la app (24, con `subregionLabel` y recursos es/en; no cambia el backend)
- [x] 6. Se dejan de subir `.idea/deploymentTargetSelector.xml` y `.idea/deviceManager.xml` (configuración personal)

**Verificado en el celular del usuario:** mapa en español (Portugal, México), migración sin perder sesión ni errores guardados.
**Pendiente del usuario:** hacer merge del PR. Render despliega solo; al arrancar, el backend agrega `capital_es` a MongoDB y la app la descarga en el siguiente inicio con internet.

## Decisiones tomadas (respetarlas en las fases siguientes)
- **Combo:** el multiplicador usa los aciertos seguidos *antes* de la pregunta actual:
  aciertos 1–3 → ×1, 4–6 → ×2, 7 en adelante → ×3. El `GameEngine` de la app debe hacer igual.
- **Estrellas:** con 3 o más errores o con `total = 0` son 0★.
- **`POST /scores`** también rechaza `max_combo > correct`.
- **Reto diario:** también suma a partidas, aciertos y mejor combo del perfil, no solo a puntos.
  Se rechaza (400) si las preguntas son de otro día (la fecha cambia a medianoche UTC).
- **`accuracy`** va de 0 a 100. **`title`** llega en español: para la Fase 5 la app debe
  calcularlo desde `total_points` y traducirlo.
- **Puerto local:** 8001 (el 8000 está ocupado en la PC del usuario).
- **App:** `MainActivity` ya es `AppCompatActivity` con tema AppCompat (lista para el idioma).
- **App:** `allowBackup="false"` para que el token no se copie en respaldos.
- **App:** después de login/registro se pasa por el Splash para descargar los países.
- **Países:** 194 (el dataset marca también al Vaticano como `unMember`).
- **Saltar (comodín):** cambia la pregunta por una de reserva (se generan 10 + 1). No quita vida,
  no da puntos, **no corta la racha** y la pregunta saltada no cuenta en `total`.
- **+5 s:** los puntos usan como máximo los segundos del nivel, así nunca se pasa de 750 por pregunta.
- **Segundos restantes** para los puntos: se redondean hacia arriba (responder al instante en el
  nivel 1 cuenta 15 s).
- **Game Over:** `total` = preguntas respondidas (incluida la que quitó la última vida).
- **Distractores:** siempre de la región del país correcto (también en el nivel Mundo); en
  preguntas de capital no se repite una capital igual a la correcta.
- **Repaso:** solo los fallos (incorrecta o tiempo agotado) entran a la lista; los aciertos en
  campaña no la cambian. Sale tras 2 aciertos seguidos **en el repaso**.
- **Cola offline:** se reintenta si no hubo red, error 5xx, 408, 429 o 401. Otros errores (400/422)
  se descartan porque el servidor nunca los aceptaría.
- **Room v2:** las tablas del juego llevan `owner`; al actualizar la app se borran los datos locales
  (`fallbackToDestructiveMigration`) y los países se vuelven a descargar en el Splash.
- **Wikipedia:** algunos nombres cortos llevan a una página de desambiguación o a la región
  (Congo, Rep. Dem. del Congo, Palaos/Palau, Georgia en inglés y Micronesia). Se revisaron los 194
  países en ambos idiomas y esos usan un título especial (`CountryInfoService.SPECIAL_TITLES`).
- **Imágenes:** Coil usa nuestro cliente OkHttp con User-Agent (Wikimedia puede rechazar imágenes sin él).
- **Reloj:** se pausa si la app pasa a segundo plano o mientras está abierto el diálogo de salir.
- **Salir a media partida:** no guarda ni envía el puntaje (pero los errores ya cometidos sí quedan para el repaso).
- **Repaso:** rondas de hasta 10 errores al azar; fallar en el repaso suma otro error.
- **Resultado:** pasa de la partida a Resultados en memoria (`LastGameStore`) y se entrega una sola vez,
  para que el puntaje nunca se envíe dos veces.
- **Reto diario:** si sales a media partida no se envía nada, así que puedes volver a intentarlo ese día
  (el servidor solo cuenta el envío final). Los fallos del reto también van a "Repasar errores".
  Si pasa la medianoche UTC jugando, el servidor responde 400 y la app avisa que ese reto ya no cuenta.
- **Reto diario:** la app calcula puntos y combo solo para mostrarlos; los que valen son los del servidor.
- **Perfil sin internet:** las estadísticas son la última copia guardada (DataStore, `profile_cache`);
  el historial sale de Room. Se borran al iniciar sesión con otra cuenta.
- **Idioma:** el selector está en el Perfil y usa `AppCompatDelegate` (la app se recrea al cambiar).
  El idioma por defecto es el del celular si es español o inglés; otro idioma cae en español.
- **Íconos:** se borraron los `.webp` del robot; con minSdk 26 basta el ícono adaptable vectorial.
- **CI/CD:** el APK publicado es de *debug* (sin keystore, para no manejar secretos).
- **Eventos:** los mensajes de actividad se guardan en español e inglés (`message` / `message_en`) y la app
  muestra el del idioma actual; los logros se traducen en la app por su código.
- **Eventos:** se registra actividad por cada logro nuevo, por cada 3★ y por cada reto diario terminado
  (no por cada partida, para no llenar la lista). "Nivel 6 superado" = ≥1★ en el nivel 6.
- **Eventos:** si la publicación a RabbitMQ falla, el evento se procesa en línea; si falla el
  procesamiento, solo se registra en el log (la partida ya estaba guardada).
- **Tests:** `conftest.py` fuerza `CLOUDAMQP_URL=""` para que las pruebas nunca usen el broker real.
- **Historial de puntajes:** `/scores/me` ordena por fecha y desempata por `_id` (dos partidas en el mismo milisegundo).
- **Mapa:** MapLibre GL 5 + estilos de OpenFreeMap (`positron` / `dark`), servido desde `https://appassets.androidplatform.net/assets/map/` (nunca `file://`). Los textos usan `name:<idioma>` → `name_en` → `name`.
- **Capitales:** `capital` (inglés) y `capital_es`; la app muestra `displayCapital(idioma)` y si falta la traducción usa la de inglés.
- **Subregiones:** el backend las manda en inglés y la app las traduce con `subregionLabel()`; si llega una desconocida, se muestra tal cual.
- **Room:** a partir de la v3, los cambios de tablas llevan `Migration` (la migración destructiva borraría historial y puntajes pendientes).
- **Ranking:** se recarga cada vez que la pantalla vuelve a verse (`LifecycleResumeEffect`), porque la pestaña inferior guarda su ViewModel y `init` no se repite. Antes de descargar, envía los puntajes pendientes.
