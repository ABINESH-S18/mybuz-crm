# MyBuz Enterprise CRM Platform

> A comprehensive, AI-powered Customer Relationship Management platform built on modern microservices architecture

## 🚀 Overview

MyBuz is an enterprise-grade CRM platform designed to manage the complete customer lifecycle from lead capture to conversion. Built with Spring Boot microservices and Angular frontend, it provides advanced features like AI-powered lead scoring, automated routing, sentiment analysis, and comprehensive business process management.

## 🏗️ Architecture

### Microservices Architecture
```
┌─────────────────────────────────────────────────────────────────┐
│                    Angular Frontend (4200)                      │
└────────────────────────────┬────────────────────────────────────┘
                             │ HTTP/REST
                             ↓
┌─────────────────────────────────────────────────────────────────┐
│                   API Gateway (7080)                            │
│             Spring Cloud Gateway + JWT Filter                   │
└────────────┬────────────────────────────────────┬───────────────┘
             │                                     │
             │ Service Discovery                   │ Routing
             ↓                                     ↓
┌────────────────────────┐          ┌─────────────────────────────┐
│  Eureka Server (8761)  │          │   Backend Services          │
│  Service Registry      │          ├─────────────────────────────┤
└────────────────────────┘          │ Auth Service (8081)         │
                                    │ MyBuz CRM API (8080)        │
                                    │   - 68 Business Modules     │
                                    └──────────┬──────────────────┘
                                               │
                    ┌──────────────────────────┼──────────────────┐
                    ↓                          ↓                  ↓
         ┌──────────────────┐      ┌──────────────────┐  ┌──────────────┐
         │  PostgreSQL      │      │     Redis        │  │    Kafka     │
         │  (5432)          │      │     (6379)       │  │    (9092)    │
         │  Primary DB      │      │  Cache/Session   │  │   Events     │
         └──────────────────┘      └──────────────────┘  └──────────────┘
```

## 🛠️ Technology Stack

### Backend Technologies
- **Spring Boot**: 3.5.10 (CRM API), 3.2.0 (Gateway, Auth, Eureka)
- **Spring Cloud**: 2024.0.0 (CRM API), 2023.0.0 (Gateway, Auth, Eureka)
- **Java**: 17 LTS
- **Database**: PostgreSQL 15
- **Cache**: Redis 7
- **Message Broker**: Apache Kafka
- **Security**: JWT (HS256), Spring Security, 2FA (TOTP)
- **Search**: Elasticsearch 8.11.3 (configurable)
- **Documentation**: OpenAPI 3.0 (Swagger UI)

### Frontend Technologies
- **Angular**: 21.0.5
- **TypeScript**: 5.9.0
- **UI Library**: PrimeNG 21.0.2
- **State Management**: NgRx Store 18.1.0
- **Charts**: Chart.js 4.4.0
- **PWA**: Service Worker support

### DevOps & Infrastructure
- **Containerization**: Docker & Docker Compose
- **Monitoring**: Prometheus + Grafana
- **Load Balancer**: Nginx (production)
- **Build Tool**: Maven (Backend), Angular CLI (Frontend)

## 🎯 Key Features

### 🤖 AI-Powered Lead Management
- **Intelligent Lead Scoring**: AI algorithms analyze lead behavior and assign scores (0-100)
- **Sentiment Analysis**: Automatic sentiment detection from lead descriptions
- **Automated Routing**: MVEL-based rules for intelligent lead assignment
- **Predictive Analytics**: Conversion probability prediction

### 📊 Comprehensive CRM Modules (68 Modules)
- **Sales**: Leads, Accounts, Contacts, Opportunities, Quotes, Orders
- **Marketing**: Campaigns, Email Marketing, Lead Nurturing
- **Customer Service**: Cases, SLA Management, Knowledge Base
- **Financial**: Invoicing, Payments, Revenue Recognition, Commissions
- **Analytics**: Reports, Dashboards, Forecasting

### 🔐 Enterprise Security
- **Authentication**: JWT-based stateless authentication
- **Authorization**: Role-Based Access Control (RBAC)
- **Multi-Factor Authentication**: TOTP-based 2FA
- **Single Sign-On**: SAML2 and OAuth2 support
- **Enterprise Integration**: LDAP directory support

### 🚀 Performance & Scalability
- **Microservices**: Independent scaling and deployment
- **Caching**: Redis for high-performance data access
- **Event-Driven**: Kafka for asynchronous processing
- **Load Balancing**: Client-side load balancing with Eureka

## 📁 Project Structure

