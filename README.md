# Bustime

API REST para **administración de flota** (Bustime). Spring Boot 4 + Spring Data JPA + MySQL 8.

Permite gestionar:

- **Buses** (`/api/buses`)
- **Rutas** (`/api/rutas`)
- **Paraderos** (`/api/paraderos`)
- **Novedades** (`/api/novedades`)
- **Usuarios** (`/api/usuarios`)

Cada recurso expone CRUD completo: `GET`, `POST`, `PUT`, `PATCH`, `DELETE`.

Documentación interactiva (Swagger UI / OpenAPI) incluida.

---

## 1. Tecnologías y versiones

| Componente | Versión |
|---|---|
| Java | 21 |
| Spring Boot | 4.2.0 |
| Spring Framework | 7.1 |
| Spring Data JPA / Hibernate | 7.4 |
| Spring Web MVC | (starter `spring-boot-starter-webmvc`) |
| Bean Validation | `spring-boot-starter-validation` (Jakarta) |
| MySQL Connector/J | runtime |
| springdoc-openapi (Swagger UI) | 3.2.1 |
| Build | Apache Maven (wrapper `./mvnw` incluido, ejecutable) |
| Tests | JUnit 5, Mockito, Spring `MockMvc`, H2 (en memoria) |

---

## 2. Requisitos

- **JDK 21** (`java -version` → `21`)
- **Maven 3.9+** (o usar el wrapper `./mvnw`; no requiere Maven instalado)
- **MySQL 8.0+** con una base de datos creada (ver §4)

---

## 3. Instalación

```bash
git clone <repo>
cd Bustime
# no hace falta descargar dependencias a mano; Maven las resuelve
./mvnw clean package -DskipTests     # o: mvn clean package -DskipTests
```

> El wrapper `mvnw` tiene permiso de ejecución. Si tras clonar no lo tiene:
> `chmod +x mvnw`.

---

## 4. Base de datos

### Conexión

MySQL 8. La conexión se configura **exclusivamente con variables de entorno**; **no** hay
credenciales hardcodeadas en el repositorio.

```bash
# Crear la base de datos (una vez)
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS bustime CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
# Crear un usuario (ejemplo; ajuste permisos según su política)
mysql -u root -p -e "CREATE USER 'bustime'@'localhost' IDENTIFIED BY '<CLAVE_SEGURA>'; GRANT ALL PRIVILEGES ON bustime.* TO 'bustime'@'localhost'; FLUSH PRIVILEGES;"
```

### Esquema

Con `spring.jpa.hibernate.ddl-auto=update` (valor por defecto) Hibernate **crea/actualiza**
las tablas de la aplicación al arrancar. **No realiza operaciones destructivas** (no borra
tablas ni datos) ni toca tablas no gestionadas.

Tablas gestionadas por la aplicación:

| Tabla | Entidad | Clave | Relaciones |
|---|---|---|---|
| `buses` | `Buses` | `id` (PK, autoincremental) | — |
| `ruta` | `Ruta` | `id` (PK, autoincremental) | 1‑a‑N con `paradero` |
| `paradero` | `Paradero` | `id_paradero` (PK, autoincremental) | `@ManyToOne` `id_ruta` → `ruta.id` (`fk_paradero_ruta`, `NOT NULL`) |
| `novedad` | `Novedad` | `id` (PK, autoincremental) | — |
| `usuario` | `Usuario` | `id` (PK, autoincremental) | — |

> **Nota sobre la base de datos existente:** en el proyecto original había una tabla
> `paraderos` con un esquema distinto al de la entidad `Paradero` (`nombre`, `direccion`,
> `estado`, …). La aplicación **no la modifica ni la usa**; gestiona su propia tabla
> `paradero`. Unificar ambas requiere una decisión de producto y una **migración** explícita
> (ver §4.1). No se ha borrado ni alterado ningún dato existente.

### 4.1 Migraciones

