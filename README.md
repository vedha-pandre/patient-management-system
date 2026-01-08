# Patient Management System

A comprehensive microservices-based healthcare management system built with Spring Boot, featuring authentication, patient management, billing, and analytics capabilities.

## 🏗️ Architecture

This system follows a microservices architecture with the following components:

```
┌─────────────────┐
│   API Gateway   │ :4004
└────────┬────────┘
         │
    ┌────┴────────────────────────────┐
    │                                 │
┌───▼────────┐              ┌────────▼──────┐
│Auth Service│ :4005        │Patient Service│ :4000
└────────────┘              └───────┬───────┘
                                    │
                         ┌──────────┼──────────┐
                         │          │          │
                    ┌────▼───┐  ┌──▼────┐ ┌───▼────────┐
                    │Billing │  │ Kafka │ │ Analytics  │
                    │Service │  │ :9092 │ │ Service    │
                    │:4001   │  └───────┘ │ :4002      │
                    └────────┘             └────────────┘
```

## 🚀 Services

### 1. **API Gateway** (Port: 4004)
- Entry point for all client requests
- Routes traffic to appropriate microservices
- Built with Spring Cloud Gateway
- JWT validation for protected endpoints

### 2. **Auth Service** (Port: 4005)
- User authentication and authorization
- JWT token generation and validation
- PostgreSQL database for user storage
- Spring Security implementation

### 3. **Patient Service** (Port: 4000)
- Patient CRUD operations
- Medical records management
- Communicates with Billing Service via gRPC
- Publishes events to Kafka
- PostgreSQL database

### 4. **Billing Service** (Ports: 4001 REST, 9001 gRPC)
- Billing and invoice management
- gRPC server for inter-service communication
- RESTful API for external access

### 5. **Analytics Service** (Port: 4002)
- Consumes events from Kafka
- Real-time analytics and reporting
- Event-driven architecture

## 🛠️ Technology Stack

### Backend
- **Java 21** - Programming language
- **Spring Boot 3.x/4.x** - Application framework
- **Spring Cloud Gateway** - API Gateway
- **Spring Security** - Authentication & Authorization
- **Spring Data JPA** - Data persistence
- **Spring Kafka** - Event streaming

### Communication
- **gRPC** - Inter-service communication (Patient ↔ Billing)
- **REST API** - Client-facing APIs
- **Apache Kafka 3.7.0** - Event streaming

### Database
- **PostgreSQL** - Primary database
  - Auth Service DB (Port: 5001)
  - Patient Service DB (Port: 5433)

### Security
- **JWT (JSON Web Tokens)** - Authentication
- **Spring Security** - Authorization

### DevOps
- **Docker** - Containerization
- **Docker Compose** - Multi-container orchestration
- **Maven** - Build tool

### Documentation
- **SpringDoc OpenAPI** - API documentation (Swagger UI)

## 📋 Prerequisites

- **Java 21** or higher
- **Maven 3.6+**
- **Docker** and **Docker Compose**
- **Git**

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd "Patient Management"
```

### 2. Create Docker Network

```bash
docker network create internal
```

### 3. Build Services

Build all services using Maven:

```bash
# Build Auth Service
cd auth-service
mvn clean package -DskipTests
cd ..

# Build Patient Service
cd patient-service
mvn clean package -DskipTests
cd ..

# Build Billing Service
cd billing-service
mvn clean package -DskipTests
cd ..

# Build Analytics Service
cd analytics-service
mvn clean package -DskipTests
cd ..

# Build API Gateway
cd api-gateway
mvn clean package -DskipTests
cd ..
```

### 4. Start the Application

```bash
docker-compose up -d
```

### 5. Verify Services

Check if all services are running:

```bash
docker-compose ps
```

Expected output:
```
NAME                   STATUS
analytics-service      Up
api-gateway            Up
auth-service           Up
auth-service-db        Up (healthy)
billing-service        Up
kafka                  Up
patient-service        Up
patient-service-db     Up (healthy)
```

## 📡 API Endpoints

### Base URLs
- **API Gateway**: `http://localhost:4004`
- **Auth Service**: `http://localhost:4005`
- **Patient Service**: `http://localhost:4000`
- **Billing Service**: `http://localhost:4001`
- **Analytics Service**: `http://localhost:4002`

### Auth Service Endpoints
```
POST   /auth/register     - Register new user
POST   /auth/login        - Login and get JWT token
POST   /auth/logout       - Logout user
GET    /auth/validate     - Validate JWT token
```

