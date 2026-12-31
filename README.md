# SellPoint - Sistema POS para Restaurante

Sistema de Punto de Venta (POS) para un restaurante de hamburguesas y malteadas, desarrollado con **Spring Boot 4.1.4**, **Java 21** y **PostgreSQL**. Es un proyecto de práctica.

## 📋 Descripción

**SellPoint** gestiona:
- **Productos**: hamburguesas, malteadas y más (categorías COCINA y BARRA), con baja lógica.
- **Usuarios**: tres roles con permisos definidos.
- **Pedidos**: se arman por código de producto y se cobran en una sola operación.
- **Tickets**: de cliente, de cocina y de barra, con un folio compartido.
- **Impresión**: a través de un agente HTTP externo instalado en la caja.
- **Reportes de ventas**: resumen por producto y total, por día, mes, periodo o año.

> La interfaz de usuario aún no está definida; el diseño se incorporará más adelante.

## 🏗️ Arquitectura

Arquitectura **hexagonal**: el dominio no depende de Spring ni de JPA.

```
src/main/java/com/water/sauce/sellPoint/
├── domain/
│   ├── model/          # Entidades y value objects (Producto, Usuario, Pedido, Dinero, tickets...)
│   ├── enums/          # CategoriaProducto, Permiso, Rol, TipoServicio, TipoTicket
│   ├── service/        # Servicios de dominio sin estado (GeneradorTickets)
│   ├── exception/      # Excepciones de dominio (base DominioException)
│   └── port/           # Interfaces: repositorios, impresora
├── application/
│   └── usecase/        # Casos de uso
├── infrastructure/
│   ├── persistence/    # Entidades JPA, repositorios y mapeos hacia el dominio
│   ├── security/       # Autenticación y autorización
│   ├── external/       # Servicios externos (agente de impresión)
│   └── config/         # Configuración de Spring
└── web/
    ├── controller/     # Endpoints REST
    ├── dto/            # Objetos de transferencia
    └── exception/      # Manejadores de excepciones

config/                 # Secretos locales (ignorados por git) y plantillas
docker-compose.yml      # PostgreSQL para desarrollo
```

Las entidades JPA vivirán en `infrastructure/persistence` y se mapearán hacia y desde `domain/model`; las clases de dominio no llevan anotaciones de persistencia.

## 🛠️ Stack Tecnológico

| Componente | Detalle |
|-----------|---------|
| **Spring Boot** | 4.1.4 |
| **Java** | 21 |
| **Build** | Gradle (wrapper incluido) |
| **Base de datos** | PostgreSQL 17 (Docker Compose en desarrollo) |
| **Persistencia** | Spring Data JPA y Flyway (migraciones) |
| **Utilidades** | Lombok |
| **Pruebas** | JUnit 5, JaCoCo (cobertura); Testcontainers previsto para la persistencia |

## 📦 Dominio

### Enums
- **`CategoriaProducto`**: COCINA, BARRA
- **`TipoServicio`**: COMER_AQUI (por defecto), PARA_LLEVAR
- **`TipoTicket`**: CLIENTE, COCINA, BARRA
- **`Permiso`** y **`Rol`**: matriz de permisos por rol

### Modelo
- **`Producto`**: código, nombre, precio, categoría y estado activo (baja lógica).
- **`Usuario`**: nombre, username, hash de contraseña, rol y estado activo.
- **`Pedido`**: creador, fecha, tipo de servicio, líneas, monto recibido y folio. Sin estados: un pedido cobrado es inmutable.
- **`ItemPedido`**: producto, cantidad, nota y precio unitario del momento de la venta.
- **`Dinero`**: value object sobre `BigDecimal` (escala 2, redondeo HALF_UP, sin montos negativos).
- **`LineaTicket`** y **`TicketImpreso`**: tickets ya armados, inmutables.
- **`GeneradorTickets`** (servicio): construye los tickets de un pedido cobrado.

### Excepciones de dominio
`ValidacionException` (dato inválido), `EstadoInvalidoException` (operación no permitida en el estado actual) y `MontoInsuficienteException`, todas bajo `DominioException`.

## 🔐 Roles y Permisos

| Rol | Permisos |
|-----|----------|
| **ADMINISTRADOR** | Todos, incluida la gestión de usuarios |
| **EMPLEADO_NIVEL_1** | Ver reportes de ventas, crear/editar/eliminar productos, crear y cobrar pedidos |
| **EMPLEADO_NIVEL_2** | Crear y cobrar pedidos |

## 🧾 Flujo de pedido y tickets

1. El empleado captura productos por código; cada código agrega una línea (cantidad 1, editable), y la misma línea puede llevar una nota ("sin mayonesa").
2. Elige si el pedido es para comer ahí o para llevar.
3. Captura el monto recibido; al cobrar se calcula el cambio.
4. Se guarda el pedido, la persistencia asigna el **folio** y se generan los tickets.
5. Cancelar solo limpia la pantalla: no existe en el dominio ni en la base de datos.

| Ticket | Cuándo se genera | Contenido |
|--------|------------------|-----------|
| **Cliente** | Siempre | Encabezado del negocio, fecha y hora, REFERENCIA, líneas con su importe, subtotal, IVA 0.00, total, pago y cambio |
| **Cocina** | Si hay productos de COCINA | REFERENCIA, fecha, líneas "cantidad nombre" y notas |
| **Barra** | Si hay productos de BARRA | REFERENCIA, fecha, líneas "cantidad nombre" y notas |

