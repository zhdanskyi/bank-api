# Core Bancario — Sistema Completo de Diagramas Técnicos

Fuente: **Core Bancario — Planificación y Especificación Técnica** (documento maestro de 38 páginas, generado a partir de plan.pdf, presentacion.pdf y Proyecto_Arquitectura_Monitor_Bursatil.pdf).

Este paquete convierte esa documentación en diagramas visuales, editables y conectados entre sí. No es un resumen en texto: cada elemento (entidad, endpoint, servicio, regla) está representado como caja, flecha o decisión, con trazabilidad a RF/RNF/RB/UC del documento maestro.

## Cómo abrir cada formato

| Formato | Herramienta | Uso recomendado |
|---|---|---|
| `.drawio` | [app.diagrams.net](https://app.diagrams.net) (gratis, o la app de escritorio draw.io) → *Abrir archivo* | Editar libremente: mover cajas, añadir funcionalidades, reorganizar. Un único archivo con **17 páginas** (pestañas abajo). |
| `.mmd` (Mermaid) | [mermaid.live](https://mermaid.live), extensión de VS Code "Markdown Preview Mermaid", o pegado en un README de GitHub | Mantener como código versionable; se renderiza automáticamente en GitHub/GitLab. |
| `.puml` (PlantUML) | [plantuml.com/plantuml](http://www.plantuml.com/plantuml/uml/), extensión de VS Code "PlantUML", o `plantuml archivo.puml` | Diagramas de secuencia y el diagrama UML de casos de uso, con notación formal. |
| `preview/*.png` | Cualquier visor de imágenes | Vista rápida sin instalar nada — ya renderizados y verificados por mí antes de la entrega. |

## Índice de diagramas

| # | Diagrama | drawio (página) | Mermaid | PlantUML |
|---|---|---|---|---|
| 1 | Mapa completo del sistema | `01 System Overview` | `mermaid/01-system-overview.mmd` | — |
| 2 | Arquitectura Frontend | `02 Frontend Architecture` | `mermaid/02-frontend-architecture.mmd` | — |
| 3 | Páginas y navegación | `03 Frontend Navigation` | `mermaid/03-frontend-navigation.mmd` | — |
| 4 | Backend completo (capas) | `04 Backend Architecture` | `mermaid/04-backend-architecture.mmd` | — |
| 5 | API REST — Auth/Users/Accounts/Transfers | `05 REST API` | `mermaid/05-api-core.mmd` | — |
| 5b | API REST — Módulo Mercados [PROPUESTA] | `05b REST API Market` | `mermaid/05b-api-market.mmd` | — |
| 6 | Base de datos — ERD completo | `06 Database ERD` | `mermaid/06-database-erd.mmd` | — |
| 7 | Autenticación (flujo + IF/ELSE) | `07 Authentication` | `mermaid/07-authentication-flow.mmd` | `plantuml/sequence-01-login.puml` |
| 8 | Transferencia bancaria (el más detallado) | `08 Transfer Flow` | `mermaid/08-transfer-flow.mmd` | `plantuml/sequence-05-transferencia.puml` |
| 9 | Ingreso/Retirada — ⚠ no definido en la documentación | `09 Deposit Withdrawal` | `mermaid/09-deposit-withdrawal.mmd` | — |
| 10 | Casos de uso (UML) | `10 Use Cases` | `mermaid/10-use-cases.mmd` | `plantuml/use-cases.puml` |
| 11 | Roles y permisos (matriz) | `11 Roles Permissions` | `mermaid/11-roles-permissions.mmd` | — |
| 12 | Reglas de negocio (cadena de decisión) | `12 Business Rules` | `mermaid/12-business-rules.mmd` | — |
| 13 | Mapa global de errores | `13 Error Handling` | `mermaid/13-error-handling.mmd` | — |
| 14 | Estados (Account + ciclo de vida Transaction) | `14 State Diagrams` | `mermaid/14-state-diagrams.mmd` + `14b-transaction-lifecycle.mmd` | — |
| 15 | Estructura de carpetas [RECOMENDACIÓN] | `15 Project Structure` | `mermaid/16-project-structure.mmd` | — |
| 16 | Mapa de dependencias | — | `mermaid/15-dependencies-map.mmd` | — |
| 17 | Integración completa (traza RF→UC→...→DB) | `16 Full Integration` | `mermaid/17-full-integration.mmd` | — |
| — | Secuencia: consultar cuentas | — | — | `plantuml/sequence-02-consultar-cuentas.puml` |
| — | Secuencia: consultar saldo | — | — | `plantuml/sequence-03-consultar-saldo.puml` |
| — | Secuencia: consultar movimientos | — | — | `plantuml/sequence-04-consultar-movimientos.puml` |
| — | Secuencia: logout / expiración | — | — | `plantuml/sequence-06-logout.puml` |

**19 diagramas Mermaid, 7 diagramas PlantUML, 17 páginas drawio** — todos derivados exclusivamente del documento maestro de 38 páginas.

## Leyenda de colores (idéntica en todos los formatos)

| Color | Categoría |
|---|---|
| 🔵 Azul `#4a7ba6` | Frontend |
| 🟣 Morado `#8a5fa8` | API / Comunicación |
| 🟢 Verde `#6b7a4f` | Backend (Controller/Service/Repository) |
| 🟡 Dorado `#c9a227` | Database / Entidad |
| 🔴 Rojo `#a33324` | Security (auth, JWT, Redis) |
| 🟠 Naranja `#c9622d` | Business Logic / reglas de negocio |
| ⚫ Negro `#2b2420` | Servicios externos |
| Borde discontinuo | Elemento **[PROPUESTA]** o **[PROPUESTO]** — no estaba en la documentación original |

## Decisión de nomenclatura definitiva

El documento maestro usaba nombres ligeramente distintos según la sección (p. ej. "Users" en prosa vs "USERS" en el ERD). Para estos diagramas se fijó una convención única, usada sin excepción:

- **Entidades/clases** → PascalCase singular: `User`, `Account`, `Transaction`, `IdempotencyKey`, `WatchlistItem`.
- **Tablas reales en PostgreSQL** → snake_case plural: `users`, `accounts`, `transactions`, `idempotency_keys`, `watchlist_items`.
- **Controllers** → plural, tal como los nombra el propio plan.pdf: `AuthController`, `AccountsController`, `TransfersController`.
- **Services** → singular: `AuthService`, `AccountService`, `TransactionService`, `TransferService`.
- **Repositories** → `<Entidad>Repository`: `UserRepository`, `AccountRepository`, `TransactionRepository`, `IdempotencyKeyRepository`.
- **Roles** → `CLIENTE`, `ADMIN` (en español, tal como aparecen en el documento maestro).

## Elementos marcados como pendientes o propuestos

No se ha inventado ninguna funcionalidad. Todo lo que no estaba en los documentos originales está marcado explícitamente en los propios diagramas:

- **`[PROPUESTA]` / `[PROPUESTO]`** — módulo de mercados completo (endpoints, servicio, entidad Watchlist, páginas de frontend) y algunos endpoints puntuales (`/auth/register`, `/users/me`, `/transfers/{id}`). Ninguno bloquea el núcleo del Core Bancario.
- **`⚠ NO DEFINIDO EN DOCUMENTACIÓN`** — aparece en 4 diagramas:
  - *Diagrama 9*: no existe flujo de ingreso/retirada, solo el campo `Transaction.type` lo contempla en el esquema.
  - *Diagrama 11*: permisos reales del rol `ADMIN` (el claim `roles` existe en el JWT, pero ningún caso de uso de administración está definido).
  - *Diagrama 14*: qué acción dispara el paso de una cuenta de `ACTIVE` a `BLOCKED`/`CLOSED`.
  - *Diagrama 8*: límites diarios o por operación en las transferencias (no hay ninguna regla de negocio que los defina).
- **`[RECOMENDACIÓN]`** — la estructura de carpetas del proyecto (diagrama 15) no está definida en ningún PDF original; se propone una organizada según las capas ya descritas en la sección 10 del documento maestro.

## Validación realizada antes de la entrega

- Los 19 archivos Mermaid se renderizaron con `mermaid-cli` sin errores de sintaxis (ver `preview/*.png`).
- Los 7 archivos PlantUML se renderizaron con `plantuml` sin errores (ver `preview/*.png`).
- El archivo `.drawio` se validó programáticamente: XML bien formado, sin IDs duplicados, sin conectores que apunten a nodos inexistentes, sin geometrías inválidas, y usando únicamente formas estándar de drawio (rectángulo, rombo, elipse, cilindro, actor UML) que no requieren bibliotecas de formas adicionales.
- Los nombres de entidades, controllers, services, repositories, endpoints y reglas de negocio se contrastaron uno a uno contra el documento maestro de 38 páginas para mantener consistencia absoluta entre los tres formatos.
