# Atlas Rush 🌍⚡

[![CI](https://github.com/josueRamosGarcia/atlas-rush/actions/workflows/ci.yml/badge.svg)](https://github.com/josueRamosGarcia/atlas-rush/actions/workflows/ci.yml)
[![Release](https://github.com/josueRamosGarcia/atlas-rush/actions/workflows/release.yml/badge.svg)](https://github.com/josueRamosGarcia/atlas-rush/releases/latest)

Juego de geografía con banderas, países y capitales — Proyecto Integrador de Desarrollo Móvil con Android.

## El problema
Estudiantes de secundaria y preparatoria (y viajeros) deben memorizar países, capitales y banderas.
Estudiar con listas es aburrido, no da retroalimentación inmediata y no detecta en qué fallas.

## La solución
Atlas Rush convierte el estudio en práctica activa:
- Retroalimentación inmediata y repaso de las preguntas que fallaste.
- Atlas de consulta con información de Wikipedia.
- Campaña por niveles, reto diario y ranking global.
- Funciona sin conexión gracias a la caché local.
- Disponible en **español e inglés** (selector en el Perfil).

## Stack
| Capa | Tecnología |
|---|---|
| App | Kotlin, Jetpack Compose, Room, Retrofit |
| API | Python 3.12, FastAPI (Swagger en `/docs`) |
| Base de datos | MongoDB Atlas |
| Hosting | Render |
| Terceros | Wikipedia API y FlagCDN |
| CI/CD | GitHub Actions (pruebas, APK y Releases) |

## Estructura
```
android/   App Android
backend/   API REST (ver backend/README.md)
docs/      Plan, progreso, arquitectura y uso de IA
```

## Instalar la app (APK)
1. Entra a [Releases](https://github.com/josueRamosGarcia/atlas-rush/releases/latest).
2. Descarga `AtlasRush.apk` en tu celular Android.
3. Ábrelo y acepta "instalar apps de orígenes desconocidos" si Android lo pide.

Cada merge a `main` publica un Release nuevo (`build-N`) automáticamente.

## Cómo correr en desarrollo
- **API:** sigue [backend/README.md](backend/README.md). Swagger en producción:
  https://atlas-rush-api.onrender.com/docs
- **App:** abre la carpeta `android/` en Android Studio y pulsa *Run*.
- **Pruebas:** `cd android && ./gradlew testDebugUnitTest` y `cd backend && python -m pytest`.

## CI/CD
- `.github/workflows/ci.yml`: en cada Pull Request y push a `main` corre las pruebas del backend
  (pytest) y de la app (JUnit), compila el APK y lo guarda como artefacto.
- `.github/workflows/release.yml`: en cada push a `main` publica un GitHub Release con `AtlasRush.apk`.
- El backend se despliega solo: Render hace auto-deploy desde `main`.

## Documentación
[Plan](docs/PLAN_AGENTE.md) · [Progreso](docs/PROGRESO.md) · [Arquitectura](docs/ARQUITECTURA.md) ·
[Uso de IA (vibecoding)](docs/VIBECODING.md) · [Presentación y demo](docs/PRESENTACION.md)

## Estado
Backend y app completos: campaña, reto diario, ranking, perfil, Atlas con Wikipedia, modo sin
conexión y dos idiomas. Detalle de cada fase en [docs/PROGRESO.md](docs/PROGRESO.md).