El proyecto **no incluye Flyway/Liquibase**. Se usa `ddl-auto=update`, adecuado para
desarrollo. **Para producción se recomienda**: `spring.jpa.hibernate.ddl-auto=validate` +
migraciones versionadas. No se han aplicado cambios destructivos.

---

## 5. Variables de entorno

| Variable | Por defecto | Descripción |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://localhost:3306/bustime` | URL JDBC MySQL |
| `SPRING_DATASOURCE_USERNAME` | `root` | Usuario de BD |
| `SPRING_DATASOURCE_PASSWORD` | *(vacío)* | Contraseña de BD — **no** se guarda en el repo |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | `update` | `none` / `validate` / `update` / `create` / `create-drop` (no usar `create-drop` en producción) |
| `SPRING_JPA_SHOW_SQL` | `false` | Mostrar SQL en logs |
| `SERVER_PORT` | `8080` | Puerto HTTP |
| `APP_CORS_ALLOWED_ORIGINS` | *(vacío)* | Lista de orígenes CORS separados por coma; vacío = sin CORS |

> Las claves JDBC pueden indicarse también como `SPRING_DATASOURCE_*`. **No** ponga
> credenciales reales en `application.properties` ni las commitee.

Ejemplo `.env` / shell:

```bash
export SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/bustime
export SPRING_DATASOURCE_USERNAME=bustime
export SPRING_DATASOURCE_PASSWORD=<CLAVE_SEGURA>
```

---

## 6. Ejecutar

```bash
# Desarrollo
./mvnw spring-boot:run

# Jar empaquetado
./mvnw clean package
java -jar target/bus-0.0.1-SNAPSHOT.jar
```

Arranca en `http://localhost:8080` (por defecto).

Swagger UI: **http://localhost:8080/swagger-ui.html**
OpenAPI JSON: **http://localhost:8080/v3/api-docs**

---

## 7. Arquitectura

Arquitectura por capas (Spring), responsabilidad única:

```
com.example.demo
├── BustimeApplication            # arranque; @SpringBootApplication (escanea com.example.demo.*)
├── bus
│   ├── controller/BusesController   # HTTP fino (valida @Valid, delega)
│   ├── service/BusService           # lógica de negocio + transacciones
│   ├── repository/BusRepository     # JpaRepository<Buses, Long>
│   ├── model/Buses                  # @Entity
│   └── dto/                         # BusRequest, BusPatchRequest
├── rutas        (controller/service/repository/model/dto  + RutaPatchRequest)
├── novedades    (controller/service/repository/model/dto  + NovedadPatchRequest)
├── paraderos    (controller/service/repository/model/dto  + ParaderoPatchRequest)
├── usuarios     (controller/service/repository/model/dto)
├── common
│   ├── exception/  # ResourceNotFoundException(404), BadRequestException(400), ConflictException(409)
│   └── web/        # ApiError, GlobalExceptionHandler (@RestControllerAdvice)
└── config        # CorsConfig, OpenApiConfig
```

- **Controller**: solo HTTP, mapeo de DTO y `@Valid`. Sin lógica de negocio.
- **Service**: `@Service`, `@Transactional`, reglas de negocio, orquestación.
- **Repository**: `JpaRepository`, consultas; sin lógica.
- **DTO**: entrada (`*Request`, `*PatchRequest`) separada de la entidad persistente.
- **Manejo de errores centralizado**: `GlobalExceptionHandler` produce siempre `ApiError`.

---

## 8. API REST

Base URL: `http://localhost:8080`

Todos los endpoints consumen/producen `application/json`.

### Formato de error (`ApiError`)

```json
{
  "timestamp": "2026-12-03T13:52:13.431748928Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validacion fallida",
  "path": "/api/buses",
  "fieldErrors": [ { "field": "placa", "message": "placa es obligatoria" } ]
}
```

### Códigos HTTP

