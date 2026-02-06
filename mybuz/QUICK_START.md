# MyBuz CRM - Quick Start Guide

## ✅ Migration Complete!

Your MyBuz CRM application has been successfully converted to a **single Spring Boot application** with one unified ApplicationContext.

## What Changed?

### Before
- 58 separate `*ServiceApplication.java` classes
- Multiple `@SpringBootApplication` annotations
- Potential bean conflicts
- Complex deployment

### After
- ✅ **ONE** main class: `MybuzApplication.java`
- ✅ **ONE** ApplicationContext
- ✅ All business logic preserved
- ✅ Simplified deployment

## Running the Application

### Option 1: Maven Wrapper (Recommended)
```bash
.\mvnw.cmd spring-boot:run
```

### Option 2: Build and Run JAR
```bash
.\mvnw.cmd clean package -DskipTests
java -jar target/mybuz-crm-0.0.1-SNAPSHOT.jar
```

### Option 3: IDE
Run `com.mybuz.MybuzApplication` main method directly from your IDE

## Access Your Application

Once started, access:

| Service | URL |
|---------|-----|
| Main Application | http://localhost:8080 |
| H2 Database Console | http://localhost:8080/h2-console |
| Swagger API Docs | http://localhost:8080/swagger-ui.html |
| GraphiQL Interface | http://localhost:8080/graphiql |
| Health Check | http://localhost:8080/actuator/health |

### H2 Console Login
- **JDBC URL:** `jdbc:h2:mem:mybuz`
- **Username:** `sa`
- **Password:** (leave empty)

## Available Modules

All 50+ modules are now part of one application:

**Core:** account, activity, audit, auth, bulk, businesshours, calendar

**Business:** campaign, commission, contact, contract, customfields, dashboard, document

**Data:** duplicate, dynamicfields, elasticsearch, email, favorites, graphql

**Integration:** i18n, importexport, integration, invoice, knowledgebase

**Sales:** lead, opportunity, order, payment, product, quote, quotetocash

**Management:** rbac, relationships, report, reporting, revenuerecognition

**Operations:** salesforecast, scheduledreports, search, securitygroups, settings

**Service:** sla, studio, surveys, tags, territory, theme, timeline

**System:** user, validation, workflow

## API Endpoints

All module endpoints are available under their respective paths:

```
/api/accounts
/api/leads
/api/opportunities
/api/contacts
/api/campaigns
/api/products
/api/quotes
/api/invoices
... and 40+ more!
```

## Configuration

Edit `src/main/resources/application.properties` to:

- Switch from H2 to PostgreSQL
- Enable Eureka service discovery
- Enable Elasticsearch
- Configure email, Kafka, Redis, etc.

## Build Information

- **Java Version:** 21
- **Spring Boot:** 3.2.2
- **Total Source Files:** 509
- **Build Time:** ~10 seconds
- **Package Size:** Check `target/mybuz-crm-0.0.1-SNAPSHOT.jar`

## Troubleshooting

### Port Already in Use
```bash
# Change port in application.properties
server.port=8081
```

### Database Connection Issues
Currently using H2 in-memory database (no setup needed). To use PostgreSQL:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/mybuz
spring.datasource.username=postgres
spring.datasource.password=your_password
```

### Bean Conflicts
All known conflicts have been resolved. If you encounter new ones, check the bean names in the error message.

## Development Tips

1. **Hot Reload:** Use Spring DevTools for automatic restart
2. **Debugging:** Set breakpoints in any module's code
3. **Testing:** All modules share the same test context
4. **Logging:** Configure in `application.properties`

## Next Steps

1. ✅ Application is ready to run
2. Test your critical endpoints
3. Configure production database
4. Set up environment-specific properties
5. Deploy to your environment

## Support

For issues or questions:
1. Check `MIGRATION_SUMMARY.md` for detailed changes
2. Review application logs
3. Check Spring Boot documentation

---

**Status:** ✅ Ready to Run
**Last Updated:** February 5, 2026
