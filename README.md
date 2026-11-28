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

Las funcionalidades conectadas actualmente a la API son autenticacion (inicio de sesion, registro, cierre de sesion y solicitud de restablecimiento) y `GET /client/dashboard`. Las pantallas de administracion y barbero siguen siendo interfaces de demostracion.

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

## Verificacion

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```
