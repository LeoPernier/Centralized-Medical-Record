<!-- PROJECT SHIELDS -->
<p align="center">
  <img src="https://img.shields.io/badge/Java-21-blue" alt="Java 21">
  <img src="https://img.shields.io/badge/build-Maven-blue" alt="Maven">
  <img src="https://img.shields.io/badge/UI-JavaFX-blue" alt="JavaFX">
  <img src="https://img.shields.io/badge/tests-JUnit_5-blue" alt="JUnit 5">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache_2.0-yellow.svg" alt="License: Apache 2.0"></a>
</p>

<h1 align="center">Centralized Medical Record</h1>


<p align="center">
  JavaFX desktop application for managing patient medical records with SQLite persistence and version history.
</p>

------------------------------------------------------------------------

## Overview

Centralized Medical Record is a desktop application designed to manage patient data in a structured and reliable way. It provides a graphical interface built with JavaFX and stores data locally using SQLite through JDBC.

The goal of the project is to demonstrate clean separation of concerns, database persistence, and maintainable desktop application design. It showcases layered architecture, transaction-safe data access, and controlled updates to sensitive records.

------------------------------------------------------------------------

## Demo

![Application Demo](assets/demo.gif)

------------------------------------------------------------------------

## Features

-   Patient record management through a desktop GUI.
-   Persistent storage using **SQLite**.
-   Version history and record rollback support.
-   Transaction-safe **CRUD operations**.
-   Structured DAO layer for database access.
-   Input validation and controlled field updates.

------------------------------------------------------------------------

## Tech Stack

-   **Language:** Java 21
-   **UI Framework:** JavaFX
-   **Database:** SQLite (JDBC)
-   **Build Tool:** Maven
-   **Testing:** JUnit 5
-   **Coverage:** JaCoCo

------------------------------------------------------------------------

## Getting Started

### Prerequisites

-   Java 21 or higher
-   Maven 3.8+


### Run Locally

#### 1. Clone the repository

``` bash
git clone https://github.com/LeoPernier/Centralized-Medical-Record.git
cd Centralized-Medical-Record
```

#### 2. Compile the application

``` bash
mvn clean compile
```

#### 3. Create the database

This application requires a SQLite database with the correct schema before it can store patient records.

Two options are provided depending on your needs.


##### Option A: Start from scratch

Generate the schema script:

``` bash
  mvn exec:java \
    -Dexec.mainClass="io.github.leopernier.gestiondossiers.db.DatabaseScriptGenerator" \
    -Dexec.args="--schema"
```

Create the database using the generated schema:

``` bash
  sqlite3 gestiondossiers.db < src/main/resources/schema.sqlite3
```

This creates an **empty but fully functional database** where records can be added manually through the application.

##### Option B: Generate demo data

Generate a database script with sample records:

``` bash
  mvn exec:java \
    -Dexec.mainClass="io.github.leopernier.gestiondossiers.db.DatabaseScriptGenerator" \
    -Dexec.args="--seed 20"
```

Create the database with the generated data:

``` bash
  sqlite3 gestiondossiers.db < src/main/resources/seed.sql
```

This creates a database populated with **sample patients**, **antecedents**, **and visits**, allowing the application to be explored immediately.

> **Note:** The database generator is a convenience tool used to quickly initialize a working database. It can generate either an empty schema or a dataset with test records.

#### 4. Start the application

``` bash
  mvn javafx:run
```

### Testing

This project includes automated unit tests written with **JUnit 5**.

#### Run the tests

``` bash
  mvn test
```

#### Generate test coverage

``` bash
  mvn verify
```

The JaCoCo coverage report will be generated at `target/site/jacoco/index.html`. Open the HTML file in a browser to explore detailed coverage statistics.

------------------------------------------------------------------------

## Project Structure

``` txt
  src/
   ├── main/java/io/github/leopernier/gestiondossiers/
   │   ├── controller/                          # JavaFX UI controllers
   │   ├── dao/                                 # Database access layer (SQLite/JDBC)
   │   ├── db/
   │   │   └── DatabaseScriptGenerator.java     # Generates database schema and demo data
   │   ├── model/                               # Domain entities (patients, visits, etc.)
   │   ├── service/                             # Application business logic
   │   └── Main.java                            # JavaFX application entry point
   │
   ├── main/resources/
   │   ├── io/github/leopernier/gestiondossiers/ui/
   │   │   └── Dashboard.fxml                   # Main application UI layout
   │   ├── schema.sql                           # Generated empty database schema
   │   └── seed.sql                             # Generated demo database data
   │
   └── test/java/io/github/leopernier/gestiondossiers/
       └── ...                                  # Unit tests
  assets/                                       # Demo GIF and images
  README.md
  pom.xml
  LICENSE
```

------------------------------------------------------------------------

## Design Notes

The application follows a layered architecture to maintain separation of concerns.

- **Controller layer:** Handles UI events and communicates with services.
- **Service layer:** Contains application logic and coordinates operations between UI and persistence.
- **DAO layer:** Responsible for interacting with the SQLite database via JDBC.
- Key design considerations:
  - **Transactional safety:** Database operations are executed within controlled transactions.
  - **Data integrity:** Updates are limited to whitelisted fields to avoid unsafe modifications.
  - **Maintainability:** Logic is separated into clear modules for easier extension and testing.

------------------------------------------------------------------------

## License

Distributed under the Apache 2.0 License. See `LICENSE` for more information.
