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

**Pendiente del usuario:** probar Swagger, hacer merge del PR y crear el servicio en Render.

## Siguiente: Fase 2 (app base)
Requiere la URL de Render.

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
- **Países:** 194 (el dataset marca también al Vaticano como `unMember`).
