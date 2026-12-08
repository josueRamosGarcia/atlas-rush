# Atlas Rush — reglas para el agente

Juego de preguntas de geografía (banderas, países, capitales). Monorepo:
`android/` (Kotlin + Jetpack Compose), `backend/` (FastAPI + MongoDB Atlas), `docs/`.
Proyecto escolar de un solo desarrollador **principiante**: explica en español y en simple.

**El plan completo está en `docs/PLAN_AGENTE.md`.** Ejecuta solo la fase que pida el usuario.
Al retomar una sesión, lee `docs/PROGRESO.md`. No cambies el stack.

## Reglas no negociables
1. Nunca commit ni push directo a `main`: ramas `feature/...` + Pull Request. No hagas merge.
2. Nunca subas secretos (`backend/.env`, `local.properties`, keystores, tokens). No imprimas ni modifiques `backend/.env`.
3. App 100 % Kotlin + Jetpack Compose (sin XML de layouts, sin Java).
4. Screaming Architecture: carpetas por funcionalidad con `ui`, `controller`, `service`, `repository`, `entity`.
5. Tras cada cambio: Android `./gradlew assembleDebug`; backend `pytest`. No avances si falla.
6. Librerías Android nuevas van en `android/gradle/libs.versions.toml` (ojo con la versión de KSP).
7. Fin de fase: actualiza `docs/PROGRESO.md` y `docs/VIBECODING.md`, crea el PR con `gh` y da el link.
8. Si hace falta algo que solo el usuario puede hacer, detente y pídelo.
9. Commits en español, Conventional Commits: `feat(game): agrega temporizador`.

## Flujo de Git
```bash
git checkout main && git pull origin main
git checkout -b feature/fase-N-nombre
git add -A && git status        # revisa que no haya secretos
git commit -m "feat(modulo): descripción"
git push -u origin feature/fase-N-nombre
gh pr create --base main --title "Fase N: <título>" --body "<cambios, cómo probar, rúbrica>"
```

## Comandos (Windows, Git Bash)
```bash
cd android && ./gradlew assembleDebug testDebugUnitTest
cd backend && py -3.12 -m venv .venv
.venv/Scripts/python.exe -m pip install -r requirements.txt
.venv/Scripts/python.exe -m pytest
.venv/Scripts/python.exe -m uvicorn app.main:app --reload --port 8001   # /docs (el 8000 está ocupado en esta PC)
```
