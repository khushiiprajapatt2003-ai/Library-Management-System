# Library Management System

## About the Project
The Library Management System is a Java-based application developed using Java and MySQL. It helps manage library operations such as adding books, issuing books to students, returning books, and maintaining book records.

## Features
- Add new books.
- View book details.
- Issue books to students.
- Return issued books.
- Manage book availability.
- Store and manage records using MySQL.

## Technologies Used
- Java
- JDBC
- MySQL
- Spring Tool Suite (STS)

## Project Structure
The project is organized into different packages:
- DAO
- Configuration
- Implementation
- Exception
- Model
- Service

## Database Setup

This project uses MySQL as its database.

### Database Name
`library_db`

### Tables
- `books` – Stores book details, ISBN, author, category, and availability.
- `issue_records` – Stores book issue and return details, student information, due dates, and fine amounts.

### Database Configuration
Update the database credentials in `DBConnection.java` according to your local MySQL setup.

```java
private static final String URL = "jdbc:mysql://localhost:3306/library_db";
private static final String USERNAME = "root";
private static final String PASSWORD = "Your_Password";
```
## Project Type
Console-Based Application

## Purpose
This project was developed to practice Java programming, JDBC connectivity, database operations, and object-oriented programming concepts.


## Run Instructions

1. Clone or download this repository.
2. Open the project in Spring Tool Suite (STS) or Eclipse.
3. Make sure Java and MySQL are installed.
4. Create the `library_db` database and required tables.
5. Update MySQL credentials in `DBConnection.java`.
6. Add the MySQL JDBC driver to the project.
7. Run `Main.java` to start the application.
