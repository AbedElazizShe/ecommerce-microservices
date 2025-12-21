# E-Commerce Microservices Platform

## 📋 Overview

A comprehensive **microservices-based e-commerce platform** built with Spring Boot and Spring Cloud, featuring complete observability, resilience patterns, and modern cloud-native architecture. This project demonstrates enterprise-grade microservices design with service discovery, API gateway, centralized configuration, and a full observability stack.

## 🏗️ System Architecture

This platform consists of **7 microservices** and a complete **observability stack**:

### **Core Business Services**
1. **User Service** - User management and authentication
2. **Product Service** - Product catalog management with feature flags
3. **Order Service** - Shopping cart and order processing with Spring Cloud Stream
4. **Notification Service** - Event-driven notifications via Spring Cloud Stream and Kafka

### **Infrastructure Services**
5. **API Gateway** - Centralized entry point with routing, rate limiting, and circuit breaker
6. **Eureka Server** - Service discovery and registration
7. **Config Server** - Centralized configuration management

### **Observability Stack**
- **Grafana** - Metrics visualization and dashboards
- **Prometheus** - Metrics collection and monitoring
- **Loki** - Distributed log aggregation
- **Zipkin** - Distributed tracing
- **Alloy** - Log collection agent

### **Infrastructure Components**
- **PostgreSQL** - Primary database for all services
- **MongoDB** - NoSQL database for User Service
- **pgAdmin** - Database management UI
- **Apache Kafka** - Event streaming platform for order events
- **RabbitMQ** - Configuration refresh bus (Spring Cloud Bus)
- **Redis** - Rate limiting and session management (used by API Gateway)
- **Keycloak** - Identity and Access Management (IAM) for OAuth2/OIDC authentication
- **Minio** - Object storage for Loki

## 🛠️ Technology Stack

| Component | Technology | Version |
|-----------|------------|---------|
| **Language** | Java | 21 |
| **Framework** | Spring Boot | 4.0.0 |
| **Cloud** | Spring Cloud | 2025.1.0 |
| **Build Tool** | Maven | 3.8+ |
| **Database** | PostgreSQL | Latest |
| **NoSQL Database** | MongoDB | Latest |
| **Message Broker** | Apache Kafka | Latest |
| **Streaming** | Spring Cloud Stream | Latest |
| **Legacy Broker** | RabbitMQ | 3-management (Config Bus) |
| **Service Discovery** | Netflix Eureka | Latest |
| **API Gateway** | Spring Cloud Gateway | Latest |
| **Monitoring** | Prometheus + Grafana | Latest |
| **Logging** | Loki + Alloy | Latest |
| **Tracing** | Zipkin | Latest |
| **Resilience** | Resilience4j | Latest |
| **Authentication** | Keycloak | 26.4.7 |
| **OAuth2/OIDC** | Spring Security OAuth2 Resource Server | Latest |
| **Caching** | Redis | Latest |
| **Containerization** | Docker & Docker Compose | Latest |

## 📊 Architecture Diagram

