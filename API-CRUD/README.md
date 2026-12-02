# API-CRUD (cuentas-crud)

Microservicio del grupo **Cuentas** de la plataforma **Rodar** (scooters y bicicletas compartidas).
Administra usuarios, billeteras, movimientos (recargas y débitos idempotentes) y liquidaciones.

- **Tecnología:** Java 21 + Spring Boot 4 (Maven), PostgreSQL 16
- **Contrato:** `cuentas-crud.openapi.yaml`. Las rutas, los códigos HTTP, los nombres de campos y el formato de error siguen ese contrato.
- **Moneda:** COP, montos enteros (`long`). **Fechas:** `OffsetDateTime` en UTC (ISO 8601).

> **Estado:** API completa y funcionando contra PostgreSQL. Pruebas de integración escritas, aún sin ejecutar (requieren Docker).

## Modelo de datos

| Tabla | Clave | Columnas | Reglas |
|---|---|---|---|
| `usuarios` | `cedula` (texto, la elige el usuario) | `primer_nombre`, `segundo_nombre`, `primer_apellido`, `segundo_apellido`, `correo`, `estado` | Correo único (guardado en minúsculas). Segundo nombre y segundo apellido opcionales. `estado` = `ACTIVO`/`INACTIVO` (borrado lógico) |
| `billeteras` | `billetera_id` (UUID autogenerado) | `usuario_id` → `usuarios.cedula`, `saldo` | 1 a 1: `usuario_id` único |
| `movimientos` | `movimiento_id` (UUID autogenerado) | `usuario_id` → `usuarios.cedula`, `tipo`, `monto`, `referencia`, `creado_en` | N a 1 con usuario. `tipo` = `RECARGA`/`DEBITO`. `referencia` única |
| `liquidaciones` | `liquidacion_id` (UUID autogenerado) | `usuario_id` → `usuarios.cedula`, `referencia` (id del viaje), `estado` | N a 1 con usuario. `estado` = `PENDIENTE`/`REALIZADA` |

## Inicio rápido

**Opción A: todo en Docker** (desde la raíz del repositorio)

```bash
docker compose up -d --build     # construye la imagen cuentas-crud y levanta BD + API en http://localhost:8080
docker compose logs -f api-crud  # ver logs de la API
```

**Opción B: solo la BD en Docker y la API local**

```bash
# 1. Levantar PostgreSQL 16 (desde la raíz del repositorio)
docker compose up -d postgres

# 2. Arrancar el servicio contra PostgreSQL (desde API-CRUD/)
./mvnw spring-boot:run
```

**Imagen suelta** (sin compose, desde `API-CRUD/`):

```bash
docker build -t cuentas-crud .
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/rodar_cuentas \
  -e SPRING_DATASOURCE_USERNAME=postgres -e SPRING_DATASOURCE_PASSWORD=<clave> cuentas-crud
```


### Pruebas

```bash
./mvnw test     # requiere Docker en ejecución (Testcontainers levanta un postgres:16 temporal)
```

## Base de datos

| Comando (desde la raíz) | Efecto |
|---|---|
| `docker compose up -d` | Crea y arranca el contenedor `cuentas-postgres` con la base, usuario y clave de `.env` |
| `docker compose down` | Lo detiene; **los datos se conservan** en el volumen `cuentas-datos` |
| `docker compose down -v` | Lo detiene y **borra los datos**. Al volver a arrancar, `schema.sql` y `data.sql` recrean todo desde cero |

**Si el puerto 5432 ya está ocupado** (otro PostgreSQL local u otro contenedor), use otro puerto del host y apunte la URL a él:

```bash
POSTGRES_PORT=5434 docker compose up -d
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5434/rodar_cuentas ./mvnw spring-boot:run
```

**Scripts de la BD** (`src/main/resources`), Spring los ejecuta en cada arranque (`spring.sql.init.mode=always`):

- `schema.sql`: tablas `usuarios`, `billeteras`, `movimientos` y `liquidaciones`, con sus restricciones e índices. Usa `CREATE TABLE IF NOT EXISTS`, así que no borra datos.
- `data.sql`: los 10 usuarios semilla de la tabla de abajo. Usa `ON CONFLICT DO NOTHING`, así que no duplica filas.
- `IF NOT EXISTS` **no modifica tablas que ya existen**: si cambia una columna, aplique el `ALTER TABLE` a mano (o en local, `docker compose down -v` para empezar de cero).
- También se pueden ejecutar a mano: `psql -d rodar_cuentas -f src/main/resources/schema.sql`.