| Código | Cuándo |
|---|---|
| `200 OK` | GET/PUT/PATCH exitosos |
| `201 Created` | POST exitoso (incluye cabecera `Location`) |
| `204 No Content` | DELETE exitoso |
| `400 Bad Request` | Validación, JSON malformado, parámetro/id no válido, regla de negocio, `idRuta` inexistente |
| `404 Not Found` | Recurso inexistente o ruta no mapeada |
| `405 Method Not Allowed` | Método HTTP no soportado |
| `415 Unsupported Media Type` | `Content-Type` no soportado |
| `409 Conflict` | Conflicto de integridad (p. ej. borrar una ruta con paraderos, violación de unicidad `placa`) |
| `500 Internal Server Error` | Error no controlado (sin exponer detalles internos) |

### Buses — `/api/buses`

| Método | Ruta | Parámetros | Body | Respuesta |
|---|---|---|---|---|
| `GET` | `/api/buses` | `?empresa=` (opcional, case-insensitive) | — | `200` lista de buses |
| `GET` | `/api/buses/{id}` | `id` numérico `>0` | — | `200` bus / `404` / `400` |
| `POST` | `/api/buses` | — | `BusRequest` | `201` bus creado (`Location`) / `400` / `409` |
| `PUT` | `/api/buses/{id}` | `id` | `BusRequest` | `200` / `404` / `400` / `409` |
| `PATCH` | `/api/buses/{id}` | `id` | `BusPatchRequest` (todo opcional) | `200` / `404` / `400` / `409` |
| `DELETE` | `/api/buses/{id}` | `id` | — | `204` / `404` / `400` |

`BusRequest` / `BusPatchRequest`:
```json
{
  "placa": "ABC123",          // obligatorio, único (case-insensitive), ≤20
  "numeroInterno": "01",      // obligatorio, ≤50
  "empresa": "Transmilenio",  // obligatorio, ≤100
  "capacidad": 80,            // obligatorio, entero >0
  "estado": "Activa"          // obligatorio, ≤30
}
```
Respuesta bus: `{ "id", "placa", "numeroInterno", "empresa", "capacidad", "estado" }`.

### Rutas — `/api/rutas`

| Método | Ruta | Parámetros | Body | Respuesta |
|---|---|---|---|---|
| `GET` | `/api/rutas` | `?empresa=` (opcional) | — | `200` lista |
| `GET` | `/api/rutas/{id}` | `id` | — | `200` / `404` / `400` |
| `POST` | `/api/rutas` | — | `RutaRequest` | `201` (`Location`) / `400` |
| `PUT` | `/api/rutas/{id}` | `id` | `RutaRequest` | `200` / `404` / `400` |
| `PATCH` | `/api/rutas/{id}` | `id` | `RutaPatchRequest` (opcional) | `200` / `404` / `400` |
| `DELETE` | `/api/rutas/{id}` | `id` | — | `204` / `404` / `400` / `409` (tiene paraderos) |

`RutaRequest` / `RutaPatchRequest`:
```json
{
  "numeroRuta": "1",     // obligatorio, ≤20; debe estar permitida para la empresa
  "empresa": "BASA",     // obligatorio; BASA | COOBURQUIN | TUCM (regla de negocio)
  "origen": "Portal Norte",   // obligatorio, ≤150
  "destino": "Tunal",         // obligatorio, ≤150
  "estado": "Activa"          // obligatorio; Activa | Inactiva (case-insensitive)
}
```
Respuesta ruta: `{ "id", "numeroRuta", "empresa", "origen", "destino", "estado" }`.

**Rutas permitidas (regla de negocio existente):**
- `BASA`: 1, 6, 33, 36
- `COOBURQUIN`: 8, 10, 14, 16, 38
- `TUCM`: 19, 20, 22

### Paraderos — `/api/paraderos`

| Método | Ruta | Parámetros | Body | Respuesta |
|---|---|---|---|---|
| `GET` | `/api/paraderos` | `?idParadero=` (opcional) | — | `200` lista |
| `GET` | `/api/paraderos/{id}` | `id` | — | `200` / `404` |
| `POST` | `/api/paraderos` | — | `ParaderoRequest` | `201` (`Location`) / `400` |
| `PUT` | `/api/paraderos/{id}` | `id` | `ParaderoRequest` | `200` / `404` / `400` |
| `PATCH` | `/api/paraderos/{id}` | `id` | `ParaderoPatchRequest` (opcional) | `200` / `404` / `400` |
| `DELETE` | `/api/paraderos/{id}` | `id` | — | `204` / `404` |