```
                                    ┌─────────────────┐
                                    │   Client/UI     │
                                    └────────┬────────┘
                                             │
                                             ▼
                                    ┌─────────────────┐
                                    │   Keycloak      │
                                    │  (Port 8443)    │
                                    │                 │
                                    │ • OAuth2/OIDC   │
                                    │ • User Auth     │
                                    │ • JWT Tokens    │
                                    │ • Role Mgmt     │
                                    └────────┬────────┘
                                             │
                                             ▼
                                    ┌─────────────────┐
                                    │  API Gateway    │
                                    │   (Port 8080)   │
                                    │                 │
                                    │ • Rate Limiting │
                                    │ • Circuit Break │
                                    │ • OAuth2 JWT    │
                                    │ • Routing       │
                                    │ • Redis Session │
                                    └────────┬────────┘
                                             │
                    ┌────────────────────────┼────────────────────────┐
                    │                        │                        │
                    ▼                        ▼                        ▼
          ┌──────────────────┐    ┌──────────────────┐    ┌──────────────────┐
          │  User Service    │    │ Product Service  │    │  Order Service   │
          │   (Port 8082)    │    │   (Port 8081)    │    │   (Port 8083)    │
          │                  │    │                  │    │                  │
          │ • User CRUD      │    │ • Product CRUD   │    │ • Cart Mgmt      │
          │ • Keycloak Sync  │    │ • Feature Flags  │    │ • Order Process  │
          │ • Address Mgmt   │    │ • Stock Mgmt     │    │ • Stream Events  │
          └────────┬─────────┘    └────────┬─────────┘    └────────┬─────────┘
                   │                       │                       │
                   │                       │                       │
                   ▼                       ▼                       ▼
          ┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
          │   MongoDB       │    │ PostgreSQL DB   │    │ PostgreSQL DB   │
          │  (Port 27017)   │    │  (Port 5432)    │    │  (Port 5432)    │
          │                 │    │                 │    │                 │
          │ • user_db       │    │ • product_db    │    │ • order_db      │
          └─────────────────┘    └─────────────────┘    └─────────────────┘
                                           │
                    ┌──────────────────────┼──────────────────────┐
                    │                      │                      │
                    ▼                      ▼                      ▼
          ┌─────────────────┐    ┌─────────────────┐   ┌──────────────────┐
          │     Redis       │    │  Apache Kafka   │   │  Notification    │
          │  (Port 6379)    │    │  (Port 9092)    │   │    Service       │
          │                 │    │                 │   │  (Port 8084)     │
          │ • Rate Limiting │    │ • order.exchange│   │                  │
          │ • Session Cache │    │ • Event Stream  │   │ • Event Consumer │
          └─────────────────┘    │ • Spring Cloud  │   │ • Email/SMS      │
                                 │   Stream        │   │ • Push Notif     │
                                 └────────┬────────┘   └────────┬─────────┘
                                          │                     │
                                          └─────────────────────┘
                                          (Kafka Topic: order.exchange)

┌─────────────────────────────────────────────────────────────────────────┐
│                     Infrastructure Services                              │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│  ┌──────────────────┐      ┌──────────────────┐      ┌──────────────┐ │
│  │ Eureka Server    │      │  Config Server   │      │  Keycloak    │ │
│  │  (Port 8761)     │      │   (Port 8888)    │      │ (Port 8443)  │ │
│  │                  │      │                  │      │              │ │
│  │ • Service Reg    │      │ • Central Config │      │ • OAuth2     │ │
│  │ • Discovery      │      │ • File-based     │      │ • OIDC       │ │
│  └──────────────────┘      └──────────────────┘      └──────────────┘ │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│                      Observability Stack                                 │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌───────────┐ │
│  │  Grafana     │  │  Prometheus  │  │     Loki     │  │  Zipkin   │ │
│  │ (Port 3000)  │  │ (Port 9090)  │  │ (Port 3100)  │  │(Port 9411)│ │
│  │              │  │              │  │              │  │           │ │
│  │ • Dashboards │  │ • Metrics    │  │ • Logs       │  │ • Traces  │ │
│  │ • Alerts     │  │ • Scraping   │  │ • Aggregation│  │ • Spans   │ │
│  └──────────────┘  └──────────────┘  └──────────────┘  └───────────┘ │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

## 🔧 Prerequisites

Before running this platform, ensure you have:

1. **Java 21** or higher installed
2. **Maven 3.8+** for building projects
3. **Docker** and **Docker Compose** installed
4. **Git** for cloning the repository
5. At least **8GB RAM** available for running all services
6. **Apache Kafka** - Running locally on port 9092 (for event streaming)
7. Ports available: 8080, 8081, 8082, 8083, 8443, 8761, 8888, 5432, 6379, 9092, 27017, 9090, 3000, 9411

8. Ensure build script is executable: chmod +x deploy/docker/build-projects.sh

## 🚀 Getting Started

### Step 1: Clone the Repository

```bash
git clone <repository-url>
cd ecommerce-microservices
```

### Step 2: Start Infrastructure Services

### Step 2a: Build all projects for Docker images
```bash
./deploy/docker/build-projects.sh
```

Start PostgreSQL, MongoDB, Keycloak, Kafka, Redis, and other infrastructure services using Docker Compose:

```bash
# Create .env file with required variables
cat > .env << EOF
POSTGRES_USER=your_username
POSTGRES_PASSWORD=your_password
PGADMIN_DEFAULT_EMAIL=admin@admin.com
PGADMIN_DEFAULT_PASSWORD=admin
RABBIT_MQ_USER=guest
RABBIT_MQ_PASSWORD=guest
EOF

# Start infrastructure
docker-compose up -d
```

**Verify infrastructure is running:**
- PostgreSQL: `localhost:5432`
- MongoDB: `localhost:27017`
- Keycloak: `http://localhost:8443` (admin/admin)
- Kafka: `localhost:9092`
- Redis: `localhost:6379`
- pgAdmin: `http://localhost:5050`

