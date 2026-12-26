<img width="1344" height="756" alt="Gemini_Generated_Image_32ff88774186f461" src="https://github.com/user-attachments/assets/710cc18d-da5f-4794-87bd-8a67520e4339" />

# Payment Validation Service

A Spring Boot microservice that validates incoming payment requests, applies dynamic business validation rules, and delegates payment session creation to an external Stripe provider service.

## Overview

`payment-validation-service` exposes a payment validation API and orchestrates the following high-level responsibilities:

- Authenticates incoming merchant requests through a security filter chain.
- Validates payment requests using dynamically loaded validation rules.
- Caches validation rule configuration using local memory and Redis.
- Persists merchant payment requests and validation rules in MySQL.
- Calls an external Stripe provider service through service discovery and client-side load balancing.
- Protects the external Stripe call with a Resilience4j circuit breaker and fallback handling.

## Key Features

- REST API for payment validation.
- HMAC-based request authentication.
- Dynamic validation rule loading and execution.
- Validator caching with local memory and Redis.
- MySQL persistence for payment requests and validation rules.
- Eureka service discovery.
- Spring Cloud LoadBalancer for external service calls.
- Resilience4j circuit breaker around Stripe provider integration.
- Centralized request validation and error handling through filters.

## High-Level Architecture

```mermaid
flowchart LR
    Client["Merchant / Client"]

    subgraph Security["Security Layer"]
        Filter["Security Filter Chain<br/>HMAC auth, validation,<br/>request caching, error handling"]
    end

    subgraph Core["Application Core"]
        Controller["PaymentController<br/>POST /v1/payments"]
        Service["PaymentService"]
        Handler["PaymentServiceValidationHandler"]
        Cache["ValidatorCache"]
        Validators["Validators<br/>DuplicateTxnReference<br/>PaymentAttemptThreshold"]
    end

    subgraph Integration["External Integration Layer"]
        StripeClient["StripeProviderClient"]
        CB["Resilience4j Circuit Breaker"]
        LB["Spring Cloud LoadBalancer"]
    end

    subgraph Infra["Data & Infrastructure"]
        MySQL[("MySQL<br/>MerchantPaymentRequests<br/>ValidationRules")]
        Redis[("Redis Cache")]
        Eureka["Eureka Server"]
    end

    subgraph External["External Services"]
        StripeProvider["Stripe Provider Service"]
    end

    Client -->|"1. POST /v1/payments"| Filter
    Filter -->|"2. Authenticated request"| Controller
    Controller -->|"3. Delegate"| Service
    Service -->|"4. Run validations"| Handler
    Handler -->|"5. Load active rules"| Cache
    Cache -->|"6. Distributed cache lookup"| Redis
    Handler -->|"7. Execute validators"| Validators
    Validators -->|"8. Query payment/rule data"| MySQL
    Service -->|"9. Create payment session"| StripeClient
    StripeClient --> CB
    CB --> LB
    LB -->|"10. HTTP call"| StripeProvider
    StripeClient -.->|"Service discovery"| Eureka
    StripeProvider -.->|"Registers"| Eureka
    Service -->|"11. Persist request"| MySQL
    Service -->|"12. Response"| Controller
    Controller -->|"13. Response"| Client
```

## Request Flow

1. A merchant/client sends `POST /v1/payments`.
2. The request passes through the security filter chain.
   - HMAC authentication is performed.
   - Request validation and request caching are applied.
   - Errors are handled consistently.
3. The request reaches `PaymentController`.
4. `PaymentController` delegates payment processing to `PaymentService`.
5. `PaymentService` invokes `PaymentServiceValidationHandler`.
6. The validation handler loads active validation rules from `ValidatorCache`.
7. `ValidatorCache` uses local memory and Redis for rule caching.
8. Validators such as `DuplicateTxnReference` and `PaymentAttemptThreshold` execute business checks.
9. Validators and services query MySQL through Spring Data JPA repositories where required.
10. If validation succeeds, `PaymentService` calls `StripeProviderClient`.
11. The Stripe call is wrapped by a Resilience4j circuit breaker.
12. The client resolves the Stripe provider service through Eureka and Spring Cloud LoadBalancer.
13. The response is returned to the merchant/client. If the Stripe provider is unavailable, the circuit breaker fallback path is triggered.

## Technology Stack

| Area | Technology |
|---|---|
| Language / Framework | Java, Spring Boot |
| API | Spring Web / REST |
| Persistence | Spring Data JPA, MySQL |
| Caching | Local cache, Redis |
| Service Discovery | Eureka |
| Client Load Balancing | Spring Cloud LoadBalancer |
| Resilience | Resilience4j Circuit Breaker |
| Security | HMAC request authentication |
| External Integration | Stripe Provider Service |

## API

### `POST /v1/payments`

Validates and processes a payment request.

- **Authentication:** HMAC-based authentication through the security filter chain.
- **Request body:** Defined by the payment request DTO used by `PaymentController`.
- **Response:** Returns the payment validation/processing result or an appropriate error response.

