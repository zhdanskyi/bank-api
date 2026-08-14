# 🏦 Bank API

Una simulacion de banco o core bancario real%% ============================================================
%% DIAGRAMA 01 · MAPA COMPLETO DEL SISTEMA — CORE BANCARIO
%% Fuente: Core Bancario — Planificación y Especificación Técnica (38 pág.)
%% Objetivo: vista de un vistazo de todo el sistema, capa a capa.
%% ============================================================
flowchart TD

  classDef frontend fill:#4a7ba6,stroke:#2c5170,color:#fff,font-weight:bold
  classDef api fill:#8a5fa8,stroke:#5c3d75,color:#fff,font-weight:bold
  classDef backend fill:#6b7a4f,stroke:#4a5638,color:#fff,font-weight:bold
  classDef database fill:#c9a227,stroke:#8a6d1a,color:#000,font-weight:bold
  classDef security fill:#a33324,stroke:#6e2118,color:#fff,font-weight:bold
  classDef business fill:#c9622d,stroke:#8a421e,color:#fff,font-weight:bold
  classDef external fill:#2b2420,stroke:#000,color:#fff,font-weight:bold
  classDef proposal stroke-dasharray: 5 5

  USER(["👤 USUARIO<br/>Rol: CLIENTE / ADMIN"]):::security

  subgraph FE["🔵 FRONTEND — SPA React/Vue 3 · RF-001..RF-015"]
    direction LR
    PLogin["Login<br/><i>DNIe simulado / Google</i>"]:::frontend
    PDash["Dashboard<br/><i>saldo total, cuentas</i>"]:::frontend
    PAcc["Cuenta / Historial<br/><i>saldo y movimientos</i>"]:::frontend
    PTransf["Transferencia<br/><i>formulario + idempotency_key</i>"]:::frontend
    PMkt["Mercados [PROPUESTA]<br/><i>cotización + watchlist</i>"]:::frontend
  end

  GW["🟣 API GATEWAY<br/>Spring Cloud Gateway · puerto 80<br/><i>único punto de entrada</i><br/>Rate Limiting + CORS<br/>RNF-006 · RB-008 · RB-009"]:::api

  subgraph CTRL["🟢 CONTROLLER LAYER"]
    direction LR
    AuthC["AuthController"]:::backend
    AccC["AccountsController"]:::backend
    TransfC["TransfersController"]:::backend
    MktC["MarketController<br/>[PROPUESTA]"]:::backend
  end

  subgraph SVC["🟢 SERVICE LAYER — lógica de negocio"]
    direction LR
    AuthS["AuthService<br/><i>valida credenciales,<br/>emite JWT</i>"]:::backend
    AccS["AccountService<br/><i>consulta cuentas<br/>y saldos</i>"]:::backend
    TransS["TransactionService<br/><i>historial paginado</i>"]:::backend
    TransfS["TransferService<br/><i>mueve dinero entre<br/>cuentas, idempotente</i>"]:::backend
    MktS["MarketService<br/>[PROPUESTA]"]:::backend
  end

  subgraph SEC["🔴 SECURITY — Zero Trust · RNF-003"]
    direction LR
    Filter["OncePerRequestFilter<br/><i>valida JWT en cada<br/>petición interna</i>"]:::security
    Redis[("Redis<br/>Token Bucket +<br/>blacklist jti")]:::security
  end

  subgraph REPO["🟢 REPOSITORY LAYER"]
    direction LR
    UserR["UserRepository"]:::backend
    AccR["AccountRepository"]:::backend
    TransR["TransactionRepository"]:::backend
    IdemR["IdempotencyKeyRepository"]:::backend
    WatchR["WatchlistRepository<br/>[PROPUESTA]"]:::backend
  end

  DB[("🟡 PostgreSQL<br/>User · Account · Transaction<br/>IdempotencyKey · WatchlistItem<br/>ACID + Flyway + BigDecimal")]:::database

  EXT["⚫ EXTERNAL<br/>Microservicio Mercados (Python/FastAPI)<br/>[PROPUESTA] → Yahoo Finance"]:::external

  USER -->|usa| FE
  FE -->|"HTTPS · JSON<br/>Authorization: Bearer JWT"| GW
  GW -->|enrutamiento interno| CTRL
  Filter -.->|intercepta todas las peticiones| CTRL
  AuthC --> AuthS
  AccC --> AccS
  AccC --> TransS
  TransfC --> TransfS
  MktC --> MktS
  AuthS --> UserR
  AccS --> AccR
  TransS --> TransR
  TransfS --> AccR
  TransfS --> TransR
  TransfS --> IdemR
  MktS --> WatchR
  AuthS -.->|"lee/escribe blacklist"| Redis
  GW -.->|"rate limit"| Redis
  UserR --> DB
  AccR --> DB
  TransR --> DB
  IdemR --> DB
  WatchR --> DB
  MktS -->|"proxy WebClient<br/>GET /api/acciones/{ticker}"| EXT

  subgraph LEY["🔑 LEYENDA"]
    direction LR
    L1["Frontend"]:::frontend
    L2["API / Gateway"]:::api
    L3["Backend"]:::backend
    L4["Database"]:::database
    L5["Security"]:::security
    L6["Business Logic"]:::business
    L7["External"]:::external
  end

## 📚 Documentación de Arquitectura

Toda la planificación inicial y los diagramas estructurales se encuentran en los siguientes documentos:
* [📄 Plan de Desarrollo](./plan.pdf)
* [📊 Presentación del Proyecto](./presentacion.pdf)
* [🖥️ Arquitectura y Transferencias](./Proyecto_de_arquitectura_y_transferencias.pptx)

## 🛠️ Stack Tecnológico
* **Core:** Java, Spring Boot
* **Base de Datos:** Spring Boot, SQL
* **Otros:** (Añade herramientas de testing o dependencias clave)

## 🚀 Instalación y Ejecución

```bash
# Clona el repositorio
git clone [https://github.com/zhdanskyi/bank-api.git](https://github.com/zhdanskyi/bank-api.git)

# Navega al directorio
cd bank-api

# Ejecuta el proyecto (ejemplo)
./mvnw spring-boot:run