## Variables de entorno

Copie `.env.example` a `.env` en la raíz y ponga la clave real (`.env` está en `.gitignore`). La app carga `.env` automáticamente (`spring.config.import`) y `docker compose` también lo lee. Las variables de entorno del sistema tienen prioridad.

| Variable | Por defecto | Uso |
|---|---|---|
| `PORT` | `8080` | Puerto HTTP |
| `API_SECRET_KEY` | *(obligatoria)* | Valor que debe traer la cabecera `X-Gateway-Secret`. También se acepta `GATEWAY_SECRET` por compatibilidad. |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/rodar_cuentas` | URL JDBC de PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | Usuario de la BD |
| `SPRING_DATASOURCE_PASSWORD` | *(vacío, definir en `.env`)* | Clave de la BD |
| `DB_POOL_MAX` | `5` | Conexiones máximas por instancia (Hikari) |
| `POSTGRES_PORT` | `5432` | Solo para `docker compose`: puerto del host |
| `POSTGRES_DB` / `POSTGRES_USER` / `POSTGRES_PASSWORD` | `rodar_cuentas` / `postgres` / *(obligatoria)* | Solo para `docker compose`: base, usuario y clave del contenedor |

Si ambas variables de secreto están vacías, la API no inicia; la cabecera no se desactiva silenciosamente.

### Azure Database for PostgreSQL

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://<servidor>.postgres.database.azure.com:5432/rodar_cuentas?sslmode=require
SPRING_DATASOURCE_USERNAME=<usuario>
SPRING_DATASOURCE_PASSWORD=<clave>
DB_POOL_MAX=5
API_SECRET_KEY=<el mismo secreto configurado en el gateway>
```

- `?sslmode=require` es obligatorio: Azure rechaza conexiones sin TLS.
- El servidor es compartido entre grupos, así que mantenga `DB_POOL_MAX` bajo (5 por defecto). Con *N* instancias del servicio, el total de conexiones es *N × DB_POOL_MAX*.
- `schema.sql` crea las tablas que falten al arrancar. La base `rodar_cuentas` debe existir y el usuario necesita permiso para crear tablas.

## Usuarios semilla (para el grupo Viajes y zonas)

Los crea `data.sql`. Cédulas fijas, iguales en todos los entornos. El saldo mínimo para iniciar un viaje es 5000 COP.

| Cédula | Nombre completo | Saldo (COP) | Estado | ¿Puede iniciar viaje? |
|---|---|---:|---|---|
| `1000000001` | Ana Torres | 0 | activo | No (sin saldo, sin movimientos) |
| `1000000002` | Bruno Méndez | 50000 | activo | Sí |
| `1000000003` | Camila Andrea Rojas Gómez | 20000 | activo | Sí |
| `1000000004` | Diego Herrera | 5000 | activo | Sí (justo el mínimo) |
| `1000000005` | Elena Castro Ruiz | 12500 | activo | Sí |
| `1000000006` | Felipe Vargas | 3000 | activo | No (saldo insuficiente) |
| `1000000007` | Gabriela Ortiz | 1500 | activo | No (saldo insuficiente) |
| `1000000008` | Hugo Andrés Salazar | 35000 | activo | Sí |
| `1000000009` | Isabel Moreno | 8000 | **inactivo** | No (usuario inactivo) |
| `1000000010` | Julián Pérez Londoño | 27000 | activo | Sí |

Cada saldo mayor que 0 tiene una recarga con referencia `seed-NN` (por ejemplo `seed-02`).

## Estructura del proyecto

```
API-CRUD/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/co/edu/uni/rodar/cuentas/
    │   │   ├── ApiCrudApplication.java
    │   │   ├── common/         GlobalExceptionHandler, RecursoNoEncontradoException (vacías)
    │   │   ├── usuarios/       controllers/ services/ repositories/ models/ dto/
    │   │   ├── billeteras/     controllers/ services/ repositories/ models/ dto/
    │   │   ├── movimientos/    controllers/ services/ repositories/ models/ dto/
    │   │   └── liquidaciones/  controllers/ services/ repositories/ models/ dto/
    │   └── resources/
    │       ├── application.properties
    │       ├── schema.sql      creación de tablas
    │       └── data.sql        datos semilla
    └── test/java/co/edu/uni/rodar/cuentas/
        └── ApiCrudApplicationTests.java    contexto Spring contra PostgreSQL (Testcontainers)
```
