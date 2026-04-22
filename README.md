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

1. **data-module**: Handles data models, persistence, and repositories (JSON file storage).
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

#### Running the JAR:
After running `mvn clean install`, navigate to the `frontend-module/target` directory:
```bash
java -jar frontend-module/target/frontend-module-1.0-SNAPSHOT.jar
```
*Note: Ensure your environment is configured for JavaFX if running the JAR directly.*

## Configuration
The system stores JSON data in:
- `data/` at the project root when running from this repository.
- `~/.library-system/data/` as a fallback outside the project tree.

You can override the data directory explicitly with:
```bash
mvn -pl frontend-module javafx:run -Dlibrary.data.dir=/absolute/path/to/data
```

The following files are created in the active data directory:
- `authors.json`
- `books.json`
- `loans.json`
- `users.json`

## Development
- **Lombok**: This project uses Lombok to reduce boilerplate code. Ensure your IDE is configured to support annotation processing.
- **JavaFX**: The UI is built using FXML files located in `frontend-module/src/main/resources/com/library/fxml/`.
