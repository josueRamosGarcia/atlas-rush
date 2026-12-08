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

## 4. Iteraciones y correcciones
| Fase | Problema | Cómo se corrigió |
|---|---|---|
| 1 | `backend/.env` aún no estaba ignorado por Git | `.gitignore` fue lo primero que se creó, antes de cualquier commit |
| 1 | Un comando para crear muchos archivos era demasiado largo para Windows | El agente lo dividió en partes |
| 1 | El puerto 8000 estaba ocupado por una redirección de Windows | El agente identificó la causa y usó el 8001 sin tocar la configuración |
| 1 | El plan no precisaba si el combo cuenta la pregunta actual | El agente eligió una interpretación y la anotó en `PROGRESO.md` |

## 5. Reflexión
**Lo que hizo bien la IA:** generar la estructura por capas, las pruebas y la documentación,
y detectar problemas del entorno.

**Lo que debe revisar el humano:** probar en Swagger, revisar el Pull Request y confirmar las
decisiones anotadas en `PROGRESO.md`.
