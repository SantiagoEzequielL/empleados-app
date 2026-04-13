# Empleados App

Aplicación web Java EE para la **gestión de empleados**: permite listar, registrar y eliminar empleados a través de una interfaz gráfica y una API REST.

## Tabla de contenidos

1. [Descripción general](#descripción-general)
2. [Arquitectura](#arquitectura)
3. [Stack tecnológico](#stack-tecnológico)
4. [Prerrequisitos](#prerrequisitos)
5. [Compilar y empaquetar](#compilar-y-empaquetar)
6. [Despliegue en Tomcat](#despliegue-en-tomcat)
7. [Acceso a la aplicación](#acceso-a-la-aplicación)
8. [Referencia de la API REST](#referencia-de-la-api-rest)
9. [Reglas de negocio y validaciones](#reglas-de-negocio-y-validaciones)
10. [Pruebas manuales con curl](#pruebas-manuales-con-curl)
11. [Pruebas con Postman](#pruebas-con-postman)
12. [Persistencia de datos](#-persistencia-de-datos)

---

## Descripción general

`empleados-app` es una aplicación web empaquetada como **WAR** que expone:

- Una **interfaz HTML/JS** en `/` para operar el CRUD de forma visual.
- Una **API REST JSON** en `/api/empleados` consumida por la misma interfaz.

Cada empleado posee: nombre, apellido, RUT/DNI, cargo, salario base, bono y descuentos. La aplicación calcula y muestra el **salario líquido** (`salarioBase + bono − descuentos`).

---

## Arquitectura

```
Navegador / curl
      │
      ▼
EmpleadoServlet          ← capa HTTP  (javax.servlet)
      │
      ▼
EmpleadoService          ← capa de negocio y validaciones
      │
      ▼
EmpleadoDAO / IEmpleadoDAO  ← capa de acceso a datos (JDBC)
      │
      ▼
H2 Database (archivo)    ← base de datos embebida con persistencia en disco
```

---

## Stack tecnológico

| Componente       | Versión  |
|------------------|----------|
| Java             | 8        |
| Maven            | 3.6+     |
| Servlet API      | 3.1      |
| Apache Tomcat    | 9 / 10   |
| H2 Database      | 1.4.200  |
| Gson             | 2.8.6    |
| SLF4J + Simple   | 1.7.30   |

---

## Prerrequisitos

Asegúrese de tener instalado y disponible en el `PATH`:

| Herramienta     | Versión mínima | Verificar con          |
|-----------------|----------------|------------------------|
| JDK             | 8              | `java -version`        |
| Maven           | 3.6            | `mvn -version`         |
| Apache Tomcat   | 9.0 ó 10.x     | `catalina.sh version`  |

> **Windows**: en PowerShell puede verificar con `java -version`, `mvn -version` y `& "$env:CATALINA_HOME\bin\version.bat"`.

---

## Compilar y empaquetar

Desde la raíz del proyecto (donde está el `pom.xml`):

```bash
mvn clean package
```

Maven generará el artefacto en:

```
target/empleados-app-1.0-SNAPSHOT.war
```

Para omitir la ejecución de tests (directorio vacío por ahora):

```bash
mvn clean package -DskipTests
```

---

## Despliegue en Tomcat

### Opción A — Nombre original (contexto largo)

Copie el WAR directamente a la carpeta `webapps/` de Tomcat:

```bash
# Linux / macOS
cp target/empleados-app-1.0-SNAPSHOT.war $CATALINA_HOME/webapps/

# Windows (PowerShell)
Copy-Item target\empleados-app-1.0-SNAPSHOT.war "$env:CATALINA_HOME\webapps\"
```

La aplicación estará disponible en:
`http://localhost:8080/empleados-app-1.0-SNAPSHOT/`

### Opción B — Alias recomendado (contexto corto) ✅

Renombre el WAR antes de copiarlo para obtener una URL más limpia:

```bash
# Linux / macOS
cp target/empleados-app-1.0-SNAPSHOT.war $CATALINA_HOME/webapps/empleados-app.war

# Windows (PowerShell)
Copy-Item target\empleados-app-1.0-SNAPSHOT.war "$env:CATALINA_HOME\webapps\empleados-app.war"
```

La aplicación estará disponible en:
`http://localhost:8080/empleados-app/`

> **Los ejemplos del resto de este documento usan la Opción B** (`/empleados-app`).

### Iniciar / detener Tomcat

```bash
# Linux / macOS
$CATALINA_HOME/bin/startup.sh
$CATALINA_HOME/bin/shutdown.sh

# Windows (PowerShell)
& "$env:CATALINA_HOME\bin\startup.bat"
& "$env:CATALINA_HOME\bin\shutdown.bat"
```

Tomcat desplegará automáticamente el WAR al iniciarse o al detectar el archivo en `webapps/`.

---

## Acceso a la aplicación

| Recurso              | URL                                           |
|----------------------|-----------------------------------------------|
| Interfaz web         | http://localhost:8080/empleados-app/          |
| API — listar         | http://localhost:8080/empleados-app/api/empleados |
| API — crear          | http://localhost:8080/empleados-app/api/empleados |
| API — eliminar por ID| http://localhost:8080/empleados-app/api/empleados/{id} |

---

## Referencia de la API REST

### `GET /api/empleados`

Retorna la lista completa de empleados en formato JSON.

- **Respuesta exitosa** `200 OK`

```json
[
  {
    "id": 1,
    "nombre": "Juan",
    "apellido": "Pérez",
    "rut": "12345678-9",
    "cargo": "Desarrollador",
    "salarioBase": 900000,
    "bono": 100000,
    "descuentos": 50000
  }
]
```

- **Error de servidor** `500 Internal Server Error`

```json
{ "error": "Error al obtener los empleados." }
```

---

### `POST /api/empleados`

Crea un nuevo empleado. El cuerpo debe ser JSON con `Content-Type: application/json`.

**Campos del body:**

| Campo         | Tipo   | Obligatorio | Descripción                        |
|---------------|--------|-------------|------------------------------------|
| `nombre`      | string | ✅           | Nombre del empleado                |
| `apellido`    | string | ✅           | Apellido del empleado              |
| `rut`         | string | ✅           | RUT/DNI único (ej. `12.345.678-9`) |
| `cargo`       | string | ✅           | Cargo o puesto                     |
| `salarioBase` | number | ✅           | Salario base ≥ 400 000             |
| `bono`        | number | ❌           | Bono (default 0)                   |
| `descuentos`  | number | ❌           | Descuentos (default 0)             |

- **Respuesta exitosa** `201 Created` — devuelve el objeto creado con su `id` asignado.
- **Validación fallida** `400 Bad Request`

```json
{
  "mensaje": "Datos inválidos. Se encontraron errores de validación.",
  "errores": [
    "El salario base no puede ser menor a $400.000 (recibido: $300000).",
    "El bono no puede superar el 50% del salario base ($200000)."
  ]
}
```

- **Error de servidor** `500 Internal Server Error`

---

### `DELETE /api/empleados/{id}`

Elimina el empleado con el `id` indicado en la URL.

- **Respuesta exitosa** `200 OK`

```json
{ "mensaje": "Empleado con ID 1 eliminado correctamente." }
```

- **No encontrado** `404 Not Found`

```json
{ "error": "No se pudó eliminar empleado con ID 1." }
```

- **ID inválido** `400 Bad Request`

```json
{ "error": "El ID proporcionado no es válido." }
```

---

## Reglas de negocio y validaciones

Estas reglas son aplicadas por `EmpleadoService` en el servidor:

| Regla                         | Detalle                                                  |
|-------------------------------|----------------------------------------------------------|
| Campos obligatorios           | `nombre`, `apellido`, `rut`, `cargo` no pueden ser vacíos |
| Salario mínimo                | `salarioBase` ≥ **$400.000**                             |
| Bono máximo                   | `bono` ≤ **50 %** del `salarioBase`                      |
| Bono no negativo              | `bono` ≥ 0                                               |
| Descuentos no negativos       | `descuentos` ≥ 0                                         |
| Descuentos máximos            | `descuentos` ≤ `salarioBase`                             |
| RUT único                     | No pueden existir dos empleados con el mismo `rut`       |

> La interfaz web también valida el **formato del RUT chileno** (dígito verificador) antes de enviar la solicitud al servidor.

---

## Pruebas manuales con curl

> Sustituya `empleados-app` por `empleados-app-1.0-SNAPSHOT` si desplegó con el nombre original.

### 1. Listar empleados

```bash
curl -s http://localhost:8080/empleados-app/api/empleados
```

Respuesta esperada (lista vacía al inicio):

```json
[]
```

---

### 2. Crear un empleado válido

```bash
curl -s -X POST http://localhost:8080/empleados-app/api/empleados \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Ana",
    "apellido": "González",
    "rut": "12345678-9",
    "cargo": "Analista",
    "salarioBase": 800000,
    "bono": 100000,
    "descuentos": 50000
  }'
```

Respuesta esperada `201 Created`:

```json
{
  "id": 1,
  "nombre": "Ana",
  "apellido": "González",
  "rut": "12345678-9",
  "cargo": "Analista",
  "salarioBase": 800000.0,
  "bono": 100000.0,
  "descuentos": 50000.0
}
```

---

### 3. Crear un empleado con datos inválidos

```bash
curl -s -X POST http://localhost:8080/empleados-app/api/empleados \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "",
    "apellido": "Test",
    "rut": "12345678-9",
    "cargo": "QA",
    "salarioBase": 100000,
    "bono": 999999,
    "descuentos": -500
  }'
```

Respuesta esperada `400 Bad Request`:

```json
{
  "mensaje": "Datos inválidos. Se encontraron errores de validación.",
  "errores": [
    "El campo 'nombre' es obligatorio.",
    "El salario base no puede ser menor a $400.000 (recibido: $100000).",
    "El bono no puede superar el 50% del salario base ($50000).",
    "Los descuentos no pueden ser negativos."
  ]
}
```

---

### 4. Intentar registrar un RUT duplicado

```bash
# (Ejecutar después del paso 2)
curl -s -X POST http://localhost:8080/empleados-app/api/empleados \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Pedro",
    "apellido": "Soto",
    "rut": "12345678-9",
    "cargo": "Desarrollador",
    "salarioBase": 700000
  }'
```

Respuesta esperada `400 Bad Request`:

```json
{
  "mensaje": "Datos inválidos. Se encontraron errores de validación.",
  "errores": [
    "El RUT/DNI '12345678-9' ya está registrado."
  ]
}
```

---

### 5. Eliminar un empleado

```bash
curl -s -X DELETE http://localhost:8080/empleados-app/api/empleados/1
```

Respuesta esperada `200 OK`:

```json
{ "mensaje": "Empleado con ID 1 eliminado correctamente." }
```

---

### 6. Eliminar un empleado inexistente

```bash
curl -s -X DELETE http://localhost:8080/empleados-app/api/empleados/999
```

Respuesta esperada `404 Not Found`:

```json
{ "error": "No se pudó eliminar empleado con ID 999." }
```

---

### 7. Listar empleados después de las operaciones

```bash
curl -s http://localhost:8080/empleados-app/api/empleados
```

---

## Pruebas con Postman

1. Importe una nueva colección en Postman.
2. Cree las siguientes peticiones:

| Método   | URL                                                       | Body (JSON)                                   |
|----------|-----------------------------------------------------------|-----------------------------------------------|
| `GET`    | `http://localhost:8080/empleados-app/api/empleados`       | —                                             |
| `POST`   | `http://localhost:8080/empleados-app/api/empleados`       | Ver estructura de campos en la tabla anterior |
| `DELETE` | `http://localhost:8080/empleados-app/api/empleados/{{id}}`| —                                             |

3. Para las peticiones `POST`, configure el header `Content-Type: application/json`.
4. Use la variable de colección `{{id}}` y asígnela con el `id` retornado en la respuesta del `POST`.

---

## 💾 Persistencia de datos

La aplicación usa **H2 en modo archivo**. Los datos se guardan en disco y sobreviven reinicios de Tomcat.

La configuración JDBC activa es:

```
jdbc:h2:file:./data/empleadosdb;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE
```

- ✅ La base de datos se crea automáticamente al primer arranque, **sin configuración externa**.
- ✅ Los datos **persisten** entre reinicios de Tomcat.
- 📁 Los archivos se generan en el directorio de trabajo de Tomcat:
  `$CATALINA_HOME/bin/data/empleadosdb.mv.db`

> Para resetear completamente la base de datos, detenga Tomcat, elimine el archivo
> `$CATALINA_HOME/bin/data/empleadosdb.mv.db` y vuelva a iniciar Tomcat.

### Volver a in-memory (opcional)

Si prefiere que los datos **no persistan**, edite `DatabaseManager.java` y cambie la URL a:

```java
// H2 en memoria — los datos se pierden al detener Tomcat
private static final String JDBC_URL = "jdbc:h2:mem:empleadosdb;DB_CLOSE_DELAY=-1";
```

### Migrar a una base de datos externa (opcional)

```java
// MySQL / MariaDB (requiere agregar el driver en pom.xml y crear la BD)
private static final String JDBC_URL = "jdbc:mysql://localhost:3306/empleadosdb";

// PostgreSQL (requiere agregar el driver en pom.xml y crear la BD)
private static final String JDBC_URL = "jdbc:postgresql://localhost:5432/empleadosdb";
```

---

## Estructura del proyecto

```
empleados-app/
├── pom.xml
└── src/
    └── main/
        ├── java/com/empresa/
        │   ├── dao/
        │   │   ├── IEmpleadoDAO.java       # Contrato del repositorio
        │   │   └── EmpleadoDAO.java        # Implementación JDBC + H2
        │   ├── model/
        │   │   └── Empleado.java           # Entidad de dominio
        │   ├── service/
        │   │   ├── EmpleadoService.java    # Lógica de negocio y validaciones
        │   │   └── ResultadoServicio.java  # Wrapper de respuesta del servicio
        │   ├── servlet/
        │   │   └── EmpleadoServlet.java    # Controlador HTTP REST
        │   └── util/
        │       └── DatabaseManager.java   # Singleton de conexión H2
        └── webapp/
            ├── index.html                  # Interfaz web (HTML + JS vanilla)
            └── WEB-INF/
                └── web.xml                 # Configuración del Servlet
```

