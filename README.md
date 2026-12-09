# Atlas Rush 🌍⚡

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

## Stack
| Capa | Tecnología |
|---|---|
| App | Kotlin, Jetpack Compose, Room, Retrofit |
| API | Python 3.12, FastAPI (Swagger en `/docs`) |
| Base de datos | MongoDB Atlas |
| Hosting | Render |
| Terceros | Wikipedia API y FlagCDN |

## Estructura
```
android/   App Android
backend/   API REST (ver backend/README.md)
docs/      Plan, progreso, arquitectura y uso de IA
```

## Cómo correr
- **API:** sigue [backend/README.md](backend/README.md).
- **App:** abre la carpeta `android/` en Android Studio y pulsa *Run*.

## Estado
Backend desplegado (Fase 1, [Swagger](https://atlas-rush-api.onrender.com/docs)) y app base con
cuentas y países sin conexión (Fase 2). El juego llega en las siguientes fases: ver [docs/PROGRESO.md](docs/PROGRESO.md).