### Step 3: Start Config Server

The Config Server must start first as other services depend on it:

```bash
cd configserver
mvn spring-boot:run
```

**Verify:** `http://localhost:8888/actuator/health`

### Step 4: Start Eureka Server

Service discovery must be running before microservices:

```bash
cd eureka
mvn spring-boot:run
```

**Verify:** `http://localhost:8761`

### Step 5: Start Microservices

Start all business services (can be done in parallel):

```bash
# Terminal 1 - User Service
cd user
mvn spring-boot:run

# Terminal 2 - Product Service
cd product
mvn spring-boot:run

# Terminal 3 - Order Service
cd order
mvn spring-boot:run

# Terminal 4 - Notification Service
cd notification
mvn spring-boot:run
```

**Verify services are registered in Eureka:** `http://localhost:8761`

### Step 6: Start API Gateway

```bash
cd gateway
mvn spring-boot:run
```

**Verify:** `http://localhost:8080/actuator/health`

**Access monitoring tools:**
- Grafana: `http://localhost:3000` (admin/admin)
- Prometheus: `http://localhost:9090`
- Zipkin: `http://localhost:9411`

## 📡 API Gateway Routes

All client requests should go through the API Gateway at `http://localhost:8080`

### Product Service Routes

```http
GET    /api/v1/products          → Get all products
GET    /api/v1/products/{id}     → Get product by ID
POST   /api/v1/products          → Create product
PUT    /api/v1/products/{id}     → Update product
DELETE /api/v1/products/{id}     → Delete product
```

### User Service Routes

```http
GET    /api/v1/users             → Get all users
GET    /api/v1/users/{id}        → Get user by ID
POST   /api/v1/users             → Create user
PUT    /api/v1/users/{id}        → Update user
DELETE /api/v1/users/{id}        → Delete user
```

### Order Service Routes

```http
# Cart Management
POST   /api/v1/carts             → Add item to cart
GET    /api/v1/carts             → Get cart items
DELETE /api/v1/carts/{id}        → Remove item from cart

# Order Management
POST   /api/v1/orders            → Create order from cart
```

### Gateway Features

- **Rate Limiting**: 10 requests per second per host (Product Service)
- **Circuit Breaker**: Automatic fallback on service failures
- **Path Rewriting**: `/api/v1/products/*` → `/products/*`
- **Load Balancing**: Automatic distribution across service instances

## 🐳 Docker Setup

### Main Infrastructure (docker-compose.yml)

Located at the root directory, provides:

**Services:**
- **PostgreSQL** (Port 5432) - Primary database for Product and Order services
- **MongoDB** (Port 27017) - NoSQL database for User service
- **Keycloak** (Port 8443) - Identity and Access Management
- **Kafka** (Port 9092) - Event streaming platform
- **Redis** (Port 6379) - Caching and rate limiting
- **pgAdmin** (Port 5050) - Database management UI

**Networks:**
- `backend` - Bridge network for service communication

**Volumes:**
- `postgres` - Persistent PostgreSQL storage
- `pgadmin` - pgAdmin configuration

**Usage:**
```bash
# Build and start all services
./deploy/docker/build-projects.sh
docker-compose up -d

# View logs
docker-compose logs -f

# Stop all services
docker-compose down

# Stop and remove volumes
docker-compose down -v
```

### Observability Stack (grafana/docker-compose.yaml)

Located in the `grafana/` directory, provides complete monitoring:

**Services:**
- **Grafana** (Port 3000) - Visualization and dashboards
- **Prometheus** (Port 9090) - Metrics collection
- **Loki** (Ports 3100-3102) - Distributed log aggregation (read/write/backend)
- **Zipkin** (Port 9411) - Distributed tracing
- **Alloy** (Port 12345) - Log collection agent
- **Minio** (Port 9000) - Object storage for Loki
- **API Gateway** - Redis reactive

**Networks:**
- `loki` - Dedicated network for observability stack

**Usage:**
```bash
cd grafana

# Start observability stack
docker-compose up -d

# View logs
docker-compose logs -f grafana

# Stop stack
docker-compose down
```

### Environment Variables

Create a `.env` file in the root directory:

