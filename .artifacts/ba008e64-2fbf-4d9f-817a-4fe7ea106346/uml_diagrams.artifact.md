# BladeBarber - Diagramas UML (Componentes, Clases y Arquitectura)

Copia y pega este contenido en cualquier archivo Markdown que soporte Mermaid (como GitHub, Notion, Obsidian o el visor Markdown de Android Studio).

---

## 1. Diagrama de Componentes (Arquitectura de Despliegue)

```mermaid
graph TD
    subgraph Android Client [Aplicación Android - Jetpack Compose]
        UI[Views / Composables] --> VM[ViewModels & StateFlow]
        VM --> Repo[Repositories & DTO Mappers]
        Repo --> Retrofit[Retrofit HTTP Client]
    end

    subgraph Backend Server [Servidor FastAPI Python]
        Retrofit -- HTTPS / JWT --> API[FastAPI Endpoints]
        API --> Auth[Security & Auth Middleware]
        API --> Routers[Routers: Admin, Barber, Client, Games]
        Routers --> DBConn[SQLAlchemy ORM Session]
    end

    subgraph Database [Base de Datos Cloud]
        DBConn -- Psycopg 3 --> Supabase[(Supabase PostgreSQL)]
    end
```

---

## 2. Diagrama de Arquitectura MVVM (Clases y Flujo Reactivo)

```mermaid
classDiagram
    class View {
        +ClientDashboardScreen()
        +AgendaPanel()
        +BarberosPanel()
        +render(state)
    }

    class ViewModel {
        +StateFlow uiState
        +loadDashboard()
        +bookAppointment()
        +performAction()
    }

    class Repository {
        +ClientApi clientApi
        +getDashboard()
        +getProfile()
        +myQueueEntry()
    }

    class ApiInterface {
        +GET /client/dashboard
        +POST /appointments
        +GET /games/barber-slice/status
    }

    View --> ViewModel : Observa Estado
    ViewModel --> Repository : Solicita Datos (Corrutinas)
    Repository --> ApiInterface : HTTP Request (Retrofit)
```

---

## 3. Diagrama Entidad-Relación (Modelo de Dominio / BD)

```mermaid
erDiagram
    Users {
        int user_id PK
        string name
        string email
        string username
        string phone
        string password_hash
        string role "admin, barber, client"
        boolean is_active
    }

    Appointments {
        int appointment_id PK
        date appointment_date
        time appointment_time
        string status "pending, confirmed, completed, cancelled"
        int client_id FK
        int barber_id FK
        float total
    }

    Services {
        int service_id PK
        string name
        float price
        int duration_minutes
    }

    Queue {
        int queue_id PK
        int client_id FK
        int barber_id FK
        string status "waiting, in_service, finished, cancelled"
        int position
    }

    GameRewards {
        int reward_id PK
        int client_id FK
        float amount
        date expires_at
        boolean redeemed
    }

    Users ||--o{ Appointments : "cliente agenda / barbero atienden"
    Users ||--o{ Queue : "participa en fila"
    Users ||--o{ GameRewards : "gana recompensas"
    Appointments }o--|{ Services : "incluye servicios"
```
