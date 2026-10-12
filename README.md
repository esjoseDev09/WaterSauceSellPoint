# SellPoint - Sistema POS para Restaurante

Sistema de Punto de Venta (POS) para restaurante local, desarrollado con **Spring Boot 4.1.1** y **Java 21**.

## 📋 Descripción

**SellPoint** es una aplicación web que permite gestionar:
- **Productos**: Hamburguesas, malteadas y más (categorías: COCINA, BARRA)
- **Usuarios**: Con roles y permisos granulares
- **Pedidos**: Creación, cobro y cancelación con control de permisos
- **Impresión de tickets**: Vía agente HTTP externo

## 🏗️ Arquitectura

El proyecto sigue **arquitectura hexagonal** para mantener el dominio independiente de frameworks:

```
src/main/java/com/water/sauce/sellPoint/
├── domain/
│   ├── model/          # Entidades puras (sin anotaciones Spring)
│   └── port/           # Interfaces (repositorios, servicios externos)
├── application/
│   └── usecase/        # Casos de uso
├── infrastructure/
│   ├── persistence/    # Adaptador: Base de datos (Fase 2)
│   ├── security/       # Adaptador: Autenticación/Autorización
│   ├── external/       # Adaptador: Servicios externos
│   └── config/         # Configuración de Spring
└── web/
    ├── controller/     # Endpoints REST
    ├── dto/            # Data Transfer Objects
    └── exception/      # Manejadores de excepciones
```

## 🛠️ Stack Tecnológico

| Componente | Versión |
|-----------|---------|
| **Spring Boot** | 4.1.1 |
| **Java** | 21 |
| **Build Tool** | Gradle |
| **Testing** | JUnit 5 |
| **Web Server** | Apache Tomcat 11.0.24 |
| **Dependencias** | spring-boot-starter-webmvc, validation, lombok |

## 📦 Entidades del Dominio

### Enums
- **`CategoriaProducto`**: COCINA, BARRA
- **`Permiso`**: 10 permisos de negocio (gestionar usuarios, crear productos, cobrar, etc.)
- **`Rol`**: ADMINISTRADOR, EMPLEADO_NIVEL_1, EMPLEADO_NIVEL_2

### Clases
- **`Producto`**: Código, nombre, precio (immutable), categoría, estado activo
- **`Usuario`**: Nombre, username, rol, estado activo
- **`Pedido`**: Items, monto recibido, cambio, cancelación
- **`ItemPedido`**: Producto, cantidad, precio unitario (captura el precio al momento), nota

### Validaciones
- Códigos y nombres obligatorios y no blancos
- Precios mayores a cero
- Cantidades mayores a cero
- El precio de un producto en un item es inmutable (se captura al crear el item)
- Cambio de rol según permisos

## 🔐 Roles y Permisos

| Rol | Permisos |
|-----|----------|
| **ADMINISTRADOR** | Todos los permisos |
| **EMPLEADO_NIVEL_1** | Ver reportes, crear/editar/eliminar productos, crear/cobrar/cancelar pedidos |
| **EMPLEADO_NIVEL_2** | Crear pedidos, cobrar, cancelar solo sus propios pedidos |

## 🚀 Inicio Rápido

### Requisitos
- JDK 21+
- Gradle (incluido con `gradlew.bat`)

### Ejecutar la aplicación

```bash
# En la raíz del proyecto
gradlew.bat bootRun
```

La aplicación estará disponible en `http://localhost:8080`

### Ejecutar tests

```bash
gradlew.bat test
```

Se ejecutarán todos los tests del dominio con coverage completo.

### Build

```bash
# Compilar sin tests
gradlew.bat build -x test

# Compilar e incluir tests
gradlew.bat clean build
```

## 📝 Formato de Tests

Todos los tests unitarios siguen esta convención:

```java
@Test
@DisplayName("Descripción clara de la intención de la prueba")
void pruebaDeNombreclaseNombreMetodo() {
    // Arrange, Act, Assert
}
```

### Tests Disponibles

| Archivo | Tests |
|---------|-------|
| `RolTest.java` | 3 pruebas de permisos por rol |
| `PedidoTest.java` | 6 pruebas de lógica de negocio |