```properties
# PostgreSQL Configuration
POSTGRES_USER=your_username
POSTGRES_PASSWORD=your_password

# pgAdmin Configuration
PGADMIN_DEFAULT_EMAIL=admin@admin.com
PGADMIN_DEFAULT_PASSWORD=admin

# Keycloak Configuration (defaults in docker-compose.yml)
KC_BOOTSTRAP_ADMIN_USERNAME=admin
KC_BOOTSTRAP_ADMIN_PASSWORD=admin
```

## 📦 Service Details

### 1. User Service (Port 8082)

**Purpose:** Manages user accounts, authentication, and addresses with Keycloak integration

**Key Features:**
- User CRUD operations
- Keycloak user synchronization
- Automatic user creation in Keycloak
- Role assignment (USER, PRODUCT, ORDER roles)
- Address management
- Integration with Order Service

**Database:** `user_db` (MongoDB)

**Keycloak Integration:**
- Creates users in Keycloak on registration
- Syncs user data between MongoDB and Keycloak
- Assigns roles to users in Keycloak
- Uses Keycloak Admin API via WebClient

**Endpoints:**
- `GET /users` - List all users
- `GET /users/{id}` - Get user details
- `POST /users` - Create new user
- `PUT /users/{id}` - Update user
- `DELETE /users/{id}` - Delete user

### 2. Product Service (Port 8081)

**Purpose:** Manages product catalog and inventory

**Key Features:**
- Product CRUD operations
- Stock quantity management
- Product categories
- Feature flag support
- Integration with Order Service

**Database:** `product_db` (PostgreSQL)

**Endpoints:**
- `GET /products` - List all products
- `GET /products/{id}` - Get product details
- `POST /products` - Create new product
- `PUT /products/{id}` - Update product
- `DELETE /products/{id}` - Delete product
- `GET /feature-flags` - Get feature flags

### 3. Order Service (Port 8083)

**Purpose:** Handles shopping cart and order processing

**Key Features:**
- Shopping cart management
- Order creation from cart
- Integration with User and Product services
- Resilience patterns (Retry, Circuit Breaker)
- Distributed tracing
- Event publishing via Spring Cloud Stream

**Database:** `order_db` (PostgreSQL)

**Endpoints:**
- `POST /carts` - Add item to cart
- `GET /carts` - Get cart items
- `DELETE /carts/{id}` - Remove from cart
- `POST /orders` - Create order (publishes event)

**Event Publishing with Spring Cloud Stream:**
- Uses `StreamBridge` to publish events to Kafka
- Binding: `createOrder-out-0` → Destination: `order.exchange`
- Publishes `OrderEventDto` containing order details, items, and status
- Broker-agnostic implementation (currently configured for Kafka)

**Configuration:**
```yaml
spring:
  cloud:
    stream:
      bindings:
        createOrder-out-0:
          destination: order.exchange
          content-type: application/json
      kafka:
        binder:
          brokers: localhost:9092
```

**Key Components:**
- `StreamBridge` - Sends events to message broker
- `OrderServiceImpl` - Publishes order events on order creation
- `OrderEventDto` - Event data transfer object

**See detailed documentation:** [Order Service README](order/README.md)

### 4. Notification Service (Port 8084)

**Purpose:** Handles asynchronous event-driven notifications

**Key Features:**
- Event-driven architecture using Spring Cloud Stream
- Listens to order creation events from Kafka
- Processes notifications asynchronously
- Supports multiple notification channels (Email, SMS, Push)
- Functional programming model for event consumption

**Technology Stack:**
- Spring Cloud Stream
- Apache Kafka (via Kafka binder)
- Functional reactive programming

**Event Consumption with Spring Cloud Stream:**
- Uses functional programming model with `Consumer<OrderEventDto>`
- Binding: `orderEvent-in-0` ← Source: `order.exchange`
- Consumer group: `notification-group` (for load balancing)
- Automatically processes order creation events
- Decoupled from Order Service for scalability
- Broker-agnostic implementation (currently configured for Kafka)

**Configuration:**
```yaml
spring:
  cloud:
    function:
      definition: orderEvent
    stream:
      bindings:
        orderEvent-in-0:
          destination: order.exchange
          group: notification-group
          content-type: application/json
      kafka:
        binder:
          brokers: localhost:9092
```

**Key Components:**
- `OrderEventConsumer` - Functional bean that consumes order events
- `Consumer<OrderEventDto>` - Reactive event handler
- `OrderEventDto` - Event data transfer object

**Future Enhancements:**
- Email notification integration
- SMS notification via Twilio/AWS SNS
- Push notifications
- Notification templates
- Retry and dead letter queue handling

### 5. API Gateway (Port 8080)

