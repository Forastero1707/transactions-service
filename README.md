# 🏦 Transactions Service (Spring Boot + WebFlux + MongoDB Reactive + JPA H2)

## 📖 Descripción General

Microservicio **reactivo** que gestiona transacciones bancarias (**depósitos**, **retiros**, **consultas de cuenta**) y
valida operaciones con un módulo de riesgo bloqueante basado en JPA/H2.  
Usa tecnologías modernas como **Spring WebFlux**, **MongoDB Reactivo**, **SSE (Server-Sent Events)** y **Lombok** para
simplificar el desarrollo.

---

## 🧠 Arquitectura Técnica

| Capa            | Tecnología                       | Descripción                                                  |
|-----------------|----------------------------------|--------------------------------------------------------------|
| API / Endpoints | Spring WebFlux                   | Endpoints totalmente reactivos (Mono / Flux)                 |
| Persistencia    | MongoDB Reactivo                 | Almacena cuentas y transacciones                             |
| Módulo Legado   | JPA + H2                         | Valida reglas de riesgo (bloqueante)                         |
| Concurrencia    | Reactor Schedulers               | Aísla llamadas bloqueantes con `Schedulers.boundedElastic()` |
| Seed inicial    | `CommandLineRunner (DataSeeder)` | Carga reglas de riesgo y cuentas iniciales                   |
| Validación      | Jakarta Bean Validation          | Valida DTOs con `@Valid`                                     |
| Streaming       | SSE (Server-Sent Events)         | Envía transacciones en tiempo real                           |
| Errores         | `@ControllerAdvice`              | Manejo consistente de excepciones                            |

---

## 🚀 Ejecución Local

### 🔧 Requisitos Previos

- **Java 17+**
- **Maven 3.9+**
- **MongoDB** ejecutándose en `localhost:27017`
- **IntelliJ IDEA** o cualquier IDE compatible con Spring

---

## ⚙️ Configuración (`application.yml`)

```yaml
server:
  port: 8084

spring:
  data:
    mongodb:
      uri: mongodb://localhost:27017/bankx
  datasource:
    url: jdbc:h2:mem:riesgo-db;DB_CLOSE_DELAY=-1
    driver-class-name: org.h2.Driver
    username: sa
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true
  h2:
    console:
      enabled: true
      path: /h2

logging:
  level:
    org.springframework.r2dbc: warn
    org.springframework.data.mongodb: info
    org.hibernate.SQL: debug