```
mybuz-crm/
├── mybuz-eureka/              # Service Discovery (8761)
├── mybuz-gateway/             # API Gateway (7080)
├── mybuz-auth-service/        # Authentication Service (8081)
├── mybuzapi/                  # Core CRM API (8080)
│   └── src/main/java/com/mybuz/
│       ├── lead/              # Lead Management
│       ├── account/           # Account Management
│       ├── contact/           # Contact Management
│       ├── opportunity/       # Opportunity Management
│       ├── workflow/          # Workflow Engine
│       ├── security/          # Security & RBAC
│       └── ... (65+ modules)
├── mybuzui/                   # Angular Frontend (4200)
│   └── src/app/
│       ├── features/          # Feature modules (58 modules)
│       ├── core/              # Core services & guards
│       └── shared/            # Shared components
└── docker-compose.yml         # Docker orchestration
```

## 🚀 Quick Start

### Prerequisites
- **Java 17+** (OpenJDK recommended)
- **Node.js 18+** and npm
- **Docker & Docker Compose**
- **PostgreSQL 15+**
- **Redis 7+**

### 1. Clone Repository
```bash
git clone <repository-url>
cd mybuz-crm
```

### 2. Start Infrastructure Services
```bash
# Start PostgreSQL and Redis
docker-compose up -d postgres redis
```

### 3. Start Backend Services (in order)
```bash
# 1. Start Eureka Service Discovery
cd mybuz-eureka
./mvnw spring-boot:run

# 2. Start Auth Service (new terminal)
cd mybuz-auth-service
./mvnw spring-boot:run

# 3. Start API Gateway (new terminal)
cd mybuz-gateway
./mvnw spring-boot:run

# 4. Start CRM API (new terminal)
cd mybuzapi
./mvnw spring-boot:run
```

### 4. Start Frontend
```bash
cd mybuzui
npm install
npm start
```

### 5. Access Application
- **Frontend**: http://localhost:4200
- **API Gateway**: http://localhost:7080
- **Eureka Dashboard**: http://localhost:8761
- **Swagger UI**: http://localhost:7080/swagger-ui.html

## 🔧 Configuration

### Database Configuration
```properties
# PostgreSQL Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/mybuz_new
spring.datasource.username=postgres
spring.datasource.password=password
spring.jpa.hibernate.ddl-auto=update
```

### JWT Configuration
```properties
# JWT Settings
jwt.secret=your-256-bit-secret-key
jwt.access-token-expiry=86400000  # 24 hours
jwt.refresh-token-expiry=604800000  # 7 days
```

### Redis Configuration
```properties
# Redis Cache Configuration
spring.redis.host=localhost
spring.redis.port=6379
spring.cache.redis.time-to-live=600000  # 10 minutes
```

## 🌐 Service Ports

| Service | Port | Public Access | Description |
|---------|------|---------------|-------------|
| Frontend (Angular) | 4200 | ✅ | User Interface |
| API Gateway | 7080 | ✅ | Main API Entry Point |
| CRM API | 8080 | ❌ | Core Business Logic |
| Auth Service | 8081 | ❌ | Authentication |
| Eureka Server | 8761 | ❌ | Service Discovery |
| PostgreSQL | 5432 | ❌ | Primary Database |
| Redis | 6379 | ❌ | Cache & Sessions |
| Kafka | 9092 | ❌ | Event Streaming |

## 📚 API Documentation

### Authentication
```bash
# Login to get JWT token
curl -X POST http://localhost:7080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "password123"}'
```

### Lead Management
```bash
# Create a new lead
curl -X POST http://localhost:7080/api/leads \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@gmail.com",
    "company": "Acme Corp",
    "leadSource": "Website",
    "status": "New"
  }'

# Get all leads
curl -X GET http://localhost:7080/api/leads \
  -H "Authorization: Bearer <token>"

# Convert lead to contact/opportunity
curl -X POST http://localhost:7080/api/leads/{id}/convert \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"createOpportunity": true, "opportunityName": "Acme Deal"}'
```

### Interactive API Documentation
- **Swagger UI**: http://localhost:7080/swagger-ui.html
- **API Docs**: http://localhost:7080/api-docs

## 🧪 Testing

### Backend Testing
```bash
# Run unit tests
cd mybuzapi
./mvnw test

# Run integration tests
./mvnw verify

# Generate test coverage report
./mvnw jacoco:report
```

### Frontend Testing
```bash
# Run unit tests
cd mybuzui
npm test

# Run e2e tests
npm run e2e

# Generate coverage report
npm run test:coverage
```

## 📊 Business Modules

### Core CRM (15 modules)
- **lead** - Lead capture and qualification
- **account** - Customer account management
- **contact** - Contact information management
- **opportunity** - Sales pipeline management
- **quote** - Sales quotation generation
- **order** - Order processing
- **invoice** - Invoicing and billing
- **payment** - Payment processing
- **contract** - Contract management
- **product** - Product catalog
- **campaign** - Marketing campaigns
- **email** - Email management
- **activity** - Activity tracking
- **task** - Task management
- **calendar** - Scheduling