**Purpose:** Single entry point for all client requests with OAuth2 security

**Key Features:**
- **OAuth2 Resource Server:** JWT token validation from Keycloak
- **Role-Based Access Control:** Enforces role-based authorization
  - `/api/v1/products/**` requires `ROLE_PRODUCT`
  - `/api/v1/orders/**` requires `ROLE_ORDER`
  - `/api/v1/users/**` requires `ROLE_USER`
  - `/api/v1/carts/**` requires `ROLE_USER`
- **Routing:** Path-based routing to microservices
- **Rate Limiting:** Redis-based rate limiting
- **Circuit Breaker:** Resilience4j circuit breaker with fallback
- **Load Balancing:** Client-side load balancing via Eureka
- **Request Logging:** Comprehensive request/response logging
- **JWT Claims Extraction:** Extracts roles from Keycloak JWT tokens

**OAuth2 Configuration:**
```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8443/realms/ecommerce-app
```

**Security Implementation:**
- Validates JWT tokens issued by Keycloak
- Extracts roles from `resource_access.oauth2-pkce.roles` claim
- Converts Keycloak roles to Spring Security authorities (ROLE_*)
- Reactive security with WebFlux

**Circuit Breaker Settings:**
```yaml
slidingWindowSize: 10
failureRateThreshold: 50%
waitDurationInOpenState: 10s
minimumNumberOfCalls: 5
```

### 6. Eureka Server (Port 8761)

**Purpose:** Service discovery and registration

**Key Features:**
- Service registration
- Service discovery
- Health monitoring
- Instance management
- Dashboard UI

**Access:** `http://localhost:8761`

**Configuration:**
```yaml
eureka:
  client:
    fetch-registry: false
    register-with-eureka: false
```

### 7. Config Server (Port 8888)

**Purpose:** Centralized configuration management

**Key Features:**
- File-based configuration (native profile)
- Configuration per service
- Dynamic configuration refresh via RabbitMQ
- Environment-specific configurations

**Configuration Location:**
```
configserver/src/main/resources/config/
├── gateway-service.yml
├── order-service.yml
├── product-service.yml
└── user-service.yml
```

**Refresh Configuration:**
```bash
# Trigger configuration refresh across all services
curl -X POST http://localhost:8888/actuator/busrefresh
```

## 🔍 Observability & Monitoring

### Prometheus Metrics

**Access:** `http://localhost:9090`

**Metrics Collection:**
- Scrapes metrics from all microservices every 5 seconds
- Endpoint: `/actuator/prometheus`
- Metrics include: HTTP requests, JVM stats, database connections, custom business metrics

**Configuration:** `grafana/prometheus/prometheus.yml`

### Grafana Dashboards

**Access:** `http://localhost:3000` (admin/admin)

**Features:**
- Pre-configured datasources (Prometheus, Loki)
- Real-time metrics visualization
- Custom dashboards for each service
- Alert management

**Datasources:**
- Prometheus: `http://prometheus:9090`
- Loki: `http://loki:3100`

### Loki Log Aggregation

**Access:** `http://localhost:3100`

**Architecture:**
- **Read Component** (Port 3101) - Query logs
- **Write Component** (Port 3102) - Ingest logs
- **Backend Component** - Storage and indexing
- **Nginx Gateway** - Load balancing
- **Alloy Agent** - Log collection from Docker containers

**Storage:** Minio object storage

### Zipkin Distributed Tracing

**Access:** `http://localhost:9411`

**Features:**
- Trace requests across all microservices
- Service dependency graph
- Latency analysis
- Error tracking
- Span details with timing information

**Integration:** Automatic via Spring Cloud Sleuth

## 🛡️ Resilience Patterns

### Circuit Breaker

Implemented in API Gateway for Product Service:

```yaml
resilience4j.circuitbreaker:
  instances:
    ecommerceBreaker:
      slidingWindowSize: 10
      failureRateThreshold: 50
      waitDurationInOpenState: 10s
      minimumNumberOfCalls: 5
```

**States:**
- **CLOSED:** Normal operation
- **OPEN:** Service unavailable, requests fail fast
- **HALF_OPEN:** Testing if service recovered

**Fallback:** `forward:/fallback/products`

### Retry Mechanism

Implemented in Order Service for external calls:

```java
@Retry(name = "retryBreaker", fallbackMethod = "addToCartFallback")
public void addToCart(String userId, CartItemRequest request) {
    // Service logic
}
```

