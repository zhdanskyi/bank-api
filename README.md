Master Plan Revisado
Sistema Bancario Zero Trust — Proyecto Personal DAM 2º curso
Documento revisado a partir del plan original. Se corrigen inconsistencias, se añaden explicaciones de por qué
cada decisión importa, y se reparte el trabajo en un cronograma más realista para dos estudiantes compaginando
el proyecto con las clases.
0. Resumen de la revisión
El plan original tenía una base técnica correcta (BigDecimal, bloqueos pesimistas con orden de IDs, JWT de
corta duración, Rate Limiting con Token Bucket), pero presentaba huecos que en un sistema bancario real — y
en un portfolio de arquitectura — no deberían faltar:
• Contradicción entre mTLS/DNIe "real" (Semana 2) y "simulado" (Semana 6).
• Ausencia de idempotencia en transferencias (riesgo de duplicados por reintentos).
• Sin gestión de secretos (claves JWT, credenciales de BD).
• JWT sin mecanismo de revocación (logout no invalida nada).
• Estrategia de Rate Limiting ambigua (IP vs. UserID).
• Sin separación de entornos, sin health checks, sin CORS explícito.
• Testing de seguridad y de carga insuficiente.
• Cronograma de 8 semanas ajustado; se amplía a 9 con colchón.
A continuación el plan corregido, semana a semana, con la justificación de cada bloque.
1. Stack Tecnológico
Capa Tecnologías Propósito
Backend / Core Java/Kotlin, Spring Boot 3 Lógica transaccional, bloqueos
pesimistas, concurrencia.
Base de Datos PostgreSQL, Hibernate (JPA),
Flyway
Persistencia ACID y control de
versiones del esquema.
Seguridad & Gateway Spring Security, Spring Cloud
Gateway, Redis
OAuth2, JWT + blacklist de
revocación, Rate Limiting
distribuido.
Autenticación fuerte mTLS simulado (certificado
autofirmado de prueba)
Se documenta como simulación del
DNIe; el DNIe real requiere
middleware oficial fuera del alcance
de un proyecto académico.
Frontend React o Vue 3, Tailwind CSS Interfaz responsiva. Apoyo de IA
(Claude Code).
Infraestructura Docker, Docker Compose, perfiles
dev/prod
Contenerización y separación de
entornos.
Nota técnica: El DNIe real exige integración con AutoFirma/@firma y cadena de certificación de la FNMT.
Para un proyecto de 2º de DAM, un certificado autofirmado que simula la extracción de NIF del certificado
X.509 demuestra el mismo concepto de arquitectura sin el coste de integración con infraestructura
gubernamental.
2. Cronograma de Desarrollo (9 semanas)
Semana 1: Infraestructura y Persistencia de Datos
Día 1: Setup y contenedores
• Inicializar repositorio Git (GitFlow: main, develop, feature/*).
• Crear docker-compose.yml con PostgreSQL, Redis y healthchecks para cada servicio.
• Configurar volúmenes nombrados para persistencia de datos local.
• Crear ficheros .env.example y añadir .env al .gitignore desde el primer commit.
Nota técnica: Un healthcheck evita que la app arranque antes de que la BD esté lista, un fallo típico en el
primer despliegue.
Día 2: Modelado relacional
• Diseñar esquema: Users, Accounts, Transactions, y añadir Idempotency_Keys.
• Definir índices por número de cuenta y DNI/NIF.
• Decidir si Transactions sigue un modelo de doble entrada (débito/crédito) o saldo simple con histórico.
Día 3: Inicialización Spring Boot
• Generar proyecto con Web, Data JPA, Validation y PostgreSQL Driver.
• Configurar Flyway para migraciones versionadas (V1__init.sql, V2__..., nunca editar una migración ya
aplicada).
• Crear perfiles application-dev.yml y application-prod.yml desde el principio.
Día 4: Entidades y precisión
• Mapear entidades JPA.
• Crítico: usar BigDecimal para todos los campos monetarios (nunca double/float).
• Auditoría básica con @CreatedDate y @LastModifiedDate.
Nota técnica: Un double pierde precisión en operaciones decimales repetidas; en un sistema bancario esto es
inaceptable incluso a pequeña escala.
Día 5: Testing de base de datos
• Configurar Testcontainers para integración con Postgres real (no H2 en memoria).
• Tests de repositorios JPA verificando el mapeo y las restricciones de integridad.
Semana 2: Identidad y Autenticación
Día 1: Fundamentos Spring Security
• Deshabilitar la seguridad por defecto y configurar el SecurityFilterChain.
• Manejo de excepciones personalizado para 401 y 403 con formato ProblemDetail (RFC 7807).
Día 2: Autenticación fuerte simulada (DNIe)
• Configurar el servidor para Client Authentication (mTLS) con un certificado autofirmado de pruebas.
• Extraer el X.509 Certificate de la request y parsear el NIF simulado del subject.
• Documentar explícitamente en el README que esto simula el flujo del DNIe real.
Nota técnica: Esto resuelve la contradicción del plan original: se construye el mismo patrón de arquitectura
(extracción de identidad desde certificado) sin depender de infraestructura externa.
Día 3: Google OAuth2
• Registrar la aplicación en Google Cloud Console.
• Integrar Spring Security OAuth2 Client para login con Google.
Día 4: Proveedor de JWT y revocación
• Generación y firma de JWT con clave leída desde variable de entorno (nunca hardcodeada).
• Claims: ID de usuario, roles, expiración corta (15 min) y un jti (JWT ID) único.
• Implementar una blacklist de jti en Redis con TTL igual al tiempo restante del token, para soportar logout
real.
Nota técnica: Sin el jti + blacklist, un JWT robado sigue siendo válido hasta su expiración aunque el usuario
cierre sesión.
Día 5: Arquitectura Zero Trust (validación)
• OncePerRequestFilter que intercepte todas las peticiones internas.
• Validar firma, expiración y blacklist del JWT en cada módulo, sin excepciones.
• Configurar CORS explícito (orígenes permitidos, no wildcard en producción).
Semana 3: Protección Perimetral (Gateway & Rate Limiting)
Día 1 y 2: Spring Cloud Gateway
• Levantar el Gateway como punto único de entrada.
• Configurar enrutamiento dinámico hacia los endpoints del Core Bancario.
Día 3 y 4: Rate Limiting con Redis
• Integrar Redis Reactive en el Gateway.
• Implementar RequestRateLimiter con algoritmo Token Bucket.
• Clave combinada: UserID si está autenticado, IP como fallback para peticiones anónimas (login). Reglas:
10 req/min login, 100 req/min transacciones.
Nota técnica: Usar solo IP penaliza a usuarios detrás de la misma NAT; usar solo UserID no protege el
endpoint de login antes de que exista sesión. La combinación cubre ambos casos.
Día 5: Respuestas 429
• Personalizar la respuesta 429 (JSON, formato ProblemDetail).
• Testear límites con scripts locales (curl/Postman) y una prueba de carga básica con k6.
Semana 4: El Core Bancario (Transacciones y Concurrencia)
Día 1 y 2: Repositorios y bloqueos (locks)
• @Lock(LockModeType.PESSIMISTIC_WRITE) en la consulta de cuentas.
• Validaciones: saldo suficiente, cuentas activas.
Día 3: Motor de transferencias seguras e idempotencia
• Implementar @Transactional.
• Ordenar siempre los IDs de las cuentas de menor a mayor antes de bloquearlas, para evitar deadlocks.
• Exigir una idempotency_key en cada petición de transferencia; si ya existe, devolver el resultado guardado
sin repetir la operación.
Nota técnica: Sin idempotencia, un reintento de red tras un timeout puede duplicar una transferencia real. Es
uno de los fallos más comunes — y más caros — en sistemas de pago.
Día 4: Auditoría e historial (append-only)
• Registrar cada transacción de forma inmutable.
• Vincular la transacción con el ID del usuario autenticado.
Día 5: Pruebas de estrés
• Test con ExecutorService lanzando 100 hilos concurrentes sobre la misma transferencia.
• Verificar que el saldo final es exactamente el esperado (sin Lost Updates) y que la idempotency_key evita
duplicados.
Semana 5: API REST y Presentación de Datos
Día 1 y 2: Controladores y DTOs
• REST Controllers (AccountsController, TransfersController).
• Mapeo Entidad → DTO con MapStruct, sin exponer el modelo de BD.
Día 3: Manejo global de errores
• @ControllerAdvice con respuestas ProblemDetail (RFC 7807) estandarizadas.
Día 4 y 5: Paginación y documentación
• Pageable en el historial de transacciones.
• Swagger (Springdoc OpenAPI) para documentar todos los endpoints.
• Versionado de API (/api/v1/...) desde el primer endpoint publicado.
Semanas 6 y 7: Frontend (React/Vue & Claude Code)
Semana 6: Scaffold y Auth
• Inicializar proyecto (React o Vue 3) con Vite y Tailwind CSS.
• Usar Claude Code para generar el layout base (sidebar, topbar, tema oscuro/profesional).
• Axios con interceptores: inyectar JWT en cabeceras, refrescar o redirigir a login en 401.
• Vistas de login (DNIe simulado / Google).
Semana 7: Vistas transaccionales
• Dashboard con tarjeta de saldo total.
• Formulario de transferencias con validación en cliente y generación de idempotency_key por envío.
• Tabla de historial paginada, con formateo de fechas y divisas (EUR).
• Manejo visual de errores (toasts), especialmente para 429 (Rate Limit).
Semana 8: Hardening y Seguridad Avanzada
Día 1 y 2: Gestión de secretos y entornos
• Mover todas las claves y credenciales a variables de entorno o un fichero .env no versionado.
• Separar configuración dev/prod con perfiles de Spring; nunca reutilizar claves de desarrollo en producción.
Día 3 y 4: Enmascaramiento y análisis estático
• Enmascaramiento de logs: nunca imprimir DNI, contraseñas o saldos en consola.
• Análisis estático con SonarQube local y comprobación de dependencias vulnerables (OWASP
Dependency-Check).
Día 5: Pruebas de seguridad
• Tests de integración sobre el filtro JWT y el rate limiter (casos de token expirado, revocado y manipulado).
Semana 9: CI/CD, Documentación y Cierre
Día 1 y 2: Integración CI/CD
• GitHub Actions: en cada push, compilar backend y frontend, ejecutar tests, correr el análisis de
dependencias.
• docker-compose.yml final para producción: Gateway expuesto en el puerto 80, resto de servicios aislados
en red interna.
Día 3: Buffer de contingencia
• Semana reservada para imprevistos de las semanas anteriores (es habitual que la autenticación o la
concurrencia lleven más tiempo del estimado).
Día 4 y 5: Cierre de proyecto
• README.md de alto nivel explicando la arquitectura Zero Trust, los bloqueos pesimistas y las decisiones
de diseño (y por qué se tomaron).
• Preparar el proyecto como portfolio para procesos de selección.
3. Notas finales
La disciplina en los commits y en la revisión de código sigue siendo obligatoria. Se prioriza la seguridad y la
consistencia de los datos sobre la velocidad de entrega visual. Con dos personas, conviene repartir desde ya: una
centrada en backend/seguridad y otra en frontend, con una revisión cruzada semanal de lo hecho
