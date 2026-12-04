# Línea Base: Sistema de Gestión de Biblioteca (Microservicios)

**Base estructural** de un sistema de gestión de biblioteca con **Java 21** y **Spring Boot 4.0.10**: dos microservicios y un servidor de registro Eureka, preparados para desarrollar con **arquitectura hexagonal** (puertos y adaptadores).

> ⚠️ Este repositorio contiene **solo la estructura base** (pom.xml, configuración y clases principales). La lógica de negocio se implementa sobre esta base.

## Servicios

| Servicio | Puerto | Rol | Base de datos |
|---|---|---|---|
| `eureka-server` | 8761 | Registro y descubrimiento de servicios | — |
| `book-service` | 8080 | Catálogo de libros (por implementar) | H2 en memoria `librarydb` |
| `loan-service` | 8081 | Préstamos de libros (por implementar) | H2 en memoria `loansdb` |

## Stack tecnológico (dependencias ya incluidas en los pom.xml)

| Tecnología | Versión | Uso previsto |
|---|---|---|
| Java | 21 | Lenguaje |
| Spring Boot | 4.0.10 | Web, Data JPA, Validation, AspectJ, Actuator |
| Spring Cloud | 2025.1.5 (Oakwood) | Netflix Eureka (registro de servicios) |
| Resilience4j | 2.4.0 | Circuit breaker (starter `resilience4j-spring-boot4`) |
| Lombok | gestionado por Boot | Reducción de código repetitivo |
| H2 | — | Base de datos en memoria (consola web incluida) |

> **Notas de Spring Boot 4:** el starter `spring-boot-starter-aop` fue reemplazado por `spring-boot-starter-aspectj`, y Resilience4j usa su starter específico `resilience4j-spring-boot4` (compatible con Jackson 3), con versión declarada explícitamente porque el BOM oficial aún no lo gestiona.

## Estructura de la base

```
ProyectoJava/
├── eureka-server/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/eureka/EurekaServerApplication.java   ← @SpringBootApplication + @EnableEurekaServer
│       └── resources/application.yml                              ← puerto 8761, instancia única
├── book-service/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/book/BookServiceApplication.java      ← clase principal
│       └── resources/application.yml                              ← puerto 8080, H2, Eureka, circuit breaker
└── loan-service/
    ├── pom.xml
    └── src/main/
        ├── java/com/example/loan/LoanServiceApplication.java      ← clase principal
        └── resources/application.yml                              ← puerto 8081, H2, Eureka, circuit breaker
```

## Paquetes hexagonales a crear (convención)

Cuando se implemente cada servicio, el código se organiza así (dependencias apuntando hacia adentro):

```
com.example.book/
├── domain/                              ← NÚCLEO: Java puro, sin frameworks
│   ├── model/                           ← Entidades de negocio
│   └── exception/                       ← Excepciones de dominio
├── application/                         ← Casos de uso y puertos
│   ├── port/in/                         ← Puerto de entrada (contrato que ofrece la app)
│   ├── port/out/                        ← Puerto de salida (contrato de persistencia)
│   └── usecase/                         ← Implementación de casos de uso
└── infrastructure/                      ← Adaptadores (frameworks)
    └── adapter/
        ├── in/web/                      ← REST: controllers, DTOs, manejo de errores
        └── out/persistence/             ← JPA/H2: entidades, repositorios, adapters
```

## Configuración incluida

- **H2 en memoria** con consola web habilitada (`/h2-console`).
- **Actuator** con exposición de `health`, `circuitbreakers` y métricas.
- **Circuit breaker** preconfigurado en `application.yml` (ventana de 10 llamadas, apertura al 50% de fallos, 10s en abierto).
- **Registro en Eureka** apuntando a `http://localhost:8761/eureka/` con heartbeats cada 10s.

## Cómo ejecutar la base

1. **Requisitos:** JDK 21 e IntelliJ IDEA (Project SDK = 21).
2. Abrir la carpeta `ProyectoJava` en IntelliJ (File → Open); detecta los 3 módulos Maven automáticamente.
3. Ejecutar en este orden:
   1. `EurekaServerApplication` (8761)
   2. `BookServiceApplication` (8080)
   3. `LoanServiceApplication` (8081)
4. Verificar:
   - Dashboard de Eureka: `http://localhost:8761` → ambos servicios `UP`.
   - Salud: `http://localhost:8080/actuator/health` y `http://localhost:8081/actuator/health`.

## Siguientes pasos (cuando toque implementar)

1. **book-service:** entidad `Book`, puertos `BookUseCase`/`BookRepository`, caso de uso con `@CircuitBreaker`, adaptadores REST y JPA.
2. **loan-service:** entidad `Loan` (vencimiento a 15 días, multa por atraso), mismas capas.
3. **Comunicación entre servicios:** OpenFeign para que `loan-service` valide libros por el nombre registrado en Eureka.
