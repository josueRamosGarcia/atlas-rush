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

## Siguiente: Fase 3 (juego completo)
Pendientes que deja la Fase 2 para la Fase 3:
- Enviar los puntajes pendientes desde el Splash y al recuperar la red.
- Las tablas `mistakes`, `progress`, `game_history` y `pending_scores` **no guardan de quién son**.
  Hay que borrarlas (o separarlas) cuando entra una cuenta distinta en el mismo celular.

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