- Los tres comparten el mismo folio, que se imprime como **REFERENCIA** de 6 dígitos (por ejemplo `043724`).
- En pedidos **para llevar**, los tickets de cocina y barra llevan el banner "ORDEN PARA LLEVAR".
- El formato de impresión es responsabilidad del adaptador; el dominio solo entrega los datos. Las fechas se guardan en UTC y se muestran en la zona horaria local configurable.

## 🚀 Inicio Rápido

### Requisitos
- JDK 21
- Docker Desktop (con Docker Compose)

### 1. Credenciales locales

Los archivos con credenciales **no se suben a git**. Se crean a partir de las plantillas, con los mismos valores en ambos:

```bash
copy .env.example .env
copy config\application-dev-secrets.example.yml config\application-dev-secrets.yml
```

Edita los dos archivos nuevos y reemplaza los valores de usuario y contraseña.

### 2. Base de datos

```bash
docker compose up -d
docker ps
```

Espera a que `sellpoint-db` aparezca como `healthy`.

### 3. Ejecutar la aplicación

```bash
gradlew.bat bootRun
```

Arranca en `http://localhost:8080`. Los endpoints llegan en la Fase 3.

## 🗄️ Base de datos

| Comando | Efecto |
|---------|--------|
| `docker compose up -d` | Levanta PostgreSQL en segundo plano |
| `docker compose stop` / `start` | Apaga y enciende conservando los datos |
| `docker compose down` | Elimina el contenedor; **conserva** el volumen de datos |
| `docker compose down -v` | Elimina también el volumen: **borra los datos** |
| `docker logs sellpoint-db` | Muestra el log de PostgreSQL |

Cliente sugerido: DBeaver (host `localhost`, puerto `5432`, base `sellpoint`).

## ⚙️ Configuración y secretos

- `src/main/resources/application.yml` va versionado y **no** contiene credenciales.
- Usuario y contraseña de la base están en `config/application-dev-secrets.yml` (lo lee Spring) y en `.env` (lo lee Docker Compose). Ambos están en `.gitignore`.
- Las plantillas versionadas son `config/application-dev-secrets.example.yml` y `.env.example`.
- Los secretos nunca deben ir en `src/main/resources`, porque se empaquetarían en el jar y en la imagen de Docker.
- El esquema solo cambia con migraciones Flyway (`src/main/resources/db/migration`); las ya aplicadas no se editan.

## 🧪 Pruebas y cobertura

```bash
gradlew.bat test           # solo pruebas
gradlew.bat clean build    # pruebas + verificación de cobertura
```

- Una clase de pruebas por cada clase del dominio, con JUnit 5 y sin contexto de Spring.
- **JaCoCo exige 100% de líneas y ramas en `domain.*`** al ejecutar `build`/`check`. Quedan fuera la clase principal, las enums y el paquete `exception`.
- Reporte HTML: `build\reports\jacoco\test\html\index.html`

Formato de las pruebas:

```java
@Test
@DisplayName("Descripción clara de la intención de la prueba")
void pruebaDePedidoHappyPath() {
    // Arrange, Act, Assert
}
```

## 🔄 Fases de Desarrollo

### ✅ Fase 0: Esqueleto
- [x] Proyecto Spring Boot, estructura hexagonal de paquetes

### ✅ Fase 1: Dominio
- [x] Enums, `Producto`, `Usuario`, `Pedido`, `ItemPedido`
- [x] `Dinero`, fechas con `Instant`/`Clock`, folio y tipo de servicio
- [x] Generación de tickets (cliente, cocina, barra)
- [x] Pruebas unitarias y regla de cobertura con JaCoCo

### ✅ Fase 1.5: Excepciones de dominio
- [x] `ValidacionException`, `EstadoInvalidoException`, `MontoInsuficienteException`

### 🔄 Fase 2: Persistencia (en curso)
- [x] 2.1 PostgreSQL en Docker Compose, dependencias y conexión con secretos fuera de git
- [ ] 2.2 Esquema con Flyway (`V1__init.sql`)
- [ ] 2.3 Entidades JPA, mapeos y repositorios Spring Data
- [ ] 2.4 Puertos de dominio (`domain/port`) y adaptadores
- [ ] 2.5 Pruebas de integración con Testcontainers

### 🌐 Fase 3: Productos (API REST)
- [ ] Casos de uso y endpoints de alta, edición, baja y consulta de productos

### 🔒 Fase 4: Usuarios y seguridad
- [ ] Gestión de usuarios, autenticación JWT y autorización por rol

### 🧾 Fase 5: Pedidos
- [ ] Registrar y cobrar pedidos, asignación de folio, tickets

### 📊 Fase 6: Reportes
- [ ] Resumen de ventas por producto y total, por periodo

### 🖨️ Fase 7: Impresión
- [ ] Puerto y adaptador HTTP hacia el agente de impresión de la caja

### 🐳 Fase 8: Dockerización completa
- [ ] `Dockerfile` de la aplicación y Compose con aplicación y base