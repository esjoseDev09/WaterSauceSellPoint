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

- **Framework:** Spring Boot 4.1.1
- **Build Tool:** Gradle
- **JDK:** Java 21
- **Dependencias principales:**
  - `spring-boot-starter-webmvc` - Construcción de APIs REST
  - `spring-boot-starter-validation` - Validaciones de entrada (Bean Validation)
  - `lombok` - Reducción de boilerplate (getters, setters, constructores, logs)
- **Testing:** JUnit 5 (JUnit Platform)
- **Base de Datos:** (por configurar - sin dependencia JPA aún)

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
- Usa mensaje descriptivo en imperativo: "Agregar validación de transacciones"
- Si es bug fix: "Corregir cálculo de descuentos en carrito"
- Si es feature: "Implementar reportes de ventas por período"

### Testing
- Usa `@SpringBootTest` para pruebas de integración
- Usa `@WebMvcTest` para testear controllers
- Moquea repositorios en tests de service

## Bases de Datos

**Estado actual:** No hay dependencia de persistencia configurada aún.

### Cuando se agregue BD
1. Agregar dependencia en `build.gradle`:
   ```gradle
   implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
   // Luego elegir: 'com.h2database:h2', 'org.postgresql:postgresql', 'mysql:mysql-connector-java'
   ```

2. Configurar en `application-dev.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/sellpoint
   spring.datasource.username=admin
   spring.datasource.password=****
   spring.jpa.hibernate.ddl-auto=update
   spring.jpa.database-platform=org.hibernate.dialect.PostgreSQL10Dialect
   ```

### Migraciones
- (Será necesario elegir: Flyway o Liquibase)
- Los cambios de esquema deben documentarse en carpeta `migrations/`

## Variables de Entorno

Crea `application-local.properties` (no comittear - ya en .gitignore):
```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/sellpoint
spring.datasource.username=admin
spring.datasource.password=****

# Logging
logging.level.root=INFO
logging.level.com.water.sauce=DEBUG
```

Actívalo con:
```bash
./gradlew bootRun --args='--spring.profiles.active=local'
```

## Comandos Útiles

### Desarrollo
```bash
# Ejecutar la aplicación
./gradlew bootRun

# Ejecutar con perfil específico
./gradlew bootRun --args='--spring.profiles.active=dev'

# Puerto personalizado
./gradlew bootRun --args='--server.port=8081'
```

### Build & Testing
```bash
# Compilar
./gradlew build

# Compilar sin tests
./gradlew build -x test

# Ejecutar solo tests
./gradlew test

# Limpiar y reconstruir
./gradlew clean build
```

## Problemas Comunes

### Build fallido por Gradle
- Ejecuta `./gradlew clean` antes de `./gradlew build`
- Si persiste, elimina carpeta `.gradle/` y vuelve a intentar

### Puerto 8080 ocupado
```bash
./gradlew bootRun --args='--server.port=8081'
```

## Recursos Útiles

- [Spring Boot 4.1 Docs](https://spring.io/projects/spring-boot)
- [Spring Validation](https://spring.io/guides/gs/validating-form-input/)
- [Lombok Documentation](https://projectlombok.org/)
- [Gradle Documentation](https://docs.gradle.org/)
- [Java 21 Features](https://docs.oracle.com/en/java/javase/21/)

## Contacto / Más Info

- Responsable: Jose Casal
- Última actualización: 2026-10-11
- Package base: `com.water.sauce`

## Notas Importantes

- **Sin BD aún:** El proyecto está en fase inicial, agregar dependencia JPA cuando sea necesario
- **Lombok activo:** Usa `@Data`, `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@Slf4j`
- **Validaciones:** Implementar con `@Valid` y anotaciones de Bean Validation (`@NotNull`, `@Size`, etc.)
- **Controllers:** Solo en webmvc actual, sin seguridad Spring Security configurada

---

**Nota:** Actualiza este archivo conforme el proyecto evolucione. Incluye decisiones arquitectónicas importantes, limitaciones conocidas y patrones recurrentes.
