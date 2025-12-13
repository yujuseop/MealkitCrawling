# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

MealkitCrawling is a Spring Boot 4.0.0 application designed for crawling and storing meal kit information. The project uses JSoup for web scraping, PostgreSQL for data persistence, and Spring Data JPA for database operations.

## Development Commands

### Build and Run
```bash
# Build the project
./mvnw clean install

# Run the application
./mvnw spring-boot:run

# Run tests
./mvnw test

# Run a specific test class
./mvnw test -Dtest=MealkitCrawlingApplicationTests

# Run a specific test method
./mvnw test -Dtest=ClassName#methodName

# Package the application
./mvnw package
```

### Windows-specific commands
```bash
# Use mvnw.cmd on Windows
mvnw.cmd clean install
mvnw.cmd spring-boot:run
```

## Architecture

### Technology Stack
- **Framework**: Spring Boot 4.0.0 with Java 17
- **Web Scraping**: JSoup 1.17.2 for HTML parsing and data extraction
- **Database**: PostgreSQL with Spring Data JPA and Hibernate ORM
- **Security**: Spring Security (configured but implementation pending)
- **API Documentation**: SpringDoc OpenAPI 2.3.0 (Swagger UI)
- **Template Engine**: Thymeleaf for server-side rendering
- **Build Tool**: Maven
- **Code Generation**: Lombok 1.18.34

### Expected Layered Architecture

The project follows a standard Spring Boot multi-layer architecture pattern:

```
├── controller/     - REST API endpoints, handles HTTP requests
├── service/        - Business logic, crawling orchestration, JSoup scraping
├── repository/     - Spring Data JPA repositories for database access
├── entity/         - JPA entities mapped to PostgreSQL tables
├── config/         - Spring configuration classes (Security, OpenAPI, etc.)
└── dto/           - Data Transfer Objects for API contracts
```

**Note**: The project is in early stages. Currently only the main application class exists. When implementing features, follow this layered pattern.

### Crawling/Scraping Implementation Pattern

When implementing crawling services:
1. Create service classes in `service/` package that use JSoup for HTML parsing
2. Store extracted data using JPA entities in `entity/` package
3. Persist to PostgreSQL via repository interfaces in `repository/` package
4. Expose REST endpoints in `controller/` package to trigger crawls or retrieve data

## Configuration

### Environment Variables
The application uses environment variables loaded from a `.env` file:
- `DATABASE_URL` - PostgreSQL connection URL
- `DATABASE_USERNAME` - Database username
- `DATABASE_PASSWORD` - Database password
- `SERVER_PORT` - Application server port

Configuration files:
- `application.yml` - Main Spring configuration (datasource, JPA settings, server port)
- `application.properties` - Imports `.env` file for environment-specific settings

### Database Configuration
- **ORM**: Hibernate with `ddl-auto: update` (automatically updates schema)
- **SQL Logging**: Enabled with formatted output (debug mode on)
- **Driver**: PostgreSQL JDBC driver

## Key Dependencies

- **spring-boot-starter-web** - REST API support
- **spring-boot-starter-data-jpa** - Database abstraction
- **postgresql** - PostgreSQL JDBC driver
- **jsoup** - Web scraping and HTML parsing
- **spring-boot-starter-security** - Authentication/authorization
- **spring-boot-starter-thymeleaf** - Server-side templates
- **lombok** - Reduces boilerplate code
- **springdoc-openapi-starter-webmvc-ui** - API documentation UI

## Package Convention

Use `com.example.MealkitCrawling` as the root package. Organize sub-packages by layer:
- `com.example.MealkitCrawling.controller`
- `com.example.MealkitCrawling.service`
- `com.example.MealkitCrawling.repository`
- `com.example.MealkitCrawling.entity`
- `com.example.MealkitCrawling.config`
- `com.example.MealkitCrawling.dto`
