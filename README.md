# 🛒 Order Management API

RESTful API for managing customers, products, and orders, built with Spring Boot.

## 🚀 Features

- 🔐 Authentication & Authorization with JWT
- 👤 User management with roles
- 📦 Product management
- 🧑‍💼 Customer management
- 🧾 Order creation and status management
- 📄 Pagination and filtering
- 🧪 Unit and integration testing (JUnit + Mockito + H2)
- 🐳 Dockerized application with PostgreSQL

---

## 🛠️ Tech Stack

- Java 17
- Spring Boot
- Spring Security (JWT)
- Spring Data JPA
- PostgreSQL
- H2 (for testing)
- Maven
- Docker & Docker Compose

---

## 🐳 Run with Docker

### 1. Build the project
```bash
mvn clean package -DskipTests
2. Run containers
docker compose up --build
3. Access the API
http://localhost:8080
🧪 Running Tests
mvn test
Uses H2 in-memory database
Isolated from PostgreSQL
📚 API Documentation

Swagger UI available at:

http://localhost:8080/swagger-ui/index.html

📂 Project Structure
src/
 ├── customer/
 ├── product/
 ├── order/
 ├── user/
 ├── security/
 └── common/


👨‍💻 Author

Edgar Ricardo Hernández Fonseca

Backend Developer

Java | Spring Boot | REST APIs | AWS