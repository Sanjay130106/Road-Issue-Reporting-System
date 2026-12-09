# Road Issue Reporting System (Java)

This is the Java Spring Boot application for migrating the existing Flask application. The Python application remains in `../road_issue_app` and has not been changed.

## Requirements

- JDK 21 or newer
- Maven 3.6.3 or newer

## Run in VS Code

1. Install the Java extensions for VS Code (Extension Pack for Java and Spring Boot Extension Pack).
2. Open this `java-road-issue` folder in VS Code.
3. Open `RoadIssueApplication.java` and run its `main` method, or use the integrated terminal:

   ```powershell
   mvn spring-boot:run
   ```

The application starts on `http://localhost:8080`.

## SQLite configuration

The Java application uses `data/road_issues_java.db` by default. This is separate from the Python path at `../road_issue_app/instance/road_issues.db`. `schema.sql` creates missing tables with `IF NOT EXISTS`, and Hibernate validates the entity mappings without changing the schema. SQLite foreign-key enforcement is enabled for pooled connections. If the schema does not match the Java entities, startup fails instead of silently changing it. To use a different Java database file, set `ROAD_ISSUE_DB_PATH` before starting the app.

## Authentication setup

Public registration always creates a regular `user`; the form does not accept a role. To bootstrap the first administrator privately, set both `ROAD_ISSUE_ADMIN_USERNAME` and `ROAD_ISSUE_ADMIN_PASSWORD` in the environment before starting the app. The password is stored as a BCrypt hash. The bootstrap does nothing when either value is absent, and it does not change an existing administrator. No default credentials are included in the project.
