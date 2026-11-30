# BladeBarberAPP

Aplicacion Android en Kotlin y Jetpack Compose, organizada por funcionalidades con Clean Architecture y MVVM.

## Estructura

```text
app/src/main/java/com/example/bladebarber/
├── core/                 # Red, errores, DI y tema
├── features/
│   ├── auth/              # DTOs, Retrofit, repositorio, casos de uso y pantallas MVVM
│   ├── client/            # Dashboard del cliente y consumo remoto
│   ├── admin/             # Pantallas de administracion
│   └── barber/            # Pantallas de barbero, divididas por secciones
└── main/                  # Application y navegacion raiz
```

Las pantallas de cliente, barbero y administración consumen la API FastAPI. Incluyen autenticación y perfil, citas y disponibilidad, fila, servicios, horarios, avisos, publicaciones, notificaciones, promociones, fidelidad, reportes, inventario, egresos y comisiones. Las acciones disponibles dependen del rol autenticado y sus permisos en el servidor.

## API y autenticacion

- Retrofit y OkHttp consumen la API; el interceptor envia `Authorization: Bearer <token>` cuando hay una sesion.
- El token se cifra con AES-GCM; la clave no exportable se mantiene en Android Keystore.
- El proyecto no presupone que la API tenga refresh token.
- En el emulador, el URL de desarrollo por defecto es `http://10.0.2.2:8000/`.
- Para un dispositivo fisico, define el host accesible desde el dispositivo:

  ```powershell
  .\gradlew.bat installDebug -PbladebarberApiBaseUrl=http://192.168.1.10:8000/
  ```

- Para compilar release, proporciona el URL HTTPS de la API. El cliente rechaza HTTP en builds release:

  ```powershell
  .\gradlew.bat assembleRelease -PbladebarberApiBaseUrl=https://api.example.com/
  ```

HTTP sin cifrar solo se habilita en el manifest de debug. No publiques credenciales ni secretos de API en el cliente Android.

## Backend API

El código FastAPI, Alembic y pytest está en [`backend/`](./backend/). La guía local, configuración y contrato detallado para Android están en [`backend/README.md`](./backend/README.md). La especificación OpenAPI servida por la API (`/openapi.json`) es la referencia completa para esquemas de entrada y salida.

Para iniciar la API localmente, desde la raíz del repositorio:

```powershell
Set-Location backend
py -m venv .venv
.\.venv\Scripts\Activate.ps1
Copy-Item .env.example .env
pip install -e ".[test]"
alembic upgrade head
uvicorn app.main:app --reload
```

Configura `DATABASE_URL` y `JWT_SECRET_KEY` solo en `backend/.env`. No uses credenciales del servidor en Android. Los endpoints protegidos requieren `Authorization: Bearer <access_token>`; las rutas de cliente, barbero y administración requieren su rol correspondiente. Las notificaciones son visibles únicamente para el usuario autenticado.

<<<<<<< HEAD
La API ofrece rutas de autenticación, cliente, barbero, administración, publicaciones y notificaciones. Consulta la guía del backend para métodos HTTP, campos y respuestas. En desarrollo, ejecuta la API en el puerto 8000 para que el emulador Android acceda a ella mediante `http://10.0.2.2:8000/`.

La recuperación de contraseña solicita el correo y permite enviar el token recibido junto con la nueva contraseña. Requiere `SMTP_HOST` y `SMTP_FROM` configurados en el servidor; si SMTP no está disponible, la app muestra el error de la API. El detalle de SMTP, respuestas de error y contrato está en [`backend/README.md`](./backend/README.md).
=======
La API ofrece rutas de autenticación, cliente, barbero, administración, publicaciones y notificaciones. Consulta la guía del backend para métodos HTTP, campos y respuestas de las operaciones disponibles; no todas las pantallas Android están conectadas actualmente a estas rutas.

La API puede enviar recuperación de contraseña cuando `SMTP_HOST` y `SMTP_FROM` están configurados. Android actualmente solicita las instrucciones, pero aún no conecta el token recibido con `POST /auth/password/reset`; esa pantalla/acción sigue pendiente de integración. El detalle de SMTP, respuestas de error y contrato está en [`backend/README.md`](./backend/README.md).
>>>>>>> main

## Verificacion

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

## Inicio local para desarrollo

Desde `backend/`, crea el entorno e instala dependencias una sola vez:

```powershell
py -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -e ".[test]"
alembic upgrade head
python -m app.seed
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

`python -m app.seed` crea datos locales de demostración de forma idempotente. Las cuentas son `admin`, `barber` y `client`, todas con contraseña `BladeDemo2026!`; define `BLADEBARBER_DEV_PASSWORD` antes del seed para cambiarla. No uses esta clave en producción. La API usa SQLite local y queda en `http://localhost:8000`; el emulador Android usa `http://10.0.2.2:8000/`. Para un teléfono en la misma red, compila con `-PbladebarberApiBaseUrl=http://<IP-del-PC>:8000/`.

El daemon Gradle usa Java 22 (`gradle/gradle-daemon-jvm.properties`), disponible en el entorno de desarrollo actual.
