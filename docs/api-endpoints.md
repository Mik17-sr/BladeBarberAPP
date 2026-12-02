# API consumida por BladeBarberAPP

Este documento describe los endpoints declarados por las interfaces Retrofit de la app Android. El backend puede tener otras rutas que la app no consume; no se incluyen aquí.

## Diagrama general

```mermaid
flowchart LR
    APP["BladeBarberAPP<br/>Jetpack Compose → ViewModels → Repositories"]
    NET["Retrofit + OkHttp<br/>URL: BuildConfig.API_BASE_URL"]
    API["API FastAPI"]
    AUTH["Autenticación<br/>login, registro y recuperación"]
    CLIENT["Cliente<br/>perfil, citas, fila, reseñas,<br/>promociones, fidelidad y juegos"]
    BARBER["Barbero<br/>perfil, agenda, citas,<br/>fila y actividad"]
    ADMIN["Administración<br/>local, equipo, horarios,<br/>finanzas y configuración"]
    SHARED["Compartido<br/>publicaciones y notificaciones"]

    APP --> NET --> API
    API --> AUTH
    API --> CLIENT
    API --> BARBER
    API --> ADMIN
    API --> SHARED
```

Retrofit resuelve las rutas relativas contra `BuildConfig.API_BASE_URL`. El interceptor agrega `Authorization: Bearer <token>` cuando hay una sesión. Los endpoints protegidos requieren sesión; los endpoints de cliente, barbero y administración requieren además el rol correspondiente.

## Autenticación

| Método | Endpoint | Qué hace |
|---|---|---|
| `POST` | `/auth/login` | Inicia sesión con las credenciales y devuelve los datos de autenticación. |
| `POST` | `/auth/register` | Registra una cuenta nueva. |
| `POST` | `/auth/password/forgot` | Solicita instrucciones o token para recuperar la contraseña. |
| `POST` | `/auth/password/reset` | Cambia la contraseña usando los datos de recuperación. |
| `POST` | `/auth/logout` | Cierra la sesión en el servidor. |

## Cliente

| Método | Endpoint | Qué hace |
|---|---|---|
| `GET` | `/client/dashboard` | Obtiene el resumen e información principal del inicio del cliente. |
| `GET` | `/client/profile` | Consulta el perfil del cliente autenticado. |
| `PUT` | `/client/profile` | Actualiza los datos del perfil del cliente. |
| `PUT` | `/client/password` | Cambia la contraseña del cliente. |
| `GET` | `/barbers/{barber_id}/availability` | Consulta la disponibilidad de un barbero. |
| `GET` | `/appointments/available-slots` | Lista los horarios disponibles para una fecha, barbero y duración. Acepta `appointment_date`, `barber_id`, `duration_minutes` y, opcionalmente, `appointment_id` al reprogramar. |
| `POST` | `/appointments` | Crea una cita para el cliente. |
| `GET` | `/appointments/{appointment_id}/reschedule` | Consulta la información necesaria para reprogramar una cita. |
| `PUT` | `/appointments/{appointment_id}/reschedule` | Reprograma la cita con los datos enviados. |
| `PATCH` | `/appointments/{appointment_id}/cancel` | Cancela una cita del cliente. |
| `GET` | `/queue/me` | Consulta la entrada del cliente en la fila virtual. |
| `POST` | `/queue/join` | Agrega al cliente a la fila virtual. |
| `DELETE` | `/queue/leave` | Retira al cliente de la fila virtual. |
| `GET` | `/reviews/appointments/{appointment_id}` | Obtiene el formulario o estado de reseña de una cita. |
| `POST` | `/reviews/appointments/{appointment_id}` | Envía una reseña para la cita indicada. |
| `GET` | `/barbers/{barber_id}/reviews` | Consulta las reseñas de un barbero. |
| `GET` | `/promotions/active` | Lista las promociones activas. |
| `GET` | `/loyalty/me` | Consulta el saldo o estado de fidelidad del cliente autenticado. |
| `GET` | `/games/barber-slice/status` | Consulta el estado y disponibilidad del juego Barber Slice. |
| `POST` | `/games/barber-slice/rounds` | Inicia una ronda de Barber Slice. |
| `POST` | `/games/barber-slice/rounds/{round_id}/finish` | Envía el resultado de la ronda y obtiene el resultado/recompensa. |
| `GET` | `/games/barber-slots/status` | Consulta el estado y disponibilidad del juego Barber Slots. |
| `POST` | `/games/barber-slots/spin` | Juega una tirada de Barber Slots y obtiene su resultado. |
| `GET` | `/game-rewards` | Lista las recompensas disponibles de los juegos. |

