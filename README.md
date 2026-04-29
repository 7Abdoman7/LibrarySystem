# Library Management System

A modular library management system built with Java 21 and Maven.

## Prerequisites

To build and run this project, you need:

- **Java Development Kit (JDK) 21** or higher.
- **Apache Maven 3.8+**.
- **JavaFX SDK 21** (Managed via Maven dependencies).
- **Lombok** plugin installed in your IDE (IntelliJ IDEA, Eclipse, or VS Code).

## Project Structure

The project is divided into three main modules:

1. **data-module**: Handles data models, persistence, and repositories using a **SQLite** embedded database via JDBC.
2. **communication-module**: Contains Data Transfer Objects (DTOs), exceptions, and business logic services.
3. **frontend-module**: The JavaFX user interface, controllers, and application entry point.

## Getting Started

### 1. Build the Project
To compile all modules and install them to your local Maven repository, run:

```bash
mvn clean install
```

### 2. Run the Application
The main entry point is located in the `frontend-module`. Run it with the JavaFX Maven plugin:

```bash
mvn -pl frontend-module javafx:run
```

> On first launch the database is created automatically and seeded with sample data. No setup required.

#### Running the JAR:
After running `mvn clean install`, navigate to the `frontend-module/target` directory:
```bash
java -jar frontend-module/target/frontend-module-1.0-SNAPSHOT.jar
```
*Note: Ensure your environment is configured for JavaFX if running the JAR directly.*

## Database

The system uses an embedded **SQLite** database. No external database server is required.

| Setting | Default | Override |
|---------|---------|----------|
| DB file location | `data/library.db` (project root) | `-Dlibrary.db.path=/absolute/path/to/library.db` |
| Fallback (outside project) | `~/.library-system/data/library.db` | — |

The database file is created automatically on first launch. To reset all data, simply delete `data/library.db` and restart the application.

## Development
- **Lombok**: This project uses Lombok to reduce boilerplate code. Ensure your IDE is configured to support annotation processing.
- **JavaFX**: The UI is built using FXML files located in `frontend-module/src/main/resources/com/library/fxml/`.
- **SQLite JDBC**: Database access uses `org.xerial:sqlite-jdbc`. All SQL is plain JDBC — no ORM framework required.