### Advanced Features (20+ modules)
- **leadscoring** - AI-powered lead scoring
- **leadqualification** - Lead qualification workflows
- **workflow** - Business process automation
- **rbac** - Role-based access control
- **audit** - Audit logging and compliance
- **reporting** - Advanced analytics
- **integration** - Third-party integrations
- **mobile** - Mobile API support
- **customfields** - Dynamic field management
- **bulk** - Bulk operations

## 🔐 Security Features

### Authentication & Authorization
- **JWT Tokens**: Stateless authentication with HS256 algorithm
- **Role-Based Access Control**: Granular permissions system
- **Two-Factor Authentication**: TOTP-based 2FA support
- **Single Sign-On**: SAML2 and OAuth2 integration
- **LDAP Integration**: Enterprise directory support

### Data Security
- **Encryption**: AES-256 for sensitive data
- **Audit Trail**: Complete change tracking
- **Soft Delete**: Data retention for compliance
- **Session Management**: Redis-backed sessions
- **CORS Protection**: Configured for security

## 📈 Monitoring & Observability

### Health Monitoring
```bash
# Check service health
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:7080/actuator/health
```

### Metrics Collection
- **Prometheus**: Metrics scraping from `/actuator/prometheus`
- **Grafana**: Visualization dashboards
- **Micrometer**: Application metrics
- **Distributed Tracing**: Request correlation across services

### Logging
- **Structured Logging**: JSON format with correlation IDs
- **Log Levels**: Configurable per package
- **SQL Logging**: Query performance monitoring
- **Audit Logging**: Business event tracking

## 🚀 Deployment

### Docker Deployment
```bash
# Build and start all services
docker-compose up -d

# Scale specific services
docker-compose up -d --scale mybuz-api=3

# View logs
docker-compose logs -f mybuz-api
```

### Production Considerations
- **Environment Variables**: Externalize configuration
- **Secrets Management**: Use Docker secrets or Vault
- **Load Balancing**: Nginx reverse proxy
- **SSL/TLS**: Enable HTTPS in production
- **Database**: Use managed PostgreSQL service
- **Monitoring**: Set up Prometheus + Grafana stack

## 🔧 Development

### Code Style
- **Backend**: Google Java Style Guide
- **Frontend**: Angular Style Guide
- **Linting**: ESLint (Frontend), Checkstyle (Backend)
- **Formatting**: Prettier (Frontend), Google Java Format (Backend)

### Git Workflow
```bash
# Feature development
git checkout -b feature/lead-scoring
git commit -m "feat: implement AI lead scoring algorithm"
git push origin feature/lead-scoring

# Create pull request for review
```

### IDE Setup
- **IntelliJ IDEA**: Recommended for backend development
- **VS Code**: Recommended for frontend development
- **Extensions**: Spring Boot, Angular Language Service

## 🤝 Contributing

1. **Fork** the repository
2. **Create** a feature branch (`git checkout -b feature/amazing-feature`)
3. **Commit** your changes (`git commit -m 'Add amazing feature'`)
4. **Push** to the branch (`git push origin feature/amazing-feature`)
5. **Open** a Pull Request

### Development Guidelines
- Write comprehensive tests for new features
- Follow existing code style and conventions
- Update documentation for API changes
- Ensure all tests pass before submitting PR

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🆘 Support

### Documentation
- **API Documentation**: Available at `/swagger-ui.html`
- **Architecture Guide**: See `APPLICATION_ARCHITECTURE.md`
- **Module Documentation**: Individual module guides in `/docs`

### Getting Help
- **Issues**: Create GitHub issues for bugs and feature requests
- **Discussions**: Use GitHub Discussions for questions
- **Wiki**: Check project wiki for additional documentation

## 🎯 Roadmap

### Upcoming Features
- **Mobile Apps**: iOS and Android native apps
- **Advanced Analytics**: Machine learning insights
- **Workflow Designer**: Visual workflow builder
- **Integration Hub**: Pre-built integrations
- **Multi-tenancy**: SaaS deployment support

### Performance Improvements
- **Elasticsearch**: Advanced search capabilities
- **GraphQL**: Flexible API queries
- **WebSocket**: Real-time updates
- **Microservices Mesh**: Istio service mesh

---

## 📊 Project Statistics

- **Backend Modules**: 68 business modules
- **Frontend Modules**: 58 feature modules
- **API Endpoints**: 200+ REST endpoints
- **Database Tables**: 100+ entities
- **Test Coverage**: 85%+ (target)
- **Documentation**: Comprehensive API docs

---

**Built with ❤️ by the MyBuz Team**

*Last Updated: March 2024*