### Patient Service Endpoints (via Gateway)
```
GET    /api/patients              - Get all patients
GET    /api/patients/{id}         - Get patient by ID
POST   /api/patients              - Create new patient
PUT    /api/patients/{id}         - Update patient
DELETE /api/patients/{id}         - Delete patient
```

### API Documentation
- **Auth Service**: http://localhost:4005/swagger-ui.html
- **Patient Service**: http://localhost:4000/swagger-ui.html

## 🔐 Authentication Flow

1. Register/Login via Auth Service to get JWT token:
```bash
curl -X POST http://localhost:4005/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"password"}'
```

2. Use the JWT token in subsequent requests:
```bash
curl -X GET http://localhost:4004/api/patients \
  -H "Authorization: Bearer <your-jwt-token>"
```

## 🗄️ Database Access

### Auth Service Database
```bash
psql -h localhost -p 5001 -U admin_user -d db
# Password: password
```

### Patient Service Database
```bash
psql -h localhost -p 5433 -U admin_user -d db
# Password: password
```

## 📊 Kafka

### Access Kafka
```bash
# List topics
docker exec -it kafka kafka-topics.sh --bootstrap-server localhost:9092 --list

# Consume messages
docker exec -it kafka kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 \
  --topic patient-events \
  --from-beginning
```

### Kafka Configuration
- **Internal**: `kafka:9092` (for services)
- **External**: `localhost:9094` (for local testing)

## 🧪 Testing

### Run Unit Tests
```bash
# Test specific service
cd <service-name>
mvn test

# Test all services
mvn test -f auth-service/pom.xml
mvn test -f patient-service/pom.xml
mvn test -f billing-service/pom.xml
mvn test -f analytics-service/pom.xml
mvn test -f api-gateway/pom.xml
```

### Integration Tests
```bash
cd integration-tests
mvn test
```

## 📁 Project Structure

```
Patient Management/
├── api-gateway/              # API Gateway service
├── auth-service/             # Authentication service
├── patient-service/          # Patient management service
├── billing-service/          # Billing service (gRPC)
├── analytics-service/        # Analytics service (Kafka consumer)
├── integration-tests/        # Integration tests
├── api-request/              # API request examples
├── grpc-request/             # gRPC request examples
├── docker-compose.yml        # Docker Compose configuration
└── README.md                 # This file
```

### Service Structure (Example: patient-service)
```
patient-service/
├── src/
│   ├── main/
│   │   ├── java/com/pm/
│   │   │   ├── controller/      # REST controllers
│   │   │   ├── service/         # Business logic
│   │   │   ├── repository/      # Data access layer
│   │   │   ├── model/           # Domain models
│   │   │   ├── dto/             # Data transfer objects
│   │   │   └── config/          # Configuration classes
│   │   ├── proto/               # gRPC proto files
│   │   └── resources/
│   │       └── application.properties
│   └── test/                    # Unit tests
├── Dockerfile
└── pom.xml
```

## 🛑 Stopping the Application

```bash
# Stop all services
docker-compose down

# Stop and remove volumes (clears database data)
docker-compose down -v
```

## 🔧 Configuration

### Environment Variables

Key environment variables can be modified in `docker-compose.yml`:

```yaml
# Database Configuration
POSTGRES_DB: db
POSTGRES_USER: admin_user
POSTGRES_PASSWORD: password

# Kafka Configuration
SPRING_KAFKA_BOOTSTRAP_SERVERS: kafka:9092

# Service Communication
BILLING_SERVICE_ADDRESS: billing-service
BILLING_SERVICE_GRPC_PORT: 9001
```

### Application Properties

Each service has its own `application.properties` file in `src/main/resources/`:
- Database connection settings
- Server port configuration
- Logging levels
- Service-specific configurations

## 🐛 Troubleshooting

### Service Not Starting
```bash
# Check service logs
docker-compose logs <service-name>

# Example
docker-compose logs patient-service
```

### Database Connection Issues
```bash
# Check database health
docker-compose ps

# Restart database
docker-compose restart auth-service-db
docker-compose restart patient-service-db
```

### Kafka Issues
```bash
# Check Kafka logs
docker-compose logs kafka

# Restart Kafka
docker-compose restart kafka
```

### Port Already in Use
If ports are already in use, modify the port mappings in `docker-compose.yml`:
```yaml
ports:
  - "4000:4000"  # Change left side to available port
```

