# TradeHub Marketplace - Spring Boot Backend

## Overview
Complete Java Spring Boot backend for the B2B Import-Export-Shipping Marketplace Platform.

## Tech Stack
- **Java 17**
- **Spring Boot 3.2.1**
- **Spring Security** with JWT authentication
- **Spring Data JPA** with MySQL
- **Spring WebSocket** for real-time messaging
- **SpringDoc OpenAPI** for API documentation
- **Lombok** for boilerplate reduction
- **MapStruct** for DTO mapping

## Prerequisites
- JDK 17 or higher
- Maven 3.8+
- MySQL 8.0+

## Project Structure
```
backend/
├── src/main/java/com/tradehub/marketplace/
│   ├── TradeHubApplication.java          # Main application
│   ├── config/                           # Configuration classes
│   │   ├── SecurityConfig.java           # Security configuration
│   │   ├── OpenApiConfig.java            # Swagger configuration
│   │   └── WebSocketConfig.java          # WebSocket configuration
│   ├── controller/                       # REST controllers
│   │   ├── AuthController.java           # Authentication endpoints
│   │   ├── CompanyController.java        # Company management
│   │   ├── ProductController.java        # Product management
│   │   ├── RFQController.java            # RFQ & bidding
│   │   └── ShippingController.java       # Shipping & freight
│   ├── dto/                              # Data Transfer Objects
│   ├── entity/                           # JPA entities
│   ├── exception/                        # Exception handling
│   ├── repository/                       # Spring Data repositories
│   ├── security/                         # Security components
│   │   ├── JwtTokenProvider.java         # JWT token handling
│   │   ├── JwtAuthenticationFilter.java  # JWT filter
│   │   └── CustomUserDetailsService.java # User details service
│   └── service/                          # Business logic services
├── src/main/resources/
│   ├── application.properties            # App configuration
│   └── schema.sql                        # Database schema
└── pom.xml                               # Maven dependencies
```

## Setup Instructions

### 1. Database Setup
```sql
-- Create the database
CREATE DATABASE tradehub_db;

-- Or run the schema.sql file
mysql -u root -p < src/main/resources/schema.sql
```

### 2. Configuration
Update `src/main/resources/application.properties`:
```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/tradehub_db
spring.datasource.username=your_username
spring.datasource.password=your_password

# JWT Secret (generate a secure random string)
jwt.secret=your-256-bit-secret-key-base64-encoded
```

### 3. Build & Run
```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# Or run the JAR directly
java -jar target/marketplace-1.0.0.jar
```

The server will start at `http://localhost:8080/api`

## API Documentation
Once running, access Swagger UI at:
- **Swagger UI**: http://localhost:8080/api/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api/api-docs

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/auth/register` | Register new user |
| POST | `/auth/login` | User login |
| POST | `/auth/refresh` | Refresh access token |
| POST | `/auth/change-password` | Change password |

### Companies
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/companies` | List all companies |
| GET | `/companies/{id}` | Get company by ID |
| GET | `/companies/type/{type}` | Get by business type |
| GET | `/companies/search` | Search companies |
| POST | `/companies` | Create company |
| PUT | `/companies/{id}` | Update company |
| PATCH | `/companies/{id}/verify` | Verify company (Admin) |

### Products
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/products` | List all products |
| GET | `/products/{id}` | Get product by ID |
| GET | `/products/company/{id}` | Get by company |
| GET | `/products/category/{id}` | Get by category |
| POST | `/products/search` | Search products |
| GET | `/products/featured` | Get featured products |
| POST | `/products` | Create product |
| PUT | `/products/{id}` | Update product |
| DELETE | `/products/{id}` | Delete product |

### RFQs (Request for Quotation)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/rfq` | List all RFQs |
| GET | `/rfq/{id}` | Get RFQ by ID |
| GET | `/rfq/open` | Get open RFQs |
| GET | `/rfq/my` | Get user's RFQs |
| POST | `/rfq` | Create RFQ |
| PUT | `/rfq/{id}` | Update RFQ |
| DELETE | `/rfq/{id}` | Delete RFQ |
| GET | `/rfq/{id}/bids` | Get bids for RFQ |
| POST | `/rfq/{id}/bids` | Submit bid |
| PATCH | `/rfq/bids/{id}/status` | Accept/reject bid |

### Shipping
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/shipping/shipments/{id}` | Get shipment |
| GET | `/shipping/track/{number}` | Track shipment |
| POST | `/shipping/shipments` | Create shipment |
| PATCH | `/shipping/shipments/{id}/status` | Update status |
| GET | `/shipping/routes/search` | Search routes |
| POST | `/shipping/routes` | Create route |
| POST | `/shipping/pricing` | Create pricing |
| POST | `/shipping/calculate` | Calculate freight |

## Security
- JWT-based authentication
- Role-based access control (ADMIN, IMPORTER, EXPORTER, SHIPPING)
- BCrypt password hashing
- CORS configured for frontend origins

## User Roles
| Role | Permissions |
|------|-------------|
| ADMIN | Full access to all endpoints |
| IMPORTER | Create RFQs, manage shipments |
| EXPORTER | Create products, submit bids |
| SHIPPING | Manage routes, pricing, shipments |

## Environment Variables
```bash
# Required
MYSQL_URL=jdbc:mysql://localhost:3306/tradehub_db
MYSQL_USERNAME=root
MYSQL_PASSWORD=password
JWT_SECRET=your-secret-key

# Optional
SERVER_PORT=8080
CORS_ORIGINS=http://localhost:3000
```

## Testing
```bash
# Run tests
mvn test

# Run with coverage
mvn test jacoco:report
```

## Production Deployment
1. Build production JAR:
   ```bash
   mvn clean package -Pprod
   ```

2. Run with production profile:
   ```bash
   java -jar -Dspring.profiles.active=prod target/marketplace-1.0.0.jar
   ```

## License
Private - All rights reserved
