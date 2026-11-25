# 🎬 Cinema Booking Backend

A RESTful API for cinema management and related operations.

## 📖 Overview

This project is a learning-oriented backend application built with Java 21 and Spring Boot.
Its primary goal is to provide backend functionality for managing cinema-related data.

It follows a modular monolith architecture, with functionality organized into domain-oriented modules.

## 🛠️ Technologies

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- PostgreSQL
- Hibernate
- Flyway
- Maven
- Lombok
- MapStruct
- SpringDoc OpenAPI
- JUnit 5
- Mockito

## ⚙️ Requirements

- JDK 21
- PostgreSQL
- Git

The project includes Maven Wrapper, so a separate Maven installation is not required.

Check your Java version:

```bash
java --version
```

## 🚀 Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/sfakaly/cinema-booking-backend.git
cd cinema-booking-backend
```

### 2. Configure the database

Create an empty PostgreSQL database named `cinema-booking-system`:

```sql
CREATE DATABASE "cinema-booking-system";
```

By default, the application connects to:
```text
jdbc:postgresql://localhost:5432/cinema-booking-system
```

The default local database credentials are:
- Username: `postgres`
- Password: `local_pass`

If your local PostgreSQL credentials differ, set the following environment variables (or update `src/main/resources/application.yaml`):

For macOS and Linux:
```bash
export DB_USERNAME=postgres
export DB_PASSWORD=your_password
```

For Windows:
```shell
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_password"
```

### 3. Run the application

For macOS and Linux:
```bash
./mvnw spring-boot:run
```

For Windows:
```shell
.\mvnw.cmd spring-boot:run
```

The application starts on port 8080 by default.

Flyway automatically validates and applies database migrations during application startup.

### 4. API documentation

The API documentation is generated using SpringDoc OpenAPI.

Once the application is running, you can access:

- Swagger UI: http://localhost:8080/swagger-ui/index.html#/
- OpenAPI Specification: http://localhost:8080/v3/api-docs

## 🗄️ Database Architecture

The database schema is managed using Flyway migrations. 

![Cinema database schema](./docs/database/cinema_booking_backend.svg)

## 📄 Project Purpose

This project was created for educational and portfolio purposes.

## 🔗 Author

### sfakaly

GitHub: https://github.com/sfakaly