### Rate Limiting

Redis-based rate limiting in API Gateway:
- **Limit:** 10 requests per second
- **Burst:** 20 requests
- **Key:** Host-based (per client IP)

## 🔐 Security

### Current Implementation

- **OAuth2 Resource Server:** API Gateway validates JWT tokens from Keycloak
- **Keycloak Integration:** Centralized identity and access management
- **Role-Based Access Control (RBAC):** Enforced at API Gateway level
  - Product endpoints require `ROLE_PRODUCT`
  - Order endpoints require `ROLE_ORDER`
  - User/Cart endpoints require `ROLE_USER`
- **JWT Token Validation:** Automatic validation against Keycloak issuer
- **User Synchronization:** User Service syncs users with Keycloak
- **Reactive Security:** WebFlux security for non-blocking authentication

### Security Flow

1. **User Registration:**
   - User registers via User Service
   - User Service creates user in MongoDB
   - User Service creates user in Keycloak via Admin API
   - User Service assigns default roles in Keycloak

2. **Authentication:**
   - Client requests token from Keycloak with credentials
   - Keycloak validates and issues JWT access token
   - Client includes token in `Authorization: Bearer <token>` header

3. **Authorization:**
   - API Gateway validates JWT signature and expiration
   - Gateway extracts roles from JWT claims
   - Gateway enforces role-based access control
   - Request forwarded to microservice if authorized

### Future Enhancements

- [ ] Add Spring Security to individual microservices
- [ ] Implement API key management for service-to-service calls
- [ ] Add refresh token rotation
- [ ] Implement multi-factor authentication (MFA)
- [ ] Add OAuth2 authorization code flow for web clients
- [ ] Implement fine-grained permissions beyond roles

## 📋 Service Ports Reference

| Service | Port | Purpose | Access |
|---------|------|---------|--------|
| **API Gateway** | 8080 | Main entry point | `http://localhost:8080` |
| **Product Service** | 8081 | Product management | Via Gateway |
| **User Service** | 8082 | User management | Via Gateway |
| **Order Service** | 8083 | Order processing | Via Gateway |
| **Notification Service** | 8084 | Event notifications | Internal |
| **Eureka Server** | 8761 | Service discovery | `http://localhost:8761` |
| **Config Server** | 8888 | Configuration | `http://localhost:8888` |
| **Keycloak** | 8443 | IAM/OAuth2 | `http://localhost:8443` |
| **PostgreSQL** | 5432 | Database | `localhost:5432` |
| **MongoDB** | 27017 | NoSQL Database | `localhost:27017` |
| **Redis** | 6379 | Cache/Rate Limit | `localhost:6379` |
| **pgAdmin** | 5050 | DB Management | `http://localhost:5050` |
| **Kafka** | 9092 | Event Streaming | `localhost:9092` |
| **Grafana** | 3000 | Dashboards | `http://localhost:3000` |
| **Prometheus** | 9090 | Metrics | `http://localhost:9090` |
| **Loki** | 3100 | Logs | `http://localhost:3100` |
| **Zipkin** | 9411 | Tracing | `http://localhost:9411` |

## 🧪 Testing the Platform

### 1. Health Checks

```bash
# Check all services are healthy
curl http://localhost:8080/actuator/health  # Gateway
curl http://localhost:8081/actuator/health  # Product
curl http://localhost:8082/actuator/health  # User
curl http://localhost:8083/actuator/health  # Order
curl http://localhost:8761/actuator/health  # Eureka
curl http://localhost:8888/actuator/health  # Config
```

### 2. Obtain Access Token from Keycloak

```bash
# Get access token for authentication
curl -X POST http://localhost:8443/realms/ecommerce-app/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=oauth2-pkce" \
  -d "grant_type=password" \
  -d "username=john_doe" \
  -d "password=password123"
```

### 3. Create a User (Automatically creates in Keycloak)

```bash
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <access_token>" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "password123",
    "firstname": "John",
    "lastname": "Doe"
  }'
```

### 4. Create a Product

```bash
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <access_token>" \
  -d '{
    "name": "Laptop",
    "description": "High-performance laptop",
    "price": 999.99,
    "stockQuantity": 50,
    "category": "Electronics"
  }'
```

### 5. Add to Cart

```bash
curl -X POST http://localhost:8080/api/v1/carts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <access_token>" \
  -H "X-User-ID: <user-id>" \
  -d '{
    "productId": 1,
    "quantity": 2
  }'
```

### 6. Create Order