`ParaderoRequest` / `ParaderoPatchRequest`:
```json
{
  "idRuta": 1,            // obligatorio, >0; debe referenciar una ruta existente (FK)
  "orden": 1,             // obligatorio, entero ≥0
  "nombreParadero": "Centro",  // obligatorio, ≤100
  "ubicacion": "Cra 7",        // obligatorio, ≤150
  "latitud": 4.61,             // opcional, [-90, 90]   (decimal; BigDecimal)
  "longitud": -74.08           // opcional, [-180, 180] (decimal; BigDecimal)
}
```
Respuesta paradero: `{ "idParadero", "idRuta", "orden", "nombreParadero", "ubicacion", "latitud", "longitud" }`.
`idRuta` = id de la ruta asociada (`@ManyToOne`).

### Novedades — `/api/novedades`

| Método | Ruta | Parámetros | Body | Respuesta |
|---|---|---|---|---|
| `GET` | `/api/novedades` | `?estado=` (opcional; Activa/Finalizada) | — | `200` lista |
| `GET` | `/api/novedades/{id}` | `id` | — | `200` / `404` / `400` |
| `POST` | `/api/novedades` | — | `NovedadRequest` | `201` (`Location`) / `400` |
| `PUT` | `/api/novedades/{id}` | `id` | `NovedadRequest` | `200` / `404` / `400` |
| `PATCH` | `/api/novedades/{id}` | `id` | `NovedadPatchRequest` (opcional) | `200` / `404` / `400` |
| `DELETE` | `/api/novedades/{id}` | `id` | — | `204` / `404` / `400` |

`NovedadRequest` / `NovedadPatchRequest`:
```json
{
  "titulo": "Cierre de vía",      // obligatorio, ≤150
  "descripcion": "Vía cerrada",   // obligatorio, ≤1000
  "numeroRuta": "1",              // obligatorio, ≤20
  "fecha": "2026-12-03",          // obligatoria, fecha ISO-8601 (AAAA-MM-DD)
  "estado": "Activa"              // obligatorio; Activa | Finalizada (case-insensitive)
}
```
Respuesta novedad: `{ "id", "titulo", "descripcion", "numeroRuta", "fecha", "estado" }`.

### Usuarios — `/api/usuarios`

| Método | Ruta | Parámetros | Body | Respuesta |
|---|---|---|---|---|
| `GET` | `/api/usuarios` | `?rol=`, `?estado=` (opcional, case-insensitive) | — | `200` lista |
| `GET` | `/api/usuarios/{id}` | `id` | — | `200` / `404` / `400` |
| `POST` | `/api/usuarios` | — | `UsuarioRequest` | `201` (`Location`) / `400` |
| `PUT` | `/api/usuarios/{id}` | `id` | `UsuarioRequest` (todo obligatorio) | `200` / `404` / `400` |
| `PATCH` | `/api/usuarios/{id}` | `id` | `UsuarioPatchRequest` (opcional) | `200` / `404` / `400` |
| `DELETE` | `/api/usuarios/{id}` | `id` | — | `204` / `404` / `400` |

`UsuarioRequest`:
```json
{
  "nombre": "Ana Gómez",     // obligatorio, ≤100
  "correo": "ana@correo.com", // obligatorio, formato email, único (case-insensitive), ≤150
  "contrasena": "123456",     // obligatorio, mínimo 6; nunca se devuelve
  "rol": "ADMINISTRADOR",     // obligatorio, no vacío (p. ej. ADMINISTRADOR / USUARIO)
  "estado": "ACTIVO"          // obligatorio; ACTIVO | INACTIVO (case-insensitive; normalizado a MAYÚSCULAS)
}
```
`UsuarioPatchRequest`: todos los campos opcionales; los nulos no modifican; los enviados se validan.
Respuesta usuario: `{ "id", "nombre", "correo", "rol", "estado" }`. La contraseña es *write-only*:
se recibe en `POST`/`PUT`/`PATCH` pero **nunca** se serializa en respuestas.
Estado `ACTIVO` / `INACTIVO`. Correo duplicado → `400`. (No hay autenticación, hashing ni verificación
de contraseña; es el contrato actual del módulo.)