## Barbero

| Método | Endpoint | Qué hace |
|---|---|---|
| `GET` | `/barber/dashboard` | Obtiene el resumen del panel del barbero. |
| `GET` | `/barber/profile` | Consulta el perfil del barbero autenticado. |
| `PUT` | `/barber/profile` | Actualiza los datos del perfil del barbero. |
| `PUT` | `/barber/password` | Cambia la contraseña del barbero. |
| `GET` | `/barber/schedule` | Consulta la agenda. Acepta opcionalmente `week_start` y `selected_date`. |
| `GET` | `/barber/team` | Consulta la información del equipo de barberos. |
| `GET` | `/barber/shop` | Consulta la información del establecimiento. |
| `GET` | `/barber/appointments/to-serve` | Lista las citas pendientes de atender. |
| `PATCH` | `/barber/appointments/{id}/status` | Cambia el estado de una cita. |
| `DELETE` | `/barber/appointments/{id}` | Cancela o elimina la cita indicada del flujo del barbero. |
| `POST` | `/barber/appointments/{id}/complete` | Marca la cita como completada y envía los datos finales. |
| `PATCH` | `/barber/appointments/{id}/reschedule` | Reprograma una cita desde el flujo del barbero. |
| `GET` | `/barber/queue` | Consulta la fila virtual que gestiona el barbero. |
| `POST` | `/barber/queue/{id}/start` | Inicia la atención del turno indicado. |
| `POST` | `/barber/queue/{id}/finish` | Finaliza la atención del turno y envía sus datos de cierre. |
| `POST` | `/barber/queue/{id}/cancel` | Cancela el turno indicado. |
| `POST` | `/barber/services` | Crea un servicio ofrecido por el barbero. |
| `POST` | `/barber/lunch-blocks` | Registra un bloque de almuerzo/no disponibilidad en la agenda. |
| `POST` | `/barber/availability-notices` | Envía un aviso de disponibilidad al administrador. |
| `GET` | `/barber/history` | Consulta el historial del barbero. Acepta opcionalmente `start_date`, `end_date` y `page`. |
| `DELETE` | `/barber/posts/{id}` | Elimina una publicación desde el flujo del barbero. |

## Administración

