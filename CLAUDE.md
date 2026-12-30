# SellPoint - Guía para Claude Code

POS para restaurante de hamburguesas y malteadas. Proyecto de práctica.

## Stack
- Spring Boot 4.1.1, Gradle Groovy, Java 21
- Paquete base: com.water.sauce.sellPoint
- Configuración en application.properties (no usar .yml)
- Lombok disponible. BD (PostgreSQL + Flyway + JPA) llega en una fase posterior

## Arquitectura (hexagonal)
- domain/model: entidades y value objects, sin Spring ni JPA (no llevan anotaciones de persistencia)
- infrastructure/persistence | security | external | config: adaptadores; persistence contiene las entidades JPA y los repositorios, que se mapean hacia y desde domain/model
- domain/enums: todas las clases enum (CategoriaProducto, Permiso, Rol, TipoServicio, TipoTicket)
- domain/service: servicios de dominio sin estado (GeneradorTickets)
- domain/exception: excepciones de dominio (base DominioException)
- domain/port: interfaces (repositorios, impresora)
- application/usecase: casos de uso
- infrastructure/persistence | security | external | config: adaptadores
- web/controller | dto | exception: capa REST

## Convenciones del dominio
- Lombok permitido: @Getter y @Builder. Prohibido @Setter y @Data
- @Builder va en el constructor (no en la clase) para que las validaciones se ejecuten siempre
- El id es opcional en el builder: si no viene, se genera un UUID
- Igualdad de entidades por id (@EqualsAndHashCode con solo el id incluido)
- Dinero: nunca usar BigDecimal fuera de Dinero (escala 2, HALF_UP)
- Tiempo: Instant más Clock inyectable; no usar LocalDateTime.now()
- Excepciones: por ahora estándar de Java; en la Fase 1.5 se migran a excepciones de dominio
- Pedido tiene tipo de servicio COMER_AQUI (por defecto) o PARA_LLEVAR; se puede cambiar hasta cobrar
- El folio se imprime como REFERENCIA de 6 dígitos con ceros a la izquierda (formato en el adaptador, no en el dominio)
- Cocina y barra muestran solo la fecha; el ticket de cliente muestra fecha y hora

## Reglas de negocio
- Roles: ADMINISTRADOR, EMPLEADO_NIVEL_1, EMPLEADO_NIVEL_2
- Productos atómicos con código y categoría COCINA o BARRA
- El mismo código tecleado dos veces agrega otra línea (permite notas distintas)
- Pedido sin máquina de estados: se arma y se cobra en una operación; cobrado es inmutable
- Cancelar es solo limpiar la interfaz: no existe en dominio ni en BD
- Tickets: cliente siempre; cocina y barra solo si hay items de esa categoría; los tres llevan el mismo folio
- Impresión vía agente HTTP externo (URL fija en config)
- Dinero no admite montos negativos: restar() lanza excepción si el resultado sería negativo

## Reglas para Claude
- No ejecutes comandos de git; los ejecuta el programador
- No modifiques archivos .gradle sin consultar
- Si un prompt contradice este archivo, avísame antes de continuar
- Respeta la estructura hexagonal; el dominio no depende de Spring
- Un paso pequeño a la vez; no adelantes fases
- Comandos de shell cortos, uno por uno
- Al momento de hacer importaciones esta prohibido el uso de .* solo importa las dependencias que necesites.

## Reglas de pruebas
- Los test siempre deben de tener un @DisplayName("Intencion de la prueba")
- Al nombrar los test siempre deben de tener el formato "pruebaDePedidoHappyPath"
- JUnit 5, sin contexto de Spring para pruebas de dominio
- Meta de cobertura: ~100% en domain; más flexible en el resto

## Reglas de excepciones
- El dominio solo lanza las de domain/exception: ValidacionException (dato inválido), EstadoInvalidoException (operación no permitida en el estado actual) y MontoInsuficienteException. No usar IllegalArgumentException ni IllegalStateException