---

## 9. Seguridad

- **Sin credenciales en el código**: conexión a BD vía variables de entorno. La clave que
  estaba versionada en `application.properties` se **eliminó** del fichero; **debe rotarse**,
  ya que permanece en el historial de Git.
- **No se expone información interna**: los errores 500 devuelven mensaje genérico; los
  detalles quedan en logs del servidor; no se devuelven stack traces ni datos de la BD.
- **Validación de entrada** con Bean Validation + reglas de negocio; límites de longitud,
  rangos numéricos, enums de `estado`.
- **Inyección SQL**: se usa Spring Data JPA con consultas parametrizadas; no se concatena SQL.
- **CORS**: restrictivo; `@CrossOrigin("*")` eliminado. Configurable con
  `APP_CORS_ALLOWED_ORIGINS` (vacío = sin CORS). Por defecto no se habilita CORS.
- **Integridad referencial**: `paradero.id_ruta` es FK `NOT NULL` a `ruta.id`; se valida que
  la ruta exista; borrar una ruta con paraderos devuelve `409`.
- **Autenticación/autorización**: la API original no tenía especificación de seguridad;
  **no se ha añadido auth** para no romper el contrato. Se recomienda añadir Spring Security
  (p. ej. OAuth2 Resource Server / JWT) antes de exponer la API públicamente.

---

## 10. Pruebas

```bash
./mvnw clean test          # o: mvn clean test
```

- **Perfil `test`** (`src/test/resources/application-test.properties`): base de datos **H2 en
  memoria** (`MODE=MySQL`, `create-drop`); **no requiere MySQL externo**.
- **Unitarias** (`*ServiceTest`, Mockito): lógica de negocio y casos de error.
- **Web** (`*ControllerTest`, `@WebMvcTest` + `@MockitoBean`): contrato HTTP, validación,
  códigos, formato `ApiError`.
- **Persistencia** (`@DataJpaTest`, H2): relaciones y restricciones.
- **Integración** (`@SpringBootTest` + `@AutoConfigureMockMvc`, `BustimeApiIntegrationTest`):
  extremo a extremo HTTP→Controller→Service→Repository→BD, CRUD de los 4 recursos, `404/400/405/409`.
- **Contexto** (`BustimeApplicationTests`): arranque de Spring.

Resultado actual: **102 tests, 0 fallos** (`mvn clean test`).

---

## 11. Contrato de compatibilidad

Se preservan rutas, métodos, nombres de campos y códigos de la API original:

- `id <= 0` → `400`; recurso inexistente → `404`; `DELETE` → `204`; creación → `201`.
- `PATCH` actualiza solo campos enviados (no nulos); `PUT` reemplaza todos.
- `GET /api/buses?empresa=`, `GET /api/rutas?empresa=`, `GET /api/novedades?estado=`,
  `GET /api/paraderos?idParadero=`.
- Placa de bus duplicada → `400`. (Antes `400`; se mantiene.)
- **Mejoras justificadas** (rompen ligeramente el contrato, ver informe):
  - Los errores ahora son JSON homogéneo `ApiError` en lugar de texto plano.
  - `Novedad.fecha` es `LocalDate` ISO (antes `String` libre); fechas inválidas → `400`.
  - `Paradero.latitud/longitud` son `BigDecimal`; la relación `idRuta` es FK real a `ruta`.
  - Creación (`POST`) devuelve cabecera `Location`.
  - `Paradero.idRuta` debe referenciar una ruta existente (`400` si no).
  - Nuevos códigos `405`/`409`/`415` correctos; `4xx`/`5xx` con cuerpo `ApiError`.