| Método | Endpoint | Qué hace |
|---|---|---|
| `GET` | `/admin/dashboard` | Obtiene el resumen del panel administrativo. |
| `GET` | `/admin/profile` | Consulta el perfil del administrador autenticado. |
| `PUT` | `/admin/profile` | Actualiza el perfil del administrador. |
| `PUT` | `/admin/password` | Cambia la contraseña del administrador. |
| `POST` | `/admin/barbers` | Crea una cuenta de barbero. |
| `PATCH` | `/admin/barbers/{id}/status` | Activa o desactiva al barbero indicado. |
| `GET` | `/admin/schedules/{barber_id}` | Consulta el horario de un barbero. |
| `PUT` | `/admin/schedules` | Crea o actualiza horarios de barberos. |
| `PATCH` | `/admin/barbershop/status` | Cambia el estado de apertura/cierre del establecimiento. |
| `PUT` | `/admin/barbershop` | Actualiza la información del establecimiento. |
| `POST` | `/admin/services` | Crea un servicio disponible en el establecimiento. |
| `DELETE` | `/admin/services/{id}` | Elimina el servicio indicado. |
| `GET` | `/admin/queue/configuration` | Consulta la configuración de la fila virtual. |
| `POST` | `/admin/queue/configuration` | Crea o actualiza la configuración de la fila virtual. |
| `POST` | `/admin/queue/deactivate` | Desactiva la fila virtual. |
| `GET` | `/admin/availability-notices` | Lista los avisos de disponibilidad enviados por barberos. |
| `PATCH` | `/admin/availability-notices/{id}/respond` | Responde o decide sobre el aviso indicado. |
| `POST` | `/admin/promotions` | Crea una promoción. |
| `PUT` | `/admin/promotions/{id}` | Actualiza los datos de una promoción. |
| `PATCH` | `/admin/promotions/{id}/status` | Activa o desactiva una promoción. |
| `GET` | `/admin/barber-history` | Consulta el historial de actividad de barberos. Acepta opcionalmente `barber_id`, `start_date`, `end_date` y `page`. |
| `GET` | `/admin/loyalty` | Consulta la configuración o información administrativa del programa de fidelidad. |
| `PUT` | `/admin/loyalty/configuration` | Actualiza la configuración de fidelidad. |
| `POST` | `/admin/loyalty/{client_id}/redeem` | Canjea los puntos o beneficio de fidelidad del cliente indicado. |
| `GET` | `/admin/reports` | Genera reportes para el período indicado; acepta opcionalmente `start_date` y `end_date`. |
| `GET` | `/admin/income` | Consulta ingresos; acepta opcionalmente `start_date`, `end_date`, `barber_id` y `page`. |
| `GET` | `/admin/inventory` | Lista los productos o elementos del inventario. |
| `POST` | `/admin/inventory` | Crea un elemento de inventario. |
| `PUT` | `/admin/inventory/{id}` | Actualiza un elemento de inventario. |
| `DELETE` | `/admin/inventory/{id}` | Elimina un elemento de inventario. |
| `GET` | `/admin/inventory/{id}/movements` | Consulta los movimientos del elemento de inventario. |
| `POST` | `/admin/inventory/{id}/stock-in` | Registra una entrada de existencias. |
| `POST` | `/admin/inventory/{id}/stock-out` | Registra una salida de existencias. |
| `POST` | `/admin/inventory/{id}/adjust` | Ajusta la cantidad registrada en inventario. |
| `GET` | `/admin/expenses` | Consulta gastos; acepta opcionalmente `start_date`, `end_date`, `category` y `page`. |
| `POST` | `/admin/expenses` | Registra un gasto. |
| `PUT` | `/admin/expenses/{id}` | Actualiza un gasto. |
| `DELETE` | `/admin/expenses/{id}` | Elimina un gasto. |
| `GET` | `/admin/commissions` | Consulta comisiones; acepta opcionalmente `start_date`, `end_date` y `barber_id`. |
| `GET` | `/admin/commissions/configuration` | Lista las configuraciones de comisiones. |
| `POST` | `/admin/commissions/configuration` | Crea una configuración de comisiones. |
| `DELETE` | `/admin/commissions/configuration/{id}` | Elimina la configuración de comisiones indicada. |
| `POST` | `/admin/commissions/calculate` | Calcula las comisiones usando los datos enviados. |

## Publicaciones y notificaciones

| Método | Endpoint | Qué hace |
|---|---|---|
| `GET` | `/posts` | Lista las publicaciones visibles para el usuario autenticado. |
| `POST` | `/posts` | Crea una publicación con contenido y, opcionalmente, una imagen (`multipart/form-data`). |
| `PUT` | `/posts/{id}` | Actualiza el contenido y, opcionalmente, la imagen de una publicación (`multipart/form-data`). |
| `DELETE` | `/posts/{id}` | Elimina una publicación. |
| `GET` | `/notifications` | Lista las notificaciones del usuario autenticado. |
| `PUT` | `/notifications/device-token` | Registra o actualiza el token FCM del teléfono autenticado para recibir notificaciones push. |
| `DELETE` | `/notifications/device-token` | Desvincula el token FCM enviado en el cuerpo de la solicitud al cerrar sesión. |
| `PATCH` | `/notifications/{id}/read` | Marca como leída una notificación. |
| `PATCH` | `/notifications/read-all` | Marca como leídas todas las notificaciones del usuario. |
| `PUT` | `/profile/photo` | Sube la foto de perfil del usuario autenticado a Supabase Storage. Acepta una imagen JPG, PNG o WebP de hasta 2 MB; la ruta es común para cliente, barbero y administrador. |

## Alcance

El inventario se obtuvo de `AuthApi`, `ClientApi`, `BarberApi`, `AdminApi` y `SharedApi`. Los endpoints del backend que no aparecen en esas interfaces Retrofit no forman parte de este catálogo.