```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Authorization: Bearer <access_token>" \
  -H "X-User-ID: <user-id>"
```

## 🔐 Keycloak Setup

### Initial Configuration

1. **Access Keycloak Admin Console:**
   - URL: `http://localhost:8443`
   - Username: `admin`
   - Password: `admin`

2. **Create Realm:**
   - Name: `ecommerce-app`
   - Enabled: `true`

3. **Create Client:**
   - Client ID: `oauth2-pkce`
   - Client Protocol: `openid-connect`
   - Access Type: `public`
   - Valid Redirect URIs: `http://localhost:8080/*`
   - Web Origins: `http://localhost:8080`

4. **Create Roles:**
   - Navigate to Clients → `oauth2-pkce` → Roles
   - Create roles: `USER`, `PRODUCT`, `ORDER`

5. **Create Users:**
   - Users are automatically created via User Service
   - Roles are automatically assigned via User Service
   - Manual creation: Realm → Users → Add User

### User Service Keycloak Integration

The User Service automatically:
- Creates users in Keycloak when registering
- Stores Keycloak user ID in MongoDB
- Assigns default `USER` role
- Syncs user credentials

**Configuration (user-service.yml):**
```yaml
keycloak:
  admin:
    username: abed
    password: admin
    server-url: http://localhost:8443
    realm: ecommerce-app
    client-id: admin-cli
    client-uuid: <your-client-uuid>
```

### Obtaining Access Tokens

**Password Grant (for testing):**
```bash
curl -X POST http://localhost:8443/realms/ecommerce-app/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=oauth2-pkce" \
  -d "grant_type=password" \
  -d "username=john_doe" \
  -d "password=password123"
```

**Response:**
```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expires_in": 300,
  "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "token_type": "Bearer"
}
```

### JWT Token Structure

The JWT token contains:
- **Subject:** User ID
- **Roles:** In `resource_access.oauth2-pkce.roles`
- **Email:** User email
- **Name:** User full name
- **Issuer:** Keycloak realm URL

**Example JWT Claims:**
```json
{
  "sub": "user-uuid",
  "resource_access": {
    "oauth2-pkce": {
      "roles": ["USER", "PRODUCT"]
    }
  },
  "email": "john@example.com",
  "name": "John Doe"
}
```

## 🐛 Troubleshooting

### Service Won't Start

**Problem:** Service fails to start with configuration errors

**Solution:**
1. Ensure Config Server is running first
2. Check Config Server logs: `cd configserver && mvn spring-boot:run`
3. Verify configuration files exist in `configserver/src/main/resources/config/`

### Service Not Registering with Eureka

**Problem:** Service doesn't appear in Eureka dashboard

**Solution:**
1. Ensure Eureka Server is running: `http://localhost:8761`
2. Check service logs for connection errors
3. Verify network connectivity
4. Check `eureka.client.serviceUrl.defaultZone` in Config Server

### Database Connection Failed

**Problem:** Services can't connect to PostgreSQL

**Solution:**
1. Verify Docker containers are running: `docker-compose ps`
2. Check PostgreSQL is accessible: `docker-compose logs postgres`
3. Verify credentials in `.env` file
4. Ensure databases are created (auto-created by Hibernate)

### Keycloak Connection Failed

**Problem:** User Service can't connect to Keycloak

**Solution:**
1. Verify Keycloak is running: `docker-compose ps`
2. Access Keycloak admin console: `http://localhost:8443`
3. Check Keycloak logs: `docker-compose logs keycloak`
4. Verify realm `ecommerce-app` exists
5. Verify client `oauth2-pkce` is configured
6. Check User Service configuration for Keycloak admin credentials

### JWT Token Validation Failed

**Problem:** API Gateway returns 401 Unauthorized

**Solution:**
1. Verify token is not expired
2. Check token issuer matches Gateway configuration
3. Verify roles are present in JWT claims
4. Check Gateway logs for validation errors
5. Verify Keycloak realm settings match Gateway config:
   ```yaml
   spring.security.oauth2.resourceserver.jwt.issuer-uri: 
     http://localhost:8443/realms/ecommerce-app
   ```

### MongoDB Connection Failed

**Problem:** User Service can't connect to MongoDB

**Solution:**
1. Verify MongoDB is running: `docker-compose ps`
2. Check MongoDB logs: `docker-compose logs mongo`
3. Test connection: `mongosh mongodb://localhost:27017`
4. Verify User Service MongoDB configuration
5. Check network connectivity

