# SellPoint - Guía para Claude Code

POS para restaurante de hamburguesas y malteadas. Proyecto de práctica.

## Stack
- Spring Boot 4.1.1, Gradle Groovy, Java 21
- Paquete base: com.water.sauce.sellPoint
- Configuración en application.properties (no usar .yml)
- BD (Fase 2, aún no): PostgreSQL + Flyway + Spring Data JPA

## Arquitectura (hexagonal)
- domain/model: entidades puras, sin anotaciones de Spring ni JPA
- domain/port: interfaces (repositorios, ImpresoraTickets)
- application/usecase: casos de uso
- infrastructure/persistence | security | external | config: adaptadores
- web/controller | dto | exception: capa REST

## Reglas de negocio
- Roles: ADMINISTRADOR, EMPLEADO_NIVEL_1, EMPLEADO_NIVEL_2
- Productos atómicos con código, categoría COCINA o BARRA
- Pedido sin máquina de estados: se arma por código y se cobra en una operación
- Al cobrar: ticket cliente siempre; cocina y barra si hay items de esa categoría
- Impresión vía agente HTTP externo (URL fija en config)

## Reglas para Claude
- No ejecutes comandos de git; los ejecuta el programador
- No modifiques archivos .gradle sin consultar
- Respeta la estructura hexagonal; el dominio no depende de Spring
- Un paso pequeño a la vez; no adelantes fases
- Comandos de shell cortos, uno por uno
- Al momento de hacer importaciones esta prohibido el uso de .* solo importa las dependencias que necesites.

## Reglas de testing
- Los test siempre deben de tener un @DisplayName("Intencion de la prueba")
- Al nombrar los test siempre deben de tener el formato "pruebaDePedidoHappyPath"