Example request shape is intentionally illustrative; update it to match the actual DTO in the repository:

```bash
curl -X POST http://localhost:8080/v1/payments \
  -H "Content-Type: application/json" \
  -H "X-HMAC-Signature: <signature>" \
  -d '{
    "merchantId": "<merchant-id>",
    "transactionReference": "<unique-reference>",
    "amount": 1000,
    "currency": "USD",
    "paymentMethod": "<payment-method-token>"
  }'
```

## Validation Rules

Validation rules are stored in MySQL and loaded dynamically by `PaymentServiceValidationHandler`.

| Validator | Purpose |
|---|---|
| `DuplicateTxnReference` | Detects duplicate transaction references. |
| `PaymentAttemptThreshold` | Enforces payment attempt thresholds. |

Validation rule metadata and parameters are cached through `ValidatorCache`, which uses local memory and Redis.

## Data Model

| Entity / Table | Purpose |
|---|---|
| `MerchantPaymentRequests` | Stores merchant payment request records. |
| `ValidationRules` | Stores active validation rule configuration and parameters. |

## Configuration

Configuration is provided through `application.yml` / `application.properties` and environment variables.

Example configuration:

```yaml
server:
  port: ${SERVER_PORT:8080}

spring:
  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:mysql://localhost:3306/payment_validation}
    username: ${SPRING_DATASOURCE_USERNAME:root}
    password: ${SPRING_DATASOURCE_PASSWORD:password}
  redis:
    host: ${SPRING_REDIS_HOST:localhost}
    port: ${SPRING_REDIS_PORT:6379}

eureka:
  client:
    service-url:
      defaultZone: ${EUREKA_CLIENT_SERVICEURL_DEFAULTZONE:http://localhost:8761/eureka/}

stripe:
  provider:
    service-id: ${STRIPE_PROVIDER_SERVICE_ID:stripe-provider-service}

hmac:
  secret: ${HMAC_SECRET:change-me}

resilience4j:
  circuitbreaker:
    instances:
      stripeProvider:
        slidingWindowSize: 10
        failureRateThreshold: 50
        waitDurationInOpenState: 10s
```

> Adjust property names and defaults to match the actual configuration in the repository.

## Getting Started

### Prerequisites

- Java 17+ or the version required by the project.
- Maven or Maven Wrapper.
- MySQL.
- Redis.
- Eureka Server.
- Running Stripe Provider Service registered with Eureka.

### Build

```bash
./mvnw clean package
```

### Run

```bash
./mvnw spring-boot:run
```

Or run the packaged JAR:

```bash
java -jar target/payment-validation-service.jar
```

## Project Structure

The repository follows a typical Spring Boot layered structure:

```text
src/main/java
├── controller        # REST controllers such as PaymentController
├── service           # PaymentService and validation orchestration
├── validation        # Validators and validation handler
├── cache             # ValidatorCache and cache configuration
├── client            # StripeProviderClient and external integrations
├── repository        # Spring Data JPA repositories
├── entity            # MerchantPaymentRequests, ValidationRules
├── security          # HMAC authentication and security filters
└── config            # Application, Redis, Eureka, Resilience4j configuration
```

> Package names may differ in the repository; update this section to match the actual package layout.

## Resilience and Failure Handling

- Calls to the Stripe provider are wrapped with a Resilience4j circuit breaker.
- When the Stripe provider is unavailable or the circuit is open, the fallback path returns an appropriate error response.
- Security filter errors are handled consistently before reaching the controller.
- Validation failures prevent external payment provider calls.

## Service Discovery and Load Balancing

- The service registers with Eureka.
- `StripeProviderClient` resolves the Stripe provider service through Eureka.
- Spring Cloud LoadBalancer distributes calls across available Stripe provider instances.

## Testing

Run the test suite with:

```bash
./mvnw test
```

Recommended test coverage areas:

- HMAC authentication filter behavior.
- Payment controller request handling.
- Validation rule execution.
- Duplicate transaction reference detection.
- Payment attempt threshold enforcement.
- Validator cache behavior with Redis.
- Stripe provider client circuit breaker and fallback behavior.

## Troubleshooting

| Symptom | Possible Cause | Resolution |
|---|---|---|
| Requests fail before controller | HMAC authentication failure | Verify HMAC secret and signature generation. |
| Validation rules not applied | Cache or database misconfiguration | Verify Redis connectivity and `ValidationRules` data. |
| Stripe provider call fails | Service not registered in Eureka | Confirm Stripe provider registration and Eureka URL. |
| Circuit breaker opens | Stripe provider unavailable or slow | Check provider health and circuit breaker configuration. |
| Database errors | MySQL unavailable or incorrect credentials | Verify datasource configuration. |

## Contributing

1. Create a feature branch.
2. Make changes with tests.
3. Run `./mvnw test`.
4. Open a pull request with a clear description of the change.

## License

Specify the project license here.
