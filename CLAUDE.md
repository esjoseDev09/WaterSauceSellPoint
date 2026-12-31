# SellPoint - Guía para Claude Code

POS para restaurante de hamburguesas y malteadas. Proyecto de práctica.

## Stack
- Spring Boot 4.1.4, Gradle Groovy, Java 21
- Paquete base: com.water.sauce.sellPoint
- Configuración en application.yml (no usar application.properties)
- Lombok disponible
- BD: PostgreSQL 17 en Docker Compose (desarrollo), Spring Data JPA y Flyway
- SellPointApplicationTests necesita la base local arriba hasta que se migre a Testcontainers
- Avance por fases y pendientes: ver README.md

## Arquitectura (hexagonal)
- domain/model: entidades y value objects, sin Spring ni JPA (no llevan anotaciones de persistencia)
- domain/enums: todas las clases enum (CategoriaProducto, Permiso, Rol, TipoServicio, TipoTicket)
- domain/service: servicios de dominio sin estado (GeneradorTickets)
- domain/exception: excepciones de dominio (base DominioException)
- domain/port: interfaces de repositorios e impresora
- application/usecase: casos de uso
- infrastructure/persistence: entidades JPA, repositorios Spring Data y mapeos hacia y desde domain/model
- infrastructure/security | external | config: adaptadores y configuración
- web/controller | dto | exception: capa REST

## Configuración y secretos
- application.yml va versionado y no contiene credenciales
- Las credenciales de la BD están en config/application-dev-secrets.yml (Spring) y en .env en la raíz (Docker Compose); ambos archivos están ignorados por git
- Plantillas versionadas: config/application-dev-secrets.example.yml y .env.example
- Spring carga los secretos con spring.config.import desde ./config/; nunca colocarlos en src/main/resources (se empaquetarían en el jar y en la imagen)
- Nunca leer, imprimir ni copiar el contenido de config/application-dev-secrets.yml ni de .env
- Esquema solo con migraciones Flyway en src/main/resources/db/migration; ddl-auto=validate
- Las migraciones aplicadas nunca se editan: se agrega una nueva (V2__, V3__...)

## Convenciones del dominio
- Lombok permitido: @Getter y @Builder. Prohibido @Setter y @Data
- @Builder va en el constructor (no en la clase) para que las validaciones se ejecuten siempre
- Records permitidos para objetos de valor inmutables sin identidad (LineaTicket, TicketImpreso)
- El id es opcional en el builder: si no viene, se genera un UUID
- Igualdad de entidades por id (@EqualsAndHashCode con solo el id incluido)
- Dinero: no usar BigDecimal fuera de Dinero (escala 2, HALF_UP); solo infrastructure/persistence puede usar valor() para mapear
- Dinero no admite montos negativos: restar() lanza excepción si el resultado sería negativo
- Tiempo: Instant más Clock inyectable; no usar LocalDateTime.now(). Las fechas se guardan en UTC; la zona horaria local (configurable) solo se aplica al imprimir y en cortes de día de reportes
- Excepciones: el dominio solo lanza las de domain/exception (ver Reglas de excepciones)

## Reglas de negocio
- Roles: ADMINISTRADOR (todo, incluye gestión de usuarios), EMPLEADO_NIVEL_1 (reportes de ventas, alta/edición/baja de productos, crear y cobrar pedidos), EMPLEADO_NIVEL_2 (crear y cobrar pedidos)
- Productos atómicos con código y categoría COCINA o BARRA; la baja es lógica (activo = false) y solo los productos activos se agregan a un pedido
- El mismo código tecleado dos veces agrega otra línea (permite notas distintas)
- ItemPedido guarda el precio unitario del momento de la venta; cambiar el precio de un producto no afecta pedidos existentes
- Pedido sin máquina de estados: se arma y se cobra en una operación; un pedido cobrado es inmutable
- Pedido tiene tipo de servicio COMER_AQUI (por defecto) o PARA_LLEVAR; se puede cambiar hasta cobrar
- Cancelar es solo limpiar la interfaz: no existe en dominio ni en BD
- Folio: lo asigna la persistencia al guardar (secuencia global de PostgreSQL); el pedido lo conserva y no lo cambia
- Tickets: cliente siempre; cocina y barra solo si hay items de esa categoría; los tres comparten folio, fecha y tipo de servicio
- Formato de impresión (en el adaptador, no en el dominio): el folio se imprime como REFERENCIA de 6 dígitos con ceros a la izquierda; el ticket de cliente muestra fecha y hora; cocina y barra muestran solo la fecha; si el pedido es para llevar, cocina y barra llevan un banner "ORDEN PARA LLEVAR"
- Reportes de ventas: resumen por producto (cantidad y total vendido) y total final, por día, mes, periodo o año
- Impresión vía agente HTTP externo en la caja (URL fija en configuración); el agente no corre en Docker

## Reglas para Claude
- No ejecutes comandos de git; los ejecuta el programador
- No modifiques archivos .gradle sin consultar
- Si un prompt contradice este archivo, avísame antes de continuar
- Respeta la estructura hexagonal; el dominio no depende de Spring
- Un paso pequeño a la vez; no adelantes fases
- Comandos de shell cortos, uno por uno
- Prohibido usar importaciones con .* (incluidas las estáticas); importa solo lo que necesites

## Reglas de pruebas
- Todo test lleva @DisplayName("Intención de la prueba")
- Nombres de test con el formato pruebaDe<Clase><Escenario>, por ejemplo pruebaDePedidoHappyPath
- JUnit 5, sin contexto de Spring para pruebas de dominio
- JaCoCo exige 100% de líneas y ramas en domain.* al correr gradlew build (check)
- Excluidos de cobertura: la clase principal, las enums y domain/exception; RolTest se mantiene aunque Rol esté excluido

## Reglas de excepciones
- El dominio solo lanza las de domain/exception: ValidacionException (dato inválido), EstadoInvalidoException (operación no permitida en el estado actual) y MontoInsuficienteException. No usar IllegalArgumentException ni IllegalStateException

## Comandos útiles (Windows)
- Base de datos: docker compose up -d | docker compose stop | docker compose down (conserva datos) | docker compose down -v (borra datos)
- Pruebas: .\gradlew.bat test
- Build completo con cobertura: .\gradlew.bat clean build
- Ejecutar: .\gradlew.bat bootRun (requiere la base arriba)
- Reporte de cobertura: build\reports\jacoco\test\html\index.html