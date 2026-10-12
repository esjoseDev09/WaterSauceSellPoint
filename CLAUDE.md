# SellPoint - Guía para Claude Code

> **Fecha de última actualización:** 2026-10-11

## Resumen del Proyecto

**SellPoint** es una aplicación de punto de venta (POS) desarrollada con Java Spring. Este documento establece convenciones, estructura del proyecto y cómo trabajar con él.

## Estructura del Proyecto

```
sellPoint/
├── src/
│   ├── main/
│   │   ├── java/com/sellpoint/
│   │   │   ├── controller/      # Controladores REST
│   │   │   ├── service/         # Lógica de negocio
│   │   │   ├── repository/      # Acceso a datos
│   │   │   ├── model/           # Entidades JPA
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── config/          # Configuración de Spring
│   │   │   └── exception/       # Excepciones personalizadas
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application-dev.properties
│   │       └── templates/       # (si usa Thymeleaf)
│   └── test/
│       ├── java/com/sellpoint/
│       └── resources/
├── build.gradle              # Configuración de Gradle
├── .gitignore               # Ignorados de Git
├── CLAUDE.md                # Este archivo
└── README.md                # Documentación general
```

## Stack Tecnológico

- **Framework:** Spring Boot 4.x
- **Build Tool:** Gradle
- **JDK:** Java 21+
- **Base de Datos:** (especificar: PostgreSQL, MySQL, H2, etc.)
- **Testing:** JUnit 5 + Mockito

## Convenciones de Código

### Nomenclatura
- **Classes:** PascalCase (ej: `SalesController`, `ProductService`)
- **Methods:** camelCase (ej: `getSalesById()`, `calculateTotal()`)
- **Constants:** UPPER_SNAKE_CASE (ej: `MAX_TRANSACTION_AMOUNT`)
- **Packages:** lowercase (ej: `com.sellpoint.controller`)

### Estructura de Capas

1. **Controller:** Maneja peticiones HTTP, valida entrada básica
2. **Service:** Lógica de negocio, validaciones complejas, transacciones
3. **Repository:** Acceso a datos, operaciones CRUD
4. **Model/Entity:** Mapeo a base de datos con JPA
5. **DTO:** Transferencia de datos en APIs REST

### Ejemplo de Implementación

Para agregar una nueva funcionalidad:

```java
// 1. Entity (model/Sale.java)
@Entity
@Table(name = "sales")
public class Sale { }

// 2. Repository (repository/SaleRepository.java)
@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {
    List<Sale> findByDateBetween(LocalDate start, LocalDate end);
}

// 3. Service (service/SaleService.java)
@Service
public class SaleService {
    private final SaleRepository saleRepository;
    // Business logic
}

// 4. Controller (controller/SaleController.java)
@RestController
@RequestMapping("/api/sales")
public class SaleController {
    private final SaleService saleService;
    // REST endpoints
}

// 5. Test (test/SaleServiceTest.java)
@SpringBootTest
public class SaleServiceTest {
    // Tests unitarios e integración
}
```

## Pautas para Claude

### Cuando edites código:
- ✅ Respeta la estructura de capas
- ✅ Usa DTOs para respuestas de API
- ✅ Incluye validaciones en Service (no en Controller)
- ✅ Escribe tests para lógica de negocio crítica
- ❌ No añadas comentarios obvios
- ❌ No modifiques `.gradle` sin consultar
- ❌ No ejecutes ningun comando de git sin consultar, todos los comandos de git seran ejecutados por el programador

### Commits

### Testing
- Usa `@SpringBootTest` para pruebas de integración
- Usa `@WebMvcTest` para testear controllers
- Moquea repositorios en tests de service

## Bases de Datos

### Propiedades de Conexión
Configura en `application-dev.properties`:
```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driverClassName=org.h2.Driver
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=update
```

### Migraciones
- (Si usas Flyway o Liquibase: describe cómo agregar migraciones)
- Los cambios de esquema deben documentarse

## Variables de Entorno

Crea `.env.local` (no comittear):
```
DB_URL=jdbc:postgresql://localhost:5432/sellpoint
DB_USER=admin
DB_PASSWORD=****
SECURITY_SECRET_KEY=****
```

## Problemas Comunes

### Puerto en uso
```bash
# Si el puerto 8080 está ocupado:
./gradlew bootRun --args='--server.port=8081'
```

### Regenerar base de datos
```bash
# Limpia y reconstruye:
./gradlew clean build -x test
```

## Recursos Útiles

- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Gradle Documentation](https://docs.gradle.org/)

## Contacto / Más Info

- Responsable: Jose Casal
- Última revisión: 2026-10-11

---

**Nota:** Actualiza este archivo conforme el proyecto evolucione. Incluye decisiones arquitectónicas importantes, limitaciones conocidas y patrones recurrentes.