**Estado**: ✅ Todos los tests pasan (BUILD SUCCESSFUL)

## 🔄 Fases de Desarrollo

### ✅ Fase 1: Dominio (COMPLETADO)
- [x] Enums: CategoriaProducto, Permiso, Rol
- [x] Clases: Producto, Usuario, Pedido, ItemPedido
- [x] Validaciones de negocio
- [x] Tests unitarios del dominio

### 📋 Fase 2: Persistencia (PRÓXIMA)
- [ ] Dependencia Spring Data JPA
- [ ] Configuración de BD (PostgreSQL)
- [ ] Flyway para migraciones
- [ ] Repositorios
- [ ] Tests de integración

### 🌐 Fase 3: APIs REST (DESPUÉS)
- [ ] Controladores
- [ ] DTOs
- [ ] Manejo de excepciones
- [ ] Validaciones de entrada

### 🔒 Fase 4: Seguridad (DESPUÉS)
- [ ] Spring Security
- [ ] Autenticación (JWT o sesiones)
- [ ] Autorización basada en roles

### 🖨️ Fase 5: Integración Externa (DESPUÉS)
- [ ] Agente HTTP para impresora de tickets
- [ ] Tickets por categoría (cocina, barra, cliente)

## 📁 Configuración

### application.properties
```properties
spring.application.name=sellPoint
# Más configuración según necesidad
```

### Perfiles
- `default`: Configuración estándar
- `local`: (crear `application-local.properties` para desarrollo local)
- `dev`: (reservado para desarrollo)
- `prod`: (reservado para producción)

## 🐛 Troubleshooting

### Puerto 8080 ocupado
```bash
gradlew.bat bootRun --args='--server.port=8081'
```

### Gradle Daemon con problemas
```bash
gradlew.bat clean
gradlew.bat build
```

### Build fallido
```bash
# Limpiar cache de Gradle
rm -r .gradle/
gradlew.bat build
```

## 📚 Documentación Técnica

- **CLAUDE.md**: Guía para trabajar con Claude Code (arquitectura, reglas de testing, convenciones)
- **HELP.md**: Ayuda general de Spring Boot
- `.gitignore`: Archivos excluidos de versionado

## 🤝 Convenciones de Código

### Nomenclatura
- **Classes**: PascalCase (`SalesController`)
- **Methods**: camelCase (`getSalesById()`)
- **Constants**: UPPER_SNAKE_CASE (`MAX_TRANSACTION_AMOUNT`)
- **Packages**: lowercase (`com.water.sauce.sellPoint.controller`)

### Importaciones
- ❌ Prohibido usar `.*`
- ✅ Usar importaciones específicas

### Commits
- Mensaje imperativo: "Agregar validación de transacciones"
- Para bugs: "Corregir cálculo de descuentos"
- Para features: "Implementar reportes de ventas"

## 📊 Estadísticas del Proyecto

- **Clases de modelo**: 7 (3 enums + 4 clases)
- **Métodos de dominio**: ~30
- **Test cases**: 9
- **Cobertura de tests**: Dominio completo
- **Líneas de código (dominio)**: ~400

## 🔗 Enlaces Útiles

- [Spring Boot 4.1 Docs](https://spring.io/projects/spring-boot)
- [Java 21 Features](https://docs.oracle.com/en/java/javase/21/)
- [Gradle Documentation](https://docs.gradle.org/)
- [Lombok Documentation](https://projectlombok.org/)

## 📝 Notas Importantes

1. **Sin base de datos aún**: La Fase 2 agregará JPA + PostgreSQL
2. **Lombok activo**: Usa `@Data`, `@Getter`, `@Setter`, `@Slf4j`
3. **Validaciones en Service**: No en Controller
4. **Precio inmutable en items**: Se captura al crear el ItemPedido
5. **Permisos granulares**: EMPLEADO_NIVEL_2 solo cancela sus propios pedidos

## 👤 Información del Proyecto

- **Package base**: `com.water.sauce.sellPoint`
- **Rama principal**: `main`
- **Estado**: En desarrollo (Fase 1 completada)
- **Última actualización**: 2026-10-11

---

**SellPoint** © 2026 - Sistema de punto de venta para restaurante