### Gateway Returns 503 Service Unavailable

**Problem:** Gateway can't reach microservices

**Solution:**
1. Verify all services are registered in Eureka
2. Check service health endpoints
3. Review Gateway logs for routing errors
4. Verify service names match in Gateway configuration

### Circuit Breaker Always Open

**Problem:** Circuit breaker not closing after service recovery

**Solution:**
1. Check `waitDurationInOpenState` configuration (default: 10s)
2. Verify service is actually healthy
3. Review circuit breaker metrics in Actuator
4. Check failure rate threshold settings

### Kafka Connection Failed

**Problem:** Order or Notification service fails to connect to Kafka

**Solution:**
1. Ensure Kafka is running on `localhost:9092`
2. Check Kafka broker logs for errors
3. Verify Kafka topics are created (auto-created by Spring Cloud Stream)
4. Check service logs for connection errors:
   ```bash
   # Order Service logs
   tail -f order/logs/application.log
   
   # Notification Service logs
   tail -f notification/logs/application.log
   ```
5. Verify Spring Cloud Stream configuration in service YAML files
6. Test Kafka connectivity:
   ```bash
   # List Kafka topics
   kafka-topics.sh --list --bootstrap-server localhost:9092
   ```

### Events Not Being Consumed

**Problem:** Notification service not receiving order events

**Solution:**
1. Verify both Order and Notification services are running
2. Check that Kafka topic `order.exchange` exists
3. Verify consumer group `notification-group` is active
4. Check Order Service logs to confirm events are being published
5. Check Notification Service logs for consumption errors
6. Verify binding configurations match:
   - Order Service: `createOrder-out-0` → `order.exchange`
   - Notification Service: `orderEvent-in-0` ← `order.exchange`

### Observability Stack Issues

**Problem:** Grafana/Prometheus not showing data

**Solution:**
1. Verify observability stack is running: `cd grafana && docker-compose ps`
2. Check Prometheus targets: `http://localhost:9090/targets`
3. Verify services expose `/actuator/prometheus` endpoint
4. Check Grafana datasource configuration
5. Review Alloy logs for log collection issues

## 📚 Additional Resources

### Configuration Files

- [Gateway Configuration](configserver/src/main/resources/config/gateway-service.yml)
- [Order Service Configuration](configserver/src/main/resources/config/order-service.yml)
- [Product Service Configuration](configserver/src/main/resources/config/product-service.yml)
- [User Service Configuration](configserver/src/main/resources/config/user-service.yml)

### Monitoring Configuration

- [Prometheus Config](grafana/prometheus/prometheus.yml)
- [Loki Config](grafana/logging/loki-config.yaml)
- [Alloy Config](grafana/logging/alloy-local-config.yaml)
- [Grafana Datasources](grafana/datasources/datasources.yml)

## 🔮 Future Enhancements

### Security
- [x] Implement OAuth2 Resource Server in Gateway
- [x] Add Keycloak integration for IAM
- [x] Implement role-based access control (RBAC)
- [x] JWT token validation
- [ ] Add refresh token rotation
- [ ] Implement multi-factor authentication (MFA)
- [ ] Add OAuth2 authorization code flow
- [ ] Implement API key management for service-to-service
- [ ] Add fine-grained permissions

### Features
- [x] Migrate to Spring Cloud Stream with Kafka
- [x] Implement event-driven architecture for order notifications
- [ ] Add email notification integration
- [ ] Add SMS notification via Twilio/AWS SNS
- [ ] Add payment service integration
- [ ] Add inventory management service
- [ ] Implement search service with Elasticsearch
- [ ] Add recommendation engine
- [ ] Support multiple message brokers (RabbitMQ binder)

### DevOps
- [ ] Kubernetes deployment manifests
- [ ] Helm charts for easy deployment
- [ ] CI/CD pipeline (GitHub Actions/Jenkins)
- [ ] Infrastructure as Code (Terraform)
- [ ] Service mesh integration (Istio)

### Observability
- [ ] Custom Grafana dashboards
- [ ] Alert rules and notifications
- [ ] Distributed tracing enhancements
- [ ] Log analysis and anomaly detection
- [ ] Performance profiling

### Testing
- [ ] Integration tests
- [ ] Contract testing (Pact)
- [ ] Load testing (JMeter/Gatling)
- [ ] Chaos engineering (Chaos Monkey)

**Built with ❤️ using Spring Boot, Spring Cloud, and modern cloud-native technologies**
