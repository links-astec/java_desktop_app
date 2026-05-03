# Task Manager Desktop App

A modern, simple JavaFX desktop application for managing tasks, built with MVC architecture, FXML layouts, and SQLite database. This project is ideal for learning JavaFX, desktop app structure, and basic CRUD operations with a local database.

## Features
- Add, edit, delete, and filter tasks
- Task attributes: title, description, status (To Do, In Progress, Done), priority (Low, Medium, High), due date
- Persistent storage using SQLite (no server required)
- Clean, modern UI with custom CSS
- Modular codebase (MVC pattern)
- FXML-based views for UI separation

## Project Structure
- `MainApp.java`: JavaFX application entry point
- `controller/`: UI controllers (MainController, TaskFormController)
- `model/`: Task data model (with enums for status and priority)
- `dao/`: Data access object for SQLite operations
- `service/`: Business logic layer
- `resources/fxml/`: FXML UI layouts
- `resources/css/`: Custom styles

## Getting Started
### Prerequisites
- Java 17+
- Maven 3.6+

### Build & Run
```sh
# Clone the repository
# (or download and extract the ZIP from GitHub)
cd desktopapp
mvn clean javafx:run
```
Or build a fat JAR:
```sh
mvn clean package
java -jar target/desktopapp-1.0-SNAPSHOT.jar
```

## Customization
- Edit FXML files in `src/main/resources/fxml/` to change UI layout
- Update CSS in `src/main/resources/css/styles.css` for theming

## License
MIT License

---
**Author:** Gabriel
