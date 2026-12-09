# Atlas Rush API (FastAPI + MongoDB Atlas)

## Correr en tu computadora (PowerShell)
```powershell
cd C:\dev\atlas-rush\backend
py -3.12 -m venv .venv                     # solo la primera vez
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe -m uvicorn app.main:app --reload --port 8001
```
- Swagger: http://localhost:8001/docs · ReDoc: http://localhost:8001/redoc
- Para detenerlo: `Ctrl + C`.
- Se usa el puerto 8001 porque en esta PC el 8000 está ocupado por una redirección de Windows.
- Necesitas el archivo `backend/.env` (copia `.env.example` y pon tus datos). **Nunca se sube a Git.**

Al arrancar, la API crea los índices y, si la colección `countries` está vacía, carga los países.

## Pruebas
```powershell
.\.venv\Scripts\python.exe -m pytest
```
Usan una base falsa en memoria (`mongomock`): no necesitan internet ni tocan Atlas.

## Estructura
Una carpeta por funcionalidad: `auth`, `players`, `countries`, `scores`, `ranking`, `daily`.
Dentro: `controller` (HTTP), `service` (reglas), `repository` (MongoDB), `entity` (modelos).
Lo común está en `core/`.

## Datos de países
`app/countries/data/countries.json` se generó con `python scripts/build_countries_seed.py`
a partir de [mledoze/countries](https://github.com/mledoze/countries) (194 países).

## Desplegar en Render
Primero haz merge del Pull Request en `main`.

1. En MongoDB Atlas → **Network Access** → *Add IP Address* → *Allow access from anywhere* (`0.0.0.0/0`).
   Render no tiene una IP fija en el plan gratis.
2. En https://render.com → **New → Web Service** → conecta el repositorio `atlas-rush`.
3. Configura:

| Campo | Valor |
|---|---|
| Branch | `main` |
| Root Directory | `backend` |
| Build Command | `pip install -r requirements.txt` |
| Start Command | `uvicorn app.main:app --host 0.0.0.0 --port $PORT` |
| Health Check Path | `/health` |
| Plan | Free |

4. Variables de entorno: `MONGODB_URI`, `MONGODB_DB`, `JWT_SECRET`, `JWT_EXPIRE_DAYS`, `CLOUDAMQP_URL` (opcional: activa la cola RabbitMQ de eventos; sin ella los logros se procesan en línea) (copia los
   valores de tu `.env`) y `PYTHON_VERSION=3.12.8`.
5. Al terminar, abre `https://<tu-servicio>.onrender.com/docs`.

El plan gratis "duerme" el servidor sin uso: la primera petición puede tardar cerca de un minuto.
