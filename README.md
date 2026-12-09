# Road Issue Reporting System

A web-based application developed using Java and Spring Boot to support user authentication and road issue reporting.

## Technologies Used

- **Language:** Java 21
- **Backend:** Spring Boot
- **Security:** Spring Security, BCrypt
- **Database:** SQLite
- **ORM:** Spring Data JPA, Hibernate
- **Frontend:** Thymeleaf, HTML
- **Build Tool:** Maven

## Implemented Features

- User registration with input validation.
- Secure password storage using BCrypt hashing.
- User login and logout.
- Session-based authentication.
- Role-based authorization for regular users and administrators.
- SQLite database integration.
- User and road issue entity relationships.
- Repository methods for retrieving and filtering road issue records.

## Project Structure

```text
src/
 ├── main/
 │    ├── java/com/roadissue/
 │    │    ├── config/
 │    │    ├── controller/
 │    │    ├── dto/
 │    │    ├── exception/
 │    │    ├── model/
 │    │    ├── repository/
 │    │    ├── security/
 │    │    └── service/
 │    └── resources/
 │         ├── templates/
 │         ├── application.properties
 │         └── schema.sql
 └── test/
```

## Requirements

- JDK 21 or newer
- Maven 3.6.3 or newer

## Run the Application

1. Clone the repository.
2. Open the `java-road-issue` project folder in VS Code.
3. Run the following command:

```bash
mvn spring-boot:run
```

4. Open the application:

```text
http://localhost:8080
```

## Database

The application uses SQLite with Spring Data JPA for database operations.

The database is initialized separately for the Java application.

## Development Status

**Completed:**
- Spring Boot project configuration.
- Database entities and repositories.
- User registration and authentication.
- Password hashing and session management.
- Role-based access control.

**In Progress:**
- Road issue submission and image uploads.
- User dashboard.
- Administrator dashboard and issue status management.
- Additional integration testing.

## Future Enhancements

- Complete road issue reporting workflow.
- Improve dashboard interface and usability.
- Add comprehensive automated tests.
